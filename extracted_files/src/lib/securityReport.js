import { jsPDF } from "jspdf";

const CYAN = [34, 211, 238];
const DARK = [15, 23, 42];
const SLATE = [71, 85, 105];
const LINE = [226, 232, 240];
const RED = [239, 68, 68];
const AMBER = [245, 158, 11];
const EMER = [16, 185, 129];

function shield(doc, x, y, size) {
  doc.setFillColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.roundedRect(x, y, size, size, 4, 4, "F");
  doc.setDrawColor(255, 255, 255); doc.setLineWidth(2);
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
  cols.forEach((c) => {
    doc.setFillColor(DARK[0], DARK[1], DARK[2]); doc.rect(cx, y, c.w, 18, "F");
    doc.setFont("helvetica", "bold"); doc.setFontSize(8); doc.setTextColor(226, 232, 240);
    doc.text(c.label, cx + 5, y + 12); cx += c.w;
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

// English security report: device info, scan history, detected threats,
// quarantine (threats + blocked IPs) and recommendations.
export function generateSecurityReportPdf({ profile, scans = [], quarantine = [], deviceInfo }) {
  const doc = new jsPDF({ unit: "pt", format: "a4" });
  const W = doc.internal.pageSize.getWidth();
  const M = 40;

  doc.setFillColor(8, 12, 20); doc.rect(0, 0, W, 80, "F");
  shield(doc, M, 24, 32);
  doc.setTextColor(255, 255, 255); doc.setFont("helvetica", "bold"); doc.setFontSize(18);
  doc.text("CyberSentry", M + 44, 44);
  doc.setFont("helvetica", "normal"); doc.setFontSize(10); doc.setTextColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.text("SyncPower Mobile · Security Report", M + 44, 60);

  let y = 102;
  const now = new Date();

  y = sectionTitle(doc, M, y, "Recognized Device");
  y = kvRow(doc, M, y, "Model:", deviceInfo?.model);
  y = kvRow(doc, M, y, "Manufacturer:", deviceInfo?.manufacturer);
  y = kvRow(doc, M, y, "OS / platform:", deviceInfo?.os_version);
  y = kvRow(doc, M, y, "Processor:", deviceInfo?.processor);
  y = kvRow(doc, M, y, "Screen:", deviceInfo?.screen);
  y = kvRow(doc, M, y, "User:", `${profile?.first_name || ""} ${profile?.last_name || ""}`);
  y = kvRow(doc, M, y, "Email:", profile?.email || "—");
  y = kvRow(doc, M, y, "Membership No.:", profile?.membership_number || "—");
  y = kvRow(doc, M, y, "Device ID:", deviceInfo?.device_uid || "—");
  y = kvRow(doc, M, y, "Company:", profile?.company_name || "—");
  y = kvRow(doc, M, y, "Date and time:", now.toLocaleString());
  y += 6;

  const totalFound = scans.reduce((a, s) => a + (s.threats_found || 0), 0);
  const totalBlocked = scans.reduce((a, s) => a + (s.threats_blocked || 0), 0);
  y = sectionTitle(doc, M, y, "Scan Summary");
  y = kvRow(doc, M, y, "Number of scans:", String(scans.length));
  y = kvRow(doc, M, y, "Threats detected:", String(totalFound));
  y = kvRow(doc, M, y, "Threats blocked:", String(totalBlocked));
  y += 4;

  // Detected threats (from scan history)
  const detected = [];
  scans.forEach((s) => {
    if (s.threat_details) {
      try {
        JSON.parse(s.threat_details).forEach((it) =>
          detected.push([`${s.scan_type} · ${new Date(s.scan_date).toLocaleDateString()}`, it.file || it.name || "—", it.type || "—", it.severity || "—"])
        );
      } catch (e) {}
    }
  });
  if (detected.length) {
    y = sectionTitle(doc, M, y, "Detected Threats — Details (Files)");
    if (y > 740) { doc.addPage(); y = 50; }
    y = table(doc, M, y,
      [{ w: 150, label: "Scan" }, { w: 190, label: "File" }, { w: 110, label: "Type" }, { w: 65, label: "Severity" }],
      detected.slice(0, 30)
    );
  }

  // Quarantine — threats + blocked IPs
  const qThreats = quarantine.filter((q) => q.item_type === "threat");
  const qIps = quarantine.filter((q) => q.item_type === "ip");
  if (qThreats.length) {
    y = sectionTitle(doc, M, y, "Quarantine — Threats");
    if (y > 740) { doc.addPage(); y = 50; }
    y = table(doc, M, y,
      [{ w: 190, label: "File" }, { w: 150, label: "Type" }, { w: 80, label: "Severity" }, { w: 95, label: "Status" }],
      qThreats.map((q) => [q.name, q.threat_type || "—", q.severity || "—", q.status || "quarantined"])
    );
  }
  if (qIps.length) {
    y = sectionTitle(doc, M, y, "Quarantine — Blocked IPs / Connections");
    if (y > 740) { doc.addPage(); y = 50; }
    y = table(doc, M, y,
      [{ w: 200, label: "IP / Connection" }, { w: 200, label: "Reason" }, { w: 115, label: "Status" }],
      qIps.map((q) => [q.name, q.detail || q.threat_type || "Blocked", q.status || "quarantined"])
    );
  }

  if (y > 720) { doc.addPage(); y = 50; }
  y = sectionTitle(doc, M, y, "Recommendations");
  const recs = [
    "Keep CyberSentry VPN + Antivirus enabled for full protection.",
    "Quarantined threats are blocked — review and delete them regularly.",
    "Block suspicious IPs that should not access your device.",
    "Scan documents before opening them, especially downloads.",
    "Run a full scan after installing new apps or downloading files.",
  ];
  recs.forEach((r) => {
    if (y > 780) { doc.addPage(); y = 50; }
    doc.setFont("helvetica", "normal"); doc.setFontSize(9); doc.setTextColor(DARK[0], DARK[1], DARK[2]);
    doc.text(`• ${r}`, M, y); y += 13;
  });

  doc.setDrawColor(LINE[0], LINE[1], LINE[2]); doc.setLineWidth(0.5);
  doc.line(M, 800, W - M, 800);
  shield(doc, M, 808, 10);
  doc.setFont("helvetica", "normal"); doc.setFontSize(8); doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text("CyberSentry · SyncPower Dev & IT Solutions — security report generated automatically.", M + 16, 815);

  doc.save(`CyberSentry-Security-Report-${now.getTime()}.pdf`);
}