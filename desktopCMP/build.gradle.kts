import org.jetbrains.compose.desktop.application.dsl.TargetFormat

// Desktop app: a local music library and player built on the shared theme, resources and models.
plugins {
    alias(appkit.plugins.kotlin.jvm)
    alias(appkit.plugins.compose.multiplatform)
    alias(appkit.plugins.compose.compiler)
}

/** ProGuard for `packageRelease*`; the Compose plugin's default (7.x) is older. */
val PROGUARD_VERSION = "7.10.0"

kotlin {
    jvmToolchain(21)
    compilerOptions { optIn.add("androidx.compose.material3.ExperimentalMaterial3Api") }
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(projects.composeApp)
    implementation(appkit.jna.platform)
    implementation(appkit.filekit.dialogs)
    // Tags, artwork and durations for the local library.
    implementation(libs.jaudiotagger)
    // Pure-Java JavaSound decoders: MP3, Ogg Vorbis and FLAC play with no native libraries.
    implementation(libs.mp3spi)
    implementation(libs.vorbisspi)
    implementation(libs.jflac.codec) { exclude(group = "junit") }
}

val isDevVariant = providers.gradleProperty("appVariant").orNull.equals("dev", ignoreCase = true)

compose.desktop {
    application {
        mainClass = "io.github.raghavsatyadev.openplayer.desktop.MainKt"
        // `packageReleaseMsi`: ProGuard only shrinks. Optimization stays off: on JVM 21+ it rewrites
        // Kotlin, Navigation 3 and Okio bytecode into classes that fail verification (VerifyError).
        // Obfuscation stays off: libraries that load classes by name (see proguard-rules.pro) must
        // keep their names.
        buildTypes.release.proguard {
            version.set(PROGUARD_VERSION)
            configurationFiles.from(project.file("proguard-rules.pro"))
            obfuscate.set(false)
            optimize.set(false)
        }
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Dmg, TargetFormat.Deb)
            packageName = if (isDevVariant) "OpenPlayer [D]" else "OpenPlayer"
            // One version everywhere (.msi, .exe, .deb, .msix): the app's own version name.
            packageVersion = providers.gradleProperty("APP_VERSION_NAME").get()
            // From `suggestRuntimeModules`. java.management: the startup-time log (StartupLog.kt);
            // java.sql, java.instrument and jdk.unsupported: Gson, Ktor and Okio probe for them.
            // JavaSound (java.desktop) and java.logging are in Compose's default set.
            modules("java.instrument", "java.management", "java.sql", "jdk.unsupported")
            macOS {
                // A .dmg needs MAJOR > 0, which 0.x versions don't meet.
                packageVersion = "1.0.0"
                bundleID =
                    if (isDevVariant) "io.github.raghavsatyadev.openplayer.debug"
                    else "io.github.raghavsatyadev.openplayer"
                iconFile.set(project.file("icons/app.icns"))
            }
            linux {
                packageName = if (isDevVariant) "openplayer-debug" else "openplayer"
                iconFile.set(project.file("icons/app.png"))
            }
            windows {
                iconFile.set(project.file("icons/app.ico"))
                menu = true
                menuGroup = if (isDevVariant) "OpenPlayer [D]" else "OpenPlayer"
                shortcut = true
                perUserInstall = true
                upgradeUuid =
                    if (isDevVariant) "c5e8a3d6-2f7b-4c1e-b05d-6b0f9c2e7a05"
                    else "b4d7f2c5-1e6a-4b0d-af4c-5a9e8b1d6f04"
            }
        }
    }
}

extra["msixAppName"] = if (isDevVariant) "OpenPlayer [D]" else "OpenPlayer"
extra["msixVersion"] = compose.desktop.application.nativeDistributions.packageVersion!!
apply(from = "msix.gradle.kts")

/**
 * ProGuard cannot read the Kotlin 2.5 stdlib's metadata yet (proguard-core fails on a new
 * contract effect). It only reads metadata when `kotlin.Metadata` is kept, and Compose's default
 * rules keep all of `kotlin.**`, so the release build uses a copy of those rules without it. The
 * app does no full Kotlin reflection, so the stripped metadata is not missed.
 */
val composeRulesWithoutMetadata by tasks.registering {
    val unpacked = tasks.named("unpackDefaultComposeDesktopJvmApplicationResources").map {
        it.outputs.files.asFileTree.matching { include("**/default-compose-desktop-rules.pro") }
    }
    val out = layout.buildDirectory.file("compose/proguard/compose-rules.pro")
    inputs.files(unpacked)
    outputs.file(out)
    doLast {
        val original = unpacked.get().singleFile
        val text = original.readText()
        val keepKotlin = "-keep class kotlin.** { *; }"
        check(keepKotlin in text) { "Compose's ProGuard rules changed: recheck $original" }
        out.get().asFile.writeText(text.replace(keepKotlin, "-keep class !kotlin.Metadata,kotlin.** { *; }"))
    }
}

// After the Compose plugin, which sets its own rules file in afterEvaluate.
afterEvaluate {
    tasks.withType<org.jetbrains.compose.desktop.application.tasks.AbstractProguardTask>().configureEach {
        defaultComposeRulesFile.set(composeRulesWithoutMetadata.map { RegularFile { it.outputs.files.singleFile } })
    }
}
