package com.nuvio.app.features.livetv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.DialogButton
import com.nuvio.app.core.ui.DialogButtonStyle
import com.nuvio.app.core.ui.DialogButtons
import com.nuvio.app.core.ui.DialogSurface
import com.nuvio.app.core.ui.NuvioInputField
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.livetv.data.LiveTvPreferences
import com.nuvio.app.features.livetv.data.LiveTvRepository
import com.nuvio.app.features.livetv.ondemand.OnDemandRepository
import com.nuvio.app.features.livetv.ondemand.VodKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_cancel
import nuvio.composeapp.generated.resources.valhalla_playlist_choose_content
import nuvio.composeapp.generated.resources.valhalla_playlist_pick_later
import nuvio.composeapp.generated.resources.valhalla_playlist_save_choices
import nuvio.composeapp.generated.resources.valhalla_playlist_countries
import nuvio.composeapp.generated.resources.valhalla_playlist_categories
import nuvio.composeapp.generated.resources.valhalla_playlist_all
import nuvio.composeapp.generated.resources.valhalla_playlist_live
import nuvio.composeapp.generated.resources.valhalla_playlist_movies
import nuvio.composeapp.generated.resources.valhalla_playlist_series
import nuvio.composeapp.generated.resources.valhalla_playlist_select_all
import nuvio.composeapp.generated.resources.valhalla_playlist_select_none
import nuvio.composeapp.generated.resources.valhalla_playlist_search
import nuvio.composeapp.generated.resources.valhalla_playlist_loading
import nuvio.composeapp.generated.resources.valhalla_playlist_empty
import nuvio.composeapp.generated.resources.valhalla_playlist_no_matches
import nuvio.composeapp.generated.resources.valhalla_playlist_hint
import nuvio.composeapp.generated.resources.valhalla_playlist_count
import nuvio.composeapp.generated.resources.valhalla_playlist_other
import nuvio.composeapp.generated.resources.livetv_country_dk
import nuvio.composeapp.generated.resources.livetv_country_se
import nuvio.composeapp.generated.resources.livetv_country_no
import nuvio.composeapp.generated.resources.livetv_country_fi
import nuvio.composeapp.generated.resources.livetv_country_gb
import nuvio.composeapp.generated.resources.livetv_country_us
import nuvio.composeapp.generated.resources.livetv_country_de
import nuvio.composeapp.generated.resources.livetv_country_fr
import nuvio.composeapp.generated.resources.livetv_country_es
import nuvio.composeapp.generated.resources.livetv_country_it
import nuvio.composeapp.generated.resources.livetv_country_nl
import nuvio.composeapp.generated.resources.livetv_country_be
import nuvio.composeapp.generated.resources.livetv_country_ie
import nuvio.composeapp.generated.resources.livetv_country_ca
import nuvio.composeapp.generated.resources.livetv_country_au
import nuvio.composeapp.generated.resources.livetv_country_nz
import nuvio.composeapp.generated.resources.livetv_country_br
import nuvio.composeapp.generated.resources.livetv_country_mx
import nuvio.composeapp.generated.resources.livetv_country_ar
import nuvio.composeapp.generated.resources.livetv_country_za
import nuvio.composeapp.generated.resources.livetv_country_in
import nuvio.composeapp.generated.resources.livetv_country_jp
import nuvio.composeapp.generated.resources.livetv_country_kr
import org.jetbrains.compose.resources.stringResource

private data class PlaylistVodCategories(
    val rows: List<PlaylistContentCategory> = emptyList(),
    val importCompleted: Boolean = false,
)

