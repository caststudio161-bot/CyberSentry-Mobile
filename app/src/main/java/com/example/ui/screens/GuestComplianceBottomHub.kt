package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.data.model.DeviceTelemetry
import com.example.data.model.PermissionWidgetState
import com.example.security.CYBERSENTRY_COMPANY_NAME
import com.example.security.CYBERSENTRY_POSTAL_ADDRESS
import com.example.security.CYBERSENTRY_PRODUCT_BRAND
import com.example.security.DeviceOriginalityCertificateGenerator
import com.example.security.InternationalComplianceAndOsEngine
import com.example.security.OriginalityCertificateData
import com.example.security.OsFeatureCompatibility
import com.example.ui.components.CyberCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import kotlinx.coroutines.launch
import java.util.Locale

private enum class GuestLegalTab(
    val tag: String,
    val labelEn: String,
    val labelPl: String,
    val icon: ImageVector
) {
    PRIVACY_POLICY("privacy_policy", "Privacy Policy", "Polityka Prywatności", Icons.Filled.Policy),
    DATA_PROTECTION("data_protection", "Data Protection", "Ochrona Danych", Icons.Filled.Security),
    DATA_STORED("data_stored", "Data Stored", "Przechowywane Dane", Icons.Filled.Storage),
    DEVICE_PERMISSIONS("device_permissions", "OS Permissions & Repair", "Uprawnienia i Naprawa OS", Icons.Filled.AdminPanelSettings),
    INTERNATIONAL_LAW("international_law", "International Law", "Prawo Międzynarodowe", Icons.Filled.Gavel),
    SAFETY_DISCLAIMER("safety_disclaimer", "Safety & Zero-Trust", "Oświadczenie Bezpieczeństwa", Icons.Filled.GppMaybe),
    AUTHORIZATION_ORIGINAL("authorization_original", "Authorization Original", "Autoryzacja Oryginału", Icons.Filled.Verified),
    CONTACT("contact", "Contact", "Kontakt", Icons.Filled.Email)
}

