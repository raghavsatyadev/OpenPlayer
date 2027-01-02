import java.util.Properties

plugins {
    alias(appkit.plugins.android.application)
    alias(appkit.plugins.baselineprofile)
}

// Compose HotSwan hot reload is opt-in (-Photswan=true): its interpreter crashes on API 37
// (unsupported SwitchBootstraps.typeSwitch invokedynamic), so normal debug builds leave it out.
if (providers.gradleProperty("hotswan").orNull == "true") {
    apply(plugin = "com.github.skydoves.compose.hotswan.compiler")
}

// Release signing, from the untracked secret.properties at the repo root (storeFile, keyAlias,
// storePassword, keyPassword). Without it the release build is unsigned.
val keystoreProperties = Properties().apply {
    val propFile = rootProject.file("secret.properties")
    if (propFile.exists()) {
        propFile.inputStream().use { load(it) }
    }
}

val releaseSigningStoreFile = rootProject.file(
    keystoreProperties.getProperty("storeFile") ?: "vz-pixelplay.jks"
)
val disableReleaseSigning = providers.gradleProperty("openplayer.disableReleaseSigning")
    .getOrElse("false")
    .toBoolean()
val hasReleaseSigningConfig = !disableReleaseSigning &&
    releaseSigningStoreFile.isFile &&
    keystoreProperties.getProperty("storePassword") != null &&
    keystoreProperties.getProperty("keyAlias") != null &&
    keystoreProperties.getProperty("keyPassword") != null

val enableAbiSplits = providers.gradleProperty("openplayer.enableAbiSplits")
    .getOrElse("true")
    .toBoolean()

