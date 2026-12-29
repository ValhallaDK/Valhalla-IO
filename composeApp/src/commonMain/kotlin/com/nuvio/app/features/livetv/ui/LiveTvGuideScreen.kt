package com.nuvio.app.features.livetv.ui

import com.nuvio.app.core.ui.LocalTvRemoteMode
import com.nuvio.app.core.ui.LocalScreenActive
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.withFrameNanos

import com.nuvio.app.core.ui.tvFocusRing

import nuvio.composeapp.generated.resources.livetv_guide_filtered
import com.nuvio.app.features.livetv.record.matchesGuideAiring
import com.nuvio.app.features.livetv.record.optionalGuideDetails
import com.nuvio.app.features.livetv.model.descriptionText
import com.nuvio.app.features.livetv.model.subTitle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import coil3.compose.AsyncImage
import com.nuvio.app.core.ui.NuvioInputField
import com.nuvio.app.core.ui.NuvioProgressBar
import nuvio.composeapp.generated.resources.livetv_search_hint
import nuvio.composeapp.generated.resources.livetv_guide_search_channels
import nuvio.composeapp.generated.resources.livetv_guide_search_shows
import nuvio.composeapp.generated.resources.livetv_guide_search_type_more
import nuvio.composeapp.generated.resources.livetv_guide_search_no_shows
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.Chip
import com.nuvio.app.core.ui.DialogButton
import com.nuvio.app.core.ui.DialogButtonStyle
import com.nuvio.app.core.ui.DialogButtons
import com.nuvio.app.core.ui.DialogOption
import com.nuvio.app.core.ui.DialogSurface
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioSafeBottomPadding
import com.nuvio.app.features.livetv.data.LiveTvRepository
import com.nuvio.app.features.livetv.model.ChannelGroup
import com.nuvio.app.features.livetv.model.EpgProgram
import com.nuvio.app.features.livetv.data.CatchupUrlBuilder
import com.nuvio.app.features.livetv.model.LiveChannel
import com.nuvio.app.features.livetv.model.GuideQuality
import com.nuvio.app.features.livetv.model.LiveTvSettings
import com.nuvio.app.features.livetv.model.LiveTvClock
import com.nuvio.app.features.livetv.model.GuideCoverage
import com.nuvio.app.features.livetv.model.GuideCoverageFilter
import com.nuvio.app.features.livetv.model.guideCoverage
import com.nuvio.app.features.livetv.model.isGuidePlaceholder
import com.nuvio.app.features.livetv.player.LiveTvCatchup
import com.nuvio.app.features.livetv.record.LiveTvRecordingScheduler
import com.nuvio.app.features.livetv.reminders.LiveTvReminders
import com.nuvio.app.features.livetv.calendar.CalendarRepository
import com.nuvio.app.features.livetv.calendar.CalendarSources
import com.nuvio.app.features.livetv.model.Reminder
import com.nuvio.app.features.livetv.data.LiveTvPreferences
import com.nuvio.app.core.ui.NuvioToastController
import kotlinx.coroutines.CancellationException
import com.nuvio.app.features.livetv.sports.SportsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.livetv_guide_check_action
import nuvio.composeapp.generated.resources.action_close
import nuvio.composeapp.generated.resources.action_back
import nuvio.composeapp.generated.resources.valhalla_guide_categories
import nuvio.composeapp.generated.resources.valhalla_guide_search_categories
import nuvio.composeapp.generated.resources.valhalla_guide_no_categories
import nuvio.composeapp.generated.resources.action_play
import nuvio.composeapp.generated.resources.livetv_guide
import nuvio.composeapp.generated.resources.livetv_guide_all
import nuvio.composeapp.generated.resources.livetv_guide_event_estimated_end
import nuvio.composeapp.generated.resources.livetv_guide_event_schedule
import nuvio.composeapp.generated.resources.livetv_guide_filter_empty
import nuvio.composeapp.generated.resources.livetv_guide_filter_guide_unavailable
import nuvio.composeapp.generated.resources.livetv_guide_filter_loading_guide
import nuvio.composeapp.generated.resources.livetv_guide_filter_loading_languages
import nuvio.composeapp.generated.resources.livetv_guide_filters
import nuvio.composeapp.generated.resources.livetv_guide_no_info
import nuvio.composeapp.generated.resources.livetv_guide_now
import nuvio.composeapp.generated.resources.livetv_rec_cancel
import nuvio.composeapp.generated.resources.livetv_rec_record
import nuvio.composeapp.generated.resources.livetv_rec_series
import nuvio.composeapp.generated.resources.livetv_rec_series_new_only
import nuvio.composeapp.generated.resources.livetv_replay
import nuvio.composeapp.generated.resources.livetv_remind_me
import nuvio.composeapp.generated.resources.livetv_find_in_nuvio
import nuvio.composeapp.generated.resources.livetv_fix_match
import nuvio.composeapp.generated.resources.livetv_fix_match_guide_scope
import nuvio.composeapp.generated.resources.livetv_find_in_nuvio_finding
import nuvio.composeapp.generated.resources.livetv_find_in_nuvio_pick
import nuvio.composeapp.generated.resources.livetv_reminder_set
import nuvio.composeapp.generated.resources.livetv_ui_groups
import nuvio.composeapp.generated.resources.livetv_watch_from_start
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val PortraitChannelColumnWidth = 92.dp
private val WideChannelColumnWidth = 144.dp
private val RowGap = 4.dp
private val HourWidth = 240.dp
private const val HOUR_MS = 60L * 60L * 1000L
private const val SLOT_MS = 30L * 60L * 1000L

/** Asgard: charcoal/navy surfaces and ice-blue branding, independent of the selected app theme. */
@Composable
private fun guideAccentColor(): Color =
    if (MaterialTheme.nuvio.colors.background.luminance() > 0.5f) Color(0xFF145D9F) else Color(0xFF79C7FF)

@Composable
private fun guideBackgroundColor(): Color =
    if (MaterialTheme.nuvio.colors.background.luminance() > 0.5f) MaterialTheme.nuvio.colors.background else Color(0xFF0B1018)

@Composable
private fun guideSurfaceColor(): Color =
    if (MaterialTheme.nuvio.colors.background.luminance() > 0.5f) MaterialTheme.nuvio.colors.surface else Color(0xFF171F2A)

@Composable
private fun guideChannelColor(): Color =
    if (MaterialTheme.nuvio.colors.background.luminance() > 0.5f) MaterialTheme.nuvio.colors.surfaceCard else Color(0xFF111923)

/** The preview uses existing programme data only and appears after a short, stable TV focus. */
internal fun guideUsesAsgardPreview(wideGuide: Boolean, television: Boolean): Boolean = wideGuide && television

internal fun compactGuideRowHeight(wideGuide: Boolean, detailed: Boolean, compact: Boolean, twoLineNames: Boolean): Dp = when {
    detailed -> 88.dp
    wideGuide && twoLineNames -> 56.dp
    wideGuide -> 48.dp
    compact && !twoLineNames -> 52.dp
    else -> 64.dp
}

/** Retain clock time when the new guide window starts at a different hour. */
internal fun restoredGuideScrollOffset(
    viewportMs: Long,
    gridStartMs: Long,
    pxPerMs: Float,
    maxScrollPx: Int,
): Int = (((viewportMs - gridStartMs).coerceAtLeast(0L)) * pxPerMs).toInt()
    .coerceIn(0, maxScrollPx.coerceAtLeast(0))

/**
 * The TV guide: a time grid, channels down the side, hours across. Tap a show for its details,
 * a channel's logo to play it; "Now" jumps the grid back to the current time.
 */
@Composable
fun LiveTvGuideScreen(
    onBack: () -> Unit,
    onPlayChannel: (LiveChannel, nowTitle: String?) -> Unit,
    modifier: Modifier = Modifier,
    /** Replay a show from the provider's catch-up (a past show, or the one on now from its start). */
    onPlayCatchup: (LiveChannel, EpgProgram) -> Unit = { _, _ -> },
    /** Find in Nuvio: the show's movie or series page ("movie"/"series", TMDB id, name). */
    onOpenTitle: ((type: String, tmdbId: Int, title: String) -> Unit)? = null,
    initialChannelKey: String? = null,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        LiveTvGuideContent(
            onBack = onBack,
            onPlayChannel = onPlayChannel,
            onPlayCatchup = onPlayCatchup,
            onOpenTitle = onOpenTitle,
            initialChannelKey = initialChannelKey,
            wideGuide = maxWidth >= 500.dp && maxWidth > maxHeight,
        )
    }
}

