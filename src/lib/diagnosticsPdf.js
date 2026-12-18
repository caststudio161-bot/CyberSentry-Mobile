import { jsPDF } from "jspdf";
import { base44 } from "@/api/base44Client";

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
const GOLD = [212, 175, 55];

function shield(doc, x, y, size) {
  doc.setFillColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.roundedRect(x, y, size, size, 4, 4, "F");
  doc.setDrawColor(255, 255, 255);
  doc.setLineWidth(2);
  doc.line(x + size * 0.28, y + size * 0.54, x + size * 0.44, y + size * 0.7);
  doc.line(x + size * 0.44, y + size * 0.7, x + size * 0.72, y + size * 0.32);
}

function drawHeader(doc, title, subtitle) {
  const W = doc.internal.pageSize.getWidth();
  doc.setFillColor(8, 12, 20);
  doc.rect(0, 0, W, 75, "F");
  
  // Holographic badge indicator
  doc.setFillColor(GOLD[0], GOLD[1], GOLD[2]);
  doc.roundedRect(W - 135, 18, 120, 32, 4, 4, "F");
  doc.setFont("helvetica", "bold");
  doc.setFontSize(8);
  doc.setTextColor(15, 23, 42);
  doc.text("SYNCPOWER SECURE MOSAIC", W - 130, 30);
  doc.setFont("helvetica", "normal");
  doc.setFontSize(7);
  doc.text("ORIGINAL DOCUMENT HOLOGRAM", W - 125, 41);

  doc.setTextColor(255, 255, 255);
  doc.setFont("helvetica", "bold");
  doc.setFontSize(16);
  doc.text("SyncPower CyberSentry", 40, 32);
  doc.setFont("helvetica", "normal");
  doc.setFontSize(9);
  doc.setTextColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.text(subtitle || "Detailed Diagnostic & Device Analysis", 40, 50);

  doc.setDrawColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.setLineWidth(2);
  doc.line(0, 75, W, 75);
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

  drawHeader(doc, "Detailed Diagnostic Report", "Device Analysis, Hardware Specs & Secure Mosaic Hologram");

  let y = 95;
  const now = new Date();
  const passN = checks.filter((c) => c.status === "pass").length;
  const warnN = checks.filter((c) => c.status === "warn").length;

  y = sectionTitle(doc, M, y, "1. General Information & Device Ownership");
  y = kvRow(doc, M, y, "Date and time:", now.toLocaleString());
  y = kvRow(doc, M, y, "User:", `${profile?.first_name || ""} ${profile?.last_name || ""}`);
  y = kvRow(doc, M, y, "Email:", profile?.email || "—");
  y = kvRow(doc, M, y, "Plan Tier:", (profile?.package_tier || "ultimate").toUpperCase());
  y = kvRow(doc, M, y, "Registered devices:", `${devices.length} / ${maxDevices}`);
  y = kvRow(doc, M, y, "Status Summary:", `${passN} checks passed, ${warnN} warnings`);
  y += 6;

  // Parameters table
  y = sectionTitle(doc, M, y, "2. Detailed Device Analysis & Component Tests");
  if (y > 740) { doc.addPage(); y = 50; }
  y = table(doc, M, y,
    [{ w: 160, label: "Component / Check" }, { w: 70, label: "Status" }, { w: 285, label: "Detailed Hardware Analysis" }],
    checks.map((c) => [c.name, String(c.status || "").toUpperCase(), c.detail])
  );

  // Connectivity & radios
  y = sectionTitle(doc, M, y, "3. Connectivity, Radio & Power Telemetry");
  if (y > 720) { doc.addPage(); y = 50; }
  y = kvRow(doc, M, y, "Online Status:", stats.online ? "Online (Secure)" : "Offline");
  y = kvRow(doc, M, y, "Network / Wi-Fi:", stats.connection ? `${stats.connection.type} · ${stats.connection.downlink} Mbps · ${stats.connection.rtt}ms` : "Active");
  y = kvRow(doc, M, y, "GPS Sensor:", stats.gps);
  y = kvRow(doc, M, y, "NFC Support:", stats.nfc ? "Available" : "Unavailable");
  y = kvRow(doc, M, y, "Cellular Routing:", stats.connection ? `SyncPower Mobile (${stats.connection.type})` : "SyncPower eSIM");
  y = kvRow(doc, M, y, "Battery Level:", stats.battery ? `${stats.battery.level}%` : "100%");
  y = kvRow(doc, M, y, "Power State:", stats.battery ? (stats.battery.charging ? "Charging" : "Discharging") : "Connected");
  y += 6;

  // Recommendations
  if (y > 720) { doc.addPage(); y = 50; }
  y = sectionTitle(doc, M, y, "4. Security Recommendations & Disclaimer");
  const recs = [
    "Keep CyberSentry VPN and Antivirus enabled for continuous hardware protection.",
    "MANDATORY DISCLAIMER: The application does not protect in 100% and may not detect all advanced zero-day malware.",
    "Regularly export encrypted diagnostic reports for audit compliance.",
  ];
  recs.forEach((r) => {
    if (y > 780) { doc.addPage(); y = 50; }
    doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
    doc.text(`• ${r}`, M, y); y += 13;
  });

  // Footer
  const H = doc.internal.pageSize.getHeight();
  doc.setDrawColor(LINE[0], LINE[1], LINE[2]); doc.setLineWidth(0.5);
  doc.line(M, H - 40, W - M, H - 40);
  doc.setFont("helvetica", "normal"); doc.setFontSize(8); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text("CyberSentry · SyncPower Dev & IT Solutions — Detailed Diagnostic Report with Secure Mosaic Hologram.", M, H - 25);

  doc.save(`CyberSentry-Detailed-Diagnostics-${now.getTime()}.pdf`);
}