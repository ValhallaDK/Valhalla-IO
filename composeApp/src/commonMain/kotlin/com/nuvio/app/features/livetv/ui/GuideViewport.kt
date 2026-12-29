package com.nuvio.app.features.livetv.ui

import com.nuvio.app.features.livetv.model.EpgProgram

private const val HALF_HOUR_MS = 30L * 60L * 1000L

/** Half-open, bucketed composition window; the underlying guide remains complete. */
internal data class GuideTimeWindow(val fromMs: Long, val toMs: Long) {
    fun overlaps(startMs: Long, stopMs: Long): Boolean =
        toMs > fromMs && stopMs > startMs && startMs < toMs && stopMs > fromMs
}

/** Rounding and overscan avoid rebuilding every cell on each pixel of scrolling. */
internal fun guideTimeWindow(
    gridStart: Long,
    gridEnd: Long,
    viewportStart: Long,
    viewportDuration: Long,
    television: Boolean,
): GuideTimeWindow {
    if (gridEnd <= gridStart) return GuideTimeWindow(gridStart, gridStart)
    val span = gridEnd - gridStart
    val start = (viewportStart - gridStart).coerceIn(0L, span - 1L)
    val end = start + viewportDuration.coerceIn(1L, span - start)
    val padding = HALF_HOUR_MS * if (television) 4 else 2
    val bucketStart = start / HALF_HOUR_MS * HALF_HOUR_MS
    val bucketEnd = ((end - 1) / HALF_HOUR_MS + 1) * HALF_HOUR_MS
    return GuideTimeWindow(
        gridStart + (bucketStart - padding).coerceAtLeast(0L),
        gridStart + minOf(span, bucketEnd + padding),
    )
}

/**
 * Return original indices so cells retain identity as the window moves. TV navigation also
 * needs the nearest cell on either side, even after a gap, and an already-focused cell.
 * No assumption about sorting or overlapping provider listings is necessary.
 */
internal fun <T> guideVisibleIndices(
    items: List<T>,
    window: GuideTimeWindow,
    television: Boolean,
    focusedIndex: Int? = null,
    start: (T) -> Long,
    stop: (T) -> Long,
): List<Int> {
    val result = ArrayList<Int>()
    var before = -1
    var beforeEnd = Long.MIN_VALUE
    var after = -1
    var afterStart = Long.MAX_VALUE
    items.forEachIndexed { index, item ->
        val a = start(item)
        val b = stop(item)
        if (b <= a) return@forEachIndexed
        if (window.overlaps(a, b)) {
            result += index
        } else if (television) {
            if (b <= window.fromMs && b > beforeEnd) {
                before = index
                beforeEnd = b
            }
            if (a >= window.toMs && a < afterStart) {
                after = index
                afterStart = a
            }
        }
    }
    if (television) {
        if (before >= 0) result += before
        if (after >= 0) result += after
        if (focusedIndex != null && focusedIndex in items.indices) result += focusedIndex
        return result.distinct().sorted()
    }
    return result
}

/** Empty rows are retried on the next window, because a temporary DB read can return empty. */
internal fun guideRowsToRead(
    keys: List<String>,
    cached: Map<String, List<EpgProgram>>,
): List<String> = keys.filter { cached[it].isNullOrEmpty() }

/** Only keep the current vertical window, never accumulate the whole playlist in memory. */
internal fun retainGuideRows(
    keys: List<String>,
    cached: Map<String, List<EpgProgram>>,
    fetched: Map<String, List<EpgProgram>>,
): Map<String, List<EpgProgram>> = buildMap {
    for (key in keys) put(key, fetched[key] ?: cached[key].orEmpty())
}

/** A jump across several viewport widths shouldn't animate through thousands of cells. */
internal fun shouldAnimateGuideJump(currentPx: Int, targetPx: Int, viewportPx: Int): Boolean =
    kotlin.math.abs(targetPx.toLong() - currentPx.toLong()) <= 2L * viewportPx.coerceAtLeast(1)
