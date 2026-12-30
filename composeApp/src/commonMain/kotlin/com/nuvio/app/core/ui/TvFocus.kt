package com.nuvio.app.core.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Television detection is provided by the Android host. Phones and other platforms keep the original UI. */
internal val LocalTvRemoteMode = staticCompositionLocalOf { false }

/** Observe the existing selectable/clickable focus target; never add a second, competing focus target. */
internal fun Modifier.tvFocusRing(): Modifier = composed {
    if (!LocalTvRemoteMode.current) {
        Modifier
    } else {
        var focused by remember { mutableStateOf(false) }
        Modifier.onFocusChanged { focused = it.isFocused }
            .drawWithContent {
                drawContent()
                val stroke = 3.dp.toPx()
                if (focused && size.width > stroke && size.height > stroke) {
                    drawRoundRect(
                        color = Color(0xFF79C7FF),
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                        style = Stroke(stroke),
                    )
                }
            }
    }
}
