// Tabs, favorites (bookmarks) and downloads storage for the CyberDiscover
// browser. Persisted on the device as JSON in localStorage.

const TABS_KEY = "cyberdiscover_tabs";
const FAV_KEY = "cyberdiscover_favorites";
const DL_KEY = "cyberdiscover_downloads";

function read(key, fallback) {
  try {
    const v = JSON.parse(localStorage.getItem(key) || "null");
    return v == null ? fallback : v;
  } catch (_) {
    return fallback;
  }
}
function write(key, val) {
  try { localStorage.setItem(key, JSON.stringify(val)); } catch (_) {}
}

export function newTabId() {
  return "t" + Date.now().toString(36) + Math.random().toString(36).slice(2, 6);
}

// ---- Tabs -----------------------------------------------------------------
export function getTabs() {
  const t = read(TABS_KEY, null);
  if (Array.isArray(t) && t.length > 0) {
    return t.map((tab) => ({
      ...tab,
      title: !tab.url || tab.title === "Start" ? "CyberDiscovery Browse" : tab.title
    }));
  }
  return [{ id: newTabId(), url: null, title: "CyberDiscovery Browse", blocked: false }];
}
export function saveTabs(tabs) { write(TABS_KEY, tabs || []); }

// ---- Favorites / bookmarks ------------------------------------------------
const DEFAULT_FAVS = [
  { url: "/discover", title: "CyberDiscovery Browse", at: 1700000000000 }
];

export function getFavorites() {
  const stored = read(FAV_KEY, null);
  if (Array.isArray(stored) && stored.length > 0) {
    const hasBrowse = stored.some((x) => x.title === "CyberDiscovery Browse" || x.url === "/discover");
    if (!hasBrowse) {
      return [...DEFAULT_FAVS, ...stored];
    }
    return stored;
  }
  return DEFAULT_FAVS;
}
export function saveFavorites(f) { write(FAV_KEY, f || []); }
export function isFavorite(url) { return getFavorites().some((x) => x.url === url); }
export function toggleFavorite(url, title) {
  const f = getFavorites();
  if (f.some((x) => x.url === url)) {
    saveFavorites(f.filter((x) => x.url !== url));
    return false;
  }
  saveFavorites([{ url, title: title || url, at: Date.now() }, ...f]);
  return true;
}

// ---- Downloads ------------------------------------------------------------
export function getDownloads() { return read(DL_KEY, []); }
export function saveDownloads(d) { write(DL_KEY, d || []); }
export function addDownload(item) {
  const d = getDownloads();
  const next = [{ ...item, at: Date.now() }, ...d].slice(0, 50);
  saveDownloads(next);
  return next;
}