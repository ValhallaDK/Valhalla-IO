package com.nuvio.app.features.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.auth.DeviceLinkAuthFailure
import com.nuvio.app.core.auth.DeviceLinkAuthState
import com.nuvio.app.core.ui.NuvioLoadingIndicator
import com.nuvio.app.features.settings.AppBrandWordmark
import kotlin.math.floor
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.compose_auth_continue_without_account
import nuvio.composeapp.generated.resources.compose_auth_link_code_expired
import nuvio.composeapp.generated.resources.compose_auth_link_creating_code
import nuvio.composeapp.generated.resources.compose_auth_link_failed
import nuvio.composeapp.generated.resources.compose_auth_link_open_failed
import nuvio.composeapp.generated.resources.compose_auth_link_signing_in
import nuvio.composeapp.generated.resources.compose_auth_link_try_again
import nuvio.composeapp.generated.resources.compose_auth_link_waiting
import nuvio.composeapp.generated.resources.valhalla_auth_qr_sign_in
import nuvio.composeapp.generated.resources.valhalla_auth_qr_instructions
import nuvio.composeapp.generated.resources.valhalla_auth_qr_manual
import nuvio.composeapp.generated.resources.valhalla_auth_qr_email
import nuvio.composeapp.generated.resources.valhalla_auth_qr_open
import nuvio.composeapp.generated.resources.valhalla_auth_qr_unavailable
import org.jetbrains.compose.resources.stringResource

private val QrGold = Color(0xFFE5C47A)

/** A dedicated device approval screen avoids cramming the QR underneath the TV email form. */
@Composable
internal fun DeviceLinkQrScreen(
    state: DeviceLinkAuthState,
    television: Boolean,
    onStart: () -> Unit,
    onUseEmail: () -> Unit,
    onContinueWithoutAccount: () -> Unit,
) {
    val waiting = state as? DeviceLinkAuthState.Waiting
    val matrix = remember(waiting?.verificationUrl) {
        waiting?.verificationUrl?.let(DeviceLinkQrPlatform::encode)
    }
    val manualFocus = remember { FocusRequester() }
    // Give the remote a clear focus target while the code is being generated.
    LaunchedEffect(television) {
        if (television) runCatching { manualFocus.requestFocus() }
    }
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        val wide = maxWidth >= 740.dp
        val qrSize = if (wide) 254.dp else 224.dp
        Box(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (wide) 44.dp else 24.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (wide) {
                Row(
                    modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(46.dp),
                ) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        QrBrandAndCode(matrix, state, qrSize)
                    }
                    Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        QrLoginDetails(state, matrix, television, manualFocus, onStart, onUseEmail, onContinueWithoutAccount)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    QrBrandAndCode(matrix, state, qrSize)
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        QrLoginDetails(state, matrix, television, manualFocus, onStart, onUseEmail, onContinueWithoutAccount)
                    }
                }
            }
        }
    }
}

@Composable
private fun QrBrandAndCode(matrix: DeviceLinkQrMatrix?, state: DeviceLinkAuthState, qrSize: Dp) {
    AppBrandWordmark(contentDescription = null, modifier = Modifier.height(48.dp))
    Spacer(Modifier.height(20.dp))
    if (matrix != null) {
        val description = stringResource(Res.string.valhalla_auth_qr_sign_in)
        Canvas(Modifier.size(qrSize).semantics { contentDescription = description }) {
            // Integer physical-pixel modules (no blurred edges); ZXing includes the white quiet zone.
            drawRect(Color.White)
            val module = floor(minOf(size.width, size.height) / matrix.side).coerceAtLeast(1f)
            val left = floor((size.width - module * matrix.side) / 2f)
            val top = floor((size.height - module * matrix.side) / 2f)
            for (y in 0 until matrix.side) for (x in 0 until matrix.side) {
                if (matrix[x, y]) drawRect(
                    color = Color.Black,
                    topLeft = Offset(left + x * module, top + y * module),
                    size = Size(module, module),
                )
            }
        }
    } else if (state == DeviceLinkAuthState.Starting || state == DeviceLinkAuthState.Idle) {
        Box(Modifier.size(qrSize), contentAlignment = Alignment.Center) {
            NuvioLoadingIndicator(modifier = Modifier.size(36.dp), color = QrGold)
        }
    }
}

@Composable
private fun QrLoginDetails(
    state: DeviceLinkAuthState,
    matrix: DeviceLinkQrMatrix?,
    television: Boolean,
    manualFocus: FocusRequester,
    onStart: () -> Unit,
    onUseEmail: () -> Unit,
    onContinueWithoutAccount: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    var linkFailed by remember(state) { mutableStateOf(false) }
    Text(
        stringResource(Res.string.valhalla_auth_qr_sign_in),
        color = AuthTextPrimary,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.SemiBold,
    )
    when (state) {
        DeviceLinkAuthState.Idle, DeviceLinkAuthState.Starting -> Text(
            stringResource(Res.string.compose_auth_link_creating_code),
            color = AuthTextSecondary,
        )
        is DeviceLinkAuthState.Waiting -> {
            Text(
                stringResource(if (matrix != null) Res.string.valhalla_auth_qr_instructions else Res.string.valhalla_auth_qr_unavailable),
                color = AuthTextPrimary,
                style = MaterialTheme.typography.bodyLarge,
            )
            // Always retain a readable manual code, including for TVs with no browser.
            val manualUrl = state.verificationUrl.substringBefore('?').substringBefore('#')
            Text(
                stringResource(Res.string.valhalla_auth_qr_manual, manualUrl),
                color = AuthTextSecondary,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                state.code, color = QrGold,
                fontSize = 34.sp, lineHeight = 40.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 3.sp,
            )
            Text(
                stringResource(if (state.isCompleting) Res.string.compose_auth_link_signing_in else Res.string.compose_auth_link_waiting),
                color = AuthTextSecondary,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (!television) {
                QrActionButton(
                    stringResource(Res.string.valhalla_auth_qr_open),
                    enabled = !state.isCompleting,
                ) {
                    linkFailed = runCatching { uriHandler.openUri(state.verificationUrl) }.isFailure
                }
                if (linkFailed) Text(
                    stringResource(Res.string.compose_auth_link_open_failed),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        is DeviceLinkAuthState.Failed -> {
            Text(
                stringResource(when (state.reason) {
                    DeviceLinkAuthFailure.Expired -> Res.string.compose_auth_link_code_expired
                    else -> Res.string.compose_auth_link_failed
                }),
                color = MaterialTheme.colorScheme.error,
            )
            QrActionButton(stringResource(Res.string.compose_auth_link_try_again), onClick = onStart)
        }
    }
    val completing = (state as? DeviceLinkAuthState.Waiting)?.isCompleting == true
    QrActionButton(
        stringResource(Res.string.valhalla_auth_qr_email),
        modifier = Modifier.focusRequester(manualFocus),
        enabled = !completing,
        onClick = onUseEmail,
    )
    QrActionButton(
        stringResource(Res.string.compose_auth_continue_without_account),
        enabled = !completing,
        onClick = onContinueWithoutAccount,
    )
}

/** Highlight focus visibly when navigating with a Chromecast/Android TV remote. */
@Composable
private fun QrActionButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(48.dp).onFocusChanged { focused = it.isFocused },
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, if (focused && enabled) QrGold else AuthFieldBorder),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (focused && enabled) QrGold else AuthFieldBackground,
            contentColor = if (focused && enabled) Color(0xFF17120A) else AuthTextPrimary,
        ),
    ) { Text(text, style = MaterialTheme.typography.titleSmall) }
}
