package io.github.raghavsatyadev.openplayer.presentation.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFeature
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupItem
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupStatus
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummaryHighlight
import io.github.raghavsatyadev.appkit.onboarding.OnboardingTask
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.file_explorer_song_count
import io.github.raghavsatyadev.openplayer.resources.rounded_circle_notifications_24
import io.github.raghavsatyadev.openplayer.resources.rounded_dns_filled_24
import io.github.raghavsatyadev.openplayer.resources.rounded_folder_24
import io.github.raghavsatyadev.openplayer.resources.rounded_folder_off_filled_24
import io.github.raghavsatyadev.openplayer.resources.rounded_library_music_24
import io.github.raghavsatyadev.openplayer.resources.rounded_lyrics_24
import io.github.raghavsatyadev.openplayer.resources.rounded_movie_24
import org.jetbrains.compose.resources.vectorResource

/** Stable step IDs for OpenPlayer's setup guide. */
object OpenPlayerOnboardingIds {
    const val STEP_FEATURES = "features"
    const val STEP_MUSIC_ACCESS = "music_access"
    const val STEP_NOTIFICATIONS = "notifications"
    const val STEP_EXTRAS = "extras"
    const val STEP_SERVERS = "servers"
    const val STEP_SCAN = "scan"
    const val STEP_READY = "ready"
}

/** Where the first library scan stands. [progress] is null while the total is unknown. */
@Immutable
data class LibraryScanState(
    val phase: Phase = Phase.Idle,
    val progress: Float? = null,
    val songCount: Int = 0,
) {
    enum class Phase { Idle, Running, Done, Failed }
}

/** Live phone state the guide shows. */
@Immutable
data class OpenPlayerOnboardingSnapshot(
    val mediaPermissionGranted: Boolean = false,
    val mediaPermissionDenied: Boolean = false,
    val notificationsPermissionGranted: Boolean = true,
    val notificationsPermissionDenied: Boolean = false,
    val requiresNotificationsPermission: Boolean = false,
    val excludedFoldersCount: Int = 0,
    val videoPermissionGranted: Boolean = false,
    val videoAddToLibraryEnabled: Boolean = false,
    val videoShowInPlayerEnabled: Boolean = false,
    val externalLyricsEnabled: Boolean = false,
    val isNavidromeConnected: Boolean = false,
    val isJellyfinConnected: Boolean = false,
    val scan: LibraryScanState = LibraryScanState(),
    val isDarkTheme: Boolean = true,
) {
    val videosReady: Boolean
        get() = videoPermissionGranted && (videoAddToLibraryEnabled || videoShowInPlayerEnabled)

    /** True once there is something to play: songs on the phone or a signed-in server. */
    val hasMusic: Boolean
        get() = scan.songCount > 0 || isNavidromeConnected || isJellyfinConnected
}

/** Callbacks invoked directly from the guide's steps. */
@Immutable
data class OpenPlayerOnboardingActions(
    val onRequestMediaPermission: () -> Unit = {},
    val onRequestNotificationsPermission: () -> Unit = {},
    val onOpenAppSettings: () -> Unit = {},
    val onOpenFolderPicker: () -> Unit = {},
    val onEnableMusicVideos: () -> Unit = {},
    val onToggleExternalLyrics: () -> Unit = {},
    val onConnectNavidrome: () -> Unit = {},
    val onConnectJellyfin: () -> Unit = {},
    val onStartScan: () -> Unit = {},
    val onRetryScan: () -> Unit = {},
)

/** The phone guide: what the app does, the real setup in place, then the first library scan. */
@Composable
fun openPlayerOnboardingSteps(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
): List<OnboardingStep> = buildList {
    add(featuresStep())
    add(musicAccessStep(snapshot, actions))
    if (snapshot.requiresNotificationsPermission) add(notificationsStep(snapshot, actions))
    add(extrasStep(snapshot, actions))
    add(serversStep(snapshot, actions))
    add(
        libraryScanStep(
            scan = snapshot.scan,
            emptyMessage = "No songs on this phone yet. New files show up by themselves.",
            onStart = actions.onStartScan,
            onRetry = actions.onRetryScan,
        )
    )
    add(readyStep(snapshot))
}

