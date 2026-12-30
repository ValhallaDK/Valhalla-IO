package com.nuvio.app.core.ui

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import com.nuvio.app.AppScreenTab
import com.nuvio.app.RootTabHost
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class OriginalNavigationRemoteTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun originalFloatingNavigationRetainsFocusOnTabSwitchAndEntersPlaylistSetup() {
        val selected = mutableStateOf(AppScreenTab.Home)
        var opened = 0
        val tabs = listOf(AppScreenTab.Home to "Hjem", AppScreenTab.LiveTv to "Live-tv", AppScreenTab.Sports to "Sport")
        compose.setContent {
            NuvioTheme {
                CompositionLocalProvider(LocalTvRemoteMode provides true) {
                    val input = LocalInputModeManager.current
                    LaunchedEffect(input) { input.requestInputMode(InputMode.Keyboard) }
                    Column(Modifier.fillMaxSize()) {
                        FloatingNavigationBar(
                            items = tabs.map { (tab, label) ->
                                FloatingNavigationItem(label, selected.value == tab,
                                    { selected.value = tab }, icon = Icons.Filled.Home)
                            },
                            contentPadding = PaddingValues(0.dp),
                        )
                        RootTabHost(selected.value, modifier = Modifier.weight(1f)) { tab ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                NuvioPrimaryButton(
                                    text = if (tab == AppScreenTab.LiveTv) "Tilføj afspilningsliste" else "Åbn " + tab.name,
                                    modifier = Modifier.width(160.dp),
                                    onClick = { if (tab == AppScreenTab.LiveTv) opened++ },
                                )
                            }
                        }
                    }
                }
            }
        }
        compose.onNodeWithContentDescription("Hjem").performSemanticsAction(SemanticsActions.RequestFocus)
        compose.onNodeWithContentDescription("Hjem").assertIsFocused().performKeyInput { pressKey(Key.DirectionRight) }
        compose.onNodeWithContentDescription("Live-tv").assertIsFocused().performKeyInput { pressKey(Key.DirectionCenter) }
        compose.runOnIdle { assertEquals(AppScreenTab.LiveTv, selected.value) }
        compose.onNodeWithContentDescription("Live-tv").assertIsFocused().performKeyInput { pressKey(Key.DirectionDown) }
        compose.onNodeWithText("Tilføj afspilningsliste").assertIsFocused().performKeyInput { pressKey(Key.DirectionUp) }
        compose.onNodeWithContentDescription("Live-tv").assertIsFocused().performKeyInput { pressKey(Key.DirectionDown) }
        compose.onNodeWithText("Tilføj afspilningsliste").assertIsFocused().performKeyInput { pressKey(Key.DirectionCenter) }
        compose.runOnIdle { assertEquals(1, opened) }
    }
}
