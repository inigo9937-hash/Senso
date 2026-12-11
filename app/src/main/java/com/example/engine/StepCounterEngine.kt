package com.example.engine

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class StepCounterEngine(
    context: Context,
    private val onStepDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isListening = false
    private var smoothedMagnitude = 9.81f
    private var baseline = 9.81f
    private var lastStepTimestampMs = 0L
    private var wasAboveThreshold = false

    val isHardwareSensorAvailable: Boolean
        get() = accelerometer != null

    fun start() {
        if (isListening || accelerometer == null) return
        isListening = true
        sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
    }

    fun stop() {
        if (!isListening) return
        isListening = false
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val rawMagnitude = sqrt(x * x + y * y + z * z)

        // Adaptive low-pass / baseline filter matching NEXO step-counter.js
        smoothedMagnitude = smoothedMagnitude * 0.72f + rawMagnitude * 0.28f
        baseline = baseline * 0.96f + smoothedMagnitude * 0.04f
        val delta = smoothedMagnitude - baseline
        val threshold = 1.35f
        val now = System.currentTimeMillis()

        if (delta > threshold && !wasAboveThreshold && (now - lastStepTimestampMs) > 330L) {
            wasAboveThreshold = true
            lastStepTimestampMs = now
            onStepDetected()
        } else if (delta < threshold * 0.4f) {
            wasAboveThreshold = false
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
