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
import com.alrashidi.salatak.model.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerBarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SalatakRepository(context)
                val settings = repo.settingsFlow.first()
                val items = PrayerTimeCalculator.calculateToday(settings).associateBy { it.type }
                val pi = PendingIntent.getActivity(
                    context,
                    1,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                appWidgetIds.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_prayer_bar).apply {
                        setTextViewText(R.id.bar_header, "${settings.cityName} • صلاتك بوقتها")
                        setTextViewText(R.id.bar_fajr, items[PrayerType.FAJR]?.format12Hour() ?: "--:--")
                        setTextViewText(R.id.bar_dhuhr, items[PrayerType.DHUHR]?.format12Hour() ?: "--:--")
                        setTextViewText(R.id.bar_asr, items[PrayerType.ASR]?.format12Hour() ?: "--:--")
                        setTextViewText(R.id.bar_maghrib, items[PrayerType.MAGHRIB]?.format12Hour() ?: "--:--")
                        setTextViewText(R.id.bar_isha, items[PrayerType.ISHA]?.format12Hour() ?: "--:--")
                        setOnClickPendingIntent(R.id.bar_widget_root, pi)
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
            val ids = manager.getAppWidgetIds(ComponentName(context, PrayerBarWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, PrayerBarWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}
