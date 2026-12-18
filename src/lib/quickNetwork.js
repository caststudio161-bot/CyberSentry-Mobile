import { base44 } from "@/api/base44Client";

// Lightweight live network measurement using the browser's Network Information
// API + a fetch timing. Seeds a NetworkDiagnostic record so the dashboard
// performance chart shows "szybkość połączenia" at a glance without requiring a
// full manual diagnostics run.
export async function quickLiveMeasure(profile) {
  const conn = navigator.connection || navigator.mozConnection || navigator.webkitConnection;
  const online = navigator.onLine;
  const downlink = conn?.downlink || 0;
  const rtt = conn?.rtt || 0;
  let latency = 0;
  try {
    const t0 = performance.now();
    await fetch("https://api.base44.app/", { method: "HEAD", cache: "no-store", mode: "no-cors" });
    latency = Math.round(performance.now() - t0);
  } catch (_) {}
  let battery = 0;
  try {
    if (navigator.getBattery) {
      const b = await navigator.getBattery();
      battery = Math.round((b.level || 0) * 100);
    }
  } catch (_) {}
  const signal = downlink > 5 ? 4 : downlink > 2 ? 3 : downlink > 0.5 ? 2 : online ? 1 : 0;
  try {
    if (profile?.id) {
      return await base44.entities.NetworkDiagnostic.create({
        profile_id: profile.id,
        latency_ms: latency || rtt || 0,
        rtt_ms: rtt || 0,
        downlink_mbps: downlink || 0,
        signal_bars: signal,
        online,
        vpn_on: false,
        battery_pct: battery,
        checks_pass: online ? 1 : 0,
        checks_warn: 0,
        checks_fail: online ? 0 : 1,
      });
    }
  } catch (_) {}
  return null;
}