@Composable
private fun featuresStep() = OnboardingStep.WalkthroughStep(
    id = OpenPlayerOnboardingIds.STEP_FEATURES,
    title = "All your music in one player",
    subtitle = "The next pages set up access and scan your songs. It takes about a minute.",
    features = listOf(
        OnboardingFeature(
            title = "Songs on this phone",
            description = "Browse by album, artist, genre or folder. Works offline.",
            icon = vectorResource(Res.drawable.rounded_library_music_24),
        ),
        OnboardingFeature(
            title = "Your own server",
            description = "Stream or download from Navidrome, Subsonic or Jellyfin.",
            icon = vectorResource(Res.drawable.rounded_dns_filled_24),
        ),
        OnboardingFeature(
            title = "Synced lyrics",
            description = "Tap a line to jump to that moment in the song.",
            icon = vectorResource(Res.drawable.rounded_lyrics_24),
        ),
        OnboardingFeature(
            title = "Music videos",
            description = "Play them in the app or in a small floating window.",
            icon = vectorResource(Res.drawable.rounded_movie_24),
        ),
    ),
)

@Composable
private fun musicAccessStep(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
) = OnboardingStep.PermissionStep(
    id = OpenPlayerOnboardingIds.STEP_MUSIC_ACCESS,
    title = "Let OpenPlayer read your music",
    subtitle = "Android asks for this before any app can see your songs.",
    granted = snapshot.mediaPermissionGranted,
    actionLabel = "Allow music access",
    onRequest = actions.onRequestMediaPermission,
    reasons = listOf(
        OnboardingFeature(
            title = "Finds songs, albums and covers",
            description = "Your files stay on this phone.",
            icon = vectorResource(Res.drawable.rounded_library_music_24),
        ),
    ),
    required = true,
    deniedMessage = if (snapshot.mediaPermissionDenied) {
        "Access was declined. If Android no longer asks, turn it on under Permissions in the app's settings."
    } else {
        null
    },
    onOpenSettings = actions.onOpenAppSettings,
)

@Composable
private fun notificationsStep(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
) = OnboardingStep.PermissionStep(
    id = OpenPlayerOnboardingIds.STEP_NOTIFICATIONS,
    title = "Show playback notifications",
    subtitle = "Optional. Music plays without this too.",
    granted = snapshot.notificationsPermissionGranted,
    actionLabel = "Allow notifications",
    onRequest = actions.onRequestNotificationsPermission,
    reasons = listOf(
        OnboardingFeature(
            title = "Controls outside the app",
            description = "Pause or skip from the notification shade, and see download progress.",
            icon = vectorResource(Res.drawable.rounded_circle_notifications_24),
        ),
    ),
    deniedMessage = if (snapshot.notificationsPermissionDenied) {
        "Notifications are off. You can turn them on later in the app's settings."
    } else {
        null
    },
    onOpenSettings = actions.onOpenAppSettings,
)

@Composable
private fun extrasStep(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
) = OnboardingStep.SetupStep(
    id = OpenPlayerOnboardingIds.STEP_EXTRAS,
    title = "Choose what goes in your library",
    subtitle = "All optional. Use any of these now, or change them later in Settings.",
    items = listOf(
        OnboardingSetupItem(
            id = "folders_exclude",
            title = "Leave folders out",
            subtitle = when (val count = snapshot.excludedFoldersCount) {
                0 -> "Keep call recordings, voice notes and ringtones out of your songs."
                1 -> "1 folder is left out."
                else -> "$count folders are left out."
            },
            actionLabel = if (snapshot.excludedFoldersCount > 0) "Edit" else "Pick folders",
            status = doneWhen(snapshot.excludedFoldersCount > 0),
            icon = vectorResource(Res.drawable.rounded_folder_off_filled_24),
            onAction = actions.onOpenFolderPicker,
        ),
        OnboardingSetupItem(
            id = "enable_music_videos",
            title = "Music videos",
            subtitle = "Adds the videos on this phone. Android asks for video access.",
            actionLabel = if (snapshot.videosReady) "On" else "Turn on",
            status = doneWhen(snapshot.videosReady),
            icon = vectorResource(Res.drawable.rounded_movie_24),
            onAction = actions.onEnableMusicVideos,
        ),
        OnboardingSetupItem(
            id = "enable_synced_lyrics",
            title = "Online lyrics",
            subtitle = "Looks up synced lyrics on LRCLIB when a song has none. Sends the title and artist.",
            actionLabel = if (snapshot.externalLyricsEnabled) "On" else "Turn on",
            status = doneWhen(snapshot.externalLyricsEnabled),
            icon = vectorResource(Res.drawable.rounded_lyrics_24),
            onAction = actions.onToggleExternalLyrics,
        ),
    ),
)

@Composable
private fun serversStep(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
) = OnboardingStep.SetupStep(
    id = OpenPlayerOnboardingIds.STEP_SERVERS,
    title = "Connect your music server",
    subtitle = "Skip this if you don't run one. You need its address and your login.",
    items = listOf(
        serverItem(
            id = "connect_navidrome",
            title = "Navidrome or Subsonic",
            connected = snapshot.isNavidromeConnected,
            onConnect = actions.onConnectNavidrome,
        ),
        serverItem(
            id = "connect_jellyfin",
            title = "Jellyfin",
            connected = snapshot.isJellyfinConnected,
            onConnect = actions.onConnectJellyfin,
        ),
    ),
)

