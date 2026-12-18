// CyberDiscovery Web Extensions Package
// Curated high-performance browser extensions that install inside CyberDiscover
// to expand browsing capabilities, security, media tools, and shopping intelligence.

const EXTENSIONS_KEY = "cyberdiscovery_web_extensions";

export const AVAILABLE_EXTENSIONS = [
  {
    id: "cyber_fraud_shield",
    name: "CyberSentry Anti-Fraud & Scam Shield",
    author: "SyncPower Security Labs",
    version: "2.4.1",
    rating: 4.9,
    reviews: 1420,
    category: "security",
    categoryLabel: "Bezpieczeństwo",
    icon: "ShieldAlert",
    color: "emerald",
    defaultInstalled: true,
    defaultEnabled: true,
    description:
      "Głęboka analiza adresów URL w czasie rzeczywistym. Wykrywa próby phishingu, fałszywe panele logowania banków, podszywanie się pod marki (typosquatting) i podejrzane domeny wyłudzające dane.",
    features: [
      "Wykrywanie fałszywych bramek płatności i sklepów",
      "Ochrona przed atakami homograficznymi (IDN/Punycode)",
      "Ekran kwarantanny przed otwarciem podejrzanego linku",
      "Weryfikacja certyfikatów SSL/TLS"
    ]
  },
  {
    id: "yt_turbo_enhancer",
    name: "YouTube Video Turbo Enhancer",
    author: "SyncPower Dev & IT Solutions",
    version: "3.2.0",
    rating: 4.9,
    reviews: 2890,
    category: "video",
    categoryLabel: "Wideo i Multimedia",
    icon: "Film",
    color: "red",
    defaultInstalled: true,
    defaultEnabled: true,
    description:
      "Automatycznie oczyszcza serwis YouTube i odtwarzacze wideo. Konwertuje filmy do trybu youtube-nocookie bez śledzenia, blokuje uciążliwe reklamy, pomija autopromocje i udostępnia tryb kina.",
    features: [
      "Automatyczne blokowanie reklam wideo",
      "SponsorBlocker — pomijanie segmentów sponsorskich",
      "Tryb Kina (Theater Mode) bez rozpraszających poleceń",
      "Regulacja prędkości do 2.5x i zapętlanie wideo"
    ]
  },
  {
    id: "amazon_shopper_radar",
    name: "Amazon & Smart Shopper Radar",
    author: "SyncPower Commerce Intelligence",
    version: "2.1.4",
    rating: 4.8,
    reviews: 1870,
    category: "shopping",
    categoryLabel: "Zakupy & E-Commerce",
    icon: "ShoppingCart",
    color: "amber",
    defaultInstalled: true,
    defaultEnabled: true,
    description:
      "Inteligentny asystent zakupowy dla platform Amazon, Allegro i eBay. Wykrywa manipulacje cenowe, analizuje autentyczność recenzji i wyszukuje kody rabatowe.",
    features: [
      "Wykres i monitor najniższej ceny w ostatnich 30/90 dniach",
      "Detektor fałszywych opinii i botów (Fake Review TrustScore)",
      "Automatyczna wyszukiwarka kodów promocyjnych",
      "Przelicznik walut i ochrona przed podwójnym przewalutowaniem (DCC)"
    ]
  },
  {
    id: "notrack_ghost_guard",
    name: "NoTrack Ghost Privacy & Cookie Guard",
    author: "SyncPower Privacy Team",
    version: "4.3.0",
    rating: 5.0,
    reviews: 3100,
    category: "privacy",
    categoryLabel: "Prywatność",
    icon: "EyeOff",
    color: "cyan",
    defaultInstalled: true,
    defaultEnabled: true,
    description:
      "Zabezpiecza przed śledzeniem behawioralnym. Blokuje ponad 15 000 sieci śledzących, usuwa z adresów parametry UTM/Facebook/Google Click ID i izoluje ciasteczka firm trzecich.",
    features: [
      "Czyszczenie URL z fbclid, gclid, utm_*, ttclid",
      "Blokada pikseli telemetrycznych Meta, TikTok i Google",
      "Ochrona przed canvas fingerprinting",
      "Wysyłanie nagłówków Global Privacy Control (GPC)"
    ]
  },
  {
    id: "dark_matrix_inverter",
    name: "Dark Matrix OLED Theme Inverter",
    author: "CyberDiscover Labs",
    version: "1.9.2",
    rating: 4.7,
    reviews: 950,
    category: "tools",
    categoryLabel: "Narzędzia",
    icon: "Moon",
    color: "violet",
    defaultInstalled: false,
    defaultEnabled: false,
    description:
      "Konwertuje każdą jasną stronę internetową w głęboki, energooszczędny motyw ciemny OLED. Zmniejsza zmęczenie wzroku podczas nocnego przeglądania.",
    features: [
      "Inteligentna inwersja kolorów bez niszczenia zdjęć",
      "Oszczędność baterii na ekranach AMOLED/OLED",
      "Regulacja kontrastu i temperatury barwowej",
      "Płynne przełączanie jednym kliknięciem"
    ]
  },
  {
    id: "cyber_vpn_tunnel",
    name: "CyberVPN Fast Proxy Tunnel",
    author: "SyncPower Network Infrastructure",
    version: "3.5.1",
    rating: 4.9,
    reviews: 4210,
    category: "security",
    categoryLabel: "Bezpieczeństwo",
    icon: "Wifi",
    color: "blue",
    defaultInstalled: false,
    defaultEnabled: false,
    description:
      "Bezpośredni tunel proxy integrujący przeglądarkę z europejskimi węzłami SyncPower VPN. Omija blokady geograficzne i maskuje Twój rzeczywisty adres IP i DNS.",
    features: [
      "Wybór bezpiecznych lokalizacji (UK, Niemcy, USA, Polska)",
      "Szyfrowanie połączeń DNS (DNS-over-HTTPS)",
      "Ochrona w otwartych publicznych sieciach Wi-Fi",
      "Wskaźnik opóźnienia i prędkości węzła"
    ]
  },
  {
    id: "universal_media_sniffer",
    name: "Media & Stream Downloader Sniffer",
    author: "CyberDiscover Community",
    version: "2.3.0",
    rating: 4.6,
    reviews: 820,
    category: "video",
    categoryLabel: "Wideo i Multimedia",
    icon: "Download",
    color: "pink",
    defaultInstalled: false,
    defaultEnabled: false,
    description:
      "Wykrywa bezpośrednie strumienie audio i wideo (MP4, WEBM, HLS) na otwartej stronie i pozwala na pobranie lub otwarcie w zewnętrznym odtwarzaczu.",
    features: [
      "Wykrywanie ukrytych plików multimedialnych",
      "Podgląd rozdzielczości i rozmiaru pliku",
      "Skanowanie pobieranych plików silnikiem antywirusowym",
      "Szybki eksport linku bezpośredniego"
    ]
  },
  {
    id: "ai_page_translator",
    name: "AI Web Translator & Smart Summarizer",
    author: "SyncPower AI Labs",
    version: "2.6.0",
    rating: 4.9,
    reviews: 1640,
    category: "tools",
    categoryLabel: "Narzędzia",
    icon: "Languages",
    color: "indigo",
    defaultInstalled: false,
    defaultEnabled: false,
    description:
      "Błyskawiczne tłumaczenie obcojęzycznych stron na język polski lub angielski wraz z generowaniem 3-punktowego podsumowania AI najważniejszych informacji.",
    features: [
      "Tłumaczenie z zachowaniem układu strony",
      "Podsumowanie artykułów w 3 kluczowych punktach",
      "Wyjaśnianie trudnych pojęć technicznych i prawnych",
      "Działa w trybie offline dla zapisanych artykułów"
    ]
  }
];

