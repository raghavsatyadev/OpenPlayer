package io.github.raghavsatyadev.openplayer.app

import io.github.raghavsatyadev.openplayer.AppBuildInfo
import io.github.raghavsatyadev.openplayer.OpenPlayerApplication
import org.koin.core.module.Module

/**
 * The application entry point. Hands this module's BuildConfig and flavor-isolated update bindings
 * (`PackageApkInstaller` in `Dev`/`Git`, `NoOpAppApkInstaller` in `Prod`) to `:composeApp`.
 */
class OpenPlayerApp : OpenPlayerApplication() {
    override fun extraKoinModules(): List<Module> = listOf(variantUpdateModule)

    override fun onCreate() {
        AppBuildInfo.init(
            applicationId = BuildConfig.APPLICATION_ID,
            buildType = BuildConfig.BUILD_TYPE,
            debug = BuildConfig.DEBUG,
            versionCode = BuildConfig.VERSION_CODE,
            versionName = BuildConfig.VERSION_NAME,
            selfUpdateEnabled = BuildConfig.SELF_UPDATE_ENABLED,
            benchmarkModeAllowed = BuildConfig.BENCHMARK_MODE_ALLOWED,
        )
        super.onCreate()
    }
}
