package io.github.raghavsatyadev.openplayer.app

import android.content.Context
import io.github.raghavsatyadev.openplayer.data.update.AppApkInstaller
import io.github.raghavsatyadev.openplayer.data.update.PackageApkInstaller
import org.koin.dsl.module

val variantUpdateModule = module {
    single<AppApkInstaller> { PackageApkInstaller(get<Context>()) }
}
