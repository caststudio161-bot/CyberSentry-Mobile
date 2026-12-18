// Recognize the kind of device the app is running on and provide device-type
// dependent labels/messaging. phone = mobile handset; computer = laptop/desktop.
// A web app cannot read the OS device list, so detection is from the browser.

export function getDeviceKind() {
  const ua = navigator.userAgent || "";
  // iPadOS 13+ reports "Macintosh" with a touchscreen; treat tablets as computer
  // for messaging (the user distinguishes phone vs computer).
  const isTablet = /iPad|Tablet/i.test(ua) || (/Macintosh/.test(ua) && "ontouchend" in document);
  const isMobile = /Android|iPhone|iPod|Windows Phone|Mobile/i.test(ua) && !isTablet;
  return isMobile ? "phone" : "computer";
}

// Nominative — "Telefon" / "Komputer" (recognized-device label, Polish UI)
export function deviceWordPl(kind) {
  return kind === "phone" ? "Telefon" : "Komputer";
}

// Genitive — "telefonu" / "komputera" (e.g. "Skanuj wszystkie zasoby telefonu")
export function deviceGenPl(kind) {
  return kind === "phone" ? "telefonu" : "komputera";
}

// English label for admin panels and reports
export function deviceWordEn(kind) {
  return kind === "phone" ? "Phone" : "Computer";
}

export function isOnline() {
  return typeof navigator !== "undefined" ? navigator.onLine : true;
}

// Network connection type from the Network Information API.
// 'wifi' = home router / wifi, 'cellular' = mobile data, 'ethernet', 'bluetooth', 'unknown'.
export function getConnectionType() {
  const c = navigator.connection || navigator.mozConnection || navigator.webkitConnection;
  if (!c) return "unknown";
  return c.type || "unknown";
}

// Human label for the current network: home router (wifi) vs mobile data (cellular).
export function networkLabel(type) {
  if (type === "wifi") return "Home router (Wi-Fi)";
  if (type === "cellular") return "Mobile data";
  if (type === "ethernet") return "Ethernet / wired";
  if (type === "bluetooth") return "Bluetooth tethering";
  return "Unknown / this network";
}

// A device is "Active" if it reported activity within this window, else "Offline".
export const ACTIVE_WINDOW_MS = 15 * 60 * 1000;

export function deviceStatus(lastIso, now = Date.now()) {
  if (!lastIso) return "offline";
  const t = new Date(lastIso).getTime();
  if (Number.isNaN(t)) return "offline";
  return now - t <= ACTIVE_WINDOW_MS ? "active" : "offline";
}