package com.zaicila.shrimpstudy.service

import android.app.*
import android.content.*
import android.hardware.*
import android.os.*
import androidx.core.app.NotificationCompat
import com.zaicila.shrimpstudy.MainActivity
import com.zaicila.shrimpstudy.data.*
import com.zaicila.shrimpstudy.model.*
import com.zaicila.shrimpstudy.viewModel.StudyEngine
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
import kotlin.math.abs

class StudyMonitoringService : Service(), SensorEventListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var sensors: SensorManager
    private lateinit var store: StudyStore
    private var raw = StudyUiState()
    private var settings = UserSettings()
    private var lastMotion = 0L
    private var seen = false
    private var wake: PowerManager.WakeLock? = null
    private var started = false
    private val engine = StudyEngine()
    override fun onBind(intent: Intent?) = null
    override fun onCreate() {
        super.onCreate()
        store = StudyStore(this)
        sensors = getSystemService(SENSOR_SERVICE) as SensorManager
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                "study",
                "Study monitoring",
                NotificationManager.IMPORTANCE_LOW
            )
        )
        nm.createNotificationChannel(
            NotificationChannel(
                "interval",
                "Pomodoro transitions",
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
    }
    private fun notification(text: String): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getService(
            this,
            1,
            Intent(this, javaClass).setAction("STOP"),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, "study")
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle("ShrimpStudy").setContentText(text).setContentIntent(open)
            .setOngoing(true).addAction(0, "Stop", stop).build()
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            stopSelf(); return START_NOT_STICKY
        }
        if (started) return START_NOT_STICKY
        started = true
        startForeground(1, notification("Monitoring sensors"))
        val a = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val p = sensors.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        raw = raw.copy(
            monitoring = true,
            sensorAvailable = a != null && sensors.registerListener(
                this,
                a,
                SensorManager.SENSOR_DELAY_NORMAL
            ),
            proximityAvailable = p != null && sensors.registerListener(
                this,
                p,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        )
        wake = (getSystemService(POWER_SERVICE) as PowerManager).newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "ShrimpStudy:monitor"
        )
        wake?.acquire(2 * 60 * 60 * 1000L)
        scope.launch {
            store.settings.collect { newSettings: UserSettings ->
                settings = newSettings
            }
        }
        scope.launch {
            store.log("Background monitoring started")
            var previous = raw
            var heartbeat = SystemClock.elapsedRealtime()
            while (isActive) {
                val now = SystemClock.elapsedRealtime()
                val battery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                raw = raw.copy(
                    battery = if (level >= 0 && scale > 0) level * 100 / scale else -1,
                    charging = (battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0,
                    isStationary = seen && now - lastMotion >= 1000
                )
                val next = engine.tick(raw, settings, now)
                LiveStudy.state.value = next
                if (next.isStudying != previous.isStudying) store.log(if (next.isStudying) "Study detected" else "Study paused; total ${next.sessionSeconds}s")
                if (next.onBreak != previous.onBreak && settings.pomodoro) {
                    val msg =
                        if (next.onBreak) "Focus completed — take a break" else "Break completed — ready to focus"
                    store.log(msg)
                    getSystemService(NotificationManager::class.java).notify(
                        2,
                        NotificationCompat.Builder(this@StudyMonitoringService, "interval")
                            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
                            .setContentTitle("ShrimpStudy").setContentText(msg).setAutoCancel(true)
                            .build()
                    )
                }
                if (now - heartbeat >= 15000) {
                    store.log("Background check: ${next.sessionSeconds}s study, battery ${next.battery}%"); heartbeat =
                        now
                }
                getSystemService(NotificationManager::class.java).notify(
                    1,
                    notification(if (next.onBreak) "Break: ${next.remaining}s" else "Study time: ${next.sessionSeconds}s")
                )
                previous = next
                delay(1000)
            }
        }
        return START_NOT_STICKY
    }
    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0];
            val y = event.values[1];
            val z = event.values[2]
            if (!seen || abs(x - raw.x) + abs(y - raw.y) + abs(z - raw.z) > 0.4f) lastMotion =
                SystemClock.elapsedRealtime()
            seen = true; raw = raw.copy(x = x, y = y, z = z)
        } else if (event.sensor.type == Sensor.TYPE_PROXIMITY) raw =
            raw.copy(near = event.values[0] < event.sensor.maximumRange)
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    override fun onDestroy() {
        sensors.unregisterListener(this); scope.cancel()
        if (wake?.isHeld == true) wake?.release()
        LiveStudy.state.value = LiveStudy.state.value.copy(monitoring = false, isStudying = false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}