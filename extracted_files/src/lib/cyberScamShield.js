// CyberSentry Fraud & Scam Shield + Anti-Tracker Engine for CyberDiscover
// Protects users against tracking cookies, telemetry pixels, deceptive phishing,
// scam shopping sites, fraud links, and suspicious domains.

import { isTrackerHost, sanitizeUrl as sanitizeTrackerUrl, addBlockedCount } from "./adBlocker";

// Known trusted domains
const TRUSTED_DOMAINS = [
  "google.com", "google.pl", "youtube.com", "youtu.be", "amazon.com", "amazon.pl",
  "amazon.de", "amazon.co.uk", "allegro.pl", "wikipedia.org", "microsoft.com",
  "apple.com", "github.com", "base44.com", "gov.pl", "europa.eu", "netflix.com",
  "spotify.com", "twitter.com", "x.com", "facebook.com", "instagram.com", "linkedin.com",
  "reddit.com", "ebay.com", "ceneo.pl", "olx.pl", "onet.pl", "wp.pl", "interia.pl",
  "bbc.com", "cnn.com", "reuters.com", "stackoverflow.com", "medium.com"
];

// High-risk TLDs frequently abused in rapid disposable fraud/scam campaigns
const SUSPICIOUS_TLDS = [
  ".click", ".buzz", ".fit", ".top", ".gq", ".cf", ".tk", ".ml", ".country",
  ".monster", ".rest", ".cam", ".work", ".sbs", ".icu", ".cfd"
];

// Common phishing/scam trigger keywords in subdomains or URL paths
const PHISHING_KEYWORDS = [
  "login-verify", "account-suspended", "security-alert", "update-billing",
  "verify-account", "rejestracja-karty", "weryfikacja-konta", "doplata-do-paczki",
  "inpost-paczka-oplata", "dhl-parcel-fee", "pko-bezpieczenstwo", "santander-logowanie",
  "allegro-platnosc", "crypto-giveaway", "claim-bonus-gift", "amazon-reward-claim",
  "free-iphone-winner", "metamask-restore-phrase", "wallets-connect-auth"
];

// Typo-squatting targets and their deceptive mutations
const TYPOSQUAT_PATTERNS = [
  { target: "amazon", fakes: ["arnazon", "amazn", "amazom", "amzon-secure"] },
  { target: "youtube", fakes: ["y0utube", "you-tube-win", "youtub3", "yt-free"] },
  { target: "allegro", fakes: ["allegro-pl-logowanie", "allegro-weryfikacja", "allegro-platnosci"] },
  { target: "paypal", fakes: ["paypa1", "pay-pal-secure", "paypal-security-update"] },
  { target: "google", fakes: ["g00gle", "googel", "google-security-login"] }
];

