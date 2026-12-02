package mx.edu.utez.focusflip.data

data class SensorData(
    val accelZ: Float = 9.8f,
    val isProximityNear: Boolean = false,
    val lux: Float = 180f,
    val isFaceDownHardware: Boolean = false
)
