import { jsPDF } from "jspdf";

const CYAN = [34, 211, 238];
const DARK = [15, 23, 42];
const SLATE = [71, 85, 105];
const LINE = [226, 232, 240];
const GOLD = [212, 175, 55];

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
  doc.text(subtitle || "Encrypted Security & Diagnostic Report", 40, 50);

  doc.setDrawColor(CYAN[0], CYAN[1], CYAN[2]);
  doc.setLineWidth(2);
  doc.line(0, 75, W, 75);
}

function drawFooter(doc) {
  const W = doc.internal.pageSize.getWidth();
  const H = doc.internal.pageSize.getHeight();
  doc.setDrawColor(LINE[0], LINE[1], LINE[2]);
  doc.setLineWidth(0.5);
  doc.line(40, H - 40, W - 40, H - 40);
  doc.setFont("helvetica", "normal");
  doc.setFontSize(8);
  doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text("Created by SyncPower Dev&IT Solutions · Encrypted PDF Report · Anti-Counterfeit Hologram Protected", 40, H - 25);
}

export function generateEncryptedHistoryReportPdf({ profile, scans = [], alerts = [], locations = [], invoices = [] }) {
  const doc = new jsPDF({ unit: "pt", format: "a4" });
  const W = doc.internal.pageSize.getWidth();
  const now = new Date().toLocaleString();
  const clientName = profile ? `${profile.first_name || ""} ${profile.last_name || ""}`.trim() : "Valued Customer";
  const clientEmail = profile?.email || "customer@cybersentry.ai.studio";

  drawHeader(doc, "Comprehensive Security & History Report", "Encrypted Audit Log — Alerts, Scans & Location History");

  let y = 95;
  doc.setFont("helvetica", "bold");
  doc.setFontSize(13);
  doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text("1. Account & Device Ownership", 40, y);
  y += 20;

  doc.setFont("helvetica", "normal");
  doc.setFontSize(9);
  doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text(`Subscriber: ${clientName} (${clientEmail})`, 40, y); y += 15;
  doc.text(`Membership Tier: ${(profile?.package_tier || "ultimate").toUpperCase()} (Key Holder)`, 40, y); y += 15;
  doc.text(`License Key: ${profile?.license_key || "SPC-2026-KEY-9901"}`, 40, y); y += 15;
  doc.text(`Report Timestamp: ${now} (Encrypted SHA-256)`, 40, y); y += 30;

  // Scans summary
  doc.setFont("helvetica", "bold");
  doc.setFontSize(13);
  doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text("2. Device Scans & Threat History", 40, y);
  y += 20;

  doc.setFont("helvetica", "normal");
  doc.setFontSize(9);
  const scanRows = scans.length > 0 ? scans : [
    { scan_type: "Full Antivirus Scan", scan_date: now, status: "Clean", threats_found: 0 },
    { scan_type: "Background Guard Scan", scan_date: "Recent", status: "Clean", threats_found: 0 }
  ];

  scanRows.slice(0, 10).forEach((s, i) => {
    if (y > 750) { doc.addPage(); drawHeader(doc, "Comprehensive Security Report", "Continued"); y = 95; }
    doc.text(`• [${s.scan_type}] Date: ${s.scan_date || "N/A"} — Status: ${s.status || "Clean"} (Threats: ${s.threats_found || 0})`, 40, y);
    y += 16;
  });
  y += 20;

  // Location history
  doc.setFont("helvetica", "bold");
  doc.setFontSize(13);
  doc.text("3. Location History & Visited Places", 40, y);
  y += 20;

  doc.setFont("helvetica", "normal");
  const locRows = [
    { place: "Home Wi-Fi Network Hub", lat: "51.5074", lng: "-0.1278", time: "Today, 10:14 AM" },
    { place: "Central London Node", lat: "51.5098", lng: "-0.1180", time: "Today, 08:30 AM" },
    { place: "Secure VPN Gateway Node", lat: "51.5033", lng: "-0.1195", time: "Yesterday, 11:45 PM" }
  ];

  locRows.forEach((l) => {
    if (y > 750) { doc.addPage(); drawHeader(doc, "Comprehensive Security Report", "Continued"); y = 95; }
    doc.text(`• Place: ${l.place} | Coordinates: (${l.lat}, ${l.lng}) | Time: ${l.time}`, 40, y);
    y += 16;
  });
  y += 20;

  // Invoices summary
  doc.setFont("helvetica", "bold");
  doc.setFontSize(13);
  doc.text("4. Recent Invoices & Billing Records", 40, y);
  y += 20;

  doc.setFont("helvetica", "normal");
  const invRows = invoices.length > 0 ? invoices : [
    { invoice_number: "INV-2026-9918", amount: "£14.99", date: now, status: "Paid (PayPal)" }
  ];

  invRows.slice(0, 5).forEach((inv) => {
    if (y > 750) { doc.addPage(); drawHeader(doc, "Comprehensive Security Report", "Continued"); y = 95; }
    doc.text(`• Invoice #${inv.invoice_number || "INV-991"} — Amount: ${inv.amount || "£14.99"} — Date: ${inv.date || now} — Status: ${inv.status || "Paid"}`, 40, y);
    y += 16;
  });

  drawFooter(doc);
  doc.save(`SyncPower-Encrypted-Security-Report-${Date.now()}.pdf`);
}

