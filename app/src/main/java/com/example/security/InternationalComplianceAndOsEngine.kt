package com.example.security

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL
import com.example.ui.screens.TargetOsPlatform
import java.util.Locale

const val CYBERSENTRY_COMPANY_NAME = "SyncPower Dev&IT Solutions"
const val CYBERSENTRY_PRODUCT_BRAND = "CyberSentry — Security & Network"
const val CYBERSENTRY_POSTAL_ADDRESS = "Llanelli, Swansea, Wales, United Kingdom (Post Only)"

enum class OsFeatureCompatibility {
    SUPPORTED,
    LIMITED_PERMISSION,
    INCOMPATIBLE_OS
}

data class OsFeatureSupportItem(
    val featureKey: String,
    val titleEn: String,
    val titlePl: String,
    val status: OsFeatureCompatibility,
    val noteEn: String,
    val notePl: String
)

data class OsAdaptedProfile(
    val os: TargetOsPlatform,
    val isCurrentRunningOs: Boolean,
    val detectedHostSummary: String,
    val permissionsEn: List<String>,
    val permissionsPl: List<String>,
    val repairAndDiagnosticsTermsEn: List<String>,
    val repairAndDiagnosticsTermsPl: List<String>,
    val compatibilityItems: List<OsFeatureSupportItem>,
    val hasLimitationsOrIncompatibilities: Boolean
)

data class CountryLegalProfile(
    val isoCode: String,
    val countryNameEn: String,
    val countryNamePl: String,
    val governingLawEn: String,
    val governingLawPl: String,
    val vpnRestricted: Boolean,
    val onionObfuscatedRestricted: Boolean,
    val intruderCameraConsentRequired: Boolean,
    val cloudBillingRestricted: Boolean,
    val restrictedFeaturesEn: List<String>,
    val restrictedFeaturesPl: List<String>,
    val legalSummaryEn: String,
    val legalSummaryPl: String
)

object InternationalComplianceAndOsEngine {

    /**
     * Detects the actual runtime OS host (Android phone/tablet, ChromeOS/Android Desktop, or Windows Subsystem for Android).
     */
    fun detectRuntimeOs(): TargetOsPlatform {
        val brand = Build.BRAND.lowercase(Locale.US)
        val device = Build.DEVICE.lowercase(Locale.US)
        val model = Build.MODEL.lowercase(Locale.US)
        val product = Build.PRODUCT.lowercase(Locale.US)
        return when {
            model.contains("windows") || product.contains("windows") || brand.contains("microsoft") -> TargetOsPlatform.WINDOWS
            model.contains("ubuntu") || product.contains("ubuntu") || brand.contains("canonical") -> TargetOsPlatform.UBUNTU
            model.contains("iphone") || model.contains("ipad") || brand.contains("apple") -> TargetOsPlatform.IOS
            else -> TargetOsPlatform.ANDROID
        }
    }

    fun getDetectedHostLabel(): String {
        val manuf = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        return "$manuf ${Build.MODEL} • Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
    }

    /**
     * Returns the mandatory localized incompatibility / limited-permission notice requested for cross-OS usage.
     */
    fun getIncompatibilityNotice(isPl: Boolean): String = if (isPl) {
        "To urządzenie nie jest kompatybilne lub ma ograniczone pozwolenia, aby wykonać to działanie. Sprawdź, czy aplikacja ma wystarczające pozwolenia oraz czy Twój system operacyjny jest zgodny z działaniem tej funkcji. Część funkcji może nie działać na innych systemach operacyjnych (np. iOS, Windows, Linux Ubuntu). Jeśli uważasz, że to błąd, wyślij zgłoszenie do Support ($CYBERSENTRY_SUPPORT_EMAIL) i opisz występujący problem."
    } else {
        "This device is not compatible or has limited permissions to perform this action. Please check whether the application has sufficient permissions and whether your operating system supports this feature. Some features may not work on other operating systems (such as iOS, Windows, or Linux Ubuntu). If you believe this is an error, send a report to Support ($CYBERSENTRY_SUPPORT_EMAIL) and describe the issue."
    }

