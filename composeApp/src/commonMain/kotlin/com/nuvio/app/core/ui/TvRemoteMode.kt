package com.nuvio.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource

/** Enabled by the Android host only for television/Leanback devices. */
internal val LocalTvRemoteMode = staticCompositionLocalOf { false }

/** The active root tab is an explicit Up destination for TV's first content row. */
internal val LocalTvSelectedTabFocus = staticCompositionLocalOf<FocusRequester?> { null }

@Composable
internal fun Modifier.tvReturnToRootNavigation(): Modifier {
    val root = LocalTvSelectedTabFocus.current
    return if (LocalTvRemoteMode.current && root != null) {
        this.focusProperties { up = root }
    } else this
}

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

/** Compact Nuvio-style navigation with normal Compose D-pad targets on TV. */
@Composable
internal fun TvRemoteNavigationBar(
    items: List<FloatingNavigationItem>,
    active: Boolean,
    selectedTabFocus: FocusRequester = remember { FocusRequester() },
) {
    if (items.isEmpty()) return
    val tokens = MaterialTheme.nuvio
    val selectedIndex = items.indexOfFirst { it.selected }.coerceAtLeast(0)
    val labels = items.map { it.label }
    val requesters = remember(labels) { List(labels.size) { FocusRequester() } }
    val inputMode = LocalInputModeManager.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var barHasFocus by remember { mutableStateOf(false) }
    LaunchedEffect(active, selectedIndex, labels) {
        if (active && !barHasFocus) {
            // TV boxes paired with a remote may still start in Android touch mode.
            if (inputMode.inputMode != InputMode.Keyboard) inputMode.requestInputMode(InputMode.Keyboard)
            repeat(2) {
                withFrameNanos { }
                if (runCatching { selectedTabFocus.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth().background(tokens.colors.background)
            .safeDrawingPadding().padding(horizontal = 24.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.widthIn(max = 780.dp).fillMaxWidth()
                .clip(RoundedCornerShape(24.dp)).background(tokens.colors.surfaceElevated)
                .padding(5.dp)
                .onFocusChanged { barHasFocus = it.hasFocus }
                .focusGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEachIndexed { index, item ->
                val selected = item.selected
                val tint = tokens.colors.textPrimary
                val iconTint = if (selected) tokens.colors.borderFocus else tint
                val selectedSurface = tokens.colors.accent.copy(alpha = 0.18f).compositeOver(tokens.colors.surfaceElevated)
                val before = requesters.getOrNull(index - 1) ?: FocusRequester.Cancel
                val after = requesters.getOrNull(index + 1) ?: FocusRequester.Cancel
                Column(
                    modifier = Modifier.weight(1f)
                        .clip(RoundedCornerShape(15.dp))
                        .background(if (selected) selectedSurface else Color.Transparent)
                        .focusRequester(requesters[index])
                        .then(if (index == selectedIndex) Modifier.focusRequester(selectedTabFocus) else Modifier)
                        .focusProperties {
                            canFocus = active
                            left = if (rtl) after else before
                            right = if (rtl) before else after
                        }
                        .tvFocusRing()
                        .selectable(selected = selected, enabled = active, role = Role.Tab, onClick = item.onClick)
                        .heightIn(min = 52.dp)
                        .padding(horizontal = 4.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val drawable = item.drawable
                    if (drawable != null) {
                        Icon(painterResource(drawable), null, Modifier.size(24.dp), tint = iconTint)
                    } else {
                        Icon(item.icon ?: Icons.Filled.Person, null, Modifier.size(24.dp), tint = iconTint)
                    }
                    Text(item.label, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
                }
            }
        }
    }
}
