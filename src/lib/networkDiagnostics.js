import { jsPDF } from "jspdf";
import { rpGet } from "@/lib/resellportal";
import { VPN_SERVERS } from "@/lib/packages";

const wait = (ms) => new Promise((r) => setTimeout(r, ms));

// Run a sequence of network/eSIM diagnostics. onStep(step) is called after
// each check completes so a terminal UI can stream output live. Steps flagged
// `comment: true` are advisory notes surfaced when a resource needs attention.
// Output is in English (diagnostic reports are generated in English).
export async function runNetworkDiagnostics({ profile, onStep }) {
  const steps = [];
  const emit = (s) => { steps.push(s); onStep && onStep(s); };

  // 1. Internet connectivity
  const online = navigator.onLine;
  await wait(350);
  emit({ key: "online", name: "Internet connectivity", status: online ? "pass" : "fail", detail: online ? "Device is connected to the internet" : "No internet connection", metric: online ? 1 : 0, metricLabel: "online" });
  if (!online) emit({ name: "NOTE: Connectivity", status: "warn", detail: "Check Wi-Fi or mobile data — network diagnostics are limited without internet.", comment: true });

  // 2. Connection type / quality (Network Information API)
  const c = navigator.connection || {};
  const connTxt = c.effectiveType ? `${c.effectiveType.toUpperCase()} · ~${c.downlink} Mbps · RTT ${c.rtt}ms` : "No Network Information API data";
  emit({ key: "conn", name: "Connection type / quality", status: c.effectiveType ? "pass" : "warn", detail: connTxt, metric: c.rtt || 0, metricLabel: "rtt_ms" });
  if (c.effectiveType && c.rtt > 300) emit({ name: "NOTE: Latency", status: "warn", detail: `High latency (${c.rtt}ms) — consider switching to Wi-Fi or another network.`, comment: true });

  // 3. ResellPortal API reachability + latency probe (eSIM Base URL)
  const t0 = performance.now();
  const r = await rpGet("/services");
  const t1 = performance.now();
  const latency = Math.round(t1 - t0);
  emit({ key: "rp", name: "ResellPortal API (eSIM)", status: r.ok ? "pass" : "fail", detail: r.ok ? `Reachable · response ${latency}ms` : `No response: ${r.error || "error"}`, metric: latency, metricLabel: "latency_ms" });
  if (!r.ok) emit({ name: "NOTE: ResellPortal", status: "warn", detail: "Could not connect to the eSIM API — check credentials or try again.", comment: true });

  // 4. Active eSIM numbers — only purchased numbers from ResellPortal
  let numbers = [];
  if (r.ok) {
    numbers = (r.data?.services || []).filter((s) => (s.type || "").toLowerCase().includes("esim") || s.iccid || s.number);
    emit({ key: "numbers", name: "Active eSIM numbers", status: numbers.length ? "pass" : "warn", detail: numbers.length ? `Found ${numbers.length} eSIM number(s) from ResellPortal` : "No purchased eSIM numbers", metric: numbers.length, metricLabel: "count" });
    if (!numbers.length) emit({ name: "NOTE: eSIM numbers", status: "warn", detail: "No numbers available for calls. Order an eSIM in WebShop to enable calling customers.", comment: true });
  } else {
    emit({ key: "numbers", name: "Active eSIM numbers", status: "warn", detail: "Skipped — ResellPortal API unavailable.", metric: 0, metricLabel: "count" });
  }

  // 5. VPN status (restored from profile)
  const vpnOn = !!(profile && profile.vpn_connected);
  const srv = profile && profile.vpn_server_id ? VPN_SERVERS.find((s) => s.id === profile.vpn_server_id) : null;
  emit({ key: "vpn", name: "VPN status", status: vpnOn ? "pass" : "warn", detail: vpnOn ? `Connected · ${srv ? `${srv.flag} ${srv.city}` : "server"} (AES-256)` : "Disconnected — connect VPN for encrypted traffic", metric: vpnOn ? 1 : 0, metricLabel: "vpn" });
  if (!vpnOn) emit({ name: "NOTE: VPN", status: "warn", detail: "VPN inactive — traffic is not encrypted. Enable VPN in the VPN tab.", comment: true });

  // 6. Battery / power
  let battery = null;
  try {
    if (navigator.getBattery) {
      const b = await navigator.getBattery();
      battery = { level: Math.round(b.level * 100), charging: b.charging };
      emit({ key: "battery", name: "Power / battery", status: battery.level > 15 ? "pass" : "warn", detail: `Battery ${battery.level}% · ${battery.charging ? "charging" : "on battery"}`, metric: battery.level, metricLabel: "battery_pct" });
      if (battery.level <= 15 && !battery.charging) emit({ name: "NOTE: Battery", status: "warn", detail: "Low battery — charge the device to avoid call interruptions.", comment: true });
    } else {
      emit({ key: "battery", name: "Power / battery", status: "warn", detail: "Battery API unavailable in this browser.", metric: 0, metricLabel: "battery_pct" });
    }
  } catch (e) {
    emit({ key: "battery", name: "Power / battery", status: "warn", detail: "Could not read battery status.", metric: 0, metricLabel: "battery_pct" });
  }

  // 7. Signal strength (derived from connectivity)
  const signal = online ? (c.effectiveType ? Math.max(1, Math.min(4, Math.round(4 - (c.rtt || 200) / 120))) : 3) : 0;
  emit({ key: "signal", name: "SyncPower Mobile signal strength", status: signal >= 3 ? "pass" : signal >= 1 ? "warn" : "fail", detail: `${signal}/4 bars · ${online ? "network available" : "no network"}`, metric: signal, metricLabel: "signal_bars" });
  if (signal < 2) emit({ name: "NOTE: Signal", status: "warn", detail: "Weak signal — voice call quality may be reduced.", comment: true });

  const realChecks = steps.filter((s) => !s.comment);
  return {
    steps,
    numbers,
    summary: {
      pass: realChecks.filter((s) => s.status === "pass").length,
      warn: realChecks.filter((s) => s.status === "warn").length,
      fail: realChecks.filter((s) => s.status === "fail").length,
      latency, online, vpnOn, signal, battery, downlink: c.downlink || 0, rtt: c.rtt || 0,
    },
  };
}

