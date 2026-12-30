package com.nuvio.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource

/** Enabled by the Android host only for television/Leanback devices. */
internal val LocalTvRemoteMode = staticCompositionLocalOf { false }

internal fun Key.isTvNavigationKey(): Boolean =
    this == Key.DirectionUp || this == Key.DirectionDown ||
        this == Key.DirectionLeft || this == Key.DirectionRight ||
        this == Key.DirectionCenter || this == Key.Enter

/** Add an unambiguous Valhalla IO ice-blue selection outline without changing touch layouts. */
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

/** Regular Compose focus targets, rather than a touch-only floating navigation gesture. */
@Composable
internal fun TvRemoteNavigationBar(items: List<FloatingNavigationItem>, active: Boolean) {
    val selectedIndex = items.indexOfFirst { it.selected }.coerceAtLeast(0)
    val requester = remember { FocusRequester() }
    val inputMode = LocalInputModeManager.current
    LaunchedEffect(active, selectedIndex, items.size) {
        if (active && items.isNotEmpty()) {
            // A TV host (or a remote paired after touch input) can still be in touch mode.
            // Establish keyboard focus before requesting the selected tab. No touch layouts
            // use this TV-specific navigation bar.
            if (inputMode.inputMode != InputMode.Keyboard) {
                inputMode.requestInputMode(InputMode.Keyboard)
            }
            // Wait for the selected tab to be attached after a navigation transition.
            // A second frame is enough for the platform input-mode transition to settle.
            repeat(2) {
                withFrameNanos { }
                if (runCatching { requester.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
            }
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF141719))
            .safeDrawingPadding().padding(horizontal = 24.dp, vertical = 6.dp).focusGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEachIndexed { index, item ->
            val tint = if (item.selected) Color(0xFF79C7FF) else Color.White
            Column(
                modifier = Modifier.weight(1f)
                    .background(if (item.selected) Color(0xFF17283B) else Color.Transparent, RoundedCornerShape(10.dp))
                    .then(if (index == selectedIndex) Modifier.focusRequester(requester) else Modifier)
                    // Selectable's default focusability can depend on the input mode.
                    // An active TV tab is a real remote focus target even when touch is present.
                    .focusProperties { canFocus = active }
                    .tvFocusRing()
                    .selectable(selected = item.selected, enabled = active, role = Role.Tab, onClick = item.onClick)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                val drawable = item.drawable
                if (drawable != null) {
                    Icon(painterResource(drawable), null, Modifier.size(24.dp), tint = tint)
                } else {
                    Icon(item.icon ?: Icons.Filled.Person, null, Modifier.size(24.dp), tint = tint)
                }
                Text(item.label, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
            }
        }
    }
}
