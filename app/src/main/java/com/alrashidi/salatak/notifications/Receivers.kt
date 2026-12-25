package com.alrashidi.salatak.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.alrashidi.salatak.data.SalatakRepository
import com.alrashidi.salatak.widget.PrayerWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "حان وقت الصلاة"
        val body = intent.getStringExtra("body") ?: "أقم صلاتك يرحمك الله"
        val channelId = intent.getStringExtra("channel_id") ?: NotificationChannels.CHANNEL_PRAYER
        val soundMode = intent.getStringExtra("sound_mode") ?: "SOUND"
        val notifId = intent.getIntExtra("notif_id", 1001)

        PrayerAlarmScheduler.showSimpleNotification(context, notifId, channelId, title, body, soundMode)
        PrayerWidgetProvider.updateAll(context)
    }
}

class SalawatAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val phrase = intent.getStringExtra("phrase") ?: "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ"
        PrayerAlarmScheduler.showSimpleNotification(
            context,
            4001,
            NotificationChannels.CHANNEL_SALAWAT,
            "صلِّ على النبي ﷺ",
            phrase,
            "VIBRATE"
        )
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SalatakRepository(context)
                val settings = repo.settingsFlow.first()
                PrayerAlarmScheduler.scheduleNextSalawat(context, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class AzkarAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "تذكير الأذكار"
        val body = intent.getStringExtra("body") ?: "اذكر الله يذكرك"
        val notifId = intent.getIntExtra("notif_id", 5001)
        PrayerAlarmScheduler.showSimpleNotification(
            context,
            notifId,
            NotificationChannels.CHANNEL_AZKAR,
            title,
            body
        )
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SalatakRepository(context)
                val settings = repo.settingsFlow.first()
                PrayerAlarmScheduler.scheduleAll(context, settings)
                PrayerWidgetProvider.updateAll(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
