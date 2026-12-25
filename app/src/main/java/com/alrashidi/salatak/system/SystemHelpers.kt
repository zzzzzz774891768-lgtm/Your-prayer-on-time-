package com.alrashidi.salatak.system

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object SystemHelpers {

    @SuppressLint("MissingPermission")
    fun getLastKnownLocation(context: Context): Pair<Double, Double>? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        var best: Location? = null
        for (p in providers) {
            val loc = runCatching { lm.getLastKnownLocation(p) }.getOrNull() ?: continue
            if (best == null || loc.accuracy < best.accuracy) {
                best = loc
            }
        }
        return best?.let { it.latitude to it.longitude }
    }

    fun playGentleChime(context: Context) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val rt = RingtoneManager.getRingtone(context, uri)
            rt?.play()
        }
    }

    fun vibrateTick(context: Context, strong: Boolean = false) {
        runCatching {
            val duration = if (strong) 90L else 28L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(duration)
                }
            }
        }
    }
}

class CompassSensorHelper(context: Context, private val onAzimuth: (Float, Int) -> Unit) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private val rMat = FloatArray(9)
    private val iMat = FloatArray(9)
    private val orient = FloatArray(3)
    private var smoothedAzimuth = 0f
    private var accuracyLevel = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM

    val isAvailable: Boolean get() = accel != null && magnet != null

    fun start() {
        if (!isAvailable) return
        sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI)
        sensorManager.registerListener(this, magnet, SensorManager.SENSOR_DELAY_UI)
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val alpha = 0.25f
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            for (i in 0..2) gravity[i] = alpha * event.values[i] + (1 - alpha) * gravity[i]
        } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            for (i in 0..2) geomagnetic[i] = alpha * event.values[i] + (1 - alpha) * geomagnetic[i]
        }
        if (SensorManager.getRotationMatrix(rMat, iMat, gravity, geomagnetic)) {
            SensorManager.getOrientation(rMat, orient)
            val target = ((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat()
            val delta = ((target - smoothedAzimuth + 540f) % 360f) - 180f
            smoothedAzimuth = (smoothedAzimuth + 0.3f * delta + 360f) % 360f
            onAzimuth(smoothedAzimuth, accuracyLevel)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
            accuracyLevel = accuracy
        }
    }
}
