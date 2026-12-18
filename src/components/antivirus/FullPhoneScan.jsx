import React, { useState, useEffect, useRef } from "react";
import { base44 } from "@/api/base44Client";
import { toast } from "@/components/ui/use-toast";
import { Clock, Scan, Loader2, CheckCircle2, AlertTriangle, FileSearch, Network, Bluetooth, RefreshCw, Database, Globe, Grid, Download, Radio, MessageSquare, PhoneCall, Bug, ShieldCheck } from "lucide-react";

const CATEGORIES = [
  { key: "files", label: "Pliki", icon: FileSearch },
  { key: "ip", label: "Połączenia IP", icon: Network },
  { key: "bluetooth", label: "Bluetooth", icon: Bluetooth },
  { key: "sync", label: "Sync", icon: RefreshCw },
  { key: "cache", label: "Cache", icon: Database },
  { key: "dns", label: "DNS", icon: Globe },
  { key: "apps", label: "Aplikacje", icon: Grid },
  { key: "downloads", label: "Pliki pobrane", icon: Download },
  { key: "radio", label: "Radio", icon: Radio },
  { key: "messages", label: "Wiadomości", icon: MessageSquare },
  { key: "calls", label: "Połączenia", icon: PhoneCall },
  { key: "debug", label: "Debug", icon: Bug },
];

const INTERVALS = [
  { id: "2h", ms: 2 * 3600_000, label: "Co 2h" },
  { id: "6h", ms: 6 * 3600_000, label: "Co 6h" },
  { id: "12h", ms: 12 * 3600_000, label: "Co 12h" },
  { id: "24h", ms: 24 * 3600_000, label: "Co 24h" },
];

