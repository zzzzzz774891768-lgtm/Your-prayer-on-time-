package com.alrashidi.salatak.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.alrashidi.salatak.MainActivity
import com.alrashidi.salatak.R
import com.alrashidi.salatak.data.PrayerTimeCalculator
import com.alrashidi.salatak.data.SalatakRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SalatakRepository(context)
                val settings = repo.settingsFlow.first()
                val times = PrayerTimeCalculator.calculateToday(settings)
                val (next, remainingSec) = PrayerTimeCalculator.findNextPrayer(times)
                val remHours = remainingSec / 3600
                val remMinutes = (remainingSec % 3600) / 60
                val hijri = PrayerTimeCalculator.hijriDateString(settings.hijriOffsetDays)

                val openIntent = Intent(context, MainActivity::class.java)
                val pi = PendingIntent.getActivity(
                    context,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                appWidgetIds.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_prayer).apply {
                        setTextViewText(R.id.widget_city, settings.cityName)
                        setTextViewText(R.id.widget_hijri, hijri)
                        setTextViewText(R.id.widget_next_prayer, "القادمة: ${next.type.arabicName}")
                        setTextViewText(R.id.widget_next_time, next.format12Hour())
                        setTextViewText(R.id.widget_remaining, "متبقي $remHours س و $remMinutes د • صلاتك بوقتها")
                        setOnClickPendingIntent(R.id.widget_root, pi)
                    }
                    manager.updateAppWidget(id, views)
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PrayerWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, PrayerWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}
