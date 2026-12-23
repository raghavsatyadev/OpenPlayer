package io.github.raghavsatyadev.openplayer.app

import io.github.raghavsatyadev.openplayer.AppBuildInfo
import io.github.raghavsatyadev.openplayer.OpenPlayerApplication

/**
 * The application entry point. Its only job is to hand this module's BuildConfig to
 * :composeApp, which is a KMP library and has no BuildConfig of its own.
 */
class OpenPlayerApp : OpenPlayerApplication() {
    override fun onCreate() {
        // Before super.onCreate(), which reads AppBuildInfo, but after attachBaseContext and the
        // manifest ContentProviders: running app code in attachBaseContext crashed HotSwan builds,
        // whose runtime is only set up by its ContentProvider.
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
