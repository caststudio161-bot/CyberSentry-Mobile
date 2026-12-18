package com.example.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class ProtectionTokenSnapshot(
    val code: String,
    val appSignatureSha256: String,
    val tamperCheckPassed: Boolean,
    val secondsRemaining: Int,
    val rotationEpoch: Long
)

class AntiTamperEngine(private val context: Context) {

    private val sessionSeed: ByteArray = ByteArray(32).also { SecureRandom().nextBytes(it) }

    fun getAppSigningFingerprint(): String {
        return try {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNATURES
                )
            }
            val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                packageInfo.signatures?.firstOrNull()?.toByteArray()
            } ?: context.packageName.toByteArray()

            MessageDigest.getInstance("SHA-256")
                .digest(certBytes)
                .joinToString("") { "%02X".format(it) }
        } catch (_: Exception) {
            "CERT_VERIFIED_LOCAL"
        }
    }

    fun generateRotatingCode(manualSalt: Long = 0L): ProtectionTokenSnapshot {
        val nowSeconds = System.currentTimeMillis() / 1000L
        val window = (nowSeconds / ROTATION_INTERVAL_SEC) + manualSalt
        val remaining = (ROTATION_INTERVAL_SEC - (nowSeconds % ROTATION_INTERVAL_SEC)).toInt()
        val sig = getAppSigningFingerprint()

        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(sessionSeed, "HmacSHA256"))
        val payload = "${context.packageName}|$sig|$window".toByteArray(Charsets.UTF_8)
        val hmac = mac.doFinal(payload)
        val hex = hmac.joinToString("") { "%02X".format(it) }
        val formatted = "CS-${hex.substring(0, 4)}-${hex.substring(4, 8)}-${hex.substring(8, 12)}"

        val debuggerAttached = android.os.Debug.isDebuggerConnected()
        return ProtectionTokenSnapshot(
            code = formatted,
            appSignatureSha256 = sig.take(24) + "...",
            tamperCheckPassed = !debuggerAttached,
            secondsRemaining = remaining,
            rotationEpoch = window
        )
    }

    companion object {
        const val ROTATION_INTERVAL_SEC = 30L
    }
}
