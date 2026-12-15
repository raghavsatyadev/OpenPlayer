package io.github.raghavsatyadev.openplayer.presentation.onboarding

import androidx.compose.runtime.Immutable
import io.github.raghavsatyadev.appkit.onboarding.ChecklistSparkGraphic
import io.github.raghavsatyadev.appkit.onboarding.MediaPlaybackGraphic
import io.github.raghavsatyadev.appkit.onboarding.OnboardingAnswers
import io.github.raghavsatyadev.appkit.onboarding.OnboardingIcons
import io.github.raghavsatyadev.appkit.onboarding.OnboardingMedia
import io.github.raghavsatyadev.appkit.onboarding.OnboardingOption
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupItem
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupStatus
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummaryHighlight
import io.github.raghavsatyadev.appkit.onboarding.OnboardingVideoSource
import io.github.raghavsatyadev.appkit.onboarding.SparkFocusGraphic
import io.github.raghavsatyadev.appkit.onboarding.WaveMotionGraphic

/** Stable step & option IDs for OpenPlayer's adaptive branching onboarding journey. */
object OpenPlayerOnboardingIds {
    const val STEP_PRIMARY_MODE = "primary_mode"
    const val MODE_LOCAL_DEVICE = "local_device"
    const val MODE_NETWORK_STREAMING = "network_streaming"
    const val MODE_VIDEOS_LYRICS = "videos_lyrics"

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
) {
    val corePermissionsGranted: Boolean
        get() = mediaPermissionGranted && (!requiresNotificationsPermission || notificationsPermissionGranted)
}

/** Callbacks invoked directly from in-flow onboarding setup cards. */
@Immutable
data class OpenPlayerOnboardingActions(
    val onRequestMediaPermission: () -> Unit = {},
    val onRequestNotificationsPermission: () -> Unit = {},
    val onRequestCorePermissions: () -> Unit = {},
    val onOpenFolderPicker: () -> Unit = {},
    val onEnableMusicVideos: () -> Unit = {},
    val onToggleExternalLyrics: () -> Unit = {},
    val onConnectNavidrome: () -> Unit = {},
    val onConnectJellyfin: () -> Unit = {},
)

/**
 * Resolves OpenPlayer's adaptive branching onboarding sequence from [answers] and live [snapshot].
 * Every branch configures its real prerequisites in-flow before reaching the focused hero Home screen.
 */
