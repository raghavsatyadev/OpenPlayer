plugins {
    alias(appkit.plugins.android.test)
    alias(appkit.plugins.baselineprofile)
}

kotlin {
    jvmToolchain(21)
}

android {
    namespace = "io.github.raghavsatyadev.openplayer.baselineprofile"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    buildToolsVersion = "36.1.0"

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    defaultConfig {
        minSdk = 30
        targetSdk = 37

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    targetProjectPath = ":androidCMP"

    flavorDimensions += "isPlayStoreVersion"
    productFlavors {
        create("Prod") { dimension = "isPlayStoreVersion" }
        create("Dev") { dimension = "isPlayStoreVersion" }
    }

    testOptions.managedDevices.localDevices {
        // The device the baseline-profile CI workflow generates on. Rooted AOSP image (profile
        // collection needs root); the Google APIs images are not rootable.
        create("pixel6Api34") {
            device = "Pixel 6"
            apiLevel = 34
            systemImageSource = "aosp"
        }
    }
}

// CI passes -Pbaselineprofile.managedDevice=true (see .github/workflows/baseline-profile.yml);
// local runs keep using the attached phone.
val useManagedDevice = providers.gradleProperty("baselineprofile.managedDevice").isPresent

baselineProfile {
    if (useManagedDevice) {
        managedDevices += "pixel6Api34"
        useConnectedDevices = false
    } else {
        useConnectedDevices = true
    }
}

dependencies {
    implementation(appkit.androidx.junit)
    implementation(appkit.androidx.espresso.core)
    implementation(appkit.bundles.benchmark)
    implementation(appkit.androidx.test.core.java)
    implementation(appkit.androidx.datastore.preferences)
    implementation(appkit.kotlinx.coroutines.android)
}

androidComponents {
    onVariants { v ->
        val artifactsLoader = v.artifacts.getBuiltArtifactsLoader()
        val targetAppIdProvider = v.testedApks.map { testedApk ->
            artifactsLoader.load(testedApk)?.applicationId ?: ""
        }
        v.instrumentationRunnerArguments.put("targetAppId", targetAppIdProvider)
    }
}
