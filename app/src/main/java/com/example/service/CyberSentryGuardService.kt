package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguageStore

class CyberSentryGuardService : Service() {

    private fun isPl(): Boolean = LanguageStore(this).getLanguage() == AppLanguage.PL

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pl = isPl()
            val channel = NotificationChannel(
                CHANNEL_ID,
                if (pl) "CyberSentry Ochrona 24/7" else "CyberSentry 24/7 Protection",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = if (pl) {
                    "Ciągły monitoring zagrożeń, szyfrowania i ochrony przed włamaniem"
                } else {
                    "Continuous threat monitoring, encryption, and anti-theft protection"
                }
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val pl = isPl()
        val openIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(if (pl) "CyberSentry 24/7 Aktywny" else "CyberSentry 24/7 Active")
            .setContentText(
                if (pl) "Ochrona w czasie rzeczywistym: Antywirus, Sieć i Antykradzież włączone"
                else "Real-time protection: Antivirus, Network, and Anti-Theft enabled"
            )
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "cybersentry_guard_24h"
        private const val NOTIFICATION_ID = 2407
        const val ACTION_START = "com.example.guard.START"
        const val ACTION_STOP = "com.example.guard.STOP"
    }
}
