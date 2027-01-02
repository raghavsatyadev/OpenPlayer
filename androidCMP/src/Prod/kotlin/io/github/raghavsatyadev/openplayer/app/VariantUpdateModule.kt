package io.github.raghavsatyadev.openplayer.app

import io.github.raghavsatyadev.openplayer.data.update.AppApkInstaller
import io.github.raghavsatyadev.openplayer.data.update.NoOpAppApkInstaller
import org.koin.dsl.module

val variantUpdateModule = module {
    single<AppApkInstaller> { NoOpAppApkInstaller }
}
