package com.nuvio.app.features.auth

import androidx.compose.runtime.Composable

/** Square QR matrix including a standard four-module quiet zone. */
internal class DeviceLinkQrMatrix(
    val side: Int,
    private val cells: BooleanArray,
) {
    operator fun get(x: Int, y: Int): Boolean = cells[y * side + x]
}

internal expect object DeviceLinkQrPlatform {
    val supported: Boolean
    @Composable fun isTelevision(): Boolean
    /** Encode only the public verification URI, never the device token or nonce. */
    fun encode(verificationUrl: String): DeviceLinkQrMatrix?
}
