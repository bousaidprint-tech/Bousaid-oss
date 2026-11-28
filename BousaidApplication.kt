package com.bousaid.os

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.bousaid.os.data.datastore.BousaidPreferences
import com.bousaid.os.data.db.BousaidDatabase

class BousaidApplication : Application() {

    val database: BousaidDatabase by lazy { BousaidDatabase.getInstance(this) }
    val preferences: BousaidPreferences by lazy { BousaidPreferences(this) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java) ?: return

        val adhanChannel = NotificationChannel(
            CHANNEL_ADHAN,
            "Adhan & Prayer Times",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily prayer notifications and Ramadan Suhoor/Iftar reminders"
        }

        val protectionChannel = NotificationChannel(
            CHANNEL_PROTECTION,
            "BOUSAID PROTECTION",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Status notification for local on-device DNS filtering"
        }

        val remindersChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Azkar & Islamic Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Morning/Evening Azkar and Friday reminders"
        }

        manager.createNotificationChannels(
            listOf(adhanChannel, protectionChannel, remindersChannel)
        )
    }

    companion object {
        const val CHANNEL_ADHAN = "bousaid_adhan"
        const val CHANNEL_PROTECTION = "bousaid_protection"
        const val CHANNEL_REMINDERS = "bousaid_reminders"
    }
}