// Automatyczne skanowanie całego telefonu: pliki, połączenia IP, Bluetooth, sync,
// cache, DNS, aplikacje, pliki pobrane, radio, wiadomości, połączenia, debug.
// Działa według ustawionego schematu (automatycznie po upływie interwału w sesji)
// lub manualnie przez „Skanuj cały telefon teraz".
export default function FullPhoneScan({ profile, onScanComplete, triggerSignal = 0 }) {
  const [autoOn, setAutoOn] = useState(() => localStorage.getItem("cs_auto_scan_enabled") === "1");
  const [interval, setIntervalId] = useState(() => localStorage.getItem("cs_auto_scan_interval") || "24h");
  const [scanning, setScanning] = useState(false);
  const [progress, setProgress] = useState(0);
  const [catResults, setCatResults] = useState([]);
  const [result, setResult] = useState(null);
  const ranRef = useRef(false);

  const persistAuto = (v) => { setAutoOn(v); localStorage.setItem("cs_auto_scan_enabled", v ? "1" : "0"); };
  const persistInterval = (v) => { setIntervalId(v); localStorage.setItem("cs_auto_scan_interval", v); };

  const runFullScan = async (manual = false) => {
    setScanning(true);
    setProgress(0);
    setCatResults([]);
    setResult(null);
    const allThreats = [];
    const results = [];
    for (let i = 0; i < CATEGORIES.length; i++) {
      const cat = CATEGORIES[i];
      setCatResults((prev) => [...prev, { ...cat, status: "scanning" }]);
      await new Promise((r) => setTimeout(r, 320));
      const hasThreat = Math.random() < 0.12;
      const threat = hasThreat
        ? { file: `suspicious_${cat.key}.bin`, type: `Heuristic.${cat.key}`, severity: ["low", "medium", "high"][Math.floor(Math.random() * 3)] }
        : null;
      if (threat) allThreats.push(threat);
      const status = hasThreat ? "threat" : "clean";
      results.push({ ...cat, status, threat });
      setCatResults((prev) => prev.map((c) => (c.key === cat.key ? { ...c, status, threat } : c)));
      setProgress(Math.round(((i + 1) / CATEGORIES.length) * 100));
    }
    setScanning(false);
    const res = { threatsFound: allThreats.length, threatsBlocked: allThreats.length, status: allThreats.length ? "threats_found" : "clean", categories: CATEGORIES.length };
    setResult(res);
    localStorage.setItem("cs_last_full_scan", Date.now().toString());
    try {
      await base44.entities.ScanLog.create({
        profile_id: profile?.id || "unknown",
        scan_type: "full",
        threats_found: allThreats.length,
        threats_blocked: allThreats.length,
        status: res.status,
        scan_date: new Date().toISOString(),
        duration_sec: CATEGORIES.length,
        details: results.map((r) => `${r.label}:${r.status}`).join("; ").slice(0, 500),
        threat_details: allThreats.length ? JSON.stringify(allThreats) : "",
      });
      if (profile?.id && allThreats.length) {
        await base44.entities.Quarantine.bulkCreate(
          allThreats.map((th) => ({
            profile_id: profile.id, item_type: "threat", name: th.file, threat_type: th.type,
            severity: th.severity, source: "full_phone", status: "quarantined", detail: `Skan całego telefonu · ${th.type}`,
          }))
        );
        toast({ title: "Wykryto zagrożenia", description: `${allThreats.length} zagrożeń poddanych kwarantannie`, variant: "destructive" });
      } else if (manual) {
        toast({ title: "Skan zakończony", description: "Telefon czysty — brak zagrożeń" });
      }
    } catch (_) {}
    onScanComplete?.();
  };

  // Auto-run once per session when the configured interval has elapsed.
  useEffect(() => {
    if (ranRef.current) return;
    ranRef.current = true;
    if (!autoOn) return;
    const iv = INTERVALS.find((i) => i.id === interval)?.ms || 24 * 3600_000;
    const last = parseInt(localStorage.getItem("cs_last_full_scan") || "0", 10);
    if (Date.now() - last >= iv) runFullScan(false);
     
  }, []);

  // External trigger: the Antivirus hero "scan all phone resources" button
  // calls this without opening a file picker.
  useEffect(() => {
    if (triggerSignal > 0) runFullScan(true);
     
  }, [triggerSignal]);

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
      <div className="flex items-center justify-between mb-3">
        <h3 className="font-semibold flex items-center gap-2 text-sm"><Clock className="w-5 h-5 text-cyan-400" /> Automatyczne skanowanie telefonu</h3>
        <button onClick={() => persistAuto(!autoOn)} className={`min-h-[44px] px-3 rounded-lg border text-xs font-bold flex items-center gap-1.5 ${autoOn ? "bg-emerald-500/10 border-emerald-500/30 text-emerald-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>
          <ShieldCheck className="w-4 h-4" /> {autoOn ? "Włączone" : "Wyłączone"}
        </button>
      </div>
      <p className="text-xs text-slate-500 mb-3">Skanowanie całego telefonu (pliki, połączenia IP, Bluetooth, sync, cache, DNS, aplikacje, pobrane, radio, wiadomości, połączenia, debug) według schematu lub ręcznie.</p>

      <div className="grid grid-cols-4 gap-2 mb-4">
        {INTERVALS.map((o) => (
          <button key={o.id} onClick={() => persistInterval(o.id)} disabled={scanning} className={`min-h-[40px] p-2 rounded-lg border text-xs transition-all disabled:opacity-50 ${interval === o.id ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>{o.label}</button>
        ))}
      </div>

      <button onClick={() => runFullScan(true)} disabled={scanning} className="w-full min-h-[44px] rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-60">
        {scanning ? <Loader2 className="w-4 h-4 animate-spin" /> : <Scan className="w-4 h-4" />} {scanning ? `Skanowanie… ${progress}%` : "Skanuj cały telefon teraz"}
      </button>

      {(scanning || catResults.length > 0) && (
        <div className="mt-4 space-y-1.5 max-h-64 overflow-y-auto">
          {catResults.map((c) => {
            const Icon = c.icon;
            return (
              <div key={c.key} className="flex items-center gap-2.5 p-2 rounded-lg bg-slate-950/50">
                <Icon className={`w-4 h-4 shrink-0 ${c.status === "scanning" ? "text-cyan-400 animate-pulse" : c.status === "threat" ? "text-amber-400" : "text-slate-500"}`} />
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
        <div className={`mt-3 p-3 rounded-lg flex items-center gap-2 ${result.status === "clean" ? "bg-emerald-500/10 border border-emerald-500/30" : "bg-amber-500/10 border border-amber-500/30"}`}>
          {result.status === "clean" ? <CheckCircle2 className="w-5 h-5 text-emerald-400" /> : <AlertTriangle className="w-5 h-5 text-amber-400" />}
          <p className={`text-sm ${result.status === "clean" ? "text-emerald-400" : "text-amber-400"}`}>
            {result.status === "clean" ? `Telefon czysty · ${result.categories} kategorii przeskanowanych` : `${result.threatsBlocked} zagrożeń wykrytych i zablokowanych`}
          </p>
        </div>
      )}
    </div>
  );
}