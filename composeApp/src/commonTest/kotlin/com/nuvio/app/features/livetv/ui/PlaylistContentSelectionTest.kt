package com.nuvio.app.features.livetv.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlaylistContentSelectionTest {
    private val danishTv = PlaylistContentCategory("dk-tv", PlaylistContentKind.LIVE, "DK| DENMARK HD/RAW", 80)
    private val danishMovies = PlaylistContentCategory("movie:p:1", PlaylistContentKind.MOVIE, "[DK] Danske film", 200)
    private val danishSeries = PlaylistContentCategory("series:p:2", PlaylistContentKind.SERIES, "🇩🇰 DANMARK SERIER", 30)
    private val ukTv = PlaylistContentCategory("uk", PlaylistContentKind.LIVE, "UK| PRIME", 40)

    @Test
    fun recognizesProviderCountryPrefixesWithoutGuessingUnlabelledGroups() {
        assertEquals("DK", danishTv.country)
        assertEquals("DK", danishMovies.country)
        assertEquals("DK", danishSeries.country)
        assertEquals("GB", ukTv.country)
        assertEquals("NO", playlistCategoryCountry("NO: NORGE"))
        assertEquals("US", playlistCategoryCountry("USA - MOVIES"))
        assertEquals(UnknownPlaylistCountry, playlistCategoryCountry("4K UHD 3840P"))
        assertEquals(UnknownPlaylistCountry, playlistCategoryCountry("NO ADS"))
        assertEquals(UnknownPlaylistCountry, playlistCategoryCountry("International Sports"))
    }

    @Test
    fun aCountryChoiceDuringImportAlsoAppliesToLaterFilmAndSeriesCategories() {
        val early = PlaylistContentSelection().all(false).country("DK", true, listOf(danishTv, ukTv))
        assertTrue(early.isVisible(danishTv, true))
        assertTrue(early.isVisible(danishMovies, true))
        assertTrue(early.isVisible(danishSeries, false))
        assertFalse(early.isVisible(ukTv, true))
    }

    @Test
    fun individualCategoryOverridesAndBulkChoicesStayIndependent() {
        val entries = listOf(danishTv, danishMovies, danishSeries, ukTv)
        val chosen = PlaylistContentSelection().all(false).country("DK", true, entries)
            .category(danishMovies, false)
        assertFalse(chosen.isVisible(danishMovies, true))
        assertTrue(chosen.isVisible(danishSeries, false))
        assertFalse(chosen.isVisible(ukTv, true))
        assertTrue(chosen.country("DK", true, entries).isVisible(danishMovies, false))
        assertTrue(chosen.all(true).isVisible(ukTv, false))
    }

    @Test
    fun reopeningDoesNotChangeExistingVisibilityUnlessAChoiceIsMade() {
        val initial = PlaylistContentSelection()
        assertTrue(initial.isVisible(danishTv, true))
        assertFalse(initial.isVisible(danishMovies, false))
    }
}
