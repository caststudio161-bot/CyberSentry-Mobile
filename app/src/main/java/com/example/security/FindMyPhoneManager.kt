package com.example.security

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.data.model.LiveLocationSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FindMyPhoneManager(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private val intruderManager = IntruderDefenseManager(context)
    private var activeListener: LocationListener? = null
    private var activeRingtone: Ringtone? = null

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @Suppress("MissingPermission")
    fun readLastKnownLocation(): LiveLocationSnapshot? {
        if (!hasLocationPermission() || locationManager == null) return null
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        val best: Location? = providers.mapNotNull { prov ->
            try {
                if (locationManager.isProviderEnabled(prov)) locationManager.getLastKnownLocation(prov) else null
            } catch (_: SecurityException) {
                null
            }
        }.maxByOrNull { it.time }

        return best?.let { loc ->
            LiveLocationSnapshot(
                latitude = loc.latitude,
                longitude = loc.longitude,
                accuracyMeters = loc.accuracy,
                provider = loc.provider?.uppercase() ?: "GPS",
                speedKmh = loc.speed * 3.6f,
                updatedAtMillis = loc.time,
                trackingActive = activeListener != null
            )
        }
    }

    @Suppress("MissingPermission")
    fun startLiveTracking(onLocationUpdate: (LiveLocationSnapshot) -> Unit): Boolean {
        if (!hasLocationPermission() || locationManager == null) return false
        stopLiveTracking()
        val listener = LocationListener { loc ->
            onLocationUpdate(
                LiveLocationSnapshot(
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    accuracyMeters = loc.accuracy,
                    provider = loc.provider?.uppercase() ?: "GPS",
                    speedKmh = loc.speed * 3.6f,
                    updatedAtMillis = System.currentTimeMillis(),
                    trackingActive = true
                )
            )
        }
        activeListener = listener
        var subscribed = false
        for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            try {
                if (locationManager.isProviderEnabled(provider)) {
                    locationManager.requestLocationUpdates(
                        provider,
                        2500L,
                        2f,
                        listener,
                        Looper.getMainLooper()
                    )
                    subscribed = true
                }
            } catch (e: Exception) {
                Log.w("FindMyLocation", "Could not subscribe $provider: ${e.message}")
            }
        }
        readLastKnownLocation()?.let { onLocationUpdate(it.copy(trackingActive = true)) }
        return subscribed || hasLocationPermission()
    }

    fun stopLiveTracking() {
        val listener = activeListener ?: return
        try {
            locationManager?.removeUpdates(listener)
        } catch (_: Exception) {
        }
        activeListener = null
    }

    suspend fun captureLivePhoto(lifecycleOwner: LifecycleOwner?, targetLabel: String): Uri? {
        val res = intruderManager.captureAndSaveIntruderPhoto(
            lifecycleOwner = lifecycleOwner,
            attemptCount = 0,
            authMethodLabel = "FindMy:$targetLabel"
        )
        return res.galleryUri
    }

    suspend fun createVideoCaptureUri(targetLabel: String): Uri? = withContext(Dispatchers.IO) {
        try {
            val safeName = targetLabel.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(20)
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, "CyberSentry_FindMy_${safeName}_${System.currentTimeMillis()}.mp4")
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/CyberSentry_FindMy")
                }
            }
            context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
        } catch (e: Exception) {
            Log.w("FindMyVideo", "Failed creating MediaStore video URI: ${e.message}")
            null
        }
    }

    fun startLoudSound() {
        stopLoudSound()
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val ringtone = RingtoneManager.getRingtone(context, uri)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone?.isLooping = true
            }
            ringtone?.play()
            activeRingtone = ringtone
        } catch (_: Exception) {
            intruderManager.playAlarmPulse()
        }
        intruderManager.setFlashlightTorch(true)
    }

    fun stopLoudSound() {
        try {
            activeRingtone?.stop()
        } catch (_: Exception) {
        }
        activeRingtone = null
        intruderManager.stopAlarmAudioAndFlash()
    }
}
