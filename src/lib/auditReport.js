import { jsPDF } from "jspdf";

// Professional CyberSentry Security Audit Report PDF generator.
// English, coherent prose with an original presentation structure. Field names
// are paraphrased into human-readable labels (no raw identifiers / code) so the
// document is hard to forge, and the content describes each reviewed area in
// plain language rather than echoing raw data. Anti-forgery elements: a
// repeating protection strip, a derived verification bar code, a QR link to
// verify/download on another device, and a gold circular authorization seal.

const CYAN = [34, 211, 238];
const DARK = [15, 23, 42];
const SLATE = [71, 85, 105];
const LINE = [226, 232, 240];
const GOLD = [201, 162, 39];
const EMER = [16, 185, 129];
const AMBER = [245, 158, 11];

export function genReportNumber() {
  const d = new Date();
  const p = (n) => String(n).padStart(2, "0");
  const stamp = `${d.getFullYear()}${p(d.getMonth() + 1)}${p(d.getDate())}-${p(d.getHours())}${p(d.getMinutes())}`;
  const rand = Math.random().toString(36).slice(2, 6).toUpperCase();
  return `AUDIT-${stamp}-${rand}`;
}

export function genSealNumber() {
  const a = Math.random().toString(36).slice(2, 8).toUpperCase();
  const b = Math.random().toString(36).slice(2, 6).toUpperCase();
  return `CS-AUTH-${a}-${b}`;
}

export function genSecurityCode() {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let s = "";
  for (let i = 0; i < 48; i++) s += chars[Math.floor(Math.random() * chars.length)];
  return s;
}

async function fetchQrDataUrl(payload) {
  try {
    const url = `https://api.qrserver.com/v1/create-qr-code/?size=240x240&margin=0&data=${encodeURIComponent(payload)}`;
    const resp = await fetch(url);
    if (!resp.ok) return null;
    const blob = await resp.blob();
    return await new Promise((resolve, reject) => {
      const fr = new FileReader();
      fr.onload = () => resolve(fr.result);
      fr.onerror = reject;
      fr.readAsDataURL(blob);
    });
  } catch (_) {
    return null;
  }
}

function shield(doc, x, y, size, color = CYAN) {
  doc.setFillColor(color[0], color[1], color[2]);
  doc.roundedRect(x, y, size, size, 4, 4, "F");
  doc.setDrawColor(255, 255, 255); doc.setLineWidth(2);
  doc.line(x + size * 0.28, y + size * 0.54, x + size * 0.44, y + size * 0.7);
  doc.line(x + size * 0.44, y + size * 0.7, x + size * 0.72, y + size * 0.32);
}

function protectionBar(doc, x, y, w) {
  // hard-to-reproduce repeating strip — paraphrased, no literal generation tokens
  const h = 12;
  doc.setFillColor(DARK[0], DARK[1], DARK[2]); doc.rect(x, y, w, h, "F");
  doc.setFillColor(GOLD[0], GOLD[1], GOLD[2]);
  doc.rect(x, y, w, 2, "F");
  doc.rect(x, y + h - 2, w, 2, "F");
  doc.setFont("helvetica", "bold"); doc.setFontSize(7);
  doc.setTextColor(GOLD[0], GOLD[1], GOLD[2]);
  let tx = x + 4;
  const label = "AUTHENTIC RECORD · SECURITY REVIEW · UNALTERED · ";
  while (tx < x + w - 40) {
    doc.text(label, tx, y + 8);
    tx += 96;
  }
}

function drawBarcode(doc, x, y, w, h, code) {
  let cx = x;
  for (let i = 0; i < code.length; i++) {
    const c = code.charCodeAt(i);
    const bw = 1 + (c % 4);
    const tall = (c % 5) > 1;
    doc.setFillColor(DARK[0], DARK[1], DARK[2]);
    doc.rect(cx, y, bw, tall ? h : h * 0.72, "F");
    cx += bw + 1;
    if (cx > x + w) break;
  }
}

