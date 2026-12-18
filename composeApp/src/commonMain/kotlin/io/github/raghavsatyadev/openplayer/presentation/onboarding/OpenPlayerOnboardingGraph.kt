package io.github.raghavsatyadev.openplayer.presentation.onboarding

import androidx.compose.runtime.Immutable
import io.github.raghavsatyadev.appkit.onboarding.ChecklistSparkGraphic
import io.github.raghavsatyadev.appkit.onboarding.MediaPlaybackGraphic
import io.github.raghavsatyadev.appkit.onboarding.OnboardingIcons
import io.github.raghavsatyadev.appkit.onboarding.OnboardingMedia
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupItem
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupStatus
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummaryHighlight
import io.github.raghavsatyadev.appkit.onboarding.OnboardingVideoSource
import io.github.raghavsatyadev.appkit.onboarding.SparkFocusGraphic
import io.github.raghavsatyadev.appkit.onboarding.WaveMotionGraphic

/** Stable step IDs for OpenPlayer's onboarding journey. */
object OpenPlayerOnboardingIds {
    const val STEP_FEATURES = "features"
    const val STEP_SETUP_LOCAL = "setup_local"
    const val STEP_SETUP_NETWORK = "setup_network"
    const val STEP_SETUP_VIDEOS_LYRICS = "setup_videos_lyrics"
    const val STEP_WALKTHROUGH = "player_walkthrough"
    const val STEP_READY = "ready"
}

/** Live prerequisite state observed by the adaptive onboarding graph. */
@Immutable
data class OpenPlayerOnboardingSnapshot(
    val mediaPermissionGranted: Boolean = false,
    val notificationsPermissionGranted: Boolean = true,
    val requiresNotificationsPermission: Boolean = false,
    val excludedFoldersCount: Int = 0,
    val videoPermissionGranted: Boolean = false,
    val videoAddToLibraryEnabled: Boolean = false,
    val videoShowInPlayerEnabled: Boolean = false,
    val externalLyricsEnabled: Boolean = false,
    val isNavidromeConnected: Boolean = false,
    val isJellyfinConnected: Boolean = false,
    val isDarkTheme: Boolean = true,
)

/** Callbacks invoked directly from in-flow onboarding setup cards. */
@Immutable
data class OpenPlayerOnboardingActions(
    val onRequestMediaPermission: () -> Unit = {},
    val onRequestNotificationsPermission: () -> Unit = {},
    val onOpenFolderPicker: () -> Unit = {},
    val onEnableMusicVideos: () -> Unit = {},
    val onToggleExternalLyrics: () -> Unit = {},
    val onConnectNavidrome: () -> Unit = {},
    val onConnectJellyfin: () -> Unit = {},
)

/**
 * Resolves OpenPlayer's onboarding sequence from the live [snapshot]. Every feature is included, so
 * everyone sees the same steps; only the permissions are required.
 */
fun buildOpenPlayerOnboardingSteps(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
): List<OnboardingStep> = listOf(
    buildFeaturesStep(),
    buildLocalSetupStep(snapshot, actions),
    buildNetworkSetupStep(snapshot, actions),
    buildVideosLyricsSetupStep(snapshot, actions),
    buildWalkthroughStep(),
    buildReadyStep(snapshot),
)

private fun buildFeaturesStep() = OnboardingStep.WalkthroughStep(
    id = OpenPlayerOnboardingIds.STEP_FEATURES,
    eyebrow = "Welcome to OpenPlayer",
    title = "All your music in one player",
    subtitle = "Everything below is included. Next, a short setup.",
    media = OnboardingMedia.Graphic { MediaPlaybackGraphic(it) },
    highlights = listOf(
        "Plays the songs and music videos on this device, offline",
        "Streams from your own Navidrome, Subsonic or Jellyfin server",
        "Synced lyrics, picture-in-picture video and gesture controls",
    ),
    primaryActionLabel = "Continue",
)

