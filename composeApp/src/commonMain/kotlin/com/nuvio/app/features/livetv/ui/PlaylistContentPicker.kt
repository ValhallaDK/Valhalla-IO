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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.DialogButton
import com.nuvio.app.core.ui.DialogButtonStyle
import com.nuvio.app.core.ui.DialogButtons
import com.nuvio.app.core.ui.DialogSurface
import com.nuvio.app.core.ui.NuvioInputField
import com.nuvio.app.core.ui.NuvioToastController
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.LocalTvRemoteMode
import com.nuvio.app.core.ui.tvFocusRing
import com.nuvio.app.features.livetv.data.LiveTvPreferences
import com.nuvio.app.features.livetv.data.LiveTvRepository
import com.nuvio.app.features.livetv.ondemand.OnDemandRepository
import com.nuvio.app.features.livetv.ondemand.VodKind
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_cancel
import nuvio.composeapp.generated.resources.action_back
import nuvio.composeapp.generated.resources.valhalla_playlist_next
import nuvio.composeapp.generated.resources.valhalla_playlist_prioritize
import nuvio.composeapp.generated.resources.valhalla_playlist_priority_hint
import nuvio.composeapp.generated.resources.valhalla_playlist_priority_count
import nuvio.composeapp.generated.resources.valhalla_playlist_priority_clear
import nuvio.composeapp.generated.resources.valhalla_playlist_priority_up
import nuvio.composeapp.generated.resources.valhalla_playlist_priority_down
import nuvio.composeapp.generated.resources.valhalla_playlist_priority_remove
import nuvio.composeapp.generated.resources.valhalla_playlist_priority_more
import nuvio.composeapp.generated.resources.valhalla_playlist_saving
import nuvio.composeapp.generated.resources.valhalla_playlist_save_failed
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
    var priorityStep by remember(playlistId) { mutableStateOf(false) }
    var priorityKeys by remember(playlistId) { mutableStateOf(emptyList<String>()) }
    var saving by remember(playlistId) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val saveFailed = stringResource(Res.string.valhalla_playlist_save_failed)

    fun selected(entry: PlaylistContentCategory): Boolean = selection.isVisible(
        entry,
        if (entry.kind == PlaylistContentKind.LIVE) entry.id !in user.hiddenGroups
        else entry.id !in user.vodHiddenCategories,
    )

    val chosenEntries = entries.filter(::selected)
    val selectedCount = chosenEntries.size

    fun saveChoices() {
        if (saving || !ready || owner != expectedOwner) return
        val currentLiveIds = LiveTvRepository.channels.value.asSequence()
            .filter { it.sourceId == playlistId }.map { it.groupId }.toSet()
        val live = liveCategories.filter { it.id in currentLiveIds }
        val vod = vodCategories.rows
        val showLive = live.filter(::selected).mapTo(LinkedHashSet()) { it.id }
        val hideLive = live.filterNot(::selected).mapTo(LinkedHashSet()) { it.id }
        val showVod = vod.filter(::selected).mapTo(LinkedHashSet()) { it.id }
        val hideVod = vod.filterNot(::selected).mapTo(LinkedHashSet()) { it.id }
        val byKey = chosenEntries.associateBy { it.key }
        val requested = priorityKeys.mapNotNull(byKey::get)
        val livePriority = requested.filter { it.kind == PlaylistContentKind.LIVE && it.id in showLive }.map { it.id }
        val moviePriority = requested.filter { it.kind == PlaylistContentKind.MOVIE && it.id in showVod }.map { it.id }
        val seriesPriority = requested.filter { it.kind == PlaylistContentKind.SERIES && it.id in showVod }.map { it.id }
        saving = true
        scope.launch {
            try {
                // Capture the current effective order, including hidden/unranked groups.
                // All expensive catalogue/group preparation stays off the UI thread.
                val (liveOrder, vodOrder) = withContext(Dispatchers.Default) {
                    val current = LiveTvPreferences.currentUserState()
                    val settings = LiveTvPreferences.currentSettings()
                    val liveOrder = if (livePriority.isEmpty()) null else {
                        val channels = LiveTvRepository.displayChannels.value.ifEmpty { LiveTvRepository.channels.value }
                        val all = LiveTvViewState.build(
                            channels,
                            current.copy(
                                hiddenChannels = emptySet(), hiddenGroups = emptySet(),
                                hiddenPlaylists = emptySet(), favoriteGroups = emptySet(),
                            ),
                            settings.copy(parentalPin = "", showFavoritesGroup = false, showRecentGroup = false),
                            LiveTvPreferences.currentPlaylists().any { it.liveEnabled },
                        )
                        val baseline = (all.sections.filterNot { it.group.special }.map { it.group.id } +
                            live.map { it.id } + current.groupOrder).distinct()
                        prioritizePlaylistGroups(baseline, live.mapTo(LinkedHashSet()) { it.id }, livePriority)
                    }
                    val vodOrder = if (moviePriority.isEmpty() && seriesPriority.isEmpty()) null else {
                        val categories = OnDemandRepository.categories(VodKind.MOVIE) +
                            OnDemandRepository.categories(VodKind.SERIES)
                        val ranks = current.vodGroupOrder.withIndex().associate { it.value to it.index }
                        val baseline = (categories.sortedBy { ranks[it.uid] ?: Int.MAX_VALUE }.map { it.uid } +
                            vod.map { it.id } + current.vodGroupOrder).distinct()
                        val movies = vod.filter { it.kind == PlaylistContentKind.MOVIE }.mapTo(LinkedHashSet()) { it.id }
                        val series = vod.filter { it.kind == PlaylistContentKind.SERIES }.mapTo(LinkedHashSet()) { it.id }
                        prioritizePlaylistGroups(prioritizePlaylistGroups(baseline, movies, moviePriority), series, seriesPriority)
                    }
                    liveOrder to vodOrder
                }
                if (LiveTvPreferences.applyPlaylistContentVisibility(
                        playlistId, expectedOwner, showLive, hideLive, showVod, hideVod,
                        prioritizedLiveOrder = liveOrder, prioritizedVodOrder = vodOrder,
                    )) onDismiss()
                else NuvioToastController.show(saveFailed)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                NuvioToastController.show(saveFailed)
            } finally {
                saving = false
            }
        }
    }

    if (priorityStep) {
        PlaylistPriorityPicker(
            sourceName = source?.name,
            entries = chosenEntries,
            priorityKeys = priorityKeys,
            onPriorityChange = { priorityKeys = it },
            saving = saving,
            canSave = ready && owner == expectedOwner,
            onBack = { priorityStep = false },
            onSave = ::saveChoices,
        )
        return
    }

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

    val tvRemote = LocalTvRemoteMode.current
    val primaryAction = remember { FocusRequester() }
    val canContinue = ready && entries.isNotEmpty() && owner == expectedOwner && !saving
    val selectionActionFocus = primaryAction.takeIf { tvRemote && canContinue }

    DialogSurface(
        onDismissRequest = { if (!saving) onDismiss() },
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
                        TextButton(modifier = Modifier.tvFocusRing(), onClick = { selection = selection.all(true) }) {
                            Text(stringResource(Res.string.valhalla_playlist_select_all))
                        }
                        TextButton(modifier = Modifier.tvFocusRing(), onClick = { selection = selection.all(false) }) {
                            Text(stringResource(Res.string.valhalla_playlist_select_none))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(modifier = Modifier.tvFocusRing(), selected = countryMode, onClick = { countryMode = true; query = "" },
                            label = { Text(stringResource(Res.string.valhalla_playlist_countries)) })
                        FilterChip(modifier = Modifier.tvFocusRing(), selected = !countryMode, onClick = { countryMode = false; query = "" },
                            label = { Text(stringResource(Res.string.valhalla_playlist_categories)) })
                    }
                    if (!countryMode) LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(null, PlaylistContentKind.LIVE, PlaylistContentKind.MOVIE, PlaylistContentKind.SERIES)) { kind ->
                            FilterChip(modifier = Modifier.tvFocusRing(), selected = kindFilter == kind, onClick = { kindFilter = kind },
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
                        actionFocus = selectionActionFocus,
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
                        actionFocus = selectionActionFocus,
                        onToggle = { selection = selection.category(entry, !checked) },
                    )
                }
            }
        }
        DialogButtons {
            DialogButton(
                text = stringResource(if (newlyAdded) Res.string.valhalla_playlist_pick_later else Res.string.action_cancel),
                enabled = !saving,
                onClick = onDismiss,
            )
            DialogButton(
                text = stringResource(if (saving) Res.string.valhalla_playlist_saving
                    else if (selectedCount == 0) Res.string.valhalla_playlist_save_choices else Res.string.valhalla_playlist_next),
                enabled = canContinue,
                modifier = if (tvRemote) Modifier.focusRequester(primaryAction) else Modifier,
                style = DialogButtonStyle.Primary,
                onClick = { if (selectedCount > 0) priorityStep = true else saveChoices() },
            )
        }
    }
}

