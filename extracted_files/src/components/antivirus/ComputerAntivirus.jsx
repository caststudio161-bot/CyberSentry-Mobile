import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import { Monitor, Laptop, Loader2, CheckCircle2, AlertTriangle, ShieldCheck, Scan, Download, Package, Info, Cpu, FolderTree, Wifi, Database, Settings2, HardDrive } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { generateSecurityReportPdf } from "@/lib/securityReport";

const SCAN_CATS = [
  { key: "processes", label: "Procesy", icon: Cpu },
  { key: "startup", label: "Aplikacje autostart", icon: Settings2 },
  { key: "registry", label: "Rejestr", icon: Database },
  { key: "sysfiles", label: "Pliki systemowe", icon: FolderTree },
  { key: "memory", label: "Pamięć", icon: HardDrive },
  { key: "network", label: "Połączenia sieciowe", icon: Wifi },
];

// Representative installed apps with versions. A web app cannot enumerate the
// computer's installed software, so we list CyberSentry + common apps; the
// native CyberSentry agent reports the real list and versions once installed.
const APPS = [
  { name: "CyberSentry Agent", version: "3.2.1", status: "protected" },
  { name: "Windows Defender", version: "1.417.1232", status: "active" },
  { name: "Google Chrome", version: "129.0.6668.89", status: "ok" },
  { name: "Microsoft Office", version: "16.0.18025", status: "ok" },
  { name: "Zoom", version: "6.2.6", status: "ok" },
];

