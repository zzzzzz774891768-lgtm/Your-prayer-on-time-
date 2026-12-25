package com.alrashidi.salatak.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {
    const val CHANNEL_PRAYER = "salatak_prayer_channel"
    const val CHANNEL_PRE_ADHAN = "salatak_pre_adhan_channel"
    const val CHANNEL_SALAWAT = "salatak_salawat_channel"
    const val CHANNEL_AZKAR = "salatak_azkar_channel"

    fun createAll(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val prayer = NotificationChannel(
            CHANNEL_PRAYER,
            "مواقيت الأذان والصلاة",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيهات دخول وقت الصلوات الخمس والإقامة"
            enableVibration(true)
        }

        val preAdhan = NotificationChannel(
            CHANNEL_PRE_ADHAN,
            "تنبيه قبل الأذان",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "تنبيه لطيف قبل دخول وقت الصلاة للاستعداد والوضوء"
        }

        val salawat = NotificationChannel(
            CHANNEL_SALAWAT,
            "تذكير الصلاة على النبي ﷺ",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "تذكير دوري هادئ بالصلاة والسلام على النبي ﷺ"
        }

        val azkar = NotificationChannel(
            CHANNEL_AZKAR,
            "أذكار الصباح والمساء",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "تنبيهات أذكار الصباح والمساء"
        }

        manager.createNotificationChannels(listOf(prayer, preAdhan, salawat, azkar))
    }
}
