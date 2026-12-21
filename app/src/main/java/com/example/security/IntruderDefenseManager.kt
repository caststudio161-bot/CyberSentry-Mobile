package com.example.security

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

data class IntruderCaptureResult(
    val galleryUri: Uri?,
    val savedToGallery: Boolean,
    val usedRealCamera: Boolean
)

class IntruderDefenseManager(private val context: Context) {

    private var toneGenerator: ToneGenerator? = null

    suspend fun captureAndSaveIntruderPhoto(
        lifecycleOwner: LifecycleOwner?,
        attemptCount: Int,
        authMethodLabel: String
    ): IntruderCaptureResult {
        val hasCameraPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (hasCameraPerm && lifecycleOwner != null) {
            val cameraFile = captureFromFrontCamera(lifecycleOwner)
            if (cameraFile != null) {
                val uri = saveFileToGallery(cameraFile, "CyberSentry_Intruder_${System.currentTimeMillis()}.jpg")
                cameraFile.delete()
                return IntruderCaptureResult(
                    galleryUri = uri,
                    savedToGallery = uri != null,
                    usedRealCamera = true
                )
            }
        }

        // Fallback forensic incident card saved to Gallery when running on headless emulator or without camera hardware
        val fallbackUri = saveForensicIncidentBitmapToGallery(attemptCount, authMethodLabel)
        return IntruderCaptureResult(
            galleryUri = fallbackUri,
            savedToGallery = fallbackUri != null,
            usedRealCamera = false
        )
    }

