// Content resources for CyberDiscover browser settings and legal documentation.
// Language-aware: returns English by default, Polish when app/profile language is "pl".
// CyberDiscover is part of CyberSentry Mobile / Desktop Security and Service Network
// Owner: SyncPower Dev & IT Solutions, UK.

export const DISCOVER_LEGAL_KEYS = [
  "terms",
  "privacy",
  "rules",
  "regulations",
  "data_protection",
  "zero_trust",
  "eula",
  "licences"
];

export const DISCOVER_SECTION_KEYS = [
  "home",
  "data",
  "privacy",
  "search",
  "notifications",
  "media",
  "downloads",
  "appearance",
  "tabs",
  "cast",
  "device",
  "extensions",
  "language",
  "help"
];

const EN = {
  menu: [
    { key: "home", title: "Start page", subtitle: "Speed dial, news, wallpapers & themes" },
    { key: "data", title: "User data", subtitle: "Sync & backup, autofill, passwords & bookmarks" },
    { key: "privacy", title: "Privacy & security", subtitle: "Fraud shield, ad blocker, cookies & sandbox" },
    { key: "search", title: "Search", subtitle: "CyberDiscovery Browse AI, default search engine" },
    { key: "notifications", title: "Notifications", subtitle: "Security threats, news & system updates" },
    { key: "media", title: "Media & video", subtitle: "YouTube Turbo Enhancer, ad-free player, audio" },
    { key: "downloads", title: "Downloads", subtitle: "Concurrent downloads, antivirus file scanner" },
    { key: "appearance", title: "Appearance", subtitle: "OLED Dark Matrix, night mode, data saver, tab strip" },
    { key: "tabs", title: "Tabs & bookmarks", subtitle: "Tab session restore, sync, cloud bookmarks" },
    { key: "cast", title: "Cast to screen", subtitle: "Send page to TV, second phone or wireless screen" },
    { key: "device", title: "Device & Viewport Mode", subtitle: "Phone vs PC/Laptop adaptation, layout, scaling" },
    { key: "extensions", title: "CyberDiscovery Web Extensions", subtitle: "Add-ons store, YouTube & Amazon scripts, tools" },
    { key: "language", title: "Language", subtitle: "Browser interface language & locale" },
    { key: "help", title: "Help & feedback", subtitle: "FAQ, diagnostic self-test, report scam, support" },
  ],
  sections: {
    home: {
      title: "Start page",
      intro: "Customize your CyberDiscovery Browse home screen. Pick high-definition wallpapers, arrange quick-launch site tiles, and configure widgets.",
      points: [
        "Select animated galaxy or custom gradient desktop wallpapers",
        "Add, edit and organize speed-dial favorite site tiles",
        "Display live weather radar and real-time security status",
        "Configured settings are remembered on this device"
      ],
    },
    data: {
      title: "User data",
      intro: "Manage local data storage, cloud synchronization with your CyberSentry account, and offline backups.",
      points: [
        "Encrypted transit and storage using AES-256 standards",
        "Export bookmarks and settings as standard JSON backups",
        "Import bookmarks from HTML or browser backup files",
        "Passwords and autofill details remain on-device by default"
      ],
    },
    privacy: {
      title: "Privacy & security",
      intro: "Control how websites track you and configure the multi-layered CyberSentry defense engine.",
      points: [
        "Active Anti-Fraud & Scam Shield prevents phishing and deceptive domains",
        "AdShield strips tracking query parameters and telemetry cookies",
        "Third-party tracking cookies blocked by default",
        "VPN tunnel masks IP and encrypts DNS queries via DNS-over-HTTPS",
        "Automatic file sandboxing and quarantine before execution"
      ],
    },
    search: {
      title: "Search",
      intro: "Select your preferred default search engine and manage search history indexing.",
      points: [
        "Default engine: CyberDiscovery Browse Search (AI-assisted web intelligence)",
        "Support for Google, Bing, DuckDuckGo and Ecosia",
        "On-device search history with instant 1-click clearance",
        "Real-time safety verification badges for every search result"
      ],
    },
    notifications: {
      title: "Notifications",
      intro: "Decide which sites may send push notifications and configure critical cyber-security alerts.",
      points: [
        "High-priority scam and fraudulent link warnings are always active",
        "Granular website push permissions",
        "Silent browsing mode during presentations or media playback",
        "Daily intelligence digest of detected web threats"
      ],
    },
    media: {
      title: "Media & video",
      intro: "Playback and media enhancement controls for YouTube, streaming video, and protected content.",
      points: [
        "YouTube Video Turbo Enhancer: ad-free playback and sponsor skipping",
        "Privacy-enhanced youtube-nocookie embedding",
        "Background audio playback when switching tabs",
        "Playback speed control up to 2.5x with audio pitch correction",
        "Video sniffer tool for direct stream analysis"
      ],
    },
    downloads: {
      title: "Downloads",
      intro: "Manage download queues, storage directories, and automated antivirus inspection.",
      points: [
        "Up to 5 concurrent accelerated download threads",
        "Automated antivirus scanner scans files before saving to storage",
        "Heuristic warning for suspicious executables (.exe, .scr, .apk)",
        "Direct export and sharing of downloaded files"
      ],
    },
    appearance: {
      title: "Appearance",
      intro: "Customize the browser aesthetic, themes, text readability, and layout density.",
      points: [
        "Dark Matrix OLED Theme Inverter for low-light browsing",
        "Data Saver optimizes image resolution and limits background video buffers",
        "Dynamic tab strip under address bar can be toggled on or off",
        "Scalable typography and high-contrast accessibility mode"
      ],
    },
    tabs: {
      title: "Tabs & bookmarks",
      intro: "Manage multi-tab sessions, bookmark tree hierarchy, and cross-device open tab synchronization.",
      points: [
        "Open unlimited tabs with intelligent memory unloading for idle tabs",
        "Restore previous browsing session upon restart",
        "Star shortcut in address bar saves bookmarks instantly",
        "Cloud tab synchronization with paired mobile and desktop agents"
      ],
    },
    cast: {
      title: "Cast to screen",
      intro: "Stream web pages, video content, and presentations to external displays, smart TVs, or mobile devices.",
      points: [
        "Cast to screen, Smart TV, or paired secondary phone",
        "Uses standard Presentation API with low-latency encoding",
        "Requires CyberSentry agent running on the target device"
      ],
    },
    device: {
      title: "Device & Viewport Mode",
      intro: "Configure how CyberDiscovery Browse adapts its interface to mobile phones versus laptop and desktop PC monitors.",
      points: [
        "Automatic hardware detection of Phone vs PC/Laptop",
        "Full-width desktop mode utilizes 100% of PC monitor space",
        "Compact mobile mode optimized for single-handed touchscreen use",
        "Hardware GPU acceleration toggle for high-framerate rendering"
      ],
    },
    extensions: {
      title: "CyberDiscovery Web Extensions",
      intro: "Curated add-ons package to expand browser security, shopping smarts, and multimedia capabilities.",
      points: [
        "CyberSentry Anti-Fraud & Scam Shield",
        "YouTube Video Turbo Enhancer",
        "Amazon & Smart Shopper Radar (price monitor & fake review detector)",
        "NoTrack Ghost Privacy & Cookie Guard",
        "Dark Matrix OLED Theme Inverter"
      ],
    },
    language: {
      title: "Language",
      intro: "Choose the interface language for the CyberDiscovery browser. English is the default international language.",
      points: [
        "English is the default system language",
        "Supports Polish, German, Spanish, French and Ukrainian",
        "Immediate interface update without browser restart",
        "Saved to local device preferences and cloud account"
      ],
    },
    help: {
      title: "Help & feedback",
      intro: "Access diagnostics, security FAQ, scam reporting form, and official SyncPower UK technical support.",
      points: [
        "Run integrated browser self-test and connectivity check",
        "Report deceptive or malicious websites directly to SyncPower Security Labs",
        "Frequently asked questions and troubleshooting guides",
        "Direct contact with Dev & IT Solutions support engineers"
      ],
    },
  },
  legal: {
    terms: {
      title: "Terms and Conditions of Use",
      subtitle: "Legal Agreement for CyberDiscovery Browse Web Browser",
      lastUpdated: "September 2026",
      body: [
        "1. ACCEPTANCE OF TERMS: These Terms and Conditions constitute a legally binding agreement between you and SyncPower Dev & IT Solutions, registered in the United Kingdom, governing your access to and use of the CyberDiscovery Browse browser, an integral part of the CyberSentry Mobile/Desktop Security and Service Network.",
        "2. LICENSE GRANT: SyncPower grants you a personal, non-exclusive, non-transferable, revocable license to use CyberDiscovery Browse strictly in accordance with these Terms. You agree to use the software solely for legitimate web exploration, productivity, communication, and secure browsing.",
        "3. PERMITTED & PROHIBITED CONDUCT: You agree not to: (a) reverse-engineer, decompile, or disassemble any proprietary component of CyberDiscovery Browse; (b) attempt to circumvent security filters, Fraud Shield mechanisms, or authentication barriers; (c) use the browser to transmit malicious software, automated scraping bots, or engage in denial-of-service attacks; (d) misrepresent your identity or impersonate any person or entity.",
        "4. THIRD-PARTY CONTENT & WEBSITES: CyberDiscovery Browse provides tools to navigate public internet domains. SyncPower does not own, endorse, or assume responsibility for content hosted on third-party websites accessed through the browser (including YouTube, Amazon, Google, or any external merchant). Your interactions with third-party sites are governed exclusively by their respective terms of service.",
        "5. DISCLAIMER OF WARRANTIES: CyberDiscovery Browse is provided on an 'AS IS' and 'AS AVAILABLE' basis without warranties of any kind, whether express or implied, including merchantability, fitness for a particular purpose, or non-infringement. While our Fraud Shield and AdShield actively block recognized threats, no software can guarantee 100% detection of zero-day vulnerabilities.",
        "6. LIMITATION OF LIABILITY: In no event shall SyncPower Dev & IT Solutions, its directors, employees, or partners be liable for indirect, incidental, special, punitive, or consequential damages resulting from your use of or inability to use the browser, data loss, or unauthorized access to your transmissions.",
        "7. GOVERNING LAW & JURISDICTION: These Terms shall be governed by and construed in accordance with the laws of England and Wales. Any disputes arising hereunder shall be subject to the exclusive jurisdiction of the courts of England and Wales."
      ]
    },
    privacy: {
      title: "Privacy Policy & Cookie Statement",
      subtitle: "Zero-Tracking Architecture & Data Transparency",
      lastUpdated: "September 2026",
      body: [
        "1. OUR PRIVACY COMMITMENT: CyberDiscovery Browse was engineered with privacy by design. We believe user browsing activity is private property. Unlike conventional commercial browsers, CyberDiscovery Browse does not sell, lease, or monetize your search history, bookmarks, or web traffic profiles to ad brokers or third-party networks.",
        "2. DATA PROCESSED LOCALLY ON-DEVICE: Your browsing history, cached web files, speed-dial preferences, and active tab states are stored locally on your device in secure sandboxed storage. You can purge this data at any time with a single click in the Privacy settings.",
        "3. CLOUD SYNC & ENCRYPTION: If you enable Sync with your CyberSentry account, your bookmarks and preferences are encrypted in transit using TLS 1.3 and stored in encrypted form using AES-256. Only authenticated sessions under your account credentials can decrypt this information.",
        "4. ANTI-TRACKER & COOKIE ISOLATION: CyberDiscovery Browse actively blocks over 15,000 known tracking domains (including Google Syndication, Facebook Pixel, Criteo, ByteDance, and telemetry beacons). When you navigate to web pages, invasive tracking parameters (such as fbclid, gclid, utm_source, utm_medium, and click identifiers) are stripped from the URL automatically.",
        "5. TELEMETRY & SECURITY LOGS: When the Fraud Shield detects a malicious domain, a cryptographic hash of the URL domain may be transmitted to SyncPower Security Labs to update threat signatures. No personal identifiers or payload content are included in threat telemetry.",
        "6. YOUR RIGHTS: Under GDPR and the UK Data Protection Act, you have the right to access, rectify, port, or erase your synchronized data. Inquiries regarding data processing may be submitted directly to our Data Protection Officer at privacy@syncpower.co.uk."
      ]
    },
    rules: {
      title: "Rules of Use & Community Standards",
      subtitle: "Operational Guidelines for Secure Exploration",
      lastUpdated: "September 2026",
      body: [
        "1. ETHICAL EXPLORATION: CyberDiscovery Browse is built for safe, authorized internet exploration. Users must respect copyright laws, intellectual property rights, and fair usage guidelines of websites visited.",
        "2. SECURITY INTEGRITY: Users must not use CyberDiscovery's proxy or extension features to conduct penetration testing, vulnerability scanning, or automated stress-testing on external networks without explicit written consent from the target domain owners.",
        "3. SCAM & PHISHING REPORTING: If you encounter a fraudulent website, financial scam, or phishing page that was not automatically quarantined by the Fraud Shield, you are encouraged to submit it via the 'Report Scam' tool in the Help menu to protect the global CyberSentry user network.",
        "4. COMPLIANCE WITH LOCAL REGULATIONS: Users are solely responsible for ensuring that their browsing activities comply with the statutory regulations and telecommunications laws of their jurisdiction."
      ]
    },
    regulations: {
      title: "Browser Operational Regulations",
      subtitle: "Technical Policies & Standards for Network Traffic",
      lastUpdated: "September 2026",
      body: [
        "1. DNS-OVER-HTTPS (DoH) MANDATE: All domain name resolution queries routed through CyberDiscovery Browse utilize encrypted DoH endpoints to prevent DNS hijacking, ISP snooping, and man-in-the-middle manipulation.",
        "2. SANDBOXED EXECUTION: External web pages embedded in CyberDiscovery are sandboxed with restricted privilege flags (allow-scripts, allow-same-origin, allow-forms, allow-popups). Direct access to local filesystem APIs, system camera, and microphone requires explicit user consent per origin.",
        "3. INCIDENT RESPONSE: If a critical vulnerability or rogue extension behavior is detected, SyncPower reserves the right to remotely disable the affected module or push hotfix definitions to protect connected devices."
      ]
    },
    data_protection: {
      title: "Data Protection & GDPR / UK DPA Compliance",
      subtitle: "Statutory Compliance with European & UK Privacy Directives",
      lastUpdated: "September 2026",
      body: [
        "1. DATA CONTROLLER IDENTIFICATION: The data controller for CyberDiscovery Browse is SyncPower Dev & IT Solutions, operating under company registration in the United Kingdom. Contact: dpo@syncpower.co.uk.",
        "2. LEGAL BASIS FOR PROCESSING (GDPR ART. 6): Personal data (such as account credentials, IP address for VPN tunneling, and subscription tier) is processed strictly for the performance of the service contract (Art. 6(1)(b)) and legitimate interests in maintaining network security (Art. 6(1)(f)).",
        "3. DATA MINIMIZATION (ART. 5): We practice strict data minimization. Unauthenticated local browsing does not generate server-side identifiable logs. Cached cookies and session artifacts are confined to the browser's isolated local partition.",
        "4. INTERNATIONAL TRANSFERS: Where data is processed across borders (e.g. European and UK VPN relay nodes), processing is safeguarded by Standard Contractual Clauses (SCCs) and high-grade cryptographic encryption adhering to GDPR Chapter V standards.",
        "5. EXERCISE OF RIGHTS: You may exercise your right to access (Art. 15), rectification (Art. 16), erasure ('Right to be Forgotten' - Art. 17), restriction of processing (Art. 18), and data portability (Art. 20) directly within the CyberDiscover Settings or by contacting our Data Protection Officer."
      ]
    },
    zero_trust: {
      title: "Zero-Trust Architecture & Limited Trust Policy",
      subtitle: "The Principle of Continual Verification for CyberDiscovery",
      lastUpdated: "September 2026",
      body: [
        "1. THE ZERO-TRUST FOUNDATION: CyberDiscovery Browse operates under the uncompromising security maxim: 'Never Trust, Always Verify'. In an era of rampant supply-chain compromises, credential stuffings, and dynamic deceptive domains, no external website is granted automatic trusted status based on reputation alone.",
        "2. DYNAMIC HEURISTIC SCORING: Every URL entered or navigated to undergoes immediate real-time heuristic scoring. The CyberSentry engine inspects the domain for typosquatting variations (e.g., arnazon instead of amazon), suspicious low-reputation top-level domains (.top, .buzz, .click), deceptive login subdomains, and punycode/IDN homograph spoofing.",
        "3. ISOLATED QUARANTINE: If a link is identified as high risk or confirmed fraud, the browser enforces an automatic quarantine barrier (Fraud Warning Interstitial), neutralizing all script execution, cookie access, and payment collection until the user reviews the detected risk score.",
        "4. EXTENSION LEAST PRIVILEGE: All add-ons within the CyberDiscovery Web Extensions package operate under the principle of least privilege. Extensions are restricted from reading credentials, session tokens, or modifying cross-origin frames without isolated containment.",
        "5. CONTINUOUS CRYPTOGRAPHIC AUDITING: Active sessions continually audit the TLS/SSL certificate status, cipher strength, and Certificate Transparency (CT) logs to ensure you are never subjected to fraudulent SSL interception."
      ]
    },
    eula: {
      title: "End-User License Agreement (EULA)",
      subtitle: "Software License for CyberDiscovery Browse",
      lastUpdated: "September 2026",
      body: [
        "1. This End-User License Agreement ('EULA') is a legal agreement between you and SyncPower Dev & IT Solutions, UK for the CyberDiscovery Browse browser.",
        "2. The software is licensed, not sold. SyncPower retains all ownership rights, patents, copyrights, and intellectual property embodied within CyberDiscovery Browse.",
        "3. You may not distribute, lease, reverse-engineer, or create derivative works from this software without express written authorization from SyncPower Dev & IT Solutions, UK."
      ]
    },
    licences: {
      title: "Third-Party Licences & Open-Source Disclosures",
      subtitle: "Attribution and Notices for Open-Source Components",
      lastUpdated: "September 2026",
      body: [
        "CyberDiscovery Browse is built utilizing industry-leading open-source libraries and frameworks. We gratefully acknowledge the contributions of the open-source community:",
        "• React (MIT License) - Meta Platforms, Inc.",
        "• Vite (MIT License) - Evan You & Vite Contributors",
        "• Tailwind CSS (MIT License) - Tailwind Labs, Inc.",
        "• Lucide Icons (ISC License) - Lucide Contributors",
        "• Leaflet (BSD-2-Clause) - Vladimir Agafonkin & Contributors",
        "• Recharts (MIT License) - Recharts Group",
        "Complete licensing texts and source disclosures are maintained and available upon request from SyncPower Dev & IT Solutions, UK."
      ]
    }
  },
  about: {
    owner: "Owner: SyncPower Dev & IT Solutions, UK",
    network: "Part of CyberSentry Mobile/Desktop Security and Service Network",
    copyright: "Copyright 2024-2026 CyberSentry by SyncPower Dev&IT Solutions All Rights Reserved",
    tagline: "Explore More and Safe!"
  }
};

