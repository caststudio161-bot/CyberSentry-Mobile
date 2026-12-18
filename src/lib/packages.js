// Package tier configuration for SyncPower CyberSentry
export const PACKAGES = {
  free: {
    id: "free",
    name: "Free",
    price: 0,
    currency: "GBP",
    color: "from-slate-600 to-slate-800",
    accent: "text-slate-300",
    maxDevices: 2,
    features: [
      "Basic antivirus scanning",
      "2 device protection",
      "Manual security scans",
      "Basic VPN (limited servers)",
      "WiFi security check",
      "Community support",
    ],
    notIncluded: [
      "Dedicated IP",
      "24/7 auto scanning",
      "Remote device access",
      "Certificate generation",
    ],
  },
  pro: {
    id: "pro",
    name: "Pro",
    price: 9.99,
    currency: "GBP",
    color: "from-cyan-500 to-blue-600",
    accent: "text-cyan-400",
    maxDevices: 5,
    popular: true,
    features: [
      "Real-time antivirus protection",
      "5 device protection",
      "Auto-scan (2h / 6h / 12h / 24h)",
      "Full VPN with 50+ servers",
      "DNS & spam protection",
      "Anti-spy & data leak scan",
      "Remote device access",
      "Security certificate",
      "Invoice & billing history",
      "AdShield — ad & tracker blocker",
      "Priority support",
    ],
    notIncluded: ["Dedicated personal IP", "Company account"],
  },
  ultimate: {
    id: "ultimate",
    name: "Ultimate",
    price: 19.99,
    currency: "GBP",
    color: "from-violet-500 to-fuchsia-600",
    accent: "text-violet-400",
    maxDevices: 10,
    features: [
      "Everything in Pro, plus:",
      "10 device protection",
      "Dedicated personal IP address",
      "Interactive global VPN map",
      "Advanced anti-theft (photo on wrong PIN)",
      "Live location & remote camera",
      "Remote lock & wipe",
      "16-character unlock key",
      "Insurance protection included",
      "Data protection certificate",
      "AdShield — advanced ad & tracker blocker",
      "24/7 priority support + Gemini AI",
    ],
    notIncluded: [],
  },
  business: {
    id: "business",
    name: "Business",
    price: 49.99,
    currency: "GBP",
    color: "from-amber-500 to-orange-600",
    accent: "text-amber-400",
    maxDevices: 50,
    features: [
      "Everything in Ultimate, plus:",
      "Up to 50 company devices",
      "IT Account dashboard",
      "Company device audit & authorization",
      "Remote fleet management",
      "Anti-theft for company devices",
      "Auto-update deployment",
      "Company registration & compliance",
      "Custom pricing for larger fleets",
      "Dedicated account manager",
    ],
    notIncluded: [],
  },
};

// Factory alarm PINs shipped with every device. Accepted as unlock only while
// the profile still uses a factory PIN (alarm_pin_is_factory = true); setting
// an own alarm PIN clears that flag so factory codes stop working.
export const FACTORY_ALARM_PINS = ["00000", "12345", "22222"];

// Standard tiering — feature flags + limits per package. free = basics,
// pro = full personal, ultimate = everything + advanced anti-theft, business
// = everything + MDM. Components read these via hasCapability().
export const CAPABILITIES = {
  free:      { lostPhoneLocate: true,  lostPhoneRing: true,  lostPhoneLock: true,  remoteWipe: false, remoteCamera: false, remoteMic: false, autoScan: false, vpnServers: "limited", certificate: false, unlockKey: false, maxDevices: 2, adBlock: false },
  pro:       { lostPhoneLocate: true,  lostPhoneRing: true,  lostPhoneLock: true,  remoteWipe: false, remoteCamera: false, remoteMic: false, autoScan: true,  vpnServers: "full",    certificate: true,  unlockKey: false, maxDevices: 5, adBlock: true },
  ultimate:  { lostPhoneLocate: true,  lostPhoneRing: true,  lostPhoneLock: true,  remoteWipe: true,  remoteCamera: true,  remoteMic: true,  autoScan: true,  vpnServers: "full",    certificate: true,  unlockKey: true,  maxDevices: 10, adBlock: true },
  business:  { lostPhoneLocate: true,  lostPhoneRing: true,  lostPhoneLock: true,  remoteWipe: true,  remoteCamera: true,  remoteMic: true,  autoScan: true,  vpnServers: "full",    certificate: true,  unlockKey: true,  maxDevices: 50, mdm: true, adBlock: true },
};

export function getCapabilities(profile) {
  const tier = profile?.package_tier || "free";
  return CAPABILITIES[tier] || CAPABILITIES.free;
}
export function hasCapability(profile, key) {
  return Boolean(getCapabilities(profile)[key]);
}

export const PACKAGE_LIST = Object.values(PACKAGES);

export const APP_VERSION = "SPC 2026.12.3044-907";
export const VERSION_CHECK_CODE = "SPC 2026123044-907";
export const ADMIN_PIN = "6913102";
export const ADMIN_LOGIN_EMAIL = "skolawa8@gmail.com";
export const ADMIN_LOGIN_PASSWORD = "Admin00221@12App";
export const SERVER_IP = "212.227.208.188";
export const SERVER_DOMAIN = "cybersentry.syncpowerhost.com";
export const ISSUER_NAME = "SyncPower Dev&IT Solutions";
export const ISSUER_ADDRESS = "10 Danybanc, SA154NS, United Kingdom";
export const ISSUER_REGISTRATION = "Registered Service 001/26/17UK-WLS";
export const CERTIFICATE_ISSUER = "CyberSentry Mobile Security Services by SyncPower Dev&IT Solutions";

export const VPN_SERVERS = [
  { id: "uk-lon", country: "United Kingdom", city: "London", flag: "🇬🇧", lat: 51.5074, lng: -0.1278, load: 23, premium: false },
  { id: "us-nyc", country: "United States", city: "New York", flag: "🇺🇸", lat: 40.7128, lng: -74.006, load: 45, premium: false },
  { id: "de-fra", country: "Germany", city: "Frankfurt", flag: "🇩🇪", lat: 50.1109, lng: 8.6821, load: 31, premium: false },
  { id: "nl-ams", country: "Netherlands", city: "Amsterdam", flag: "🇳🇱", lat: 52.3676, lng: 4.9041, load: 18, premium: false },
  { id: "fr-par", country: "France", city: "Paris", flag: "🇫🇷", lat: 48.8566, lng: 2.3522, load: 27, premium: false },
  { id: "jp-tok", country: "Japan", city: "Tokyo", flag: "🇯🇵", lat: 35.6762, lng: 139.6503, load: 52, premium: true },
  { id: "sg-sin", country: "Singapore", city: "Singapore", flag: "🇸🇬", lat: 1.3521, lng: 103.8198, load: 38, premium: true },
  { id: "ca-tor", country: "Canada", city: "Toronto", flag: "🇨🇦", lat: 43.6532, lng: -79.3832, load: 21, premium: false },
  { id: "au-syd", country: "Australia", city: "Sydney", flag: "🇦🇺", lat: -33.8688, lng: 151.2093, load: 34, premium: true },
  { id: "ch-zur", country: "Switzerland", city: "Zurich", flag: "🇨🇭", lat: 47.3769, lng: 8.5417, load: 15, premium: true },
  { id: "es-mad", country: "Spain", city: "Madrid", flag: "🇪🇸", lat: 40.4168, lng: -3.7038, load: 29, premium: false },
  { id: "pl-waw", country: "Poland", city: "Warsaw", flag: "🇵🇱", lat: 52.2297, lng: 21.0122, load: 12, premium: false },
];