    fun getOsProfile(os: TargetOsPlatform): OsAdaptedProfile {
        val detected = detectRuntimeOs()
        val hostSummary = getDetectedHostLabel()
        return when (os) {
            TargetOsPlatform.ANDROID -> OsAdaptedProfile(
                os = TargetOsPlatform.ANDROID,
                isCurrentRunningOs = detected == TargetOsPlatform.ANDROID,
                detectedHostSummary = hostSummary,
                permissionsEn = listOf(
                    "Android VPN Service: Encrypts network traffic and routes DNS/IP protection.",
                    "Notifications (POST_NOTIFICATIONS): Delivers real-time malware, phishing, and billing alerts.",
                    "Location (GPS) & Camera: Required for Find My Device tracking and Anti-Theft intruder photo capture.",
                    "Device Administrator (Optional): Detects failed lock-screen unlock attempts and supports emergency lock."
                ),
                permissionsPl = listOf(
                    "Usługa Android VPN: Szyfruje ruch sieciowy oraz zapewnia ochronę DNS i adresu IP.",
                    "Powiadomienia (POST_NOTIFICATIONS): Dostarcza natychmiastowe alerty o zagrożeniach, phishingu i płatnościach.",
                    "Lokalizacja GPS i Aparat: Wymagane do lokalizacji Find My oraz rejestracji zdjęcia intruza Anti-Theft.",
                    "Administrator Urządzenia (opcjonalnie): Wykrywa błędne próby odblokowania ekranu i wspiera zdalną blokadę."
                ),
                repairAndDiagnosticsTermsEn = listOf(
                    "Android diagnostics inspect installed packages, OS security patch level, root/bootloader integrity, and active network sockets within Android sandbox limits.",
                    "System-level OS kernel repairs require official OEM/Google system updates; CyberSentry cannot modify read-only system partitions.",
                    "Repair actions execute only with user confirmation and active OS permissions."
                ),
                repairAndDiagnosticsTermsPl = listOf(
                    "Diagnostyka Android analizuje zainstalowane pakiety, poziom poprawek bezpieczeństwa, stan root/bootloadera oraz połączenia sieciowe w ramach uprawnień systemu Android.",
                    "Naprawy na poziomie jądra systemu wymagają oficjalnych aktualizacji producenta OEM/Google — CyberSentry nie modyfikuje partycji systemowych tylko do odczytu.",
                    "Czynności naprawcze wykonywane są wyłącznie za zgodą użytkownika i przy nadanych uprawnieniach."
                ),
                compatibilityItems = listOf(
                    OsFeatureSupportItem(
                        featureKey = "antivirus_vpn",
                        titleEn = "Real-Time Antivirus & Encrypted VPN Tunnel",
                        titlePl = "Antywirus w czasie rzeczywistym i tunel VPN",
                        status = OsFeatureCompatibility.SUPPORTED,
                        noteEn = "Fully supported natively on Android 8.0+.",
                        notePl = "W pełni wspierane natywnie na Android 8.0+."
                    ),
                    OsFeatureSupportItem(
                        featureKey = "antitheft_admin",
                        titleEn = "Anti-Theft Intruder Camera & Lock-Screen Monitor",
                        titlePl = "Anti-Theft, kamera intruza i monitor blokady ekranu",
                        status = OsFeatureCompatibility.LIMITED_PERMISSION,
                        noteEn = "Requires explicit Camera, GPS, and Android Device Admin authorization.",
                        notePl = "Wymaga nadania uprawnień Aparatu, GPS oraz Administratora Urządzenia Android."
                    ),
                    OsFeatureSupportItem(
                        featureKey = "aes_vault",
                        titleEn = "AES-256-GCM Local Vault & File Scanner",
                        titlePl = "Lokalny Sejf AES-256-GCM i skaner plików",
                        status = OsFeatureCompatibility.SUPPORTED,
                        noteEn = "Supported via Android Photo Picker & Storage Access Framework.",
                        notePl = "Wspierane przez bezpieczny selektor plików systemu Android."
                    )
                ),
                hasLimitationsOrIncompatibilities = false
            )

            TargetOsPlatform.IOS -> OsAdaptedProfile(
                os = TargetOsPlatform.IOS,
                isCurrentRunningOs = detected == TargetOsPlatform.IOS,
                detectedHostSummary = hostSummary,
                permissionsEn = listOf(
                    "Apple Configuration Profile (.mobileconfig): Required to install encrypted DNS-over-HTTPS protection on iOS.",
                    "Apple Account (Sign in with Apple): Used for cross-device account sync, billing, and cloud inventory.",
                    "Apple iOS Sandbox Restriction: iOS strictly prohibits third-party apps from scanning other installed apps, intercepting lock-screen PIN failures, or taking silent background intruder photos."
                ),
                permissionsPl = listOf(
                    "Profil Konfiguracyjny Apple (.mobileconfig): Wymagany do instalacji szyfrowanego DNS-over-HTTPS na iOS.",
                    "Konto Apple (Sign in with Apple): Służy do synchronizacji konta, subskrypcji i listy chronionych urządzeń.",
                    "Ograniczenia Sandbox Apple iOS: System iOS blokuje aplikacjom zewnętrznym skanowanie innych aplikacji, odczyt błędnych PIN-ów blokady ekranu oraz ciche robienie zdjęć intruzowi w tle."
                ),
                repairAndDiagnosticsTermsEn = listOf(
                    "iOS diagnostics operate via CyberSentry Managed DNS profile, Safari privacy hardening, iCloud E2EE audit, and Apple Lockdown Mode verification.",
                    "Automatic system file repair and package-level antivirus scanning are not permitted by Apple iOS platform policies.",
                    "For iOS OS integrity repair, use official Apple Settings -> General -> Software Update or Finder/iTunes restore."
                ),
                repairAndDiagnosticsTermsPl = listOf(
                    "Diagnostyka iOS działa w oparciu o profil szyfrowanego DNS CyberSentry, hardening prywatności Safari, audyt szyfrowania iCloud E2EE oraz weryfikację Lockdown Mode.",
                    "Automatyczna naprawa plików systemowych i skanowanie zainstalowanych pakietów innych aplikacji nie są dozwolone przez politykę bezpieczeństwa Apple iOS.",
                    "Naprawy integralności systemu iOS wymagają oficjalnych narzędzi Apple (Ustawienia -> Ogólne -> Uaktualnienia)."
                ),
                compatibilityItems = listOf(
                    OsFeatureSupportItem(
                        featureKey = "ios_dns_profile",
                        titleEn = "Encrypted DNS-over-HTTPS (.mobileconfig) & Phishing Shield",
                        titlePl = "Szyfrowany DNS-over-HTTPS (.mobileconfig) i ochrona przed phishingiem",
                        status = OsFeatureCompatibility.SUPPORTED,
                        noteEn = "Supported on iOS 15+ via Settings -> VPN & Device Management.",
                        notePl = "Wspierane na iOS 15+ poprzez Ustawienia -> VPN i zarządzanie urządzeniami."
                    ),
                    OsFeatureSupportItem(
                        featureKey = "ios_app_scanner",
                        titleEn = "Third-Party App Package Scanner & App Firewall",
                        titlePl = "Skaner pakietów aplikacji i Zapora Per-App",
                        status = OsFeatureCompatibility.INCOMPATIBLE_OS,
                        noteEn = "Restricted by Apple iOS sandbox — unavailable to third-party apps.",
                        notePl = "Zablokowane przez sandbox Apple iOS — niedostępne dla aplikacji firm trzecich."
                    ),
                    OsFeatureSupportItem(
                        featureKey = "ios_intruder_pin",
                        titleEn = "Lock-Screen Failed PIN Monitor & Silent Intruder Camera",
                        titlePl = "Monitor błędnego PIN-u ekranu blokady i cicha kamera intruza",
                        status = OsFeatureCompatibility.INCOMPATIBLE_OS,
                        noteEn = "Apple iOS does not expose lock-screen failure hooks to third-party apps.",
                        notePl = "System Apple iOS nie udostępnia zdarzeń błędnego PIN-u ekranu blokady."
                    )
                ),
                hasLimitationsOrIncompatibilities = true
            )

            TargetOsPlatform.WINDOWS -> OsAdaptedProfile(
                os = TargetOsPlatform.WINDOWS,
                isCurrentRunningOs = detected == TargetOsPlatform.WINDOWS,
                detectedHostSummary = hostSummary,
                permissionsEn = listOf(
                    "Windows Administrator (UAC) Elevation: Required to run PowerShell Defender hardening, Firewall rules, and SFC/DISM repairs.",
                    "Microsoft Account OAuth: Links your Windows workstation to your CyberSentry SOC cloud account.",
                    "Mobile-Only Sensor Notice: Cellular SIM-lock, mobile GPS hardware, and Android Device Admin PIN traps are not applicable on standard desktop Windows PCs."
                ),
                permissionsPl = listOf(
                    "Uprawnienia Administratora Windows (UAC): Wymagane do uruchamiania skryptów PowerShell Defender, reguł Zapory Windows oraz napraw SFC/DISM.",
                    "Logowanie Kontem Microsoft (OAuth): Łączy stację roboczą Windows z chmurowym kontem CyberSentry SOC.",
                    "Ograniczenia sprzętowe PC: Moduły typowo mobilne (Android Device Admin, alarm SIM/GPS) nie działają na standardowych komputerach stacjonarnych Windows."
                ),
                repairAndDiagnosticsTermsEn = listOf(
                    "Windows repair & diagnostics run via verified PowerShell scripts: DISM /Online /Cleanup-Image /RestoreHealth, sfc /scannow, Windows Defender Quick/Full scan, and SMBv1 hardening.",
                    "User must execute the generated script in an elevated Administrator PowerShell session on Windows 10/11.",
                    "Always create a Windows System Restore Point before applying registry or driver-level repairs."
                ),
                repairAndDiagnosticsTermsPl = listOf(
                    "Naprawa i diagnostyka Windows realizowane są przez zweryfikowane skrypty PowerShell: DISM /RestoreHealth, sfc /scannow, Windows Defender oraz blokadę SMBv1.",
                    "Użytkownik musi uruchomić wygenerowany skrypt w oknie PowerShell z uprawnieniami Administratora w Windows 10/11.",
                    "Przed naprawą rejestru lub sterowników zaleca się utworzenie punktu przywracania systemu Windows."
                ),
                compatibilityItems = listOf(
                    OsFeatureSupportItem(
                        featureKey = "win_defender_dism",
                        titleEn = "Windows Defender Hardening, Firewall & SFC/DISM Repair",
                        titlePl = "Hardening Windows Defender, Zapora i naprawa SFC/DISM",
                        status = OsFeatureCompatibility.SUPPORTED,
                        noteEn = "Supported via exported PowerShell script with UAC Administrator rights.",
                        notePl = "Wspierane przez wyeksportowany skrypt PowerShell z uprawnieniami Administratora."
                    ),
                    OsFeatureSupportItem(
                        featureKey = "win_remote_siren",
                        titleEn = "Cross-Device SOC Sync & Cloud Audit",
                        titlePl = "Synchronizacja SOC między urządzeniami i audyt chmurowy",
                        status = OsFeatureCompatibility.SUPPORTED,
                        noteEn = "Supported when linked via Microsoft or Google account.",
                        notePl = "Wspierane po połączeniu kontem Microsoft lub Google."
                    ),
                    OsFeatureSupportItem(
                        featureKey = "win_mobile_vpn_admin",
                        titleEn = "Android VpnService & Mobile Device Admin Lock",
                        titlePl = "Android VpnService i mobilny Administrator Urządzenia",
                        status = OsFeatureCompatibility.INCOMPATIBLE_OS,
                        noteEn = "Android-specific OS APIs — use Windows native WireGuard/OpenVPN client instead.",
                        notePl = "API specyficzne dla Androida — na Windows użyj natywnego klienta WireGuard/OpenVPN."
                    )
                ),
                hasLimitationsOrIncompatibilities = true
            )

            TargetOsPlatform.UBUNTU -> OsAdaptedProfile(
                os = TargetOsPlatform.UBUNTU,
                isCurrentRunningOs = detected == TargetOsPlatform.UBUNTU,
                detectedHostSummary = hostSummary,
                permissionsEn = listOf(
                    "Linux sudo / Root Privileges: Required to configure UFW/nftables firewall rules, update apt security packages, and run ClamAV/rkhunter diagnostics.",
                    "Systemd & Kernel Audit Access: Needed to verify open listening ports (ss -tulpn) and unattended-upgrades.",
                    "Mobile-Only Feature Notice: Android VpnService, mobile Find My GPS, and camera lock-screen traps are incompatible with headless or desktop Linux Ubuntu."
                ),
                permissionsPl = listOf(
                    "Uprawnienia Linux sudo / root: Wymagane do konfiguracji zapory UFW/nftables, aktualizacji pakietów apt oraz skanowania ClamAV/rkhunter.",
                    "Dostęp do systemd i audytu sieci: Potrzebny do weryfikacji otwartych portów (ss -tulpn) oraz automatycznych poprawek unattended-upgrades.",
                    "Funkcje mobilne niedostępne: Android VpnService, mobilny GPS Find My oraz pułapki ekranu blokady są niekompatybilne z Linux Ubuntu."
                ),
                repairAndDiagnosticsTermsEn = listOf(
                    "Ubuntu diagnostics and repairs use verified bash hardening scripts: apt security updates, dpkg --configure -a, UFW default-deny inbound firewall, fail2ban, and ClamAV signature scans.",
                    "Requires Ubuntu 20.04 / 22.04 / 24.04 LTS with sudo permissions; kernel live-patching depends on Canonical support.",
                    "Review scripts before executing with sudo on production servers."
                ),
                repairAndDiagnosticsTermsPl = listOf(
                    "Diagnostyka i naprawa Ubuntu korzystają ze zweryfikowanych skryptów bash: aktualizacje apt, dpkg --configure -a, zapora UFW, fail2ban i skan ClamAV.",
                    "Wymaga Ubuntu 20.04 / 22.04 / 24.04 LTS z uprawnieniami sudo; poprawki jądra zależą od wsparcia Canonical.",
                    "Przed uruchomieniem skryptu z sudo na serwerach produkcyjnych zweryfikuj jego zawartość."
                ),
                compatibilityItems = listOf(
                    OsFeatureSupportItem(
                        featureKey = "ubuntu_ufw_clamav",
                        titleEn = "UFW Firewall, ClamAV Malware Scan & APT Package Repair",
                        titlePl = "Zapora UFW, skan ClamAV i naprawa pakietów APT",
                        status = OsFeatureCompatibility.SUPPORTED,
                        noteEn = "Supported via exported Bash hardening script (sudo).",
                        notePl = "Wspierane przez wyeksportowany skrypt Bash (sudo)."
                    ),
                    OsFeatureSupportItem(
                        featureKey = "ubuntu_android_sensors",
                        titleEn = "Android Mobile Sensors, Intruder Camera & Play Billing",
                        titlePl = "Mobilne sensory Android, kamera intruza i Google Play",
                        status = OsFeatureCompatibility.INCOMPATIBLE_OS,
                        noteEn = "Incompatible with Linux Ubuntu desktop/server kernel.",
                        notePl = "Niekompatybilne z jądrem desktop/serwer Linux Ubuntu."
                    )
                ),
                hasLimitationsOrIncompatibilities = true
            )
        }
    }

