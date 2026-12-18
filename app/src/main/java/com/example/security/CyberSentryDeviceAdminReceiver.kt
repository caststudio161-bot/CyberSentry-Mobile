package com.example.security

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.UserHandle
import android.util.Log
import com.example.MainActivity
import com.example.R
import com.example.data.model.ThreatSeverity

/**
 * Integrates CyberSentry directly with Android OS screen-lock security.
 * When enabled as Device Administrator, wrong lock-screen PIN/password entries trigger
 * onPasswordFailed(), activating the CyberSentry siren, alert notification, and intruder photo capture flag.
 */
class CyberSentryDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i(TAG, "CyberSentry Device Administrator enabled")
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ADMIN_ACTIVE, true)
            .apply()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.w(TAG, "CyberSentry Device Administrator disabled")
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ADMIN_ACTIVE, false)
            .apply()
    }

    override fun onPasswordFailed(context: Context, intent: Intent, user: UserHandle) {
        super.onPasswordFailed(context, intent, user)
        handleWrongPhonePin(context)
    }

    @Suppress("DEPRECATION")
    override fun onPasswordFailed(context: Context, intent: Intent) {
        super.onPasswordFailed(context, intent)
        handleWrongPhonePin(context)
    }

    override fun onPasswordSucceeded(context: Context, intent: Intent, user: UserHandle) {
        super.onPasswordSucceeded(context, intent, user)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_PHONE_FAILED_PINS, 0)
            .apply()
    }

    private fun handleWrongPhonePin(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val count = prefs.getInt(KEY_PHONE_FAILED_PINS, 0) + 1
        prefs.edit()
            .putInt(KEY_PHONE_FAILED_PINS, count)
            .putBoolean(KEY_PENDING_INTRUDER_CAPTURE, true)
            .putLong(KEY_LAST_FAILURE_TS, System.currentTimeMillis())
            .apply()

        Log.w(TAG, "Phone screen-lock failed PIN attempt #$count detected by CyberSentry!")

        // Fire loud alarm & notification immediately once threshold reached (1+ wrong phone PINs)
        runCatching {
            val notifier = CyberNotificationManager(context)
            notifier.notifyThreatDetected(
                threatTitle = "INTRUDER ALERT: Wrong Phone Lock PIN (#$count)",
                source = "Android OS Screen-Lock Security Bridge",
                severity = ThreatSeverity.CRITICAL
            )
        }
        runCatching {
            if (count >= 2) {
                FindMyPhoneManager(context).startLoudSound()
            }
        }
        runCatching {
            val launch = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra(EXTRA_PHONE_LOCK_INTRUDER, true)
                putExtra(EXTRA_FAILED_COUNT, count)
            }
            context.startActivity(launch)
        }
    }

    companion object {
        private const val TAG = "CyberSentryDevAdmin"
        const val PREFS_NAME = "cybersentry_device_admin_prefs"
        const val KEY_ADMIN_ACTIVE = "admin_active"
        const val KEY_PHONE_FAILED_PINS = "phone_failed_pins"
        const val KEY_PENDING_INTRUDER_CAPTURE = "pending_intruder_capture"
        const val KEY_LAST_FAILURE_TS = "last_failure_ts"
        const val EXTRA_PHONE_LOCK_INTRUDER = "extra_phone_lock_intruder"
        const val EXTRA_FAILED_COUNT = "extra_failed_count"

        fun componentName(context: Context): ComponentName =
            ComponentName(context.applicationContext, CyberSentryDeviceAdminReceiver::class.java)

        fun isDeviceAdminActive(context: Context): Boolean = runCatching {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            dpm?.isAdminActive(componentName(context)) == true
        }.getOrDefault(false)

        fun buildActivateAdminIntent(context: Context): Intent =
            Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, componentName(context))
                putExtra(
                    DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    context.getString(R.string.device_admin_explanation)
                )
            }

        fun lockDeviceNowIfAdmin(context: Context): Boolean = runCatching {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            if (dpm != null && dpm.isAdminActive(componentName(context))) {
                dpm.lockNow()
                true
            } else {
                false
            }
        }.getOrDefault(false)

        fun consumePendingIntruderAlert(context: Context): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val pending = prefs.getBoolean(KEY_PENDING_INTRUDER_CAPTURE, false)
            if (!pending) return 0
            val lastTs = prefs.getLong(KEY_LAST_FAILURE_TS, 0L)
            val count = prefs.getInt(KEY_PHONE_FAILED_PINS, 0)
            prefs.edit()
                .putBoolean(KEY_PENDING_INTRUDER_CAPTURE, false)
                .putInt(KEY_PHONE_FAILED_PINS, 0)
                .apply()
            // Only trigger in-app alarm if the wrong phone-lock PIN occurred within the last 5 minutes
            val ageMs = System.currentTimeMillis() - lastTs
            return if (count >= 2 && lastTs > 0L && ageMs in 0L..300_000L) count else 0
        }
    }
}
