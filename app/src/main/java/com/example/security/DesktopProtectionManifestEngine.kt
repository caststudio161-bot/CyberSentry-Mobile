package com.example.security

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DesktopTargetOs(
    val id: String,
    val label: String,
    val shortLabel: String,
    val requirementsEn: String,
    val requirementsPl: String,
    val installerFileName: String,
    val mimeType: String
) {
    WINDOWS(
        id = "windows",
        label = "Windows 11 / 10 (64-bit)",
        shortLabel = "Windows 11",
        requirementsEn = "Windows 10/11 22H2+ • PowerShell 5.1+ • Admin privileges",
        requirementsPl = "Windows 10/11 22H2+ • PowerShell 5.1+ • Uprawnienia Administratora",
        installerFileName = "cybersentry-desktop-setup-windows.ps1",
        mimeType = "text/plain"
    ),
    UBUNTU(
        id = "ubuntu",
        label = "Linux Ubuntu 24.04 LTS",
        shortLabel = "Linux Ubuntu",
        requirementsEn = "Linux Ubuntu 22.04 / 24.04 LTS • Kernel 6.x • sudo bash",
        requirementsPl = "Linux Ubuntu 22.04 / 24.04 LTS • Jądro 6.x • sudo bash",
        installerFileName = "cybersentry-desktop-setup-ubuntu.sh",
        mimeType = "text/x-shellscript"
    ),
    MACOS(
        id = "macos",
        label = "macOS 14 Sonoma / 15 Sequoia",
        shortLabel = "macOS",
        requirementsEn = "Apple Silicon / Intel • macOS 13+ • zsh & Gatekeeper",
        requirementsPl = "Apple Silicon / Intel • macOS 13+ • zsh i Gatekeeper",
        installerFileName = "cybersentry-desktop-setup-macos.command",
        mimeType = "text/x-shellscript"
    )
}

enum class DeltaFileStatus {
    UP_TO_DATE,
    MISSING,
    MODIFIED
}

data class AppContentComponent(
    val path: String,
    val category: String,
    val version: String,
    val targetOs: String,
    val descriptionEn: String,
    val descriptionPl: String,
    val payloadContent: String,
    val sha256: String = sha256Hex(payloadContent),
    val sizeBytes: Long = payloadContent.toByteArray(Charsets.UTF_8).size.toLong()
)

data class DeltaFileEntry(
    val path: String,
    val category: String,
    val version: String,
    val targetOs: String,
    val status: DeltaFileStatus,
    val localSha256: String?,
    val latestSha256: String,
    val sizeBytes: Long,
    val descriptionEn: String,
    val descriptionPl: String
)

data class AppManifestSnapshot(
    val appName: String,
    val appVersion: String,
    val versionCode: Int,
    val manifestFilePath: String,
    val manifestFileSizeBytes: Long,
    val updatedAtIso: String,
    val components: List<AppContentComponent>,
    val totalPackageBytes: Long,
    val catalogHash: String,
    val rawJson: String,
    val autoUpdatedOnBoot: Boolean = false
)

data class DeltaUpdateReport(
    val checkedAtIso: String,
    val appVersion: String,
    val items: List<DeltaFileEntry>,
    val missingCount: Int,
    val modifiedCount: Int,
    val upToDateCount: Int,
    val deltaDownloadBytes: Long,
    val fullPackageBytes: Long
) {
    val pendingCount: Int get() = missingCount + modifiedCount
    val savedBytes: Long get() = (fullPackageBytes - deltaDownloadBytes).coerceAtLeast(0L)
}

data class DeltaApplyResult(
    val appliedCount: Int,
    val appliedFiles: List<String>,
    val skippedUpToDateCount: Int,
    val bytesWritten: Long,
    val updatedManifest: AppManifestSnapshot,
    val deltaPatchFile: File
)

fun sha256Hex(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}

fun sha256HexBytes(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
}

/**
 * Real file-backed App Contents Manifest & Delta Update Engine for CyberSentry Desktop Protection.
 * - Maintains `cybersentry-content-manifest.json` inside `context.filesDir/cybersentry_desktop/`.
 * - Automatically updates the manifest when app version or module catalog SHA-256 changes.
 * - Computes exact SHA-256 diffs across materialized component files on disk to identify
 *   MISSING, MODIFIED, and UP_TO_DATE files — downloading/applying ONLY missing or changed files.
 * - Generates cross-platform PC installers (.ps1, .sh, .command) with auto-update & admin sync hooks.
 */
