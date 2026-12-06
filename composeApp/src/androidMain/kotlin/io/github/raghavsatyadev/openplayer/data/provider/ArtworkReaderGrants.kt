package io.github.raghavsatyadev.openplayer.data.provider

/**
 * Artwork URIs the app has handed to other packages (media controllers and library browsers
 * such as Android Auto), so [SharedArtworkContentProvider] can let those packages open them.
 *
 * `Context.grantUriPermission` can't do this alone: the provider is exported without a read
 * permission (vendor System UI compatibility), so Android treats every app as already able to
 * reach it and records no grant. `checkUriPermission` then reports nothing for the reader, and
 * the provider refused Android Auto every cover. The app records its own grants here instead.
 *
 * Keys are what a URI points at (song id or cloud URI), so cache-bust tokens don't matter.
 * Each reader keeps its most recent [MAX_KEYS_PER_READER] keys, enough for a whole browse list.
 */
internal object ArtworkReaderGrants {
    private const val MAX_KEYS_PER_READER = 4096
    private val keysByReader = HashMap<String, LinkedHashSet<String>>()

    /**
     * Lets [readerPackage] open [artworkUri], an artwork URI of the app [ownPackage]. Returns
     * true when this reader had no grant for it yet (or the URI has no key to track), so
     * callers can skip re-granting unchanged items.
     */
    fun allow(readerPackage: String, ownPackage: String, artworkUri: String): Boolean {
        val key = SharedArtworkContentProvider.artworkKey(artworkUri, ownPackage) ?: return true
        return synchronized(keysByReader) {
            val keys = keysByReader.getOrPut(readerPackage) { LinkedHashSet() }
            val existed = keys.remove(key)
            keys.add(key)
            if (keys.size > MAX_KEYS_PER_READER) keys.remove(keys.first())
            !existed
        }
    }

    /** Whether any of [callerPackages] (the packages of the calling UID) may open [uriString]. */
    fun isAllowed(callerPackages: Array<out String>?, ownPackage: String, uriString: String): Boolean {
        if (callerPackages.isNullOrEmpty()) return false
        val key = SharedArtworkContentProvider.artworkKey(uriString, ownPackage) ?: return false
        return synchronized(keysByReader) {
            callerPackages.any { keysByReader[it]?.contains(key) == true }
        }
    }

    fun clear() {
        synchronized(keysByReader) { keysByReader.clear() }
    }
}
