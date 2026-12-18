// Multilingual FAQ content for the CyberSentry FAQ page.
// Default language: English. When the user selects another language in
// Settings, the FAQ page picks that language here, falling back to English.
// Each item: { q, a }. Groups: { category, items[] }.

export const FAQ_CONTENT = {
  en: [
    {
      category: "Protection & Antivirus",
      items: [
        { q: "How do I set up the antivirus?", a: "Open the Antivirus tab and tap “Scan files” to check any document or app. For automatic protection, enable the Antivirus toggle on the Dashboard and turn on “Full-phone auto-scan” in the Antivirus settings — your device is then checked on the schedule you set." },
        { q: "What is the difference between a quick and a full scan?", a: "A quick scan checks the most critical areas in seconds. A full scan inspects every selected file and app thoroughly. Run a full scan weekly, or let the auto-scan do it for you." },
        { q: "How do I remove a detected threat?", a: "Detected threats are moved to Quarantine automatically. Open Antivirus → Quarantine to review them. You can restore a false positive or permanently delete a real threat." },
      ],
    },
    {
      category: "Data Leak Scan",
      items: [
        { q: "What is the Data Leak Scan?", a: "The Data Leak Scan checks whether your email, phone number, address or app username is exposed on the public internet — in data breaches, paste sites, people-search databases and indexed pages. It also lists the services and portals where your data is known to appear, so you can see where your information is registered or shared." },
        { q: "Why do I need an authorization code?", a: "To protect your privacy, the search results are locked behind a one-time code. When you check an email address, the code is sent to that address; for other identifiers (phone, address, app) it is sent to your account email. Enter the 6-digit code in the app to unlock and view the results." },
        { q: "What should I do if my data is leaked?", a: "If exposures are found, change the password on the affected service, enable two-factor authentication, and stop reusing the leaked password. Keep CyberSentry VPN and antivirus enabled to limit further exposure, and avoid sharing the same identifier across many services." },
        { q: "How are the risk levels determined?", a: "Each exposure is rated High, Medium or Low based on the type of data, the sensitivity of the source and how recently it appeared. High risk means sensitive data (passwords, financial details) is exposed on a public breach or paste site; Medium means partial data on an indexed page; Low means the identifier appears in a low-sensitivity directory. The summary shows the total number of sources and the overall risk." },
        { q: "Is the scan real-time and how often should I run it?", a: "The scan searches public internet sources at the moment you run it — it is not continuous monitoring. Run it after any major breach announcement, when you change your email, or monthly as a routine check. Only the identifier you enter is searched; your other data is not stored." },
      ],
    },
    {
      category: "Cloud Protection",
      items: [
        { q: "What is Cloud Protection?", a: "Cloud Protection scans the files in your OneDrive and Google Drive for threats — viruses, trojans, suspicious scripts and dangerous file types. It inspects file metadata (name, type, size, modification date) with a heuristic engine and flags risky files before you open them. A 24/7 Live Scan runs automatically every 6 hours and alerts the admin when a threat is found." },
        { q: "How often are my cloud files scanned?", a: "An automatic Live Scan runs every 6 hours in the background and records a full report in the history. You can also start a manual scan at any time from the Cloud Protection screen. Each run shows how many files were inspected and how many threats were found, split by severity (high, medium, low)." },
        { q: "How do I remove a threat from my cloud?", a: "When a threat is found, tap the delete button next to it in the report. Cloud Protection removes the file directly from OneDrive or Google Drive using the connected account's permissions and marks it as removed. This cannot be undone — make sure the file is really malicious before deleting." },
        { q: "What permissions does Cloud Protection need?", a: "For OneDrive it needs Files.ReadWrite.All and User.Read; for Google Drive it needs access to your Drive. The connection is shared at the account level (shared-account OAuth model), so all users on the account use the same authorized connection. You can connect or re-authorize the accounts from the Base44 integrations panel (Dashboard → Integrations)." },
      ],
    },
    {
      category: "eSIM & Telecom",
      items: [
        { q: "How do I add an eSIM?", a: "Go to Telecom → eSIM reader. Enter the activation code (LPA:1$smdp$matchid) you received after purchase, or scan the QR code. Then open your phone’s eSIM settings to install the profile." },
        { q: "What is a second line?", a: "A second line is a virtual phone number on the same device, separate from your main SIM. Use it for business, online forms or selling — without exposing your private number." },
        { q: "How do I top up SyncPower Mobile credits?", a: "Open SyncPower Mobile → Top up, choose a package and pay with card. Credits are used for calls and SMS on your virtual lines." },
      ],
    },
    {
      category: "Internet sharing & VPN",
      items: [
        { q: "How do I use internet sharing?", a: "On the Dashboard, open the “Internet sharing (router)” widget and enable the toggle. Your device shares its connection with all devices on the same account via a dynamic-DNS tunnel — no separate data plan needed on the other devices." },
        { q: "How do I add a VPN?", a: "Open the VPN tab, select a server and tap Connect. For advanced options, use “VPN Configuration” to set a custom protocol, IP, DNS, kill switch and auto-connect." },
        { q: "Why use a VPN on mobile?", a: "A VPN encrypts your traffic so that no one on the same network (public Wi-Fi, hotspot) can read your data. It also hides your real IP and location." },
      ],
    },
    {
      category: "App permissions — why we need them",
      items: [
        { q: "Why does the app need camera access?", a: "The camera is used for the stealth capture in the Protected Lock — when someone tries to unlock your phone, a photo is taken as evidence. It is also used to scan eSIM QR codes. The camera is never used to spy on you and is only activated with your consent." },
        { q: "Why does the app need microphone access?", a: "The microphone is used only for the SOS audio snippet and the security alarm. It records a few seconds of audio when an alert is triggered, to help in an emergency." },
        { q: "Why does the app need location access?", a: "Location is used for Family Safe (child location and SOS), geofences and the lost-device tracker. It lets you see your family on the map and find a lost device. Location is not shared with anyone without your consent." },
        { q: "Why does the app need gallery / storage access?", a: "Storage access lets the antivirus scan files and documents you pick, and lets you attach files to reports. The app does not read your gallery automatically — you choose which files to check." },
        { q: "Why does the app need sensors and phone state?", a: "Phone state is used to detect a stolen-SIM swap and to block suspicious calls. Sensors help the alarm and motion detection. These features protect your device and are activated by default once you enable protection." },
      ],
    },
    {
      category: "Account & Security",
      items: [
        { q: "How do I activate the default protection?", a: "After registering, open the Dashboard and make sure all six protection toggles are on (Antivirus, VPN, WiFi, DNS, Spam, Anti-Spy). Set a Security PIN in Settings and enable the alarm so your device is protected even when locked." },
        { q: "What is the Protected Lock?", a: "The Protected Lock is an additional lock, separate from the system lock. If someone unlocks your phone with your PIN, the Protected Lock still triggers and captures a photo — so you know someone accessed it." },
        { q: "How do I add a family member (child)?", a: "Open Family Safe, add a child, set a pairing PIN and enter it on the child’s phone. Once paired, you can see location, set screen-time limits, web filters and run remote scans." },
      ],
    },
  ],
  pl: [
    {
      category: "Ochrona i antywirus",
      items: [
        { q: "Jak ustawić antywirus?", a: "Otwórz zakładkę Antywirus i naciśnij „Skanuj pliki”, aby sprawdzić dowolny dokument lub aplikację. Aby włączyć automatyczną ochronę, włącz przełącznik Antywirus na pulpicie i włącz „Auto-skan całego telefonu” w ustawieniach antywirusa — urządzenie będzie skanowane według ustalonego harmonogramu." },
        { q: "Jaka jest różnica między skanem szybkim a pełnym?", a: "Skan szybki sprawdza najważniejsze obszary w kilka sekund. Skan pełny dokładnie bada każdy wybrany plik i aplikację. Uruchamiaj skan pełny co tydzień lub pozwól, by robił to auto-skan." },
        { q: "Jak usunąć wykryte zagrożenie?", a: "Wykryte zagrożenia trafiają automatycznie do kwarantanny. Otwórz Antywirus → Kwarantanna, aby je przejrzeć. Możesz przywrócić fałszywy alarm lub trwale usunąć prawdziwe zagrożenie." },
      ],
    },
    {
      category: "Skan wycieku danych",
      items: [
        { q: "Czym jest skan wycieku danych?", a: "Skan wycieku danych sprawdza, czy Twój email, numer telefonu, adres lub nazwa użytkownika aplikacji jest udostępniony w publicznym internecie — w bazach wycieków, stronach paste, bazach people-search i zaindeksowanych stronach. Wyświetla również serwisy i portale, w których Twoje dane są zarejestrowane lub udostępnione, abyś widział, gdzie występują." },
        { q: "Dlaczego wymagany jest kod autoryzacyjny?", a: "Aby chronić Twoją prywatność, wyniki wyszukiwania są zablokowane jednorazowym kodem. Gdy sprawdzasz adres email, kod wysyłany jest na ten adres; dla innych identyfikatorów (telefon, adres, aplikacja) kod trafia na email Twojego konta. Wpisz 6-cyfrowy kod w aplikacji, aby odblokować i wyświetlić wyniki." },
        { q: "Co zrobić, gdy dane są wycieknięte?", a: "Jeśli wykryto ekspozycje, zmień hasło w zagrożonym serwisie, włącz weryfikację dwuetapową i przestań używać wyciekniętego hasła w innych miejscach. Utrzymuj VPN i antywirus CyberSentry włączone, aby ograniczyć dalszą ekspozycję, i unikaj używania tego samego identyfikatora w wielu serwisach." },
        { q: "Jak określane są poziomy ryzyka?", a: "Każda ekspozycja jest oceniana jako Wysokie, Średnie lub Niskie na podstawie typu danych, wrażliwości źródła i tego, jak niedawno się pojawiła. Wysokie ryzyko oznacza wrażliwe dane (hasła, dane finansowe) w publicznym wycieku lub na stronie paste; Średnie — częściowe dane na zaindeksowanej stronie; Niskie — identyfikator w katalogu niskiej wrażliwości. Podsumowanie pokazuje łączną liczbę źródeł i ogólne ryzyko." },
        { q: "Czy skan działa w czasie rzeczywistym i jak często go uruchamiać?", a: "Skan przeszukuje publiczne źródła internetu w momencie uruchomienia — nie jest to monitorowanie ciągłe. Uruchom go po każdym dużym komunikacie o wycieku, przy zmianie emaila lub comiesięcznie jako rutynowa kontrola. Przeszukiwany jest tylko wpisany identyfikator; Twoje pozostałe dane nie są przechowywane." },
      ],
    },
    {
      category: "Ochrona plików w chmurze",
      items: [
        { q: "Czym jest Cloud Protection?", a: "Cloud Protection skanuje pliki w OneDrive i Google Drive pod kątem zagrożeń — wirusów, trojanów, podejrzanych skryptów i niebezpiecznych typów plików. Bada metadane plików (nazwa, typ, rozmiar, data modyfikacji) silnikiem heurystycznym i flaguje ryzykowne pliki przed ich otwarciem. Live Scan 24/7 uruchamia się automatycznie co 6 godzin i powiadamia administratora o wykrytym zagrożeniu." },
        { q: "Jak często skanowane są pliki w chmurze?", a: "Automatyczny Live Scan uruchamia się co 6 godzin w tle i zapisuje pełny raport w historii. Możesz też uruchomić skan ręcznie w dowolnym momencie na ekranie Cloud Protection. Każdy przebieg pokazuje liczbę przeskanowanych plików i wykrytych zagrożeń z podziałem na poziomy ryzyka (wysokie, średnie, niskie)." },
        { q: "Jak usunąć zagrożenie z chmury?", a: "Gdy wykryto zagrożenie, naciśnij przycisk usuwania obok niego w raporcie. Cloud Protection usuwa plik bezpośrednio z OneDrive lub Google Drive przy użyciu uprawnień połączonego konta i oznacza go jako usunięty. Tej operacji nie można cofnąć — upewnij się, że plik jest rzeczywiście złośliwy, przed usunięciem." },
        { q: "Jakich uprawnień potrzebuje Cloud Protection?", a: "Dla OneDrive wymagane są Files.ReadWrite.All i User.Read; dla Google Drive — dostęp do Dysku. Połączenie jest współdzielone na poziomie konta (model shared-account OAuth), więc wszyscy użytkownicy na koncie korzystają z tego samego autoryzowanego połączenia. Możesz połączyć lub ponownie autoryzować konta w panelu integracji Base44 (Pulpit → Integracje)." },
      ],
    },
    {
      category: "eSIM i telekom",
      items: [
        { q: "Jak dodać eSIM?", a: "Przejdź do Telecom → Czytnik eSIM. Wpisz kod aktywacyjny (LPA:1$smdp$matchid) otrzymany po zakupie lub zeskanuj kod QR. Następnie otwórz ustawienia eSIM w telefonie, aby zainstalować profil." },
        { q: "Czym jest druga linia?", a: "Druga linia to wirtualny numer telefonu na tym samym urządzeniu, oddzielny od głównej karty SIM. Używaj go do spraw biznesowych, formularzy online lub sprzedaży — bez ujawniania prywatnego numeru." },
        { q: "Jak doładować kredyty SyncPower Mobile?", a: "Otwórz SyncPower Mobile → Doładowanie, wybierz pakiet i zapłać kartą. Kredyty są zużywane na połączenia i SMS na wirtualnych liniach." },
      ],
    },
    {
      category: "Udostępnianie internetu i VPN",
      items: [
        { q: "Jak korzystać z udostępniania internetu?", a: "Na pulpicie otwórz widżet „Udostępnianie internetu (router)” i włącz przełącznik. Twoje urządzenie udostępnia połączenie wszystkim urządzeniom na tym samym koncie przez tunel dynamic-DNS — bez osobnego pakietu danych na innych urządzeniach." },
        { q: "Jak dodać VPN?", a: "Otwórz zakładkę VPN, wybierz serwer i naciśnij Połącz. Dla opcji zaawansowanych użyj „Konfiguracja VPN”, aby ustawić własny protokół, IP, DNS, kill switch i auto-połączenie." },
        { q: "Dlaczego używać VPN na telefonie?", a: "VPN szyfruje ruch, dzięki czemu nikt w tej samej sieci (publiczne Wi-Fi, hotspot) nie odczyta Twoich danych. Ukrywa też Twój prawdziwy adres IP i lokalizację." },
      ],
    },
    {
      category: "Uprawnienia aplikacji — dlaczego ich potrzebujemy",
      items: [
        { q: "Dlaczego aplikacja potrzebuje dostępu do aparatu?", a: "Aparat służy do dyskretnej migawki w Chronionej blokadzie — gdy ktoś próbuje odblokować Twój telefon, robione jest zdjęcie dowodowe. Służy też do skanowania kodów QR eSIM. Aparat nigdy nie jest używany do inwigilacji i aktywuje się tylko za Twoją zgodą." },
        { q: "Dlaczego aplikacja potrzebuje dostępu do mikrofonu?", a: "Mikrofon jest używany tylko do krótkiego fragmentu audio SOS i alarmu bezpieczeństwa. Rejestruje kilka sekund dźwięku przy uruchomieniu alertu, aby pomóc w nagłej sytuacji." },
        { q: "Dlaczego aplikacja potrzebuje dostępu do lokalizacji?", a: "Lokalizacja służy do Ochrony Rodziny (lokalizacja dziecka i SOS), geofencji i śledzenia zgubionego urządzenia. Pozwala zobaczyć rodzinę na mapie i odnaleźć zgubiony telefon. Lokalizacja nie jest udostępniana nikomu bez Twojej zgody." },
        { q: "Dlaczego aplikacja potrzebuje dostępu do galerii / pamięci?", a: "Dostęp do pamięci pozwala antywirusowi skanować wybrane pliki i dokumenty oraz dołączać pliki do raportów. Aplikacja nie czyta galerii automatycznie — to Ty wybierasz, które pliki sprawdzić." },
        { q: "Dlaczego aplikacja potrzebuje dostępu do czujników i stanu telefonu?", a: "Stan telefonu służy do wykrywania kradzieży SIM i blokowania podejrzanych połączeń. Czujniki pomagają w alarmie i wykrywaniu ruchu. Te funkcje chronią urządzenie i są domyślnie aktywne po włączeniu ochrony." },
      ],
    },
    {
      category: "Konto i bezpieczeństwo",
      items: [
        { q: "Jak aktywować domyślną ochronę?", a: "Po rejestracji otwórz pulpit i upewnij się, że wszystkich sześć przełączników ochrony jest włączonych (Antywirus, VPN, WiFi, DNS, Spam, Anti-Spy). Ustaw PIN bezpieczeństwa w Ustawieniach i włącz alarm, aby urządzenie było chronione nawet przy zablokowanym ekranie." },
        { q: "Czym jest Chroniona blokada?", a: "Chroniona blokada to dodatkowa blokada, oddzielna od blokady systemu. Jeśli ktoś odblokuje telefon Twoim PIN-em, Chroniona blokada nadal się uruchamia i robi zdjęcie — wiesz, że ktoś uzyskał dostęp." },
        { q: "Jak dodać członka rodziny (dziecko)?", a: "Otwórz Ochronę Rodziny, dodaj dziecko, ustaw PIN parowania i wpisz go na telefonie dziecka. Po sparowaniu widzisz lokalizację, ustawiasz limit czasu, filtry stron i uruchamiasz skany zdalne." },
      ],
    },
  ],
};

export function getFaq(lang) {
  return FAQ_CONTENT[lang] || FAQ_CONTENT.en;
}