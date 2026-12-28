package com.nuvio.app.features.livetv.ui

import com.nuvio.app.features.livetv.model.ChannelGroup
import com.nuvio.app.features.livetv.model.ChannelPlacement

/**
 * Select a full, accessible category, never an isolated search result.
 * Prefer the current feed's own category, even if a different feed represents its
 * duplicate station there. Favorites/Recent are a fallback only for channels whose
 * actual group is not accessible. A custom placement belongs to its own custom group.
 */
internal fun guideCategoryForChannel(state: LiveTvListState, channelKey: String): LiveGroupSection? {
    val groups = state.sections.filter { !it.group.locked && it.channels.isNotEmpty() && it.group.id != ChannelGroup.ALL }
    val placement = ChannelPlacement.groupOf(channelKey)
    if (placement != null) {
        groups.firstOrNull { it.group.id == placement && it.channels.any { row -> row.key == channelKey } }
            ?.let { return it }
    } else {
        val channel = state.visible.firstOrNull { it.key == channelKey }
        if (channel != null) {
            groups.firstOrNull { it.group.id == channel.groupId && it.group.sourceId == channel.sourceId }
                ?.let { return it }
        }
    }
    fun contains(section: LiveGroupSection) = section.channels.any { it.key == channelKey }
    return groups.firstOrNull { !it.group.special && contains(it) }
        ?: groups.firstOrNull(::contains)
}