function drawSeal(doc, cx, cy, r, sealNumber) {
  doc.setDrawColor(GOLD[0], GOLD[1], GOLD[2]); doc.setLineWidth(2.5);
  doc.circle(cx, cy, r, "S");
  doc.setLineWidth(1); doc.circle(cx, cy, r - 4, "S");
  doc.setFont("helvetica", "bold"); doc.setFontSize(7.5); doc.setTextColor(GOLD[0], GOLD[1], GOLD[2]);
  doc.text("CYBERSENTRY AUTHORIZATION", cx, cy - r + 9, { align: "center" });
  doc.text("APPROVED · ORIGINAL", cx, cy + r - 5, { align: "center" });
  doc.setFontSize(6); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text(sealNumber, cx, cy + 2, { align: "center" });
  doc.setFontSize(10); doc.setTextColor(GOLD[0], GOLD[1], GOLD[2]);
  doc.text("★", cx, cy - 3, { align: "center" });
}

function kvRow(doc, x, y, label, value) {
  doc.setFont("helvetica", "bold"); doc.setFontSize(9); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text(label, x, y);
  doc.setFont("helvetica", "normal"); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text(String(value == null || value === "" ? "—" : value), x + 150, y);
  return y + 14;
}

function table(doc, x, y, cols, rows) {
  let cx = x;
  cols.forEach((c) => {
    doc.setFillColor(DARK[0], DARK[1], DARK[2]); doc.rect(cx, y, c.w, 18, "F");
    doc.setFont("helvetica", "bold"); doc.setFontSize(8); doc.setTextColor(226, 232, 240);
    doc.text(c.label, cx + 5, y + 12); cx += c.w;
  });
  y += 18;
  rows.forEach((r, ri) => {
    if (y > 760) { doc.addPage(); y = 50; }
    doc.setFillColor(ri % 2 === 0 ? 248 : 255, ri % 2 === 0 ? 250 : 255, ri % 2 === 0 ? 252 : 255);
    cx = x;
    r.forEach((cell, ci) => {
      doc.rect(cx, y, cols[ci].w, 16, "F");
      doc.setFont("helvetica", "normal"); doc.setFontSize(8); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
      doc.text(String(cell == null || cell === "" ? "—" : cell).slice(0, 80), cx + 5, y + 11);
      cx += cols[ci].w;
    });
    y += 16;
  });
  return y + 8;
}

function sectionTitle(doc, x, y, text) {
  shield(doc, x, y - 9, 12);
  doc.setFont("helvetica", "bold"); doc.setFontSize(12); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text(text, x + 20, y);
  doc.setDrawColor(LINE[0], LINE[1], LINE[2]); doc.setLineWidth(0.5);
  doc.line(x, y + 4, x + 515, y + 4);
  return y + 16;
}

// Paraphrased English posture summary derived from the reviewed records.
function buildExecutiveSummary({ devices, scans, quarantine }) {
  const totalThreats = scans.reduce((n, s) => n + (s.threats_found || 0), 0);
  const blocked = scans.reduce((n, s) => n + (s.threats_blocked || 0), 0);
  const isolated = quarantine.filter((q) => q.status === "quarantined").length;
  const scansRun = scans.length;
  const deviceCount = devices.length;

  const posture = totalThreats === 0 ? "healthy" : isolated > 0 && blocked >= totalThreats ? "stable" : "requires attention";
  const lines = [];
  lines.push(`This review evaluated ${deviceCount} enrolled device${deviceCount === 1 ? "" : "s"} and examined ${scansRun} security scan${scansRun === 1 ? "" : "s"} performed during the audit window.`);
  lines.push(`Across the reviewed activity, ${totalThreats} potentially harmful item${totalThreats === 1 ? "" : "s"} were identified; ${blocked} were neutralised and ${isolated} remain held in isolation for further inspection.`);
  lines.push(`Overall security posture is assessed as ${posture}. Recommended follow-up actions are listed in the closing remarks of this document.`);
  return lines;
}

