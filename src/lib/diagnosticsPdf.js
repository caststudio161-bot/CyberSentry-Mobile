import { jsPDF } from "jspdf";
import { base44 } from "@/api/base44Client";

// Gather live statistics for the diagnostics PDF: recent calls, missed/blocked
// calls, battery/power, GPS permission, NFC, radio/online and connection info.
export async function gatherDiagnosticsStats(profile) {
  const stats = {
    calls: [], missed: [], battery: null, gps: "unknown",
    nfc: false, online: navigator.onLine, connection: null,
  };
  try {
    if (profile) {
      const calls = await base44.entities.CallLog.filter({ profile_id: profile.id }, "-created_date", 10);
      stats.calls = calls;
      stats.missed = calls.filter((c) => c.call_type === "missed");
    }
  } catch (e) { /* ignore */ }
  try {
    if (navigator.getBattery) {
      const b = await navigator.getBattery();
      stats.battery = { level: Math.round(b.level * 100), charging: b.charging };
    }
  } catch (e) { /* ignore */ }
  try { stats.nfc = "NDEFReader" in window; } catch (e) { /* ignore */ }
  try {
    const c = navigator.connection || {};
    if (c.effectiveType) stats.connection = { type: c.effectiveType, downlink: c.downlink, rtt: c.rtt };
  } catch (e) { /* ignore */ }
  try {
    if (navigator.permissions) {
      const p = await navigator.permissions.query({ name: "geolocation" });
      stats.gps = p.state;
    }
  } catch (e) { /* ignore */ }
  return stats;
}

const CYAN = [34, 211, 238];
const DARK = [15, 23, 42];
const SLATE = [71, 85, 105];
const LINE = [226, 232, 240];

function shield(doc, x, y, size) {
  doc.setFillColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.roundedRect(x, y, size, size, 4, 4, "F");
  doc.setDrawColor(255, 255, 255);
  doc.setLineWidth(2);
  doc.line(x + size * 0.28, y + size * 0.54, x + size * 0.44, y + size * 0.7);
  doc.line(x + size * 0.44, y + size * 0.7, x + size * 0.72, y + size * 0.32);
}

function sectionTitle(doc, x, y, text) {
  shield(doc, x, y - 9, 12);
  doc.setFont("helvetica", "bold"); doc.setFontSize(12); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text(text, x + 20, y);
  doc.setDrawColor(LINE[0], LINE[1], LINE[2]); doc.setLineWidth(0.5);
  doc.line(x, y + 4, x + 515, y + 4);
  return y + 14;
}

function table(doc, x, y, cols, rows) {
  let cx = x;
  cols.forEach((c) => {
    doc.setFillColor(DARK[0], DARK[1], DARK[2]);
    doc.rect(cx, y, c.w, 18, "F");
    doc.setFont("helvetica", "bold"); doc.setFontSize(8); doc.setTextColor(226, 232, 240);
    doc.text(c.label, cx + 5, y + 12);
    cx += c.w;
  });
  y += 18;
  rows.forEach((r, ri) => {
    if (y > 780) { doc.addPage(); y = 50; }
    doc.setFillColor(ri % 2 === 0 ? 248 : 255, ri % 2 === 0 ? 250 : 255, ri % 2 === 0 ? 252 : 255);
    cx = x;
    r.forEach((cell, ci) => {
      doc.rect(cx, y, cols[ci].w, 16, "F");
      doc.setFont("helvetica", "normal"); doc.setFontSize(8); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
      doc.text(String(cell == null ? "—" : cell).slice(0, 80), cx + 5, y + 11);
      cx += cols[ci].w;
    });
    y += 16;
  });
  return y + 8;
}

function kvRow(doc, x, y, label, value) {
  doc.setFont("helvetica", "bold"); doc.setFontSize(9); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text(label, x, y);
  doc.setFont("helvetica", "normal"); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text(String(value ?? "—"), x + 150, y);
  return y + 14;
}