    val supportedCountries: List<CountryLegalProfile> = listOf(
        CountryLegalProfile(
            isoCode = "GB",
            countryNameEn = "United Kingdom",
            countryNamePl = "Wielka Brytania",
            governingLawEn = "UK GDPR, Data Protection Act 2018, Computer Misuse Act 1990 & UK Consumer Rights Act 2015 (England & Wales)",
            governingLawPl = "UK GDPR, Data Protection Act 2018, Computer Misuse Act 1990 oraz UK Consumer Rights Act 2015 (Anglia i Walia)",
            vpnRestricted = false,
            onionObfuscatedRestricted = false,
            intruderCameraConsentRequired = true,
            cloudBillingRestricted = false,
            restrictedFeaturesEn = listOf(
                "Anti-Theft Intruder Camera & Find My GPS may be used solely on devices you personally own or lawfully administer (Computer Misuse Act 1990)."
            ),
            restrictedFeaturesPl = listOf(
                "Kamera intruza Anti-Theft i GPS Find My mogą być używane wyłącznie na własnych lub prawnie administrowanych urządzeniach (Computer Misuse Act 1990)."
            ),
            legalSummaryEn = "Primary governing jurisdiction for $CYBERSENTRY_COMPANY_NAME ($CYBERSENTRY_POSTAL_ADDRESS). Full CyberSentry protection suite permitted under UK GDPR and UK consumer law.",
            legalSummaryPl = "Główna jurysdykcja wydawcy $CYBERSENTRY_COMPANY_NAME ($CYBERSENTRY_POSTAL_ADDRESS). Pełny pakiet CyberSentry dozwolony zgodnie z UK GDPR i prawem konsumenckim Wielkiej Brytanii."
        ),
        CountryLegalProfile(
            isoCode = "PL",
            countryNameEn = "Poland (EU)",
            countryNamePl = "Polska (UE)",
            governingLawEn = "EU GDPR (2016/679), Polish Act on Personal Data Protection, NIS2 Directive & EU Consumer Rights",
            governingLawPl = "RODO (UE 2016/679), Polska Ustawa o Ochronie Danych Osobowych, Dyrektywa NIS2 i prawa konsumenta UE",
            vpnRestricted = false,
            onionObfuscatedRestricted = false,
            intruderCameraConsentRequired = true,
            cloudBillingRestricted = false,
            restrictedFeaturesEn = listOf(
                "Biometric & intruder camera captures require lawful basis on owned devices under GDPR Art. 6.",
                "EU 14-day statutory digital withdrawal rules apply with explicit immediate-activation acknowledgment."
            ),
            restrictedFeaturesPl = listOf(
                "Rejestracja obrazu intruza i lokalizacja GPS wymagają podstawy prawnej (własne urządzenie) zgodnie z art. 6 RODO.",
                "Obowiązują przepisy UE o 14-dniowym prawie odstąpienia przy wyraźnej zgodzie na natychmiastową aktywację usługi cyfrowej."
            ),
            legalSummaryEn = "Full CyberSentry protection suite permitted under EU GDPR and Polish cybersecurity regulations with 23% VAT invoicing.",
            legalSummaryPl = "Pełny pakiet ochrony CyberSentry dozwolony zgodnie z RODO i polskim prawem cyberbezpieczeństwa z fakturowaniem VAT."
        ),
        CountryLegalProfile(
            isoCode = "EU",
            countryNameEn = "European Union (EEA)",
            countryNamePl = "Unia Europejska (EOG)",
            governingLawEn = "EU GDPR (2016/679), ePrivacy Directive, NIS2 & EU Digital Services Act (DSA)",
            governingLawPl = "RODO (UE 2016/679), Dyrektywa ePrivacy, NIS2 oraz Akt o Usługach Cyfrowych (DSA)",
            vpnRestricted = false,
            onionObfuscatedRestricted = false,
            intruderCameraConsentRequired = true,
            cloudBillingRestricted = false,
            restrictedFeaturesEn = listOf(
                "Device tracking and intruder camera capture are strictly limited to personal or employer-authorized devices with notice."
            ),
            restrictedFeaturesPl = listOf(
                "Śledzenie urządzenia i zdjęcie intruza są ściśle ograniczone do urządzeń własnych lub autoryzowanych z powiadomieniem."
            ),
            legalSummaryEn = "Full CyberSentry security & VPN capabilities permitted across EEA member states under EU GDPR data minimization safeguards.",
            legalSummaryPl = "Pełne funkcje bezpieczeństwa i VPN CyberSentry są dostępne w krajach EOG z zachowaniem zasad minimalizacji danych RODO."
        ),
        CountryLegalProfile(
            isoCode = "US",
            countryNameEn = "United States",
            countryNamePl = "Stany Zjednoczone",
            governingLawEn = "CCPA/CPRA (California), ECPA, Computer Fraud and Abuse Act (CFAA) & FTC Safeguards Rule",
            governingLawPl = "CCPA/CPRA (Kalifornia), ECPA, Computer Fraud and Abuse Act (CFAA) i FTC Safeguards Rule",
            vpnRestricted = false,
            onionObfuscatedRestricted = false,
            intruderCameraConsentRequired = true,
            cloudBillingRestricted = false,
            restrictedFeaturesEn = listOf(
                "Network monitoring and remote device lock/alarm are restricted to user-owned endpoints under CFAA/ECPA."
            ),
            restrictedFeaturesPl = listOf(
                "Monitorowanie sieci oraz zdalna blokada/alarm są ograniczone wyłącznie do urządzeń będących własnością użytkownika (CFAA/ECPA)."
            ),
            legalSummaryEn = "Full CyberSentry suite permitted under U.S. federal and state privacy laws (CCPA/CPRA opt-out rights honored by default).",
            legalSummaryPl = "Pełny pakiet CyberSentry jest dostępny zgodnie z prawem federalnym i stanowym USA (CCPA/CPRA)."
        ),
        CountryLegalProfile(
            isoCode = "CN",
            countryNameEn = "China (Mainland)",
            countryNamePl = "Chiny (Kontynentalne)",
            governingLawEn = "PRC Cybersecurity Law (CSL), Personal Information Protection Law (PIPL) & MIIT VPN Licensing Rules",
            governingLawPl = "Chińskie Prawo Cyberbezpieczeństwa (CSL), Ustawa PIPL oraz regulacje MIIT dotyczące licencjonowania VPN",
            vpnRestricted = true,
            onionObfuscatedRestricted = true,
            intruderCameraConsentRequired = true,
            cloudBillingRestricted = false,
            restrictedFeaturesEn = listOf(
                "RESTRICTED BY LOCAL LAW: Unlicensed consumer VPN tunnels, Double VPN, Obfuscated Servers, and Onion-over-VPN are disabled in Mainland China per MIIT regulations."
            ),
            restrictedFeaturesPl = listOf(
                "OGRANICZONE PRZEZ PRAWO LOKALNE: Nielicencjonowane tunele VPN, Double VPN, serwery maskowane oraz Onion-over-VPN są zablokowane w Chinach kontynentalnych zgodnie z regulacjami MIIT."
            ),
            legalSummaryEn = "Local antivirus, vault encryption, and diagnostics remain available; consumer VPN tunneling is automatically restricted to comply with PRC telecommunications law.",
            legalSummaryPl = "Lokalny antywirus, sejf i diagnostyka pozostają dostępne; tunelowanie VPN jest automatycznie ograniczone zgodnie z prawem telekomunikacyjnym ChRL."
        ),
        CountryLegalProfile(
            isoCode = "AE",
            countryNameEn = "United Arab Emirates",
            countryNamePl = "Zjednoczone Emiraty Arabskie",
            governingLawEn = "UAE Federal Decree-Law No. 34/2021 (Cybercrimes), TDRA Guidelines & UAE PDPL",
            governingLawPl = "Dekret Federalny ZEA nr 34/2021 (Cyberprzestępczość), wytyczne TDRA i ustawa PDPL ZEA",
            vpnRestricted = false,
            onionObfuscatedRestricted = true,
            intruderCameraConsentRequired = true,
            cloudBillingRestricted = false,
            restrictedFeaturesEn = listOf(
                "RESTRICTED BY LOCAL LAW: Obfuscated VPN bypass servers and Onion-over-VPN routing are disabled under UAE TDRA telecommunications rules. Standard corporate/privacy VPN usage must comply with UAE law."
            ),
            restrictedFeaturesPl = listOf(
                "OGRANICZONE PRZEZ PRAWO LOKALNE: Serwery maskujące (Obfuscated) oraz routing Onion-over-VPN są zablokowane zgodnie z przepisami TDRA ZEA."
            ),
            legalSummaryEn = "Obfuscation and Onion routing are automatically restricted in the UAE to comply with Federal Decree-Law No. 34/2021.",
            legalSummaryPl = "Maskowanie ruchu i routing Onion są automatycznie ograniczone w ZEA zgodnie z lokalnym prawem telekomunikacyjnym."
        ),
        CountryLegalProfile(
            isoCode = "RU",
            countryNameEn = "Russia",
            countryNamePl = "Rosja",
            governingLawEn = "Federal Law No. 152-FZ (Personal Data), Federal Law No. 276-FZ (VPN Restrictions) & International Sanctions Compliance",
            governingLawPl = "Ustawa Federalna nr 152-FZ, Ustawa nr 276-FZ (ograniczenia VPN) oraz międzynarodowe przepisy sankcyjne",
            vpnRestricted = true,
            onionObfuscatedRestricted = true,
            intruderCameraConsentRequired = true,
            cloudBillingRestricted = true,
            restrictedFeaturesEn = listOf(
                "RESTRICTED BY LAW & SANCTIONS: Consumer VPN bypass, Onion-over-VPN, and UK/EU cross-border paid subscriptions are restricted in this jurisdiction."
            ),
            restrictedFeaturesPl = listOf(
                "OGRANICZONE PRAWEM I SANKCJAMI: Obejścia VPN, Onion-over-VPN oraz płatne subskrypcje transgraniczne UK/UE są ograniczone w tej jurysdykcji."
            ),
            legalSummaryEn = "VPN tunneling and cross-border payment processing are restricted under international UK/EU export controls and local telecommunications laws.",
            legalSummaryPl = "Tunelowanie VPN oraz płatności transgraniczne są ograniczone zgodnie z międzynarodowymi przepisami eksportowymi UK/UE i prawem lokalnym."
        ),
        CountryLegalProfile(
            isoCode = "INTL",
            countryNameEn = "International (Other Countries)",
            countryNamePl = "Międzynarodowe (Inne Kraje)",
            governingLawEn = "International Cybersecurity & Data Privacy Framework (ISO/IEC 27001, OECD Privacy Guidelines & UK Law of England & Wales)",
            governingLawPl = "Międzynarodowe Standardy Cyberbezpieczeństwa i Prywatności (ISO/IEC 27001, wytyczne OECD oraz Prawo Anglii i Walii)",
            vpnRestricted = false,
            onionObfuscatedRestricted = false,
            intruderCameraConsentRequired = true,
            cloudBillingRestricted = false,
            restrictedFeaturesEn = listOf(
                "Users are responsible for verifying local encryption, VPN, and device monitoring laws in their country of residence."
            ),
            restrictedFeaturesPl = listOf(
                "Użytkownik zobowiązany jest do weryfikacji lokalnych przepisów dotyczących szyfrowania, VPN i monitoringu urządzeń w kraju zamieszkania."
            ),
            legalSummaryEn = "Governed by the laws of England and Wales ($CYBERSENTRY_COMPANY_NAME, $CYBERSENTRY_POSTAL_ADDRESS) without prejudice to mandatory local consumer protection statutes.",
            legalSummaryPl = "Podlega prawu Anglii i Walii ($CYBERSENTRY_COMPANY_NAME, $CYBERSENTRY_POSTAL_ADDRESS) z poszanowaniem bezwzględnie obowiązujących praw konsumenta w kraju zamieszkania."
        )
    )