// --- PDF helpers ---
const CYAN = [34, 211, 238];
const DARK = [15, 23, 42];
const SLATE = [71, 85, 105];
const LINE = [226, 232, 240];
const EMER = [16, 185, 129];
const AMBER = [245, 158, 11];
const RED = [239, 68, 68];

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
  return y + 16;
}

function kvRow(doc, x, y, label, value) {
  doc.setFont("helvetica", "bold"); doc.setFontSize(9); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text(label, x, y);
  doc.setFont("helvetica", "normal"); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text(String(value == null ? "—" : value), x + 160, y);
  return y + 14;
}

function table(doc, x, y, cols, rows) {
  let cx = x;
  cols.forEach((col) => {
    doc.setFillColor(DARK[0], DARK[1], DARK[2]);
    doc.rect(cx, y, col.w, 18, "F");
    doc.setFont("helvetica", "bold"); doc.setFontSize(8); doc.setTextColor(226, 232, 240);
    doc.text(col.label, cx + 5, y + 12);
    cx += col.w;
  });
  y += 18;
  rows.forEach((r, ri) => {
    if (y > 780) { doc.addPage(); y = 50; }
    doc.setFillColor(ri % 2 === 0 ? 248 : 255, ri % 2 === 0 ? 250 : 255, ri % 2 === 0 ? 252 : 255);
    cx = x;
    r.forEach((cell, ci) => {
      doc.rect(cx, y, cols[ci].w, 16, "F");
      doc.setFont("helvetica", "normal"); doc.setFontSize(8); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
      doc.text(String(cell == null ? "—" : cell).slice(0, 90), cx + 5, y + 11);
      cx += cols[ci].w;
    });
    y += 16;
  });
  return y + 8;
}