export function generateDiagnosticsPdf({ checks, profile, devices, maxDevices, stats }) {
  const doc = new jsPDF({ unit: "pt", format: "a4" });
  const W = doc.internal.pageSize.getWidth();
  const M = 40;

  // Header band
  doc.setFillColor(8, 12, 20); doc.rect(0, 0, W, 80, "F");
  shield(doc, M, 24, 32);
  doc.setTextColor(255, 255, 255); doc.setFont("helvetica", "bold"); doc.setFontSize(18);
  doc.text("CyberSentry", M + 44, 44);
  doc.setFont("helvetica", "normal"); doc.setFontSize(10); doc.setTextColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.text("SyncPower Mobile · Diagnostic Report", M + 44, 60);

  let y = 102;
  const now = new Date();
  const passN = checks.filter((c) => c.status === "pass").length;
  const warnN = checks.filter((c) => c.status === "warn").length;

  y = sectionTitle(doc, M, y, "General Information & Current Status");
  y = kvRow(doc, M, y, "Date and time:", now.toLocaleString());
  y = kvRow(doc, M, y, "User:", `${profile?.first_name || ""} ${profile?.last_name || ""}`);
  y = kvRow(doc, M, y, "Email:", profile?.email || "—");
  y = kvRow(doc, M, y, "Plan:", profile?.package_tier || "free");
  y = kvRow(doc, M, y, "Registered devices:", `${devices.length} / ${maxDevices}`);
  y = kvRow(doc, M, y, "Current status:", `${passN} checks passed, ${warnN} warnings, online: ${stats.online ? "yes" : "no"}`);
  y += 6;

  // Parameters table
  y = sectionTitle(doc, M, y, "Diagnostic Parameters (Component Tests)");
  if (y > 740) { doc.addPage(); y = 50; }
  y = table(doc, M, y,
    [{ w: 160, label: "Check" }, { w: 70, label: "Status" }, { w: 285, label: "Details" }],
    checks.map((c) => [c.name, String(c.status || "").toUpperCase(), c.detail])
  );

  // Threats & warnings
  const warns = checks.filter((c) => c.status === "warn");
  y = sectionTitle(doc, M, y, "Threats & Warnings");
  if (y > 760) { doc.addPage(); y = 50; }
  if (warns.length === 0) {
    doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
    doc.text("No threats detected. All key components are operational.", M, y); y += 14;
  } else {
    warns.forEach((w) => {
      if (y > 780) { doc.addPage(); y = 50; }
      doc.setFillColor(254, 243, 199); doc.rect(M, y - 10, 515, 14, "F");
      doc.setFont("helvetica", "bold"); doc.setFontSize(9); doc.setTextColor(146, 64, 14);
      doc.text(`! ${w.name}: ${w.detail}`, M + 5, y); y += 16;
    });
  }
  y += 4;

  // Statistics — calls
  y = sectionTitle(doc, M, y, "Statistics — Recent Calls & Blocks");
  if (y > 720) { doc.addPage(); y = 50; }
  y = table(doc, M, y,
    [{ w: 140, label: "Number" }, { w: 90, label: "Type" }, { w: 90, label: "Time" }, { w: 195, label: "Duration" }],
    stats.calls.map((c) => [c.phone_number, c.call_type, c.call_time, c.duration])
  );
  doc.setFont("helvetica", "bold"); doc.setFontSize(9); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text(`Recent blocks / missed: ${stats.missed.length}`, M, y); y += 14;

  // Connectivity & radios
  y = sectionTitle(doc, M, y, "Connectivity, Radio & Power");
  if (y > 720) { doc.addPage(); y = 50; }
  y = kvRow(doc, M, y, "Online:", stats.online ? "yes" : "no");
  y = kvRow(doc, M, y, "Network / Wi-Fi:", stats.connection ? `${stats.connection.type} · ${stats.connection.downlink} Mbps · ${stats.connection.rtt}ms` : "no data");
  y = kvRow(doc, M, y, "GPS:", stats.gps);
  y = kvRow(doc, M, y, "NFC:", stats.nfc ? "available" : "unavailable");
  y = kvRow(doc, M, y, "Cellular radio:", stats.connection ? `routing ${stats.connection.type} (SyncPower Mobile)` : "—");
  y = kvRow(doc, M, y, "Battery level:", stats.battery ? `${stats.battery.level}%` : "—");
  y = kvRow(doc, M, y, "Power:", stats.battery ? (stats.battery.charging ? "charging" : "on battery") : "—");
  y += 6;

  // Devices
  y = sectionTitle(doc, M, y, "Registered Devices");
  if (y > 740) { doc.addPage(); y = 50; }
  y = table(doc, M, y,
    [{ w: 180, label: "Device" }, { w: 180, label: "System" }, { w: 155, label: "Operator" }],
    devices.map((d) => [d.device_name, d.os_version, d.operator])
  );

  // Recommendations
  if (y > 720) { doc.addPage(); y = 50; }
  y = sectionTitle(doc, M, y, "Recommendations");
  const recs = [
    "Keep CyberSentry VPN and Antivirus enabled for full protection.",
    "Enable notifications to receive call and SMS alerts.",
    "Clear the app cache if it feels slow or storage usage is high.",
    "Register only trusted devices — your plan limits the count.",
    "Monitor battery and power; charge when the level drops below 20%.",
  ];
  recs.forEach((r) => {
    if (y > 780) { doc.addPage(); y = 50; }
    doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
    doc.text(`• ${r}`, M, y); y += 13;
  });

  // Footer
  doc.setDrawColor(LINE[0], LINE[1], LINE[2]); doc.setLineWidth(0.5);
  doc.line(M, 800, W - M, 800);
  shield(doc, M, 808, 10);
  doc.setFont("helvetica", "normal"); doc.setFontSize(8); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text("CyberSentry · SyncPower Dev & IT Solutions — diagnostic report generated automatically.", M + 16, 815);

  doc.save(`CyberSentry-Diagnostics-${now.getTime()}.pdf`);
}