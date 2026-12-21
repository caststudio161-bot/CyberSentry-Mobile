package com.example.security

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LegalDocumentTemplate(
    val id: String,
    val titleEn: String,
    val titlePl: String,
    val subtitleEn: String,
    val subtitlePl: String,
    val bodyEn: String,
    val bodyPl: String,
    val includeManualDiagrams: Boolean = false
)

class LegalDocumentPdfGenerator(private val context: Context) {

    fun getAllDocuments(): List<LegalDocumentTemplate> = listOf(
        LegalDocumentTemplate(
            id = "terms_legal_responsibility",
            titleEn = "Terms, Conditions & Legal Responsibility Statement",
            titlePl = "Regulamin Świadczenia Usług i Odpowiedzialność Prawna",
            subtitleEn = "Multi-Page Master Agreement, Security Disclaimer (<100% Notice) & Jurisdiction",
            subtitlePl = "Pełny Wielostronicowy Regulamin, Zastrzeżenie Bezpieczeństwa i Warunki Użytkowania",
            bodyEn = """
                SECTION 1 — ACCEPTANCE OF TERMS & SERVICE SCOPE
                1.1 These Master Terms and Conditions govern your access to and use of the CyberSentry — Security & Network Suite for Android Mobile, iOS, Windows, and Linux Ubuntu Workstation SOC, published and operated by SyncPower Dev&IT Solutions, Llanelli, Swansea, Wales, United Kingdom (Post Only).
                1.2 By installing, activating, or signing into CyberSentry with your Google Account (Key Holder) or a provisioned Sub-Account Member profile, you agree to be bound by these Terms, the Data Protection & Privacy Policy, the Confidentiality & Device Access Agreement, and the Payment, Refund & Direct Debit Policy.
                1.3 CyberSentry provides endpoint security diagnostics, heuristic package auditing, real-time network traffic telemetry, per-app firewall rule management, AES-256-GCM local file vaulting, encrypted VPN tunneling, anti-theft remote locking/alarming, and AI-assisted security guidance.

                SECTION 2 — CRITICAL SECURITY DISCLAIMER (NO 100% PROTECTION GUARANTEE)
                2.1 EXPLICIT NOTICE: While CyberSentry incorporates industry-standard cryptographic protocols, Android OS telemetry auditing, anti-tamper protection codes, and automated threat scanning to substantially reduce cyber risk, NO cybersecurity application can guarantee 100% protection or detect 100% of all malware, zero-day kernel exploits, hardware vulnerabilities, SIM-swap attacks, or social engineering scams.
                2.2 CyberSentry acts as a defensive layer alongside — never a substitute for — official operating system security updates, strong device lock PINs/biometrics, offline backups, and safe user browsing practices.
                2.3 Diagnostic scores, radar visualizations, and AI Advisor responses are informational tools based on observable device telemetry and public threat intelligence; they do not constitute an absolute warranty of compromise-free operation.

                SECTION 3 — KEY HOLDER & SUB-ACCOUNT GOVERNANCE
                3.1 Primary account owners are designated as Key Holders and retain exclusive authority over billing, plan upgrades, Membership Keys, invoice management, and Sub-Account Member creation or revocation.
                3.2 Sub-Account Members receive restricted protection dashboards tailored to safeguarding their assigned phone or PC endpoint without access to global billing, legal overrides, or administrative destruction commands.
                3.3 You are strictly responsible for maintaining the confidentiality of your Google credentials, App Access PIN Lock, Emergency Anti-Theft PIN, and AES-256 Vault master passphrases. Lost vault passphrases cannot be recovered by SyncPower Dev & IT Solutions due to zero-knowledge encryption.

                SECTION 4 — ACCEPTABLE USE, ANTI-SPAM & REMOTE COMMANDS
                4.1 You must only deploy Find My live GPS tracking, remote sound alarms, remote screen locking, intruder camera capture, and remote vault wipe commands on devices that you lawfully own or are explicitly authorized to administer.
                4.2 Misuse of the In-App Support & Member Inbox — including transmitting malware payloads, XSS/script injections, phishing URLs, or unsolicited spam — is automatically blocked by our content security filters and may result in immediate account suspension.
                4.3 Reverse engineering, decompiling, removing holographic anti-copy strips from official PDFs, or forging Membership Keys is strictly prohibited.

                SECTION 5 — DEVICE PERMISSIONS, DEVICE ADMIN & REPAIR TOOLS
                5.1 Certain advanced defensive functions — including Android Device Administrator monitoring for invalid lock-screen PIN attempts, camera intruder capture, live GPS tracking, VPN tunnel routing, and CyberSentry Fix Tools diagnostics — require explicit user consent through Android OS permission dialogs.
                5.2 Granting Device Administrator privileges allows CyberSentry to detect unauthorized unlock failures on the phone and lock the screen on command. You may revoke Device Administrator rights at any time via Android Settings -> Security -> Device Admin Apps.

                SECTION 6 — LIMITATION OF LIABILITY & SERVICE AVAILABILITY
                6.1 To the maximum extent permitted by applicable UK and European Union law, SyncPower Dev & IT Solutions provides CyberSentry on an "as is" and "as available" basis and shall not be liable for indirect, incidental, consequential, or punitive damages, including data loss resulting from forgotten AES-256 passphrases, third-party network outages, or sophisticated external cyber intrusions.
                6.2 Nothing in these Terms excludes or limits statutory consumer rights or liability for fraud or gross negligence where exclusion is prohibited by law.

                SECTION 7 — UPDATES, TERMINATION & GOVERNING LAW
                7.1 SyncPower Dev & IT Solutions may periodically update threat signatures, diagnostic modules, and these Terms to reflect evolving security standards and legislation. The Last Updated date at the footer of each PDF page reflects the current governing revision.
                7.2 Upon account deletion or subscription termination, local encrypted files remain under your physical control while cloud Firestore metadata is purged in accordance with GDPR retention limits.
                7.3 These Terms are governed by the laws of England and Wales, without prejudice to mandatory consumer protection statutes in the user's country of residence.
            """.trimIndent(),
            bodyPl = """
                ROZDZIAŁ 1 — POSTANOWIENIA OGÓLNE I ZAKRES USŁUGI
                1.1 Niniejszy Regulamin określa zasady korzystania z pakietu bezpieczeństwa CyberSentry — Security & Network Suite (Android, iOS, Windows oraz Linux Ubuntu), wydawanego przez SyncPower Dev&IT Solutions, Llanelli, Swansea, Wales, United Kingdom (Post Only).
                1.2 Instalacja aplikacji, logowanie kontem Google (Key Holder) lub aktywacja subkonta członkowskiego (Sub-Account Member) oznacza akceptację niniejszego Regulaminu, Polityki Ochrony Danych (RODO), Polityki Poufności oraz Polityki Płatności i Zwrotów.
                1.3 CyberSentry dostarcza narzędzia diagnostyki sprzętowej, audytu zainstalowanych pakietów, monitorowania ruchu sieciowego, zapory aplikacji, lokalnego Sejfu AES-256-GCM, szyfrowanego tunelu VPN, zdalnej ochrony Anti-Theft oraz wsparcia Doradcy AI.

                ROZDZIAŁ 2 — KRYTYCZNE ZASTRZEŻENIE BEZPIECZEŃSTWA (BRAK GWARANCJI 100%)
                2.1 WAŻNA INFORMACJA PRAWNA: Mimo zastosowania zaawansowanych algorytmów kryptograficznych AES-256-GCM, analizy telemetrii systemu Android, kodów antymanipulacyjnych i automatycznego skanowania, ŻADNA aplikacja zabezpieczająca nie gwarantuje 100% ochrony ani nie wykryje 100% wszystkich zagrożeń, w tym ataków zero-day, podatności sprzętowych, przejęcia karty SIM ani socjotechniki.
                2.2 CyberSentry stanowi zaawansowaną warstwę wspomagającą, lecz nie zastępuje aktualizacji poprawek systemu operacyjnego, silnego kodu PIN/biometrii, regularnych kopii zapasowych oraz ostrożności użytkownika.
                2.3 Wskaźniki bezpieczeństwa, raporty diagnostyczne oraz sugestie AI mają charakter analityczny oparty na mierzalnej telemetrii urządzenia i nie stanowią bezwzględnej gwarancji braku ingerencji osób trzecich.

                ROZDZIAŁ 3 — KONTO KEY HOLDER I SUBKONTA CZŁONKÓW
                3.1 Główny właściciel konta (Key Holder) zarządza subskrypcją, kluczami członkowskimi (CS-MEM-XXXX), fakturami VAT oraz tworzeniem i blokowaniem subkont dla członków rodziny lub zespołu.
                3.2 Subkonta członkowskie (Members) otrzymują ograniczony panel ochrony własnego urządzenia bez dostępu do płatności, usuwania faktur oraz globalnych ustawień administracyjnych.
                3.3 Użytkownik odpowiada za bezpieczeństwo konta Google, PIN-u blokady aplikacji, PIN-u alarmowego Anti-Theft oraz haseł Sejfu AES-256. Ze względu na architekturę Zero-Knowledge, SyncPower nie ma możliwości odzyskania utraconego hasła głównego Sejfu.

                ROZDZIAŁ 4 — ZASADY UCZCIWEGO UŻYCIA, ANTY-SPAM I KOMENDY ZDALNE
                4.1 Zdalne funkcje lokalizacji GPS Find My, zdalnego alarmu dźwiękowego na podłączonym urządzeniu, blokady ekranu, rejestracji zdjęcia intruza oraz czyszczenia sejfu mogą być używane wyłącznie wobec własnych lub autoryzowanych urządzeń.
                4.2 Wbudowana Skrzynka Wsparcia i Komunikacji automatycznie filtruje i blokuje próby przesyłania złośliwych skryptów (XSS), linków phishingowych oraz spamu.
                4.3 Zabrania się usuwania paska holograficznego, fałszowania pieczęci oryginalności dokumentów PDF oraz dekompilacji aplikacji.

                ROZDZIAŁ 5 — UPRAWNIENIA SYSTEMOWE, ADMINISTRATOR URZĄDZENIA I FIX TOOLS
                5.1 Funkcje integracji z blokadą telefonu (reakcja na błędny PIN blokady ekranu), aparat wykrywania intruza, GPS Find My, VPN oraz narzędzia naprawcze CyberSentry Fix Tools wymagają świadomej zgody użytkownika w systemie Android.
                5.2 Aktywacja Administratora Urządzenia Android pozwala aplikacji wykrywać błędne próby odblokowania telefonu i uruchamiać natychmiastowy alarm. Uprawnienie to można cofnąć w każdej chwili w Ustawieniach Android -> Bezpieczeństwo.

                ROZDZIAŁ 6 — OGRANICZENIE ODPOWIEDZIALNOŚCI I DOSTĘPNOŚĆ
                6.1 W najszerszym zakresie dopuszczalnym przez prawo Wielkiej Brytanii i Unii Europejskiej aplikacja dostarczana jest w modelu „tak jak jest” (as is). Wydawca nie ponosi odpowiedzialności za szkody pośrednie wynikające z utraty hasła AES-256, awarii łączy zewnętrznych ani zaawansowanych cyberataków.
                6.2 Żadne postanowienie Regulaminu nie ogranicza bezwzględnie obowiązujących praw konsumenta.

                ROZDZIAŁ 7 — AKTUALIZACJE, ROZWIĄZANIE UMOWY I PRAWO WŁAŚCIWE
                7.1 Wydawca aktualizuje sygnatury zagrożeń oraz treść dokumentacji prawnej. Data ostatniej aktualizacji znajduje się w stopce każdej strony wygenerowanego pliku PDF.
                7.2 Po usunięciu konta metadane w chmurze Firestore są trwale kasowane zgodnie z wymogami RODO.
                7.3 Prawem właściwym jest prawo Anglii i Walii z poszanowaniem lokalnych praw konsumenta.
            """.trimIndent()
        ),
        LegalDocumentTemplate(
            id = "data_protection_privacy",
            titleEn = "Data Protection & Privacy Policy (GDPR / UK DPA)",
            titlePl = "Polityka Ochrony Danych i Prywatności (RODO / UK DPA)",
            subtitleEn = "Zero-Trust Local Cryptography, Cloud Isolation & Data Subject Rights",
            subtitlePl = "Kryptografia Zero-Trust, Izolacja Chmury i Prawa Podmiotu Danych",
            bodyEn = """
                1. DATA CONTROLLER & CONTACT
                SyncPower Dev&IT Solutions, Llanelli, Swansea, Wales, United Kingdom (Post Only) acts as the Data Controller for account metadata processed through CyberSentry. Privacy inquiries may be submitted via the In-App Support Inbox or skolawa8@gmail.com.

                2. ZERO-TRUST LOCAL ENCRYPTION (AES-256-GCM)
                All files, photos, and credentials encrypted inside the CyberSentry Vault are processed exclusively on your local hardware using AES-256-GCM authenticated encryption with PBKDF2WithHmacSHA256 derived keys and unique 96-bit initialization vectors. Plaintext files and passphrases are never transmitted to SyncPower or third-party servers.

                3. CATEGORIES OF DATA PROCESSED IN CLOUD SYNC
                When signed in with Google Credential Manager, Firebase Firestore stores strictly isolated per-UID records: account tier, billing details you voluntarily enter, registered device names/security scores, remote Find My command flags (lock/siren/wipe), logged security alerts, and tax invoice records.

                4. ZERO-PERMISSION MEDIA & LEAST-PRIVILEGE SENSORS
                CyberSentry uses the Android Photo Picker / Storage Access Framework so you never grant broad storage access. GPS location, Camera, Notifications, and Android Device Admin permissions are requested solely when you activate the respective defensive feature.

                5. DATA RETENTION & USER RIGHTS (GDPR ARTICLES 15–22)
                You maintain the right of access, rectification, portability (encrypted PDF/CSV export), restriction, and permanent erasure — including one-tap invoice deletion and full local vault shredding. All cloud collections enforce strict Firestore Zero-Trust rules binding reads and writes solely to your authenticated UID.
            """.trimIndent(),
            bodyPl = """
                1. ADMINISTRATOR DANYCH I KONTAKT
                Administratorem metadanych konta przetwarzanych w aplikacji CyberSentry jest SyncPower Dev&IT Solutions, Llanelli, Swansea, Wales, United Kingdom (Post Only). Wnioski dotyczące prywatności można składać przez Skrzynkę Wsparcia w aplikacji lub adres skolawa8@gmail.com.

                2. LOKALNE SZYFROWANIE ZERO-TRUST (AES-256-GCM)
                Wszystkie pliki, dokumenty oraz hasła umieszczone w Sejfie CyberSentry są szyfrowane wyłącznie lokalnie na Twoim urządzeniu algorytmem AES-256-GCM z derywacją klucza PBKDF2WithHmacSHA256 i losowymi wektorami 96-bit. Dane jawne nigdy nie opuszczają urządzenia.

                3. ZAKRES DANYCH W SYNCHRONIZACJI CHMUROWEJ
                Po zalogowaniu przez Google Credential Manager baza Firebase Firestore przechowuje wyłącznie dane przypisane do Twojego UID: pakiet subskrypcji, dobrowolnie podane dane fakturowe, listę chronionych urządzeń, zdalne flagi Find My (blokada/alarm), dziennik zagrożeń oraz wygenerowane faktury.

                4. ZASADA MINIMALIZACJI UPRAWNIEŃ
                Aplikacja wykorzystuje systemowy selektor plików Android bez żądania szerokiego dostępu do pamięci. Uprawnienia GPS, Kamery, Powiadomień i Administratora Urządzenia są wymagane wyłącznie po świadomym włączeniu odpowiedniej funkcji ochronnej.

                5. RETENCJA DANYCH I PRAWA UŻYTKOWNIKA (ART. 15–22 RODO)
                Przysługuje Ci pełne prawo dostępu, sprostowania, przenoszenia danych (eksport PDF/CSV) oraz trwałego usunięcia — w tym usuwania pojedynczych faktur oraz niszczenia zaszyfrowanego Sejfu. Reguły Firestore ściśle izolują każde konto użytkownika.
            """.trimIndent()
        ),
        LegalDocumentTemplate(
            id = "subscription_contract",
            titleEn = "Subscription Contract & License Agreement",
            titlePl = "Umowa Subskrypcyjna i Licencja Użytkownika",
            subtitleEn = "Key Holder Master License, Tiers, Quotas & Membership Key Verification",
            subtitlePl = "Licencja Główna Key Holder, Pakiety, Limity Urządzeń i Klucz Członkowski",
            bodyEn = """
                1. CONTRACTING PARTIES
                This Subscription Contract is concluded electronically between SyncPower Dev & IT Solutions (Licensor) and the verified primary Key Holder account owner (Licensee).

                2. LICENSE TIERS & FEATURE ENTITLEMENTS
                • Free Shield: Core antivirus package auditing, diagnostics, AES-256 local vault, and up to 2 registered endpoints.
                • Pro Shield: Expanded multi-device protection (up to 5 devices), priority cloud sync, full VPN (50+ servers), automated invoice & compliance PDF generation, and Sub-Account Member management.
                • Ultimate SOC: Up to 10 mobile and PC Workstation endpoints, dedicated IP, obfuscated VPN modes, full multi-page forensic PDF reporting, and remote Lock/Wipe orchestration.
                • Business Fleet MDM: Up to 50 company devices, unified IT Admin dashboard, compliance auditing, and OTA update deployment.

                3. AUTOMATED ACTIVATION & MEMBERSHIP KEY
                Upon verified checkout confirmation via PayPal QR, Stripe, Google Pay, or Apple Pay, CyberSentry immediately upgrades the account profile, activates tier-specific protection modules, generates a unique Membership Key (CS-MEM-XXX-XXXX-XXXX), and archives both the tax invoice PDF and license confirmation in your Account panel and In-App Inbox.

                4. SUB-ACCOUNT MEMBER DISTRIBUTION
                The Key Holder may provision restricted Sub-Account logins with unique access codes for family members or staff devices covered under the active quota.
            """.trimIndent(),
            bodyPl = """
                1. STRONY UMOWY SUBSKRYPCYJNEJ
                Niniejsza Umowa zostaje zawarta elektronicznie pomiędzy SyncPower Dev & IT Solutions (Licencjodawcą) a zweryfikowanym właścicielem konta głównego Key Holder (Licencjobiorcą).

                2. PAKIETY LICENCYJNE I ZAKRES FUNKCJI
                • Free Shield: Podstawowy audyt pakietów, diagnostyka urządzenia, lokalny Sejf AES-256 oraz ochrona do 2 urządzeń.
                • Pro Shield: Ochrona do 5 urządzeń, priorytetowa synchronizacja chmurowa, pełny VPN (50+ serwerów), automatyczne faktury PDF oraz zarządzanie subkontami członków.
                • Ultimate SOC: Do 10 telefonów i stacji roboczych PC, dedykowane IP, tryby maskowania VPN, pełne raporty wielostronicowe PDF oraz zdalny Lock/Wipe.
                • Business Fleet MDM: Do 50 urządzeń firmowych, panel IT Admin, audyty zgodności oraz zdalne wdrażanie aktualizacji OTA.

                3. AUTOMATYCZNA AKTYWACJA I KLUCZ CZŁONKOWSKI
                Po potwierdzeniu płatności (PayPal QR, Stripe, Google Pay, Apple Pay) aplikacja natychmiast aktywuje wybrane funkcje pakietu, generuje unikalny Klucz Członkowski (CS-MEM-XXX-XXXX-XXXX) oraz zapisuje fakturę PDF i potwierdzenie w zakładce Konto i Skrzynce.

                4. ZARZĄDZANIE SUBKONTAMI CZŁONKÓW
                Key Holder może generować kody dostępu i ograniczone pulpity ochronne dla członków w ramach posiadanego pakietu.
            """.trimIndent()
        ),
        LegalDocumentTemplate(
            id = "payment_refund_direct_debit",
            titleEn = "Payment, Refund & Direct Debit Policy",
            titlePl = "Polityka Płatności, Zwrotów i Polecenia Zapłaty (Direct Debit)",
            subtitleEn = "PayPal QR Checkout, VAT Invoicing, 14-Day Statutory Cooling-Off & Mandate Guarantee",
            subtitlePl = "Płatności PayPal QR, Faktury VAT, 14-dniowe Zwroty i Gwarancja Direct Debit",
            bodyEn = """
                1. AUTHORIZED PAYMENT CHANNELS
                CyberSentry accepts subscription settlements through PayPal (including verified PayPal QR code checkout), Stripe card rails, Google Pay, Apple Pay, and Direct Debit mandates where supported.

                2. INVOICE ARCHIVING & LAST 5 INVOICES CONTROL
                Every completed payment automatically generates an original VAT invoice stamped with the CyberSentry anti-copy hologram and SHA-256 verification hash. Your 5 most recent invoices remain directly accessible in Account & Billing for one-tap PDF download, email sharing, or permanent deletion.

                3. CANCELLATION & 14-DAY REFUND POLICY
                Auto-renewal may be switched off at any time prior to the renewal date without penalty. Eligible consumers retain a statutory 14-day cooling-off refund right under EU and UK consumer regulations.

                4. DIRECT DEBIT GUARANTEE
                For accounts settled via Direct Debit, advance notice is issued before any change in billing amount or cycle, and unauthorized or erroneous debits are protected under full banking refund guarantee rules.
            """.trimIndent(),
            bodyPl = """
                1. OBSŁUGIWANE KANAŁY PŁATNOŚCI
                CyberSentry obsługuje rozliczenia przez PayPal (w tym płatności kodem QR PayPal), karty Stripe, Google Pay, Apple Pay oraz polecenie zapłaty (Direct Debit).

                2. FAKTURY VAT I ZARZĄDZANIE OSTATNIMI 5 FAKTURAMI
                Każda opłacona transakcja automatycznie generuje oryginalną fakturę VAT z holograficznym paskiem antykopiującym i skrótem SHA-256. Ostatnie 5 faktur jest dostępnych bezpośrednio w zakładce Konto z możliwością pobrania PDF lub usunięcia.

                3. REZYGNACJA I 14-DNIOWE PRAWO ZWROTU
                Automatyczne odnawianie można wyłączyć w dowolnym momencie przed kolejnym okresem rozliczeniowym. Konsumentom przysługuje ustawowe 14-dniowe prawo odstąpienia i zwrotu środków zgodnie z prawem UE/UK.

                4. GWARANCJA POLECENIA ZAPŁATY (DIRECT DEBIT)
                Każda zmiana kwoty lub harmonogramu obciążenia jest zapowiadana z wyprzedzeniem wraz z pełną gwarancją zwrotu w przypadku nieprawidłowego pobrania.
            """.trimIndent()
        ),
        LegalDocumentTemplate(
            id = "confidentiality_device_access",
            titleEn = "Confidentiality & Device Access Agreement",
            titlePl = "Umowa Poufności i Dostępu do Funkcji Urządzenia",
            subtitleEn = "Runtime Permissions, Android Device Admin, CameraX Intruder Capture & Privacy Bounds",
            subtitlePl = "Uprawnienia Systemowe, Administrator Urządzenia, Kamera Intruza i Ochrona Prywatności",
            bodyEn = """
                1. CONFIDENTIALITY COMMITMENT
                SyncPower Dev & IT Solutions maintains strict technical and organizational confidentiality controls. No employee or automated cloud process can read your AES-256 local vault contents or decrypted credentials.

                2. TRANSPARENT DEVICE ACCESS MATRIX
                • Location (GPS): Activated solely when the user enables Find My Device live tracking.
                • Camera (CameraX): Activated solely for Find My live snapshot/video or Anti-Theft intruder photo capture upon unauthorized unlock failures.
                • Notifications: Used strictly for real-time scan summaries, threat alerts, and cross-device security alarms.
                • Android VPN Service: Routes traffic through the user-selected encrypted gateway only when switched ON.
                • Android Device Administrator: Enables real-time detection of wrong phone lock-screen PIN entries (onPasswordFailed) and immediate remote screen lock execution.

                3. USER REVOCATION RIGHTS
                Every runtime permission and Device Administrator grant can be reviewed and revoked directly inside Android OS Settings at any time.
            """.trimIndent(),
            bodyPl = """
                1. ZOBOWIĄZANIE DO POUFNOŚCI
                SyncPower Dev & IT Solutions stosuje rygorystyczne środki techniczne ochrony poufności. Żaden pracownik ani system serwerowy nie ma dostępu do zawartości lokalnego Sejfu AES-256 ani haseł użytkownika.

                2. MATRYCA UPRAWNIEŃ I DOSTĘPU DO URZĄDZENIA
                • Lokalizacja GPS: Używana wyłącznie po włączeniu śledzenia na żywo Find My Device.
                • Aparat (CameraX): Używany wyłącznie do zdjęć/wideo Find My oraz fotografowania intruza po błędnym kodzie PIN.
                • Powiadomienia: Wyłącznie do alertów bezpieczeństwa, wyników skanowania i zdalnych alarmów.
                • Android VPN Service: Szyfruje ruch sieciowy wyłącznie po świadomym włączeniu tunelu przez użytkownika.
                • Administrator Urządzenia Android: Pozwala wykrywać błędne wpisywanie PIN-u blokady ekranu telefonu oraz wykonywać zdalne blokowanie ekranu.

                3. PRAWO COFNIĘCIA ZGÓD
                Każde uprawnienie systemowe oraz status Administratora Urządzenia można w dowolnym momencie zmienić lub wycofać w Ustawieniach systemu Android.
            """.trimIndent()
        ),
        LegalDocumentTemplate(
            id = "network_integrated_standards",
            titleEn = "Network Integrated Standards & Security Architecture",
            titlePl = "Standardy Integracji Sieciowej i Architektura Bezpieczeństwa",
            subtitleEn = "ISO/IEC 27001 Alignment, OWASP MASVS, TLS 1.3, App Check & Anti-Spam Filtering",
            subtitlePl = "Zgodność z ISO/IEC 27001, OWASP MASVS, TLS 1.3, App Check i Filtracja Antyspamowa",
            bodyEn = """
                1. CRYPTOGRAPHIC & STORAGE STANDARDS
                CyberSentry aligns with OWASP MASVS and ISO/IEC 27001 cryptographic engineering practices: AES-256-GCM authenticated encryption, PBKDF2-HMAC-SHA256 key derivation, and hardware-backed Android security telemetry.

                2. TRANSPORT & CLOUD ATTESTATION
                All cloud synchronization (Firebase Firestore), generative advisory (Firebase AI Logic), and Have I Been Pwned k-anonymity SHA-1 prefix lookups enforce HTTPS TLS 1.2/1.3 encryption protected by Firebase App Check attestation.

                3. CROSS-DEVICE SIGNALING INTEGRITY
                Remote alarm, lock, and wipe signals between Mobile and PC Workstation endpoints are authenticated by Google UID ownership rules in Firestore so commands execute strictly on the designated remote target device.

                4. ANTI-SPAM & CONTENT SANITIZATION
                All in-app inbox communications enforce automated sanitization blocking script tags, SQL/JS injection vectors, executable payloads, and suspicious shortened URLs.
            """.trimIndent(),
            bodyPl = """
                1. STANDARDY KRYPTOGRAFICZNE I PRZECHOWYWANIA
                CyberSentry realizuje wytyczne OWASP MASVS i ISO/IEC 27001: szyfrowanie uwierzytelniane AES-256-GCM, derywację klucza PBKDF2-HMAC-SHA256 oraz weryfikację integralności systemu Android.

                2. BEZPIECZEŃSTWO TRANSMISJI I ATESTACJA CHMURY
                Cała komunikacja z Firebase Firestore, Doradcą AI (Firebase AI Logic) oraz sprawdzaniem wycieków HIBP (k-anonimowość SHA-1) odbywa się po szyfrowanym HTTPS TLS 1.2/1.3 z ochroną Firebase App Check.

                3. INTEGRALNOŚĆ KOMEND MIĘDZY URZĄDZENIAMI
                Zdalne polecenia alarmu dźwiękowego, blokady i czyszczenia między telefonem a komputerem PC są autoryzowane przez reguły Firestore UID i uruchamiane wyłącznie na wskazanym urządzeniu docelowym.

                4. FILTRACJA ANTYSPAMOWA I ANTY-XSS
                Wbudowana skrzynka automatycznie oczyszcza treść i blokuje wstrzykiwanie skryptów, złośliwe załączniki oraz podejrzane skrócone linki.
            """.trimIndent()
        ),
        LegalDocumentTemplate(
            id = "mobile_pc_user_manual",
            titleEn = "Mobile & PC Desktop Illustrated User Manual (Brochure)",
            titlePl = "Ilustrowana Instrukcja Obsługi Mobile i PC Desktop (Broszura)",
            subtitleEn = "Complete Visual Architecture Diagrams, Schematics & Feature-by-Feature Guide",
            subtitlePl = "Schematy Architektury, Diagramy Funkcji i Szczegółowy Przewodnik Konfiguracji",
            includeManualDiagrams = true,
            bodyEn = """
                CHAPTER 1 — GETTING STARTED & ACCOUNT ACTIVATION
                1. Launch CyberSentry: After the animated preloader splash, sign in with your Google Account (Key Holder) to synchronize your Mobile and PC Workstation devices securely via Firebase Zero-Trust Cloud.
                2. Configure App Access PIN Lock: Open Account & Billing -> App Access PIN Lock to set a 4–8 digit PIN guarding entry to the entire CyberSentry application.
                3. Pin the Protection Shield Widget: On the Dashboard, tap "Pin Security Shield Widget" to place the live "Protection by CyberSentry Security Shield" badge directly on your Android home screen.

                CHAPTER 2 — CONNECTING PHONE SECURITY & DEVICE ADMIN
                1. Open Diagnostics or Anti-Theft and tap "Activate Android Device Admin".
                2. Once enabled, CyberSentry links directly to your phone's lock screen: if an intruder enters wrong unlock PINs on your phone, CyberSentry automatically reacts with a loud alarm siren, high-priority notification, and intruder camera capture.
                3. Verify all runtime permissions (Notifications, Camera, GPS Location, VPN Service) using the 1-tap Permissions Hub inside Diagnostics.

                CHAPTER 3 — CROSS-DEVICE REMOTE ALARM & FIND MY DEVICE
                1. Register both your Phone and your PC Workstation under the same Google Key Holder account.
                2. In Anti-Theft -> Find My Hub, select the REMOTE target device (e.g., select your PC while controlling from your Phone).
                3. Tap "Sound Alarm" or "Remote Lock": CyberSentry transmits the signed command via Firestore so the alarm siren activates strictly ON THE TARGET REMOTE DEVICE (not on your controlling phone) until disarmed by PIN or switched off remotely.

                CHAPTER 4 — DIAGNOSTICS, FIX TOOLS & MULTI-PAGE PDF REPORTS
                1. Open Diagnostics to inspect live CPU/RAM/Battery/Storage telemetry, root/ADB checks, and installed app signatures.
                2. Run CyberSentry Fix Tools or the Interactive Terminal to repair misconfigurations, refresh threat definitions, and optimize device posture.
                3. Tap "Export Security Diagnostic Report" to download a 4-page typewriter-styled PDF with measurement charts, fault analysis, advice, and holographic anti-copy security directly into Downloads/CyberSentry_Reports.

                CHAPTER 5 — VPN, FIREWALL, AES-256 VAULT, CYBERSENTRY TV & SUB-ACCOUNTS
                • Protection & VPN: Connect encrypted tunnels, enable Kill Switch, and scan files or URLs for phishing.
                • AES-256 Vault: Encrypt private photos, documents, and credentials locally with zero-knowledge keys.
                • CyberSentry TV 24/7: Watch live open-license cybersecurity streams or connect your own HTTPS stream URL.
                • Members & Sub-Accounts: Create restricted member dashboards with unique access codes for family or team endpoints.
                • Support & Docs Inbox: Review generated invoices, legal PDFs, and send anti-spam filtered support messages.
            """.trimIndent(),
            bodyPl = """
                ROZDZIAŁ 1 — PIERWSZE URUCHOMIENIE I AKTYWACJA KONTA
                1. Uruchom CyberSentry: Po animacji startowej zaloguj się kontem Google (Key Holder), aby zsynchronizować telefon i stację roboczą PC przez chmurę Zero-Trust Firestore.
                2. Ustaw Blokadę PIN Aplikacji: W zakładce Konto -> Blokada PIN Dostępu ustaw 4–8 cyfrowy PIN chroniący uruchomienie aplikacji.
                3. Dodaj Widżet Ochrony na Ekran Główny: Na Pulpicie kliknij „Dodaj widżet Protection by CyberSentry”, aby umieścić aktywną tarczę bezpieczeństwa na pulpicie telefonu.

                ROZDZIAŁ 2 — POŁĄCZENIE Z BLOKADĄ TELEFONU I ADMINISTRATOREM URZĄDZENIA
                1. W zakładce Diagnostyka lub Anti-Theft kliknij „Aktywuj Administratora Urządzenia Android”.
                2. Po aktywacji aplikacja integruje się z blokadą ekranu telefonu: błędne wpisanie kodu PIN na ekranie blokady automatycznie uruchamia alarm dźwiękowy, powiadomienie oraz rejestrację zdjęcia intruza.
                3. W centrum uprawnień w Diagnostyce jednym kliknięciem zweryfikuj i nadaj uprawnienia Powiadomień, Aparatu, Lokalizacji GPS oraz usługi VPN.

                ROZDZIAŁ 3 — ZDALNY ALARM NA PODŁĄCZONYM URZĄDZENIU (TELEFON <-> PC)
                1. Zaloguj się tym samym kontem Google Key Holder na telefonie oraz na drugim urządzeniu / PC.
                2. W zakładce Anti-Theft -> Find My wybierz na liście ZDALNE urządzenie docelowe (oznaczone jako REMOTE).
                3. Kliknij „Alarm dźwiękowy” lub „Zdalna blokada”: komenda zostanie wysłana przez Firestore, dzięki czemu syrena uruchomi się WYŁĄCZNIE NA WSKAZANYM ZDALNYM URZĄDZENIU (a nie na telefonie, z którego wydajesz polecenie), dopóki nie zostanie wyłączona w aplikacji lub kodem PIN.

                ROZDZIAŁ 4 — DIAGNOSTYKA, FIX TOOLS I WIELOSTRONICOWE RAPORTY PDF
                1. Zakładka Diagnostyka prezentuje pomiary baterii, pamięci RAM, dysku, statusu Root/ADB i uprawnień.
                2. Uruchom narzędzia CyberSentry Fix Tools lub Terminal, aby przeprowadzić optymalizację i aktualizację baz ochrony.
                3. Kliknij „Eksportuj Raport Diagnostyczny”, aby pobrać 4-stronicowy czytelny raport PDF pismem maszynowym z wykresami pomiarowymi, opisem usterek, poradami i dziennikiem napraw prosto do folderu Pobrane (Downloads/CyberSentry_Reports).

                ROZDZIAŁ 5 — VPN, ZAPORA, SEJF AES-256, CYBERSENTRY TV I SUBKONTA
                • Ochrona i VPN: Szyfrowane tunele, Kill Switch, skaner phishingu i zapora per-aplikacja.
                • Sejf AES-256: Lokalne szyfrowanie plików i haseł bez przesyłania klucza na serwery.
                • CyberSentry TV 24/7: Transmisja wideo na żywo z ramówką oraz obsługą własnego adresu strumienia HTTPS.
                • Członkowie i Subkonta: Tworzenie subkont z ograniczonym panelem ochrony i kodami dostępu.
                • Skrzynka Wsparcia: Archiwum faktur, dokumentów PDF i bezpieczna komunikacja z filtrem anty-spam/XSS.
            """.trimIndent()
        ),
        LegalDocumentTemplate(
            id = "verify_account_authenticity",
            titleEn = "Verify Account & Application Authenticity Certificate",
            titlePl = "Certyfikat Weryfikacji Konta i Oryginalności Aplikacji",
            subtitleEn = "Official GSMA / SyncPower Dev & IT Solutions Original Software Attestation",
            subtitlePl = "Oficjalna Atestacja Oryginalności Oprogramowania SyncPower Dev & IT Solutions",
            bodyEn = """
                OFFICIAL APPLICATION AUTHENTICITY & INTEGRITY CERTIFICATE

                1. VERIFIED SOFTWARE IDENTITY
                • Application Name: CyberSentry — Security & Network Suite
                • Official Publisher: SyncPower Dev&IT Solutions, Llanelli, Swansea, Wales, United Kingdom (Post Only)
                • Android Package ID: com.aistudio.cybersentry.kxvqpm
                • Release Edition: Production v6.0 Zero-Trust Build

                2. RUNTIME INTEGRITY & ANTI-TAMPER CONTROLS
                • 60-Second Rotating Protection Code verifying active anti-tamper guard session.
                • Firebase App Check attestation protecting all cloud Firestore and Gemini AI requests.
                • Local APK signing verification and root/ADB posture telemetry.
                • Holographic anti-copy security strip and SHA-256 authenticity digest stamped on every exported PDF document.

                3. ACCOUNT VERIFICATION PROCEDURE
                Confirm your active Google Key Holder email, active Subscription Tier, and issued Membership Key inside Account & Billing. Always verify the presence of the gold SyncPower authenticity seal and SHA-256 hash on every downloaded contract, invoice, or audit report.
            """.trimIndent(),
            bodyPl = """
                OFICJALNY CERTYFIKAT ORYGINALNOŚCI APLIKACJI I KONTA

                1. ZWERYFIKOWANA TOŻSAMOŚĆ OPROGRAMOWANIA
                • Nazwa Aplikacji: CyberSentry Security & Network Suite
                • Oficjalny Wydawca: SyncPower Dev & IT Solutions (Wielka Brytania)
                • Identyfikator Pakietu Android: com.aistudio.cybersentry.kxvqpm
                • Wersja Produkcyjna: v4.0 Zero-Trust Edition

                2. MECHANIZMY INTEGRALNOŚCI I OCHRONY PRZED MANIPULACJĄ
                • 60-sekundowy rotacyjny kod ochrony weryfikujący ciągłość działania tarczy 24/7.
                • Atestacja Firebase App Check zabezpieczająca połączenia z bazą Firestore i Doradcą AI.
                • Weryfikacja podpisu pakietu, detekcja Root oraz monitorowanie trybu ADB.
                • Holograficzny pasek antykopiujący i suma kontrolna SHA-256 na każdej stronie dokumentów PDF.

                3. PROCEDURA WERYFIKACJI KONTA
                Sprawdź swój adres Google Key Holder, aktywny pakiet oraz Klucz Członkowski w zakładce Konto. Każdy oryginalny dokument PDF pobrany z aplikacji zawiera złotą pieczęć autentyczności i datę ostatniej aktualizacji.
            """.trimIndent()
        )
    )

