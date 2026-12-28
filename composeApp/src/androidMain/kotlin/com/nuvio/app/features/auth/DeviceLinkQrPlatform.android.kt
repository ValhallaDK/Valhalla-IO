package com.nuvio.app.features.auth

import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

internal actual object DeviceLinkQrPlatform {
    actual val supported: Boolean = true

    @Composable
    actual fun isTelevision(): Boolean {
        val context = LocalContext.current
        val uiMode = LocalConfiguration.current.uiMode
        return remember(context, uiMode) {
            (uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION ||
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
        }
    }

    actual fun encode(verificationUrl: String): DeviceLinkQrMatrix? {
        // The link is the backend's user-facing URI; the QR does not contain any session
        // access token, refresh token, private device code, or nonce.
        if (verificationUrl.length !in 1..2048 ||
            !(verificationUrl.startsWith("https://", ignoreCase = true) ||
                verificationUrl.startsWith("http://", ignoreCase = true))) return null
        return runCatching {
            val bits = QRCodeWriter().encode(
                verificationUrl,
                BarcodeFormat.QR_CODE,
                0, 0,
                mapOf(
                    EncodeHintType.CHARACTER_SET to "UTF-8",
                    EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                    EncodeHintType.MARGIN to 4,
                ),
            )
            DeviceLinkQrMatrix(bits.width, BooleanArray(bits.width * bits.height) { i ->
                bits[i % bits.width, i / bits.width]
            })
        }.getOrNull()
    }
}
