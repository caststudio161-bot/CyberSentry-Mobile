package com.example.security

import android.content.Context
import android.content.SharedPreferences
import com.example.data.firebase.CyberSentryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ScheduledScanManager(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("cybersentry_scheduled_scans", Context.MODE_PRIVATE)

    var frequency: String
        get() = prefs.getString("scan_frequency", "DAILY") ?: "DAILY"
        set(value) = prefs.edit().putString("scan_frequency", value).apply()

    var lastRunTimestamp: Long
        get() = prefs.getLong("last_run_timestamp", 0L)
        set(value) = prefs.edit().putLong("last_run_timestamp", value).apply()

    fun getFrequencyLabel(isPl: Boolean): String {
        return when (frequency) {
            "DAILY" -> if (isPl) "Codziennie (Co 24h)" else "Daily (Every 24h)"
            "WEEKLY" -> if (isPl) "Co tydzień (Co 7 dni)" else "Weekly (Every 7 days)"
            else -> if (isPl) "Wyłączone" else "Disabled"
        }
    }

    suspend fun executeScheduledCheck(
        userId: String,
        repository: CyberSentryRepository,
        scannerEngine: SecurityScannerEngine,
        notificationManager: CyberNotificationManager
    ) = withContext(Dispatchers.IO) {
        if (frequency == "OFF") return@withContext

        val audits = scannerEngine.auditVisibleInstalledApps()
        val risky = audits.filter { !it.verifiedSource || it.dangerousPermissions.isNotEmpty() }
        val score = (95 - (risky.size * 6)).coerceIn(35, 100)

        notificationManager.notifyScanResults(audits.size, risky.size, score)
        lastRunTimestamp = System.currentTimeMillis()

        try {
            repository.updateProfileSettings(userId, lastAuditScore = score)
        } catch (_: Exception) {}
    }
}