    suspend fun generateLegalDocumentPdf(
        docTemplate: LegalDocumentTemplate,
        isPl: Boolean,
        accountEmail: String,
        membershipKey: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val pdf = PdfDocument()
            val title = if (isPl) docTemplate.titlePl else docTemplate.titleEn
            val subtitle = if (isPl) docTemplate.subtitlePl else docTemplate.subtitleEn
            val body = if (isPl) docTemplate.bodyPl else docTemplate.bodyEn
            val nowDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val nowTime = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1E293B")
                textSize = 10.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                isAntiAlias = true
            }
            val headingPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 11f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }

            // Pre-paginate wrapped lines so we know exact totalPages for "Page X of Y"
            val maxW = 515f
            val styledLines = mutableListOf<Pair<Boolean, String>>() // isHeading to text
            body.split("\n").forEach { rawLine ->
                val trimmed = rawLine.trim()
                if (trimmed.isEmpty()) {
                    styledLines.add(false to "")
                } else {
                    val isHeading = trimmed.startsWith("SECTION ") ||
                        trimmed.startsWith("ROZDZIAŁ ") ||
                        trimmed.startsWith("CHAPTER ") ||
                        trimmed.startsWith("OFFICIAL ") ||
                        trimmed.startsWith("OFICJALNY ") ||
                        (trimmed.length <= 56 && trimmed == trimmed.uppercase(Locale.US) && trimmed.any { it.isLetter() })
                    val activePaint = if (isHeading) headingPaint else bodyPaint
                    var cur = ""
                    trimmed.split(" ").forEach { w ->
                        val test = if (cur.isEmpty()) w else "$cur $w"
                        if (activePaint.measureText(test) > maxW) {
                            styledLines.add(isHeading to cur)
                            cur = w
                        } else {
                            cur = test
                        }
                    }
                    if (cur.isNotEmpty()) styledLines.add(isHeading to cur)
                }
            }

            val linesPerPage = 36
            val textPageChunks = styledLines.chunked(linesPerPage).ifEmpty { listOf(emptyList()) }
            val diagramPagesCount = if (docTemplate.includeManualDiagrams) 1 else 0
            val totalPages = textPageChunks.size + diagramPagesCount

            fun drawPageHeader(canvas: Canvas, pageNum: Int) {
                canvas.drawRect(0f, 0f, 595f, 842f, Paint().apply { color = Color.parseColor("#F8FAFC") })
                canvas.drawRect(0f, 0f, 569f, 114f, Paint().apply { color = Color.parseColor("#0D1526") })
                canvas.drawRect(0f, 110f, 569f, 114f, Paint().apply { color = Color.parseColor("#00E5FF") })

                runCatching {
                    val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.cybersentry_logo)
                    if (bmp != null) {
                        canvas.drawBitmap(bmp, null, Rect(32, 20, 74, 62), Paint(Paint.FILTER_BITMAP_FLAG))
                        bmp.recycle()
                    }
                }

                canvas.drawText(
                    "CYBERSENTRY OFFICIAL LEGAL & DOCUMENTATION",
                    86f,
                    36f,
                    Paint().apply {
                        color = Color.parseColor("#38BDF8")
                        textSize = 9.5f
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                        isAntiAlias = true
                    }
                )
                canvas.drawText(
                    title.take(48),
                    86f,
                    60f,
                    Paint().apply {
                        color = Color.WHITE
                        textSize = 14.5f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        isAntiAlias = true
                    }
                )
                canvas.drawText(
                    subtitle.take(72),
                    86f,
                    80f,
                    Paint().apply {
                        color = Color.parseColor("#CBD5E1")
                        textSize = 9.2f
                        isAntiAlias = true
                    }
                )
                canvas.drawText(
                    "Account: ${accountEmail.ifBlank { "Verified User" }}  •  Key: ${membershipKey.ifBlank { "STANDARD" }}  •  Issued: $nowTime",
                    86f,
                    98f,
                    Paint().apply {
                        color = Color.parseColor("#94A3B8")
                        textSize = 8f
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                        isAntiAlias = true
                    }
                )
            }

            // Render text pages
            textPageChunks.forEachIndexed { idx, chunk ->
                val pageNum = idx + 1
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
                val canvas = page.canvas
                drawPageHeader(canvas, pageNum)

                canvas.drawRoundRect(
                    RectF(30f, 126f, 558f, 754f),
                    8f,
                    8f,
                    Paint().apply { color = Color.WHITE }
                )
                canvas.drawRoundRect(
                    RectF(30f, 126f, 558f, 754f),
                    8f,
                    8f,
                    Paint().apply {
                        color = Color.parseColor("#CBD5E1")
                        style = Paint.Style.STROKE
                        strokeWidth = 1f
                    }
                )

                var y = 150f
                chunk.forEach { (isHeading, line) ->
                    if (line.isEmpty()) {
                        y += 8f
                    } else if (y < 742f) {
                        if (isHeading) {
                            y += 4f
                            canvas.drawRect(40f, y - 12f, 44f, y + 3f, Paint().apply { color = Color.parseColor("#0284C7") })
                            canvas.drawText(line, 50f, y, headingPaint)
                            y += 17f
                        } else {
                            canvas.drawText(line, 40f, y, bodyPaint)
                            y += 15f
                        }
                    }
                }

                PdfHologramSecurityOverlay.drawSecurityStripAndSeal(
                    context = context,
                    canvas = canvas,
                    documentSeed = "${docTemplate.id}|$accountEmail|$membershipKey|$nowTime|P$pageNum",
                    darkBackground = false,
                    pageNumber = pageNum,
                    totalPages = totalPages,
                    lastUpdatedDate = nowDate,
                    drawSeal = (pageNum == 1 || pageNum == totalPages)
                )
                pdf.finishPage(page)
            }

            // Illustrated Vector Architecture Schematics & Feature Visuals Page for User Manual PDF
            if (docTemplate.includeManualDiagrams) {
                val diagPageNum = totalPages
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, diagPageNum).create())
                val canvas = page.canvas
                drawPageHeader(canvas, diagPageNum)
                drawManualVisualSchematicsPage(canvas, isPl)
                PdfHologramSecurityOverlay.drawSecurityStripAndSeal(
                    context = context,
                    canvas = canvas,
                    documentSeed = "${docTemplate.id}|SCHEMATICS|$nowTime|P$diagPageNum",
                    darkBackground = false,
                    pageNumber = diagPageNum,
                    totalPages = totalPages,
                    lastUpdatedDate = nowDate,
                    drawSeal = true
                )
                pdf.finishPage(page)
            }

            val fileName = "CyberSentry_${docTemplate.id}_${System.currentTimeMillis()}.pdf"
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { pdf.writeTo(it) }
            pdf.close()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/CyberSentry_Legal")
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)?.let { dlUri ->
                        context.contentResolver.openOutputStream(dlUri)?.use { out ->
                            cacheFile.inputStream().use { it.copyTo(out) }
                        }
                        context.contentResolver.update(dlUri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
                    }
                }
            } else {
                runCatching {
                    val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "CyberSentry_Legal")
                    dir.mkdirs()
                    cacheFile.copyTo(File(dir, fileName), overwrite = true)
                }
            }

            val providerUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
            Result.success(providerUri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawManualVisualSchematicsPage(canvas: Canvas, isPl: Boolean) {
        val boxFill = Paint().apply { color = Color.WHITE }
        val boxStroke = Paint().apply {
            color = Color.parseColor("#0284C7")
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        val arrowPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            strokeWidth = 1.6f
            isAntiAlias = true
        }
        val titlePaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        val nodeTitle = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.2f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        val nodeSub = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 8f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }

        // Section A: Zero-Trust Mobile <-> PC Architecture Flowchart
        var y = 132f
        canvas.drawText(
            if (isPl) "SCHEMAT 1: ARCHITEKTURA ZERO-TRUST MOBILE <-> PC I CHMURA"
            else "DIAGRAM 1: ZERO-TRUST MOBILE <-> PC ECOSYSTEM ARCHITECTURE",
            36f,
            y,
            titlePaint
        )
        y += 14f

        fun drawBox(left: Float, top: Float, right: Float, bottom: Float, accentHex: String, t1: String, t2: String) {
            canvas.drawRoundRect(RectF(left, top, right, bottom), 8f, 8f, boxFill)
            canvas.drawRoundRect(RectF(left, top, right, bottom), 8f, 8f, Paint(boxStroke).apply { color = Color.parseColor(accentHex) })
            canvas.drawRect(left, top, right, top + 6f, Paint().apply { color = Color.parseColor(accentHex) })
            canvas.drawText(t1, left + 8f, top + 24f, nodeTitle)
            canvas.drawText(t2, left + 8f, top + 38f, nodeSub)
        }

        drawBox(36f, y, 192f, y + 54f, "#0284C7", "ANDROID MOBILE", "Key Holder / Shield")
        drawBox(218f, y, 374f, y + 54f, "#7C3AED", "FIRESTORE CLOUD", "UID Zero-Trust Sync")
        drawBox(400f, y, 554f, y + 54f, "#059669", "PC WORKSTATION", "Remote Target SOC")

        // Connecting arrows between nodes
        canvas.drawLine(192f, y + 27f, 218f, y + 27f, arrowPaint)
        canvas.drawLine(374f, y + 27f, 400f, y + 27f, arrowPaint)
        canvas.drawText("▶", 210f, y + 30f, nodeTitle)
        canvas.drawText("▶", 392f, y + 30f, nodeTitle)

        y += 72f
        drawBox(36f, y, 192f, y + 54f, "#0D9488", "AES-256 VAULT", "Local PBKDF2 Keys")
        drawBox(218f, y, 374f, y + 54f, "#D97706", "VPN & FIREWALL", "Encrypted DNS/Tunnel")
        drawBox(400f, y, 554f, y + 54f, "#DC2626", "REMOTE ALARM", "Rings ONLY Target")

        canvas.drawLine(114f, y - 18f, 114f, y, arrowPaint)
        canvas.drawLine(296f, y - 18f, 296f, y, arrowPaint)
        canvas.drawLine(477f, y - 18f, 477f, y, arrowPaint)

        // Section B: Phone Lock-Screen Intruder Pipeline
        y += 82f
        canvas.drawText(
            if (isPl) "SCHEMAT 2: REAKCJA NA BŁĘDNY PIN BLOKADY TELEFONU (DEVICE ADMIN)"
            else "DIAGRAM 2: PHONE LOCK-SCREEN WRONG PIN -> ALARM & PHOTO FLOW",
            36f,
            y,
            titlePaint
        )
        y += 14f

        drawBox(36f, y, 160f, y + 50f, "#DC2626", "1. WRONG PIN", "OS Lock Failure")
        drawBox(176f, y, 300f, y + 50f, "#D97706", "2. DEVICE ADMIN", "onPasswordFailed()")
        drawBox(316f, y, 434f, y + 50f, "#7C3AED", "3. SIREN + CAM", "Alert + Photo Log")
        drawBox(450f, y, 554f, y + 50f, "#059669", "4. PIN DISARM", "Emergency Unlock")

        canvas.drawLine(160f, y + 25f, 176f, y + 25f, arrowPaint)
        canvas.drawLine(300f, y + 25f, 316f, y + 25f, arrowPaint)
        canvas.drawLine(434f, y + 25f, 450f, y + 25f, arrowPaint)

        // Section C: Branded Module Visual Cards with Embedded App Logos
        y += 78f
        canvas.drawText(
            if (isPl) "SCHEMAT 3: PRZEGLĄD GŁÓWNYCH MODUŁÓW I WIDŻETU OCHRONY"
            else "DIAGRAM 3: CORE MODULES & PROTECTION SHIELD WIDGET OVERVIEW",
            36f,
            y,
            titlePaint
        )
        y += 14f

        val moduleCards = listOf(
            Triple(R.drawable.cybersentry_logo, "Protection Shield Widget", if (isPl) "Widżet ekranu głównego: status 24/7 i indeks" else "Home Screen Widget: Live 24/7 Shield & Score"),
            Triple(R.drawable.ic_cyberdiscovery_logo, "CyberDiscover & Fix Tools", if (isPl) "Audyt HTTPS, diagnostyka, naprawa i raport PDF" else "HTTPS Check, Diagnostics, Fix Tools & PDF"),
            Triple(R.drawable.ic_cybersentry_tv_logo, "CyberSentry TV 24/7", if (isPl) "Transmisja edukacyjna na żywo + własny URL" else "24/7 Live Security Broadcast + Custom Stream")
        )
        moduleCards.forEach { (resId, mTitle, mDesc) ->
            canvas.drawRoundRect(RectF(36f, y, 554f, y + 58f), 8f, 8f, boxFill)
            canvas.drawRoundRect(RectF(36f, y, 554f, y + 58f), 8f, 8f, Paint().apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            })
            runCatching {
                val bmp = BitmapFactory.decodeResource(context.resources, resId)
                if (bmp != null) {
                    canvas.drawBitmap(bmp, null, Rect(46, (y + 8).toInt(), 88, (y + 50).toInt()), Paint(Paint.FILTER_BITMAP_FLAG))
                    bmp.recycle()
                }
            }
            canvas.drawText(mTitle, 102f, y + 25f, titlePaint)
            canvas.drawText(mDesc, 102f, y + 43f, nodeSub)
            y += 66f
        }
    }

    fun buildSharePdfIntent(uri: Uri, title: String, accountEmail: String = ""): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            val recipients = buildList {
                add(com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL)
                if (accountEmail.isNotBlank() && !accountEmail.equals(com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL, ignoreCase = true)) {
                    add(accountEmail.trim())
                }
            }.toTypedArray()
            putExtra(Intent.EXTRA_EMAIL, recipients)
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "CyberSentry Official Document & Contract: $title")
            putExtra(
                Intent.EXTRA_TEXT,
                "Attached is the official CyberSentry SOC v6.0 holographic PDF document ($title).\n" +
                    "Account: ${accountEmail.ifBlank { "Verified Account" }}\n" +
                    "Support & Compliance Desk: ${com.example.data.model.CYBERSENTRY_SUPPORT_EMAIL}"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
}