    private suspend fun captureFromFrontCamera(lifecycleOwner: LifecycleOwner): File? =
        withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { cont ->
                try {
                    val providerFuture = ProcessCameraProvider.getInstance(context)
                    providerFuture.addListener({
                        try {
                            val cameraProvider = providerFuture.get()
                            val hasFront = cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                            val selector = if (hasFront) {
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            } else if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                                CameraSelector.DEFAULT_BACK_CAMERA
                            } else {
                                if (cont.isActive) cont.resume(null)
                                return@addListener
                            }

                            val imageCapture = ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .build()

                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(lifecycleOwner, selector, imageCapture)

                            val outFile = File(context.cacheDir, "intruder_tmp_${System.currentTimeMillis()}.jpg")
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(outFile).build()
                            imageCapture.takePicture(
                                outputOptions,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                        cameraProvider.unbindAll()
                                        if (cont.isActive) cont.resume(outFile)
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        Log.w("IntruderCamera", "Capture failed: ${exception.message}")
                                        cameraProvider.unbindAll()
                                        if (cont.isActive) cont.resume(null)
                                    }
                                }
                            )
                        } catch (e: Exception) {
                            Log.w("IntruderCamera", "Camera bind failed: ${e.message}")
                            if (cont.isActive) cont.resume(null)
                        }
                    }, ContextCompat.getMainExecutor(context))
                } catch (e: Exception) {
                    Log.w("IntruderCamera", "Provider failed: ${e.message}")
                    if (cont.isActive) cont.resume(null)
                }
            }
        }

    private suspend fun saveFileToGallery(sourceFile: File, displayName: String): Uri? =
        withContext(Dispatchers.IO) {
            try {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/CyberSentry_Intruders")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext null
                resolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { input -> input.copyTo(out) }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
                uri
            } catch (e: Exception) {
                Log.w("IntruderGallery", "MediaStore save failed: ${e.message}")
                null
            }
        }

    private suspend fun saveForensicIncidentBitmapToGallery(
        attemptCount: Int,
        authMethodLabel: String
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            val bitmap = Bitmap.createBitmap(720, 480, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.parseColor("#070B14"))

            val borderPaint = Paint().apply {
                color = Color.parseColor("#FF3B5C")
                style = Paint.Style.STROKE
                strokeWidth = 8f
            }
            canvas.drawRect(16f, 16f, 704f, 464f, borderPaint)

            val titlePaint = Paint().apply {
                color = Color.parseColor("#FF3B5C")
                textSize = 36f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#F0F5FF")
                textSize = 24f
            }
            val monoPaint = Paint().apply {
                color = Color.parseColor("#00E5FF")
                textSize = 20f
            }

            val isPl = com.example.ui.i18n.LanguageStore(context).getLanguage() == com.example.ui.i18n.AppLanguage.PL
            val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            canvas.drawText("CYBERSENTRY INTRUDER ALERT", 48f, 96f, titlePaint)
            canvas.drawText(
                if (isPl) "Nieudane próby: $attemptCount (Metoda: $authMethodLabel)"
                else "Failed unlock attempts: $attemptCount (Method: $authMethodLabel)",
                48f, 168f, bodyPaint
            )
            canvas.drawText(
                if (isPl) "Urządzenie: ${Build.MANUFACTURER} ${Build.MODEL}"
                else "Device: ${Build.MANUFACTURER} ${Build.MODEL}",
                48f, 218f, bodyPaint
            )
            canvas.drawText(
                if (isPl) "Czas zdarzenia: $ts" else "Event timestamp: $ts",
                48f, 268f, monoPaint
            )
            canvas.drawText(
                if (isPl) "Dowód zapisany automatycznie w galerii • $CYBERSENTRY_SUPPORT_EMAIL"
                else "Evidence automatically archived in gallery • $CYBERSENTRY_SUPPORT_EMAIL",
                48f, 340f, monoPaint
            )

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "CyberSentry_Alert_${System.currentTimeMillis()}.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/CyberSentry_Intruders")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext null
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            bitmap.recycle()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        } catch (e: Exception) {
            Log.w("IntruderGallery", "Forensic snapshot save failed: ${e.message}")
            null
        }
    }

    fun buildEmailDispatchIntent(
        recipientEmail: String,
        photoUri: Uri?,
        attemptCount: Int,
        authMethodLabel: String
    ): Intent {
        val isPl = com.example.ui.i18n.LanguageStore(context).getLanguage() == com.example.ui.i18n.AppLanguage.PL
        val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val recipients = buildList {
            add(CYBERSENTRY_SUPPORT_EMAIL)
            if (recipientEmail.isNotBlank() && !recipientEmail.equals(CYBERSENTRY_SUPPORT_EMAIL, ignoreCase = true)) {
                add(recipientEmail.trim())
            }
        }.toTypedArray()

        return Intent(Intent.ACTION_SEND).apply {
            type = if (photoUri != null) "image/jpeg" else "text/plain"
            putExtra(Intent.EXTRA_EMAIL, recipients)
            putExtra(
                Intent.EXTRA_SUBJECT,
                if (isPl) "[CyberSentry ALARM] Wykryto $attemptCount nieudane próby odblokowania!"
                else "[CyberSentry ALARM] Detected $attemptCount failed unlock attempts!"
            )
            putExtra(
                Intent.EXTRA_TEXT,
                if (isPl) {
                    "Alert bezpieczeństwa CyberSentry!\n" +
                        "Urządzenie: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
                        "Metoda blokady: $authMethodLabel\n" +
                        "Liczba błędnych prób: $attemptCount\n" +
                        "Czas: $ts\n" +
                        "Zdjęcie sprawcy zostało zapisane w galerii urządzenia i przesłane do SOC ($CYBERSENTRY_SUPPORT_EMAIL)."
                } else {
                    "CyberSentry Security Intruder Alert!\n" +
                        "Device: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
                        "Lock method: $authMethodLabel\n" +
                        "Failed attempts: $attemptCount\n" +
                        "Timestamp: $ts\n" +
                        "Intruder photo evidence has been saved to the device gallery and routed to CyberSentry SOC ($CYBERSENTRY_SUPPORT_EMAIL)."
                }
            )
            if (photoUri != null) {
                putExtra(Intent.EXTRA_STREAM, photoUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    fun buildAlarmMediaEmailIntent(
        recipientEmail: String,
        mediaUri: Uri?,
        isVideo: Boolean,
        deviceName: String
    ): Intent {
        val isPl = com.example.ui.i18n.LanguageStore(context).getLanguage() == com.example.ui.i18n.AppLanguage.PL
        val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val recipients = buildList {
            add(CYBERSENTRY_SUPPORT_EMAIL)
            if (recipientEmail.isNotBlank() && !recipientEmail.equals(CYBERSENTRY_SUPPORT_EMAIL, ignoreCase = true)) {
                add(recipientEmail.trim())
            }
        }.toTypedArray()

        return Intent(Intent.ACTION_SEND).apply {
            type = when {
                mediaUri == null -> "text/plain"
                isVideo -> "video/mp4"
                else -> "image/jpeg"
            }
            putExtra(Intent.EXTRA_EMAIL, recipients)
            putExtra(
                Intent.EXTRA_SUBJECT,
                if (isPl) {
                    if (isVideo) "[CyberSentry ALARM WIDEO] Nagranie alarmowe — $deviceName"
                    else "[CyberSentry ALARM FOTO] Zdjęcie alarmowe — $deviceName"
                } else {
                    if (isVideo) "[CyberSentry ALARM VIDEO] Security Video Evidence — $deviceName"
                    else "[CyberSentry ALARM PHOTO] Security Photo Evidence — $deviceName"
                }
            )
            putExtra(
                Intent.EXTRA_TEXT,
                if (isPl) {
                    "Dowód alarmu CyberSentry SOC v6.0\nUrządzenie: $deviceName\nTyp: ${if (isVideo) "Wideo alarmowe" else "Zdjęcie alarmowe"}\nCzas: $ts\nKonto: $recipientEmail\nCentrum wsparcia: $CYBERSENTRY_SUPPORT_EMAIL"
                } else {
                    "CyberSentry SOC v6.0 Security Alarm Evidence\nDevice: $deviceName\nMedia Type: ${if (isVideo) "Alarm Video Clip" else "Alarm Camera Snapshot"}\nTimestamp: $ts\nAccount: $recipientEmail\nSupport Dispatch: $CYBERSENTRY_SUPPORT_EMAIL"
                }
            )
            if (mediaUri != null) {
                putExtra(Intent.EXTRA_STREAM, mediaUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    fun setFlashlightTorch(enabled: Boolean) {
        try {
            val camManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
            for (id in camManager.cameraIdList) {
                val chars = camManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                if (hasFlash) {
                    camManager.setTorchMode(id, enabled)
                    break
                }
            }
        } catch (_: Exception) {
            // Device may lack flash hardware (e.g., emulator)
        }
    }

    fun playAlarmPulse() {
        try {
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 85)
            }
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 350)
        } catch (_: Exception) {
            // Audio device unavailable
        }
    }

    fun stopAlarmAudioAndFlash() {
        setFlashlightTorch(false)
        try {
            toneGenerator?.stopTone()
            toneGenerator?.release()
            toneGenerator = null
        } catch (_: Exception) {
            toneGenerator = null
        }
    }
}
