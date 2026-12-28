package com.nuvio.app.features.auth

import androidx.compose.runtime.Composable

// The existing browser link-based login is retained on iOS.
internal actual object DeviceLinkQrPlatform {
    actual val supported: Boolean = false
    @Composable actual fun isTelevision(): Boolean = false
    actual fun encode(verificationUrl: String): DeviceLinkQrMatrix? = null
}