@Composable
internal fun PlaylistContentPicker(playlistId: String, newlyAdded: Boolean, onDismiss: () -> Unit) {
    val playlists by LiveTvPreferences.playlists.collectAsStateWithLifecycle()
    val source = playlists.firstOrNull { it.id == playlistId }
        ?: LiveTvPreferences.currentPlaylists().firstOrNull { it.id == playlistId }
    val rawChannels by LiveTvRepository.channels.collectAsStateWithLifecycle()
    val liveStatus by LiveTvRepository.status.collectAsStateWithLifecycle()
    val vodStatus by OnDemandRepository.status.collectAsStateWithLifecycle()
    val vodVersion by OnDemandRepository.version.collectAsStateWithLifecycle()
    val user by LiveTvPreferences.userState.collectAsStateWithLifecycle()
    val owner by LiveTvPreferences.activeProfileGenerationFlow.collectAsStateWithLifecycle()
    val expectedOwner = remember(playlistId) { owner }
    LaunchedEffect(owner, source?.enabled) {
        if (owner != expectedOwner || source?.enabled == false) onDismiss()
    }

    val liveCategories by produceState(emptyList<PlaylistContentCategory>(), playlistId, rawChannels, source?.liveEnabled) {
        value = if (source?.liveEnabled != true) emptyList() else withContext(Dispatchers.Default) {
            val titles = linkedMapOf<String, String>()
            val counts = hashMapOf<String, Int>()
            for (channel in rawChannels) {
                if (channel.sourceId != playlistId) continue
                if (channel.groupId !in titles) titles[channel.groupId] = channel.group
                counts[channel.groupId] = (counts[channel.groupId] ?: 0) + 1
            }
            titles.map { (id, name) -> PlaylistContentCategory(id, PlaylistContentKind.LIVE, name, counts[id] ?: 0) }
        }
    }
    val vodCategories by produceState(PlaylistVodCategories(), playlistId, source?.importVod, vodVersion, vodStatus.message, vodStatus.loading) {
        if (source == null) {
            value = PlaylistVodCategories()
        } else if (!source.importVod || !source.enabled) {
            value = PlaylistVodCategories(importCompleted = true)
        } else {
            // The version changes after import; progress messages also allow the movies to
            // become selectable while the series are still being read. No new network calls.
            val complete = (LiveTvPreferences.onDemandImportTimes()[playlistId] ?: 0L) > 0L
            if (!complete && value.importCompleted) value = value.copy(importCompleted = false)
            val movies = OnDemandRepository.categories(VodKind.MOVIE)
                .filter { it.playlistId == playlistId }
                .map { PlaylistContentCategory(it.uid, PlaylistContentKind.MOVIE, it.name, it.count) }
            val series = OnDemandRepository.categories(VodKind.SERIES)
                .filter { it.playlistId == playlistId }
                .map { PlaylistContentCategory(it.uid, PlaylistContentKind.SERIES, it.name, it.count) }
            value = PlaylistVodCategories(movies + series, complete)
        }
    }
    val entries = remember(liveCategories, vodCategories.rows) { liveCategories + vodCategories.rows }
    val byCountry = remember(entries) { entries.groupBy { it.country } }
    val liveReady = source != null && (!source.liveEnabled || liveCategories.isNotEmpty() ||
        (!liveStatus.loading && (source.lastUpdatedMs > 0L || source.lastError != null)))
    val vodReady = source != null && (!source.importVod || vodCategories.importCompleted)
    val ready = liveReady && vodReady
    var selection by remember(playlistId, expectedOwner) { mutableStateOf(PlaylistContentSelection()) }
    var countryMode by remember { mutableStateOf(true) }
    var kindFilter by remember { mutableStateOf<PlaylistContentKind?>(null) }
    var query by remember { mutableStateOf("") }

    fun selected(entry: PlaylistContentCategory): Boolean = selection.isVisible(
        entry,
        if (entry.kind == PlaylistContentKind.LIVE) entry.id !in user.hiddenGroups
        else entry.id !in user.vodHiddenCategories,
    )

    val selectedCount = entries.count(::selected)
    val search = query.trim()
    val countries = byCountry.entries.sortedWith(compareBy({ it.key != "DK" }, { it.key == UnknownPlaylistCountry }, { it.key }))
    val countryQuery = search.uppercase()
    val visibleCountries = countries.filter { (code, rows) ->
        search.isBlank() || code.contains(countryQuery) || (code == UnknownPlaylistCountry && "ANDRE UKENDT OTHER UNKNOWN".contains(countryQuery)) ||
            playlistCountryAliases[code].orEmpty().any { it.contains(countryQuery) } ||
            rows.any { it.title.contains(search, ignoreCase = true) }
    }
    val visibleCategories = entries.filter {
        (kindFilter == null || it.kind == kindFilter) &&
            (search.isBlank() || it.title.contains(search, ignoreCase = true) || it.country.contains(countryQuery) ||
                playlistCountryAliases[it.country].orEmpty().any { alias -> alias.contains(countryQuery) })
    }

    DialogSurface(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.valhalla_playlist_choose_content),
        message = source?.name,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 440.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "selection-controls") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!ready) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text(stringResource(Res.string.valhalla_playlist_loading), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(stringResource(Res.string.valhalla_playlist_hint), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.nuvio.colors.textSecondary)
                    Text(stringResource(Res.string.valhalla_playlist_count, selectedCount, entries.size),
                        style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { selection = selection.all(true) }) {
                            Text(stringResource(Res.string.valhalla_playlist_select_all))
                        }
                        TextButton(onClick = { selection = selection.all(false) }) {
                            Text(stringResource(Res.string.valhalla_playlist_select_none))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = countryMode, onClick = { countryMode = true; query = "" },
                            label = { Text(stringResource(Res.string.valhalla_playlist_countries)) })
                        FilterChip(selected = !countryMode, onClick = { countryMode = false; query = "" },
                            label = { Text(stringResource(Res.string.valhalla_playlist_categories)) })
                    }
                    if (!countryMode) LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(null, PlaylistContentKind.LIVE, PlaylistContentKind.MOVIE, PlaylistContentKind.SERIES)) { kind ->
                            FilterChip(selected = kindFilter == kind, onClick = { kindFilter = kind },
                                label = { Text(contentKindLabel(kind)) })
                        }
                    }
                    NuvioInputField(
                        value = query, onValueChange = { query = it },
                        placeholder = stringResource(Res.string.valhalla_playlist_search),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (entries.isEmpty() && ready) {
                item { Text(stringResource(Res.string.valhalla_playlist_empty), style = MaterialTheme.typography.bodySmall) }
            } else if (countryMode) {
                if (entries.isNotEmpty() && visibleCountries.isEmpty()) {
                    item { Text(stringResource(Res.string.valhalla_playlist_no_matches)) }
                }
                items(visibleCountries, key = { "country:${it.key}" }) { (code, rows) ->
                    val n = rows.count(::selected)
                    ContentPickerRow(
                        title = playlistCountryLabel(code),
                        subtitle = stringResource(Res.string.valhalla_playlist_count, n, rows.size),
                        state = when (n) {
                            0 -> ToggleableState.Off
                            rows.size -> ToggleableState.On
                            else -> ToggleableState.Indeterminate
                        },
                        onToggle = { selection = selection.country(code, n != rows.size, entries) },
                    )
                }
            } else {
                if (entries.isNotEmpty() && visibleCategories.isEmpty()) {
                    item { Text(stringResource(Res.string.valhalla_playlist_no_matches)) }
                }
                items(visibleCategories, key = { it.key }) { entry ->
                    val checked = selected(entry)
                    ContentPickerRow(
                        title = entry.title,
                        subtitle = "${contentKindLabel(entry.kind)} · ${entry.count}",
                        state = if (checked) ToggleableState.On else ToggleableState.Off,
                        onToggle = { selection = selection.category(entry, !checked) },
                    )
                }
            }
        }
        DialogButtons {
            DialogButton(
                text = stringResource(if (newlyAdded) Res.string.valhalla_playlist_pick_later else Res.string.action_cancel),
                onClick = onDismiss,
            )
            DialogButton(
                text = stringResource(Res.string.valhalla_playlist_save_choices),
                enabled = ready && entries.isNotEmpty() && owner == expectedOwner,
                style = DialogButtonStyle.Primary,
                onClick = {
                    val currentLiveIds = LiveTvRepository.channels.value.asSequence()
                        .filter { it.sourceId == playlistId }.map { it.groupId }.toSet()
                    val live = liveCategories.filter { it.id in currentLiveIds }
                    val vod = vodCategories.rows
                    if (LiveTvPreferences.applyPlaylistContentVisibility(
                            playlistId, expectedOwner,
                            showLive = live.filter(::selected).mapTo(HashSet()) { it.id },
                            hideLive = live.filterNot(::selected).mapTo(HashSet()) { it.id },
                            showVod = vod.filter(::selected).mapTo(HashSet()) { it.id },
                            hideVod = vod.filterNot(::selected).mapTo(HashSet()) { it.id },
                        )) onDismiss()
                },
            )
        }
    }
}

