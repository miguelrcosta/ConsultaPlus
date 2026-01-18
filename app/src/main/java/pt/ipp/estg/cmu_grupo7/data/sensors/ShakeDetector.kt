package pt.ipp.estg.cmu_grupo7.data.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import kotlin.math.sqrt

class ShakeDetector(
    private val onShake: () -> Unit
) : SensorEventListener {

    private var lastShakeTime = 0L

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val gX = x / 9.81f
        val gY = y / 9.81f
        val gZ = z / 9.81f
        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

        if (gForce > 2.5f) {
            val now = System.currentTimeMillis()
            if (now - lastShakeTime > 1200) {
                lastShakeTime = now
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