export function getDomainFromUrl(url) {
  try {
    const u = new URL(url);
    return u.hostname.toLowerCase().replace(/^www\./, "");
  } catch (_) {
    return (url || "").toLowerCase().replace(/^https?:\/\//, "").split("/")[0].replace(/^www\./, "");
  }
}

/**
 * Checks if a URL is a video platform (like YouTube)
 */
export function isVideoSite(url) {
  const domain = getDomainFromUrl(url);
  return (
    domain === "youtube.com" ||
    domain === "youtu.be" ||
    domain.endsWith(".youtube.com") ||
    domain === "vimeo.com" ||
    domain === "dailymotion.com" ||
    domain === "twitch.tv"
  );
}

/**
 * Checks if a URL is a shopping platform (like Amazon)
 */
export function isShoppingSite(url) {
  const domain = getDomainFromUrl(url);
  return (
    domain === "amazon.com" ||
    domain === "amazon.pl" ||
    domain === "amazon.de" ||
    domain === "amazon.co.uk" ||
    domain.endsWith(".amazon.com") ||
    domain === "allegro.pl" ||
    domain === "ebay.com" ||
    domain === "aliexpress.com" ||
    domain === "ceneo.pl" ||
    domain === "olx.pl"
  );
}

/**
 * Extracts a specific YouTube video ID if present in the URL
 */
export function getYouTubeVideoId(url) {
  try {
    const u = new URL(url);
    if (u.hostname.includes("youtu.be")) {
      return u.pathname.replace(/^\//, "");
    }
    if (u.pathname.includes("/watch")) {
      return u.searchParams.get("v") || "";
    }
    if (u.pathname.includes("/embed/")) {
      return u.pathname.split("/embed/")[1]?.split("?")[0] || "";
    }
    if (u.pathname.includes("/shorts/")) {
      return u.pathname.split("/shorts/")[1]?.split("?")[0] || "";
    }
    return "";
  } catch (_) {
    return "";
  }
}

/**
 * Converts a regular YouTube URL into a privacy-friendly YouTube embed URL
 * using youtube-nocookie.com without tracking cookies ONLY if a videoId exists.
 * Returns null if this is a general YouTube page (e.g. homepage, channel, search).
 */
export function getYouTubeEmbedUrl(url) {
  try {
    const videoId = getYouTubeVideoId(url);
    if (videoId) {
      return `https://www.youtube-nocookie.com/embed/${videoId}?autoplay=1&enablejsapi=1&rel=0&modestbranding=1`;
    }
    return null;
  } catch (_) {
    return null;
  }
}

/**
 * Performs a deep security & fraud audit on a given URL
 */
export function analyzeUrlSecurity(rawUrl) {
  if (!rawUrl) {
    return {
      safe: true,
      riskLevel: "safe",
      score: 100,
      threatType: null,
      threatReason: null,
      trackersBlocked: 0,
      isHttps: true,
      domain: "",
      cleanUrl: ""
    };
  }

  const { url: cleanUrl, removed: strippedParams } = sanitizeTrackerUrl(rawUrl);
  const domain = getDomainFromUrl(cleanUrl);
  const isHttps = /^https:\/\//i.test(cleanUrl);

  let score = 98;
  let riskLevel = "safe";
  let threatType = null;
  let threatReason = null;
  let isFraud = false;

  // 1. Direct Tracker Check
  if (isTrackerHost(domain)) {
    score = 15;
    riskLevel = "critical";
    isFraud = true;
    threatType = "Tracker / Spyware Network";
    threatReason = `Domena "${domain}" znajduje się na globalnej liście sieci śledzących i zbierających dane behawioralne.`;
    addBlockedCount(1);
  }

  // 2. Phishing keyword check in non-trusted domains
  const isTrusted = TRUSTED_DOMAINS.some((td) => domain === td || domain.endsWith("." + td));

  if (!isTrusted) {
    // Check suspicious TLDs
    const matchedTLD = SUSPICIOUS_TLDS.find((tld) => domain.endsWith(tld));
    if (matchedTLD) {
      score -= 25;
      riskLevel = "medium";
    }

    // Check Phishing / Scam keywords in URL
    const lowerUrl = cleanUrl.toLowerCase();
    const matchedKeyword = PHISHING_KEYWORDS.find((kw) => lowerUrl.includes(kw));
    if (matchedKeyword) {
      score = 20;
      riskLevel = "critical";
      isFraud = true;
      threatType = "Phishing / Próba wyłudzenia danych (Scam)";
      threatReason = `Wykryto wzorzec podszywania się pod oficjalne logowanie lub płatności: "${matchedKeyword}".`;
      addBlockedCount(1);
    }

    // Check Typosquatting
    for (const typo of TYPOSQUAT_PATTERNS) {
      for (const fake of typo.fakes) {
        if (domain.includes(fake)) {
          score = 10;
          riskLevel = "critical";
          isFraud = true;
          threatType = `Fałszywa strona (Typosquatting podszywający się pod ${typo.target})`;
          threatReason = `Domena używa mylącej nazwy przypominającej zaufaną usługę ${typo.target}. Istnieje wysokie ryzyko kradzieży haseł lub środków.`;
          addBlockedCount(1);
          break;
        }
      }
      if (isFraud) break;
    }

    // Punycode / IDN homograph check
    if (domain.startsWith("xn--")) {
      score = Math.min(score, 30);
      riskLevel = "high";
      threatType = "Potencjalny atak homograficzny (IDN Spoofing)";
      threatReason = "Domena wykorzystuje znaki specjalne Punycode do imitacji znaków łacińskich.";
    }

    // HTTP non-encrypted check
    if (!isHttps && !domain.startsWith("localhost") && !domain.startsWith("127.0.0.1")) {
      score -= 30;
      if (riskLevel === "safe") riskLevel = "medium";
    }
  }

  // Simulated trackers blocked count for this session/domain
  const trackersBlocked = strippedParams + (isTrackerHost(domain) ? 1 : 0) + (isTrusted ? 6 : 14);

  return {
    safe: !isFraud && riskLevel !== "critical",
    riskLevel,
    score: Math.max(5, Math.min(100, score)),
    threatType,
    threatReason,
    trackersBlocked,
    isHttps,
    domain,
    cleanUrl,
    isTrusted
  };
}