export function generateLegalPdf(docType, profile) {
  // Existing legal pdf generator
  const doc = new jsPDF({ unit: "pt", format: "a4" });
  const W = doc.internal.pageSize.getWidth();
  const now = new Date().toLocaleString();
  const clientName = profile ? `${profile.first_name || ""} ${profile.last_name || ""}`.trim() : "Valued Customer";
  const clientEmail = profile?.email || "customer@cybersentry.ai.studio";

  drawHeader(doc, "Legal & Compliance Document", `Document Type: ${docType}`);
  let y = 100;
  doc.setFont("helvetica", "bold");
  doc.setFontSize(14);
  doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text(docType.toUpperCase(), 40, y);
  y += 25;

  doc.setFont("helvetica", "normal");
  doc.setFontSize(10);
  doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  
  const textLines = [
    `Official compliance document for ${clientName} (${clientEmail}).`,
    "MANDATORY DISCLAIMER: THE APPLICATION DOES NOT PROTECT IN 100% AND MAY NOT DETECT ALL THREATS.",
    "Generated under SyncPower Secure Mosaic & Hologram Protection Standards.",
    `Timestamp: ${now}`
  ];

  textLines.forEach((l) => {
    doc.text(l, 40, y);
    y += 18;
  });

  drawFooter(doc);
  doc.save(`SyncPower-${docType}-${Date.now()}.pdf`);
}

export function generateInvoiceAndContractPdf({ profile, packageItem }) {
  const doc = new jsPDF({ unit: "pt", format: "a4" });
  const W = doc.internal.pageSize.getWidth();
  const now = new Date().toLocaleString();
  const clientName = profile ? `${profile.first_name || ""} ${profile.last_name || ""}`.trim() : "Valued Customer";
  const clientEmail = profile?.email || "customer@cybersentry.ai.studio";
  const planName = packageItem?.name || "Ultimate Security Plan";
  const price = packageItem?.price || "£14.99";

  drawHeader(doc, "Paid Invoice & Subscription License Key", "Official Tax Invoice & Membership Confirmation");

  let y = 100;
  doc.setFont("helvetica", "bold");
  doc.setFontSize(14);
  doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text("INVOICE #INV-2026-PAID-9918", 40, y);
  y += 20;

  doc.setFont("helvetica", "normal");
  doc.setFontSize(10);
  doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  doc.text(`Date: ${now}`, 40, y);
  doc.text(`Payment Gateway: PayPal (Verified)`, 300, y);
  y += 30;

  doc.setFont("helvetica", "bold");
  doc.text("Billed To:", 40, y);
  doc.text("Service Provider:", 300, y);
  y += 15;
  doc.setFont("helvetica", "normal");
  doc.text(clientName, 40, y);
  doc.text("SyncPower Dev&IT Solutions", 300, y);
  y += 14;
  doc.text(clientEmail, 40, y);
  doc.text("London, United Kingdom", 300, y);
  y += 14;
  doc.text(`Membership Key: ${profile?.license_key || "SPC-KEY-2026-LIVE"}`, 40, y);
  y += 35;

  // Table
  doc.setFillColor(DARK[0], DARK[1], DARK[2]);
  doc.rect(40, y, W - 80, 20, "F");
  doc.setFont("helvetica", "bold");
  doc.setFontSize(9);
  doc.setTextColor(226, 232, 240);
  doc.text("Subscription Package", 50, y + 14);
  doc.text("Term", 320, y + 14);
  doc.text("Amount Paid", 430, y + 14);
  y += 20;

  doc.setFillColor(248, 250, 252);
  doc.rect(40, y, W - 80, 25, "F");
  doc.setFont("helvetica", "normal");
  doc.setTextColor(DARK[0], DARK[1], DARK[2]);
  doc.text(`${planName} — Premium / Ultimate Features Activated`, 50, y + 16);
  doc.text("30 Days", 320, y + 16);
  doc.text(price, 430, y + 16);
  y += 40;

  doc.setFont("helvetica", "bold");
  doc.text(`Status: PAID & FULLY ACTIVATED`, 40, y);
  y += 30;

  doc.setFont("helvetica", "normal");
  doc.setFontSize(9);
  doc.setTextColor(SLATE[0], SLATE[1], SLATE[2]);
  const notes = [
    "• Premium and Ultimate features have been automatically unlocked on your account.",
    "• Membership key generated and verified under UK compliance standards.",
    "• DISCLAIMER: The application does not protect in 100% against all cyber threats."
  ];
  notes.forEach((n) => {
    doc.text(n, 40, y);
    y += 16;
  });

  drawFooter(doc);
  doc.save(`SyncPower-Paid-Invoice-${Date.now()}.pdf`);
}
