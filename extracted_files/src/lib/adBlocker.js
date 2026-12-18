// AdShield — advanced ad & tracker filter for CyberDiscover.
// Curated blocklist of known ad-serving and tracking domains (EasyList /
// EasyPrivacy subset). The web app cannot intercept sub-resource requests
// inside a cross-origin iframe, so the filter works at three levels:
//   1. Navigation guard — blocks opening sites whose host is a known tracker.
//   2. URL sanitiser — strips known tracking query params before loading.
//   3. Reader mode — the LLM is instructed to exclude ads/trackers (ad-free).
// Gated to Pro / Ultimate / Business via hasCapability(profile, "adBlock").

const TRACKER_DOMAINS = [
  "doubleclick.net", "googleadservices.com", "googlesyndication.com", "google-analytics.com",
  "googletagmanager.com", "adservice.google.com", "adsense.google.com",
  "facebook.net", "facebook.com/tr", "connect.facebook.net",
  "amazon-adsystem.com", "pubmatic.com", "rubiconproject.com", "openx.net",
  "adnxs.com", "criteo.com", "criteo.net", "taboola.com", "outbrain.com",
  "scorecardresearch.com", "quantserve.com", "hotjar.com", "mixpanel.com",
  "segment.io", "amplitude.com", "fullstory.com", "clarity.ms",
  "ads.yahoo.com", "gemini.yahoo.com", "yandex.ru/metrika", "mc.yandex.ru",
  "tiktok.com/i18n/pixel", "analytics.tiktok.com",
  "linkedin.com/px", "ads.linkedin.com",
  "twitter.com/i/adsct", "analytics.twitter.com",
  "adroll.com", "bing.com/ads", "msn.com/ads",
  "adsterra.com", "propellerads.com", "popads.net", "popcash.net",
  "srv.buysellads.com", "serving-sys.com", "mediavine.com", "mediavine.com",
  "2leep.com", "adblade.com", "g.doubleclick.net",
];

const TRACKING_PARAMS = [
  "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
  "gclid", "gbraid", "wbraid", "fbclid", "msclkid", "yclid",
  "mc_eid", "mc_cid", "_hsenc", "_hsmi", "icid", "ito",
  "ttclid", "twclid", "li_fat_id", "pk_campaign", "pk_kwd",
  "ref", "ref_src", "ref_url", "referrer", "tracking_source",
];

export function isTrackerHost(hostname = "") {
  const h = hostname.toLowerCase().replace(/^www\./, "");
  return TRACKER_DOMAINS.some((d) => h === d || h.endsWith("." + d));
}

export function shouldBlockUrl(url) {
  try {
    const u = new URL(url);
    return isTrackerHost(u.hostname);
  } catch (_) {
    return false;
  }
}

export function sanitizeUrl(url) {
  try {
    const u = new URL(url);
    let removed = 0;
    TRACKING_PARAMS.forEach((p) => { if (u.searchParams.has(p)) { u.searchParams.delete(p); removed++; } });
    return { url: u.toString(), removed };
  } catch (_) {
    return { url, removed: 0 };
  }
}

export const TRACKER_COUNT_KEY = "cs_adshield_blocked";

export function getBlockedCount() {
  return parseInt(localStorage.getItem(TRACKER_COUNT_KEY) || "0", 10) || 0;
}

export function addBlockedCount(n = 1) {
  const v = getBlockedCount() + n;
  try { localStorage.setItem(TRACKER_COUNT_KEY, String(v)); } catch (_) {}
  return v;
}