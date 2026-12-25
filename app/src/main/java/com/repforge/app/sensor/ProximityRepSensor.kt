package com.repforge.app.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.repforge.app.domain.engine.ProximityRepDetector

/**
 * Wraps Android's hardware TYPE_PROXIMITY sensor using our tested ProximityRepDetector FSM.
 * Emits onRepDetected() strictly once per full FAR -> NEAR -> FAR debounced cycle.
 */
class ProximityRepSensor(
    context: Context,
    private val onRepDetected: () -> Unit,
    private val onNearChanged: (Boolean) -> Unit = {}
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val proximitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val detector = ProximityRepDetector()
    private var isRegistered = false

    val isAvailable: Boolean
        get() = proximitySensor != null

    fun start() {
        val sensor = proximitySensor ?: return
        if (isRegistered) return
        detector.reset()
        detector.configureSensorRange(sensor.maximumRange)
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        isRegistered = true
    }

    fun stop() {
        if (!isRegistered) return
        sensorManager.unregisterListener(this)
        isRegistered = false
        onNearChanged(false)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val value = event?.values?.firstOrNull() ?: return
        val timestampMs = System.currentTimeMillis()
        val repCompleted = detector.onReading(value, timestampMs)
        onNearChanged(detector.isCurrentlyNear())
        if (repCompleted) {
            onRepDetected()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
