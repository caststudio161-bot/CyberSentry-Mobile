// Browser preferences for CyberDiscover — persisted on the device as JSON.
const KEY = "cyberdiscover_prefs";

export const DEFAULT_PREFS = {
  sync_enabled: true, sync_bookmarks: true, sync_history: true, autofill_local: true, passwords_local: true,
  block_third_party: true, dnt: true, vpn_tunnel: true, scan_downloads: true,
  block_popups: true, clear_on_exit: false,
  engine: "CyberDiscover", save_search_history: true,
  sec_alerts: true, site_notifications: false, news_digest: false,
  bg_playback: true, autoplay_muted: true, drm_consent: false,
  concurrent_downloads: 3, dl_scan: true,
  // Appearance & tabs
  night_mode: false, data_saver: false, ad_block: true, ad_shield: true, show_tabs_bar: true,
  // Security & Web Assistants
  fraud_shield: true, video_assistant: true, shopping_assistant: true,
  // Cast
  cast_enabled: true, cast_target: "screen",
};

export function getPrefs() {
  try { return { ...DEFAULT_PREFS, ...JSON.parse(localStorage.getItem(KEY) || "{}") }; } catch (_) { return { ...DEFAULT_PREFS }; }
}
export function setPref(k, v) {
  const p = getPrefs();
  p[k] = v;
  try { localStorage.setItem(KEY, JSON.stringify(p)); } catch (_) {}
  return p;
}