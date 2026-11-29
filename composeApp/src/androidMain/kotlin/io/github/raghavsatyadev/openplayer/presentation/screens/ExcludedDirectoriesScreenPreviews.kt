package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.components.FileExplorerContent
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.DirectoryEntry
import io.github.raghavsatyadev.openplayer.utils.StorageInfo
import io.github.raghavsatyadev.openplayer.utils.StorageType
import kotlinx.collections.immutable.persistentListOf
import java.io.File

private val previewStorageRoot = File("/storage/emulated/0")
private val previewDirectoryEntries = persistentListOf(
    DirectoryEntry(
        file = File("/storage/emulated/0/Music"),
        directAudioCount = 12,
        totalAudioCount = 86,
        canonicalPath = "/storage/emulated/0/Music",
        isBlocked = false,
    ),
    DirectoryEntry(
        file = File("/storage/emulated/0/Podcasts"),
        directAudioCount = 4,
        totalAudioCount = 14,
        canonicalPath = "/storage/emulated/0/Podcasts",
        isBlocked = true,
    ),
    DirectoryEntry(
        file = File("/storage/emulated/0/Recordings"),
        directAudioCount = 9,
        totalAudioCount = 9,
        canonicalPath = "/storage/emulated/0/Recordings",
        isBlocked = true,
    ),
)
private val previewStorages = persistentListOf(
    StorageInfo(
        path = previewStorageRoot,
        displayName = "Internal Storage",
        storageType = StorageType.INTERNAL,
        isRemovable = false,
    )
)

@Preview
@Composable
private fun ExcludedDirectoriesScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        FileExplorerContent(
            currentPath = previewStorageRoot,
            directoryChildren = previewDirectoryEntries,
            availableStorages = previewStorages,
            selectedStorageIndex = 0,
            isLoading = false,
            isPriming = false,
            isReady = true,
            isCurrentDirectoryResolved = true,
            isAtRoot = true,
            rootDirectory = previewStorageRoot,
            onNavigateTo = {},
            onNavigateUp = {},
            onNavigateHome = {},
            onToggleAllowed = {},
            onRefresh = {},
            onStorageSelected = {},
            onDone = {},
            onDismiss = {},
            title = "Excluded Folders",
            allFolders = previewDirectoryEntries,
        )
    }
}

@Preview
@Composable
private fun ExcludedDirectoriesScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        FileExplorerContent(
            currentPath = previewStorageRoot,
            directoryChildren = previewDirectoryEntries,
            availableStorages = previewStorages,
            selectedStorageIndex = 0,
            isLoading = false,
            isPriming = false,
            isReady = true,
            isCurrentDirectoryResolved = true,
            isAtRoot = true,
            rootDirectory = previewStorageRoot,
            onNavigateTo = {},
            onNavigateUp = {},
            onNavigateHome = {},
            onToggleAllowed = {},
            onRefresh = {},
            onStorageSelected = {},
            onDone = {},
            onDismiss = {},
            title = "Excluded Folders",
            allFolders = previewDirectoryEntries,
        )
    }
}
