package io.github.raghavsatyadev.openplayer.presentation.navigation

internal fun isMainRootRoute(key: Screen?): Boolean = mainRootRouteIndex(key) != null

internal fun mainRootRouteIndex(key: Screen?): Int? = key?.mainTabIndex
