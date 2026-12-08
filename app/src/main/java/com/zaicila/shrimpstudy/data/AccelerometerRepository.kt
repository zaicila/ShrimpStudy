package com.zaicila.shrimpstudy.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class Acceleration(
    val x: Float,
    val y: Float,
    val z: Float
)
class AccelerometerRepository(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE)
            as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val isAvailable: Boolean get() = accelerometer != null
    fun readings(): Flow<Acceleration> = callbackFlow {
        val sensor = accelerometer
        if (sensor == null) {
            close()
            return@callbackFlow
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                trySend(
                    Acceleration(
                        event.values[0], event.values[1], event.values[2]
                    )
                )
            }
            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
            }
        }
        val registered = sensorManager.registerListener(
            listener, sensor, SensorManager.SENSOR_DELAY_NORMAL
        )
        if (!registered) {
            close()
            return@callbackFlow
        }
        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}