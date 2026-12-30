package com.nuvio.app.features.livetv.ui

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import com.nuvio.app.core.ui.DialogButton
import com.nuvio.app.core.ui.DialogButtonStyle
import com.nuvio.app.core.ui.LocalTvRemoteMode
import com.nuvio.app.core.ui.NuvioTheme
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
class PlaylistContentRemoteTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun selectCategoriesWithOkAndReachContinueWithoutScrollingToEnd() {
        var continued = 0
        compose.setContent {
            NuvioTheme {
                CompositionLocalProvider(LocalTvRemoteMode provides true) {
                    val input = LocalInputModeManager.current
                    LaunchedEffect(input) { input.requestInputMode(InputMode.Keyboard) }
                    val primary = remember { FocusRequester() }
                    var denmark by remember { mutableStateOf(false) }
                    var sweden by remember { mutableStateOf(false) }
                    Column(Modifier.fillMaxWidth()) {
                        ContentPickerRow("Danmark", "40", if (denmark) ToggleableState.On else ToggleableState.Off,
                            actionFocus = primary, onToggle = { denmark = !denmark })
                        ContentPickerRow("Sverige", "30", if (sweden) ToggleableState.On else ToggleableState.Off,
                            actionFocus = primary, onToggle = { sweden = !sweden })
                        ContentPickerRow("Norge", "25", ToggleableState.Off, actionFocus = primary, onToggle = {})
                        DialogButton("Næste", onClick = { continued++ }, modifier = Modifier.focusRequester(primary),
                            style = DialogButtonStyle.Primary)
                    }
                }
            }
        }
        compose.onNodeWithText("Danmark").performSemanticsAction(SemanticsActions.RequestFocus)
        compose.onNodeWithText("Danmark").assertIsFocused().performKeyInput { pressKey(Key.DirectionCenter) }
        compose.onNodeWithText("Danmark").assertIsOn().performKeyInput { pressKey(Key.DirectionDown) }
        compose.onNodeWithText("Sverige").assertIsFocused().performKeyInput { pressKey(Key.DirectionCenter) }
        compose.onNodeWithText("Sverige").assertIsOn().performKeyInput { pressKey(Key.DirectionRight) }
        compose.onNodeWithText("Næste").assertIsFocused().performKeyInput { pressKey(Key.DirectionCenter) }
        compose.runOnIdle { assertEquals(1, continued) }
    }
}
