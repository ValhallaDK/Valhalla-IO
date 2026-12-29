package com.nuvio.app.features.livetv.data

import android.app.Application
import android.database.sqlite.SQLiteOpenHelper
import com.nuvio.app.features.livetv.model.*
import com.nuvio.app.features.livetv.sports.GuideSearch
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.mockwebserver.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.*

/** Exercises the real queue, HTTP/files, parsers and SQLite. Preferences contain only fixtures. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class GuideRefreshRepositoryTest {
    @Test fun batchOnceRetainOldGuideAndSkipTransportOnlyChanges() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        // These data-only tests do not start the activity/provider that normally restores it.
        com.nuvio.vpn.android.VpnPlaybackProtection::class.java.getDeclaredMethod("initialize", android.content.Context::class.java)
            .apply { isAccessible = true }.invoke(null, context)
        com.nuvio.vpn.android.VpnPlaybackProtection.setActiveUserProfile(1)
        val helperField = EpgStore::class.java.getDeclaredField("helper").apply { isAccessible = true }
        (helperField.get(null) as? SQLiteOpenHelper)?.close(); helperField.set(null, null)
        context.deleteDatabase("livetv_guide.db")
        File(context.filesDir, "livetv").deleteRecursively()
        LiveTvFiles.initialize(context); EpgStore.initialize(context)
        @Suppress("UNCHECKED_CAST")
        val reportLines = LiveTvLoadReport::class.java.getDeclaredField("_lines").apply { isAccessible = true }
            .get(null) as MutableStateFlow<List<String>>
        val now = System.currentTimeMillis()
        var title = "First programme"
        var transport = "first"
        var secondRequested: CountDownLatch? = null
        var releaseSecond: CountDownLatch? = null
        var guideDownloads = 0
        val fmt = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        fun guide() = buildString {
            append("<?xml version=\"1.0\"?><tv>")
            repeat(40) { append("<channel id=\"c$it\"><display-name>Channel $it</display-name></channel>") }
            repeat(40) { append("<programme channel=\"c$it\" start=\"${fmt.format(Date(now - 60_000))}\" stop=\"${fmt.format(Date(now + 3_600_000))}\"><title>$title</title></programme>") }
            append("</tv>")
        }
        fun playlist(offset: Int) = buildString {
            append("#EXTM3U\n")
            repeat(20) { val id = offset + it
                append("#EXTINF:-1 tvg-id=\"c$id\" group-title=\"Fixture\",Channel $id\n")
                append("http://stream.example.invalid/channel-$id.ts?token=$transport\n")
            }
        }
        val server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                if (request.path == "/two.m3u") {
                    secondRequested?.countDown()
                    check(releaseSecond?.await(15, TimeUnit.SECONDS) != false)
                }
                return MockResponse().setBody(if (request.path == "/guide.xml") { guideDownloads++; guide() }
                    else playlist(if (request.path == "/one.m3u") 0 else 20))
            }
        }
        server.start()
        var sources = listOf("one", "two").map { PlaylistSource(it, it, server.url("/$it.m3u").toString(), useEmbeddedEpg = false, sportsOnly = it == "two") }
        var guides = listOf(EpgSource("guide", "Guide", server.url("/guide.xml").toString()))
        var clock = now
        mockkObject(LiveTvClock)
        every { LiveTvClock.nowMs() } answers { clock }
        mockkObject(LiveTvPreferences)
        every { LiveTvPreferences.currentPlaylists() } answers { sources }
        every { LiveTvPreferences.currentEpgSources() } answers { guides }
        every { LiveTvPreferences.currentSettings() } returns LiveTvSettings(playlistRefreshHours = 24, epgRefreshHours = 24)
        every { LiveTvPreferences.currentUserState() } returns LiveUserState()
        var hidden = HiddenEverywhere(emptyList())
        every { LiveTvPreferences.currentHiddenEverywhere() } answers { hidden }
        every { LiveTvPreferences.updatePlaylists(any()) } answers { sources = firstArg<(List<PlaylistSource>) -> List<PlaylistSource>>().invoke(sources) }
        every { LiveTvPreferences.updateEpgSources(any()) } answers { guides = firstArg<(List<EpgSource>) -> List<EpgSource>>().invoke(guides) }
        val queue = LiveTvRepository::class.java.getDeclaredField("refreshQueue").apply { isAccessible = true }.get(null) as GuideRefreshQueue
        suspend fun update(request: GuideRefreshRequest) = withTimeout(25_000) { queue.submit(request) }
        fun matched() = LiveTvLoadReport.lines.value.count { "Guide update: final matching/storage took" in it }
        fun stored() = EpgStore.range(now - 1, now + 1, light = false).values.flatten()
        fun sportsKeys() = LiveTvRepository.channels.value.filter { it.sourceId == "two" }.mapTo(HashSet()) { it.key }
        // Use the same storage query as Sportshub, not the guide's UI viewport cache.
        fun sportTitles(): Map<String, String> = buildMap<String, String> {
            GuideSearch.Store.scanListings(now - 120_000L, now + 1L, now, requireComplete = true) { key, _, _, title, _, _ ->
                put(key, title)
            }
        }.filterKeys { it in sportsKeys() }
        @Suppress("UNCHECKED_CAST")
        val pending = LiveTvRepository::class.java.getDeclaredField("pendingCategorySelection").apply { isAccessible = true }
            .get(null) as MutableStateFlow<Set<String>>
        try {
            pending.value = setOf("one", "two")
            update(GuideRefreshRequest(forcePlaylists = true, forceEpg = true))
            assertEquals(40, LiveTvRepository.channels.value.size, "Catalogue must be selectable before EPG")
            assertEquals(0, guideDownloads, "Do not download EPG while category selection is pending")
            assertTrue(stored().isEmpty())
            pending.value = emptySet()
            update(GuideRefreshRequest(forceEpg = true))
            assertEquals(40, EpgStore.autoMatches().size, LiveTvLoadReport.lines.value.joinToString("\n"))
            assertEquals(40, stored().size)
            assertEquals(20, sportsKeys().size)
            assertEquals(sportsKeys(), sportTitles().keys, "Sports-only playlist must receive the full selected EPG")
            assertTrue(sportTitles().values.all { it == "First programme" })
            val browseKey = LiveTvRepository.channels.value.first { it.sourceId == "one" }.key
            LiveTvRepository.programsIn(listOf(browseKey), now - 1L, now + 1L)
            assertEquals(sportsKeys(), sportTitles().keys, "A narrow guide read must not evict Sportshub listings")
            val initialDownloads = guideDownloads
            val hideOne = HiddenEverywhere(listOf(HiddenView(emptySet(), setOf("one::Fixture"))))
            hidden = hideOne
            reportLines.value = emptyList()
            update(GuideRefreshRequest(download = false))
            assertEquals(20, EpgStore.autoMatches().size, "Selected groups must invalidate the cached guide")
            assertEquals(20, stored().size)
            assertEquals(sportsKeys(), sportTitles().keys, "Hiding the browsing group must not remove Sports-only guide data")
            assertEquals(initialDownloads, guideDownloads, "Reuse the raw XMLTV file")
            assertEquals(1, matched())
            hidden = HiddenEverywhere(listOf(HiddenView(emptySet(), setOf("one::Fixture", "two::Fixture"))))
            update(GuideRefreshRequest(forceEpg = true))
            assertTrue(stored().isEmpty(), "No hidden-channel listings retained")
            assertEquals(initialDownloads, guideDownloads, "Skip an unused guide source")
            hidden = HiddenEverywhere(emptyList())
            update(GuideRefreshRequest(download = false))
            assertEquals(40, stored().size, "Re-enable categories from the cached XMLTV")
            assertEquals(initialDownloads, guideDownloads)
            val previousGeneration = LiveTvRepository.guideGeneration.value
            title = "New programme"
            secondRequested = CountDownLatch(1); releaseSecond = CountDownLatch(1)
            reportLines.value = emptyList()
            val first = async(Dispatchers.Default) { update(GuideRefreshRequest(forcePlaylists = true)) }
            assertTrue(secondRequested!!.await(10, TimeUnit.SECONDS))
            val second = async(start = CoroutineStart.UNDISPATCHED) { update(GuideRefreshRequest(forceEpg = true)) }
            assertTrue(stored().all { it.title == "First programme" })
            releaseSecond!!.countDown(); first.await(); second.await()
            assertEquals(1, matched())
            assertEquals(40, stored().size)
            assertTrue(stored().all { it.title == "New programme" })
            assertTrue(LiveTvRepository.guideGeneration.value > previousGeneration, "Guide update must notify the Sportshub matcher")
            assertEquals(sportsKeys(), sportTitles().keys)
            assertTrue(sportTitles().values.all { it == "New programme" }, "Sportshub database query must see the refreshed listings")
            reportLines.value = emptyList()
            transport = "new-token"
            update(GuideRefreshRequest(forceIds = setOf("one", "two", "guide")))
            assertEquals(0, matched(), "Unchanged decoded guide and URL-only playlist changes must not match again")
            val downloads = guideDownloads
            update(GuideRefreshRequest(download = false, rebuildChannels = true))
            assertEquals(downloads, guideDownloads)
            assertEquals(0, matched())
            update(GuideRefreshRequest(forceEpg = true))
            assertEquals(1, matched(), "Explicit repair must match unchanged files")
            assertEquals(downloads + 1, guideDownloads)
            reportLines.value = emptyList()
            clock += 13 * 3_600_000L
            update(GuideRefreshRequest(quiet = true))
            assertEquals(1, matched(), "An unchanged feed still needs to advance its stored time horizon")
            println("Synthetic guide integration: 40 channels, burst=1 match; transport-only=0 matches; explicit repair=1 match")
        } finally {
            pending.value = emptySet()
            releaseSecond?.countDown()
            server.shutdown()
            unmockkObject(LiveTvPreferences, LiveTvClock)
            (helperField.get(null) as? SQLiteOpenHelper)?.close(); helperField.set(null, null)
        }
    }
}
