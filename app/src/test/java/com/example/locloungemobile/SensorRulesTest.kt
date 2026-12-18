package com.example.locloungemobile

import com.example.locloungemobile.ui.camera.CameraUiState
import com.example.locloungemobile.ui.camera.CameraViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensorRulesTest {
    @Test
    fun upright_whenHeldStraightUp() {
        assertTrue(CameraViewModel.isUpright(0f, 9.8f, 0.5f))
        assertTrue(CameraViewModel.isUpright(9.8f, 0f, 1f)) // landscape
    }

    @Test
    fun notUpright_whenLyingFlat() {
        assertFalse(CameraViewModel.isUpright(0f, 0.3f, 9.8f))
    }

    @Test
    fun captureNeedsLightAndUpright() {
        assertFalse(CameraUiState(lux = 20f, upright = true).canCapture)
        assertFalse(CameraUiState(lux = 300f, upright = false).canCapture)
        assertTrue(CameraUiState(lux = 300f, upright = true).canCapture)
        // Phones without a light sensor only need the upright check
        assertTrue(CameraUiState(hasLightSensor = false, upright = true).canCapture)
    }
}
