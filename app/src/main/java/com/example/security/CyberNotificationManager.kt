package com.example.security

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.TerminalTarget
import com.example.data.model.ThreatSeverity
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguageStore
import java.util.concurrent.atomic.AtomicInteger

class CyberNotificationManager(private val context: Context) {

    private val appContext = context.applicationContext
    private val nextId = AtomicInteger(3100)

    private fun isPl(): Boolean = LanguageStore(appContext).getLanguage() == AppLanguage.PL

    init {
        ensureChannels()
    }

    private fun ensureChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val scanChannel = NotificationChannel(
                CHANNEL_SCAN,
                if (isPl()) "Skanowanie i Diagnostyka" else "Scan Results & Diagnostics",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "CyberSentry antivirus scan progress, completion summaries, and PC/Mobile diagnostics"
            }
            val threatChannel = NotificationChannel(
                CHANNEL_THREATS,
                if (isPl()) "Alerty Zagrożeń Malware" else "Threat & Malware Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time detected viruses, trojans, phishing links, and unauthorized changes"
            }
            val updateChannel = NotificationChannel(
                CHANNEL_UPDATES,
                if (isPl()) "Aktualizacje i Naprawa" else "System Updates & Terminal Repair",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "CyberSentry signature database updates and terminal fixes"
            }
            mgr.createNotificationChannels(listOf(scanChannel, threatChannel, updateChannel))
        }
    }

    private fun canPost(): Boolean {
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return granted && NotificationManagerCompat.from(appContext).areNotificationsEnabled()
    }

    private fun dispatchSystemNotification(
        channelId: String,
        title: String,
        body: String,
        priority: Int = NotificationCompat.PRIORITY_DEFAULT
    ) {
        if (!canPost()) return
        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            nextId.incrementAndGet(),
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(priority)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        try {
            NotificationManagerCompat.from(appContext).notify(nextId.incrementAndGet(), notification)
        } catch (_: SecurityException) {
        }
    }

    fun notifyScanStarted(scopeLabel: String) {
        val title = if (isPl()) "CyberSentry: Skanowanie uruchomione" else "CyberSentry: Scan Started"
        val body = if (isPl()) {
            "Trwa analiza: $scopeLabel (Wirusy, Trojan, Phishing, Spyware)..."
        } else {
            "Inspecting $scopeLabel for viruses, trojans, phishing, and spyware..."
        }
        dispatchSystemNotification(CHANNEL_SCAN, title, body)
    }

    fun notifyScanResults(packagesScanned: Int, threatsFound: Int, score: Int) {
        val title = if (threatsFound > 0) {
            if (isPl()) "Wynik Skanowania: Wykryto $threatsFound zagrożeń!" else "Scan Result: $threatsFound Threat(s) Detected!"
        } else {
            if (isPl()) "Wynik Skanowania: System Czysty ($score/100)" else "Scan Result: Device Clean ($score/100)"
        }
        val body = if (isPl()) {
            "Przeskanowano $packagesScanned pakietów i plików • Wykryto: $threatsFound • Wynik ochrony: $score/100 • Protected by CyberSentry Security & Network"
        } else {
            "Audited $packagesScanned packages & system files • Threats: $threatsFound • Security Score: $score/100 • Protected by CyberSentry Security & Network"
        }
        dispatchSystemNotification(
            if (threatsFound > 0) CHANNEL_THREATS else CHANNEL_SCAN,
            title,
            body,
            if (threatsFound > 0) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT
        )
    }

    fun notifyThreatDetected(threatTitle: String, source: String, severity: ThreatSeverity) {
        val title = if (isPl()) "ALERT ZAGROŻENIA [${severity.name}]: $threatTitle" else "THREAT ALERT [${severity.name}]: $threatTitle"
        val body = if (isPl()) {
            "Źródło: $source • Zablokowano i odizolowano przez CyberSentry 24/7"
        } else {
            "Source: $source • Blocked & quarantined by CyberSentry 24/7 Guard"
        }
        dispatchSystemNotification(CHANNEL_THREATS, title, body, NotificationCompat.PRIORITY_HIGH)
    }

    fun notifyFileScanResult(fileName: String, clean: Boolean, detail: String) {
        val title = if (clean) {
            if (isPl()) "Plik Bezpieczny: $fileName" else "File Verified Clean: $fileName"
        } else {
            if (isPl()) "ZABLOKOWANO ZAGROŻENIE W PLIKU: $fileName" else "MALWARE BLOCKED IN FILE: $fileName"
        }
        dispatchSystemNotification(
            if (clean) CHANNEL_SCAN else CHANNEL_THREATS,
            title,
            detail,
            if (clean) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH
        )
    }

    fun notifyUpdateSuccessful(version: String) {
        val title = "UPDATE SUCCESSFUL • SyncPower Dev&It Solutions"
        val body = if (isPl()) {
            "Zaktualizowano bazę zagrożeń i moduły PC/Mobile do $version. Protected by CyberSentry Security & Network."
        } else {
            "Threat signatures and PC/Mobile defense modules updated to $version. Protected by CyberSentry Security & Network."
        }
        dispatchSystemNotification(CHANNEL_UPDATES, title, body)
    }

    fun notifyTerminalOrPcRepair(target: TerminalTarget, summary: String) {
        val targetLabel = if (target == TerminalTarget.COMPUTER_PC) "PC / Computer" else "Mobile Phone"
        val title = if (isPl()) {
            "Terminal / Diagnostyka ($targetLabel)"
        } else {
            "Terminal & Diagnostics ($targetLabel)"
        }
        dispatchSystemNotification(CHANNEL_UPDATES, title, summary)
    }

    companion object {
        private const val CHANNEL_SCAN = "cybersentry_scan_results"
        private const val CHANNEL_THREATS = "cybersentry_threat_alerts"
        private const val CHANNEL_UPDATES = "cybersentry_system_updates"
    }
}
