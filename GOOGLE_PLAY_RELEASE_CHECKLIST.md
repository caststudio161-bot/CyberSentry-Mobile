# CyberSentry — Google Play Store Release Checklist (v17.0 / build 17)

## 1. Completed Code & Security Hardening
- **Application ID:** `com.aistudio.cybersentry.kxvqpm` (`targetSdk = 36`, `minSdk = 24`, `versionCode = 17`, `versionName = "17.0"`)
- **Android VPN Removal:** The Play build no longer includes `VpnService`, its manifest declaration, or VPN screens. Keep VPN out of the Play listing and content declarations for this Android app.
- **App Title Policy:** `CyberSentry` (11 chars, ≤ 30, no emojis, no ALL CAPS, no promotional buzzwords)
- **Transport Security:** `android:usesCleartextTraffic="false"` + strict HTTPS-only `res/xml/network_security_config.xml`
- **WebView Hardening:** Forced HTTPS upgrade, `allowFileAccess = false`, `allowContentAccess = false`, `mixedContentMode = MIXED_CONTENT_NEVER_ALLOW`, non-HTTPS navigation blocked (`file://`, `content://`, `javascript:`), geolocation denied
- **Backup Hygiene:** `android:allowBackup="false"` + zero-trust exclusions in `backup_rules.xml` & `data_extraction_rules.xml`
- **Zero-Permission Media / Files:** Uses Android Photo Picker / SAF (`OpenDocument`) — no `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `MANAGE_EXTERNAL_STORAGE`, `QUERY_ALL_PACKAGES`, or `REQUEST_INSTALL_PACKAGES`
- **Scoped Bluetooth / Wi-Fi Permissions:** `BLUETOOTH_SCAN` and `NEARBY_WIFI_DEVICES` scoped with `neverForLocation`; legacy Bluetooth capped at `maxSdkVersion="30"`
- **No Dynamic Code Loading (DCL):** External firmware/scripts are never silently executed or flashed
- **Foreground Services:** `CyberSentryGuardService` declares `android:foregroundServiceType="dataSync"` and `android:exported="false"`
- **Firebase & Auth:** Google Sign-In (`GetSignInWithGoogleOption`) exclusively; zero anonymous/password auth; Firebase AI Logic + App Check (`recaptcha_site_key` configured); zero-trust `firestore.rules`
- **Release Minification Prep:** Complete `app/proguard-rules.pro` rules for Firestore models, Firebase AI, Credential Manager, Media3, and Manifest components

## 2. Manual Steps Required in Google Play Console Before Publishing
1. **Upload Keystore (Play App Signing):** Generate/upload your production `my-upload-key.jks` via AI Studio / Play Console and provide `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` secrets when generating the signed `.aab` bundle.
2. **Release SHA-1 / SHA-256:** Register the Play App Signing certificate SHA-1 and SHA-256 fingerprints in Firebase Console (`gen-lang-client-0022109366`) so Google Sign-In works in production.
3. **Privacy Policy URL:** Publish and enter `https://cybersentry.ai.studio/privacy` (matching Data Controller `SyncPower Dev&IT Solutions`, support `skolawa8@gmail.com`).
4. **Data Safety Form:** Declare: Account info (Google Sign-In email/name), Optional billing metadata entered by user, Device diagnostics/security score, Optional foreground GPS location (only when user enables Anti-Theft / Family Safe Zone), Optional Camera (only for Intruder Snapshot / QR). All transmitted over HTTPS and encrypted at rest.
5. **Sensitive API Declarations:**
   - **Device Admin (`CyberSentryDeviceAdminReceiver`):** Declare strictly `watch-login` and `force-lock` for Anti-Theft intruder protection.
   - **Foreground Service (`dataSync`):** Include brief video showing user-initiated Guard active status notification.
6. **Account Deletion Requirement:** Ensure users can request deletion from Profile / Web (`https://cybersentry.ai.studio/profile`) — required by Google Play for apps with accounts.
7. **Target API 36 Check:** Build signed App Bundle (`.aab`) and upload first to **Internal Testing** track to verify Play Pre-Launch Report across devices.
8. **Developer Account Requirement:** Update the Play Store listing, selected category, and app-content declarations to match the Android app without VPN functionality. If Play Console still classifies the app type as organization-only, the account requirement cannot be changed in code; publish through an eligible organization account or transfer the app.
