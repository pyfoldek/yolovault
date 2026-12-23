package com.x8bit.bitwarden.data.platform.manager.panic

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.content.getSystemService
import com.bitwarden.annotation.OmitFromCoverage

private const val FACE_DOWN_GRAVITY: Float = -8.5f
private const val HOLD_NANOS: Long = 500_000_000L

/**
 * Calls [onFaceDown] once the phone has been lying on its screen for half a second.
 */
@OmitFromCoverage
class FaceDownDetector(
    context: Context,
    private val onFaceDown: () -> Unit,
) : SensorEventListener {
    private val sensorManager: SensorManager? = context.getSystemService()
    private var faceDownSince: Long? = null
    private var isReported: Boolean = false

    /**
     * Starts listening to the accelerometer.
     */
    fun start() {
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        faceDownSince = null
        isReported = false
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
    }

    /**
     * Stops listening, so that the sensor does not use the battery in the background.
     */
    fun stop() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.values[2] > FACE_DOWN_GRAVITY) {
            faceDownSince = null
            isReported = false
            return
        }
        val since = faceDownSince ?: event.timestamp.also { faceDownSince = it }
        if (!isReported && event.timestamp - since >= HOLD_NANOS) {
            isReported = true
            onFaceDown()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
