package io.github.raghavsatyadev.openplayer.data.image.online

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CoverMatchTest {
    private data class R(val title: String, val artist: String, val ms: Long?)

    private fun pick(title: String, artist: String, ms: Long, results: List<R>): R? {
        val q = assertNotNull(CoverQuery.from(title, artist, null, ms))
        return CoverMatch.best(q, results) { Triple(it.title, it.artist, it.ms) }
    }

    @Test
    fun linkinParkUppercaseArtistMatches() {
        val results = listOf(
            R("BURN IT DOWN", "LINKIN PARK", 230259),
            R("BURN IT DOWN (Acapella)", "LINKIN PARK", 176218),
        )
        assertEquals(results[0], pick("BURN IT DOWN", "Linkin Park", 233407, results))
    }

    @Test
    fun featuredArtistMatches() {
        val results = listOf(R("California Gurls (feat. Snoop Dogg)", "Katy Perry", 234653))
        assertEquals(results[0], pick("California Gurls", "Katy Perry ft. Snoop Dogg", 234243, results))
    }

    @Test
    fun cameraClipsAreNotLookedUp() {
        assertNull(CoverQuery.from("20260312 214114", "Camera", null, 30_000L))
        assertNull(CoverQuery.from("bys", "0", null, 30_000L))
    }
}
