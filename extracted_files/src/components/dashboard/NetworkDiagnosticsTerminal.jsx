import React, { useState, useRef, useEffect } from "react";
import { Terminal, Play, FileDown, Loader2, AlertTriangle, CheckCircle2, XCircle, Info } from "lucide-react";
import { runNetworkDiagnostics, generateNetworkDiagnosticsPdf } from "@/lib/networkDiagnostics";
import { base44 } from "@/api/base44Client";
import { useToast } from "@/components/ui/use-toast";

const STATUS_META = {
  pass: { icon: CheckCircle2, color: "text-emerald-400", tag: "OK" },
  warn: { icon: AlertTriangle, color: "text-amber-400", tag: "UWAGA" },
  fail: { icon: XCircle, color: "text-red-400", tag: "BŁĄD" },
};

export default function NetworkDiagnosticsTerminal({ profile }) {
  const { toast } = useToast();
  const [lines, setLines] = useState([]);
  const [running, setRunning] = useState(false);
  const [done, setDone] = useState(false);
  const [result, setResult] = useState(null);
  const bodyRef = useRef(null);

  useEffect(() => {
    if (bodyRef.current) bodyRef.current.scrollTop = bodyRef.current.scrollHeight;
  }, [lines]);

  const run = async () => {
    setRunning(true);
    setDone(false);
    setLines([{ type: "head", text: "> CyberSentry Network Diagnostics — uruchamianie diagnozy sieci..." }]);
    const res = await runNetworkDiagnostics({
      profile,
      onStep: (s) => {
        setLines((prev) => [...prev, { type: "step", step: s }]);
      },
    });
    // Load security history (ScanLog) so the PDF includes it
    let scanHistory = [];
    try {
      if (profile?.id) scanHistory = await base44.entities.ScanLog.filter({ profile_id: profile.id }, "-scan_date", 20);
    } catch (e) {}
    const full = { ...res, scanHistory };
    // Persist the diagnostics run so performance charts have history over time
    try {
      if (profile?.id) {
        await base44.entities.NetworkDiagnostic.create({
          profile_id: profile.id,
          latency_ms: full.summary.latency || 0,
          rtt_ms: full.summary.rtt || 0,
          downlink_mbps: full.summary.downlink || 0,
          signal_bars: full.summary.signal || 0,
          online: !!full.summary.online,
          vpn_on: !!full.summary.vpnOn,
          battery_pct: full.summary.battery ? full.summary.battery.level : 0,
          checks_pass: full.summary.pass,
          checks_warn: full.summary.warn,
          checks_fail: full.summary.fail,
        });
      }
    } catch (e) {}
    setLines((prev) => [...prev, { type: "head", text: `> Zakończono. ${res.summary.pass} OK · ${res.summary.warn} ostrzeżenia · ${res.summary.fail} błędy.` }, { type: "head", text: "> Generowanie raportu PDF (wykresy wydajności + historia zabezpieczeń)..." }]);
    setResult(full);
    setRunning(false);
    setDone(true);
    // Auto-generate the PDF — the browser save dialog prompts to save on device
    try {
      generateNetworkDiagnosticsPdf(full);
      setLines((prev) => [...prev, { type: "head", text: "> Raport PDF wygenerowany — wybierz miejsce zapisu na urządzeniu." }]);
      toast({ title: "Raport PDF gotowy", description: "Wybierz miejsce zapisu na urządzeniu." });
    } catch (e) {
      toast({ title: "Błąd generowania PDF", description: "Użyj przycisku PDF, aby pobrać ponownie.", variant: "destructive" });
    }
  };

  const downloadPdf = () => {
    if (!result) return;
    generateNetworkDiagnosticsPdf(result);
  };

  return (
    <div className="rounded-2xl bg-slate-950 border border-slate-800 overflow-hidden">
      {/* Terminal title bar */}
      <div className="flex items-center justify-between px-4 py-2.5 bg-slate-900/80 border-b border-slate-800">
        <div className="flex items-center gap-2">
          <div className="flex gap-1.5">
            <span className="w-3 h-3 rounded-full bg-red-500/80" />
            <span className="w-3 h-3 rounded-full bg-amber-500/80" />
            <span className="w-3 h-3 rounded-full bg-emerald-500/80" />
          </div>
          <span className="text-xs text-slate-400 font-mono flex items-center gap-1.5 ml-1"><Terminal className="w-3.5 h-3.5" /> network-diagnostics@cybersentry</span>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={run}
            disabled={running}
            className="min-h-[36px] px-3 rounded-lg bg-cyan-500 text-white text-xs font-bold flex items-center gap-1.5 disabled:opacity-60"
          >
            {running ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Play className="w-3.5 h-3.5" />}
            {running ? "Diagnoza..." : "Uruchom diagnozę"}
          </button>
          <button
            onClick={downloadPdf}
            disabled={!done || running}
            className="min-h-[36px] px-3 rounded-lg border border-cyan-500/30 text-cyan-400 text-xs font-bold flex items-center gap-1.5 disabled:opacity-40"
          >
            <FileDown className="w-3.5 h-3.5" /> PDF
          </button>
        </div>
      </div>

      {/* Terminal body */}
      <div ref={bodyRef} className="h-[260px] overflow-y-auto p-4 font-mono text-xs leading-relaxed bg-[#0a0f1c]">
        {lines.length === 0 && (
          <p className="text-slate-600">System gotowy. Kliknij „Uruchom diagnozę”, aby sprawdzić łącze, API eSIM, numery, VPN i zasoby sieci.</p>
        )}
        {lines.map((l, i) => {
          if (l.type === "head") return <p key={i} className="text-cyan-400 mb-1">{l.text}</p>;
          const s = l.step;
          const meta = STATUS_META[s.status] || { icon: Info, color: "text-slate-400", tag: "INFO" };
          const Icon = meta.icon;
          return (
            <div key={i} className={`flex items-start gap-2 mb-1 ${s.comment ? "pl-3 border-l-2 border-amber-500/40" : ""}`}>
              <Icon className={`w-3.5 h-3.5 mt-0.5 shrink-0 ${meta.color}`} />
              <span className={s.comment ? "text-amber-300" : "text-slate-300"}>
                <span className={`font-bold ${meta.color}`}>[{meta.tag}]</span>{" "}
                <span className="text-slate-200">{s.name}</span>
                {s.detail ? <span className="text-slate-500"> — {s.detail}</span> : null}
              </span>
            </div>
          );
        })}
        {running && <p className="text-cyan-400 animate-pulse">▌</p>}
      </div>
    </div>
  );
}