/** Step two only offers groups selected in step one; each media type gets its own priority. */
@Composable
private fun PlaylistPriorityPicker(
    sourceName: String?,
    entries: List<PlaylistContentCategory>,
    priorityKeys: List<String>,
    onPriorityChange: (List<String>) -> Unit,
    saving: Boolean,
    canSave: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val kinds = remember(entries) { PlaylistContentKind.entries.filter { kind -> entries.any { it.kind == kind } } }
    var kind by remember(kinds) { mutableStateOf(kinds.firstOrNull() ?: PlaylistContentKind.LIVE) }
    var query by remember { mutableStateOf("") }
    val here = entries.filter { it.kind == kind }
    val byKey = here.associateBy { it.key }
    val picked = priorityKeys.mapNotNull(byKey::get)
    val pickedKeys = picked.mapTo(HashSet()) { it.key }
    val remaining = here.filter {
        it.key !in pickedKeys && (query.isBlank() || it.title.contains(query.trim(), ignoreCase = true) ||
            it.country.contains(query.trim(), ignoreCase = true) ||
            playlistCountryAliases[it.country].orEmpty().any { alias -> alias.contains(query.trim(), ignoreCase = true) })
    }

    val tvRemote = LocalTvRemoteMode.current
    val primaryAction = remember { FocusRequester() }
    val priorityActionFocus = primaryAction.takeIf { tvRemote && canSave && !saving }

    DialogSurface(
        onDismissRequest = { if (!saving) onBack() },
        title = stringResource(Res.string.valhalla_playlist_prioritize),
        message = sourceName,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 440.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "priority-controls") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(Res.string.valhalla_playlist_priority_hint), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.nuvio.colors.textSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(kinds, key = { it.name }) { type ->
                            FilterChip(
                                modifier = Modifier.tvFocusRing(),
                                selected = kind == type,
                                enabled = !saving,
                                onClick = { kind = type; query = "" },
                                label = { Text(contentKindLabel(type)) },
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(Res.string.valhalla_playlist_priority_count, picked.size),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.weight(1f),
                        )
                        if (picked.isNotEmpty()) TextButton(
                            modifier = Modifier.tvFocusRing(),
                            onClick = { onPriorityChange(priorityKeys.filterNot { it in pickedKeys }) },
                            enabled = !saving,
                        ) { Text(stringResource(Res.string.valhalla_playlist_priority_clear)) }
                    }
                }
            }
            items(picked, key = { "picked:${it.key}" }) { entry ->
                val index = picked.indexOf(entry)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${index + 1}.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.nuvio.colors.textPrimary,
                    )
                    Text(
                        entry.title,
                        modifier = Modifier.weight(1f).padding(start = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    IconButton(modifier = Modifier.tvFocusRing(), enabled = !saving && index > 0, onClick = {
                        picked.getOrNull(index - 1)?.let {
                            onPriorityChange(swapPlaylistPriority(priorityKeys, entry.key, it.key))
                        }
                    }) { Icon(Icons.Filled.ArrowUpward, stringResource(Res.string.valhalla_playlist_priority_up)) }
                    IconButton(modifier = Modifier.tvFocusRing(), enabled = !saving && index < picked.lastIndex, onClick = {
                        picked.getOrNull(index + 1)?.let {
                            onPriorityChange(swapPlaylistPriority(priorityKeys, entry.key, it.key))
                        }
                    }) { Icon(Icons.Filled.ArrowDownward, stringResource(Res.string.valhalla_playlist_priority_down)) }
                    IconButton(modifier = Modifier.tvFocusRing(), enabled = !saving, onClick = { onPriorityChange(priorityKeys.filterNot { it == entry.key }) }) {
                        Icon(Icons.Filled.Close, stringResource(Res.string.valhalla_playlist_priority_remove))
                    }
                }
            }
            item(key = "priority-search") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(Res.string.valhalla_playlist_priority_more), style = MaterialTheme.typography.labelLarge)
                    NuvioInputField(value = query, onValueChange = { query = it },
                        placeholder = stringResource(Res.string.valhalla_playlist_search),
                        modifier = Modifier.fillMaxWidth())
                }
            }
            if (remaining.isEmpty() && query.isNotBlank()) {
                item { Text(stringResource(Res.string.valhalla_playlist_no_matches)) }
            }
            items(remaining, key = { "available:${it.key}" }) { entry ->
                ContentPickerRow(
                    title = entry.title,
                    subtitle = "${contentKindLabel(entry.kind)} · ${entry.count}",
                    state = ToggleableState.Off,
                    enabled = !saving,
                    actionFocus = priorityActionFocus,
                    onToggle = { onPriorityChange((priorityKeys + entry.key).distinct()) },
                )
            }
        }
        DialogButtons {
            DialogButton(text = stringResource(Res.string.action_back), enabled = !saving, onClick = onBack)
            DialogButton(
                text = stringResource(if (saving) Res.string.valhalla_playlist_saving else Res.string.valhalla_playlist_save_choices),
                enabled = !saving && canSave,
                modifier = if (tvRemote) Modifier.focusRequester(primaryAction) else Modifier,
                style = DialogButtonStyle.Primary,
                onClick = onSave,
            )
        }
    }
}

@Composable
internal fun ContentPickerRow(
    title: String,
    subtitle: String,
    state: ToggleableState,
    enabled: Boolean = true,
    actionFocus: FocusRequester? = null,
    onToggle: () -> Unit,
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val shortcut = if (LocalTvRemoteMode.current && actionFocus != null) {
        Modifier.focusProperties {
            // The footer is visible while the long list scrolls. A directional shortcut avoids
            // stepping through every last country/category merely to reach Next or Save.
            if (rtl) left = actionFocus else right = actionFocus
        }
    } else Modifier
    Row(
        modifier = Modifier.fillMaxWidth().then(shortcut).tvFocusRing()
            .triStateToggleable(state = state, enabled = enabled, role = Role.Checkbox, onClick = onToggle)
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
