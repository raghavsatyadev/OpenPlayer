import org.jetbrains.compose.desktop.application.dsl.TargetFormat

// Desktop app. A placeholder window until the shared UI moves to commonMain (Phase 6-7).
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin { jvmToolchain(21) }

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(projects.composeApp)
    implementation(libs.jna.platform)
}

val isDevVariant = providers.gradleProperty("appVariant").orNull.equals("dev", ignoreCase = true)

compose.desktop {
    application {
        mainClass = "io.github.raghavsatyadev.openplayer.desktop.MainKt"
        buildTypes.release.proguard {
            configurationFiles.from(project.file("proguard-rules.pro"))
            obfuscate.set(false)
            optimize.set(false)
        }
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Dmg, TargetFormat.Deb)
            packageName = if (isDevVariant) "OpenPlayer [D]" else "OpenPlayer"
            // One version everywhere (.msi, .exe, .deb, .msix): the app's own version name.
            packageVersion = providers.gradleProperty("APP_VERSION_NAME").get()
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