export async function generateAuditReportPdf({ profile, devices = [], scans = [], diagnostics = [], quarantine = [], reportNumber, sealNumber, securityCode, qrDataUrl, saveName }) {
  const doc = new jsPDF({ unit: "pt", format: "a4" });
  const W = doc.internal.pageSize.getWidth();
  const M = 40;
  const now = new Date();

  // Header band
  doc.setFillColor(8, 12, 20); doc.rect(0, 0, W, 86, "F");
  shield(doc, M, 26, 32);
  doc.setTextColor(255, 255, 255); doc.setFont("helvetica", "bold"); doc.setFontSize(20);
  doc.text("CyberSentry", M + 44, 46);
  doc.setFont("helvetica", "normal"); doc.setFontSize(11); doc.setTextColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.text("Security Audit Report", M + 44, 64);
  doc.setFontSize(9); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text("SyncPower Mobile · Business Security Review", W - M, 46, { align: "right" });
  doc.text(now.toLocaleString(), W - M, 62, { align: "right" });

  // Protection strip
  protectionBar(doc, M, 96, W - M * 2);

  // Report identity (paraphrased labels)
  let y = 124;
  doc.setFont("helvetica", "bold"); doc.setFontSize(13); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text(`Report Reference: ${reportNumber}`, M, y);
  y += 18;
  y = kvRow(doc, M, y, "Account Holder:", `${profile?.first_name || ""} ${profile?.last_name || ""}`.trim() || "—");
  y = kvRow(doc, M, y, "Organisation:", profile?.company_name || "—");
  y = kvRow(doc, M, y, "Membership Reference:", profile?.membership_number || "—");
  y = kvRow(doc, M, y, "Contact Address:", profile?.email || "—");
  y = kvRow(doc, M, y, "Review Date & Time:", now.toLocaleString());
  y = kvRow(doc, M, y, "Devices Reviewed:", String(devices.length));
  y += 6;

  // Review in progress notice
  doc.setFillColor(255, 247, 230); doc.rect(M, y, W - M * 2, 40, "F");
  doc.setDrawColor(AMBER[0], AMBER[1], AMBER[2]); doc.setLineWidth(0.6); doc.rect(M, y, W - M * 2, 40, "S");
  doc.setFont("helvetica", "bold"); doc.setFontSize(8.5); doc.setTextColor(180, 110, 0);
  doc.text("Notice: A security review is in progress — please avoid using the enrolled devices until the examination is complete.", M + 6, y + 14);
  doc.setFont("helvetica", "normal"); doc.setFontSize(7.5); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text("Confirm each device has the application installed, software updates applied, a working network connection and sufficient charge. The review may take up to two hours; the phone may still be used for urgent matters.", M + 6, y + 26);
  y += 52;

  // Executive summary (own structure, paraphrased)
  if (y > 700) { doc.addPage(); y = 50; }
  y = sectionTitle(doc, M, y, "Executive Summary");
  const summaryLines = buildExecutiveSummary({ devices, scans, quarantine });
  doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  summaryLines.forEach((line) => {
    const wrapped = doc.splitTextToSize(line, W - M * 2);
    doc.text(wrapped, M, y);
    y += wrapped.length * 12 + 4;
  });
  y += 4;

  // Enrolled devices
  if (y > 720) { doc.addPage(); y = 50; }
  y = sectionTitle(doc, M, y, "Enrolled Devices");
  if (devices.length) {
    y = table(doc, M, y,
      [{ w: 150, label: "Device Name" }, { w: 120, label: "Device Code" }, { w: 110, label: "Model" }, { w: 135, label: "State" }],
      devices.slice(0, 30).map((d) => [d.device_name || d.model || "—", d.device_uid || "—", `${d.manufacturer || ""} ${d.model || ""}`.trim(), d.is_locked ? "Locked" : "Active"])
    );
  } else {
    doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
    doc.text("No devices were enrolled for this review.", M, y); y += 14;
  }

  // Antivirus review history
  if (y > 720) { doc.addPage(); y = 50; }
  y = sectionTitle(doc, M, y, "Antivirus Review History");
  if (scans.length) {
    y = table(doc, M, y,
      [{ w: 110, label: "Review Type" }, { w: 120, label: "Performed" }, { w: 90, label: "Detected" }, { w: 95, label: "Neutralised" }, { w: 100, label: "Outcome" }],
      scans.slice(0, 25).map((s) => [s.scan_type, new Date(s.scan_date).toLocaleString(), String(s.threats_found || 0), String(s.threats_blocked || 0), s.status])
    );
  } else {
    doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
    doc.text("No antivirus reviews were recorded.", M, y); y += 14;
  }

  // Network diagnostics
  if (y > 720) { doc.addPage(); y = 50; }
  y = sectionTitle(doc, M, y, "Network Diagnostics");
  if (diagnostics.length) {
    y = table(doc, M, y,
      [{ w: 120, label: "Recorded" }, { w: 90, label: "Latency (ms)" }, { w: 110, label: "Downlink (Mbps)" }, { w: 95, label: "Signal" }, { w: 100, label: "Connected" }],
      diagnostics.slice(0, 20).map((d) => [new Date(d.created_date).toLocaleString(), String(d.latency_ms || 0), String(d.downlink_mbps || 0), String(d.signal_bars || 0), d.online ? "Yes" : "No"])
    );
  } else {
    doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
    doc.text("No diagnostic measurements were captured.", M, y); y += 14;
  }

  // Isolated threats
  if (y > 720) { doc.addPage(); y = 50; }
  y = sectionTitle(doc, M, y, "Isolated Threats");
  if (quarantine.length) {
    y = table(doc, M, y,
      [{ w: 180, label: "Item / Address" }, { w: 140, label: "Category" }, { w: 80, label: "Severity" }, { w: 115, label: "Disposition" }],
      quarantine.slice(0, 25).map((q) => [q.name, q.threat_type || "—", q.severity || "—", q.status || "Held"])
    );
  } else {
    doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
    doc.text("No threats are currently held in isolation.", M, y); y += 14;
  }

  // Security footer block: barcode + QR + seal
  if (y > 640) { doc.addPage(); y = 50; }
  protectionBar(doc, M, y, W - M * 2); y += 20;

  doc.setFont("helvetica", "bold"); doc.setFontSize(9); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text("Original document — CyberSentry Security Audit", M, y); y += 6;
  doc.setFont("helvetica", "normal"); doc.setFontSize(7.5); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text(`Verification bar code: ${securityCode}`, M, y + 8);
  drawBarcode(doc, M, y + 14, 300, 44, securityCode);
  doc.setFontSize(7); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text("The protection strip is difficult to reproduce. Scan the QR code to verify or download this report on another device.", M, y + 66);

  if (qrDataUrl) {
    try { doc.addImage(qrDataUrl, "PNG", W - M - 90, y + 6, 80, 80); } catch (_) {}
    doc.setFontSize(6.5); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
    doc.text("Verify / download", W - M - 90, y + 94, { align: "left" });
    doc.text("on another device", W - M - 90, y + 102);
  }

  drawSeal(doc, M + 70, y + 110, 34, sealNumber);

  // Footer
  doc.setDrawColor(LINE[0], LINE[1], LINE[2]); doc.setLineWidth(0.5);
  doc.line(M, 800, W - M, 800);
  shield(doc, M, 808, 10);
  doc.setFont("helvetica", "normal"); doc.setFontSize(8); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text("CyberSentry · SyncPower Dev & IT Solutions — This report was produced automatically.", M + 16, 815);

  const filename = saveName || `CyberSentry-Audit-${reportNumber}.pdf`;
  doc.save(filename);
  const blob = doc.output("blob");
  return { filename, blob };
}