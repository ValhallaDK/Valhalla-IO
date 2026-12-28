package com.nuvio.app.features.auth

import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeviceLinkQrTest {
    @Test
    fun qrEncodesExactPublicVerificationUrlWithQuietZone() {
        val verificationUri = "https://nuvio.tv/link?code=ABC123"
        val matrix = assertNotNull(DeviceLinkQrPlatform.encode(verificationUri))
        for (i in 0 until matrix.side) for (q in 0 until 4) {
            assertTrue(!matrix[i, q] && !matrix[i, matrix.side - 1 - q] &&
                !matrix[q, i] && !matrix[matrix.side - 1 - q, i])
        }
        val scale = 8
        val width = matrix.side * scale
        val pixels = IntArray(width * width) { i ->
            if (matrix[(i % width) / scale, (i / width) / scale]) 0xff000000.toInt()
            else 0xffffffff.toInt()
        }
        val image = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(width, width, pixels)))
        assertEquals(verificationUri, QRCodeReader().decode(image).text)
    }

    @Test
    fun invalidOrEmptyValuesDoNotRenderQr() {
        assertNull(DeviceLinkQrPlatform.encode(""))
        assertNull(DeviceLinkQrPlatform.encode("private-device-code"))
        assertNull(DeviceLinkQrPlatform.encode("javascript:alert(1)"))
    }
}