fun buildOpenPlayerOnboardingSteps(
    answers: OnboardingAnswers,
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions,
): List<OnboardingStep> {
    val selectedMode = answers.selectedOption(OpenPlayerOnboardingIds.STEP_PRIMARY_MODE)
        ?: OpenPlayerOnboardingIds.MODE_LOCAL_DEVICE

    val choiceStep = OnboardingStep.ChoiceStep(
        id = OpenPlayerOnboardingIds.STEP_PRIMARY_MODE,
        eyebrow = "Welcome to OpenPlayer",
        title = "How do you play most?",
        subtitle = "We'll tailor setup and your home screen around what you reach for first.",
        media = OnboardingMedia.Graphic { MediaPlaybackGraphic(it) },
        options = listOf(
            OnboardingOption(
                id = OpenPlayerOnboardingIds.MODE_LOCAL_DEVICE,
                title = "Music & videos on this device",
                subtitle = "Offline audio folders, local music videos, and instant library scan",
                icon = OnboardingIcons.Play,
                badge = "Popular",
            ),
            OnboardingOption(
                id = OpenPlayerOnboardingIds.MODE_NETWORK_STREAMING,
                title = "Self-hosted Navidrome or Jellyfin",
                subtitle = "Stream your personal server library over LAN or anywhere",
                icon = OnboardingIcons.Sparkle,
            ),
            OnboardingOption(
                id = OpenPlayerOnboardingIds.MODE_VIDEOS_LYRICS,
                title = "Music videos, lyrics & gestures",
                subtitle = "Synced local videos with PiP, live lyrics, and gesture controls",
                icon = OnboardingIcons.Shield,
            ),
        ),
        primaryActionLabel = "Continue",
    )

    val setupStep = when (selectedMode) {
        OpenPlayerOnboardingIds.MODE_NETWORK_STREAMING -> buildNetworkSetupStep(snapshot, actions)
        OpenPlayerOnboardingIds.MODE_VIDEOS_LYRICS -> buildVideosLyricsSetupStep(snapshot, actions)
        else -> buildLocalSetupStep(snapshot, actions)
    }

    val walkthroughStep = buildWalkthroughStep(selectedMode)
    val readyStep = buildReadyStep(selectedMode, snapshot)

    return listOf(choiceStep, setupStep, walkthroughStep, readyStep)
}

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
        add(
            OnboardingSetupItem(
                id = "local_music_videos",
                title = "Include local music videos",
                subtitle = "Scan device videos into your library and play them seamlessly.",
                actionLabel = if (snapshot.videoAddToLibraryEnabled && snapshot.videoPermissionGranted) {
                    "Enabled"
                } else {
                    "Enable"
                },
                status = if (snapshot.videoAddToLibraryEnabled && snapshot.videoPermissionGranted) {
                    OnboardingSetupStatus.Completed
                } else {
                    OnboardingSetupStatus.Pending
                },
                required = false,
                icon = OnboardingIcons.Play,
                onAction = actions.onEnableMusicVideos,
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
    subtitle = "Sign in to Navidrome, Subsonic, or Jellyfin right here — no hunting in menus.",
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
        OnboardingSetupItem(
            id = "perm_core_streaming",
            title = "Device audio & playback controls",
            subtitle = "Required for background playback notifications and offline cached downloads.",
            actionLabel = if (snapshot.corePermissionsGranted) "Allowed" else "Allow",
            status = if (snapshot.corePermissionsGranted) {
                OnboardingSetupStatus.Completed
            } else {
                OnboardingSetupStatus.Pending
            },
            required = true,
            icon = OnboardingIcons.Shield,
            onAction = actions.onRequestCorePermissions,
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
        subtitle = "Turn on local music video matching and synced lyrics before your first track.",
        media = OnboardingMedia.Graphic { WaveMotionGraphic(it) },
        items = listOf(
            OnboardingSetupItem(
                id = "perm_core_video",
                title = "Device audio & playback controls",
                subtitle = "Required to scan your library and show active media controls.",
                actionLabel = if (snapshot.corePermissionsGranted) "Allowed" else "Allow",
                status = if (snapshot.corePermissionsGranted) {
                    OnboardingSetupStatus.Completed
                } else {
                    OnboardingSetupStatus.Pending
                },
                required = true,
                icon = OnboardingIcons.Shield,
                onAction = actions.onRequestCorePermissions,
            ),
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
            OnboardingSetupItem(
                id = "exclude_folders_video",
                title = "Exclude unwanted folders",
                subtitle = if (snapshot.excludedFoldersCount > 0) {
                    "${snapshot.excludedFoldersCount} folder(s) excluded."
                } else {
                    "Optional: skip voice notes or system audio directories."
                },
                actionLabel = if (snapshot.excludedFoldersCount > 0) "Edit" else "Pick folders",
                status = if (snapshot.excludedFoldersCount > 0) {
                    OnboardingSetupStatus.Completed
                } else {
                    OnboardingSetupStatus.Pending
                },
                required = false,
                icon = OnboardingIcons.Check,
                onAction = actions.onOpenFolderPicker,
            ),
        ),
        primaryActionLabel = "Next",
    )
}

private fun buildWalkthroughStep(selectedMode: String): OnboardingStep.WalkthroughStep {
    val highlights = when (selectedMode) {
        OpenPlayerOnboardingIds.MODE_NETWORK_STREAMING -> listOf(
            "Switch between local files, Navidrome, and Jellyfin from one clean home screen",
            "Cache favorite albums offline while keeping playback gestures identical",
            "Equalizer, ReplayGain, and Listening Stats stay tucked cleanly in the sidebar",
        )
        OpenPlayerOnboardingIds.MODE_VIDEOS_LYRICS -> listOf(
            "Swipe across the timeline to seek, or drag edges for brightness and volume",
            "Pop music videos into floating Picture-in-Picture while browsing your library",
            "Tap any synced lyric line to jump straight to that moment in the song",
        )
        else -> listOf(
            "Resume what you were playing or shuffle your library in a single tap from Home",
            "Swipe to seek, pull up synced lyrics, or switch into PiP video anytime",
            "Advanced tools like Parametric EQ, Folders, and Stats stay organized in the sidebar",
        )
    }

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
            caption = "Interactive player preview",
            fallbackGraphic = { PlayerGestureStageGraphic(it) },
        ),
        highlights = highlights,
        interactiveDemo = { InteractivePlayerGestureDemo(it) },
        primaryActionLabel = "Almost done",
    )
}

private fun buildReadyStep(
    selectedMode: String,
    snapshot: OpenPlayerOnboardingSnapshot,
): OnboardingStep.ReadyStep {
    val modeLabel = when (selectedMode) {
        OpenPlayerOnboardingIds.MODE_NETWORK_STREAMING -> "Self-hosted Navidrome / Jellyfin"
        OpenPlayerOnboardingIds.MODE_VIDEOS_LYRICS -> "Music videos, lyrics & gestures"
        else -> "Local device music & videos"
    }

    val serverSummary = when {
        snapshot.isNavidromeConnected && snapshot.isJellyfinConnected -> "Navidrome & Jellyfin connected"
        snapshot.isNavidromeConnected -> "Navidrome connected"
        snapshot.isJellyfinConnected -> "Jellyfin connected"
        else -> "Connect anytime from Home or Settings"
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
        subtitle = "Your focused home screen is configured. You can replay this guide anytime in Settings.",
        media = OnboardingMedia.Graphic { SparkFocusGraphic(it) },
        summaryItems = listOf(
            OnboardingSummaryHighlight(
                label = "Listening focus",
                value = modeLabel,
                icon = OnboardingIcons.Play,
            ),
            OnboardingSummaryHighlight(
                label = if (selectedMode == OpenPlayerOnboardingIds.MODE_NETWORK_STREAMING) "Streaming servers" else "Library & videos",
                value = if (selectedMode == OpenPlayerOnboardingIds.MODE_NETWORK_STREAMING) serverSummary else librarySummary,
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