@Composable
private fun serverItem(id: String, title: String, connected: Boolean, onConnect: () -> Unit) =
    OnboardingSetupItem(
        id = id,
        title = title,
        subtitle = if (connected) "Signed in. Its music is in your library." else "Not signed in.",
        actionLabel = if (connected) "Connected" else "Sign in",
        status = doneWhen(connected),
        icon = vectorResource(Res.drawable.rounded_dns_filled_24),
        onAction = onConnect,
    )

/** Scans in front of the user, so the app opens on a library that is already filled. */
@Composable
fun libraryScanStep(
    scan: LibraryScanState,
    emptyMessage: String,
    onStart: () -> Unit,
    onRetry: () -> Unit,
) = OnboardingStep.TaskStep(
    id = OpenPlayerOnboardingIds.STEP_SCAN,
    title = "Building your library",
    subtitle = "You can continue while this runs.",
    tasks = listOf(
        OnboardingTask(
            id = "scan",
            title = "Scan for music",
            detail = when (scan.phase) {
                LibraryScanState.Phase.Idle -> "Starting"
                LibraryScanState.Phase.Running ->
                    if (scan.songCount > 0) "${songs(scan.songCount)} so far" else "Reading your files"
                else -> null
            },
            status = when (scan.phase) {
                LibraryScanState.Phase.Idle -> OnboardingSetupStatus.Pending
                LibraryScanState.Phase.Running -> OnboardingSetupStatus.InProgress
                LibraryScanState.Phase.Done -> OnboardingSetupStatus.Completed
                LibraryScanState.Phase.Failed ->
                    OnboardingSetupStatus.NeedsAttention("The scan stopped before it finished.")
            },
            progress = scan.progress,
            actionLabel = "Try again".takeIf { scan.phase == LibraryScanState.Phase.Failed },
            onAction = onRetry,
        ),
    ),
    required = false,
    completedTitle = if (scan.songCount > 0) "${songs(scan.songCount)} found" else "Scan finished",
    completedMessage = if (scan.songCount > 0) "New files are added by themselves." else emptyMessage,
    onEnter = onStart,
)

@Composable
private fun readyStep(snapshot: OpenPlayerOnboardingSnapshot) = OnboardingStep.ReadyStep(
    id = OpenPlayerOnboardingIds.STEP_READY,
    title = when {
        snapshot.hasMusic -> "Ready to play"
        snapshot.scan.phase == LibraryScanState.Phase.Running -> "Still looking for songs"
        else -> "No songs yet"
    },
    subtitle = when {
        snapshot.hasMusic -> "Open this guide again from Settings whenever you need it."
        snapshot.scan.phase == LibraryScanState.Phase.Running -> "They show up in your library as they are found."
        snapshot.mediaPermissionGranted -> "Copy music to this phone or sign in to a server. New songs show up by themselves."
        else -> "Allow music access or sign in to a server. You can do both later from Settings."
    },
    summaryItems = listOf(
        OnboardingSummaryHighlight(
            label = "On this phone",
            value = when {
                snapshot.scan.songCount > 0 -> songs(snapshot.scan.songCount)
                snapshot.scan.phase == LibraryScanState.Phase.Running -> "Still scanning"
                else -> "No songs yet"
            },
            icon = vectorResource(Res.drawable.rounded_library_music_24),
        ),
        OnboardingSummaryHighlight(
            label = "Folders",
            value = when (val count = snapshot.excludedFoldersCount) {
                0 -> "All included"
                1 -> "1 left out"
                else -> "$count left out"
            },
            icon = vectorResource(Res.drawable.rounded_folder_24),
        ),
        OnboardingSummaryHighlight(
            label = "Music servers",
            value = listOfNotNull(
                "Navidrome".takeIf { snapshot.isNavidromeConnected },
                "Jellyfin".takeIf { snapshot.isJellyfinConnected },
            ).joinToString(" and ").ifEmpty { "None" },
            icon = vectorResource(Res.drawable.rounded_dns_filled_24),
        ),
    ),
    primaryActionLabel = if (snapshot.hasMusic) "Start listening" else "Open my library",
)

@Composable
private fun songs(count: Int): String =
    org.jetbrains.compose.resources.pluralStringResource(
        Res.plurals.file_explorer_song_count,
        count,
        count,
    )

private fun doneWhen(done: Boolean) =
    if (done) OnboardingSetupStatus.Completed else OnboardingSetupStatus.Pending