export function getInstalledExtensions() {
  try {
    const raw = localStorage.getItem(EXTENSIONS_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed)) return parsed;
    }
  } catch (_) {}

  // Initialize with default installed extensions
  const defaults = AVAILABLE_EXTENSIONS.filter((e) => e.defaultInstalled).map((e) => ({
    id: e.id,
    enabled: e.defaultEnabled,
    installedAt: Date.now()
  }));

  try {
    localStorage.setItem(EXTENSIONS_KEY, JSON.stringify(defaults));
  } catch (_) {}

  return defaults;
}

export function saveInstalledExtensions(list) {
  try {
    localStorage.setItem(EXTENSIONS_KEY, JSON.stringify(list));
    window.dispatchEvent(new CustomEvent("cyber_extensions_changed", { detail: list }));
  } catch (_) {}
}

export function isExtensionInstalled(id) {
  const installed = getInstalledExtensions();
  return installed.some((e) => e.id === id);
}

export function isExtensionEnabled(id) {
  const installed = getInstalledExtensions();
  const found = installed.find((e) => e.id === id);
  return found ? !!found.enabled : false;
}

export function installExtension(id) {
  const installed = getInstalledExtensions();
  if (installed.some((e) => e.id === id)) return installed;
  const next = [...installed, { id, enabled: true, installedAt: Date.now() }];
  saveInstalledExtensions(next);
  return next;
}

export function uninstallExtension(id) {
  const installed = getInstalledExtensions();
  const next = installed.filter((e) => e.id !== id);
  saveInstalledExtensions(next);
  return next;
}

export function toggleExtensionState(id) {
  const installed = getInstalledExtensions();
  const next = installed.map((e) => (e.id === id ? { ...e, enabled: !e.enabled } : e));
  saveInstalledExtensions(next);
  return next;
}