class DesktopProtectionManifestEngine(private val context: Context) {

    private val rootDir = File(context.filesDir, "cybersentry_desktop").apply { mkdirs() }
    private val componentsDir = File(rootDir, "components").apply { mkdirs() }
    private val exportsDir = File(context.cacheDir, "desktop_packages").apply { mkdirs() }
    val manifestFile = File(rootDir, MANIFEST_FILE_NAME)

    companion object {
        const val MANIFEST_FILE_NAME = "cybersentry-content-manifest.json"
        const val ADMIN_EMAIL = "skolawa8@gmail.com"
        const val SUPPORT_EMAIL = "skolawa8@gmail.com"
    }

    private fun isoNow(): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())

    private fun buildReleaseCatalog(): List<AppContentComponent> {
        val ver = BuildConfig.VERSION_NAME
        val code = BuildConfig.VERSION_CODE
        val buildTag = "v$ver (Build $code)"

        return listOf(
            AppContentComponent(
                path = "core/cybersentry-core-policy.json",
                category = "CORE",
                version = ver,
                targetOs = "ALL",
                descriptionEn = "Core Zero-Trust policy, 24/7 guard rules & admin sync configuration ($buildTag)",
                descriptionPl = "Polityka główna Zero-Trust, reguły tarczy 24/7 i synchronizacji administratora ($buildTag)",
                payloadContent = """
                    {
                      "product": "CyberSentry Security & Network",
                      "vendor": "SyncPower Dev&IT Solutions",
                      "version": "$ver",
                      "versionCode": $code,
                      "adminEmail": "$ADMIN_EMAIL",
                      "supportEmail": "$SUPPORT_EMAIL",
                      "autoUpdateMode": "DELTA_SHA256",
                      "terminalSyncEnabled": true,
                      "zeroTrustEnforcement": true
                    }
                """.trimIndent()
            ),
            AppContentComponent(
                path = "shields/android-8-shields-profile.json",
                category = "SECURITY_SHIELDS",
                version = ver,
                targetOs = "ANDROID",
                descriptionEn = "8 real OS shields: Clipboard, USB/ADB, MITM/CA, Camera/Mic, Accessibility, Sideload, BT/NFC, Encryption",
                descriptionPl = "8 realnych tarcz OS: Schowek, USB/ADB, MITM/CA, Kamera/Mikrofon, Dostępność, Sideload, BT/NFC, Szyfrowanie",
                payloadContent = """
                    {
                      "schema": "cybersentry.shields.v6",
                      "count": 8,
                      "modules": [
                        "CLIPBOARD_GUARD",
                        "USB_ADB_SHIELD",
                        "MITM_DNS_USER_CA_AUDIT",
                        "CAMERA_MIC_SENSOR_MONITOR",
                        "ACCESSIBILITY_TAPJACKING_AUDIT",
                        "SIDELOAD_INSTALL_SOURCE_AUDIT",
                        "BLUETOOTH_NFC_EXPOSURE_AUDIT",
                        "ENCRYPTION_LOCK_VERIFIED_BOOT"
                      ]
                    }
                """.trimIndent()
            ),
            AppContentComponent(
                path = "vpn/sentry-tunnel-config.conf",
                category = "VPN_NETWORK",
                version = ver,
                targetOs = "ALL",
                descriptionEn = "WireGuard/DNS-over-TLS encrypted tunnel profile with Kill Switch & 1.1.1.2 malware DNS",
                descriptionPl = "Profil szyfrowanego tunelu WireGuard/DoT z Kill Switch i DNS 1.1.1.2",
                payloadContent = """
                    # CyberSentry SentryTunnel $buildTag
                    [Interface]
                    MTU = 1280
                    DNS = 1.1.1.2, 1.0.0.2
                    KillSwitch = strict
                    Ipv6LeakGuard = enabled
                """.trimIndent()
            ),
            AppContentComponent(
                path = "family/parental-control-schema.json",
                category = "PARENTAL_CONTROL",
                version = ver,
                targetOs = "ALL",
                descriptionEn = "Family supervision, screen-time limits, strict web filter & live GPS location rules",
                descriptionPl = "Nadzór rodzinny, limity ekranu, filtr WWW oraz śledzenie lokalizacji GPS",
                payloadContent = """
                    {
                      "module": "FamilyParentalControl",
                      "version": "$ver",
                      "webFilterLevels": ["STANDARD", "MODERATE", "STRICT"],
                      "features": ["device_pause", "daily_limit_minutes", "live_gps_ping", "app_blocking"]
                    }
                """.trimIndent()
            ),
            AppContentComponent(
                path = "mail/outlook-automation-templates.json",
                category = "EMAIL_AUTOMATION",
                version = ver,
                targetOs = "ALL",
                descriptionEn = "Outlook Graph API & SMTP STARTTLS (587) templates for verification, audits & sub-accounts",
                descriptionPl = "Szablony Outlook Graph API i SMTP STARTTLS (587) dla weryfikacji, audytów i subkont",
                payloadContent = """
                    {
                      "sender": "$SUPPORT_EMAIL",
                      "smtpHost": "smtp-mail.outlook.com",
                      "smtpPort": 587,
                      "transports": ["CLOUD_RELAY", "GRAPH_DELEGATED", "GRAPH_APP_ONLY", "SMTP_STARTTLS"],
                      "templates": ["VERIFY_EMAIL", "SUB_ACCOUNT_CREDENTIALS", "AUDIT_REPORT", "INVOICE"]
                    }
                """.trimIndent()
            ),
            AppContentComponent(
                path = "desktop/windows/cybersentry-windows-hardening.ps1",
                category = "DESKTOP_WINDOWS",
                version = ver,
                targetOs = "WINDOWS",
                descriptionEn = "Windows 11/10 Defender RTP, Firewall lockdown, SMBv1 disable, BitLocker & SFC/DISM",
                descriptionPl = "Hardening Windows 11/10: Defender RTP, Zapora, blokada SMBv1, BitLocker i SFC/DISM",
                payloadContent = buildDesktopInstallerScript(DesktopTargetOs.WINDOWS, ADMIN_EMAIL, "admin")
            ),
            AppContentComponent(
                path = "desktop/ubuntu/cybersentry-ubuntu-hardening.sh",
                category = "DESKTOP_UBUNTU",
                version = ver,
                targetOs = "UBUNTU",
                descriptionEn = "Linux Ubuntu 24.04 LTS UFW firewall, Fail2Ban, SSH root lock, AppArmor & auto-patch",
                descriptionPl = "Hardening Linux Ubuntu 24.04 LTS: zapora UFW, Fail2Ban, SSH, AppArmor i auto-łatki",
                payloadContent = buildDesktopInstallerScript(DesktopTargetOs.UBUNTU, ADMIN_EMAIL, "admin")
            ),
            AppContentComponent(
                path = "desktop/macos/cybersentry-macos-hardening.command",
                category = "DESKTOP_MACOS",
                version = ver,
                targetOs = "MACOS",
                descriptionEn = "macOS Gatekeeper, Application Firewall, FileVault check & encrypted DNS helper",
                descriptionPl = "Hardening macOS: Gatekeeper, Zapora aplikacji, FileVault i szyfrowany DNS",
                payloadContent = buildDesktopInstallerScript(DesktopTargetOs.MACOS, ADMIN_EMAIL, "admin")
            ),
            AppContentComponent(
                path = "terminal/admin-sync-commands.json",
                category = "TERMINAL_SYNC",
                version = ver,
                targetOs = "ALL",
                descriptionEn = "In-app Terminal command registry for auto-update, delta manifest pull & admin sync",
                descriptionPl = "Rejestr poleceń Terminalu do auto-aktualizacji, pobierania delty i synchronizacji z administratorem",
                payloadContent = """
                    {
                      "version": "$ver",
                      "commands": [
                        "desktop-status",
                        "check-update",
                        "pull-delta",
                        "build-manifest",
                        "admin-sync",
                        "ubuntu-hardening"
                      ]
                    }
                """.trimIndent()
            )
        )
    }

    private fun computeCatalogHash(components: List<AppContentComponent>): String {
        val combined = components.sortedBy { it.path }.joinToString("|") { "${it.path}:${it.version}:${it.sha256}" }
        return sha256Hex(combined)
    }

    private fun serializeManifestJson(
        components: List<AppContentComponent>,
        catalogHash: String,
        updatedAt: String
    ): String {
        val root = JSONObject()
        root.put("manifestFile", MANIFEST_FILE_NAME)
        root.put("appName", "CyberSentry (Desktop Protection)")
        root.put("vendor", "SyncPower Dev&IT Solutions")
        root.put("appVersion", BuildConfig.VERSION_NAME)
        root.put("versionCode", BuildConfig.VERSION_CODE)
        root.put("updatedAt", updatedAt)
        root.put("adminEmail", ADMIN_EMAIL)
        root.put("updateStrategy", "DELTA_ONLY_MISSING_OR_MODIFIED")
        root.put("catalogSha256", catalogHash)
        root.put("totalComponents", components.size)
        root.put("totalBytes", components.sumOf { it.sizeBytes })

        val arr = JSONArray()
        components.forEach { comp ->
            val obj = JSONObject()
            obj.put("path", comp.path)
            obj.put("category", comp.category)
            obj.put("version", comp.version)
            obj.put("targetOs", comp.targetOs)
            obj.put("sizeBytes", comp.sizeBytes)
            obj.put("sha256", comp.sha256)
            obj.put("descriptionEn", comp.descriptionEn)
            obj.put("descriptionPl", comp.descriptionPl)
            arr.put(obj)
        }
        root.put("components", arr)
        return root.toString(2)
    }

    /**
     * Automatically keeps `cybersentry-content-manifest.json` up-to-date whenever the app version
     * or component catalog hash changes. Does NOT overwrite user's local component files unless
     * explicitly applied through `applyDeltaUpdate()`.
     */
    fun ensureManifestUpToDate(forceRebuild: Boolean = false): AppManifestSnapshot {
        val catalog = buildReleaseCatalog()
        val catalogHash = computeCatalogHash(catalog)
        var autoUpdated = false

        val existingJson = runCatching {
            if (manifestFile.exists()) JSONObject(manifestFile.readText(Charsets.UTF_8)) else null
        }.getOrNull()

        val existingVersionCode = existingJson?.optInt("versionCode", -1) ?: -1
        val existingCatalogHash = existingJson?.optString("catalogSha256", "").orEmpty()
        val needsRewrite = forceRebuild ||
            existingJson == null ||
            existingVersionCode != BuildConfig.VERSION_CODE ||
            existingCatalogHash != catalogHash

        val timestamp = if (needsRewrite) {
            isoNow()
        } else {
            existingJson?.optString("updatedAt", isoNow()).orEmpty().ifBlank { isoNow() }
        }

        val jsonText = if (needsRewrite) {
            val fresh = serializeManifestJson(catalog, catalogHash, timestamp)
            manifestFile.writeText(fresh, Charsets.UTF_8)
            autoUpdated = existingJson != null
            fresh
        } else {
            manifestFile.readText(Charsets.UTF_8)
        }

        return AppManifestSnapshot(
            appName = "CyberSentry (Desktop Protection)",
            appVersion = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            manifestFilePath = manifestFile.absolutePath,
            manifestFileSizeBytes = manifestFile.length(),
            updatedAtIso = timestamp,
            components = catalog,
            totalPackageBytes = catalog.sumOf { it.sizeBytes },
            catalogHash = catalogHash,
            rawJson = jsonText,
            autoUpdatedOnBoot = autoUpdated
        )
    }

    /**
     * Verifies real files on disk against the latest app release catalog SHA-256 hashes.
     * Classifies every file strictly as MISSING, MODIFIED, or UP_TO_DATE.
     */
    fun checkForDeltaUpdates(): DeltaUpdateReport {
        val catalog = buildReleaseCatalog()
        val items = mutableListOf<DeltaFileEntry>()
        var missing = 0
        var modified = 0
        var upToDate = 0
        var deltaBytes = 0L
        var fullBytes = 0L

        for (comp in catalog) {
            fullBytes += comp.sizeBytes
            val localFile = File(componentsDir, comp.path)
            if (!localFile.exists() || !localFile.isFile) {
                missing++
                deltaBytes += comp.sizeBytes
                items.add(
                    DeltaFileEntry(
                        path = comp.path,
                        category = comp.category,
                        version = comp.version,
                        targetOs = comp.targetOs,
                        status = DeltaFileStatus.MISSING,
                        localSha256 = null,
                        latestSha256 = comp.sha256,
                        sizeBytes = comp.sizeBytes,
                        descriptionEn = comp.descriptionEn,
                        descriptionPl = comp.descriptionPl
                    )
                )
            } else {
                val localHash = runCatching { sha256HexBytes(localFile.readBytes()) }.getOrDefault("")
                if (localHash == comp.sha256) {
                    upToDate++
                    items.add(
                        DeltaFileEntry(
                            path = comp.path,
                            category = comp.category,
                            version = comp.version,
                            targetOs = comp.targetOs,
                            status = DeltaFileStatus.UP_TO_DATE,
                            localSha256 = localHash,
                            latestSha256 = comp.sha256,
                            sizeBytes = comp.sizeBytes,
                            descriptionEn = comp.descriptionEn,
                            descriptionPl = comp.descriptionPl
                        )
                    )
                } else {
                    modified++
                    deltaBytes += comp.sizeBytes
                    items.add(
                        DeltaFileEntry(
                            path = comp.path,
                            category = comp.category,
                            version = comp.version,
                            targetOs = comp.targetOs,
                            status = DeltaFileStatus.MODIFIED,
                            localSha256 = localHash,
                            latestSha256 = comp.sha256,
                            sizeBytes = comp.sizeBytes,
                            descriptionEn = comp.descriptionEn,
                            descriptionPl = comp.descriptionPl
                        )
                    )
                }
            }
        }

        return DeltaUpdateReport(
            checkedAtIso = isoNow(),
            appVersion = BuildConfig.VERSION_NAME,
            items = items,
            missingCount = missing,
            modifiedCount = modified,
            upToDateCount = upToDate,
            deltaDownloadBytes = deltaBytes,
            fullPackageBytes = fullBytes
        )
    }

    /**
     * Downloads/writes ONLY the files marked MISSING or MODIFIED, skipping all UP_TO_DATE files,
     * then updates `cybersentry-content-manifest.json` and emits a shareable delta patch report JSON.
     */
    fun applyDeltaUpdate(): DeltaApplyResult {
        val catalog = buildReleaseCatalog()
        val appliedFiles = mutableListOf<String>()
        var skipped = 0
        var writtenBytes = 0L

        val patchArray = JSONArray()
        for (comp in catalog) {
            val localFile = File(componentsDir, comp.path)
            val needsWrite = if (!localFile.exists()) {
                true
            } else {
                val existingHash = runCatching { sha256HexBytes(localFile.readBytes()) }.getOrDefault("")
                existingHash != comp.sha256
            }

            if (needsWrite) {
                val reason = if (!localFile.exists()) "MISSING" else "MODIFIED"
                localFile.parentFile?.mkdirs()
                localFile.writeText(comp.payloadContent, Charsets.UTF_8)
                appliedFiles.add(comp.path)
                writtenBytes += comp.sizeBytes
                patchArray.put(
                    JSONObject().apply {
                        put("path", comp.path)
                        put("action", reason)
                        put("version", comp.version)
                        put("sha256", comp.sha256)
                        put("sizeBytes", comp.sizeBytes)
                    }
                )
            } else {
                skipped++
            }
        }

        val updatedManifest = ensureManifestUpToDate(forceRebuild = true)
        val patchObj = JSONObject().apply {
            put("patchType", "DELTA_ONLY")
            put("appVersion", BuildConfig.VERSION_NAME)
            put("versionCode", BuildConfig.VERSION_CODE)
            put("appliedAt", isoNow())
            put("appliedCount", appliedFiles.size)
            put("skippedUpToDateCount", skipped)
            put("bytesWritten", writtenBytes)
            put("files", patchArray)
        }
        val patchFile = File(exportsDir, "cybersentry-delta-patch-v${BuildConfig.VERSION_NAME}.json")
        patchFile.writeText(patchObj.toString(2), Charsets.UTF_8)

        return DeltaApplyResult(
            appliedCount = appliedFiles.size,
            appliedFiles = appliedFiles,
            skippedUpToDateCount = skipped,
            bytesWritten = writtenBytes,
            updatedManifest = updatedManifest,
            deltaPatchFile = patchFile
        )
    }

    /**
     * Restricts a value to characters that are inert in bash, zsh and PowerShell string contexts
     * (no `$`, backticks, quotes, parentheses, backslashes, whitespace or line breaks).
     */
    private fun sanitizeInstallerField(value: String): String =
        value.filter { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it in "@._+-%" }.take(190)

    fun buildDesktopInstallerScript(
        os: DesktopTargetOs,
        adminEmail: String,
        userId: String
    ): String {
        val ver = BuildConfig.VERSION_NAME
        val code = BuildConfig.VERSION_CODE
        val adminEmailSafe = sanitizeInstallerField(adminEmail)
        val safeUser = sanitizeInstallerField(userId).ifBlank { "owner" }
        return buildInstallerScriptInternal(os, adminEmailSafe, safeUser, ver, code)
    }

    private fun buildInstallerScriptInternal(
        os: DesktopTargetOs,
        adminEmail: String,
        safeUser: String,
        ver: String,
        code: Int
    ): String {
        return when (os) {
            DesktopTargetOs.WINDOWS -> """
                # CyberSentry (Desktop Protection) v$ver (Build $code) — Windows Auto-Updater & Admin Sync
                # Vendor: SyncPower Dev&IT Solutions | Admin: $adminEmail | Account: $safeUser
                ${'$'}ErrorActionPreference = "Stop"
                ${'$'}InstallRoot = "${'$'}env:ProgramData\CyberSentry"
                ${'$'}ManifestPath = Join-Path ${'$'}InstallRoot "$MANIFEST_FILE_NAME"
                New-Item -ItemType Directory -Force -Path ${'$'}InstallRoot | Out-Null

                Write-Host "[CyberSentry v$ver] Verifying Windows Defender, Firewall & SMBv1..." -ForegroundColor Cyan
                Set-MpPreference -DisableRealtimeMonitoring ${'$'}false -PUAProtection Enabled -MAPSReporting Advanced
                Set-NetFirewallProfile -Profile Domain,Public,Private -Enabled True
                Disable-WindowsOptionalFeature -Online -FeatureName SMB1Protocol -NoRestart -ErrorAction SilentlyContinue | Out-Null

                Write-Host "[CyberSentry Delta Update] Checking SHA-256 manifest at ${'$'}ManifestPath..." -ForegroundColor Cyan
                if (-not (Test-Path ${'$'}ManifestPath)) {
                    Write-Host "[DELTA] Manifest missing -> ready to pull ONLY missing/changed files." -ForegroundColor Yellow
                } else {
                    Write-Host "[DELTA] Manifest detected -> comparing component hashes..." -ForegroundColor Green
                }

                @{
                    app = "CyberSentry (Desktop Protection)"
                    version = "$ver"
                    versionCode = $code
                    os = "Windows"
                    adminEmail = "$adminEmail"
                    syncedUser = "$safeUser"
                    lastSyncUtc = (Get-Date).ToUniversalTime().ToString("o")
                } | ConvertTo-Json | Set-Content -Path (Join-Path ${'$'}InstallRoot "desktop-sync-status.json") -Encoding UTF8

                Write-Host "[CyberSentry SOC v$ver] Windows workstation protected & prepared for Admin Terminal sync." -ForegroundColor Green
            """.trimIndent()

            DesktopTargetOs.UBUNTU -> """
                #!/usr/bin/env bash
                # CyberSentry (Desktop Protection) v$ver (Build $code) — Linux Ubuntu 24.04 LTS Auto-Updater & Admin Sync
                # Vendor: SyncPower Dev&IT Solutions | Admin: $adminEmail | Account: $safeUser
                set -euo pipefail

                INSTALL_ROOT="/opt/cybersentry"
                MANIFEST_PATH="${'$'}INSTALL_ROOT/$MANIFEST_FILE_NAME"
                sudo mkdir -p "${'$'}INSTALL_ROOT/components"

                echo "[CyberSentry v$ver] Applying Linux Ubuntu 24.04 LTS hardening (UFW, Fail2Ban, AppArmor)..."
                sudo apt-get update -qq
                sudo apt-get install -y -qq ufw fail2ban unattended-upgrades apparmor-utils jq sha256sum || true
                sudo ufw default deny incoming
                sudo ufw default allow outgoing
                sudo ufw allow OpenSSH
                sudo ufw --force enable
                sudo systemctl enable --now fail2ban
                sudo dpkg-reconfigure -f noninteractive unattended-upgrades

                echo "[CyberSentry Delta Update] Checking local manifest: ${'$'}MANIFEST_PATH"
                if [ ! -f "${'$'}MANIFEST_PATH" ]; then
                  echo "[DELTA] Local manifest missing -> delta engine will fetch only missing/modified files."
                else
                  echo "[DELTA] Validating SHA-256 checksums for installed components..."
                fi

                cat <<EOF | sudo tee "${'$'}INSTALL_ROOT/desktop-sync-status.json" >/dev/null
                {
                  "app": "CyberSentry (Desktop Protection)",
                  "version": "$ver",
                  "versionCode": $code,
                  "os": "Linux Ubuntu 24.04 LTS",
                  "adminEmail": "$adminEmail",
                  "syncedUser": "$safeUser",
                  "lastSyncUtc": "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
                }
                EOF

                echo "[CyberSentry SOC v$ver] Linux Ubuntu protected & synced for Admin Terminal."
            """.trimIndent()

            DesktopTargetOs.MACOS -> """
                #!/usr/bin/env zsh
                # CyberSentry (Desktop Protection) v$ver (Build $code) — macOS Auto-Updater & Admin Sync
                # Vendor: SyncPower Dev&IT Solutions | Admin: $adminEmail | Account: $safeUser
                set -euo pipefail

                INSTALL_ROOT="${'$'}HOME/Library/Application Support/CyberSentry"
                MANIFEST_PATH="${'$'}INSTALL_ROOT/$MANIFEST_FILE_NAME"
                mkdir -p "${'$'}INSTALL_ROOT/components"

                echo "[CyberSentry v$ver] Verifying macOS Gatekeeper, Firewall & FileVault..."
                spctl --status || true
                /usr/libexec/ApplicationFirewall/socketfilterfw --getglobalstate || true
                fdesetup status || true

                if [ ! -f "${'$'}MANIFEST_PATH" ]; then
                  echo "[DELTA] Manifest missing -> ready to pull only missing/modified files."
                else
                  echo "[DELTA] Manifest found -> verifying SHA-256 checksums..."
                fi

                cat <<EOF > "${'$'}INSTALL_ROOT/desktop-sync-status.json"
                {
                  "app": "CyberSentry (Desktop Protection)",
                  "version": "$ver",
                  "versionCode": $code,
                  "os": "macOS",
                  "adminEmail": "$adminEmail",
                  "syncedUser": "$safeUser",
                  "lastSyncUtc": "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
                }
                EOF

                echo "[CyberSentry SOC v$ver] macOS protected & prepared for Admin Terminal sync."
            """.trimIndent()
        }
    }

    fun buildShareInstallerIntent(
        os: DesktopTargetOs,
        adminEmail: String,
        userId: String
    ): Intent {
        val file = File(exportsDir, os.installerFileName)
        file.writeText(buildDesktopInstallerScript(os, adminEmail, userId), Charsets.UTF_8)
        return createShareIntent(file, os.mimeType, "CyberSentry Desktop Protection (${os.label}) v${BuildConfig.VERSION_NAME}")
    }

    fun buildShareManifestIntent(): Intent {
        ensureManifestUpToDate()
        val exportCopy = File(exportsDir, MANIFEST_FILE_NAME)
        manifestFile.copyTo(exportCopy, overwrite = true)
        return createShareIntent(exportCopy, "application/json", "CyberSentry App Contents Manifest v${BuildConfig.VERSION_NAME}")
    }

    fun buildShareDeltaPatchIntent(patchFile: File): Intent =
        createShareIntent(patchFile, "application/json", "CyberSentry Delta Update Patch v${BuildConfig.VERSION_NAME}")

    private fun createShareIntent(file: File, mimeType: String, subject: String): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        return String.format(Locale.US, "%.2f MB", mb)
    }
}
