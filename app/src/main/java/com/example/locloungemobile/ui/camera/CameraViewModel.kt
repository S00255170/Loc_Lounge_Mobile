package com.example.locloungemobile.ui.camera

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import kotlin.math.abs

data class CameraUiState(
    val hasLightSensor: Boolean = true,
    val lux: Float? = null,
    val upright: Boolean = false,
    val photoPath: String? = null
) {
    val brightEnough: Boolean get() = !hasLightSensor || (lux != null && CameraViewModel.isBrightEnough(lux))
    val canCapture: Boolean get() = brightEnough && upright && photoPath == null
}

/**
 * Reads the light sensor and accelerometer while the camera screen is open.
 * The capture button only unlocks when there is enough light and the
 * phone is held upright.
 */
class CameraViewModel(app: Application) : AndroidViewModel(app), SensorEventListener {

    private val sensorManager = app.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _uiState = MutableStateFlow(CameraUiState(hasLightSensor = lightSensor != null))
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun startSensors() {
        lightSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
        } else {
            // No accelerometer, so don't block the capture button on it
            _uiState.update { it.copy(upright = true) }
        }
    }

    fun stopSensors() = sensorManager.unregisterListener(this)

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_LIGHT -> _uiState.update { it.copy(lux = event.values[0]) }
            Sensor.TYPE_ACCELEROMETER -> {
                val (x, y, z) = event.values
                _uiState.update { it.copy(upright = isUpright(x, y, z)) }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun newPhotoFile(): File {
        val dir = File(getApplication<Application>().filesDir, "photos").apply { mkdirs() }
        return File(dir, "hair_${System.currentTimeMillis()}.jpg")
    }

    fun onPhotoSaved(path: String) = _uiState.update { it.copy(photoPath = path) }

    fun retake() {
        _uiState.value.photoPath?.let { File(it).delete() }
        _uiState.update { it.copy(photoPath = null) }
    }

    override fun onCleared() {
        stopSensors()
    }

    companion object {
        const val MIN_LUX = 50f
        private const val MAX_FLAT_TILT = 4f

        fun isBrightEnough(lux: Float): Boolean = lux >= MIN_LUX

        // Upright means the screen faces forward rather than lying flat:
        // gravity is mostly along x or y, so z stays small
        fun isUpright(x: Float, y: Float, z: Float): Boolean =
            abs(z) < MAX_FLAT_TILT && (abs(x) > abs(z) || abs(y) > abs(z))
    }
}
