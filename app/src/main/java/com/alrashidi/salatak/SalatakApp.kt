package com.alrashidi.salatak

import android.app.Application
import com.alrashidi.salatak.notifications.NotificationChannels

class SalatakApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationChannels.createAll(this)
    }
}
