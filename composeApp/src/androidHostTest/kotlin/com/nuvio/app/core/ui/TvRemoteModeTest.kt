package com.nuvio.app.core.ui

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.nuvio.app.AppScreenTab
import com.nuvio.app.RootTabHost
import com.nuvio.app.features.livetv.ui.TvPlaylistSetupAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.ExperimentalTestApi
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class TvRemoteModeTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun directionalKeysAndOkAreReservedForTvNavigation() {
        listOf(Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight,
            Key.DirectionCenter, Key.Enter).forEach { assertTrue(it.isTvNavigationKey()) }
        assertFalse(Key.Spacebar.isTvNavigationKey())
    }

    @Test
    fun remoteCanMoveFocusAndSelectAnotherTab() {
        val selected = mutableStateOf(0)
        val titles = listOf("Hjem", "TV-guide", "Indstillinger")
        compose.setContent {
            NuvioTheme {
                CompositionLocalProvider(LocalTvRemoteMode provides true) {
                    TvRemoteNavigationBar(
                        items = titles.mapIndexed { index, name ->
                            FloatingNavigationItem(name, selected.value == index,
                                { selected.value = index }, icon = Icons.Filled.Home)
                        },
                        active = true,
                    )
                }
            }
        }
        compose.onNodeWithText("Hjem").assertIsFocused().performKeyInput {
            pressKey(Key.DirectionRight)
        }
        compose.onNodeWithText("TV-guide").assertIsFocused().performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        compose.runOnIdle { assertEquals(1, selected.value) }
    }

    /** Regression for the real root tab host, not just an isolated navigation row. */
    @Test
    fun remoteCanEnterFreshLiveTvSetupReturnToSelectedTabAndActivatePlaylist() {
        val selected = mutableStateOf(AppScreenTab.Home)
        var opened = 0
        val tabs = listOf(AppScreenTab.Home to "Hjem", AppScreenTab.LiveTv to "Live-tv", AppScreenTab.Sports to "Sport")
        compose.setContent {
            NuvioTheme {
                val rootFocus = remember { FocusRequester() }
                CompositionLocalProvider(
                    LocalTvRemoteMode provides true,
                    LocalTvSelectedTabFocus provides rootFocus,
                ) {
                    Column(Modifier.fillMaxSize()) {
                        TvRemoteNavigationBar(
                            items = tabs.map { (tab, label) ->
                                FloatingNavigationItem(label, selected.value == tab,
                                    { selected.value = tab }, icon = Icons.Filled.Home)
                            },
                            active = true,
                            selectedTabFocus = rootFocus,
                        )
                        RootTabHost(selected.value, modifier = Modifier.weight(1f)) { tab ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (tab == AppScreenTab.LiveTv) {
                                    TvPlaylistSetupAction("Tilføj afspilningsliste") { opened++ }
                                } else {
                                    TvPlaylistSetupAction("Åbn " + tab.name) {}
                                }
                            }
                        }
                    }
                }
            }
        }
        compose.onNodeWithText("Hjem").assertIsFocused().performKeyInput { pressKey(Key.DirectionRight) }
        compose.onNodeWithText("Live-tv").assertIsFocused().performKeyInput { pressKey(Key.DirectionCenter) }
        compose.runOnIdle { assertEquals(AppScreenTab.LiveTv, selected.value) }
        // Switching the RootTabHost must not clear the persistent nav bar's focus.
        compose.onNodeWithText("Live-tv").assertIsFocused().performKeyInput { pressKey(Key.DirectionDown) }
        compose.onNodeWithText("Tilføj afspilningsliste").assertIsFocused().performKeyInput { pressKey(Key.DirectionUp) }
        compose.onNodeWithText("Live-tv").assertIsFocused().performKeyInput { pressKey(Key.DirectionDown) }
        compose.onNodeWithText("Tilføj afspilningsliste").assertIsFocused().performKeyInput { pressKey(Key.DirectionCenter) }
        compose.runOnIdle { assertEquals(1, opened) }
    }
}
