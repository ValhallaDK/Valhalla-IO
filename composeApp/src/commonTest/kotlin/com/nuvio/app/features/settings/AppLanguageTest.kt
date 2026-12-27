package com.nuvio.app.features.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class AppLanguageTest {
    @Test
    fun defaultsToDanishAndKeepsExplicitLanguageChoices() {
        assertEquals(AppLanguage.DANISH, AppLanguage.fromCode(null))
        assertEquals(AppLanguage.DANISH, AppLanguage.fromCode("da"))
        assertEquals(AppLanguage.DANISH, AppLanguage.fromCode("DA"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.DEVICE, AppLanguage.fromCode("device"))
        assertFalse(AppLanguage.DANISH.isRightToLeft())
    }
}