/**
 * Bottom Legal, Multi-OS Compatibility, International Law Restrictions, Zero-Trust Disclaimer,
 * Individual Per-Device Authorization Original Certificate, and Official Contact Hub for unregistered users.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuestComplianceBottomHub(
    telemetry: DeviceTelemetry,
    permissionState: PermissionWidgetState,
    onOpenFullLegalDocs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isPl = LocalAppLanguage.current == AppLanguage.PL

    val detectedOs = remember { InternationalComplianceAndOsEngine.detectRuntimeOs() }
    var selectedOsName by rememberSaveable { mutableStateOf(detectedOs.name) }
    val selectedOs = TargetOsPlatform.entries.firstOrNull { it.name == selectedOsName } ?: detectedOs
    val osProfile = remember(selectedOs) { InternationalComplianceAndOsEngine.getOsProfile(selectedOs) }

    val initialCountry = remember { InternationalComplianceAndOsEngine.resolveCountryProfile(Locale.getDefault().country) }
    var selectedCountryIso by rememberSaveable { mutableStateOf(initialCountry.isoCode) }
    val countryProfile = remember(selectedCountryIso) {
        InternationalComplianceAndOsEngine.resolveCountryProfile(selectedCountryIso)
    }

    var selectedTabName by rememberSaveable { mutableStateOf(GuestLegalTab.SAFETY_DISCLAIMER.name) }
    val selectedTab = GuestLegalTab.entries.firstOrNull { it.name == selectedTabName }
        ?: GuestLegalTab.SAFETY_DISCLAIMER

    val certGenerator = remember(context) { DeviceOriginalityCertificateGenerator(context) }
    val certificate = remember(telemetry, selectedOs, selectedCountryIso, certGenerator) {
        certGenerator.buildDeviceCertificate(
            telemetry = telemetry,
            targetOs = selectedOs,
            countryCode = countryProfile.isoCode
        )
    }
    var generatingPdf by remember { mutableStateOf(false) }
    var certStatusNote by remember { mutableStateOf<String?>(null) }

    CyberCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("guest_compliance_bottom_hub"),
        borderColor = CyberCyan.copy(alpha = 0.65f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPl) {
                            "Dokumenty Prawne, Zgodność OS, Certyfikat i Kontakt"
                        } else {
                            "Legal Docs, Multi-OS Compatibility, Certificate & Contact"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPl) {
                            "Wykryto: ${osProfile.detectedHostSummary}"
                        } else {
                            "Detected: ${osProfile.detectedHostSummary}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
                StatusPill(
                    text = "${selectedOs.displayName} • ${countryProfile.isoCode}",
                    color = if (osProfile.hasLimitationsOrIncompatibilities || countryProfile.vpnRestricted) CyberAmber else CyberEmerald
                )
            }

            // Target OS Adaptation Selector (Android / iOS / Windows / Linux Ubuntu)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Devices, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isPl) "Dostosuj certyfikat, uprawnienia i warunki napraw do systemu:" else "Adapt certificate, permissions & repair terms for OS:",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberTextSecondary
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TargetOsPlatform.entries.forEach { os ->
                        val isSelected = selectedOs == os
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedOsName = os.name },
                            label = {
                                Text(
                                    text = if (os == detectedOs) "${os.displayName} ✓" else os.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberViolet,
                                selectedLabelColor = CyberTextPrimary,
                                containerColor = CyberObsidian,
                                labelColor = CyberTextSecondary
                            ),
                            modifier = Modifier.testTag("guest_os_selector_${os.name.lowercase()}")
                        )
                    }
                }
            }

            // Cross-OS incompatibility / limited permissions warning banner when non-Android OS selected
            if (osProfile.hasLimitationsOrIncompatibilities) {
                Surface(
                    color = CyberAmber.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, CyberAmber),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guest_os_incompatibility_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPl) {
                                    "Adnotacja Zgodności Systemu (${selectedOs.displayName})"
                                } else {
                                    "Operating System Compatibility Advisory (${selectedOs.displayName})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberAmber,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = InternationalComplianceAndOsEngine.getIncompatibilityNotice(isPl),
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextPrimary
                        )
                        OutlinedButton(
                            onClick = {
                                val intent = InternationalComplianceAndOsEngine.buildCompatibilitySupportIntent(
                                    context = context,
                                    os = selectedOs,
                                    country = countryProfile,
                                    featureName = "Multi-OS Compatibility (${selectedOs.displayName})",
                                    isPl = isPl
                                )
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(
                                            intent,
                                            if (isPl) "Wyślij zgłoszenie do Support" else "Send Report to Support"
                                        )
                                    )
                                }
                            },
                            border = BorderStroke(1.dp, CyberAmber),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("guest_report_compatibility_support_btn")
                        ) {
                            Icon(Icons.Filled.Email, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPl) "Zgłoś problem zgodności do Support" else "Report Compatibility Issue to Support",
                                color = CyberAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Tab selector chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GuestLegalTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTabName = tab.name },
                        label = {
                            Text(
                                text = if (isPl) tab.labelPl else tab.labelEn,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (tab == GuestLegalTab.AUTHORIZATION_ORIGINAL) CyberEmerald else CyberCyan,
                            selectedLabelColor = CyberObsidian,
                            selectedLeadingIconColor = CyberObsidian,
                            containerColor = CyberMidnight,
                            labelColor = CyberTextPrimary,
                            iconColor = CyberCyan
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = CyberBorder,
                            selectedBorderColor = if (tab == GuestLegalTab.AUTHORIZATION_ORIGINAL) CyberEmerald else CyberCyan
                        ),
                        modifier = Modifier.testTag("guest_doc_tab_${tab.tag}")
                    )
                }
            }

            HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))

            when (selectedTab) {
                GuestLegalTab.PRIVACY_POLICY -> {
                    GuestDocSectionCard(
                        title = if (isPl) "Polityka Prywatności (${selectedOs.displayName} • ${countryProfile.countryNamePl})" else "Privacy Policy (${selectedOs.displayName} • ${countryProfile.countryNameEn})",
                        accent = CyberCyan,
                        bullets = if (isPl) {
                            listOf(
                                "W trybie bez konta CyberSentry działa w oparciu o minimalizację danych — podstawowe narzędzia nie wymagają rejestracji ani e-maila.",
                                "Nie sprzedajemy danych osobowych, nie udostępniamy plików brokerom reklamowym ani nie profilujemy prywatnej zawartości urządzenia.",
                                "Obowiązująca podstawa prawna w kraju użytkownika: ${countryProfile.governingLawPl}.",
                                "Administrator danych: $CYBERSENTRY_COMPANY_NAME, $CYBERSENTRY_POSTAL_ADDRESS, e-mail: $CYBERSENTRY_SUPPORT_EMAIL."
                            )
                        } else {
                            listOf(
                                "In guest (no-account) mode, CyberSentry follows strict data minimization — basic protection tools do not require registration.",
                                "We never sell personal data, share user files with ad brokers, or profile private browsing contents for advertising.",
                                "Applicable privacy framework for your region: ${countryProfile.governingLawEn}.",
                                "Data Controller: $CYBERSENTRY_COMPANY_NAME, $CYBERSENTRY_POSTAL_ADDRESS, email: $CYBERSENTRY_SUPPORT_EMAIL."
                            )
                        }
                    )
                }

                GuestLegalTab.DATA_PROTECTION -> {
                    GuestDocSectionCard(
                        title = if (isPl) "Ochrona Danych (${selectedOs.displayName})" else "Data Protection & Cryptographic Safeguards (${selectedOs.displayName})",
                        accent = CyberEmerald,
                        bullets = if (isPl) {
                            listOf(
                                "Szyfrowanie w tranzycie TLS 1.3 oraz bezpieczne szyfrowanie tunelu sieciowego tam, gdzie dopuszcza to prawo lokalne.",
                                "Lokalny Sejf AES-256-GCM Zero-Knowledge (dostępny po zalogowaniu) — hasło główne zna wyłącznie użytkownik.",
                                "Izolacja uprawnień na systemie ${selectedOs.displayName}: aplikacja wykonuje tylko operacje dopuszczone przez architekturę systemu i zgodę użytkownika.",
                                "Kontakt Inspektora Ochrony Danych: $CYBERSENTRY_SUPPORT_EMAIL."
                            )
                        } else {
                            listOf(
                                "TLS 1.3 encryption in transit and encrypted VPN tunneling wherever permitted by local jurisdiction laws.",
                                "Local AES-256-GCM Zero-Knowledge Vault (available when signed in) — master keys remain strictly under user control.",
                                "OS Permission Isolation (${selectedOs.displayName}): CyberSentry only executes actions authorized by the OS sandbox and explicit user consent.",
                                "Data Protection Officer Contact: $CYBERSENTRY_SUPPORT_EMAIL."
                            )
                        }
                    )
                }

                GuestLegalTab.DATA_STORED -> {
                    GuestDocSectionCard(
                        title = if (isPl) "Przechowywane Dane (Data Stored)" else "Data Stored (Local vs. Optional Cloud)",
                        accent = CyberViolet,
                        bullets = if (isPl) {
                            listOf(
                                "Lokalnie na urządzeniu (Tryb bez konta): język aplikacji, wynik lokalnego skanu, preferencje VPN oraz indywidualny odcisk certyfikatu SHA-256 (${certificate.certificateSerial}).",
                                "Brak zapisu w chmurze bez konta: dopóki się nie zarejestrujesz i nie zalogujesz, dane konta i faktury nie trafiają do Firestore.",
                                "Po zalogowaniu (Google, Microsoft lub Apple): profil ochrony, lista urządzeń (Android/iOS/Windows/Ubuntu), faktury i umowy są szyfrowane i izolowane per UID."
                            )
                        } else {
                            listOf(
                                "Stored Locally (Guest Mode): App language, latest local antivirus scan result, local VPN preference, and your hardware-bound SHA-256 certificate digest (${certificate.certificateSerial}).",
                                "No Cloud Profile Without Account: Until you register and sign in, no user profile, billing data, or cloud device inventory is saved to Firestore.",
                                "After Sign-In (Google, Microsoft, or Apple): Security profile, linked multi-OS devices, invoices, and contracts are stored securely and isolated per UID."
                            )
                        }
                    )
                }

                GuestLegalTab.DEVICE_PERMISSIONS -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GuestDocSectionCard(
                            title = if (isPl) "Uprawnienia i Warunki Napraw dla ${selectedOs.displayName}" else "Permissions, Diagnostics & Repair Terms (${selectedOs.displayName})",
                            accent = CyberAmber,
                            bullets = (if (isPl) osProfile.permissionsPl else osProfile.permissionsEn) +
                                (if (isPl) osProfile.repairAndDiagnosticsTermsPl else osProfile.repairAndDiagnosticsTermsEn)
                        )

                        // OS Feature Compatibility Matrix
                        Surface(
                            color = CyberObsidian,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyberBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isPl) "Zgodność funkcji na ${selectedOs.displayName}:" else "Feature Compatibility on ${selectedOs.displayName}:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                osProfile.compatibilityItems.forEach { item ->
                                    val pillColor = when (item.status) {
                                        OsFeatureCompatibility.SUPPORTED -> CyberEmerald
                                        OsFeatureCompatibility.LIMITED_PERMISSION -> CyberAmber
                                        OsFeatureCompatibility.INCOMPATIBLE_OS -> CyberCrimson
                                    }
                                    val pillLabel = when (item.status) {
                                        OsFeatureCompatibility.SUPPORTED -> if (isPl) "ZGODNE" else "SUPPORTED"
                                        OsFeatureCompatibility.LIMITED_PERMISSION -> if (isPl) "WYMAGA ZGODY" else "LIMITED PERM"
                                        OsFeatureCompatibility.INCOMPATIBLE_OS -> if (isPl) "NIEKOMPATYBILNE" else "INCOMPATIBLE"
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isPl) item.titlePl else item.titleEn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CyberTextPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            StatusPill(text = pillLabel, color = pillColor)
                                        }
                                        Text(
                                            text = if (isPl) item.notePl else item.noteEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberTextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        if (selectedOs == TargetOsPlatform.ANDROID) {
                            Surface(
                                color = CyberObsidian,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CyberBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isPl) "Status uprawnień na tym urządzeniu Android:" else "Live Android Permissions on This Device:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CyberCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    PermissionStatusRow(
                                        label = if (isPl) "Powiadomienia o zagrożeniach" else "Security Alert Notifications",
                                        granted = permissionState.notificationsEnabled,
                                        isPl = isPl
                                    )
                                    PermissionStatusRow(
                                        label = if (isPl) "Profil szyfrowania VPN" else "VPN Tunnel Profile",
                                        granted = permissionState.vpnProfilePrepared,
                                        isPl = isPl
                                    )
                                    PermissionStatusRow(
                                        label = if (isPl) "Lokalizacja GPS (Find My)" else "GPS Location (Find My)",
                                        granted = permissionState.fineLocationGranted || permissionState.coarseLocationGranted,
                                        isPl = isPl
                                    )
                                    PermissionStatusRow(
                                        label = if (isPl) "Aparat (Obrona przed intruzem)" else "Camera (Intruder Defense)",
                                        granted = permissionState.cameraGranted,
                                        isPl = isPl
                                    )
                                }
                            }
                        }
                    }
                }

                GuestLegalTab.INTERNATIONAL_LAW -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isPl) "Wybierz kraj / jurysdykcję prawną:" else "Select Country / Legal Jurisdiction:",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            InternationalComplianceAndOsEngine.supportedCountries.forEach { c ->
                                val selected = c.isoCode == countryProfile.isoCode
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedCountryIso = c.isoCode },
                                    label = {
                                        Text(
                                            text = "${c.isoCode} • ${if (isPl) c.countryNamePl else c.countryNameEn}",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (c.vpnRestricted || c.cloudBillingRestricted) CyberAmber else CyberCyan,
                                        selectedLabelColor = CyberObsidian
                                    ),
                                    modifier = Modifier.testTag("guest_country_chip_${c.isoCode.lowercase()}")
                                )
                            }
                        }

                        Surface(
                            color = if (countryProfile.vpnRestricted || countryProfile.onionObfuscatedRestricted) {
                                CyberAmber.copy(alpha = 0.10f)
                            } else {
                                CyberObsidian
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.2.dp,
                                if (countryProfile.vpnRestricted || countryProfile.onionObfuscatedRestricted) CyberAmber else CyberEmerald
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("guest_international_law_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isPl) countryProfile.countryNamePl else countryProfile.countryNameEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberTextPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    StatusPill(
                                        text = if (countryProfile.vpnRestricted || countryProfile.onionObfuscatedRestricted) {
                                            if (isPl) "OGRANICZENIA PRAWNE" else "LAW RESTRICTIONS"
                                        } else {
                                            if (isPl) "PEŁNY ZAKRES" else "FULL ACCESS"
                                        },
                                        color = if (countryProfile.vpnRestricted || countryProfile.onionObfuscatedRestricted) CyberAmber else CyberEmerald
                                    )
                                }
                                Text(
                                    text = if (isPl) "Obowiązujące regulacje: ${countryProfile.governingLawPl}" else "Governing Regulations: ${countryProfile.governingLawEn}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberCyan
                                )
                                Text(
                                    text = if (isPl) countryProfile.legalSummaryPl else countryProfile.legalSummaryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextPrimary
                                )
                                (if (isPl) countryProfile.restrictedFeaturesPl else countryProfile.restrictedFeaturesEn).forEach { rule ->
                                    Text(
                                        text = "• $rule",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (countryProfile.vpnRestricted) CyberAmber else CyberTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                GuestLegalTab.SAFETY_DISCLAIMER -> {
                    Surface(
                        color = CyberCrimson.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, CyberAmber.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_zero_trust_disclaimer_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = CyberAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isPl) {
                                        "Oświadczenie o Ograniczonym Zaufaniu i Bezpieczeństwie"
                                    } else {
                                        "Zero-Trust & No 100% Guarantee Statement"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyberAmber,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            val statements = if (isPl) {
                                listOf(
                                    "Brak 100% gwarancji ochrony: Aplikacja CyberSentry NIE daje 100% gwarancji ochrony przed wszystkimi zagrożeniami, atakami zero-day, phishingu, socjotechniki ani uszkodzeniami sprzętowymi.",
                                    "Bezpieczne korzystanie z urządzeń: Użytkownik musi zawsze korzystać ze swoich urządzeń w sposób bezpieczny — instalować oficjalne aktualizacje systemu, unikać nieznanych linków i chronić swoje hasła oraz kody PIN.",
                                    "Warunki skutecznej pomocy: Aplikacja może pomóc, gdy problem lub zagrożenie jest dla niej jasne i wykrywalne oraz gdy posiada pełne wymagane pozwolenia na dostęp do urządzenia w celu prawidłowej pracy i ochrony.",
                                    "Zgodność systemów i prawo lokalne: Część funkcji może nie działać na innych systemach operacyjnych (iOS, Windows, Linux Ubuntu) lub podlegać ograniczeniom prawa w danym kraju."
                                )
                            } else {
                                listOf(
                                    "No 100% Protection Guarantee: CyberSentry does NOT provide a 100% guarantee of protection against all malware, zero-day exploits, social engineering, phishing, or hardware compromises.",
                                    "Safe Device Usage Required: Users must always operate their devices safely — keep operating system security updates current, avoid untrusted links, and safeguard credentials and PINs.",
                                    "Conditions for Effective Help: The application can assist when a problem or threat is clear and detectable and when it has full necessary device access permissions to operate properly and protect the device.",
                                    "OS Compatibility & International Law: Certain features may not work on other operating systems (iOS, Windows, Linux Ubuntu) or may be restricted according to the laws of your country."
                                )
                            }

                            statements.forEach { line ->
                                Text(
                                    text = "• $line",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberTextPrimary
                                )
                            }
                        }
                    }
                }

                GuestLegalTab.AUTHORIZATION_ORIGINAL -> {
                    AuthorizationOriginalDeviceCard(
                        certificate = certificate,
                        isPl = isPl,
                        generatingPdf = generatingPdf,
                        statusNote = certStatusNote,
                        onExportPdf = {
                            scope.launch {
                                generatingPdf = true
                                certStatusNote = null
                                val result = certGenerator.generateCertificatePdf(certificate, isPl)
                                generatingPdf = false
                                result.onSuccess { uri ->
                                    certStatusNote = if (isPl) {
                                        "Wygenerowano i zapisano oficjalny certyfikat PDF (${selectedOs.displayName}): ${certificate.certificateSerial}"
                                    } else {
                                        "Generated & saved official certificate PDF (${selectedOs.displayName}): ${certificate.certificateSerial}"
                                    }
                                    val shareIntent = certGenerator.buildShareCertificateIntent(uri, certificate, isPl)
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(
                                                shareIntent,
                                                if (isPl) "Udostępnij lub wyślij Certyfikat Oryginalności PDF"
                                                else "Share or Email Authorization Original PDF"
                                            )
                                        )
                                    }
                                }.onFailure { err ->
                                    certStatusNote = if (isPl) {
                                        "Nie udało się wygenerować PDF: ${err.localizedMessage ?: "błąd zapisu"}"
                                    } else {
                                        "Could not generate PDF: ${err.localizedMessage ?: "write error"}"
                                    }
                                }
                            }
                        }
                    )
                }

                GuestLegalTab.CONTACT -> {
                    Surface(
                        color = CyberObsidian,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, CyberCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_contact_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = CYBERSENTRY_COMPANY_NAME,
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = CYBERSENTRY_PRODUCT_BRAND,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = CYBERSENTRY_POSTAL_ADDRESS,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = "📧 e-mail: $CYBERSENTRY_SUPPORT_EMAIL",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberEmerald,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPl) {
                                    "Oficjalny kontakt wsparcia technicznego, weryfikacji oryginalności wersji aplikacji, zgłoszeń kompatybilności OS, faktur, umów oraz ochrony danych."
                                } else {
                                    "Official contact for technical support, original app version verification, OS compatibility reports, billing invoices, contracts, and data protection."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberTextSecondary
                            )

                            Spacer(Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    val emailIntent = certGenerator.buildSupportEmailIntent(
                                        isPl = isPl,
                                        deviceSerial = certificate.certificateSerial
                                    )
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(
                                                emailIntent,
                                                if (isPl) "Wyślij e-mail do $CYBERSENTRY_COMPANY_NAME"
                                                else "Email $CYBERSENTRY_COMPANY_NAME"
                                            )
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberCyan,
                                    contentColor = CyberObsidian
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("guest_contact_email_btn")
                            ) {
                                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isPl) "Napisz na $CYBERSENTRY_SUPPORT_EMAIL" else "Email $CYBERSENTRY_SUPPORT_EMAIL",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = CyberBorder.copy(alpha = 0.5f))

            OutlinedButton(
                onClick = onOpenFullLegalDocs,
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("guest_open_full_legal_pdfs_btn")
            ) {
                Icon(Icons.Filled.Description, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPl) "Otwórz Pełne Dokumenty Prawne i Eksport PDF" else "Open Full Legal Documents & PDF Export",
                    color = CyberCyan,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "$CYBERSENTRY_COMPANY_NAME • $CYBERSENTRY_PRODUCT_BRAND",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = CYBERSENTRY_POSTAL_ADDRESS,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberTextSecondary
                )
                Text(
                    text = "📧 e-mail: $CYBERSENTRY_SUPPORT_EMAIL",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun GuestDocSectionCard(
    title: String,
    accent: Color,
    bullets: List<String>
) {
    Surface(
        color = CyberObsidian,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            bullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberTextPrimary
                )
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    label: String,
    granted: Boolean,
    isPl: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = CyberTextPrimary,
            modifier = Modifier.weight(1f)
        )
        StatusPill(
            text = if (granted) {
                if (isPl) "AKTYWNE" else "GRANTED"
            } else {
                if (isPl) "DO AKTYWACJI" else "NOT GRANTED"
            },
            color = if (granted) CyberEmerald else CyberAmber
        )
    }
}

@Composable
private fun AuthorizationOriginalDeviceCard(
    certificate: OriginalityCertificateData,
    isPl: Boolean,
    generatingPdf: Boolean,
    statusNote: String?,
    onExportPdf: () -> Unit
) {
    val badgeColor = if (certificate.integrityVerified) CyberEmerald else CyberAmber

    Surface(
        color = CyberObsidian,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, badgeColor.copy(alpha = 0.85f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guest_authorization_original_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_cybersentry_seal),
                    contentDescription = if (isPl) "Pieczęć Oryginalności CyberSentry" else "CyberSentry Original Authenticity Seal",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(64.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPl) "Autoryzacja Oryginału (${certificate.targetOs.displayName})" else "Authorization Original (${certificate.targetOs.displayName})",
                            style = MaterialTheme.typography.titleSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = if (isPl) certificate.osCompatibilityNotePl else certificate.osCompatibilityNoteEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberTextSecondary
                    )
                }
            }

            HorizontalDivider(color = CyberBorder.copy(alpha = 0.6f))

            CertificateFieldRow(
                label = if (isPl) "Nr Certyfikatu" else "Certificate Serial",
                value = certificate.certificateSerial,
                highlight = CyberCyan
            )
            CertificateFieldRow(
                label = if (isPl) "Docelowy OS / Wykryty Host" else "Target OS / Detected Host",
                value = "${certificate.targetOs.displayName} (Host: ${certificate.detectedHostOs.displayName})"
            )
            CertificateFieldRow(
                label = if (isPl) "Wersja aplikacji" else "App Version",
                value = certificate.appVersionLabel
            )
            CertificateFieldRow(
                label = if (isPl) "Urządzenie" else "Bound Device",
                value = certificate.deviceLabel
            )
            CertificateFieldRow(
                label = if (isPl) "System i jurysdykcja" else "OS & Legal Region",
                value = "${certificate.osVersionLabel} • ${certificate.countryCode}"
            )
            CertificateFieldRow(
                label = if (isPl) "Odcisk SHA-256 urządzenia" else "Device SHA-256 ID",
                value = certificate.deviceSha256Fingerprint.take(32) + "…"
            )
            CertificateFieldRow(
                label = if (isPl) "Wydawca" else "Publisher",
                value = "${certificate.issuerOrganization} • ${certificate.postalAddress}"
            )

            if (statusNote != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberEmerald.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = statusNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Button(
                onClick = onExportPdf,
                enabled = !generatingPdf,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberEmerald,
                    contentColor = CyberObsidian
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("guest_generate_original_cert_pdf_btn")
            ) {
                if (generatingPdf) {
                    CircularProgressIndicator(
                        color = CyberObsidian,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPl) {
                        "Generuj i Pobierz Certyfikat PDF (${certificate.targetOs.displayName})"
                    } else {
                        "Generate & Download Certificate PDF (${certificate.targetOs.displayName})"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CertificateFieldRow(
    label: String,
    value: String,
    highlight: Color = CyberTextPrimary
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CyberTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = highlight,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold
        )
    }
}
