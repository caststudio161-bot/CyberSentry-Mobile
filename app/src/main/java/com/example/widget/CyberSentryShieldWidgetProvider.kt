package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.security.CyberSentryDeviceAdminReceiver
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Home Screen Widget: "Protection by CyberSentry Security Shield".
 * Displays live protection posture, VPN/Lock Guard status, last definition update, and last scan summary.
 */
class CyberSentryShieldWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            updateSingleWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        private const val WIDGET_PREFS = "cybersentry_widget_state"
        private const val KEY_SCORE = "score"
        private const val KEY_VPN = "vpn_active"
        private const val KEY_GUARD = "guard_active"
        private const val KEY_LAST_UPDATE = "last_update_label"
        private const val KEY_LAST_SCAN = "last_scan_label"
        private const val KEY_THREATS_FOUND = "threats_found"

        fun updateWidgetState(
            context: Context,
            score: Int,
            vpnActive: Boolean,
            guardActive: Boolean,
            lastUpdateLabel: String? = null,
            lastScanLabel: String? = null,
            threatsFound: Int? = null
        ) {
            val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            val editor = prefs.edit()
                .putInt(KEY_SCORE, score.coerceIn(0, 100))
                .putBoolean(KEY_VPN, vpnActive)
                .putBoolean(KEY_GUARD, guardActive)
            if (lastUpdateLabel != null) {
                editor.putString(KEY_LAST_UPDATE, lastUpdateLabel)
            }
            if (lastScanLabel != null) {
                editor.putString(KEY_LAST_SCAN, lastScanLabel)
            }
            if (threatsFound != null) {
                editor.putInt(KEY_THREATS_FOUND, threatsFound.coerceAtLeast(0))
            }
            editor.apply()

            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, CyberSentryShieldWidgetProvider::class.java))
            ids.forEach { id ->
                updateSingleWidget(context, mgr, id)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            val score = prefs.getInt(KEY_SCORE, 95)
            val vpn = prefs.getBoolean(KEY_VPN, false)
            val guard = prefs.getBoolean(KEY_GUARD, true)
            val threats = prefs.getInt(KEY_THREATS_FOUND, 0)
            val adminActive = CyberSentryDeviceAdminReceiver.isDeviceAdminActive(context)
            val defaultDate = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date())
            val lastUpdate = prefs.getString(KEY_LAST_UPDATE, "v2026.12.08-v4 • $defaultDate") ?: "v2026.12.08-v4"
            val lastScan = prefs.getString(KEY_LAST_SCAN, "Ready • Tap to run full scan") ?: "Ready"

            val protectionLabel = when {
                threats > 0 -> "ALERT ($threats) • Score $score/100"
                guard && score >= 85 -> "PROTECTED • Shield $score/100"
                guard -> "ACTIVE • Action Advised ($score/100)"
                else -> "STANDBY • Score $score/100"
            }

            val views = RemoteViews(context.packageName, R.layout.widget_cybersentry_shield)
            views.setTextViewText(R.id.widget_shield_title, "Protection by CyberSentry")
            views.setTextViewText(R.id.widget_shield_subtitle, "Security Shield 🛡 $protectionLabel")
            views.setTextViewText(
                R.id.widget_shield_status,
                "Guard 24/7: ${if (guard) "ON" else "OFF"} • VPN: ${if (vpn) "ON" else "OFF"} • Lock PIN: ${if (adminActive) "LINKED" else "READY"}"
            )
            views.setTextViewText(R.id.widget_last_update, "Last Update: $lastUpdate")
            views.setTextViewText(R.id.widget_last_scan, "Last Scan: $lastScan")

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun requestPinShieldWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            return runCatching {
                val mgr = AppWidgetManager.getInstance(context)
                if (!mgr.isRequestPinAppWidgetSupported) return false
                val provider = ComponentName(context, CyberSentryShieldWidgetProvider::class.java)
                mgr.requestPinAppWidget(provider, null, null)
            }.getOrDefault(false)
        }
    }
}
