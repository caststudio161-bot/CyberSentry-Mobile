import React, { useState } from "react";
import { FileText, Download, CheckCircle2, AlertTriangle, X } from "lucide-react";
import { jsPDF } from "jspdf";

function buildPdf(profile, devices, scans) {
  const doc = new jsPDF();
  const W = doc.internal.pageSize.getWidth();
  // Header
  doc.setFillColor(10, 15, 28); doc.rect(0, 0, W, 32, "F");
  doc.setTextColor(0, 182, 212); doc.setFontSize(16); doc.setFont("helvetica", "bold");
  doc.text("CyberSentry Business Audit Report", 14, 14);
  doc.setFontSize(9); doc.setTextColor(180, 180, 180); doc.setFont("helvetica", "normal");
  doc.text("Protected by CyberSentry Security & Service Network · SyncPower Dev & IT Solutions", 14, 22);
  doc.text(`Generated: ${new Date().toLocaleString("en-GB")}`, 14, 28);

  let y = 44;
  doc.setTextColor(20, 20, 20); doc.setFontSize(11); doc.setFont("helvetica", "bold");
  doc.text(`Account: ${profile?.company_name || profile?.first_name || "—"}`, 14, y); y += 7;
  doc.setFont("helvetica", "normal"); doc.setFontSize(9);
  doc.text(`Devices: ${devices.length}  |  Scans: ${scans.length}  |  Threats found: ${scans.filter(s => s.status === "threats_found").length}`, 14, y); y += 10;

  // Device table
  doc.setFont("helvetica", "bold"); doc.setFontSize(10);
  doc.text("Devices", 14, y); y += 6;
  doc.setFont("helvetica", "normal"); doc.setFontSize(8);
  devices.forEach((d) => {
    if (y > 270) { doc.addPage(); y = 20; }
    doc.text(`${d.device_name} (${d.model})`, 14, y);
    doc.text(`UID: ${d.device_uid || "—"}`, 120, y);
    y += 5;
    doc.setTextColor(100, 100, 100);
    doc.text(`Protected: ${d.is_protected ? "Yes" : "No"}  |  Type: ${d.device_type}  |  Owner: ${d.company_name || "—"}`, 14, y);
    doc.setTextColor(20, 20, 20);
    y += 9;
  });

  // Scan summary
  if (y > 250) { doc.addPage(); y = 20; }
  y += 4; doc.setFont("helvetica", "bold"); doc.setFontSize(10);
  doc.text("Recent Scans", 14, y); y += 6;
  doc.setFont("helvetica", "normal"); doc.setFontSize(8);
  scans.slice(0, 20).forEach((s) => {
    if (y > 280) { doc.addPage(); y = 20; }
    doc.text(`${s.scan_type} — ${s.status} — ${s.threats_found} threats`, 14, y);
    doc.text(new Date(s.scan_date || s.created_date).toLocaleString("en-GB"), 120, y);
    y += 6;
  });

  // Footer
  const pages = doc.internal.getNumberOfPages();
  for (let i = 1; i <= pages; i++) {
    doc.setPage(i);
    doc.setFontSize(7); doc.setTextColor(150, 150, 150);
    doc.text("CyberSentry Business Admin · Confidential", 14, doc.internal.pageSize.getHeight() - 8);
    doc.text(`Page ${i}/${pages}`, W - 24, doc.internal.pageSize.getHeight() - 8);
  }
  return doc;
}

export default function DeviceReportsPanel({ profile, devices, scans }) {
  const [busy, setBusy] = useState(false);

  const downloadAll = () => {
    setBusy(true);
    try {
      const doc = buildPdf(profile, devices, scans);
      doc.save(`CyberSentry-Audit-${new Date().toISOString().slice(0, 10)}.pdf`);
    } catch (e) {} finally { setBusy(false); }
  };

  const downloadOne = (d) => {
    const doc = buildPdf(profile, [d], scans.filter((s) => s.device_id === d.id));
    doc.save(`CyberSentry-${d.device_name}-${new Date().toISOString().slice(0, 10)}.pdf`);
  };

  const threats = scans.filter((s) => s.status === "threats_found").length;

  return (
    <div className="max-w-4xl space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-white">Reports & Audits</h1>
          <p className="text-xs text-slate-400 mt-0.5">Generate PDF audit reports for all devices or a single device.</p>
        </div>
        <button onClick={downloadAll} disabled={busy} className="flex items-center gap-2 px-4 py-2 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold hover:bg-cyan-400 disabled:opacity-50">
          <Download className="w-4 h-4" /> {busy ? "Generating…" : "Audit All (PDF)"}
        </button>
      </div>

      <div className={`bg-[#0d1424] border rounded-xl p-4 flex items-center gap-3 ${threats > 0 ? "border-red-500/30" : "border-emerald-500/30"}`}>
        {threats > 0 ? <AlertTriangle className="w-5 h-5 text-red-400" /> : <CheckCircle2 className="w-5 h-5 text-emerald-400" />}
        <div className="flex-1">
          <div className="text-sm font-bold text-white">{threats > 0 ? "Issues Found" : "Audit Passed"}</div>
          <div className="text-xs text-slate-400">{devices.length} devices · {scans.length} scans · {threats} threats</div>
        </div>
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl divide-y divide-slate-800">
        {devices.map((d) => (
          <div key={d.id} className="flex items-center gap-3 px-4 py-3">
            <FileText className="w-4 h-4 text-cyan-400 shrink-0" />
            <div className="flex-1 min-w-0">
              <div className="text-sm text-white">{d.device_name}</div>
              <div className="text-xs text-slate-400">{d.model} · {d.device_uid || "no UID"}</div>
            </div>
            <button onClick={() => downloadOne(d)} className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg bg-slate-800 text-slate-200 hover:bg-slate-700">
              <Download className="w-3.5 h-3.5" /> PDF
            </button>
          </div>
        ))}
        {devices.length === 0 && <div className="px-4 py-10 text-center text-slate-500 text-sm"><X className="w-7 h-7 mx-auto mb-2 text-slate-600" />No devices to report on.</div>}
      </div>
    </div>
  );
}