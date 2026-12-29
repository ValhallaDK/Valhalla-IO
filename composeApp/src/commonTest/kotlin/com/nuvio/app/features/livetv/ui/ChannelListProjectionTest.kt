package com.nuvio.app.features.livetv.ui

import com.nuvio.app.features.livetv.model.CustomGroup
import com.nuvio.app.features.livetv.model.LiveUserState
import com.nuvio.app.features.livetv.model.Reminder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class ChannelListProjectionTest {
    @Test
    fun playbackTelemetryAndVodChangesDoNotRebuildChannelGroups() {
        val user = LiveUserState(favorites = listOf("favorite"), recent = listOf("last"))
        val changed = user.copy(
            channelQuality = mapOf("favorite" to "FHD"),
            channelAudio = mapOf("favorite" to "da"),
            lastChannelKey = "favorite",
            previousChannelKey = "last",
            lastGroupId = "dk",
            reminders = listOf(Reminder("favorite", "Channel", "Show", 123L)),
            vodHiddenCategories = setOf("movie:source:group"),
            vodGroupOrder = listOf("movie:source:group"),
        )
        assertNotEquals(user, changed)
        assertEquals(user.channelListProjection(), changed.channelListProjection())
    }

    @Test
    fun allVisibilityAndPlacementInputsRemainSensitive() {
        val user = LiveUserState()
        val changes = listOf(
            user.copy(hiddenChannels = setOf("ch")),
            user.copy(hiddenGroups = setOf("group")),
            user.copy(hiddenPlaylists = setOf("playlist")),
            user.copy(lockedGroups = setOf("group")),
            user.copy(favorites = listOf("ch")), user.copy(recent = listOf("ch")),
            user.copy(channelNames = mapOf("ch" to "Name")),
            user.copy(channelLogos = mapOf("ch" to "https://example.invalid/logo.png")),
            user.copy(channelNumbers = mapOf("ch" to 12)),
            user.copy(groupNames = mapOf("group" to "Name")),
            user.copy(groupOrder = listOf("group")),
            user.copy(customGroups = listOf(CustomGroup("custom", "Group", listOf("ch")))),
            user.copy(channelOrder = mapOf("group" to listOf("ch"))),
            user.copy(channelCopies = mapOf("group" to listOf("ch"))),
            user.copy(favoriteGroups = setOf("group")),
            user.copy(ownOrderLists = setOf("group")),
        )
        changes.forEach { assertNotEquals(user.channelListProjection(), it.channelListProjection()) }
    }
}
