import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.preferences.UserPreferencesRepository
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun DelimiterConfigScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        DelimiterConfigScreenContent(
            artistDelimiters = UserPreferencesRepository.DEFAULT_ARTIST_DELIMITERS,
        )
    }
}

@Preview
@Composable
private fun DelimiterConfigScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        DelimiterConfigScreenContent(
            artistDelimiters = listOf("/", ";", ",", "&", "|"),
        )
    }
}
