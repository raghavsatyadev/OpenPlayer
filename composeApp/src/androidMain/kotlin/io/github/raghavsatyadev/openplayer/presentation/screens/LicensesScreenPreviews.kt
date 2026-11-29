package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

private val sampleLicensesContent = LicensesContent(
    notices = listOf(
        LicenseNotice(
            id = "lib-compose",
            name = "Compose Multiplatform",
            source = "JetBrains / AndroidX",
            licenseName = "Apache-2.0",
            section = "Libraries",
            category = LicenseCategory.LIBRARIES,
        ),
        LicenseNotice(
            id = "lib-media3",
            name = "AndroidX Media3",
            source = "Google",
            licenseName = "Apache-2.0",
            section = "Libraries",
            category = LicenseCategory.LIBRARIES,
        ),
        LicenseNotice(
            id = "lib-koin",
            name = "Koin Dependency Injection",
            source = "Kotzilla",
            licenseName = "Apache-2.0",
            section = "Libraries",
            category = LicenseCategory.LIBRARIES,
        ),
        LicenseNotice(
            id = "font-flex",
            name = "Google Sans Flex",
            source = "Google Fonts",
            licenseName = "OFL-1.1",
            section = "Fonts",
            category = LicenseCategory.FONTS,
        ),
    ),
    rawParagraphs = listOf(
        "OpenPlayer third-party software notices.",
        "Compose Multiplatform, Media3, and Koin are distributed under the Apache License, Version 2.0.",
    ),
    licenseTexts = emptyMap(),
)

@Preview
@Composable
private fun LicensesScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        LicensesScreenContent(content = sampleLicensesContent)
    }
}

@Preview
@Composable
private fun LicensesScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        LicensesScreenContent(content = sampleLicensesContent)
    }
}