private fun buildLocalSetupStep(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
): OnboardingStep.SetupStep {
    val items = buildList {
        add(
            OnboardingSetupItem(
                id = "perm_audio",
                title = "Audio library access",
                subtitle = "Needed to scan your songs, albums, and folders on this device.",
                actionLabel = if (snapshot.mediaPermissionGranted) "Allowed" else "Allow",
                status = if (snapshot.mediaPermissionGranted) {
                    OnboardingSetupStatus.Completed
                } else {
                    OnboardingSetupStatus.Pending
                },
                required = true,
                icon = OnboardingIcons.Shield,
                onAction = actions.onRequestMediaPermission,
            )
        )
        if (snapshot.requiresNotificationsPermission) {
            add(
                OnboardingSetupItem(
                    id = "perm_notifications",
                    title = "Playback controls & notifications",
                    subtitle = "Shows lock-screen transport controls and background sync progress.",
                    actionLabel = if (snapshot.notificationsPermissionGranted) "Allowed" else "Allow",
                    status = if (snapshot.notificationsPermissionGranted) {
                        OnboardingSetupStatus.Completed
                    } else {
                        OnboardingSetupStatus.Pending
                    },
                    required = true,
                    icon = OnboardingIcons.Check,
                    onAction = actions.onRequestNotificationsPermission,
                )
            )
        }
        add(
            OnboardingSetupItem(
                id = "folders_exclude",
                title = "Exclude unwanted folders",
                subtitle = if (snapshot.excludedFoldersCount > 0) {
                    "${snapshot.excludedFoldersCount} folder(s) excluded from library scans."
                } else {
                    "Hide call recordings, WhatsApp voice notes, or ringtones."
                },
                actionLabel = if (snapshot.excludedFoldersCount > 0) "Edit" else "Pick folders",
                status = if (snapshot.excludedFoldersCount > 0) {
                    OnboardingSetupStatus.Completed
                } else {
                    OnboardingSetupStatus.Pending
                },
                required = false,
                icon = OnboardingIcons.Sparkle,
                onAction = actions.onOpenFolderPicker,
            )
        )
    }

    return OnboardingStep.SetupStep(
        id = OpenPlayerOnboardingIds.STEP_SETUP_LOCAL,
        eyebrow = "Local Library Setup",
        title = "Grant access & pick folders",
        subtitle = "Set up permissions and folder filters once so your first scan stays clean.",
        media = OnboardingMedia.Graphic { ChecklistSparkGraphic(it) },
        items = items,
        primaryActionLabel = "Next",
    )
}

private fun buildNetworkSetupStep(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
): OnboardingStep.SetupStep = OnboardingStep.SetupStep(
    id = OpenPlayerOnboardingIds.STEP_SETUP_NETWORK,
    eyebrow = "Self-Hosted Servers",
    title = "Connect your media server",
    subtitle = "Optional. Sign in to one or both now, or later from Settings.",
    media = OnboardingMedia.Graphic { ServerStreamBridgeGraphic(it) },
    items = listOf(
        OnboardingSetupItem(
            id = "connect_navidrome",
            title = "Navidrome / Subsonic server",
            subtitle = if (snapshot.isNavidromeConnected) {
                "Connected and ready to stream."
            } else {
                "Enter your server URL and credentials to stream your library."
            },
            actionLabel = if (snapshot.isNavidromeConnected) "Connected" else "Connect",
            status = if (snapshot.isNavidromeConnected) {
                OnboardingSetupStatus.Completed
            } else {
                OnboardingSetupStatus.Pending
            },
            required = false,
            icon = OnboardingIcons.Play,
            onAction = actions.onConnectNavidrome,
        ),
        OnboardingSetupItem(
            id = "connect_jellyfin",
            title = "Jellyfin server",
            subtitle = if (snapshot.isJellyfinConnected) {
                "Connected and ready to stream."
            } else {
                "Stream albums, playlists, and cached tracks from Jellyfin."
            },
            actionLabel = if (snapshot.isJellyfinConnected) "Connected" else "Connect",
            status = if (snapshot.isJellyfinConnected) {
                OnboardingSetupStatus.Completed
            } else {
                OnboardingSetupStatus.Pending
            },
            required = false,
            icon = OnboardingIcons.Sparkle,
            onAction = actions.onConnectJellyfin,
        ),
    ),
    primaryActionLabel = "Next",
)

