package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExternalPlayerControlSafetyTest {
    @Test
    fun liveChannelsNeverExposeGenericExternalPlayerShortcut() {
        assertFalse(canOpenExternalPlayerFromControls(true, false, false, false))
    }

    @Test
    fun ordinaryOnDemandPlaybackStillSupportsExternalPlayers() {
        assertTrue(canOpenExternalPlayerFromControls(false, false, false, false))
    }

    @Test
    fun existingRestrictionsRemainInEffect() {
        assertFalse(canOpenExternalPlayerFromControls(false, true, false, false))
        assertFalse(canOpenExternalPlayerFromControls(false, false, true, false))
        assertFalse(canOpenExternalPlayerFromControls(false, false, false, true))
    }
}
