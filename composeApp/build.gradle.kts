import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Shared app code. Android code lives in androidMain for now; it moves to commonMain
// piece by piece, with Android-only features behind interfaces (see .claude/CMP_MIGRATION.md).
plugins {
    alias(appkit.plugins.kotlin.multiplatform)
    alias(appkit.plugins.kotlin.multiplatform.library)
    alias(appkit.plugins.compose.multiplatform)
    alias(appkit.plugins.compose.compiler)
    alias(appkit.plugins.kotlin.serialization)
    alias(appkit.plugins.ksp)
    alias(appkit.plugins.room3)
    id("org.jetbrains.kotlin.plugin.parcelize")
}

val enableComposeCompilerReports = providers.gradleProperty("openplayer.enableComposeCompilerReports")
    .getOrElse("false")
    .toBoolean()

room3 {
    schemaDirectory("$projectDir/schemas")
}

kotlin {
    android {
        // Kept equal to the old :app namespace so every existing R import still resolves.
        namespace = "io.github.raghavsatyadev.openplayer"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 30
        androidResources.enable = true
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
            freeCompilerArgs.addAll(
                "-P",
                "plugin:org.jetbrains.kotlin.parcelize:additionalAnnotation=" +
                    "io.github.raghavsatyadev.openplayer.utils.parcel.CommonParcelize",
            )
        }
        // Runs commonTest on the host JVM.
        withHostTest {}
    }

    jvmToolchain(21)

    compilerOptions {
        optIn.add("androidx.compose.material3.ExperimentalMaterial3Api")
        freeCompilerArgs.add("-Xannotation-default-target=param-property")
        freeCompilerArgs.add("-Xexpect-actual-classes")

        if (enableComposeCompilerReports) {
            val buildDir = project.layout.buildDirectory.get().asFile.absolutePath
            freeCompilerArgs.addAll(
                "-P", "plugin:androidx.compose.compiler.plugins.kotlin:reportsDestination=$buildDir/compose_compiler_reports",
                "-P", "plugin:androidx.compose.compiler.plugins.kotlin:metricsDestination=$buildDir/compose_compiler_metrics"
            )
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(appkit.bundles.compose.mp)
            // Opt-in, local-only crash and bug reports. api: the app module initializes it too.
            // AppKit (com.github.raghavsatyadev.AppKit, catalog alias `appkit`).
            api(appkit.appkit.diagnostics.core)
            api(appkit.appkit.diagnostics.ui)
            api(appkit.appkit.theme.reveal)
            api(appkit.appkit.theme.ui)
            api(appkit.appkit.ui.components)
            api(appkit.appkit.ui.motion)
            api(appkit.appkit.ui.nav3)
            api(appkit.bundles.appkit.energy)
            api(appkit.appkit.onboarding)
            implementation(appkit.appkit.core.utils)
            implementation(appkit.appkit.settings.transfer)
            implementation(appkit.appkit.tinyasr)
            implementation(appkit.compose.adaptive.mp)
            implementation(appkit.lifecycle.viewmodel.compose.mp)
            implementation(appkit.lifecycle.runtime.compose.mp)
            implementation(appkit.navigation3.runtime)
            implementation(appkit.kotlinx.coroutines.core)

            api(project.dependencies.platform(libs.koin.bom))
            api(appkit.koin.core)
            implementation(appkit.koin.compose.mp)
            implementation(appkit.koin.compose.viewmodel.mp)

            implementation(appkit.room3.runtime.mp)
            implementation(libs.androidx.room3.paging)
            implementation(libs.androidx.paging.common)
            implementation(libs.androidx.paging.compose)
            implementation(libs.androidx.datastore.preferences.core)

            api(appkit.coil.compose.mp)
            implementation(libs.coil.network.okhttp)
            implementation(libs.jaudiotagger)
            implementation(libs.vorbisjava.core)
            implementation(libs.androidx.graphics.shapes)
            implementation(libs.materialkolor.color.utilities)
            implementation(appkit.reorderable)

            // Plain JVM libraries: commonMain sees the JDK and JVM jars because Android is the only target.
            implementation(libs.retrofit)
            implementation(libs.converter.gson)
            implementation(appkit.okhttp)
            implementation(libs.logging.interceptor)
            implementation(libs.gson)
            implementation(appkit.kotlinx.serialization.json)
            implementation(libs.snakeyaml)
            implementation(appkit.kotlinx.collections.immutable)
            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.cio)
            implementation(libs.kermit)
            implementation(libs.kuromoji.ipadic)
            implementation(libs.pinyin4j.core)
            // Android has org.json in the platform.
            compileOnly(libs.org.json)
        }
        androidMain.dependencies {
            implementation(appkit.androidx.core.ktx)
            implementation(libs.androidx.documentfile)
            implementation(appkit.lifecycle.runtime)
            implementation(appkit.lifecycle.runtime.compose)
            implementation(libs.lifecycleprocess)
            implementation(appkit.androidx.activity.compose)
            implementation(project.dependencies.platform(appkit.androidx.compose.bom))
            implementation(appkit.androidx.compose.ui)
            implementation(libs.androidx.ui.graphics)
            implementation(appkit.androidx.compose.ui.tooling.preview)
            implementation(appkit.androidx.compose.material3)
            implementation(libs.androidx.compose.material3.adaptive)
            implementation(appkit.compose.constraint)
            implementation(appkit.androidx.compose.foundation)
            implementation(appkit.androidx.compose.animation)
            implementation(libs.androidx.palette.ktx)
            implementation(appkit.androidx.splashscreen)
            implementation(appkit.material)
            implementation(libs.androidx.appcompat)

            implementation(appkit.bundles.koin)
            implementation(appkit.navigation3.ui)
            implementation(appkit.lifecycle.viewmodel.navigation3)
            implementation(libs.androidx.paging.runtime)
            implementation(appkit.androidx.datastore.preferences)

            implementation(appkit.androidx.media3.exoplayer)
            implementation(libs.androidx.media3.ui)
            implementation(libs.androidx.media3.session)
            implementation(appkit.androidx.appfunctions)
            implementation(libs.androidx.media3.exoplayer.ffmpeg)
            implementation(libs.androidx.media3.exoplayer.midi)
            implementation(libs.androidx.media3.transformer)
            implementation(libs.androidx.media)
            implementation(libs.taglib)

            implementation(appkit.androidx.work.runtime)
            implementation(libs.androidx.security.crypto)
            implementation(libs.sealite)

            implementation(libs.androidx.glance)
            implementation(appkit.bundles.glance)
            implementation(libs.accompanist.drawablepainter)
            implementation(libs.accompanist.permissions)
            implementation(libs.capturable.get().let { "${it.module}:${it.versionConstraint.requiredVersion}" }) {
                exclude(group = "androidx.compose.animation")
                exclude(group = "androidx.compose.foundation")
                exclude(group = "androidx.compose.material")
                exclude(group = "androidx.compose.runtime")
                exclude(group = "androidx.compose.ui")
            }
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        // The AppFunctions compiler writes assets/openplayer_app_function_service.xml as a KSP
        // resource; the KMP library plugin doesn't package KSP resources, so add them as Java
        // resources, which land at the APK root where AssetManager finds assets/.
        androidMain {
            resources.srcDir(
                files(layout.buildDirectory.dir("generated/ksp/android/androidMain/resources"))
                    .builtBy("kspAndroidMain")
            )
        }
    }
}

compose.resources {
    packageOfResClass = "io.github.raghavsatyadev.openplayer.resources"
    publicResClass = true
}

composeCompiler {
    stabilityConfigurationFiles.add(project.layout.projectDirectory.file("compose_stability.conf"))
}

dependencies {
    add("kspAndroid", appkit.room3.compiler.mp)
    add("kspAndroid", appkit.androidx.appfunctions.compiler)
}