private fun buildVideosLyricsSetupStep(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
): OnboardingStep.SetupStep {
    val videoReady = snapshot.videoPermissionGranted &&
        (snapshot.videoAddToLibraryEnabled || snapshot.videoShowInPlayerEnabled)
    return OnboardingStep.SetupStep(
        id = OpenPlayerOnboardingIds.STEP_SETUP_VIDEOS_LYRICS,
        eyebrow = "Videos & Lyrics",
        title = "Tune video, PiP & lyrics",
        subtitle = "Optional. Turn on either or both now, or later in Settings.",
        media = OnboardingMedia.Graphic { WaveMotionGraphic(it) },
        items = listOf(
            OnboardingSetupItem(
                id = "enable_music_videos",
                title = "Music videos & PiP playback",
                subtitle = "Grant video access so local music videos match tracks and pop into PiP.",
                actionLabel = if (videoReady) "Enabled" else "Enable",
                status = if (videoReady) {
                    OnboardingSetupStatus.Completed
                } else {
                    OnboardingSetupStatus.Pending
                },
                required = false,
                icon = OnboardingIcons.Play,
                onAction = actions.onEnableMusicVideos,
            ),
            OnboardingSetupItem(
                id = "enable_synced_lyrics",
                title = "Online synced lyrics",
                subtitle = "Automatically fetch time-synced lyrics when embedded lyrics are missing.",
                actionLabel = if (snapshot.externalLyricsEnabled) "On" else "Turn on",
                status = if (snapshot.externalLyricsEnabled) {
                    OnboardingSetupStatus.Completed
                } else {
                    OnboardingSetupStatus.Pending
                },
                required = false,
                icon = OnboardingIcons.Sparkle,
                onAction = actions.onToggleExternalLyrics,
            ),
        ),
        primaryActionLabel = "Next",
    )
}

private fun buildWalkthroughStep(): OnboardingStep.WalkthroughStep {
    return OnboardingStep.WalkthroughStep(
        id = OpenPlayerOnboardingIds.STEP_WALKTHROUGH,
        eyebrow = "Player Controls",
        title = "Gestures, lyrics & PiP",
        subtitle = "Try the controls below — everything else stays out of your way.",
        media = OnboardingMedia.Video(
            source = OnboardingVideoSource(
                uri = "openplayer://walkthrough/gestures",
                title = "Swipe to seek · Lyrics · PiP",
                subtitle = "Interactive storyboard preview",
                durationLabel = "0:15",
            ),
            fallbackGraphic = { PlayerGestureStageGraphic(it) },
        ),
        highlights = listOf(
            "Swipe across the timeline to seek, or drag the edges for brightness and volume",
            "Tap any synced lyric line to jump to that moment in the song",
            "Equalizer, Folders and Stats are in the sidebar",
        ),
        interactiveDemo = { InteractivePlayerGestureDemo(it) },
        primaryActionLabel = "Almost done",
    )
}

private fun buildReadyStep(snapshot: OpenPlayerOnboardingSnapshot): OnboardingStep.ReadyStep {
    val serverSummary = when {
        snapshot.isNavidromeConnected && snapshot.isJellyfinConnected -> "Navidrome & Jellyfin connected"
        snapshot.isNavidromeConnected -> "Navidrome connected"
        snapshot.isJellyfinConnected -> "Jellyfin connected"
        else -> "Connect anytime from Settings"
    }

    val librarySummary = buildString {
        append(if (snapshot.excludedFoldersCount > 0) "${snapshot.excludedFoldersCount} folder(s) excluded" else "All music folders included")
        if (snapshot.videoAddToLibraryEnabled && snapshot.videoPermissionGranted) {
            append(" · Videos on")
        }
    }

    return OnboardingStep.ReadyStep(
        id = OpenPlayerOnboardingIds.STEP_READY,
        eyebrow = "All Set!",
        title = "Ready to press play",
        subtitle = "Your library is set up. You can replay this guide anytime in Settings.",
        media = OnboardingMedia.Graphic { SparkFocusGraphic(it) },
        summaryItems = listOf(
            OnboardingSummaryHighlight(
                label = "Library & videos",
                value = librarySummary,
                icon = OnboardingIcons.Play,
            ),
            OnboardingSummaryHighlight(
                label = "Streaming servers",
                value = serverSummary,
                icon = OnboardingIcons.Sparkle,
            ),
            OnboardingSummaryHighlight(
                label = "Appearance",
                value = if (snapshot.isDarkTheme) "Dark theme" else "Light theme",
                icon = OnboardingIcons.Check,
            ),
        ),
        primaryActionLabel = "Start Listening",
    )
}