@Composable
private fun ContentPickerRow(title: String, subtitle: String, state: ToggleableState, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().triStateToggleable(state = state, role = Role.Checkbox, onClick = onToggle)
            .padding(vertical = 5.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        TriStateCheckbox(state = state, onClick = null)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.nuvio.colors.textSecondary)
        }
    }
}

@Composable
private fun contentKindLabel(kind: PlaylistContentKind?): String = stringResource(when (kind) {
    null -> Res.string.valhalla_playlist_all
    PlaylistContentKind.LIVE -> Res.string.valhalla_playlist_live
    PlaylistContentKind.MOVIE -> Res.string.valhalla_playlist_movies
    PlaylistContentKind.SERIES -> Res.string.valhalla_playlist_series
})

@Composable
private fun playlistCountryLabel(code: String): String {
    val resource = when (code) {
        "DK" -> Res.string.livetv_country_dk
        "SE" -> Res.string.livetv_country_se
        "NO" -> Res.string.livetv_country_no
        "FI" -> Res.string.livetv_country_fi
        "GB" -> Res.string.livetv_country_gb
        "US" -> Res.string.livetv_country_us
        "DE" -> Res.string.livetv_country_de
        "FR" -> Res.string.livetv_country_fr
        "ES" -> Res.string.livetv_country_es
        "IT" -> Res.string.livetv_country_it
        "NL" -> Res.string.livetv_country_nl
        "BE" -> Res.string.livetv_country_be
        "IE" -> Res.string.livetv_country_ie
        "CA" -> Res.string.livetv_country_ca
        "AU" -> Res.string.livetv_country_au
        "NZ" -> Res.string.livetv_country_nz
        "BR" -> Res.string.livetv_country_br
        "MX" -> Res.string.livetv_country_mx
        "AR" -> Res.string.livetv_country_ar
        "ZA" -> Res.string.livetv_country_za
        "IN" -> Res.string.livetv_country_in
        "JP" -> Res.string.livetv_country_jp
        "KR" -> Res.string.livetv_country_kr
        UnknownPlaylistCountry -> Res.string.valhalla_playlist_other
        else -> null
    }
    return if (resource != null) stringResource(resource) else
        "$code · ${playlistCountryAliases[code]?.getOrNull(1)?.lowercase()?.replaceFirstChar { it.uppercase() }.orEmpty()}"
}
