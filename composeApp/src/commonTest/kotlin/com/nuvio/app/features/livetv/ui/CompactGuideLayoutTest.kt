package com.nuvio.app.features.livetv.ui

import androidx.compose.ui.unit.dp
import com.nuvio.app.features.livetv.model.ChannelGroup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class CompactGuideLayoutTest {
    @Test
    fun asgardPreviewOnlyUsesWideTvLayouts() {
        assertTrue(guideUsesAsgardPreview(true, true))
        assertFalse(guideUsesAsgardPreview(true, false))
        assertFalse(guideUsesAsgardPreview(false, true))
        assertFalse(guideUsesAsgardPreview(false, false))
    }

    @Test
    fun restoringClockTimeAccountsForAChangedGridStart() {
        assertEquals(500, restoredGuideScrollOffset(1_500L, 1_000L, 1f, 900))
        assertEquals(100, restoredGuideScrollOffset(1_500L, 1_400L, 1f, 900))
        assertEquals(0, restoredGuideScrollOffset(1_500L, 2_000L, 1f, 900))
        assertEquals(90, restoredGuideScrollOffset(1_500L, 1_000L, 1f, 90))
    }

    @Test
    fun landscapeFitsMoreRowsWhileRespectingDetailedAndTwoLinePreferences() {
        assertEquals(48.dp, compactGuideRowHeight(true, false, false, false))
        assertEquals(48.dp, compactGuideRowHeight(true, false, true, false))
        assertEquals(56.dp, compactGuideRowHeight(true, false, false, true))
        assertEquals(88.dp, compactGuideRowHeight(true, true, false, false))
        assertEquals(64.dp, compactGuideRowHeight(false, false, false, false))
        assertEquals(52.dp, compactGuideRowHeight(false, false, true, false))
    }

    @Test
    fun groupPickerFiltersWithoutChangingProviderOrder() {
        val groups = listOf(
            ChannelGroup("news", "Nyheder", 3),
            ChannelGroup("sport", "DK Sport", 12),
            ChannelGroup("sport2", "UK SPORT", 9),
        )
        assertEquals(groups, filterGuideGroups(groups, ""))
        assertEquals(groups, filterGuideGroups(groups, "   "))
        assertEquals(listOf(groups[1], groups[2]), filterGuideGroups(groups, " sport "))
        assertEquals(emptyList(), filterGuideGroups(groups, "film"))
    }
}
