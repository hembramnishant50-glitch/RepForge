package com.repforge.app.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.repforge.app.domain.engine.ProximityRepDetector

/**
 * Wraps Android's hardware TYPE_PROXIMITY sensor using our tested ProximityRepDetector FSM.
 * Supports live cooldown and dwell tuning from Profile calibration.
 */
class ProximityRepSensor(
    context: Context,
    cooldownMs: Long = 550L,
    minNearDurationMs: Long = 120L,
    private val onRepDetected: () -> Unit,
    private val onNearChanged: (Boolean) -> Unit = {}
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val proximitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private var detector = ProximityRepDetector(
        minNearDurationMs = minNearDurationMs,
        cooldownMs = cooldownMs
    )
    private var isRegistered = false

    val isAvailable: Boolean
        get() = proximitySensor != null

    fun updateSensitivity(cooldownMs: Long, minNearDurationMs: Long) {
        detector = ProximityRepDetector(
            minNearDurationMs = minNearDurationMs.coerceIn(60L, 300L),
            cooldownMs = cooldownMs.coerceIn(400L, 1000L)
        )
        proximitySensor?.let { detector.configureSensorRange(it.maximumRange) }
    }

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
        val repCompleted = detector.onReading(value, System.currentTimeMillis())
        onNearChanged(detector.isCurrentlyNear())
        if (repCompleted) {
            onRepDetected()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
