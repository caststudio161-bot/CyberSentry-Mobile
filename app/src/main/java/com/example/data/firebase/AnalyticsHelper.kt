package com.example.data.firebase

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics

private const val TAG = "AnalyticsHelper"

/**
 * Safe wrapper around Google Analytics for Firebase (GA4F) for screen views, auth, scan, and VPN events.
 * Uses non-PII parameters only and guards every call so tests or offline initialization never crash.
 */
object AnalyticsHelper {

    @Volatile
    private var appContext: Context? = null

    fun initialize(context: Context) {
        appContext = context.applicationContext
        runCatching {
            FirebaseAnalytics.getInstance(context.applicationContext)
        }.onFailure { error ->
            Log.w(TAG, "Analytics initialization skipped: ${error.message}")
        }
    }

    private fun analytics(): FirebaseAnalytics? {
        val ctx = appContext ?: return null
        return runCatching { FirebaseAnalytics.getInstance(ctx) }.getOrNull()
    }

    fun logScreenView(screenName: String, screenClass: String = "MainActivity") {
        CrashlyticsHelper.log("screen:$screenName")
        runCatching {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
            }
            // Log a screen view event
            // https://firebase.google.com/docs/analytics/screenviews#kotlin
            analytics()?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        }.onFailure { error ->
            Log.w(TAG, "Failed to log screen view ($screenName): ${error.message}")
        }
    }

    fun logLogin(method: String) {
        CrashlyticsHelper.log("auth:login:$method")
        runCatching {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.METHOD, method)
            }
            // Log recommended login event
            // https://firebase.google.com/docs/analytics/events
            analytics()?.logEvent(FirebaseAnalytics.Event.LOGIN, bundle)
        }
    }

    fun logSignUp(method: String) {
        CrashlyticsHelper.log("auth:sign_up:$method")
        runCatching {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.METHOD, method)
            }
            // Log recommended sign_up event
            // https://firebase.google.com/docs/analytics/events
            analytics()?.logEvent(FirebaseAnalytics.Event.SIGN_UP, bundle)
        }
    }

    fun logLogout() {
        CrashlyticsHelper.log("auth:logout")
        runCatching {
            // Log custom auth_logout event
            // https://firebase.google.com/docs/analytics/events
            analytics()?.logEvent("auth_logout", null)
        }
    }

    fun logAuthError(method: String, errorType: String) {
        val safeReason = errorType.take(40).ifBlank { "unknown" }
        CrashlyticsHelper.log("auth:error:$method:$safeReason")
        runCatching {
            val bundle = Bundle().apply {
                putString("method", method)
                putString("error_type", safeReason)
            }
            // Log custom auth_error event without PII
            // https://firebase.google.com/docs/analytics/events
            analytics()?.logEvent("auth_error", bundle)
        }
    }

    fun logPasswordResetRequested() {
        CrashlyticsHelper.log("auth:password_reset")
        runCatching {
            // Log custom password_reset_requested event
            // https://firebase.google.com/docs/analytics/events
            analytics()?.logEvent("password_reset_requested", null)
        }
    }

    fun logScanStarted(scanType: String) {
        CrashlyticsHelper.log("scan:start:$scanType")
        runCatching {
            val bundle = Bundle().apply {
                putString("scan_type", scanType)
            }
            // Log custom security_scan_started event
            // https://firebase.google.com/docs/analytics/events
            analytics()?.logEvent("security_scan_started", bundle)
        }
    }

    fun logScanCompleted(scanType: String, threatsFound: Int, success: Boolean = true) {
        CrashlyticsHelper.log("scan:done:$scanType:threats=$threatsFound:ok=$success")
        runCatching {
            val bundle = Bundle().apply {
                putString("scan_type", scanType)
                putInt("threats_found", threatsFound.coerceAtLeast(0))
                putString("status", if (success) "success" else "error")
            }
            // Log custom security_scan_completed event
            // https://firebase.google.com/docs/analytics/events
            analytics()?.logEvent("security_scan_completed", bundle)
        }
    }

    fun logVpnConnect(
        mode: String,
        protocol: String,
        killSwitchEnabled: Boolean,
        meshEnabled: Boolean
    ) {
        CrashlyticsHelper.log("vpn:connect:$mode:$protocol")
        CrashlyticsHelper.setCustomKey("vpn_protocol", protocol)
        runCatching {
            val bundle = Bundle().apply {
                putString("vpn_mode", mode)
                putString("vpn_protocol", protocol)
                putString("kill_switch", if (killSwitchEnabled) "enabled" else "disabled")
                putString("mesh_enabled", if (meshEnabled) "enabled" else "disabled")
            }
            // Log custom vpn_connect event
            // https://firebase.google.com/docs/analytics/events
            analytics()?.logEvent("vpn_connect", bundle)
        }
    }

    fun logVpnDisconnect() {
        CrashlyticsHelper.log("vpn:disconnect")
        runCatching {
            // Log custom vpn_disconnect event
            // https://firebase.google.com/docs/analytics/events
            analytics()?.logEvent("vpn_disconnect", null)
        }
    }
}