    fun resolveCountryProfile(countryInput: String? = null): CountryLegalProfile {
        val raw = countryInput?.trim().orEmpty().ifBlank { Locale.getDefault().country }
        val upper = raw.uppercase(Locale.US)
        val euCodes = setOf("DE", "FR", "ES", "IT", "NL", "BE", "SE", "AT", "CZ", "SK", "IE", "PT", "DK", "FI", "GR", "HU", "RO", "BG", "HR", "LT", "LV", "EE", "SI", "LU", "CY", "MT")
        return when {
            upper == "GB" || upper == "UK" || upper.contains("UNITED KINGDOM") || upper.contains("WALES") || upper.contains("WIELKA BRYTANIA") ->
                supportedCountries.first { it.isoCode == "GB" }
            upper == "PL" || upper.contains("POLAND") || upper.contains("POLSKA") ->
                supportedCountries.first { it.isoCode == "PL" }
            upper == "US" || upper == "USA" || upper.contains("UNITED STATES") || upper.contains("STANY") ->
                supportedCountries.first { it.isoCode == "US" }
            upper == "CN" || upper.contains("CHINA") || upper.contains("CHINY") ->
                supportedCountries.first { it.isoCode == "CN" }
            upper == "AE" || upper == "UAE" || upper.contains("EMIRATES") || upper.contains("EMIRATY") ->
                supportedCountries.first { it.isoCode == "AE" }
            upper == "RU" || upper.contains("RUSSIA") || upper.contains("ROSJA") || upper == "BY" || upper == "KP" || upper == "IR" ->
                supportedCountries.first { it.isoCode == "RU" }
            upper == "EU" || upper in euCodes || upper.contains("EUROPEAN") || upper.contains("UNIA") ->
                supportedCountries.first { it.isoCode == "EU" }
            else -> supportedCountries.first { it.isoCode == "INTL" }
        }
    }

