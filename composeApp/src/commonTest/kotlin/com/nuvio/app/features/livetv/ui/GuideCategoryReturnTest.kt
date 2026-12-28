package com.nuvio.app.features.livetv.ui

import com.nuvio.app.features.livetv.model.ChannelGroup
import com.nuvio.app.features.livetv.model.ChannelPlacement
import com.nuvio.app.features.livetv.model.LiveChannel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class GuideCategoryReturnTest {
    private fun channel(key: String, group: String, source: String = "p") = LiveChannel(
        key = key, sourceId = source, sourceName = source, name = key,
        tvgId = null, tvgName = null, logo = null, groupId = group, group = group,
        number = 1, url = "https://example.invalid/" + key,
    )

    private fun group(id: String, rows: List<LiveChannel>, source: String? = "p", special: Boolean = false, locked: Boolean = false) =
        LiveGroupSection(ChannelGroup(id, id, rows.size, special = special, sourceId = source, locked = locked), rows)

    @Test
    fun returnsWholeCategoryRatherThanFavoriteOrRecentlyWatched() {
        val sport = channel("tv3sport", "dk-vip")
        val dr = channel("dr1", "dk-vip")
        val news = channel("tv2news", "dk-vip")
        val vip = group("dk-vip", listOf(dr, sport, news))
        val favorites = group(ChannelGroup.FAVORITES, listOf(sport), source = null, special = true)
        val recent = group(ChannelGroup.RECENT, listOf(sport), source = null, special = true)
        val result = guideCategoryForChannel(LiveTvListState(listOf(favorites, recent, vip), visible = vip.channels), sport.key)
        assertSame(vip, result)
        assertEquals(listOf(dr, sport, news), result?.channels)
    }

    @Test
    fun selectsCorrectPlaylistEvenWhenCategoryNamesMatch() {
        val first = channel("sport-a", "p::vip", "p")
        val second = channel("sport-b", "q::vip", "q")
        val firstGroup = group("p::vip", listOf(first), "p")
        val secondGroup = group("q::vip", listOf(second), "q")
        val state = LiveTvListState(listOf(firstGroup, secondGroup), listOf(first, second))
        assertSame(secondGroup, guideCategoryForChannel(state, second.key))
    }

    @Test
    fun duplicateFeedStillResolvesOriginalCategory() {
        val feed = channel("tv3-sd", "vip")
        val representative = channel("tv3-hd", "vip")
        val vip = group("vip", listOf(representative))
        assertSame(vip, guideCategoryForChannel(LiveTvListState(listOf(vip), listOf(feed, representative)), feed.key))
    }

    @Test
    fun customCopyResolvesItsPlacementGroup() {
        val original = channel("sport", "vip")
        val placement = original.copy(key = ChannelPlacement.keyFor(original.key, "custom:sports"))
        val custom = group("custom:sports", listOf(placement), null)
        val vip = group("vip", listOf(original))
        assertSame(custom, guideCategoryForChannel(LiveTvListState(listOf(vip, custom), listOf(original)), placement.key))
    }

    @Test
    fun lockedAndUnavailableGroupsAreNeverOpened() {
        val channel = channel("locked-channel", "locked")
        val locked = group("locked", listOf(channel), locked = true)
        assertNull(guideCategoryForChannel(LiveTvListState(listOf(locked), listOf(channel)), channel.key))
        assertNull(guideCategoryForChannel(LiveTvListState(), "missing"))
    }

    @Test
    fun fallsBackToVisibleFavoriteIfOriginalGroupIsHidden() {
        val favorite = channel("favorite", "hidden")
        val favorites = group(ChannelGroup.FAVORITES, listOf(favorite), null, special = true)
        assertSame(favorites, guideCategoryForChannel(LiveTvListState(listOf(favorites)), favorite.key))
    }
}
