package com.example.data.firebase

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.crashlytics.FirebaseCrashlytics

private const val TAG = "CrashlyticsHelper"

/**
 * Safe wrapper around Firebase Crashlytics for crash reporting, breadcrumbs, and non-fatal errors.
 * All calls are guarded so missing console initialization or test environments never crash the app.
 */
object CrashlyticsHelper {

    fun initialize() {
        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()
            // Collect reports in release builds; disable noisy debug session uploads by default.
            crashlytics.isCrashlyticsCollectionEnabled = !BuildConfig.DEBUG
            crashlytics.setCustomKey("app_version_name", BuildConfig.VERSION_NAME)
            crashlytics.setCustomKey("app_version_code", BuildConfig.VERSION_CODE)
            crashlytics.setCustomKey("build_type", if (BuildConfig.DEBUG) "debug" else "release")
            Log.d(TAG, "Crashlytics initialized (collectionEnabled=${!BuildConfig.DEBUG}).")
        }.onFailure { error ->
            Log.w(TAG, "Crashlytics initialization skipped: ${error.message}")
        }
    }

    fun enableCollectionForTest() {
        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.isCrashlyticsCollectionEnabled = true
            crashlytics.log("Manual Crashlytics verification triggered from Diagnostics.")
        }
    }

    fun setUserId(userId: String?) {
        runCatching {
            FirebaseCrashlytics.getInstance().setUserId(userId.orEmpty())
        }.onFailure { error ->
            Log.w(TAG, "Failed to update Crashlytics userId: ${error.message}")
        }
    }

    fun setCustomKey(key: String, value: String) {
        runCatching {
            FirebaseCrashlytics.getInstance().setCustomKey(key, value)
        }
    }

    fun log(message: String) {
        runCatching {
            FirebaseCrashlytics.getInstance().log(message)
        }
    }

    fun recordException(throwable: Throwable, contextMessage: String? = null) {
        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()
            if (!contextMessage.isNullOrBlank()) {
                crashlytics.log(contextMessage)
            }
            crashlytics.recordException(throwable)
        }.onFailure { error ->
            Log.w(TAG, "Failed to record non-fatal exception: ${error.message}")
        }
    }
}
