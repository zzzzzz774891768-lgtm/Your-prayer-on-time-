package com.alrashidi.salatak.notifications

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.alrashidi.salatak.MainActivity
import com.alrashidi.salatak.R
import com.alrashidi.salatak.data.PrayerTimeCalculator
import com.alrashidi.salatak.model.AlertSoundMode
import com.alrashidi.salatak.model.AppSettings
import com.alrashidi.salatak.model.PrayerType
import java.util.Calendar

object PrayerAlarmScheduler {

    private const val REQ_PRAYER_BASE = 1000
    private const val REQ_PRE_BASE = 2000
    private const val REQ_IQAMA_BASE = 3000
    private const val REQ_SALAWAT = 4001
    private const val REQ_AZKAR_MORNING = 5001
    private const val REQ_AZKAR_EVENING = 5002

    fun scheduleAll(context: Context, settings: AppSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val times = PrayerTimeCalculator.calculateToday(settings)
        val now = Calendar.getInstance()

        times.filter { it.type.isObligatory }.forEach { item ->
            val idx = item.type.indexOrder
            cancelPending(alarmManager, context, REQ_PRAYER_BASE + idx, PrayerAlarmReceiver::class.java)
            cancelPending(alarmManager, context, REQ_PRE_BASE + idx, PrayerAlarmReceiver::class.java)
            cancelPending(alarmManager, context, REQ_IQAMA_BASE + idx, PrayerAlarmReceiver::class.java)

            if (settings.isPrayerEnabled(item.type)) {
                val adhanCal = nextOccurrence(item.hour, item.minute, now)
                scheduleExactSafe(
                    alarmManager,
                    adhanCal.timeInMillis,
                    buildPrayerIntent(
                        context,
                        REQ_PRAYER_BASE + idx,
                        "حان الآن وقت صلاة ${item.type.arabicName}",
                        "أقم صلاتك يرحمك الله — ${settings.cityName}",
                        NotificationChannels.CHANNEL_PRAYER,
                        settings.alertSoundMode.name
                    )
                )

                if (settings.enablePreAdhanAlert && settings.preAdhanMinutes > 0) {
                    val preCal = (adhanCal.clone() as Calendar).apply {
                        add(Calendar.MINUTE, -settings.preAdhanMinutes)
                    }
                    if (preCal.timeInMillis > now.timeInMillis) {
                        scheduleExactSafe(
                            alarmManager,
                            preCal.timeInMillis,
                            buildPrayerIntent(
                                context,
                                REQ_PRE_BASE + idx,
                                "اقترب وقت صلاة ${item.type.arabicName}",
                                "متبقي ${settings.preAdhanMinutes} دقائق — استعد للوضوء والصلاة",
                                NotificationChannels.CHANNEL_PRE_ADHAN,
                                settings.alertSoundMode.name
                            )
                        )
                    }
                }

                if (settings.enableIqamaAlert && settings.iqamaDelayMinutes > 0) {
                    val iqamaCal = (adhanCal.clone() as Calendar).apply {
                        add(Calendar.MINUTE, settings.iqamaDelayMinutes)
                    }
                    scheduleExactSafe(
                        alarmManager,
                        iqamaCal.timeInMillis,
                        buildPrayerIntent(
                            context,
                            REQ_IQAMA_BASE + idx,
                            "تذكير إقامة صلاة ${item.type.arabicName}",
                            "مضى ${settings.iqamaDelayMinutes} دقيقة على الأذان",
                            NotificationChannels.CHANNEL_PRE_ADHAN,
                            settings.alertSoundMode.name
                        )
                    )
                }
            }
        }

        // Azkar reminders
        val fajr = times.firstOrNull { it.type == PrayerType.FAJR }
        val asr = times.firstOrNull { it.type == PrayerType.ASR }
        if (settings.enableMorningAzkarAlert && fajr != null) {
            val cal = nextOccurrence(fajr.hour, fajr.minute, now).apply { add(Calendar.MINUTE, 25) }
            scheduleExactSafe(
                alarmManager,
                cal.timeInMillis,
                buildAzkarIntent(context, REQ_AZKAR_MORNING, "أذكار الصباح", "ابدأ يومك بحصن وذكر الله")
            )
        }
        if (settings.enableEveningAzkarAlert && asr != null) {
            val cal = nextOccurrence(asr.hour, asr.minute, now).apply { add(Calendar.MINUTE, 30) }
            scheduleExactSafe(
                alarmManager,
                cal.timeInMillis,
                buildAzkarIntent(context, REQ_AZKAR_EVENING, "أذكار المساء", "حصّن نفسك بذكر الله قبل الغروب")
            )
        }

        scheduleNextSalawat(context, settings)
    }

    fun scheduleNextSalawat(context: Context, settings: AppSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(alarmManager, context, REQ_SALAWAT, SalawatAlarmReceiver::class.java)
        if (!settings.enableSalawatReminder) return

        val now = Calendar.getInstance()
        val isFriday = now.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
        val effectiveInterval = if (settings.salawatFridayBoost && isFriday) {
            (settings.salawatIntervalMinutes / 2).coerceAtLeast(15)
        } else {
            settings.salawatIntervalMinutes.coerceAtLeast(15)
        }

        val next = (now.clone() as Calendar).apply {
            add(Calendar.MINUTE, effectiveInterval)
        }
        val h = next.get(Calendar.HOUR_OF_DAY)
        if (isInsideQuietHours(h, settings.salawatQuietStartHour, settings.salawatQuietEndHour)) {
            next.set(Calendar.HOUR_OF_DAY, settings.salawatQuietEndHour)
            next.set(Calendar.MINUTE, 5)
            next.set(Calendar.SECOND, 0)
            if (next.timeInMillis <= now.timeInMillis) {
                next.add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        val intent = Intent(context, SalawatAlarmReceiver::class.java).apply {
            putExtra("phrase", settings.salawatPhrase)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_SALAWAT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactSafe(alarmManager, next.timeInMillis, pi)
    }

    private fun isInsideQuietHours(hour: Int, start: Int, end: Int): Boolean {
        return if (start <= end) hour in start until end
        else hour >= start || hour < end
    }

    private fun nextOccurrence(hour: Int, minute: Int, now: Calendar): Calendar {
        return (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
    }

    private fun scheduleExactSafe(alarmManager: AlarmManager, triggerAtMillis: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun buildPrayerIntent(
        context: Context,
        requestCode: Int,
        title: String,
        body: String,
        channelId: String,
        soundMode: String
    ): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("body", body)
            putExtra("channel_id", channelId)
            putExtra("sound_mode", soundMode)
            putExtra("notif_id", requestCode)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildAzkarIntent(context: Context, requestCode: Int, title: String, body: String): PendingIntent {
        val intent = Intent(context, AzkarAlarmReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("body", body)
            putExtra("notif_id", requestCode)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelPending(alarmManager: AlarmManager, context: Context, req: Int, cls: Class<*>) {
        val pi = PendingIntent.getBroadcast(
            context,
            req,
            Intent(context, cls),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }

    fun showSimpleNotification(
        context: Context,
        notifId: Int,
        channelId: String,
        title: String,
        body: String,
        soundMode: String = AlertSoundMode.SOUND.name
    ) {
        NotificationChannels.createAll(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_mosque)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        when (soundMode) {
            AlertSoundMode.SILENT.name -> builder.setSilent(true)
            AlertSoundMode.VIBRATE.name -> builder.setVibrate(longArrayOf(0, 300, 150, 300))
            else -> builder.setDefaults(NotificationCompat.DEFAULT_ALL)
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notifId, builder.build())
    }
}