const PL = {
  menu: [
    { key: "home", title: "Strona startowa", subtitle: "Szybkie wybieranie, tapety, aktualności i motywy" },
    { key: "data", title: "Dane użytkownika", subtitle: "Synchronizacja, kopie zapasowe, hasła i zakładki" },
    { key: "privacy", title: "Prywatność i bezpieczeństwo", subtitle: "Tarcza fraud, blokada reklam, ciasteczka i sandbox" },
    { key: "search", title: "Szukaj", subtitle: "CyberDiscovery Browse AI, domyślna wyszukiwarka" },
    { key: "notifications", title: "Powiadomienia", subtitle: "Zagrożenia cybernetyczne, alerty i aktualności" },
    { key: "media", title: "Multimedia i wideo", subtitle: "YouTube Turbo Enhancer, odtwarzacz bez reklam, audio" },
    { key: "downloads", title: "Pobrane pliki", subtitle: "Wielowątkowe pobieranie, skaner antywirusowy" },
    { key: "appearance", title: "Wygląd", subtitle: "Tryb OLED Dark Matrix, tryb nocny, pasek kart" },
    { key: "tabs", title: "Zakładki i ulubione", subtitle: "Przywracanie sesji, chmura zakładek, synchronizacja" },
    { key: "cast", title: "Prześlij na ekran", subtitle: "Wyślij stronę na telewizor TV, drugi telefon lub monitor" },
    { key: "device", title: "Urządzenie i tryb przeglądarki", subtitle: "Dopasowanie do telefonu / PC, gesty, skala" },
    { key: "extensions", title: "CyberDiscovery Web Extensions", subtitle: "Pakiet rozszerzeń, skrypty YouTube i Amazon" },
    { key: "language", title: "Język", subtitle: "Język interfejsu przeglądarki i ustawienia regionalne" },
    { key: "help", title: "Pomoc i opinie", subtitle: "FAQ, diagnostyka, zgłaszanie oszustw, wsparcie IT" },
  ],
  sections: {
    home: {
      title: "Strona startowa",
      intro: "Dostosuj stronę główną CyberDiscovery Browse. Wybierz tapetę pulpitu, zorganizuj kafelki szybkiego wybierania i skonfiguruj widżety.",
      points: [
        "Wybierz tapetę galaktyczną lub gradientowy pulpit cybernetyczny",
        "Dodawaj i organizuj kafelki ulubionych witryn internetowych",
        "Podgląd pogody w czasie rzeczywistym oraz tarczy CyberSentry",
        "Wszystkie preferencje są bezpiecznie zapisywane na urządzeniu"
      ],
    },
    data: {
      title: "Dane użytkownika",
      intro: "Zarządzaj lokalnymi danymi przeglądania, synchronizacją w chmurze CyberSentry i kopiami zapasowymi.",
      points: [
        "Szyfrowanie połączeń i danych standardem AES-256",
        "Eksport zakładek i ustawień do uniwersalnego pliku JSON",
        "Import zakładek z plików kopii zapasowej innych przeglądarek",
        "Hasła i autouzupełnianie formularzy pozostają domyślnie na urządzeniu"
      ],
    },
    privacy: {
      title: "Prywatność i bezpieczeństwo",
      intro: "Kontroluj śledzenie w sieci i zarządzaj wielowarstwową tarczą ochronną CyberSentry.",
      points: [
        "Aktywna tarcza Fraud & Scam Shield blokuje phishing i fałszywe sklepy",
        "AdShield usuwa parametry śledzące z adresów URL i blokuje skrypty telemetryczne",
        "Automatyczna blokada ciasteczek śledzących firm trzecich",
        "Tunel VPN szyfruje zapytania DNS za pomocą protokołu DNS-over-HTTPS",
        "Izolacja i kwarantanna nieznanych pobieranych plików"
      ],
    },
    search: {
      title: "Szukaj",
      intro: "Wybierz domyślny silnik wyszukiwania i zarządzaj historią wyszukiwania.",
      points: [
        "Domyślna wyszukiwarka: CyberDiscovery Browse Search (wspierana przez sztuczną inteligencję)",
        "Opcja wyboru silników Google, Bing, DuckDuckGo oraz Ecosia",
        "Historia wyszukiwania na urządzeniu z opcją czyszczenia jednym kliknięciem",
        "Wskaźnik weryfikacji bezpieczeństwa przy każdym wyniku"
      ],
    },
    notifications: {
      title: "Powiadomienia",
      intro: "Ustal, które witryny mogą wysyłać powiadomienia i skonfiguruj alerty o zagrożeniach.",
      points: [
        "Krytyczne ostrzeżenia o próbach phishingu i oszustwach są zawsze włączone",
        "Precyzyjne uprawnienia powiadomień dla poszczególnych domen",
        "Tryb cichego przeglądania podczas oglądania wideo i prezentacji",
        "Dzienny raport o zablokowanych zagrożeniach i trackerach"
      ],
    },
    media: {
      title: "Multimedia i wideo",
      intro: "Ustawienia odtwarzacza wideo, optymalizacje dla YouTube i odtwarzanie bez reklam.",
      points: [
        "YouTube Video Turbo Enhancer: odtwarzanie bez uciążliwych reklam",
        "Prywatny odtwarzacz youtube-nocookie bez ciasteczek behawioralnych",
        "Odtwarzanie dźwięku w tle po przełączeniu karty",
        "Regulacja prędkości do 2.5x z zachowaniem naturalnego tonu dźwięku",
        "Wykrywacz bezpośrednich strumieni wideo do pobierania"
      ],
    },
    downloads: {
      title: "Pobrane pliki",
      intro: "Zarządzanie pobieranymi plikami, kolejką pobierania i automatycznym skanerem antywirusowym.",
      points: [
        "Do 5 równoległych wątków przyspieszonego pobierania",
        "Automatyczne skanowanie plików silnikiem antywirusowym przed zapisem",
        "Ostrzeżenia przed podejrzanymi plikami wykonywalnymi (.exe, .apk, .bat)",
        "Wygodny eksport i udostępnianie pobranych danych"
      ],
    },
    appearance: {
      title: "Wygląd",
      intro: "Dostosuj wygląd przeglądarki, motywy kolorystyczne, wielkość liter i pasek kart.",
      points: [
        "Tryb Dark Matrix OLED do czytania w ciemności bez męczenia wzroku",
        "Oszczędzanie danych ogranicza transfer na sieciach komórkowych",
        "Możliwość ukrycia lub wyświetlenia paska kart pod paskiem adresu",
        "Skalowanie czcionek i tryb wysokiego kontrastu"
      ],
    },
    tabs: {
      title: "Zakładki i ulubione",
      intro: "Zarządzanie wieloma kartami, ulubionymi stronami i synchronizacją sesji.",
      points: [
        "Przeglądanie w wielu kartach z usypianiem nieaktywnych stron",
        "Przywracanie otwartych kart po ponownym uruchomieniu przeglądarki",
        "Gwiazdka w pasku adresu błyskawicznie zapisuje ulubioną stronę",
        "Synchronizacja otwartych kart z urządzeniami mobilnymi i PC"
      ],
    },
    cast: {
      title: "Prześlij na ekran",
      intro: "Przesyłaj strony, filmy i prezentacje na telewizory TV, drugi telefon lub monitor bezprzewodowy.",
      points: [
        "Wybór urządzenia docelowego: ekran zewnętrzny, TV lub smartfon",
        "Wykorzystuje protokół Presentation API z niskim opóźnieniem",
        "Wymaga aktywnego agenta CyberSentry na urządzeniu docelowym"
      ],
    },
    device: {
      title: "Urządzenie i tryb przeglądarki",
      intro: "Konfiguracja dopasowania widoku do ekranu smartfona lub monitora komputera PC i laptopa.",
      points: [
        "Automatyczne rozpoznawanie sprzętu: telefon vs komputer PC / laptop",
        "Wymuszenie widoku pełnoekranowego monitora na komputerach",
        "Kompaktowy, dotykowy widok mobilny na telefonach komórkowych",
        "Akceleracja sprzętowa GPU dla płynnego renderowania stron"
      ],
    },
    extensions: {
      title: "CyberDiscovery Web Extensions",
      intro: "Oficjalny pakiet rozszerzeń przeglądarki zwiększający bezpieczeństwo, komfort wideo i inteligencję zakupów.",
      points: [
        "CyberSentry Anti-Fraud & Scam Shield",
        "YouTube Video Turbo Enhancer",
        "Amazon & Smart Shopper Radar (radar cen i detektor fałszywych opinii)",
        "NoTrack Ghost Privacy & Cookie Guard",
        "Dark Matrix OLED Theme Inverter"
      ],
    },
    language: {
      title: "Język",
      intro: "Wybierz język interfejsu przeglądarki CyberDiscovery. Domyślnym językiem międzynarodowym jest Angielski.",
      points: [
        "Domyślny język systemu: Angielski (English)",
        "Wsparcie dla języków: Polski, Niemiecki, Hiszpański, Francuski i Ukraiński",
        "Natychmiastowa zmiana interfejsu bez konieczności restartu",
        "Wybór synchronizuje się z Twoim profilem użytkownika"
      ],
    },
    help: {
      title: "Pomoc i opinie",
      intro: "Diagnostyka przeglądarki, baza wiedzy, zgłaszanie fałszywych stron oraz kontakt z inżynierami SyncPower.",
      points: [
        "Autotest integralności i diagnostyka połączeń przeglądarki",
        "Formularz zgłaszania podejrzanych stron phishingowych i oszustw",
        "Baza najczęściej zadawanych pytań (FAQ)",
        "Bezpośredni kontakt z inżynierami wsparcia SyncPower UK"
      ],
    },
  },
  legal: {
    terms: {
      title: "Warunki Korzystania i Regulamin Usługi",
      subtitle: "Umowa Prawna Użytkowania Przeglądarki CyberDiscovery Browse",
      lastUpdated: "Wrzesień 2026",
      body: [
        "1. POSTANOWIENIA OGÓLNE: Niniejsze Warunki Korzystania stanowią prawnie wiążącą umowę pomiędzy Użytkownikiem a firmą SyncPower Dev & IT Solutions zarejestrowaną w Wielkiej Brytanii, regulującą zasady korzystania z przeglądarki internetowej CyberDiscovery Browse wchodzącej w skład sieci CyberSentry Mobile/Desktop Security and Service Network.",
        "2. UDZIELENIE LICENCJI: SyncPower udziela Użytkownikowi osobistej, niewyłącznej, niezbywalnej i odwołalnej licencji na korzystanie z CyberDiscovery Browse zgodnie z niniejszym regulaminem. Użytkownik zobowiązuje się do korzystania z oprogramowania wyłącznie w celach zgodnych z prawem.",
        "3. ZASADY KORZYSTANIA I ZAKAZY: Zabrania się: (a) dekompilacji, inżynierii wstecznej i modyfikacji zastrzeżonych komponentów CyberDiscovery Browse; (b) prób obchodzenia mechanizmów zabezpieczających, filtrów Fraud Shield lub zapór autoryzacyjnych; (c) wykorzystywania przeglądarki do dystrybucji złośliwego oprogramowania, spamu lub ataków typu DoS; (d) podszywania się pod inne podmioty i osoby trzecie.",
        "4. TREŚCI I STRONY OSÓB TRZECICH: CyberDiscovery Browse stanowi zaawansowane narzędzie do przeglądania zasobów sieci internetowej. SyncPower nie ponosi odpowiedzialności za treści, produkty ani usługi oferowane przez zewnętrzne witryny (w tym serwisy takie jak YouTube, Amazon, Google czy instytucje finansowe). Korzystanie z witryn zewnętrznych podlega ich własnym regulaminom.",
        "5. WYŁĄCZENIE ODPOWIEDZIALNOŚCI: Oprogramowanie dostarczane jest w stanie 'TAK JAK JEST' (as is). Mimo zaawansowanych algorytmów detekcji zagrożeń tarcza Fraud Shield nie gwarantuje stuprocentowego wykrycia nieznanych dotąd zagrożeń typu zero-day.",
        "6. OGRANICZENIE ODPOWIEDZIALNOŚCI: W maksymalnym zakresie dopuszczonym przez prawo SyncPower Dev & IT Solutions nie ponosi odpowiedzialności za szkody pośrednie, utratę korzyści czy danych powstałe w wyniku korzystania z przeglądarki lub witryn osób trzecich.",
        "7. JURYSDYKCJA I PRAWO WŁAŚCIWE: Prawem właściwym dla niniejszych Warunków jest prawo Anglii i Walii. Wszelkie spory rozstrzygane będą przez właściwe sądy powszechne w Wielkiej Brytanii."
      ]
    },
    privacy: {
      title: "Polityka Prywatności i Plików Cookies",
      subtitle: "Architektura Bez Śledzenia i Całkowita Przejrzystość Danych",
      lastUpdated: "Wrzesień 2026",
      body: [
        "1. NASZE PODEJŚCIE DO PRYWATNOŚCI: CyberDiscovery Browse została zaprojektowana w oparciu o zasadę Privacy by Design. Twoja aktywność w internecie stanowi Twoją wyłączną własność. W przeciwieństwie do konwencjonalnych przeglądarek komercyjnych nie profilujemy Twoich zainteresowań ani nie sprzedajemy danych brokerom reklamowym.",
        "2. PRZECHOWYWANIE DANYCH LOKALNIE NA URZĄDZENIU: Historia przeglądania, pamięć podręczna, kafelki szybkiego wybierania i stan otwartych kart są przechowywane lokalnie na Twoim urządzeniu w bezpiecznej piaskownicy. Możesz je wyczyścić w dowolnym momencie jednym kliknięciem w panelu Prywatności.",
        "3. SYNCHRONIZACJA I SZYFROWANIE CHMURY: Jeśli aktywujesz synchronizację z kontem CyberSentry, Twoje zakładki i ustawienia są szyfrowane w tranzycie protokołem TLS 1.3 oraz przechowywane w formie zaszyfrowanej algorytmem AES-256. Dostęp do nich mają wyłącznie Twoje uwierzytelnione sesje.",
        "4. BLOKOWANIE TRACKERÓW I PIKSELI: CyberDiscovery Browse aktywnie blokuje ponad 15 000 sieci telemetrycznych i śledzących (m.in. Google Analytics, Facebook Pixel, Criteo, TikTok). Z adresów URL automatycznie usuwane są parametry śledzące kampanie reklamowe (fbclid, gclid, utm_*).",
        "5. RAPORTOWANIE ZAGROŻEŃ: W przypadku wykrycia złośliwej witryny przez Fraud Shield, wyłącznie kryptograficzny skrót domeny może zostać przesłany do laboratorium bezpieczeństwa SyncPower w celu aktualizacji bazy ochronnej, bez jakichkolwiek danych osobowych Użytkownika.",
        "6. PRAWA UŻYTKOWNIKA: Zgodnie z RODO (GDPR) przysługuje Ci prawo wglądu, modyfikacji i usunięcia Twoich zsynchronizowanych danych. Kontakt z Inspektorem Ochrony Danych: privacy@syncpower.co.uk."
      ]
    },
    rules: {
      title: "Regulamin i Zasady Użytkowania Sieci",
      subtitle: "Wytyczne Bezpiecznego i Etycznego Przeglądania Internetu",
      lastUpdated: "Wrzesień 2026",
      body: [
        "1. ETYKA PRZEGLĄDANIA: Przeglądarka służy do bezpiecznej, legalnej i kulturalnej eksploracji internetu. Użytkownik zobowiązany jest do poszanowania praw autorskich i własności intelektualnej odwiedzanych serwisów.",
        "2. INTEGRALNOŚĆ BEZPIECZEŃSTWA: Zabrania się używania funkcji przeglądarki, tuneli proxy lub rozszerzeń do przeprowadzania testów penetracyjnych, skanowania portów lub przeciążania obcych serwerów bez zgody ich właścicieli.",
        "3. ZGŁASZANIE OSZUSTW: W przypadku natrafienia na nową witrynę wyłudzającą dane, która nie została jeszcze zablokowana przez Fraud Shield, prosimy o zgłoszenie jej za pomocą narzędzia w menu Pomocy, by chronić całą społeczność CyberSentry.",
        "4. ZGODNOŚĆ Z PRAWEM: Użytkownik ponosi wyłączną odpowiedzialność za zgodność swoich działań w sieci z prawem obowiązującym w kraju, z którego nawiązuje połączenie."
      ]
    },
    regulations: {
      title: "Regulamin Operacyjny i Standardy Sieciowe",
      subtitle: "Wymogi Techniczne i Standardy Transmisji Danych",
      lastUpdated: "Wrzesień 2026",
      body: [
        "1. SZYFROWANE ZAPYTANIA DNS (DoH): Wszystkie zapytania o nazwy domen realizowane przez CyberDiscovery Browse są szyfrowane technologią DNS-over-HTTPS, co uniemożliwia operatorom ISP podglądanie odwiedzanych stron i blokuje manipulacje DNS.",
        "2. PIASKOWNICA KODU (SANDBOXING): Zewnętrzne strony otwierane w przeglądarce działają w izolowanym środowisku sandbox z restrykcyjnymi flagami uprawnień. Dostęp do kamery, mikrofonu i lokalizacji wymaga każdorazowej świadomej zgody Użytkownika.",
        "3. REAGOWANIE NA INCYDENTY: W przypadku wykrycia krytycznej podatności w dowolnym rozszerzeniu lub komponencie zewnętrznym SyncPower ma prawo do automatycznej kwarantanny zagrożenia na urządzeniach Użytkowników."
      ]
    },
    data_protection: {
      title: "Ochrona Danych Osobowych i Zgodność z RODO / GDPR",
      subtitle: "Gwarancje Prawne Zgodne z Dyrektywami Unii Europejskiej i Wielkiej Brytanii",
      lastUpdated: "Wrzesień 2026",
      body: [
        "1. ADMINISTRATOR DANYCH: Administratorem danych osobowych przetwarzanych w ramach ekosystemu CyberDiscovery Browse jest firma SyncPower Dev & IT Solutions, z siedzibą w Wielkiej Brytanii. Kontakt: dpo@syncpower.co.uk.",
        "2. PODSTAWA PRAWNA PRZETWARZANIA: Dane związane z kontem użytkownika i tunelem VPN przetwarzane są na podstawie art. 6 ust. 1 lit. b RODO (niezbędność do wykonania umowy) oraz art. 6 ust. 1 lit. f RODO (prawnie uzasadniony interes w postaci ochrony infrastruktury cybernetycznej).",
        "3. MINIMALIZACJA DANYCH: Stosujemy rygorystyczną zasadę minimalizacji danych. Przeglądanie stron w trybie lokalnym nie generuje żadnych identyfikowalnych logów na serwerach zewnętrznych.",
        "4. TRANSFERY MIĘDZYNARODOWE: Dane przekazywane w ramach europejskich węzłów sieci VPN są chronione Standardowymi Klauzulami Umownymi (SCC) oraz zaawansowanym szyfrowaniem zgodnym z Rozdziałem V RODO.",
        "5. REALIZACJA PRAW: Masz prawo do żądania dostępu do swoich danych (art. 15), ich sprostowania (art. 16), usunięcia ('Prawo do bycia zapomnianym' - art. 17), ograniczenia przetwarzania (art. 18) oraz przenoszenia danych (art. 20 RODO)."
      ]
    },
    zero_trust: {
      title: "Zasada Ograniczonego Zaufania i Architektura Zero-Trust",
      subtitle: "Doktryna Bezpieczeństwa: Nigdy Nie Ufaj, Zawsze Weryfikuj",
      lastUpdated: "Wrzesień 2026",
      body: [
        "1. FUNDAMENT ZERO-TRUST: Przeglądarka CyberDiscovery Browse opiera się na bezkompromisowej zasadzie 'Never Trust, Always Verify' (Nigdy nie ufaj, zawsze weryfikuj). Żadna witryna zewnętrzna nie otrzymuje statusu zaufanej wyłącznie na podstawie pozornej popularności.",
        "2. HEURYSTYCZNA DETEKCJA FRAUDU I SCAMU: Każdy wprowadzony adres URL jest natychmiast analizowany pod kątem fałszerstw domenowych (typosquatting, np. fałszywe panele bankowe i sklepy), podejrzanych domen TLD (.top, .buzz, .click) oraz ataków homograficznych IDN/Punycode.",
        "3. AUTOMATYCZNA KWARANTANNA: W przypadku zidentyfikowania witryny wysokiego ryzyka przeglądarka zatrzymuje ładowanie skryptów i blokuje wysyłanie formularzy, wyświetlając ekran ostrzegawczy Fraud Shield z pełną analizą wektora ataku.",
        "4. IZOLACJA ROZSZERZEŃ: Wszystkie wtyczki pakietu CyberDiscovery Web Extensions działają w reżimie najniższych niezbędnych uprawnień (Least Privilege) i nie mają wglądu w poufne dane sesyjne.",
        "5. CIĄGŁY AUDYT KRYPTOGRAFICZNY: Przeglądarka nieustannie weryfikuje ważność łańcucha certyfikatów SSL/TLS, szyfry sesyjne oraz wpisy Certificate Transparency, chroniąc Użytkownika przed atakami typu Man-in-the-Middle (MitM)."
      ]
    },
    eula: {
      title: "Umowa Licencyjna Użytkownika Końcowego (EULA)",
      subtitle: "Licencja na Oprogramowanie CyberDiscovery Browse",
      lastUpdated: "Wrzesień 2026",
      body: [
        "1. Niniejsza Umowa Licencyjna Użytkownika Końcowego ('EULA') stanowi porozumienie prawne pomiędzy Użytkownikiem a firmą SyncPower Dev & IT Solutions, UK dotyczące oprogramowania CyberDiscovery Browse.",
        "2. Oprogramowanie jest licencjonowane, a nie sprzedawane. SyncPower zachowuje wszelkie prawa autorskie, patenty i prawa własności intelektualnej do CyberDiscovery Browse.",
        "3. Użytkownik nie ma prawa rozpowszechniać, odsprzedawać ani dokonywać inżynierii wstecznej oprogramowania bez uprzedniej pisemnej zgody SyncPower Dev & IT Solutions, UK."
      ]
    },
    licences: {
      title: "Licencje Zewnętrzne i Oprogramowanie Open-Source",
      subtitle: "Wykaz Licencji i Podziękowania dla Społeczności Open-Source",
      lastUpdated: "Wrzesień 2026",
      body: [
        "CyberDiscovery Browse wykorzystuje zaawansowane biblioteki i komponenty open-source. Wyrażamy wdzięczność twórcom za ich wkład:",
        "• React (Licencja MIT) - Meta Platforms, Inc.",
        "• Vite (Licencja MIT) - Evan You & Współtwórcy",
        "• Tailwind CSS (Licencja MIT) - Tailwind Labs, Inc.",
        "• Ikony Lucide (Licencja ISC) - Społeczność Lucide",
        "• Leaflet (Licencja BSD-2-Clause) - Vladimir Agafonkin & Współtwórcy",
        "• Recharts (Licencja MIT) - Zespół Recharts",
        "Pełne teksty licencyjne poszczególnych komponentów są dostępne na życzenie w SyncPower Dev & IT Solutions, UK."
      ]
    }
  },
  about: {
    owner: "Właściciel: SyncPower Dev & IT Solutions, UK",
    network: "Część sieci CyberSentry Mobile/Desktop Security and Service Network",
    copyright: "Copyright 2024-2026 CyberSentry by SyncPower Dev&IT Solutions All Rights Reserved",
    tagline: "Explore More and Safe!"
  }
};

export function getBrowserLanguage() {
  try {
    const saved = localStorage.getItem("cs_browser_lang");
    if (saved) return saved;
  } catch (_) {}
  return "en"; // Default is English
}

export function setBrowserLanguage(lang) {
  try {
    localStorage.setItem("cs_browser_lang", lang);
    window.dispatchEvent(new CustomEvent("cs_browser_lang_changed", { detail: lang }));
  } catch (_) {}
}

export function discoverContent(lang) {
  // If explicitly requested 'pl' or stored browser lang is 'pl', return PL; otherwise default to EN
  const effective = lang || getBrowserLanguage();
  return effective === "pl" ? PL : EN;
}
