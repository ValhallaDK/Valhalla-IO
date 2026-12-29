package com.nuvio.app.features.livetv.ui

import com.nuvio.app.features.livetv.model.EpgProgram
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GuideViewportPerformanceTest {
    private val hour = 3_600_000L
    private fun program(start: Long, stop: Long) = EpgProgram(start, stop, "Programme")
    private fun visible(items: List<EpgProgram>, window: GuideTimeWindow, tv: Boolean, focus: Int? = null) =
        guideVisibleIndices(items, window, tv, focus, EpgProgram::startMs, EpgProgram::stopMs)

    @Test
    fun twoDayGuideComposesOnlyVisibleAndOverscanCells() {
        val schedule = List(48 * 4) { i -> program(i * hour / 4, (i + 1) * hour / 4) }
        val viewport = guideTimeWindow(0L, 48 * hour, 24 * hour, 3 * hour, false)
        val mobile = visible(schedule, viewport, false)
        assertEquals(20, mobile.size) // 3h viewport + 2h overscan, 15-minute listings.
        assertEquals(192, schedule.size)
        assertTrue(schedule.indices.filter { schedule[it].startMs < 27 * hour && schedule[it].stopMs > 24 * hour }.all { it in mobile })
        val tv = visible(schedule, guideTimeWindow(0L, 48 * hour, 24 * hour, 3 * hour, true), true)
        assertEquals(30, tv.size) // 7h band + one focusable neighbour at either side.
        assertTrue(tv.size < schedule.size / 5)
    }

    @Test
    fun smallScrollsShareBucketsAndLargeJumpsAreImmediate() {
        val a = guideTimeWindow(0, 48 * hour, 12 * hour + 60_000, 2 * hour, false)
        val b = guideTimeWindow(0, 48 * hour, 12 * hour + 120_000, 2 * hour, false)
        assertEquals(a, b)
        assertTrue(shouldAnimateGuideJump(100, 800, 600))
        assertFalse(shouldAnimateGuideJump(100, 50_000, 600))
        assertTrue(shouldAnimateGuideJump(100, 100, 0))
    }

    @Test
    fun longOverlappingAiringAndSparseTvNeighboursRemainReachable() {
        val rows = listOf(
            program(0, hour), program(2 * hour, 3 * hour), program(5 * hour, 14 * hour),
            program(23 * hour, 24 * hour), program(30 * hour, 31 * hour),
        )
        val window = GuideTimeWindow(10 * hour, 12 * hour)
        assertEquals(listOf(2), visible(rows, window, false))
        assertEquals(listOf(1, 2, 3), visible(rows, window, true))
        assertEquals(listOf(0, 1, 2, 3), visible(rows, window, true, focus = 0))
        assertEquals(listOf(1, 2, 3), visible(rows, window, true, focus = 99))
        assertFalse(window.overlaps(12 * hour, 13 * hour))
        assertFalse(window.overlaps(9 * hour, 10 * hour))
    }

    @Test
    fun windowsClampAtBothEndsAndDoNotIncludeInvalidRows() {
        assertEquals(0L, guideTimeWindow(0, 48 * hour, -hour, hour, true).fromMs)
        assertEquals(48 * hour, guideTimeWindow(0, 48 * hour, 100 * hour, 4 * hour, false).toMs)
        assertEquals(GuideTimeWindow(10, 10), guideTimeWindow(10, 10, 10, hour, false))
        assertEquals(emptyList(), visible(listOf(program(20, 20), program(30, 25)), GuideTimeWindow(0, 100), false))
    }

    @Test
    fun verticalWindowReusesOverlappingRowsAndEvictsOldOnes() {
        val p = program(0, hour)
        val previous = (0..23).associate { "channel-$it" to listOf(p) }
        val next = (8..31).map { "channel-$it" }
        val needed = guideRowsToRead(next, previous)
        assertEquals((24..31).map { "channel-$it" }, needed)
        val result = retainGuideRows(next, previous, needed.associateWith { listOf(p) })
        assertEquals(next.toSet(), result.keys)
        assertEquals(24, result.size)
        assertFalse("channel-0" in result)
        assertEquals(listOf("empty"), guideRowsToRead(listOf("empty", "channel-10"), previous + ("empty" to emptyList())))
        assertEquals(listOf(p), result["channel-10"])
    }
}
