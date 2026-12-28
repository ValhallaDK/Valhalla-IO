package com.nuvio.app.features.livetv.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class PlaylistContentPriorityTest {
    @Test
    fun selectedCategoriesGoFirstInTapOrderAndOtherCategoriesKeepTheirOrder() {
        assertEquals(
            listOf("dk-sport", "dk-news", "dk-movies", "dk-kids"),
            prioritizePlaylistGroups(
                listOf("dk-movies", "dk-kids", "dk-news", "dk-sport"),
                linkedSetOf("dk-movies", "dk-kids", "dk-news", "dk-sport"),
                listOf("dk-sport", "dk-news"),
            ),
        )
    }

    @Test
    fun sortingOnePlaylistDoesNotReorderOtherPlaylistsOrCustomGroups() {
        assertEquals(
            listOf("other-a", "mine-3", "custom", "mine-1", "other-b", "mine-2"),
            prioritizePlaylistGroups(
                listOf("other-a", "mine-1", "custom", "mine-2", "other-b", "mine-3"),
                linkedSetOf("mine-1", "mine-2", "mine-3"),
                listOf("mine-3"),
            ),
        )
    }

    @Test
    fun missingRanksAndDuplicateChoicesCannotInsertUnselectedGroupsAbovePriority() {
        assertEquals(
            listOf("other", "mine-3", "mine-1", "mine-2"),
            prioritizePlaylistGroups(
                listOf("other", "mine-1"),
                linkedSetOf("mine-1", "mine-2", "mine-3"),
                listOf("unknown", "mine-3", "mine-3"),
            ),
        )
    }

    @Test
    fun savingWithoutPriorityDoesNotChangeTheExistingOrder() {
        val existing = listOf("mine-1", "other")
        assertEquals(existing, prioritizePlaylistGroups(existing, setOf("mine-1", "mine-2"), emptyList()))
    }

    @Test
    fun filmAndSeriesHaveIndependentPrioritiesAndArrowsOnlySwapSelectedKeys() {
        val baseline = listOf("m1", "s1", "m2", "s2", "m3")
        val movieOrder = prioritizePlaylistGroups(baseline, setOf("m1", "m2", "m3"), listOf("m3", "m1"))
        assertEquals(listOf("m3", "s2", "m1", "s1", "m2"), prioritizePlaylistGroups(movieOrder, setOf("s1", "s2"), listOf("s2")))
        assertEquals(listOf("m3", "s1", "m1"), swapPlaylistPriority(listOf("m1", "s1", "m3"), "m1", "m3"))
    }
}