    fun buildCompatibilitySupportIntent(
        context: Context,
        os: TargetOsPlatform,
        country: CountryLegalProfile,
        featureName: String,
        isPl: Boolean
    ): Intent {
        val subject = if (isPl) {
            "Zgłoszenie kompatybilności / uprawnień CyberSentry (${os.displayName}, ${country.isoCode})"
        } else {
            "CyberSentry Compatibility / Permission Support Report (${os.displayName}, ${country.isoCode})"
        }
        val body = if (isPl) {
            """
            Zgłoszenie problemu z kompatybilnością lub uprawnieniami:
            • Wybrany system docelowy: ${os.displayName}
            • Wykryte urządzenie: ${getDetectedHostLabel()}
            • Kraj / Jurysdykcja: ${country.countryNamePl} (${country.isoCode})
            • Funkcja: $featureName
            • Wersja aplikacji: CyberSentry SOC v6.0 (${context.packageName})
            
            Opis występującego problemu:
            """.trimIndent()
        } else {
            """
            Compatibility or permission issue report:
            • Selected Target OS: ${os.displayName}
            • Detected Host Device: ${getDetectedHostLabel()}
            • Country / Jurisdiction: ${country.countryNameEn} (${country.isoCode})
            • Feature: $featureName
            • App Version: CyberSentry SOC v6.0 (${context.packageName})
            
            Description of the issue:
            """.trimIndent()
        }
        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$CYBERSENTRY_SUPPORT_EMAIL")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(CYBERSENTRY_SUPPORT_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
    }
}