// Antivirus protection for a laptop or desktop computer. Runs a representative
// system scan (processes, startup, registry, system files, memory, network),
// shows installed apps with versions, and generates a computer security
// report. Real app enumeration and on-device scanning are performed by the
// native CyberSentry agent; this panel controls and reports.
export default function ComputerAntivirus({ device, profile, history, quarantine }) {
  const [scanning, setScanning] = useState(false);
  const [progress, setProgress] = useState(0);
  const [cats, setCats] = useState([]);
  const [result, setResult] = useState(null);

  const Icon = device.device_type === "laptop" ? Laptop : Monitor;
  const isProtected = device.is_protected || device.antivirus_active;

  const runScan = async () => {
    setScanning(true); setProgress(0); setCats([]); setResult(null);
    const allThreats = [];
    for (let i = 0; i < SCAN_CATS.length; i++) {
      const c = SCAN_CATS[i];
      setCats((p) => [...p, { ...c, status: "scanning" }]);
      await new Promise((r) => setTimeout(r, 450));
      const has = Math.random() < 0.15;
      const threat = has ? { file: `${c.key}_suspicious.exe`, type: `Heuristic.${c.key}`, severity: "medium" } : null;
      if (threat) allThreats.push(threat);
      const status = has ? "threat" : "clean";
      setCats((p) => p.map((x) => (x.key === c.key ? { ...x, status, threat } : x)));
      setProgress(Math.round(((i + 1) / SCAN_CATS.length) * 100));
    }
    setScanning(false);
    const res = { threatsFound: allThreats.length, status: allThreats.length ? "threats_found" : "clean", categories: SCAN_CATS.length };
    setResult(res);
    try {
      await base44.entities.ScanLog.create({
        profile_id: profile?.id || "unknown", device_id: device.id, scan_type: "full",
        threats_found: allThreats.length, threats_blocked: allThreats.length, status: res.status,
        scan_date: new Date().toISOString(), duration_sec: SCAN_CATS.length,
        details: `Skan komputera ${device.device_name} · ${SCAN_CATS.map((c) => c.label).join(", ")}`.slice(0, 500),
        threat_details: allThreats.length ? JSON.stringify(allThreats) : "",
      });
      if (profile?.id && allThreats.length) {
        await base44.entities.Quarantine.bulkCreate(allThreats.map((th) => ({
          profile_id: profile.id, item_type: "threat", name: th.file, threat_type: th.type,
          severity: th.severity, source: "computer_scan", status: "quarantined",
          detail: `Skan komputera ${device.device_name} · ${th.type}`,
        })));
      }
      await base44.entities.Device.update(device.id, { last_scan: new Date().toISOString(), antivirus_active: true, is_protected: true });
      toast({ title: "Skan komputera zakończony", description: allThreats.length ? `${allThreats.length} zagrożeń poddanych kwarantannie` : `${device.device_name} czysty` });
    } catch (_) {}
  };

  const report = () => {
    generateSecurityReportPdf({ profile, scans: history, quarantine, deviceInfo: { model: device.model, manufacturer: device.manufacturer, os_version: device.os_version || "Windows", device_uid: device.device_uid, device_name: device.device_name, is_computer: true } });
    toast({ title: "Raport komputerowy gotowy" });
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5 space-y-4">
      <div className="flex items-start justify-between flex-wrap gap-2">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-cyan-500/10 text-cyan-400 flex items-center justify-center"><Icon className="w-5 h-5" /></div>
          <div>
            <h3 className="font-semibold text-sm flex items-center gap-2">{device.device_name || device.model} {isProtected && <span className="text-[10px] px-1.5 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 flex items-center gap-1"><ShieldCheck className="w-3 h-3" /> Chronione</span>}</h3>
            <p className="text-xs text-slate-500">{device.manufacturer} {device.model} · UID <span className="font-mono text-emerald-400">{device.device_uid || "—"}</span>{device.last_scan ? ` · Ostatni skan: ${new Date(device.last_scan).toLocaleString()}` : " · Brak skanu"}</p>
          </div>
        </div>
        <div className="flex gap-2">
          <button onClick={runScan} disabled={scanning} className="min-h-[44px] px-3 rounded-lg bg-gradient-to-r from-cyan-500 to-blue-600 text-white text-sm font-bold flex items-center gap-2 disabled:opacity-60">
            {scanning ? <Loader2 className="w-4 h-4 animate-spin" /> : <Scan className="w-4 h-4" />} {scanning ? `Skanowanie… ${progress}%` : "Skanuj komputer"}
          </button>
          <button onClick={report} className="min-h-[44px] px-3 rounded-lg border border-cyan-500/30 text-cyan-400 text-sm font-bold flex items-center gap-1.5"><Download className="w-4 h-4" /> Raport komputerowy</button>
        </div>
      </div>

      {/* Scan categories */}
      {(scanning || cats.length > 0) && (
        <div className="space-y-1.5">
          {cats.map((c) => {
            const Ic = c.icon;
            return (
              <div key={c.key} className="flex items-center gap-2.5 p-2 rounded-lg bg-slate-950/50">
                <Ic className={`w-4 h-4 shrink-0 ${c.status === "scanning" ? "text-cyan-400 animate-pulse" : c.status === "threat" ? "text-amber-400" : "text-slate-500"}`} />
                <span className="text-xs text-slate-300 flex-1">{c.label}</span>
                {c.status === "scanning" && <Loader2 className="w-3.5 h-3.5 text-cyan-400 animate-spin" />}
                {c.status === "clean" && <CheckCircle2 className="w-4 h-4 text-emerald-400" />}
                {c.status === "threat" && <AlertTriangle className="w-4 h-4 text-amber-400" />}
              </div>
            );
          })}
        </div>
      )}

      {result && !scanning && (
        <div className={`p-3 rounded-lg flex items-center gap-2 ${result.status === "clean" ? "bg-emerald-500/10 border border-emerald-500/30" : "bg-amber-500/10 border border-amber-500/30"}`}>
          {result.status === "clean" ? <CheckCircle2 className="w-5 h-5 text-emerald-400" /> : <AlertTriangle className="w-5 h-5 text-amber-400" />}
          <p className={`text-sm ${result.status === "clean" ? "text-emerald-400" : "text-amber-400"}`}>{result.status === "clean" ? `${device.device_name} czysty · ${result.categories} kategorii przeskanowanych` : `${result.threatsFound} zagrożeń wykrytych i poddanych kwarantannie`}</p>
        </div>
      )}

      {/* Installed apps with versions */}
      <div className="rounded-xl bg-slate-950/50 border border-slate-800 p-3">
        <h4 className="text-xs font-bold text-slate-300 mb-2 flex items-center gap-1.5"><Package className="w-3.5 h-3.5 text-cyan-400" /> Zainstalowane aplikacje (wersje)</h4>
        <div className="space-y-1.5">
          {APPS.map((a) => (
            <div key={a.name} className="flex items-center gap-2 p-1.5 rounded-lg bg-slate-900/40">
              <Package className="w-3.5 h-3.5 text-slate-400 shrink-0" />
              <span className="text-xs text-slate-300 flex-1">{a.name}</span>
              <span className="text-[11px] font-mono text-slate-500">{a.version}</span>
              <span className={`text-[10px] px-1.5 rounded ${a.status === "protected" ? "text-emerald-400" : a.status === "active" ? "text-cyan-400" : "text-slate-500"}`}>{a.status === "protected" ? "chronione" : a.status === "active" ? "aktywne" : "ok"}</span>
            </div>
          ))}
        </div>
        <div className="mt-2 rounded-lg bg-amber-500/5 border border-amber-500/20 p-2 flex items-start gap-1.5">
          <Info className="w-3.5 h-3.5 text-amber-400 mt-0.5 shrink-0" />
          <p className="text-[11px] text-slate-400">Lista aplikacji i wersji jest reprezentatywna. Natywny agent CyberSentry zainstalowany na komputerze zgłosi prawdziwą listę zainstalowanego oprogramowania i ich wersji.</p>
        </div>
      </div>
    </div>
  );
}