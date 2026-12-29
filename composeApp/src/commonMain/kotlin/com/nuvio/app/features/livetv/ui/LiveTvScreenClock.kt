package com.nuvio.app.features.livetv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.LocalScreenActive
import com.nuvio.app.features.livetv.model.LiveTvClock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow

/** No periodic recomposition for a hidden navigation entry or a backgrounded app. */
@Composable
internal fun rememberLiveTvScreenClock(): State<Long> {
    val active = LocalScreenActive.current
    val ticks = remember(active) {
        flow {
            emit(LiveTvClock.nowMs())
            while (active) {
                delay(30_000L)
                emit(LiveTvClock.nowMs())
            }
        }
    }
    return ticks.collectAsStateWithLifecycle(initialValue = LiveTvClock.nowMs())
}