@Composable
private fun LiveTvGuideContent(
    onBack: () -> Unit,
    onPlayChannel: (LiveChannel, String?) -> Unit,
    onPlayCatchup: (LiveChannel, EpgProgram) -> Unit,
    onOpenTitle: ((String, Int, String) -> Unit)?,
    wideGuide: Boolean,
    initialChannelKey: String?,
) {
    val tokens = MaterialTheme.nuvio
    val channelColumnWidth = if (wideGuide) WideChannelColumnWidth else PortraitChannelColumnWidth
    val rulerHeight = if (wideGuide) 30.dp else 34.dp
    val rowGap = if (wideGuide) 2.dp else RowGap
    val state by remember {
        LiveTvRepository.ensureLoaded()
        LiveTvViewState.list
    }.collectAsStateWithLifecycle()
    val generation by LiveTvRepository.guideGeneration.collectAsStateWithLifecycle()
    val settings by LiveTvPreferences.settings.collectAsStateWithLifecycle()
    val now by rememberLiveTvScreenClock()
    val playlists by LiveTvPreferences.playlists.collectAsStateWithLifecycle()
    val renameSources = remember(playlists) { playlists.associateBy { it.id } }
    val savedPlaylist by PlaylistFilter.selected.collectAsStateWithLifecycle()
    val allSections = remember(state.sections) { state.sections.filter { it.channels.isNotEmpty() } }
    val playlistGroupCounts = remember(allSections, playlists) {
        val counts = allSections.groupingBy { it.group.sourceId }.eachCount()
        playlists.mapNotNull { p ->
            val n = counts[p.id] ?: 0
            if (n > 0) p to n else null
        }
    }
    val playlistChoices = playlistGroupCounts.map { (p, n) -> PlaylistChoice(p.id, p.name, pluralStringResource(Res.plurals.livetv_ui_groups, n, n)) }
    // Resolve against all accessible groups before applying the current playlist filter.
    // The request is one-shot: ordinary Back and later category changes keep their own state.
    var initialCategoryHandled by rememberSaveable(initialChannelKey) { mutableStateOf(false) }
    val requestedSection = remember(state, initialChannelKey, initialCategoryHandled) {
        if (initialCategoryHandled || initialChannelKey == null) null
        else guideCategoryForChannel(state, initialChannelKey)
    }
    val filteredPlaylistId = PlaylistFilter.effective(savedPlaylist, playlistChoices.map { it.id })
    val targetPlaylistId = requestedSection?.group?.sourceId
    val playlistId = if (filteredPlaylistId != null && targetPlaylistId != null) targetPlaylistId else filteredPlaylistId
    // Playlists with nothing in the guide because they're hidden: shown dimmed in the menu (not ones whose groups are only locked).
    val hiddenPlaylists = rememberHiddenPlaylists(playlists, remember(state.sections) { state.sections.mapNotNullTo(HashSet()) { it.group.sourceId } })
    val sections = remember(playlistId, allSections) {
        if (playlistId == null) allSections else allSections.filter { it.group.sourceId == null || it.group.sourceId == playlistId }
    }
    // Saved, so backing out of a channel returns to the same group and spot in the guide.
    val profile by LiveTvPreferences.activeProfile.collectAsStateWithLifecycle()
    val allowAll = settings.showAllChannelsGroup || sections.isEmpty()
    var groupChoice by rememberSaveable(profile) {
        mutableStateOf(LiveTvPreferences.currentUserState().lastGroupId.takeIf { settings.rememberLastGroup })
    }
    val selectedGroupId = if (sections.isEmpty()) ChannelGroup.ALL else
        (requestedSection?.group?.id ?: groupChoice).takeUnless { it == ChannelGroup.ALL && !allowAll }
    fun selectGroup(id: String) {
        groupChoice = id
        if (settings.rememberLastGroup) LiveTvPreferences.setLastGroup(id)
    }
    val selected = sections.firstOrNull { it.group.id == selectedGroupId } ?: sections.firstOrNull()
    LaunchedEffect(requestedSection?.group?.id, targetPlaylistId) {
        val target = requestedSection ?: return@LaunchedEffect
        if (filteredPlaylistId != null && targetPlaylistId != null && filteredPlaylistId != targetPlaylistId) {
            PlaylistFilter.select(targetPlaylistId)
        }
        selectGroup(target.group.id)
        initialCategoryHandled = true
    }
    var showCategories by rememberSaveable { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    // Back from search: closes it, back to the group you were in (not out of Live TV).
    com.nuvio.app.core.ui.PlatformBackHandler(enabled = searching) { searching = false; query = "" }
    val playlistChannels = remember(state.visible, playlistId) {
        if (playlistId == null) state.visible else state.visible.filter { it.sourceId == playlistId }
    }
    // Search: channels by name, or every airing of a show in the guide.
    var searchShows by rememberSaveable { mutableStateOf(false) }
    val eligibleChannels = when {
        searching && query.isNotBlank() -> remember(playlistChannels, query) { LiveTvViewState.search(playlistChannels, query) }
        selectedGroupId == ChannelGroup.ALL -> remember(state, playlistChannels) { state.guideRows(playlistChannels) }
        else -> selected?.channels.orEmpty()
    }

    var showFilters by rememberSaveable { mutableStateOf(false) }
    val savedFilterSelection by LiveTvGuideFilters.selection.collectAsStateWithLifecycle()
    // Show the entire selected category on this visit. Do not overwrite the user's synced
    // filter settings just because they returned from a live channel.
    var showFullCategory by rememberSaveable(initialChannelKey) { mutableStateOf(initialChannelKey != null) }
    val filterSelection = if (showFullCategory) GuideFilterSelection() else savedFilterSelection
    val (language, includeUnknown, coverageFilter) = filterSelection
    val languageActive = language != null || !includeUnknown
    val coverageActive = coverageFilter != GuideCoverageFilter.ALL
    val rawChannels by LiveTvRepository.channels.collectAsStateWithLifecycle()
    val languagesByKey = rememberGuideChannelLanguages(rawChannels, state, enabled = showFilters || languageActive)
    val languageChannels = remember(eligibleChannels, languagesByKey, language, includeUnknown) {
        if (!languageActive) eligibleChannels else languagesByKey?.let { known ->
            eligibleChannels.filter { channel ->
                val labels = known[channel.key]
                if (labels == null) includeUnknown else language == null || language in labels
            }
        }.orEmpty()
    }

    // The grid goes back as far as the "Guide hours back" setting (so catch-up shows can be
    // picked from it) and 24 hours ahead of now.
    val pastHours = settings.epgPastHours.coerceAtLeast(1)
    val gridStart = remember(now / HOUR_MS, pastHours) { (now / SLOT_MS) * SLOT_MS - pastHours * HOUR_MS }
    val gridEnd = (now / SLOT_MS) * SLOT_MS + 24 * HOUR_MS
    val listState = rememberLazyListState()
    val hScroll = rememberScrollState()
    // Save an absolute clock position, not just pixels relative to a moving programme window.
    var playbackViewportMs by rememberSaveable(profile) { mutableStateOf<Long?>(null) }
    var playbackTopChannelKey by rememberSaveable(profile) { mutableStateOf<String?>(null) }
    var playbackTopChannelOffset by rememberSaveable(profile) { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val television = LocalTvRemoteMode.current
    val guideFocus = remember { FocusRequester() }
    LaunchedEffect(television) {
        if (television) {
            withFrameNanos { }
            runCatching { guideFocus.requestFocus() }
        }
    }
    val density = LocalDensity.current

    // Coverage only needs a classification per channel. Read a bounded batch at a time
    // instead of retaining a day of programmes for every channel in a large playlist.
    val coverageStart = remember(gridEnd, coverageActive) { now }
    val status by LiveTvRepository.status.collectAsStateWithLifecycle()
    val canCheckCoverage = coverageActive && status.loadedOnce && !status.loading
    var coverageByKey by remember(canCheckCoverage, languageChannels, rawChannels, generation, coverageStart) {
        mutableStateOf<Map<String, GuideCoverage>?>(null)
    }
    var guideReadFailed by remember(canCheckCoverage, languageChannels, rawChannels, generation, coverageStart) {
        mutableStateOf(false)
    }
    LaunchedEffect(canCheckCoverage, languageChannels, rawChannels, generation, coverageStart) {
        if (canCheckCoverage) {
            try {
                coverageByKey = withContext(Dispatchers.Default) {
                    val originals = rawChannels.associateBy { it.key }
                    val end = coverageStart + 24 * HOUR_MS
                    val coverage = HashMap<String, GuideCoverage>(languageChannels.size)
                    for (batch in languageChannels.chunked(150)) {
                        val listings = LiveTvRepository.guideCoverageListings(batch.map { it.key }, coverageStart, end)
                        for (channel in batch) {
                            coverage[channel.key] = guideCoverage(
                                originals[channel.key] ?: channel, listings[channel.key].orEmpty(), coverageStart, end,
                            )
                        }
                    }
                    coverage
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                guideReadFailed = true
            }
        }
    }
    val channels = remember(languageChannels, coverageByKey, coverageFilter) {
        val desired = coverageFilter.coverage
        if (desired == null) languageChannels else coverageByKey?.let { coverage ->
            languageChannels.filter { coverage[it.key] == desired }
        }.orEmpty()
    }

    var nearby by remember(channels, generation, gridStart, gridEnd) {
        mutableStateOf<List<LiveChannel>>(emptyList())
    }
    var cachedPrograms by remember(channels, generation, gridStart, gridEnd) { mutableStateOf<Map<String, List<EpgProgram>>>(emptyMap()) }
    var guideReadComplete by remember(channels, generation, gridStart, gridEnd) { mutableStateOf(false) }
    var archivePrograms by remember(channels, generation, gridStart, gridEnd) {
        mutableStateOf<Map<String, List<EpgProgram>>>(emptyMap())
    }
    val programs = remember(cachedPrograms, archivePrograms) {
        if (archivePrograms.isEmpty()) cachedPrograms else cachedPrograms.toMutableMap().apply {
            archivePrograms.forEach { (key, rows) -> this[key] = mergeGuideArchiveRows(this[key].orEmpty(), rows) }
        }
    }
    // Keep the whole time axis for gap/replay calculations, but only for the current
    // page and adjacent rows. Never interpret a pending read as an empty schedule.
    LaunchedEffect(channels, generation, gridStart, gridEnd) {
        snapshotFlow {
            val first = listState.firstVisibleItemIndex
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: first + 9
            guideRowWindow(first, last, channels.size)
        }.distinctUntilChanged().collectLatest { range ->
            val keys = range.map { channels[it].key }
            if (keys.isEmpty()) return@collectLatest
            val previous = cachedPrograms
            val missing = guideRowsToRead(keys, previous)
            val read = if (missing.isEmpty()) emptyMap() else LiveTvRepository.programsIn(missing, gridStart, gridEnd)
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            val rows = retainGuideRows(keys, previous, read)
            nearby = range.map { channels[it] }
            cachedPrograms = rows
            archivePrograms = archivePrograms.filterKeys { it in rows }
            guideReadComplete = true
        }
    }
    // Derived entries stay outside the provider cache and the guide coverage filters.
    val sportsEvents by SportsRepository.events.collectAsStateWithLifecycle()
    val sportsMatches by SportsRepository.matches.collectAsStateWithLifecycle()
    val userState by LiveTvPreferences.userState.collectAsStateWithLifecycle()
    val manualAssignments = userState.epgOverrides.keys
    val playlistUpdated = remember(playlists) { playlists.associate { it.id to it.lastUpdatedMs } }
    var scheduledPrograms by remember(channels, rawChannels, manualAssignments, playlistUpdated, generation) {
        mutableStateOf<Map<String, EpgProgram>>(emptyMap())
    }
    LaunchedEffect(nearby, rawChannels, sportsEvents, sportsMatches, manualAssignments, playlistUpdated, generation, now / SLOT_MS) {
        scheduledPrograms = try {
            withContext(Dispatchers.Default) {
                if (nearby.isEmpty()) return@withContext emptyMap()
                val needed = nearby.mapTo(HashSet()) { it.key }
                val rawByKey = rawChannels.asSequence().filter { it.key in needed }.associateBy { it.key }
                val guideChannels = nearby.map { rawByKey[it.key] ?: it }
                val candidates = EventGuidePrograms.forGuide(
                    guideChannels, sportsEvents, sportsMatches, manualAssignments, now, playlistUpdated,
                )
                val candidateChannels = guideChannels.filter { it.key in candidates }
                buildMap {
                    for (batch in candidateChannels.chunked(150)) {
                        val events = batch.map { candidates.getValue(it.key) }
                        // The grid's light read omits descriptions. Check the full stored rows
                        // before replacing a channel-name block that could be a real listing.
                        val listings = LiveTvRepository.guideCoverageListings(
                            batch.map { it.key }, events.minOf { it.startMs }, events.maxOf { it.stopMs },
                        )
                        for ((index, channel) in batch.withIndex()) {
                            val event = events[index]
                            val hasListing = listings[channel.key].orEmpty().any {
                                it.startMs < event.stopMs && it.stopMs > event.startMs && !isGuidePlaceholder(it, channel)
                            }
                            if (!hasListing) put(channel.key, event)
                        }
                    }
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            emptyMap()
        }
    }
    var detail by remember { mutableStateOf<Pair<LiveChannel, EpgProgram>?>(null) }
    var stationToCheck by remember { mutableStateOf<LiveChannel?>(null) }
    LaunchedEffect(scheduledPrograms, programs, guideReadComplete, now) {
        val (channel, open) = detail ?: return@LaunchedEffect
        if (open.eventScheduleEstimatedEnd != null &&
            (!guideReadComplete || open.stopMs <= now || scheduledPrograms[channel.key] != open ||
                open !in EventGuidePrograms.merge(channel, programs[channel.key].orEmpty(), open))
        ) detail = null
    }

    fun pxPerMs(): Float = with(density) { HourWidth.toPx() } / HOUR_MS
    val timelinePxPerMs = pxPerMs()
    val channelWidthPx = with(density) { channelColumnWidth.toPx() }
    val timelineWidthPx by remember(listState, channelWidthPx, timelinePxPerMs) {
        derivedStateOf {
            val width = listState.layoutInfo.viewportSize.width - channelWidthPx
            if (width > 0) width.toInt() else (timelinePxPerMs * 4 * HOUR_MS).toInt().coerceAtLeast(1)
        }
    }
    val timeWindow by remember(hScroll, gridStart, gridEnd, television, timelinePxPerMs, timelineWidthPx) {
        derivedStateOf {
            guideTimeWindow(
                gridStart, gridEnd, gridStart + (hScroll.value / timelinePxPerMs).toLong(),
                (timelineWidthPx / timelinePxPerMs).toLong(), television,
            )
        }
    }
    fun rememberPlaybackViewport() {
        playbackViewportMs = gridStart + (hScroll.value / pxPerMs()).toLong()
        playbackTopChannelKey = channels.getOrNull(listState.firstVisibleItemIndex)?.key
        playbackTopChannelOffset = listState.firstVisibleItemScrollOffset
    }
    fun playFromGuide(channel: LiveChannel, nowTitle: String?) {
        rememberPlaybackViewport()
        onPlayChannel(channel, nowTitle)
    }
    fun replayFromGuide(channel: LiveChannel, program: EpgProgram) {
        rememberPlaybackViewport()
        onPlayCatchup(channel, program)
    }
    fun nowTarget(): Int = ((now - gridStart - 15 * 60_000L).coerceAtLeast(0) * pxPerMs()).toInt()
    fun jumpToNow() {
        scope.launch {
            val target = nowTarget().coerceIn(0, hScroll.maxValue)
            if (shouldAnimateGuideJump(hScroll.value, target, timelineWidthPx)) hScroll.animateScrollTo(target)
            else hScroll.scrollTo(target)
        }
    }
    // Jump to now only on first open; coming back from a channel keeps the guide where it was.
    var jumpedToNow by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val savedTime = playbackViewportMs
        if (savedTime != null) {
            // Wait for the shared time ruler to measure before applying the saved clock time.
            val maxScroll = snapshotFlow { hScroll.maxValue }.first { it < Int.MAX_VALUE }
            hScroll.scrollTo(restoredGuideScrollOffset(savedTime, gridStart, pxPerMs(), maxScroll))
            playbackViewportMs = null
            jumpedToNow = true
        } else if (!jumpedToNow) {
            val maxScroll = snapshotFlow { hScroll.maxValue }.first { it < Int.MAX_VALUE }
            hScroll.scrollTo(nowTarget().coerceIn(0, maxScroll))
            jumpedToNow = true
        }
    }
    // LazyListState restores the index; also restore by stable channel key if provider
    // ordering changed while playback was open. If removed, retain the saved index.
    LaunchedEffect(channels, searching && searchShows) {
        val key = playbackTopChannelKey ?: return@LaunchedEffect
        if (channels.isEmpty() || (searching && searchShows)) return@LaunchedEffect
        val index = channels.indexOfFirst { it.key == key }
        if (index >= 0) listState.scrollToItem(index, playbackTopChannelOffset)
        playbackTopChannelKey = null
    }

    LaunchedEffect(channels, gridStart, gridEnd, generation, now / HOUR_MS, channelColumnWidth) {
        snapshotFlow {
            val rows = listState.layoutInfo.visibleItemsInfo.mapNotNull { info ->
                channels.getOrNull(info.index)?.takeIf { it.key == info.key }
            }
            val offset = (hScroll.value / pxPerMs()).toLong()
            val width = (listState.layoutInfo.viewportSize.width - with(density) { channelColumnWidth.toPx() }).coerceAtLeast(0f)
            Triple(rows, (gridStart + offset) to minOf(gridEnd, gridStart + offset + (width / pxPerMs()).toLong()),
                hScroll.isScrollInProgress || listState.isScrollInProgress || !jumpedToNow)
        }.distinctUntilChanged().collectLatest { (visible, window, moving) ->
            if (moving || window.first >= minOf(window.second, LiveTvClock.nowMs())) return@collectLatest
            val keys = visible.filter { it.stalker != null }.map { it.key }
            if (keys.isEmpty()) return@collectLatest
            // Render the existing cache first. Only missing historical data of on-screen rows uses the portal API.
            val cached = LiveTvRepository.programsIn(keys, window.first, window.second)
            for (channel in visible.filter { it.stalker != null }) {
                val rows = cached[channel.key].orEmpty()
                val current = LiveTvRepository.channels.value.firstOrNull { it.key == channel.key }
                if (rows.isNotEmpty() && current?.stalker?.sourceIdentity == channel.stalker?.sourceIdentity && LiveTvRepository.isCurrentStalkerChannel(channel)) {
                    archivePrograms = archivePrograms + (channel.key to mergeGuideArchiveRows(archivePrograms[channel.key].orEmpty(), rows))
                }
            }
            val needed = archiveChannelsForViewport(visible, window.first, window.second, LiveTvClock.nowMs(), cached)
            for (channel in needed) {
                val history = LiveTvRepository.channelSchedule(channel.key, window.first, window.second)
                val current = LiveTvRepository.channels.value.firstOrNull { it.key == channel.key }
                if (current?.stalker?.sourceIdentity == channel.stalker?.sourceIdentity && LiveTvRepository.isCurrentStalkerChannel(channel)) {
                    archivePrograms = archivePrograms + (channel.key to mergeGuideArchiveRows(archivePrograms[channel.key].orEmpty(), history))
                    detail?.takeIf { it.first.key == channel.key }?.let { open ->
                        history.firstOrNull { it.startMs == open.second.startMs }?.let { detail = channel to it }
                    }
                }
            }
        }
    }

    val allTitle = stringResource(Res.string.livetv_guide_all)
    val categoryTitle = stringResource(Res.string.valhalla_guide_categories)
    val activeGroupId = if (selectedGroupId == ChannelGroup.ALL) ChannelGroup.ALL else selected?.group?.id
    val activeGroupTitle = if (activeGroupId == ChannelGroup.ALL) allTitle else selected?.group?.title ?: categoryTitle
    val groupOptions = remember(sections, allowAll, allTitle) {
        (if (allowAll) listOf(ChannelGroup(ChannelGroup.ALL, allTitle, 0, special = true)) else emptyList()) +
            sections.map { it.group }.distinctBy { it.id }.filterNot { it.id == ChannelGroup.ALL }
    }

    val previewEnabled = guideUsesAsgardPreview(wideGuide, television)
    var previewTarget by remember(activeGroupId, playlistId, searching, searchShows, previewEnabled) {
        mutableStateOf<Pair<LiveChannel, EpgProgram>?>(null)
    }
    var preview by remember(activeGroupId, playlistId, searching, searchShows, previewEnabled) {
        mutableStateOf<Pair<LiveChannel, EpgProgram>?>(null)
    }
    val screenActive = LocalScreenActive.current
    LaunchedEffect(previewTarget, screenActive) {
        if (!screenActive) return@LaunchedEffect
        val (channel, selectedProgram) = previewTarget ?: return@LaunchedEffect
        delay(250)
        preview = channel to selectedProgram
        // The row projection is deliberately light. Read just the focused airing from local
        // storage after navigation settles; never download artwork or another guide here.
        if (selectedProgram.eventScheduleEstimatedEnd == null && selectedProgram.descriptionText.isNullOrBlank()) {
            optionalGuideDetails { LiveTvRepository.programDetails(channel.key, selectedProgram.startMs) }
                ?.takeIf { selectedProgram.matchesGuideAiring(it) }
                ?.let { preview = channel to it }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(guideBackgroundColor()).statusBarsPadding().liveTvSideInsets()) {
        // One compact toolbar: the full group list is composed only on demand.
        Row(
            modifier = Modifier.fillMaxWidth().height(if (wideGuide) 44.dp else 52.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GuideRoundButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                description = stringResource(Res.string.action_back),
                onClick = { if (searching) { searching = false; query = "" } else onBack() },
            )
            if (wideGuide) {
                Text(
                    text = stringResource(Res.string.livetv_guide),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = tokens.colors.textPrimary,
                    maxLines = 1,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }
            GuideCategoryButton(
                title = activeGroupTitle,
                description = categoryTitle,
                onClick = { showCategories = true },
                modifier = Modifier.weight(1f),
                focusRequester = if (television) guideFocus else null,
            )
            GuideRoundButton(
                icon = if (searching) Icons.Rounded.Close else Icons.Rounded.Search,
                description = if (searching) stringResource(Res.string.action_close) else stringResource(Res.string.livetv_search_hint),
                onClick = { initialCategoryHandled = true; searching = !searching; if (!searching) query = "" },
                active = searching,
            )
            GuideRoundButton(
                icon = Icons.Rounded.Tune,
                description = if (languageActive || coverageActive) stringResource(Res.string.livetv_guide_filtered)
                    else stringResource(Res.string.livetv_guide_filters),
                onClick = { showFilters = true },
                active = languageActive || coverageActive,
            )
            if (previewEnabled) {
                Text(formatClock(now), style = MaterialTheme.typography.labelLarge,
                    color = guideAccentColor(), fontWeight = FontWeight.SemiBold, maxLines = 1,
                    modifier = Modifier.padding(horizontal = 4.dp))
            }
            GuideRoundButton(icon = Icons.Rounded.Schedule, description = stringResource(Res.string.livetv_guide_now), onClick = ::jumpToNow)
        }
        AnimatedVisibility(visible = searching) {
            Column {
                NuvioInputField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(Res.string.livetv_search_hint),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SearchPill(stringResource(Res.string.livetv_guide_search_channels), selected = !searchShows) { searchShows = false }
                    SearchPill(stringResource(Res.string.livetv_guide_search_shows), selected = searchShows) { searchShows = true }
                }
            }
        }
        if (searching && searchShows) {
            GuideShowResults(
                query = query,
                channels = playlistChannels,
                fromMs = gridStart,
                toMs = now + settings.epgFutureDays.coerceAtLeast(1) * 24 * HOUR_MS,
                generation = generation,
                now = now,
                onOpen = { channel, program -> detail = channel to program },
            )
        } else {
        // Time ruler, with the playlist menu in the corner above the channel column.
        Row(modifier = Modifier.fillMaxWidth().height(rulerHeight), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.width(channelColumnWidth).padding(start = NuvioTokens.Space.s8, end = NuvioTokens.Space.s4)) {
                PlaylistDropdown(
                    choices = playlistChoices,
                    selectedId = playlistId,
                    allDetail = allSections.count { it.group.sourceId != null }.let { pluralStringResource(Res.plurals.livetv_ui_groups, it, it) },
                    onSelect = { id -> initialCategoryHandled = true; PlaylistFilter.select(id) },
                    compact = true,
                    hidden = hiddenPlaylists,
                    onRename = { choice, name ->
                        val expected = renameSources[choice.id]?.takeIf { it.name == choice.name }
                        expected != null && LiveTvRepository.renamePlaylist(expected, name)
                    },
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxHeight().horizontalScroll(hScroll, enabled = false)) {
                val fullWidth = with(density) { ((gridEnd - gridStart) * timelinePxPerMs).toDp() }
                Box(modifier = Modifier.width(fullWidth).fillMaxHeight()) {
                    var t = gridStart + ((timeWindow.fromMs - gridStart) / SLOT_MS) * SLOT_MS
                    while (t < timeWindow.toMs) {
                        val current = now >= t && now < t + SLOT_MS
                        val x = with(density) { ((t - gridStart) * timelinePxPerMs).toDp() }
                        Text(
                            text = formatClock(t),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (current) guideAccentColor() else tokens.colors.textMuted,
                            fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            modifier = Modifier.align(Alignment.CenterStart).offset(x = x)
                                .width(HourWidth / 2).padding(start = NuvioTokens.Space.s6),
                        )
                        t += SLOT_MS
                    }
                    NowLine(gridStart, now, ::pxPerMs, height = rulerHeight, show = settings.showNowLine)
                }
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(rowGap),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 2.dp, bottom = nuvioSafeBottomPadding(if (wideGuide) 4.dp else 12.dp)),
        ) {
            if (channels.isEmpty() && (languageActive || coverageActive)) {
                item {
                    val message = when {
                        languageActive && languagesByKey == null -> Res.string.livetv_guide_filter_loading_languages
                        coverageActive && guideReadFailed -> Res.string.livetv_guide_filter_guide_unavailable
                        coverageActive && coverageByKey == null -> Res.string.livetv_guide_filter_loading_guide
                        else -> Res.string.livetv_guide_filter_empty
                    }
                    Text(
                        text = stringResource(message),
                        color = tokens.colors.textSecondary,
                        modifier = Modifier.padding(NuvioTokens.Space.s16),
                    )
                }
            }
            items(channels, key = { it.key }) { channel ->
                val provider = programs[channel.key].orEmpty()
                val event = scheduledPrograms[channel.key]?.takeIf { channel.key in cachedPrograms && it.stopMs > now }
                val display = remember(channel, provider, event) { EventGuidePrograms.merge(channel, provider, event) }
                val quality = if (settings.showQualityBadges) {
                    val measured = GuideQuality.lastPlayed(channel, userState.channelQuality)
                    remember(channel, measured) { GuideQuality.badge(channel, measured) }
                } else null
                GuideRow(
                    channel = channel,
                    quality = quality,
                    wideGuide = wideGuide,
                    channelColumnWidth = channelColumnWidth,
                    isFavorite = channel.key in state.favoriteKeys,
                    programs = display,
                    settings = settings,
                    timeWindow = timeWindow,
                    television = television,
                    loaded = channel.key in cachedPrograms,
                    gridStart = gridStart,
                    gridEnd = gridEnd,
                    now = now,
                    hScroll = hScroll,
                    pxPerMs = ::pxPerMs,
                    onPlay = { playFromGuide(channel, programs[channel.key]?.firstOrNull { it.isLive(now) }?.title) },
                    onProgram = { detail = channel to it },
                    onProgramFocused = if (previewEnabled) { program ->
                        previewTarget = channel to program
                    } else null,
                )
            }
        }
        if (previewEnabled && !searching) {
            preview?.let { (channel, program) ->
                AsgardGuidePreview(channel, program)
            }
        }
        }
    }

    if (showCategories) {
        GuideCategoryPicker(
            groups = groupOptions,
            selectedId = activeGroupId,
            showCount = settings.showGroupCounts,
            wideGuide = wideGuide,
            onDismiss = { showCategories = false },
            onSelect = { id ->
                initialCategoryHandled = true
                if (activeGroupId != id || searching) scope.launch { listState.scrollToItem(0) }
                selectGroup(id)
                searching = false
                query = ""
                showCategories = false
            },
        )
    }
    if (showFilters) {
        GuideFiltersDialog(
            languagesByKey,
            onDismiss = { showFilters = false },
            initialSelection = filterSelection.takeIf { showFullCategory },
            onApplied = { showFullCategory = false },
        )
    }

    detail?.let { (channel, program) ->
        ProgramDetailsDialog(
            channel, program, now,
            onDismiss = { detail = null },
            onPlay = {
                detail = null
                playFromGuide(channel, program.title.takeIf { program.eventScheduleEstimatedEnd == null && program.isLive(now) })
            },
            onReplay = if (LiveTvCatchup.isReplayable(channel, program, now)) ({ detail = null; replayFromGuide(channel, program) }) else null,
            onOpenTitle = onOpenTitle?.let { open -> { type, id, name -> detail = null; open(type, id, name) } },
            onCheckAlternatives = if (CurrentGuideStationProbeHost(channel.key).channels().size >= 2)
                ({ detail = null; stationToCheck = channel }) else null,
        )
    }
    stationToCheck?.let { station ->
        GuideStationChecksDialog(station, onDismiss = { stationToCheck = null }, onPlay = { selected ->
            stationToCheck = null
            playFromGuide(selected, programs[selected.key]?.firstOrNull { it.isLive(now) }?.title)
        })
    }
}

/** Non-interactive detail strip: it never starts a stream or fetches a full guide. */
@Composable
private fun AsgardGuidePreview(channel: LiveChannel, program: EpgProgram) {
    val tokens = MaterialTheme.nuvio
    val accent = guideAccentColor()
    val schedule = formatClock(program.startMs) + " – " + formatClock(program.stopMs)
    val metadata = listOfNotNull(channel.name, schedule, program.category?.takeIf { it.isNotBlank() })
        .joinToString("  ·  ")
    Column(modifier = Modifier.fillMaxWidth().background(guideBackgroundColor())
        .padding(start = 8.dp, end = 8.dp, top = 2.dp, bottom = nuvioSafeBottomPadding(4.dp))) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(accent.copy(alpha = 0.6f)))
        Row(
            modifier = Modifier.fillMaxWidth().height(72.dp).padding(top = 4.dp)
                .clip(RoundedCornerShape(7.dp)).background(guideChannelColor()).padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LogoFill(channel, Modifier.size(54.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(localizedGuideTitle(program.title), style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, color = tokens.colors.textPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(metadata, style = MaterialTheme.typography.labelSmall,
                    color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                program.descriptionText?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = tokens.colors.textSecondary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun NowLine(gridStart: Long, now: Long, pxPerMs: () -> Float, height: Dp, show: Boolean) {
    if (!show) return
    val density = LocalDensity.current
    val x = with(density) { ((now - gridStart) * pxPerMs()).toDp() }
    if (x > 0.dp) {
        Box(modifier = Modifier.offset(x = x).width(2.dp).height(height).background(guideAccentColor()))
    }
}

@Composable
private fun GuideRow(
    channel: LiveChannel,
    quality: String?,
    wideGuide: Boolean,
    channelColumnWidth: Dp,
    isFavorite: Boolean,
    programs: List<EpgProgram>,
    settings: LiveTvSettings,
    timeWindow: GuideTimeWindow,
    television: Boolean,
    loaded: Boolean,
    gridStart: Long,
    gridEnd: Long,
    now: Long,
    hScroll: androidx.compose.foundation.ScrollState,
    pxPerMs: () -> Float,
    onPlay: () -> Unit,
    onProgram: (EpgProgram) -> Unit,
    onProgramFocused: ((EpgProgram) -> Unit)? = null,
) {
    val tokens = MaterialTheme.nuvio
    val density = LocalDensity.current
    val rowHeight = compactGuideRowHeight(wideGuide, settings.detailedGuideRows, settings.compactRows, settings.twoLineChannelNames) * maxOf(1f, density.fontScale)
    val shape = RoundedCornerShape(if (wideGuide) 5.dp else 8.dp)
    val accent = guideAccentColor()
    val compactLayout = wideGuide && !settings.detailedGuideRows
    val cellGap = if (wideGuide) 2.dp else NuvioTokens.Space.s4
    val programSurface = guideSurfaceColor()
    var focusedProgramIndex by remember(channel.key, programs) { mutableStateOf<Int?>(null) }
    val visiblePrograms = remember(programs, timeWindow, television, focusedProgramIndex) {
        guideVisibleIndices(programs, timeWindow, television, focusedProgramIndex, EpgProgram::startMs, EpgProgram::stopMs)
    }
    // Compute archive gaps from the complete row, not just its visible slice.
    val gaps = remember(programs, loaded, channel.catchup, channel.stalker, gridStart, gridEnd, now) {
        if (loaded && channel.catchup != null && channel.stalker == null) {
            pastGaps(programs, gridStart, minOf(now, gridEnd))
                .filter { CatchupUrlBuilder.isAvailable(channel.catchup, it.startMs, now) }
        } else emptyList()
    }
    var focusedGapStart by remember(channel.key, gridStart) { mutableStateOf<Long?>(null) }
    val visibleGaps = remember(gaps, timeWindow, television, focusedGapStart) {
        val pinned = focusedGapStart?.let { start -> gaps.indexOfFirst { it.startMs == start }.takeIf { it >= 0 } }
        guideVisibleIndices(gaps, timeWindow, television, pinned, GuideGap::startMs, GuideGap::stopMs)
    }
    Row(modifier = Modifier.fillMaxWidth().height(rowHeight)) {
        GuideChannelTile(
            channel = channel,
            settings = settings,
            quality = quality,
            wideGuide = wideGuide,
            isFavorite = isFavorite,
            onPlay = onPlay,
            modifier = Modifier.width(channelColumnWidth).fillMaxHeight().padding(start = 4.dp, end = 4.dp),
        )
        Box(modifier = Modifier.weight(1f).fillMaxHeight().horizontalScroll(hScroll)) {
            val totalWidth = with(density) { ((gridEnd - gridStart) * pxPerMs()).toDp() }
            Box(modifier = Modifier.width(totalWidth).fillMaxHeight()) {
                if (loaded && programs.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(end = cellGap).clip(shape).background(programSurface.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(stringResource(Res.string.livetv_guide_no_info), style = MaterialTheme.typography.bodySmall, color = tokens.colors.textMuted, modifier = Modifier.padding(start = NuvioTokens.Space.s12))
                    }
                }
                // Already aired on a catch-up channel with nothing listed: an hour at a time, each
                // replayable by the clock (named after the channel). Portals replay listed shows only.
                if (loaded && channel.catchup != null && channel.stalker == null) {
                    visibleGaps.forEach { index ->
                        val gap = gaps[index]
                        val x = with(density) { ((gap.startMs - gridStart) * pxPerMs()).toDp() }
                        val w = with(density) { ((gap.stopMs - gap.startMs) * pxPerMs()).toDp() } - cellGap
                        if (w <= 0.dp) return@forEach
                        key(gap.startMs) {
                            Box(
                                modifier = Modifier
                                    .offset(x = x)
                                    .width(w)
                                    .fillMaxHeight()
                                    .clip(shape)
                                    .background(programSurface)
                                    .border(1.dp, tokens.colors.textPrimary.copy(alpha = 0.045f), shape)
                                    .then(if (television) Modifier.onFocusChanged {
                                        if (it.isFocused) focusedGapStart = gap.startMs
                                        else if (focusedGapStart == gap.startMs) focusedGapStart = null
                                    } else Modifier)
                                    .tvFocusRing().clickable(role = Role.Button) { onProgram(EpgProgram(startMs = gap.startMs, stopMs = gap.stopMs, title = channel.name)) },
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Row(modifier = Modifier.padding(horizontal = NuvioTokens.Space.s10), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s4)) {
                                    Icon(Icons.Rounded.Replay, contentDescription = null, tint = tokens.colors.textMuted, modifier = Modifier.width(12.dp).height(12.dp))
                                    Text(formatClock(gap.startMs), style = MaterialTheme.typography.labelSmall, color = tokens.colors.textMuted, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                visiblePrograms.forEach { index ->
                    val p = programs[index]
                    val start = p.startMs.coerceAtLeast(gridStart)
                    val stop = p.stopMs.coerceAtMost(gridEnd)
                    if (stop <= start) return@forEach
                    val x = with(density) { ((start - gridStart) * pxPerMs()).toDp() }
                    val w = with(density) { ((stop - start) * pxPerMs()).toDp() } - cellGap
                    if (w <= 0.dp) return@forEach
                    val fromSchedule = p.eventScheduleEstimatedEnd != null
                    val live = !fromSchedule && p.isLive(now)
                    val replayable = !live && LiveTvCatchup.isReplayable(channel, p, now)
                    key(index, p.startMs, p.stopMs, p.title) {
                        Box(
                            modifier = Modifier
                                .offset(x = x)
                                .width(w)
                                .fillMaxHeight()
                                .clip(shape)
                                .background(if (live) accent.copy(alpha = 0.14f).compositeOver(programSurface) else programSurface)
                                .border(1.dp, if (live) accent.copy(alpha = 0.42f) else tokens.colors.textPrimary.copy(alpha = 0.045f), shape)
                                .then(if (television) Modifier.onFocusChanged {
                                    if (it.isFocused) {
                                        focusedProgramIndex = index
                                        onProgramFocused?.invoke(p)
                                    } else if (focusedProgramIndex == index) focusedProgramIndex = null
                                } else Modifier)
                                .tvFocusRing().clickable(role = Role.Button) { onProgram(p) },
                        ) {
                            // Keep the title of the current airing visible when its start is offscreen.
                            // The progress bar still spans the true programme duration.
                            val visibleLead = if (live) {
                                val inset by remember(hScroll, x, w, density) {
                                    derivedStateOf {
                                        with(density) {
                                            (hScroll.value - x.toPx()).coerceIn(0f, (w.toPx() - 24.dp.toPx()).coerceAtLeast(0f)).toDp()
                                        }
                                    }
                                }
                                inset
                            } else 0.dp
                            Column(
                                modifier = Modifier.padding(
                                    start = visibleLead + 8.dp,
                                    end = 6.dp,
                                    top = if (compactLayout) 3.dp else 6.dp,
                                    bottom = if (compactLayout) 3.dp else 6.dp,
                                ),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s4)) {
                                    if (replayable) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, tint = tokens.colors.textMuted, modifier = Modifier.width(12.dp).height(12.dp))
                                    }
                                    Text(
                                        text = localizedGuideTitle(p.title) +
                                            (p.episode?.takeIf { settings.showEpisodeNumbers }?.let { "  ·  $it" } ?: ""),
                                        style = if (compactLayout) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                                        color = if (!live && p.stopMs <= now) tokens.colors.textSecondary else tokens.colors.textPrimary,
                                        fontWeight = if (live) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (settings.detailedGuideRows && w > 90.dp) {
                                    (p.category ?: p.description)?.let {
                                        Text(it, style = MaterialTheme.typography.labelSmall, color = tokens.colors.textSecondary,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                if (w - visibleLead > 50.dp && (!settings.compactRows || fromSchedule)) {
                                    Text(
                                        text = when {
                                            fromSchedule -> stringResource(Res.string.livetv_guide_event_schedule)
                                            w - visibleLead > 120.dp -> formatClock(p.startMs) + " – " + formatClock(p.stopMs)
                                            else -> formatClock(p.startMs)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.colors.textMuted,
                                        maxLines = 1,
                                    )
                                }
                            }
                            if (live && w > 70.dp) {
                                NuvioProgressBar(
                                    progress = p.progress(now),
                                    height = NuvioTokens.Space.s3,
                                    fillColor = accent,
                                    modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = if (compactLayout) 3.dp else 6.dp),
                                )
                            }
                        }
                    }
                }
                NowLine(gridStart, now, pxPerMs, height = rowHeight, show = settings.showNowLine)
            }
        }
    }
}

/** The channel's tile in the guide: logo, name and number, as the Channel Display settings say. */
@Composable
private fun GuideChannelTile(
    channel: LiveChannel,
    settings: LiveTvSettings,
    quality: String?,
    wideGuide: Boolean,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = MaterialTheme.nuvio
    val showLogo = settings.phoneChannelLogos
    val showName = settings.phoneChannelNames
    val showNumber = settings.phoneChannelNumbers
    val sideBySide = wideGuide && showLogo && (showName || showNumber)
    val shape = RoundedCornerShape(if (wideGuide) 5.dp else 8.dp)
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(guideChannelColor())
                .border(1.dp, tokens.colors.textPrimary.copy(alpha = 0.04f), shape)
                .tvFocusRing().clickable(role = Role.Button, onClick = onPlay)
                .then(if (!showName) Modifier.semantics { contentDescription = channel.name } else Modifier)
                .padding(top = if (!showLogo && quality != null) NuvioTokens.Space.s12 else 0.dp)
                .padding(NuvioTokens.Space.s3),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when {
                // Use the wider column in landscape for a logo and readable channel label.
                showLogo && !showName && !showNumber -> LogoFill(channel, Modifier.fillMaxSize())
                sideBySide -> {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        LogoFill(channel, Modifier.width(38.dp).fillMaxHeight())
                        Column(modifier = Modifier.weight(1f).padding(end = if (isFavorite) 10.dp else 0.dp), verticalArrangement = Arrangement.Center) {
                            if (showName) Text(
                                channel.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.colors.textPrimary,
                                fontWeight = FontWeight.Medium,
                                maxLines = if (settings.twoLineChannelNames) 2 else 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (showNumber || quality != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (showNumber) Text(
                                        channel.number.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.colors.textMuted,
                                        maxLines = 1,
                                    )
                                    quality?.let {
                                        Text(
                                            it, style = MaterialTheme.typography.labelSmall,
                                            color = guideAccentColor(), fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.background(guideAccentColor().copy(alpha = 0.12f), RoundedCornerShape(3.dp))
                                                .padding(horizontal = 4.dp),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                showLogo -> {
                    LogoFill(channel, Modifier.fillMaxWidth().weight(1f))
                    val line = listOfNotNull(
                        channel.number.toString().takeIf { showNumber },
                        channel.name.takeIf { showName },
                    ).joinToString("  ")
                    Text(line, style = MaterialTheme.typography.labelSmall, color = tokens.colors.textSecondary, maxLines = if (settings.twoLineChannelNames) 2 else 1, overflow = TextOverflow.Ellipsis)
                }
                else -> {
                    if (showNumber) {
                        Text(
                            channel.number.toString(),
                            style = if (showName) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
                            color = if (showName) tokens.colors.textMuted else tokens.colors.textPrimary,
                            fontWeight = if (showName) FontWeight.Normal else FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                    if (showName) {
                        Text(
                            channel.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.colors.textPrimary,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = if (showNumber) 2 else 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        if (quality != null && !sideBySide) {
            Text(
                quality,
                modifier = Modifier.align(Alignment.TopStart).padding(NuvioTokens.Space.s3)
                    .background(Color.Black.copy(alpha = 0.78f), RoundedCornerShape(4.dp))
                    .padding(horizontal = NuvioTokens.Space.s3),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
            )
        }
        // Favorites: a small star on the tile's corner.
        if (isFavorite) {
            FavoriteBadge(Modifier.align(Alignment.TopEnd).padding(NuvioTokens.Space.s3))
        }
    }
}

@Composable
private fun LogoFill(channel: LiveChannel, modifier: Modifier) {
    val tokens = MaterialTheme.nuvio
    val logo = channel.logo?.takeIf { it.isNotBlank() }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (logo != null) {
            AsyncImage(model = logo, contentDescription = null, modifier = Modifier.fillMaxSize().padding(NuvioTokens.Space.s2), contentScale = ContentScale.Fit)
        } else {
            Text(channel.name.trim().take(3).uppercase(), style = MaterialTheme.typography.labelLarge, color = tokens.colors.textMuted, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

/** Compact choice pill for channel/programme search mode. */
@Composable
private fun GroupPill(group: ChannelGroup, selected: Boolean, showCount: Boolean = false, onClick: () -> Unit) {
    val tokens = MaterialTheme.nuvio
    val shape = RoundedCornerShape(NuvioTokens.Radius.full)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) tokens.colors.accent else Color.Transparent)
            .border(1.dp, if (selected) tokens.colors.accent else tokens.colors.textPrimary.copy(alpha = 0.16f), shape)
            .tvFocusRing().clickable(onClick = onClick)
            .padding(horizontal = NuvioTokens.Space.s12, vertical = NuvioTokens.Space.s8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s6),
    ) {
        val color = if (selected) tokens.colors.onAccent else tokens.colors.textSecondary
        Text(if (showCount) group.title + " · " + group.count else group.title, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
    }
}

/** The guide keeps just the currently selected category in the toolbar. */
@Composable
private fun GuideCategoryButton(title: String, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, focusRequester: FocusRequester? = null) {
    val tokens = MaterialTheme.nuvio
    val accent = guideAccentColor()
    val shape = RoundedCornerShape(8.dp)
    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        Row(
            modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth().height(38.dp)
                .clip(shape)
                .background(guideChannelColor())
                .border(1.dp, accent.copy(alpha = 0.45f), shape)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .tvFocusRing().clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = "$description: $title" }
                .padding(start = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                title, color = tokens.colors.textPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
    }
}

internal fun filterGuideGroups(groups: List<ChannelGroup>, query: String): List<ChannelGroup> =
    if (query.isBlank()) groups else groups.filter { it.title.contains(query.trim(), ignoreCase = true) }

/** Lazy, searchable group picker; no offscreen category chips are composed in the guide. */
@Composable
private fun GuideCategoryPicker(
    groups: List<ChannelGroup>,
    selectedId: String?,
    showCount: Boolean,
    wideGuide: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val shown = remember(groups, query) { filterGuideGroups(groups, query) }
    val groupListState = rememberLazyListState(initialFirstVisibleItemIndex = groups.indexOfFirst { it.id == selectedId }.coerceAtLeast(0))
    LaunchedEffect(query, shown.size) {
        if (shown.isNotEmpty()) groupListState.scrollToItem(
            if (query.isBlank()) shown.indexOfFirst { it.id == selectedId }.coerceAtLeast(0) else 0
        )
    }
    DialogSurface(onDismissRequest = onDismiss, title = stringResource(Res.string.valhalla_guide_categories)) {
        NuvioInputField(
            value = query,
            onValueChange = { query = it },
            placeholder = stringResource(Res.string.valhalla_guide_search_categories),
            modifier = Modifier.fillMaxWidth(),
        )
        if (shown.isEmpty()) {
            GuideSearchNote(stringResource(Res.string.valhalla_guide_no_categories))
        } else {
            LazyColumn(
                state = groupListState,
                modifier = Modifier.fillMaxWidth().heightIn(max = if (wideGuide) 200.dp else 420.dp).weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(shown, key = { it.id }) { group ->
                    DialogOption(
                        text = if (showCount && group.id != ChannelGroup.ALL) "${group.title} · ${group.count}" else group.title,
                        selected = group.id == selectedId,
                        onClick = { onSelect(group.id) },
                    )
                }
            }
        }
        // Platform dialog back and tap-outside dismiss without changing the current group.
    }
}

@Composable
private fun SearchPill(title: String, selected: Boolean, onClick: () -> Unit) {
    GroupPill(ChannelGroup("search:$title", title, 0, special = true), selected = selected, onClick = onClick)
}

/** The guide search's "Shows" list: every airing of a show (past, on now and ahead), soonest first. */
@Composable
private fun GuideShowResults(
    query: String,
    channels: List<LiveChannel>,
    fromMs: Long,
    toMs: Long,
    generation: Any?,
    now: Long,
    onOpen: (LiveChannel, EpgProgram) -> Unit,
) {
    val tokens = MaterialTheme.nuvio
    val byKey = remember(channels) { channels.associateBy { it.key } }
    val q = query.trim()
    val results by produceState<List<Pair<String, EpgProgram>>?>(null, q, byKey, fromMs / HOUR_MS, generation) {
        if (q.length < 3) { value = emptyList(); return@produceState }
        delay(250) // typing
        value = runCatching { LiveTvRepository.titleAirings(q, byKey.keys, fromMs, toMs) }.getOrDefault(emptyList())
    }
    val list = results
    when {
        q.length < 3 -> GuideSearchNote(stringResource(Res.string.livetv_guide_search_type_more))
        list == null -> Unit
        list.isEmpty() -> GuideSearchNote(stringResource(Res.string.livetv_guide_search_no_shows))
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(RowGap),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = NuvioTokens.Space.s12, end = NuvioTokens.Space.s12,
                top = NuvioTokens.Space.s4, bottom = nuvioSafeBottomPadding(NuvioTokens.Space.s16),
            ),
        ) {
            items(list, key = { (ch, p) -> "$ch|${p.startMs}" }) { (key, p) ->
                val channel = byKey[key] ?: return@items
                val live = p.isLive(now)
                val replayable = !live && LiveTvCatchup.isReplayable(channel, p, now)
                val shape = RoundedCornerShape(NuvioTokens.Radius.lg)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(if (live) tokens.colors.accent.copy(alpha = 0.22f).compositeOver(tokens.colors.surfaceCard) else tokens.colors.surface)
                        .tvFocusRing().clickable { onOpen(channel, p) }
                        .padding(NuvioTokens.Space.s8),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s10),
                ) {
                    ChannelLogo(channel, width = 56.dp, height = 36.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            localizedGuideTitle(p.title),
                            style = MaterialTheme.typography.bodyMedium, color = tokens.colors.textPrimary,
                            fontWeight = if (live) FontWeight.SemiBold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            com.nuvio.app.features.livetv.sports.SportsDates.dayLabel(p.startMs) + " · " + formatClock(p.startMs) + " – " + formatClock(p.stopMs) + " · " + channel.name,
                            style = MaterialTheme.typography.labelSmall, color = tokens.colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (replayable) Icon(Icons.Rounded.Replay, contentDescription = null, tint = tokens.colors.textMuted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun GuideSearchNote(text: String) {
    Text(
        text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.nuvio.colors.textMuted,
        modifier = Modifier.fillMaxWidth().padding(NuvioTokens.Space.s16),
    )
}

@Composable
private fun GuideRoundButton(icon: ImageVector, description: String, onClick: () -> Unit, active: Boolean = false) {
    val tokens = MaterialTheme.nuvio
    Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(9.dp))
            .background(if (active) guideAccentColor().copy(alpha = 0.16f) else guideChannelColor())
            .tvFocusRing().clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon, contentDescription = description,
            tint = if (active) guideAccentColor() else tokens.colors.textPrimary,
            modifier = Modifier.size(NuvioTokens.Icon.md),
        )
    }
}

@Composable
internal fun ProgramDetailsDialog(
    channel: LiveChannel,
    program: EpgProgram,
    now: Long,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    /** Set when the show can be replayed from catch-up. */
    onReplay: (() -> Unit)? = null,
    /** Find in Nuvio: opens the show's movie or series page ("movie"/"series", TMDB id, name). */
    onOpenTitle: ((type: String, tmdbId: Int, title: String) -> Unit)? = null,
    onCheckAlternatives: (() -> Unit)? = null,
) {
    val tokens = MaterialTheme.nuvio
    val fromSchedule = program.eventScheduleEstimatedEnd != null
    var full by remember(channel.key, program) { mutableStateOf(program) }
    val findable = !fromSchedule && onOpenTitle != null && NuvioTitleFind.canLookUp(program, channel.name)
    var finding by remember(program) { mutableStateOf(false) }
    var pickFor by remember(program) { mutableStateOf<EpgProgram?>(null) }
    /** Fix match open for this show: the pick is saved and used by Find in Nuvio (and Recordings). */
    var fixFor by remember(program) { mutableStateOf<EpgProgram?>(null) }
    val fixes by com.nuvio.app.features.livetv.data.TitleMatchFixes.fixes.collectAsStateWithLifecycle()
    val findScope = rememberCoroutineScope()
    fun openPick(c: com.nuvio.app.features.livetv.data.TitleMatchFixes.Candidate) {
        onOpenTitle?.invoke(if (c.series) "series" else "movie", c.tmdbId, c.name)
    }
    LaunchedEffect(channel.key, program) {
        if (!fromSchedule) {
            optionalGuideDetails { LiveTvRepository.programDetails(channel.key, program.startMs) }
                ?.takeIf { program.matchesGuideAiring(it) }?.let { full = it }
        }
    }
    val schedules by remember { LiveTvRecordingScheduler.start(); LiveTvRecordingScheduler.schedules }.collectAsStateWithLifecycle()
    val scheduled = remember(schedules, program) { LiveTvRecordingScheduler.isScheduled(channel.key, program) }
    val user by LiveTvPreferences.userState.collectAsStateWithLifecycle()
    val reminded = remember(user.reminders, program) { user.reminders.any { it.channelKey == channel.key && it.startMs == program.startMs } }
    val upcoming = !fromSchedule && program.startMs > now
    val calendarBell = rememberCalendarLiveBell(full, channel, enabled = !fromSchedule)
    // Record: a show still to come or on now; a past show too when the channel keeps it in catch-up.
    val recordable = !fromSchedule && !LiveTvRepository.isPlaceholderTitle(program.title) &&
        (program.stopMs > now || LiveTvCatchup.isReplayable(channel, program, now))
    DialogSurface(onDismissRequest = onDismiss, title = com.nuvio.app.features.livetv.model.guideTitleWithSub(localizedGuideTitle(full.title), full.subTitle)) {
        Text(
            text = channel.name + "  ·  " + formatClock(full.startMs) + " – " + formatClock(full.stopMs) + (full.episode?.let { "  ·  $it" } ?: ""),
            style = MaterialTheme.typography.bodyMedium,
            color = tokens.colors.textSecondary,
        )
        if (fromSchedule) {
            Text(
                text = stringResource(
                    if (program.eventScheduleEstimatedEnd == true) Res.string.livetv_guide_event_estimated_end
                    else Res.string.livetv_guide_event_schedule,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = tokens.colors.textMuted,
            )
        }
        if (recordable || upcoming || calendarBell != null || findable) {
            Row(horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                // One clear match: its page. Otherwise a short list of likely titles to pick from.
                if (findable) Chip(
                    label = stringResource(if (finding) Res.string.livetv_find_in_nuvio_finding else Res.string.livetv_find_in_nuvio),
                    selected = false,
                    onClick = {
                        if (finding) return@Chip
                        finding = true
                        findScope.launch {
                            val match = NuvioTitleFind.clearMatch(full)
                            finding = false
                            if (match != null) openPick(match) else pickFor = full
                        }
                    },
                )
                // Find in Nuvio opens a different title with the same name: pick the right one.
                if (findable) Chip(
                    label = stringResource(Res.string.livetv_fix_match),
                    selected = com.nuvio.app.features.livetv.data.TitleMatchFixes.recordingKey(full.title) in fixes,
                    onClick = { fixFor = full },
                )
                calendarBell?.let { CalendarLiveBellChip(it) }
                if (upcoming) {
                    Chip(
                        label = stringResource(if (reminded) Res.string.livetv_reminder_set else Res.string.livetv_remind_me),
                        selected = reminded,
                        onClick = {
                            LiveTvReminders.start()
                            LiveTvReminders.toggle(Reminder(channel.key, channel.name, full.title, program.startMs))
                        },
                    )
                }
                if (recordable) Chip(
                    label = stringResource(if (scheduled) Res.string.livetv_rec_cancel else Res.string.livetv_rec_record),
                    selected = scheduled,
                    onClick = {
                        if (scheduled) LiveTvRecordingScheduler.cancel(channel.key, program.startMs)
                        else NuvioToastController.show(LiveTvRecordingScheduler.add(channel, full))
                        onDismiss()
                    },
                )
                val series = LiveTvRecordingScheduler.seriesFor(channel.key, program.title)
                if (recordable) Chip(
                    label = stringResource(Res.string.livetv_rec_series),
                    selected = series != null,
                    onClick = {
                        if (series != null) LiveTvRecordingScheduler.removeSeries(series.id)
                        else NuvioToastController.show(LiveTvRecordingScheduler.addSeries(channel, full))
                        onDismiss()
                    },
                )
                // Only the airings the guide marks as NEW (no repeats).
                if (recordable && series == null) Chip(
                    label = stringResource(Res.string.livetv_rec_series_new_only),
                    selected = false,
                    onClick = {
                        NuvioToastController.show(LiveTvRecordingScheduler.addSeries(channel, full, newOnly = true))
                        onDismiss()
                    },
                )
            }
        }
        full.category?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = tokens.colors.textMuted) }
        full.descriptionText?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = tokens.colors.textPrimary, maxLines = 12, overflow = TextOverflow.Ellipsis)
        }
        if (full.people.isNotEmpty()) {
            Text(full.people.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = tokens.colors.textMuted, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        pickFor?.let { p ->
            val series = NuvioTitleFind.seriesHint(p)
            FixMatchSheet(
                title = channel.name,
                scopeNote = localizedGuideTitle(p.title),
                key = "",
                initialQuery = NuvioTitleFind.queryOf(p, series),
                initialSeries = series,
                initialYear = NuvioTitleFind.yearOf(p, series),
                onDismiss = { pickFor = null },
                heading = stringResource(Res.string.livetv_find_in_nuvio_pick),
                onPicked = { c -> pickFor = null; openPick(c) },
            )
        }
        fixFor?.let { p ->
            val series = NuvioTitleFind.seriesHint(p)
            FixMatchSheet(
                title = localizedGuideTitle(p.title),
                scopeNote = stringResource(Res.string.livetv_fix_match_guide_scope),
                key = com.nuvio.app.features.livetv.data.TitleMatchFixes.recordingKey(p.title),
                initialQuery = NuvioTitleFind.queryOf(p, series),
                initialSeries = series,
                initialYear = NuvioTitleFind.yearOf(p, series),
                onDismiss = { fixFor = null },
            )
        }
        DialogButtons {
            DialogButton(text = stringResource(Res.string.action_close), onClick = onDismiss)
            if (onCheckAlternatives != null) DialogButton(text = stringResource(Res.string.livetv_guide_check_action), onClick = onCheckAlternatives)
            if (onReplay != null) {
                DialogButton(
                    text = stringResource(if (program.isLive(now)) Res.string.livetv_watch_from_start else Res.string.livetv_replay),
                    style = if (program.isLive(now)) DialogButtonStyle.Secondary else DialogButtonStyle.Primary,
                    onClick = onReplay,
                )
            }
            if (program.isLive(now)) {
                DialogButton(text = stringResource(Res.string.action_play), style = DialogButtonStyle.Primary, onClick = onPlay)
            }
        }
    }
}

/** A stretch of the guide with nothing listed. */
private class GuideGap(val startMs: Long, val stopMs: Long)

/**
 * The times between [fromMs] and [toMs] (already aired) that no show in [programs] covers, each
 * cut at the hour so every part can be replayed on its own.
 */
private fun pastGaps(programs: List<EpgProgram>, fromMs: Long, toMs: Long): List<GuideGap> {
    if (toMs <= fromMs) return emptyList()
    val hour = 3_600_000L
    val out = ArrayList<GuideGap>()
    var t = fromMs
    fun addGap(a: Long, b: Long) {
        var s = a
        while (s < b) {
            val nextHour = s - ((s % hour) + hour) % hour + hour
            val e = minOf(nextHour, b)
            if (e - s >= 60_000L) out += GuideGap(s, e)
            s = e
        }
    }
    for (p in programs.sortedBy { it.startMs }) {
        if (p.stopMs <= t) continue
        if (p.startMs >= toMs) break
        if (p.startMs > t) addGap(t, p.startMs)
        t = maxOf(t, p.stopMs)
        if (t >= toMs) break
    }
    if (t < toMs) addGap(t, toMs)
    return out
}

/** Bucket by eight rows so a one-row scroll need not requery the database. */
internal fun guideRowWindow(first: Int, last: Int, size: Int): IntRange {
    if (size <= 0) return IntRange.EMPTY
    val start = first.coerceIn(0, size - 1)
    val end = last.coerceIn(start, size - 1)
    return (start / 8 * 8 - 8).coerceAtLeast(0) until minOf(size, end / 8 * 8 + 16)
}
