package com.example.data.firebase

import android.content.Context
import android.os.Build
import com.example.R
import com.example.data.model.AccountProviderType
import com.example.data.model.AccountSyncStatus
import com.example.data.model.AdminPayoutConfig
import com.example.data.model.BillingInvoice
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.DevicePlatform
import com.example.data.model.EmailAuditLog
import com.example.data.model.IntruderAuthMethod
import com.example.data.model.IntruderLog
import com.example.data.model.ParentalControlPolicy
import com.example.data.model.PaymentProvider
import com.example.data.model.ProtectedDevice
import com.example.data.model.PublicCheckoutConfig
import com.example.data.model.SecurityProfile
import com.example.data.model.SubAccountMember
import com.example.data.model.SubAccountMessage
import com.example.data.model.SubscriptionTier
import com.example.data.model.SyncedAccount
import com.example.data.model.ThreatActionStatus
import com.example.data.model.ThreatCategory
import com.example.data.model.ThreatEvent
import com.example.data.model.ThreatSeverity
import com.example.data.model.VaultFileRecord
import com.example.data.model.VaultCredentialItem
import com.example.data.model.FileScanReport
import com.example.data.model.TvBroadcastConfig
import com.example.data.model.TvStudioBroadcastItem
import com.example.data.model.TvStudioItemType
import com.example.data.model.TvStudioMediaFormat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CyberSentryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun isGuestMode(): Boolean = auth.currentUser == null

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: "guest_user_local"

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, operation: OperationType, path: String): Flow<T> =
        this.catch { error ->
            if (isGuestMode()) return@catch
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, operation, path)
            }
            throw error
        }

    fun observeProfile(userId: String): Flow<SecurityProfile?> = flow {
        if (isGuestMode()) {
            emit(SecurityProfile(id = userId, userId = userId, alertEmail = "guest@cybersentry.local", planTier = SubscriptionTier.ULTIMATE.name))
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(SecurityProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeDevices(userId: String): Flow<List<ProtectedDevice>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/devices"
        emitAll(
            db.collection("users").document(uid).collection("devices")
                .snapshots()
                .map { snap -> snap.toObjects(ProtectedDevice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeInvoices(userId: String): Flow<List<BillingInvoice>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/invoices"
        emitAll(
            db.collection("users").document(uid).collection("invoices")
                .snapshots()
                .map { snap -> snap.toObjects(BillingInvoice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeThreats(userId: String): Flow<List<ThreatEvent>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/threats"
        emitAll(
            db.collection("users").document(uid).collection("threats")
                .snapshots()
                .map { snap -> snap.toObjects(ThreatEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAccounts(userId: String): Flow<List<SyncedAccount>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/accounts"
        emitAll(
            db.collection("users").document(uid).collection("accounts")
                .snapshots()
                .map { snap -> snap.toObjects(SyncedAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeVaultFiles(userId: String): Flow<List<VaultFileRecord>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/vaultFiles"
        emitAll(
            db.collection("users").document(uid).collection("vaultFiles")
                .snapshots()
                .map { snap -> snap.toObjects(VaultFileRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeIntruderLogs(userId: String): Flow<List<IntruderLog>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/intruderLogs"
        emitAll(
            db.collection("users").document(uid).collection("intruderLogs")
                .snapshots()
                .map { snap -> snap.toObjects(IntruderLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun ensureInitialized(
        userId: String,
        defaultEmail: String,
        initialProtectionHash: String,
        currentOsInfo: String,
        originalSoftwareOk: Boolean,
        auditScore: Int
    ): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val userRef = db.collection("users").document(uid)
            val existingProfile = userRef.get().await()
            if (!existingProfile.exists()) {
                val safeEmail = defaultEmail.take(190)
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "alertEmail" to safeEmail,
                        "emergencyPinConfigured" to true,
                        "guard24hEnabled" to true,
                        "autoUpdatesEnabled" to true,
                        "definitionVersion" to "2026.12.18-v6.0",
                        "protectionCodeHash" to initialProtectionHash.take(120),
                        "lastAuditScore" to auditScore.coerceIn(0, 100),
                        "planTier" to SubscriptionTier.FREE.name,
                        "billingFullName" to safeEmail.substringBefore("@").ifBlank { "CyberSentry User" }.take(110),
                        "billingCompany" to "",
                        "billingTaxId" to "",
                        "billingAddress" to "",
                        "billingCity" to "",
                        "billingPostalCode" to "",
                        "billingCountry" to "United Kingdom",
                        "phoneNumber" to "",
                        "preferredPayment" to PaymentProvider.STRIPE.name,
                        "paymentMethodLabel" to "",
                        "autoRenew" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val devicesRef = userRef.collection("devices")
            val deviceSnap = devicesRef.limit(1).get().await()
            if (deviceSnap.isEmpty) {
                val mobileId = "dev_android_${Build.MODEL.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24)}"
                devicesRef.document(mobileId).set(
                    mapOf(
                        "userId" to uid,
                        "name" to "${Build.MANUFACTURER} ${Build.MODEL}".take(90),
                        "platform" to DevicePlatform.MOBILE.name,
                        "osInfo" to currentOsInfo.take(110),
                        "originalSoftwareVerified" to originalSoftwareOk,
                        "guard24hActive" to true,
                        "vpnActive" to false,
                        "remoteWipePending" to false,
                        "wiped" to false,
                        "securityScore" to auditScore.coerceIn(0, 100),
                        "ownerName" to defaultEmail.substringBefore("@").ifBlank { "Key Holder" }.take(60),
                        "familyRole" to "ADMIN",
                        "latitude" to 0.0,
                        "longitude" to 0.0,
                        "liveTrackEnabled" to false,
                        "remoteLockActive" to false,
                        "soundAlarmActive" to false,
                        "cameraStatus" to "IDLE",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (defaultEmail.isNotBlank()) {
                val accountsRef = userRef.collection("accounts")
                val accSnap = accountsRef.limit(1).get().await()
                if (accSnap.isEmpty) {
                    accountsRef.document("acc_primary_google").set(
                        mapOf(
                            "userId" to uid,
                            "label" to "Google Account ($defaultEmail)".take(110),
                            "providerType" to AccountProviderType.ACCOUNT.name,
                            "twoFactorEnabled" to true,
                            "antiPhishingEnabled" to true,
                            "syncStatus" to AccountSyncStatus.SYNCED.name,
                            "breachCount" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileSettings(
        userId: String,
        alertEmail: String? = null,
        guard24hEnabled: Boolean? = null,
        autoUpdatesEnabled: Boolean? = null,
        definitionVersion: String? = null,
        protectionCodeHash: String? = null,
        lastAuditScore: Int? = null,
        audioAlertsEnabled: Boolean? = null
    ): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            alertEmail?.let { updates["alertEmail"] = it.trim().take(190) }
            guard24hEnabled?.let { updates["guard24hEnabled"] = it }
            autoUpdatesEnabled?.let { updates["autoUpdatesEnabled"] = it }
            definitionVersion?.let { updates["definitionVersion"] = it.take(60) }
            protectionCodeHash?.let { updates["protectionCodeHash"] = it.take(120) }
            lastAuditScore?.let { updates["lastAuditScore"] = it.coerceIn(0, 100) }
            audioAlertsEnabled?.let { updates["audioAlertsEnabled"] = it }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBillingAndPlan(
        userId: String,
        planTier: SubscriptionTier? = null,
        alertEmail: String? = null,
        billingFullName: String? = null,
        billingCompany: String? = null,
        billingTaxId: String? = null,
        billingAddress: String? = null,
        billingCity: String? = null,
        billingPostalCode: String? = null,
        billingCountry: String? = null,
        phoneNumber: String? = null,
        paymentMethodLabel: String? = null,
        preferredPayment: PaymentProvider? = null,
        autoRenew: Boolean? = null
    ): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            // planTier is an entitlement and must only be written by trusted server-side code
            // after verified payment settlement; Firestore rules reject client writes to it.
            alertEmail?.takeIf { it.isNotBlank() }?.let { updates["alertEmail"] = it.trim().take(195) }
            billingFullName?.let { updates["billingFullName"] = it.trim().take(115) }
            billingCompany?.let { updates["billingCompany"] = it.trim().take(115) }
            billingTaxId?.let { updates["billingTaxId"] = it.trim().take(60) }
            billingAddress?.let { updates["billingAddress"] = it.trim().take(175) }
            billingCity?.let { updates["billingCity"] = it.trim().take(95) }
            billingPostalCode?.let { updates["billingPostalCode"] = it.trim().take(30) }
            billingCountry?.let { updates["billingCountry"] = it.trim().take(75) }
            phoneNumber?.let { updates["phoneNumber"] = it.trim().take(40) }
            paymentMethodLabel?.let { updates["paymentMethodLabel"] = it.trim().take(80) }
            preferredPayment?.let { updates["preferredPayment"] = it.name }
            autoRenew?.let { updates["autoRenew"] = it }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createBillingInvoice(
        userId: String,
        invoiceNumber: String,
        planTier: SubscriptionTier,
        billingCycle: String,
        amountUsd: Double,
        taxUsd: Double,
        totalUsd: Double,
        paymentProvider: PaymentProvider,
        transactionRef: String,
        customerName: String,
        customerEmail: String,
        customerAddress: String,
        taxId: String
    ): Result<String> {
        val docId = "inv_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        if (isGuestMode()) return Result.success(docId)
        val path = "users/$userId/invoices/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).set(
                mapOf(
                    "userId" to uid,
                    "invoiceNumber" to invoiceNumber.take(60),
                    "planTier" to planTier.name,
                    "billingCycle" to if (billingCycle == "YEARLY") "YEARLY" else "MONTHLY",
                    "amountUsd" to amountUsd.coerceAtLeast(0.0),
                    "taxUsd" to taxUsd.coerceAtLeast(0.0),
                    "totalUsd" to totalUsd.coerceAtLeast(0.0),
                    "paymentProvider" to paymentProvider.name,
                    "transactionRef" to transactionRef.take(110),
                    "customerName" to customerName.take(115),
                    "customerEmail" to customerEmail.take(190),
                    "customerAddress" to customerAddress.take(230),
                    "taxId" to taxId.take(60),
                    // Clients may only record PENDING invoices; PAID is set by a trusted backend.
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteInvoice(userId: String, invoiceId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/invoices/$invoiceId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun registerDevice(
        userId: String,
        name: String,
        platform: DevicePlatform,
        osInfo: String,
        originalSoftwareVerified: Boolean,
        securityScore: Int,
        ownerName: String = "Family Member",
        familyRole: String = "FAMILY",
        latitude: Double = 0.0,
        longitude: Double = 0.0
    ): Result<Unit> {
        val docId = "dev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/devices/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeRole = if (familyRole in listOf("ADMIN", "FAMILY", "CHILD")) familyRole else "FAMILY"
            db.document(path).set(
                mapOf(
                    "userId" to uid,
                    "name" to name.trim().ifBlank { "Family Device" }.take(95),
                    "platform" to platform.name,
                    "osInfo" to osInfo.trim().ifBlank { "System OS" }.take(115),
                    "originalSoftwareVerified" to originalSoftwareVerified,
                    "guard24hActive" to true,
                    "vpnActive" to false,
                    "remoteWipePending" to false,
                    "wiped" to false,
                    "securityScore" to securityScore.coerceIn(0, 100),
                    "ownerName" to ownerName.trim().ifBlank { "Family Member" }.take(75),
                    "familyRole" to safeRole,
                    "latitude" to latitude.coerceIn(-90.0, 90.0),
                    "longitude" to longitude.coerceIn(-180.0, 180.0),
                    "liveTrackEnabled" to true,
                    "remoteLockActive" to false,
                    "soundAlarmActive" to false,
                    "cameraStatus" to "IDLE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDevice(userId: String, deviceId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/devices/$deviceId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(deviceId.isNotBlank())
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDeviceFlags(
        userId: String,
        deviceId: String,
        guard24hActive: Boolean? = null,
        vpnActive: Boolean? = null,
        remoteWipePending: Boolean? = null,
        wiped: Boolean? = null,
        securityScore: Int? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        liveTrackEnabled: Boolean? = null,
        remoteLockActive: Boolean? = null,
        soundAlarmActive: Boolean? = null,
        cameraStatus: String? = null
    ): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/devices/$deviceId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(deviceId.isNotBlank())
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            guard24hActive?.let { updates["guard24hActive"] = it }
            vpnActive?.let { updates["vpnActive"] = it }
            remoteWipePending?.let { updates["remoteWipePending"] = it }
            wiped?.let { updates["wiped"] = it }
            securityScore?.let { updates["securityScore"] = it.coerceIn(0, 100) }
            latitude?.let { updates["latitude"] = it.coerceIn(-90.0, 90.0) }
            longitude?.let { updates["longitude"] = it.coerceIn(-180.0, 180.0) }
            liveTrackEnabled?.let { updates["liveTrackEnabled"] = it }
            remoteLockActive?.let { updates["remoteLockActive"] = it }
            soundAlarmActive?.let { updates["soundAlarmActive"] = it }
            cameraStatus?.let { updates["cameraStatus"] = it.take(36) }
            db.document(path).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun logThreatEvent(
        userId: String,
        title: String,
        category: ThreatCategory,
        severity: ThreatSeverity,
        source: String,
        actionStatus: ThreatActionStatus,
        deviceName: String
    ): Result<Unit> {
        val docId = "thr_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/threats/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).set(
                mapOf(
                    "userId" to uid,
                    "title" to title.ifBlank { "Threat Detected" }.take(150),
                    "category" to category.name,
                    "severity" to severity.name,
                    "source" to source.ifBlank { "Scanner" }.take(190),
                    "actionStatus" to actionStatus.name,
                    "deviceName" to deviceName.ifBlank { Build.MODEL }.take(95),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateThreatStatus(
        userId: String,
        threatId: String,
        actionStatus: ThreatActionStatus
    ): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/threats/$threatId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).update(
                mapOf(
                    "actionStatus" to actionStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteThreat(userId: String, threatId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/threats/$threatId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(threatId.isNotBlank())
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllThreats(userId: String, threatIds: List<String>): Result<Unit> {
        if (isGuestMode() || threatIds.isEmpty()) return Result.success(Unit)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            threatIds.filter { it.isNotBlank() }.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id ->
                    batch.delete(db.document("users/$userId/threats/$id"))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId/threats")
            Result.failure(e)
        }
    }

    suspend fun addOrSyncAccount(
        userId: String,
        label: String,
        providerType: AccountProviderType,
        twoFactorEnabled: Boolean,
        antiPhishingEnabled: Boolean
    ): Result<Unit> {
        val docId = "acc_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/accounts/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val status = if (twoFactorEnabled && antiPhishingEnabled) {
                AccountSyncStatus.SYNCED
            } else {
                AccountSyncStatus.ACTION_REQUIRED
            }
            db.document(path).set(
                mapOf(
                    "userId" to uid,
                    "label" to label.trim().ifBlank { "New Account" }.take(115),
                    "providerType" to providerType.name,
                    "twoFactorEnabled" to twoFactorEnabled,
                    "antiPhishingEnabled" to antiPhishingEnabled,
                    "syncStatus" to status.name,
                    "breachCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleAccountSecurity(
        userId: String,
        accountId: String,
        twoFactorEnabled: Boolean,
        antiPhishingEnabled: Boolean
    ): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/accounts/$accountId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val status = if (twoFactorEnabled && antiPhishingEnabled) {
                AccountSyncStatus.SYNCED
            } else {
                AccountSyncStatus.WARNING
            }
            db.document(path).update(
                mapOf(
                    "twoFactorEnabled" to twoFactorEnabled,
                    "antiPhishingEnabled" to antiPhishingEnabled,
                    "syncStatus" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordVaultFile(
        userId: String,
        originalName: String,
        encryptedFileName: String,
        sizeBytes: Long,
        sha256Checksum: String
    ): Result<String> {
        val docId = "vf_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        if (isGuestMode()) return Result.success(docId)
        val path = "users/$userId/vaultFiles/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).set(
                mapOf(
                    "userId" to uid,
                    "originalName" to originalName.ifBlank { "file.bin" }.take(190),
                    "encryptedFileName" to encryptedFileName.take(190),
                    "sizeBytes" to sizeBytes.coerceAtLeast(0L),
                    "sha256Checksum" to sha256Checksum.take(120),
                    "algorithm" to "AES-256-GCM",
                    "encrypted" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVaultFileRecord(userId: String, fileId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/vaultFiles/$fileId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllVaultRecords(userId: String, fileIds: List<String>): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            for (fid in fileIds) {
                db.collection("users").document(uid).collection("vaultFiles").document(fid).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId/vaultFiles")
            Result.failure(e)
        }
    }

    suspend fun logIntruderEvent(
        userId: String,
        authMethod: IntruderAuthMethod,
        attemptCount: Int,
        photoSavedToGallery: Boolean,
        emailDispatchedTo: String,
        flashAlarmTriggered: Boolean,
        disarmedWithEmergencyPin: Boolean
    ): Result<String> {
        val docId = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        if (isGuestMode()) return Result.success(docId)
        val path = "users/$userId/intruderLogs/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).set(
                mapOf(
                    "userId" to uid,
                    "authMethod" to authMethod.name,
                    "attemptCount" to attemptCount.coerceIn(1, 100),
                    "photoSavedToGallery" to photoSavedToGallery,
                    "emailDispatchedTo" to emailDispatchedTo.take(190),
                    "flashAlarmTriggered" to flashAlarmTriggered,
                    "disarmedWithEmergencyPin" to disarmedWithEmergencyPin,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markIntruderDisarmed(userId: String, logId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/intruderLogs/$logId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).update(
                mapOf(
                    "disarmedWithEmergencyPin" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteIntruderLog(userId: String, logId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/intruderLogs/$logId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(logId.isNotBlank())
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllIntruderLogs(userId: String, logIds: List<String>): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            for (logId in logIds.filter { it.isNotBlank() }) {
                db.collection("users").document(uid).collection("intruderLogs").document(logId).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId/intruderLogs")
            Result.failure(e)
        }
    }

    fun observeVaultCredentials(userId: String): Flow<List<VaultCredentialItem>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/vaultCredentials"
        emitAll(
            db.collection("users").document(uid).collection("vaultCredentials")
                .snapshots()
                .map { snap -> snap.toObjects(VaultCredentialItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveVaultCredentialToCloud(userId: String, credential: VaultCredentialItem): Result<Unit> {
        val docId = credential.id.ifBlank { "cred_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/vaultCredentials/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).set(
                mapOf(
                    "userId" to uid,
                    "serviceName" to credential.serviceName.take(110),
                    "username" to credential.username.take(110),
                    "encryptedPass" to credential.encryptedPass.take(250),
                    "strengthScore" to credential.strengthScore.coerceIn(0, 100),
                    "strengthLabel" to credential.strengthLabel.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVaultCredentialFromCloud(userId: String, credId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/vaultCredentials/$credId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeScannedFiles(userId: String): Flow<List<FileScanReport>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/scannedFiles"
        emitAll(
            db.collection("users").document(uid).collection("scannedFiles")
                .snapshots()
                .map { snap -> snap.toObjects(FileScanReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveScannedFileReport(userId: String, report: FileScanReport): Result<Unit> {
        val docId = "scan_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/scannedFiles/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "userId" to uid,
                "fileName" to report.fileName.ifBlank { "file.bin" }.take(190),
                "sizeBytes" to report.sizeBytes.coerceAtLeast(0L),
                "sha256" to report.sha256.take(120),
                "detectedThreat" to report.detectedThreat?.take(110),
                "category" to report.category?.take(50),
                "clean" to report.clean,
                "summary" to report.summary.take(250),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.document(path).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteScannedFileReport(userId: String, scanId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/scannedFiles/$scanId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(scanId.isNotBlank())
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllScannedFiles(userId: String, scanIds: List<String>): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            for (scanId in scanIds.filter { it.isNotBlank() }) {
                db.collection("users").document(uid).collection("scannedFiles").document(scanId).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId/scannedFiles")
            Result.failure(e)
        }
    }

    fun observeTvBroadcastConfig(): Flow<TvBroadcastConfig> = flow {
        if (isGuestMode()) {
            emit(TvBroadcastConfig())
            return@flow
        }
        val uid = requireUserId()
        val path = "broadcastConfig/cybersentry_tv"
        emitAll(
            db.document(path)
                .snapshots()
                .map { snap ->
                    snap.toObject(TvBroadcastConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: TvBroadcastConfig()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(TvBroadcastConfig())
                }
        )
    }

    suspend fun saveTvBroadcastConfig(
        canvaGraphicUrl: String,
        themeIndex: Int,
        featuredPromoTime: String,
        featuredPromoTitle: String
    ): Result<Unit> {
        val currentUser = Firebase.auth.currentUser
        val email = currentUser?.email?.trim().orEmpty()
        if (!email.equals(ADMIN_BROADCAST_EMAIL, ignoreCase = true) || currentUser?.isEmailVerified != true) {
            return Result.failure(SecurityException("Only authenticated Google admin ($ADMIN_BROADCAST_EMAIL) can update Canva broadcast branding."))
        }
        val cleanUrl = canvaGraphicUrl.trim().take(500)
        if (cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Canva graphic URL must start with https://"))
        }
        val path = "broadcastConfig/cybersentry_tv"
        return try {
            requireUserId()
            val payload = mapOf(
                "channelId" to "cybersentry_tv",
                "canvaGraphicUrl" to cleanUrl,
                "themeIndex" to themeIndex.coerceIn(0, 10),
                "featuredPromoTime" to featuredPromoTime.trim().ifBlank { "16:00 • 4:00 PM" }.take(40),
                "featuredPromoTitle" to featuredPromoTitle.trim().ifBlank { "How Fix Your Screen" }.take(160),
                "updatedByEmail" to ADMIN_BROADCAST_EMAIL,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(path).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeTvStudioItems(): Flow<List<TvStudioBroadcastItem>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        requireUserId()
        emitAll(
            db.collection("broadcastStudioItems")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TvStudioBroadcastItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<TvStudioBroadcastItem> { it.orderIndex }.thenBy { it.createdAt?.seconds ?: 0L })
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        )
    }

    suspend fun addTvStudioItem(
        title: String,
        subtitle: String,
        itemType: TvStudioItemType,
        mediaFormat: TvStudioMediaFormat,
        mediaUrl: String,
        category: String,
        airTime: String,
        durationSeconds: Int,
        orderIndex: Int
    ): Result<Unit> {
        val currentUser = Firebase.auth.currentUser
        val email = currentUser?.email?.trim().orEmpty()
        if (!email.equals(ADMIN_BROADCAST_EMAIL, ignoreCase = true) || currentUser?.isEmailVerified != true) {
            return Result.failure(SecurityException("Only authenticated Google admin ($ADMIN_BROADCAST_EMAIL) can add broadcast studio materials."))
        }
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Title cannot be empty"))
        }
        val cleanUrl = mediaUrl.trim().take(600)
        if (cleanUrl.length < 8 || !cleanUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Media URL must start with https://"))
        }
        val safeCategory = if (category in listOf("ALL", "CYBER_NETWORK", "FIX_HARDWARE", "VPN_PRIVACY", "SOC_LIVE")) {
            category
        } else {
            "ALL"
        }
        val docId = "studio_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "broadcastStudioItems/$docId"
        return try {
            requireUserId()
            val payload = mapOf(
                "title" to cleanTitle,
                "subtitle" to subtitle.trim().take(220),
                "itemType" to itemType.name,
                "mediaFormat" to mediaFormat.name,
                "mediaUrl" to cleanUrl,
                "category" to safeCategory,
                "airTime" to airTime.trim().ifBlank { "AUTO" }.take(20),
                "durationSeconds" to durationSeconds.coerceIn(3, 7200),
                "enabled" to true,
                "orderIndex" to orderIndex.coerceIn(0, 999),
                "createdByEmail" to ADMIN_BROADCAST_EMAIL,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(path).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTvStudioItem(itemId: String, enabled: Boolean): Result<Unit> {
        val currentUser = Firebase.auth.currentUser
        val email = currentUser?.email?.trim().orEmpty()
        if (!email.equals(ADMIN_BROADCAST_EMAIL, ignoreCase = true) || currentUser?.isEmailVerified != true) {
            return Result.failure(SecurityException("Admin only"))
        }
        val path = "broadcastStudioItems/$itemId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "enabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTvStudioItem(
        itemId: String,
        title: String,
        subtitle: String,
        itemType: TvStudioItemType,
        mediaFormat: TvStudioMediaFormat,
        mediaUrl: String,
        category: String,
        airTime: String,
        durationSeconds: Int,
        enabled: Boolean,
        orderIndex: Int
    ): Result<Unit> {
        val currentUser = Firebase.auth.currentUser
        val email = currentUser?.email?.trim().orEmpty()
        if (!email.equals(ADMIN_BROADCAST_EMAIL, ignoreCase = true) || currentUser?.isEmailVerified != true) {
            return Result.failure(SecurityException("Only authenticated Google admin ($ADMIN_BROADCAST_EMAIL) can edit broadcast studio materials."))
        }
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Title cannot be empty"))
        }
        val cleanUrl = mediaUrl.trim().take(600)
        if (cleanUrl.length < 8 || !cleanUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Media URL must start with https://"))
        }
        val safeCategory = if (category in listOf("ALL", "CYBER_NETWORK", "FIX_HARDWARE", "VPN_PRIVACY", "SOC_LIVE")) {
            category
        } else {
            "ALL"
        }
        val path = "broadcastStudioItems/$itemId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "title" to cleanTitle,
                    "subtitle" to subtitle.trim().take(220),
                    "itemType" to itemType.name,
                    "mediaFormat" to mediaFormat.name,
                    "mediaUrl" to cleanUrl,
                    "category" to safeCategory,
                    "airTime" to airTime.trim().ifBlank { "AUTO" }.take(20),
                    "durationSeconds" to durationSeconds.coerceIn(3, 7200),
                    "enabled" to enabled,
                    "orderIndex" to orderIndex.coerceIn(0, 999),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun swapTvStudioItemsOrder(
        firstItemId: String,
        firstNewOrder: Int,
        secondItemId: String,
        secondNewOrder: Int
    ): Result<Unit> {
        val currentUser = Firebase.auth.currentUser
        val email = currentUser?.email?.trim().orEmpty()
        if (!email.equals(ADMIN_BROADCAST_EMAIL, ignoreCase = true) || currentUser?.isEmailVerified != true) {
            return Result.failure(SecurityException("Admin only"))
        }
        val path = "broadcastStudioItems/$firstItemId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("broadcastStudioItems").document(firstItemId),
                mapOf(
                    "orderIndex" to firstNewOrder.coerceIn(0, 999),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("broadcastStudioItems").document(secondItemId),
                mapOf(
                    "orderIndex" to secondNewOrder.coerceIn(0, 999),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTvStudioItem(itemId: String): Result<Unit> {
        val currentUser = Firebase.auth.currentUser
        val email = currentUser?.email?.trim().orEmpty()
        if (!email.equals(ADMIN_BROADCAST_EMAIL, ignoreCase = true) || currentUser?.isEmailVerified != true) {
            return Result.failure(SecurityException("Admin only"))
        }
        val path = "broadcastStudioItems/$itemId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observePublicCheckoutConfig(): Flow<PublicCheckoutConfig> = flow {
        if (isGuestMode()) {
            emit(PublicCheckoutConfig())
            return@flow
        }
        val uid = requireUserId()
        val path = "checkoutConfig/primary"
        emitAll(
            db.document(path)
                .snapshots()
                .map { snap ->
                    snap.toObject(PublicCheckoutConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: PublicCheckoutConfig()
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeAdminPayoutConfig(): Flow<AdminPayoutConfig> = flow {
        val currentUser = Firebase.auth.currentUser
        val email = currentUser?.email?.trim().orEmpty()
        if (currentUser == null || !email.equals(ADMIN_BROADCAST_EMAIL, ignoreCase = true) || !currentUser.isEmailVerified) {
            emit(AdminPayoutConfig())
            return@flow
        }
        val uid = currentUser.uid
        val path = "adminPayoutConfig/primary"
        emitAll(
            db.document(path)
                .snapshots()
                .map { snap ->
                    snap.toObject(AdminPayoutConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AdminPayoutConfig()
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun saveAdminPayoutConfig(
        paypalPayoutEmail: String,
        paypalSynced: Boolean,
        googlePayMerchantId: String,
        googlePaySynced: Boolean,
        bankAccountHolder: String,
        bankName: String,
        bankAccountMasked: String,
        payoutCardLabel: String,
        autoRouteAllSubscriptionsToPayPal: Boolean
    ): Result<Unit> {
        val currentUser = Firebase.auth.currentUser
        val email = currentUser?.email?.trim().orEmpty()
        if (currentUser == null || !email.equals(ADMIN_BROADCAST_EMAIL, ignoreCase = true) || !currentUser.isEmailVerified) {
            return Result.failure(SecurityException("Only authenticated Google admin ($ADMIN_BROADCAST_EMAIL) can edit payout settings."))
        }
        val safePayPal = paypalPayoutEmail.trim().ifBlank { CYBERSENTRY_SUPPORT_EMAIL }.take(160)
        val privatePath = "adminPayoutConfig/primary"
        val publicPath = "checkoutConfig/primary"
        return try {
            requireUserId()
            val privatePayload = mapOf(
                "adminEmail" to ADMIN_BROADCAST_EMAIL,
                "paypalPayoutEmail" to safePayPal,
                "paypalSynced" to paypalSynced,
                "googlePayMerchantId" to googlePayMerchantId.trim().take(120),
                "googlePaySynced" to googlePaySynced,
                "bankAccountHolder" to bankAccountHolder.trim().take(120),
                "bankName" to bankName.trim().take(100),
                "bankAccountMasked" to bankAccountMasked.trim().take(40),
                "payoutCardLabel" to payoutCardLabel.trim().take(60),
                "autoRouteAllSubscriptionsToPayPal" to autoRouteAllSubscriptionsToPayPal,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val publicPayload = mapOf(
                "merchantDisplayName" to "SyncPower Dev&IT Solutions",
                "paypalMerchantEmail" to safePayPal,
                "payoutRoutingEnabled" to autoRouteAllSubscriptionsToPayPal,
                "updatedByEmail" to ADMIN_BROADCAST_EMAIL,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(privatePath).set(privatePayload).await()
            db.document(publicPath).set(publicPayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, privatePath)
            Result.failure(e)
        }
    }

    fun observeEmailLogs(userId: String): Flow<List<EmailAuditLog>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/emailLogs"
        emitAll(
            db.collection("users").document(uid).collection("emailLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(EmailAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun logEmailAudit(
        userId: String,
        senderEmail: String,
        recipientEmail: String,
        templateType: String,
        language: String,
        subject: String,
        status: String,
        transport: String,
        messageId: String,
        errorMessage: String,
        retryCount: Int
    ): Result<String> {
        val logId = "eml_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        if (isGuestMode()) return Result.success(logId)
        val path = "users/$userId/emailLogs/$logId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("emailLogs").document(logId).set(
                mapOf(
                    "userId" to uid,
                    "senderEmail" to senderEmail.trim().take(180),
                    "recipientEmail" to recipientEmail.trim().take(180),
                    "templateType" to templateType.trim().take(48),
                    "language" to language.trim().take(12),
                    "subject" to subject.trim().take(200),
                    "status" to status.trim().take(32),
                    "transport" to transport.trim().take(36),
                    "messageId" to messageId.trim().take(120),
                    "errorMessage" to errorMessage.trim().take(240),
                    "retryCount" to retryCount.coerceIn(0, 10),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(logId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeSubAccounts(userId: String): Flow<List<SubAccountMember>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/subAccounts"
        emitAll(
            db.collection("users").document(uid).collection("subAccounts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SubAccountMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveSubAccount(userId: String, member: SubAccountMember): Result<String> {
        val docId = member.id.ifBlank { "sub_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
        if (isGuestMode()) return Result.success(docId)
        val path = "users/$userId/subAccounts/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).set(
                mapOf(
                    "mainAccountId" to uid,
                    "mainOwnerName" to member.mainOwnerName.trim().take(120),
                    "mainOwnerEmail" to member.mainOwnerEmail.trim().take(190),
                    "fullName" to member.fullName.trim().take(120),
                    "email" to member.email.trim().lowercase().take(190),
                    "role" to member.role.trim().ifBlank { "MEMBER" }.take(32),
                    "status" to member.status.trim().ifBlank { "ACTIVE" }.take(24),
                    "passwordSalt" to member.passwordSalt.take(96),
                    "passwordHash" to member.passwordHash.take(128),
                    "linkedDeviceId" to member.linkedDeviceId.trim().take(120),
                    "linkedDeviceName" to member.linkedDeviceName.trim().take(120),
                    "lastActiveLabel" to member.lastActiveLabel.trim().take(64),
                    "emailDeliveryStatus" to member.emailDeliveryStatus.trim().ifBlank { "NOT_SENT" }.take(32),
                    "inboxEmailAlertsEnabled" to member.inboxEmailAlertsEnabled,
                    "deviceLimit" to 1,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSubAccountFields(
        userId: String,
        subId: String,
        status: String? = null,
        passwordSalt: String? = null,
        passwordHash: String? = null,
        linkedDeviceId: String? = null,
        linkedDeviceName: String? = null,
        lastActiveLabel: String? = null,
        emailDeliveryStatus: String? = null,
        inboxEmailAlertsEnabled: Boolean? = null
    ): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/subAccounts/$subId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            status?.let { updates["status"] = it.trim().take(24) }
            passwordSalt?.let { updates["passwordSalt"] = it.take(96) }
            passwordHash?.let { updates["passwordHash"] = it.take(128) }
            linkedDeviceId?.let { updates["linkedDeviceId"] = it.trim().take(120) }
            linkedDeviceName?.let { updates["linkedDeviceName"] = it.trim().take(120) }
            lastActiveLabel?.let { updates["lastActiveLabel"] = it.trim().take(64) }
            emailDeliveryStatus?.let { updates["emailDeliveryStatus"] = it.trim().take(32) }
            inboxEmailAlertsEnabled?.let { updates["inboxEmailAlertsEnabled"] = it }
            db.document(path).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSubAccount(userId: String, subId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/subAccounts/$subId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeMemberMessages(userId: String): Flow<List<SubAccountMessage>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/memberMessages"
        emitAll(
            db.collection("users").document(uid).collection("memberMessages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SubAccountMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun sendMemberMessage(userId: String, msg: SubAccountMessage): Result<String> {
        val docId = msg.id.ifBlank { "mmsg_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
        if (isGuestMode()) return Result.success(docId)
        val path = "users/$userId/memberMessages/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).set(
                mapOf(
                    "mainAccountId" to uid,
                    "subAccountId" to msg.subAccountId.trim().take(80),
                    "subAccountName" to msg.subAccountName.trim().take(120),
                    "subAccountEmail" to msg.subAccountEmail.trim().lowercase().take(190),
                    "fromAdmin" to msg.fromAdmin,
                    "senderName" to msg.senderName.trim().take(120),
                    "senderEmail" to msg.senderEmail.trim().lowercase().take(190),
                    "subject" to msg.subject.trim().take(180),
                    "body" to msg.body.trim().take(2000),
                    "status" to msg.status.trim().ifBlank { "OPEN" }.take(24),
                    "unreadByAdmin" to msg.unreadByAdmin,
                    "unreadByMember" to msg.unreadByMember,
                    "timestampLabel" to msg.timestampLabel.trim().take(48),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMemberMessageStatus(
        userId: String,
        msgId: String,
        status: String,
        unreadByAdmin: Boolean,
        unreadByMember: Boolean
    ): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/memberMessages/$msgId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).update(
                mapOf(
                    "status" to status.trim().take(24),
                    "unreadByAdmin" to unreadByAdmin,
                    "unreadByMember" to unreadByMember,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeParentalPolicies(userId: String): Flow<List<ParentalControlPolicy>> = flow {
        if (isGuestMode()) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/parentalPolicies"
        emitAll(
            db.collection("users").document(uid).collection("parentalPolicies")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ParentalControlPolicy::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createParentalPolicy(userId: String, policy: ParentalControlPolicy): Result<String> {
        val docId = policy.id.ifBlank { "parent_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
        if (isGuestMode()) return Result.success(docId)
        val path = "users/$userId/parentalPolicies/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeFilter = policy.webFilterLevel.uppercase().takeIf { it in listOf("STRICT", "MODERATE", "OFF") } ?: "STRICT"
            db.document(path).set(
                mapOf(
                    "userId" to uid,
                    "childName" to policy.childName.trim().ifBlank { "Family Member" }.take(80),
                    "deviceName" to policy.deviceName.trim().ifBlank { "Child Device" }.take(100),
                    "dailyLimitMinutes" to policy.dailyLimitMinutes.coerceIn(15L, 720L),
                    "usedMinutesToday" to policy.usedMinutesToday.coerceIn(0L, 1440L),
                    "bedtimeEnabled" to policy.bedtimeEnabled,
                    "bedtimeStart" to policy.bedtimeStart.trim().ifBlank { "21:30" }.take(10),
                    "bedtimeEnd" to policy.bedtimeEnd.trim().ifBlank { "07:00" }.take(10),
                    "webFilterLevel" to safeFilter,
                    "blockedCategories" to policy.blockedCategories.trim().take(240),
                    "devicePaused" to policy.devicePaused,
                    "locationTrackingEnabled" to policy.locationTrackingEnabled,
                    "safeZoneName" to policy.safeZoneName.trim().ifBlank { "Home / School" }.take(100),
                    "safeZoneRadiusMeters" to policy.safeZoneRadiusMeters.coerceIn(50L, 25000L),
                    "lastLatitude" to policy.lastLatitude.coerceIn(-90.0, 90.0),
                    "lastLongitude" to policy.lastLongitude.coerceIn(-180.0, 180.0),
                    "lastLocationLabel" to policy.lastLocationLabel.trim().take(140),
                    "lastActivitySummary" to policy.lastActivitySummary.trim().take(240),
                    "batteryPercent" to policy.batteryPercent.coerceIn(0L, 100L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateParentalPolicy(userId: String, policyId: String, fields: Map<String, Any>): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/parentalPolicies/$policyId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.document(path).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteParentalPolicy(userId: String, policyId: String): Result<Unit> {
        if (isGuestMode()) return Result.success(Unit)
        val path = "users/$userId/parentalPolicies/$policyId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        const val ADMIN_BROADCAST_EMAIL = "skolawa8@gmail.com"
    }
}
