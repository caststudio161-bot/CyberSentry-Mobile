package com.example.security

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class EncryptedFileOutput(
    val originalName: String,
    val encryptedFileName: String,
    val sizeBytes: Long,
    val sha256Checksum: String
)

class Aes256VaultEngine(private val context: Context) {

    private val vaultDir: File
        get() = File(context.filesDir, "aes256_vault").apply {
            if (!exists()) mkdirs()
        }

    private val prefs = context.getSharedPreferences("cybersentry_secure_prefs", Context.MODE_PRIVATE)

    private fun getOrCreateKeystoreSecret(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    fun saveProtectedPreference(key: String, value: String) {
        val secretKey = getOrCreateKeystoreSecret()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val encoded = Base64.encodeToString(iv + ciphertext, Base64.NO_WRAP)
        prefs.edit().putString(key, encoded).apply()
    }

    fun readProtectedPreference(key: String, defaultValue: String): String {
        val encoded = prefs.getString(key, null) ?: return defaultValue
        return try {
            val raw = Base64.decode(encoded, Base64.NO_WRAP)
            val iv = raw.copyOfRange(0, 12)
            val ciphertext = raw.copyOfRange(12, raw.size)
            val secretKey = getOrCreateKeystoreSecret()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            defaultValue
        }
    }

    fun getEmergencyPin(): String = readProtectedPreference(KEY_EMERGENCY_PIN, "9110")
    fun setEmergencyPin(pin: String) = saveProtectedPreference(KEY_EMERGENCY_PIN, pin)

    fun getStandardPin(): String = readProtectedPreference(KEY_STANDARD_PIN, "1234")
    fun setStandardPin(pin: String) = saveProtectedPreference(KEY_STANDARD_PIN, pin)

    fun getStandardPassword(): String = readProtectedPreference(KEY_STANDARD_PASSWORD, "Cyber2026!")
    fun setStandardPassword(password: String) = saveProtectedPreference(KEY_STANDARD_PASSWORD, password)

    fun getStandardPattern(): String = readProtectedPreference(KEY_STANDARD_PATTERN, "0-1-2-5-8")
    fun setStandardPattern(pattern: String) = saveProtectedPreference(KEY_STANDARD_PATTERN, pattern)

    private fun deriveAes256Key(passphrase: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        val secretBytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(secretBytes, "AES")
    }

    private fun isPl(): Boolean = com.example.ui.i18n.LanguageStore(context).getLanguage() == com.example.ui.i18n.AppLanguage.PL

    suspend fun encryptUriToVault(
        sourceUri: Uri,
        passphrase: String
    ): Result<EncryptedFileOutput> = withContext(Dispatchers.IO) {
        try {
            val pl = isPl()
            val originalName = queryDisplayName(sourceUri) ?: "document_${System.currentTimeMillis()}.bin"
            val plainBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(
                    IllegalStateException(if (pl) "Nie udało się odczytać wybranego pliku" else "Could not read the selected file")
                )

            val sha256 = sha256Hex(plainBytes)
            val random = SecureRandom()
            val salt = ByteArray(SALT_LEN).also { random.nextBytes(it) }
            val iv = ByteArray(GCM_IV_LEN).also { random.nextBytes(it) }

            val secretKey = deriveAes256Key(passphrase, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val encryptedPayload = cipher.doFinal(plainBytes)

            val encryptedName = "vault_${UUID.randomUUID().toString().replace("-", "").take(14)}.aes256"
            val targetFile = File(vaultDir, encryptedName)
            FileOutputStream(targetFile).use { out ->
                out.write(MAGIC_HEADER)
                out.write(salt)
                out.write(iv)
                out.write(encryptedPayload)
            }

            Result.success(
                EncryptedFileOutput(
                    originalName = originalName,
                    encryptedFileName = encryptedName,
                    sizeBytes = plainBytes.size.toLong(),
                    sha256Checksum = sha256
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun decryptVaultFileToUri(
        encryptedFileName: String,
        destinationUri: Uri,
        passphrase: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val pl = isPl()
        try {
            val sourceFile = File(vaultDir, encryptedFileName)
            if (!sourceFile.exists()) {
                return@withContext Result.failure(
                    IllegalStateException(if (pl) "Plik zaszyfrowany nie istnieje lokalnie na tym urządzeniu" else "Encrypted file does not exist locally on this device")
                )
            }
            val raw = sourceFile.readBytes()
            val headerLen = MAGIC_HEADER.size
            if (raw.size <= headerLen + SALT_LEN + GCM_IV_LEN) {
                return@withContext Result.failure(
                    IllegalStateException(if (pl) "Uszkodzony nagłówek pliku AES-256" else "Corrupted AES-256 file header")
                )
            }
            val salt = raw.copyOfRange(headerLen, headerLen + SALT_LEN)
            val iv = raw.copyOfRange(headerLen + SALT_LEN, headerLen + SALT_LEN + GCM_IV_LEN)
            val ciphertext = raw.copyOfRange(headerLen + SALT_LEN + GCM_IV_LEN, raw.size)

            val secretKey = deriveAes256Key(passphrase, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val plainBytes = cipher.doFinal(ciphertext)

            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                out.write(plainBytes)
            } ?: return@withContext Result.failure(
                IllegalStateException(if (pl) "Nie można zapisać odszyfrowanego pliku" else "Unable to save decrypted file")
            )

            Result.success(sha256Hex(plainBytes))
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    if (pl) "Błąd deszyfrowania AES-256 (sprawdź hasło sejfu): ${e.message}"
                    else "AES-256 decryption error (verify vault passphrase): ${e.message}"
                )
            )
        }
    }

    suspend fun shredLocalFile(encryptedFileName: String) = withContext(Dispatchers.IO) {
        val file = File(vaultDir, encryptedFileName)
        if (file.exists()) {
            val len = file.length().toInt().coerceAtMost(2 * 1024 * 1024)
            if (len > 0) {
                val noise = ByteArray(len)
                SecureRandom().nextBytes(noise)
                FileOutputStream(file).use { it.write(noise) }
            }
            file.delete()
        }
    }

    suspend fun wipeEntireLocalVault() = withContext(Dispatchers.IO) {
        vaultDir.listFiles()?.forEach { file ->
            shredLocalFile(file.name)
        }
    }

    fun localEncryptedExists(encryptedFileName: String): Boolean =
        File(vaultDir, encryptedFileName).exists()

    suspend fun encryptStringToBackupFile(
        jsonPayload: String,
        passphrase: String,
        destinationUri: Uri
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val plainBytes = jsonPayload.toByteArray(Charsets.UTF_8)
            val random = SecureRandom()
            val salt = ByteArray(SALT_LEN).also { random.nextBytes(it) }
            val iv = ByteArray(GCM_IV_LEN).also { random.nextBytes(it) }

            val secretKey = deriveAes256Key(passphrase, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val encryptedPayload = cipher.doFinal(plainBytes)

            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                out.write("CS_BACKUP_V1".toByteArray(Charsets.US_ASCII))
                out.write(salt)
                out.write(iv)
                out.write(encryptedPayload)
            } ?: return@withContext Result.failure(IllegalStateException("Cannot open output stream for backup"))

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun decryptBackupFileToString(
        sourceUri: Uri,
        passphrase: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val raw = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(IllegalStateException("Cannot read backup file"))
            val header = "CS_BACKUP_V1".toByteArray(Charsets.US_ASCII)
            if (raw.size <= header.size + SALT_LEN + GCM_IV_LEN) {
                return@withContext Result.failure(IllegalStateException("Invalid backup file header or corrupted data"))
            }
            val salt = raw.copyOfRange(header.size, header.size + SALT_LEN)
            val iv = raw.copyOfRange(header.size + SALT_LEN, header.size + SALT_LEN + GCM_IV_LEN)
            val ciphertext = raw.copyOfRange(header.size + SALT_LEN + GCM_IV_LEN, raw.size)

            val secretKey = deriveAes256Key(passphrase, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val plainBytes = cipher.doFinal(ciphertext)

            Result.success(String(plainBytes, Charsets.UTF_8))
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Decryption failed (incorrect backup passphrase?): ${e.message}"))
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }

    companion object {
        private const val KEYSTORE_ALIAS = "CyberSentryMasterAes256Key"
        private const val KEY_EMERGENCY_PIN = "emergency_pin_enc"
        private const val KEY_STANDARD_PIN = "standard_pin_enc"
        private const val KEY_STANDARD_PASSWORD = "standard_pass_enc"
        private const val KEY_STANDARD_PATTERN = "standard_pattern_enc"
        private const val PBKDF2_ITERATIONS = 100_000
        private const val SALT_LEN = 16
        private const val GCM_IV_LEN = 12
        private val MAGIC_HEADER = "CS_AES256_V1".toByteArray(Charsets.US_ASCII)

        fun sha256Hex(bytes: ByteArray): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