// Horizontal bar chart for a single metric series.
function barChart(doc, x, y, w, h, values, labels, color, maxScale) {
  const max = maxScale || Math.max(1, ...values);
  const n = values.length;
  const bw = (w - 8) / Math.max(1, n);
  doc.setDrawColor(LINE[0], LINE[1], LINE[2]); doc.setLineWidth(0.5);
  doc.rect(x, y, w, h, "S");
  values.forEach((v, i) => {
    const bh = (v / max) * (h - 18);
    const bx = x + 4 + i * bw;
    const by = y + h - 12 - bh;
    doc.setFillColor(color[0], color[1], color[2]);
    doc.rect(bx, by, bw - 6, Math.max(2, bh), "F");
    doc.setFont("helvetica", "bold"); doc.setFontSize(7); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
    doc.text(String(Math.round(v)), bx + 2, y + h - 3);
  });
  doc.setFont("helvetica", "normal"); doc.setFontSize(7); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  labels.forEach((l, i) => {
    doc.text(String(l).slice(0, 14), x + 4 + i * bw + 2, y + h + 8);
  });
  return y + h + 16;
}

// Generate a network diagnostics PDF in English with details, charts and the
// resources that were checked.
export function generateNetworkDiagnosticsPdf({ steps, numbers, summary, profile, scanHistory }) {
  const doc = new jsPDF({ unit: "pt", format: "a4" });
  const W = doc.internal.pageSize.getWidth();
  const M = 40;

  doc.setFillColor(8, 12, 20); doc.rect(0, 0, W, 80, "F");
  shield(doc, M, 24, 32);
  doc.setTextColor(255, 255, 255); doc.setFont("helvetica", "bold"); doc.setFontSize(18);
  doc.text("CyberSentry", M + 44, 44);
  doc.setFont("helvetica", "normal"); doc.setFontSize(10); doc.setTextColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.text("SyncPower Mobile · Network Diagnostics Report", M + 44, 60);

  let y = 102;
  const now = new Date();
  const realChecks = steps.filter((s) => !s.comment);

  y = sectionTitle(doc, M, y, "Diagnostic Summary");
  y = kvRow(doc, M, y, "Date and time:", now.toLocaleString());
  y = kvRow(doc, M, y, "User:", `${profile?.first_name || ""} ${profile?.last_name || ""}`);
  y = kvRow(doc, M, y, "Email:", profile?.email || "—");
  y = kvRow(doc, M, y, "Diagnostic result:", `${summary.pass} OK · ${summary.warn} warnings · ${summary.fail} errors`);
  y = kvRow(doc, M, y, "Connectivity:", summary.online ? "online" : "offline");
  y = kvRow(doc, M, y, "VPN:", summary.vpnOn ? "connected" : "disconnected");
  y = kvRow(doc, M, y, "eSIM numbers (purchased):", String(numbers.length));
  y += 6;

  // Diagnostics table
  y = sectionTitle(doc, M, y, "Test Results — Network Diagnostics");
  if (y > 740) { doc.addPage(); y = 50; }
  y = table(doc, M, y,
    [{ w: 170, label: "Check" }, { w: 60, label: "Status" }, { w: 285, label: "Details" }],
    realChecks.map((s) => [s.name, String(s.status || "").toUpperCase(), s.detail])
  );

  // Comments / warnings
  const comments = steps.filter((s) => s.comment);
  y = sectionTitle(doc, M, y, "Comments & Notes");
  if (y > 760) { doc.addPage(); y = 50; }
  if (!comments.length) {
    doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
    doc.text("No notes — all key resources are operational.", M, y); y += 14;
  } else {
    comments.forEach((w) => {
      if (y > 780) { doc.addPage(); y = 50; }
      doc.setFillColor(254, 243, 199); doc.rect(M, y - 10, 515, 14, "F");
      doc.setFont("helvetica", "bold"); doc.setFontSize(9); doc.setTextColor(146, 64, 14);
      doc.text(`! ${w.detail}`, M + 5, y); y += 16;
    });
  }
  y += 6;

  // Chart: latency per timed check
  const timed = realChecks.filter((s) => s.metricLabel === "latency_ms" || s.metricLabel === "rtt_ms");
  if (timed.length) {
    y = sectionTitle(doc, M, y, "Chart — Response Latency (ms)");
    if (y > 680) { doc.addPage(); y = 50; }
    y = barChart(doc, M, y, 515, 110, timed.map((s) => s.metric), timed.map((s) => s.name.slice(0, 14)), CYAN);
  }

  // Chart: signal + battery
  y = sectionTitle(doc, M, y, "Chart — Signal Strength & Battery");
  if (y > 600) { doc.addPage(); y = 50; }
  const sig = realChecks.find((s) => s.metricLabel === "signal_bars");
  const bat = realChecks.find((s) => s.metricLabel === "battery_pct");
  y = barChart(doc, M, y, 250, 100, [sig ? sig.metric : 0], ["Signal /4"], EMER, 4);
  y = barChart(doc, M, y, 250, 100, [bat ? bat.metric : 0], ["Battery %"], AMBER, 100);

  // Active numbers table
  if (numbers.length) {
    y = sectionTitle(doc, M, y, "Resource — Purchased eSIM Numbers (ResellPortal)");
    if (y > 740) { doc.addPage(); y = 50; }
    y = table(doc, M, y,
      [{ w: 200, label: "Number" }, { w: 200, label: "ICCID" }, { w: 115, label: "Status" }],
      numbers.map((s) => [s.number || s.name || "eSIM", s.iccid || s.code || "—", "active"])
    );
  }

  // Security history — recent scans + detected threats (from ScanLog)
  if (scanHistory && scanHistory.length) {
    if (y > 700) { doc.addPage(); y = 50; }
    y = sectionTitle(doc, M, y, "Security History (Scans)");
    const totalFound = scanHistory.reduce((a, s) => a + (s.threats_found || 0), 0);
    const totalBlocked = scanHistory.reduce((a, s) => a + (s.threats_blocked || 0), 0);
    y = kvRow(doc, M, y, "Number of scans:", String(scanHistory.length));
    y = kvRow(doc, M, y, "Threats detected:", String(totalFound));
    y = kvRow(doc, M, y, "Threats blocked:", String(totalBlocked));
    y += 4;
    if (y > 620) { doc.addPage(); y = 50; }
    y = sectionTitle(doc, M, y, "Chart — Threats Detected in Recent Scans");
    const recent = scanHistory.slice(0, 10).reverse();
    y = barChart(doc, M, y, 515, 110, recent.map((s) => s.threats_found || 0), recent.map((s) => new Date(s.scan_date).toLocaleDateString()), RED);
    const detected = [];
    scanHistory.forEach((s) => {
      if (s.threat_details) {
        try {
          const items = JSON.parse(s.threat_details);
          items.forEach((it) => detected.push([`${s.scan_type} · ${new Date(s.scan_date).toLocaleDateString()}`, it.file || it.name || "—", it.type || "—", it.severity || "—"]));
        } catch (e) {}
      }
    });
    if (detected.length) {
      if (y > 720) { doc.addPage(); y = 50; }
      y = sectionTitle(doc, M, y, "Detected Threats — Details (Files)");
      y = table(doc, M, y,
        [{ w: 150, label: "Scan" }, { w: 190, label: "File" }, { w: 110, label: "Type" }, { w: 65, label: "Severity" }],
        detected.slice(0, 20)
      );
    }
  }

  // Recommendations
  if (y > 720) { doc.addPage(); y = 50; }
  y = sectionTitle(doc, M, y, "Recommendations");
  const recs = [
    "Keep VPN enabled for encrypted traffic and data protection.",
    "Activate ordered eSIM numbers in the Mobile tab to call customers.",
    "Monitor ResellPortal API latency — above 500ms affects number registration.",
    "Charge the battery below 15% to avoid interrupting active calls.",
    "Run diagnostics after every number change or network switch.",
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
  doc.text("CyberSentry · SyncPower Dev & IT Solutions — network diagnostics report generated automatically.", M + 16, 815);

  doc.save(`CyberSentry-Network-Diagnostics-${now.getTime()}.pdf`);
}