package com.nuvio.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nuvio.app.features.settings.AppIconOption
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.launch_symbol
import org.jetbrains.compose.resources.painterResource

internal val LocalLaunchAnimationLoading = staticCompositionLocalOf<((Boolean) -> Unit)?> { null }
internal val LocalLaunchIcon = staticCompositionLocalOf { AppIconOption.ORIGINAL }

/** Show the approved artwork immediately. No fixed-length intro delays startup. */
@Composable
internal fun LaunchAnimation(onFinished: () -> Unit) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        withFrameNanos { }
        currentOnFinished()
    }
    Image(
        painter = painterResource(Res.drawable.launch_symbol),
        contentDescription = "ValhallaTV Mobile",
        modifier = Modifier.size(220.dp),
    )
}
