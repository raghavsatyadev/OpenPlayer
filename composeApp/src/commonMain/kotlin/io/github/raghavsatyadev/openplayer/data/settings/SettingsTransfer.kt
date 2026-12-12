package io.github.raghavsatyadev.openplayer.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.raghavsatyadev.openplayer.data.jellyfin.JellyfinRepository
import io.github.raghavsatyadev.openplayer.data.navidrome.NavidromeRepository
import io.github.raghavsatyadev.openplayer.data.security.CredentialStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * Every OpenPlayer setting as one JSON document, so an AI agent can read or set all of them at
 * once. The format is published as `docs/settings.schema.json`; see `docs/agent-settings.md`.
 *
 * `preferences` mirrors the settings store key by key (a key that is absent uses the app default;
 * `null` resets it). `servers` holds the Navidrome and Jellyfin sign-ins. Import is a patch: only
 * the keys present change, a bad value is reported and skipped, and unknown keys are ignored.
 */
class SettingsTransfer(
    private val dataStore: DataStore<Preferences>,
    private val credentialStores: CredentialStoreFactory,
    private val navidrome: NavidromeRepository,
    private val jellyfin: JellyfinRepository,
) {

    suspend fun exportJson(): String = json.encodeToString(JsonObject.serializer(), exportTree())

    private suspend fun exportTree(): JsonObject {
        val stored = dataStore.data.first().asMap()
            .filterKeys { it.name !in INTERNAL_KEYS }
            .entries.sortedBy { it.key.name }
        return buildJsonObject {
            put("\$schema", SCHEMA_URL)
            put("schemaVersion", SCHEMA_VERSION)
            put("app", APP_ID)
            put("preferences", JsonObject(stored.associate { (k, v) -> k.name to toJson(v) }))
            put("servers", buildJsonObject {
                val nav = credentialStores.open(NAVIDROME_PREFS)
                put("navidrome", if (!navidrome.isLoggedIn) JsonNull else buildJsonObject {
                    put("serverUrl", navidrome.serverUrl)
                    put("username", navidrome.username)
                    put("password", nav.getString("password"))
                })
                put("jellyfin", if (!jellyfin.isLoggedIn) JsonNull else buildJsonObject {
                    put("serverUrl", jellyfin.serverUrl)
                    put("username", jellyfin.username)
                })
            })
        }
    }

    /** Applies [text] and returns the result document as JSON. */
    suspend fun importJson(text: String): String {
        val root = try {
            json.parseToJsonElement(text).jsonObject
        } catch (e: Exception) {
            return result(emptyList(), emptyList(), listOf("Not a valid settings file: ${e.message}"))
        }
        val applied = mutableListOf<String>()
        val ignored = (root.keys - TOP_LEVEL_KEYS).toMutableList()
        val errors = mutableListOf<String>()
        val app = (root["app"] as? JsonPrimitive)?.contentOrNull ?: APP_ID
        if (app != APP_ID) return result(emptyList(), ignored, listOf("This file is for \"$app\""))

        when (val prefs = root["preferences"]) {
            null -> Unit
            is JsonObject -> importPreferences(prefs, applied, ignored, errors)
            else -> errors += "preferences: must be an object"
        }
        when (val servers = root["servers"]) {
            null -> Unit
            is JsonObject -> {
                ignored += (servers.keys - setOf("navidrome", "jellyfin")).map { "servers.$it" }
                servers["navidrome"]?.let { importServer("navidrome", it, applied, errors) }
                servers["jellyfin"]?.let { importServer("jellyfin", it, applied, errors) }
            }
            else -> errors += "servers: must be an object"
        }
        return result(applied, ignored, errors)
    }

    private suspend fun importPreferences(
        patch: JsonObject,
        applied: MutableList<String>,
        ignored: MutableList<String>,
        errors: MutableList<String>,
    ) {
        dataStore.edit { prefs ->
            val storedTypes = prefs.asMap().mapKeys { it.key.name }.mapValues { typeOf(it.value) }
            for ((name, value) in patch) {
                val at = "preferences.$name"
                val type = PREFERENCE_KEY_TYPES[name] ?: storedTypes[name]
                if (type == null || name in INTERNAL_KEYS) {
                    ignored += at
                    continue
                }
                if (value is JsonNull) {
                    @Suppress("UNCHECKED_CAST")
                    prefs.remove(keyFor(name, type) as Preferences.Key<Any>)
                    applied += at
                } else if (write(prefs, name, type, value)) {
                    applied += at
                } else {
                    errors += "$at: must be ${type.description}"
                }
            }
        }
    }

    private suspend fun importServer(
        name: String,
        value: JsonElement,
        applied: MutableList<String>,
        errors: MutableList<String>,
    ) {
        val at = "servers.$name"
        val nav = name == "navidrome"
        if (value is JsonNull) {
            if (nav) navidrome.logout() else jellyfin.logout()
            applied += at
            return
        }
        val obj = value as? JsonObject
        val url = obj?.string("serverUrl")
        val user = obj?.string("username")
        val password = obj?.string("password")
        if (url.isNullOrBlank() || user.isNullOrBlank()) {
            errors += "$at: must be null or {\"serverUrl\", \"username\", \"password\"}"
            return
        }
        val sameAccount = if (nav) {
            navidrome.isLoggedIn && navidrome.serverUrl == url && navidrome.username == user
        } else {
            jellyfin.isLoggedIn && jellyfin.serverUrl == url && jellyfin.username == user
        }
        // An exported file has no Jellyfin password: the same account without one is left as it is.
        val samePassword = password == null ||
            (nav && credentialStores.open(NAVIDROME_PREFS).getString("password") == password)
        if (sameAccount && samePassword) return
        if (password == null) {
            errors += "$at: a password is needed to sign in to a different server or account"
            return
        }
        val login = if (nav) navidrome.login(url, user, password) else jellyfin.login(url, user, password)
        login.onSuccess { applied += at }
            .onFailure { errors += "$at: sign-in failed: ${it.message}" }
    }

    private fun JsonObject.string(key: String) = (this[key] as? JsonPrimitive)
        ?.takeIf { it.isString }?.content

    private fun result(applied: List<String>, ignored: List<String>, errors: List<String>): String =
        json.encodeToString(
            JsonObject.serializer(),
            buildJsonObject {
                put("ok", errors.isEmpty())
                put("applied", JsonArray(applied.map(::JsonPrimitive)))
                put("ignored", JsonArray(ignored.map(::JsonPrimitive)))
                put("errors", JsonArray(errors.map(::JsonPrimitive)))
            },
        )

    private companion object {
        const val SCHEMA_VERSION = 1
        const val APP_ID = "openplayer"
        const val SCHEMA_URL =
            "https://raw.githubusercontent.com/raghavsatyadev/OpenPlayer/master/docs/settings.schema.json"
        const val NAVIDROME_PREFS = "navidrome_prefs"
        val TOP_LEVEL_KEYS = setOf("\$schema", "schemaVersion", "app", "preferences", "servers")

        /** Describe this install (caches, backup history), not a user choice. */
        val INTERNAL_KEYS = setOf(
            "folder_album_art_cache_state",
            "metadata_charset_repair_version",
            "backup_history_json",
        )

        val json = Json { prettyPrint = true }
    }
}

