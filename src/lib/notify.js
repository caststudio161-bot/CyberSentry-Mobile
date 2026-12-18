// Web Notifications helper. Uses the OS Notifications API so alerts, SMS and
// calls surface on the phone screen even when the app tab is backgrounded.
// True delivery when the app is fully closed requires a native mobile build
// (push); on web these fire while the app/tab is alive (open or backgrounded).

export function notifySupported() {
  return typeof window !== "undefined" && typeof Notification !== "undefined";
}

export function notifyPermission() {
  return notifySupported() ? Notification.permission : "unsupported";
}

export async function requestNotifyPermission() {
  if (!notifySupported()) return "unsupported";
  try { return await Notification.requestPermission(); } catch { return "denied"; }
}

export function showNotification(title, options = {}) {
  try {
    if (notifySupported() && Notification.permission === "granted") {
      const n = new Notification(title, {
        icon: "/icon.png",
        badge: "/icon.png",
        ...options,
      });
      n.onclick = () => { window.focus(); n.close(); };
      return n;
    }
  } catch (e) { /* ignore */ }
  return null;
}