@Suppress("DEPRECATION")
android {
    // Differs from :composeApp so the two modules don't both generate openplayer.R.
    namespace = "io.github.raghavsatyadev.openplayer.app"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    buildToolsVersion = "36.1.0"

    sourceSets {
        getByName("androidTest") {
            assets.directories.add(rootProject.file("composeApp/schemas").path)
        }
    }

    androidResources {
        // Keep only the languages we actually ship. Without this the app picks up
        // every locale our AndroidX dependencies carry, which bloats the APK and
        // makes the system language picker offer languages we have no strings for.
        localeFilters.addAll(
            listOf(
                "en", "ar", "de", "es", "fr", "in",
                "it", "ko", "nb", "ru", "tr", "zh-rCN", "vi"
            )
        )
    }

    packaging {
        resources {
            excludes += listOf(
                "META-INF/INDEX.LIST",
                "META-INF/DEPENDENCIES",
                "/META-INF/io.netty.versions.properties",
                "META-INF/CONTRIBUTORS.md",
                "META-INF/NOTICE.txt",
                "META-INF/NOTICE.md",
                "DebugProbesKt.bin",
                "kotlin-tooling-metadata.json",
                "META-INF/native-image/**",
                "META-INF/third_party_licenses/**"
            )
            pickFirsts += listOf(
                "META-INF/LICENSE.md",
                "META-INF/LICENSE.txt"
            )
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    defaultConfig {
        minSdk = 30
        targetSdk = 37
        versionCode = (project.findProperty("APP_VERSION_CODE") as? String)?.toInt() ?: 1
        versionName = (project.findProperty("APP_VERSION_NAME") as? String) ?: "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "isPlayStoreVersion"
    productFlavors {
        // Prod is the Google Play build: no GitHub self-updater (Play's Device and Network Abuse
        // policy). Git is the GitHub release APK: same app, with the self-updater. The updater's
        // manifest entries live in src/Git (GitRelease) and src/debug (DevDebug).
        create("Prod") {
            dimension = "isPlayStoreVersion"
            applicationId = "io.github.raghavsatyadev.openplayer"
            buildConfigField("boolean", "SELF_UPDATE_ENABLED", "false")
        }
        create("Git") {
            dimension = "isPlayStoreVersion"
            applicationId = "io.github.raghavsatyadev.openplayer"
            buildConfigField("boolean", "SELF_UPDATE_ENABLED", "true")
            // :baselineprofile has no Git flavor: GitRelease reuses the Prod-generated profile.
            matchingFallbacks += listOf("Prod")
        }
        create("Dev") {
            dimension = "isPlayStoreVersion"
            applicationId = "io.github.raghavsatyadev.openplayer.debug"
            buildConfigField("boolean", "SELF_UPDATE_ENABLED", "true")
        }
    }

    sourceSets {
        getByName("Dev") {
            kotlin.directories.add("src/selfUpdate/kotlin")
        }
        getByName("Git") {
            kotlin.directories.add("src/selfUpdate/kotlin")
        }
    }

    signingConfigs {
        if (hasReleaseSigningConfig) {
            create("release") {
                storeFile = releaseSigningStoreFile
                storePassword = checkNotNull(keystoreProperties.getProperty("storePassword"))
                keyAlias = checkNotNull(keystoreProperties.getProperty("keyAlias"))
                keyPassword = checkNotNull(keystoreProperties.getProperty("keyPassword"))
            }
        }
    }

    buildTypes {
        debug {
        }

        release {
            if (hasReleaseSigningConfig) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            vcsInfo { include = false }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

        create("benchmark") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")
            isDebuggable = false
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        buildConfig = true
    }


    lint {
        checkReleaseBuilds = false
    }

    splits {
        abi {
            isEnable = enableAbiSplits
            reset()
            if (enableAbiSplits) {
                include("arm64-v8a", "armeabi-v7a")
                isUniversalApk = false
            }
        }
    }

    bundle {
        abi.enableSplit = true
        density.enableSplit = true
        language.enableSplit = true
    }
}

androidComponents {
    beforeVariants { variant ->
        if (
            (variant.flavorName == "Dev" && variant.buildType != "debug") ||
                (variant.flavorName != "Dev" && variant.buildType == "debug")
        ) {
            variant.enable = false
        }
    }
    onVariants { variant ->
        val allowBenchmark = variant.buildType in setOf(
            "benchmark",
            "benchmarkRelease",
            "nonMinifiedRelease",
        )
        variant.buildConfigFields?.put(
            "BENCHMARK_MODE_ALLOWED",
            com.android.build.api.variant.BuildConfigField(
                "boolean",
                allowBenchmark.toString(),
                "Whether benchmark intent extras are honoured",
            )
        )
    }
}

baselineProfile {
    automaticGenerationDuringBuild = false
    saveInSrc = true
    // Profiles go to src/main so every variant (ProdRelease included) packages them; the
    // per-variant src/release path left the Prod release with no app rules.
    mergeIntoMain = true
    dexLayoutOptimization = true
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

dependencies {
    implementation(projects.composeApp)
    coreLibraryDesugaring(appkit.desugar.jdk.libs)
    implementation(appkit.androidx.profileinstaller)
    // Keeps Compose artifacts aligned across every build type (release has no ui-tooling to lift them).
    implementation(platform(appkit.androidx.compose.bom))
    implementation(appkit.androidx.compose.foundation)
    "baselineProfile"(project(":baselineprofile"))

    androidTestImplementation(appkit.androidx.junit)
    androidTestImplementation(platform(libs.koin.bom))
    androidTestImplementation(appkit.koin.core)
    androidTestImplementation(appkit.koin.android)
    androidTestImplementation(appkit.koin.test)
    androidTestImplementation(appkit.kotlinx.coroutines.test)
    androidTestImplementation(appkit.androidx.test.core.java)
    androidTestImplementation(appkit.androidx.rules)
    androidTestImplementation(appkit.room3.runtime.mp)
    androidTestImplementation(appkit.room3.testing)
    androidTestImplementation(appkit.room.sqlite.bundled.mp)
    androidTestImplementation(libs.truth)
    androidTestImplementation(appkit.androidx.work.runtime)

    debugImplementation(appkit.androidx.compose.ui.tooling)

    constraints {
        implementation(libs.netty.common)
        implementation(libs.netty.handler)
        implementation(libs.netty.codec.http)
        implementation(libs.netty.codec.http2)
        implementation(libs.bouncycastle.bcprov)
        implementation(libs.bouncycastle.bcpkix)
        implementation(libs.commons.lang3)
        implementation(libs.jdom2)
        implementation(libs.jose4j)
        implementation(libs.apache.httpclient)
    }
}