private val PreferenceType.description: String
    get() = when (this) {
        PreferenceType.BOOLEAN -> "true or false"
        PreferenceType.INT, PreferenceType.LONG -> "a whole number"
        PreferenceType.FLOAT, PreferenceType.DOUBLE -> "a number"
        PreferenceType.STRING -> "a string"
        PreferenceType.STRING_SET -> "a list of strings"
    }

private fun typeOf(value: Any): PreferenceType? = when (value) {
    is Boolean -> PreferenceType.BOOLEAN
    is Int -> PreferenceType.INT
    is Long -> PreferenceType.LONG
    is Float -> PreferenceType.FLOAT
    is Double -> PreferenceType.DOUBLE
    is String -> PreferenceType.STRING
    is Set<*> -> PreferenceType.STRING_SET
    else -> null
}

private fun toJson(value: Any): JsonElement = when (value) {
    is Boolean -> JsonPrimitive(value)
    is Number -> JsonPrimitive(value)
    is String -> JsonPrimitive(value)
    is Set<*> -> JsonArray(value.filterIsInstance<String>().sorted().map(::JsonPrimitive))
    else -> JsonPrimitive(value.toString())
}

private fun keyFor(name: String, type: PreferenceType): Preferences.Key<*> = when (type) {
    PreferenceType.BOOLEAN -> booleanPreferencesKey(name)
    PreferenceType.INT -> intPreferencesKey(name)
    PreferenceType.LONG -> longPreferencesKey(name)
    PreferenceType.FLOAT -> floatPreferencesKey(name)
    PreferenceType.DOUBLE -> doublePreferencesKey(name)
    PreferenceType.STRING -> stringPreferencesKey(name)
    PreferenceType.STRING_SET -> stringSetPreferencesKey(name)
}

/** Writes [value] as [type]; returns false when it does not fit. */
private fun write(prefs: MutablePreferences, name: String, type: PreferenceType, value: JsonElement): Boolean {
    if (type == PreferenceType.STRING_SET) {
        val items = (value as? JsonArray)?.map { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }
        if (items == null || items.any { it == null }) return false
        prefs[stringSetPreferencesKey(name)] = items.filterNotNull().toSet()
        return true
    }
    val p = value as? JsonPrimitive ?: return false
    when (type) {
        PreferenceType.BOOLEAN -> prefs[booleanPreferencesKey(name)] =
            p.takeUnless { it.isString }?.booleanOrNull ?: return false
        PreferenceType.INT -> prefs[intPreferencesKey(name)] =
            p.takeUnless { it.isString }?.intOrNull ?: return false
        PreferenceType.LONG -> prefs[longPreferencesKey(name)] =
            p.takeUnless { it.isString }?.longOrNull ?: return false
        PreferenceType.FLOAT -> prefs[floatPreferencesKey(name)] =
            p.takeUnless { it.isString }?.doubleOrNull?.toFloat() ?: return false
        PreferenceType.DOUBLE -> prefs[doublePreferencesKey(name)] =
            p.takeUnless { it.isString }?.doubleOrNull ?: return false
        PreferenceType.STRING -> prefs[stringPreferencesKey(name)] =
            p.takeIf { it.isString }?.content ?: return false
        PreferenceType.STRING_SET -> Unit
    }
    return true
}
