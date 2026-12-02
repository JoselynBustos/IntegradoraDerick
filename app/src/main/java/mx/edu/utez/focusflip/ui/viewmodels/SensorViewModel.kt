package mx.edu.utez.focusflip.ui.viewmodels

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import mx.edu.utez.focusflip.data.SensorData

class SensorViewModel : ViewModel(), SensorEventListener {
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var proximity: Sensor? = null
    private var light: Sensor? = null
    private var mediaPlayer: MediaPlayer? = null

    private val _sensorData = MutableStateFlow(SensorData())
    val sensorData: StateFlow<SensorData> = _sensorData.asStateFlow()

    fun startListening(context: Context) {
        if (sensorManager == null) {
            sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            proximity = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
            light = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
        }

        accelerometer?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        proximity?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        light?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    fun stopListening() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val currentEvent = event ?: return
        when (currentEvent.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val z = currentEvent.values.getOrElse(2) { 9.8f }
                _sensorData.update { it.copy(accelZ = z) }
            }
            Sensor.TYPE_PROXIMITY -> {
                val cm = currentEvent.values.getOrElse(0) { 5f }
                val maxRange = proximity?.maximumRange ?: 5f
                _sensorData.update { it.copy(isProximityNear = cm < maxRange && cm <= 2.5f) }
            }
            Sensor.TYPE_LIGHT -> {
                val luxValue = currentEvent.values.getOrElse(0) { 180f }
                _sensorData.update { it.copy(lux = luxValue) }
            }
        }

        val current = _sensorData.value
        val tiltedFaceDown = current.accelZ <= -6.8f
        val coveredOnTable = current.isProximityNear && (light == null || current.lux <= 25f)
        val isFaceDown = tiltedFaceDown || coveredOnTable

        if (current.isFaceDownHardware != isFaceDown) {
            _sensorData.update { it.copy(isFaceDownHardware = isFaceDown) }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun playSound(context: Context, soundResId: Int) {
        try {
            releasePlayer()
            mediaPlayer = MediaPlayer.create(context, soundResId)?.apply {
                setOnCompletionListener { releasePlayer() }
                start()
            }
        } catch (_: Exception) {
            releasePlayer()
        }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    override fun onCleared() {
        super.onCleared()
        stopListening()
        releasePlayer()
    }
}
