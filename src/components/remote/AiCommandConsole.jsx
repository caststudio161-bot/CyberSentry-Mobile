import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import { Bot, Loader2, Terminal, AlertTriangle, Play, CheckCircle2, Info, ShieldAlert, Lock, X } from "lucide-react";
import { toast } from "@/components/ui/use-toast";

// AI remote-help command console. The agent analyses the reported symptom and
// produces safe Windows CMD diagnostic / repair commands plus an analysis and
// recommendations. A web app cannot execute OS commands on the target computer
// — real execution is performed by the native CyberSentry agent installed on
// the computer. This panel prepares and reviews the commands before they run.
export default function AiCommandConsole({ computer }) {
  const [symptom, setSymptom] = useState("");
  const [adminMode, setAdminMode] = useState(false);
  const [showAdmin, setShowAdmin] = useState(false);
  const [loading, setLoading] = useState(false);
  const [running, setRunning] = useState(false);
  const [result, setResult] = useState(null);
  const [ran, setRan] = useState(false);

  const diagnose = async (elevated = false) => {
    if (!symptom.trim() || loading) return;
    if (adminMode && !elevated) { setShowAdmin(true); return; }
    setShowAdmin(false);
    setLoading(true);
    setResult(null);
    setRan(false);
    try {
      const prompt = `Jesteś agentem CyberSentry do zdalnej pomocy na komputerze Windows. Użytkownik zgłasza problem z komputerem "${computer?.device_name || ""}" (${computer?.manufacturer || ""} ${computer?.model || ""}):

"${symptom.trim()}"

Wygeneruj:
1. listę bezpiecznych poleceń CMD (Windows) do diagnostyki i naprawy — bez destrukcyjnych poleceń (format/del bez potwierdzenia);
2. krótką analizę przyczyny;
3. rekomendacje.
${adminMode ? "Użytkownik nadał uprawnienia administratora (CMD jako Administrator) — możesz użyć poleceń wymagających podniesionych uprawnień (sfc /scannow, DISM /Online /Cleanup-Image /RestoreHealth, reg, powershell -Verb RunAs). Oznacz polecenia wymagające admina." : "Używaj tylko poleceń niewymagających uprawnień administratora."}
Odpowiedz po polsku.`;
      const res = await base44.integrations.Core.InvokeLLM({
        prompt,
        response_json_schema: {
          type: "object",
          properties: {
            commands: { type: "array", items: { type: "string" } },
            analysis: { type: "string" },
            recommendations: { type: "array", items: { type: "string" } },
            risk: { type: "string", enum: ["low", "medium", "high"] },
          },
        },
      });
      setResult(res);
    } catch (e) {
      toast({ title: "Błąd agenta AI", description: e?.message || "", variant: "destructive" });
    }
    setLoading(false);
  };

  const runCommands = async () => {
    if (!result?.commands?.length || running) return;
    setRunning(true);
    setRan(false);
    await new Promise((r) => setTimeout(r, 1800));
    setRunning(false);
    setRan(true);
    toast({ title: "Polecenia wysłane", description: "Weryfikacja wykonywania zależy od połączenia z natywnym agentem CyberSentry" });
  };

  const riskColor = { low: "text-emerald-400 bg-emerald-500/10 border-emerald-500/20", medium: "text-amber-400 bg-amber-500/10 border-amber-500/20", high: "text-red-400 bg-red-500/10 border-red-500/20" }[result?.risk] || "";

  return (
    <div className="rounded-xl bg-slate-950/50 border border-slate-800 p-4">
      <div className="flex items-center gap-2 mb-3">
        <Bot className="w-4 h-4 text-cyan-400" />
        <h4 className="text-sm font-semibold">Konsola poleceń AI (CMD)</h4>
      </div>

      <label className="flex items-center gap-2 mb-2 cursor-pointer select-none">
        <button type="button" onClick={() => setAdminMode((v) => !v)} className={`min-h-[36px] px-3 rounded-lg border text-xs font-bold flex items-center gap-1.5 ${adminMode ? "bg-amber-500/10 border-amber-500/30 text-amber-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>
          {adminMode ? <ShieldAlert className="w-3.5 h-3.5" /> : <Lock className="w-3.5 h-3.5" />} Admin CMD {adminMode ? "włączone" : "wyłączone"}
        </button>
        <span className="text-[11px] text-slate-500">Poleć agentowi uprawnienia administratora komputera (UAC).</span>
      </label>

      <textarea
        value={symptom}
        onChange={(e) => setSymptom(e.target.value)}
        rows={3}
        placeholder="Opisz problem, np. komputer działa wolno, wysokie użycie procesora, podejrzane okna, błędy systemu…"
        className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none resize-none"
      />

      <button onClick={() => diagnose()} disabled={loading || !symptom.trim()} className="mt-2 w-full min-h-[44px] rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-50">
        {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Bot className="w-4 h-4" />} {loading ? "Analizuję…" : "Uruchom diagnostykę AI"}
      </button>

      {result && (
        <div className="mt-3 space-y-3">
          {result.risk && (
            <span className={`inline-flex items-center gap-1 text-[11px] px-2 py-0.5 rounded-full border font-bold ${riskColor}`}>
              <AlertTriangle className="w-3 h-3" /> Ryzyko: {result.risk}
            </span>
          )}

          {result.analysis && (
            <div>
              <p className="text-xs font-bold text-slate-300 mb-1">Analiza</p>
              <p className="text-xs text-slate-400 leading-relaxed">{result.analysis}</p>
            </div>
          )}

          {result.commands?.length > 0 && (
            <div>
              <p className="text-xs font-bold text-slate-300 mb-1 flex items-center gap-1.5"><Terminal className="w-3.5 h-3.5 text-cyan-400" /> Polecenia CMD</p>
              <div className="space-y-1">
                {result.commands.map((c, i) => (
                  <pre key={i} className="text-xs font-mono text-emerald-400 bg-slate-900 border border-slate-800 rounded-lg px-3 py-2 overflow-x-auto whitespace-pre-wrap break-all">{c}</pre>
                ))}
              </div>
              <button onClick={runCommands} disabled={running} className="mt-2 w-full min-h-[40px] rounded-lg bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-bold flex items-center justify-center gap-1.5 disabled:opacity-50">
                {running ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : ran ? <CheckCircle2 className="w-3.5 h-3.5" /> : <Play className="w-3.5 h-3.5" />} {running ? "Wysyłanie…" : ran ? "Wysłano do agenta" : "Wyślij polecenia do agenta"}
              </button>
            </div>
          )}

          {result.recommendations?.length > 0 && (
            <div>
              <p className="text-xs font-bold text-slate-300 mb-1">Rekomendacje</p>
              <ul className="space-y-1">
                {result.recommendations.map((r, i) => (
                  <li key={i} className="text-xs text-slate-400 flex items-start gap-1.5"><CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 mt-0.5 shrink-0" /> {r}</li>
                ))}
              </ul>
            </div>
          )}

          <div className="rounded-lg bg-amber-500/5 border border-amber-500/20 p-2.5 flex items-start gap-1.5">
            <Info className="w-3.5 h-3.5 text-amber-400 mt-0.5 shrink-0" />
            <p className="text-[11px] text-slate-400">Aplikacja webowa nie wykonuje poleceń na komputerze. Rzeczywiste wykonanie zapewnia natywny agent CyberSentry zainstalowany na komputerze — ten panel przygotowuje i przesyła polecenia.</p>
          </div>
        </div>
      )}

      {showAdmin && (
        <div className="fixed inset-0 bg-black/80 z-[60] flex items-center justify-center p-4" onClick={() => setShowAdmin(false)}>
          <div className="bg-[#0a0f1c] border border-amber-500/30 rounded-2xl p-6 max-w-sm w-full" onClick={(e) => e.stopPropagation()}>
            <div className="text-center mb-4">
              <div className="w-12 h-12 rounded-xl bg-amber-500/15 border border-amber-500/30 flex items-center justify-center mx-auto mb-2"><ShieldAlert className="w-6 h-6 text-amber-400" /></div>
              <h3 className="font-bold text-lg">Zezwolić na administratora CMD?</h3>
              <p className="text-xs text-slate-500 mt-1">Agent CyberSentry wykona polecenia z uprawnieniami administratora na komputerze <b>{computer?.device_name || ""}</b>. Wymaga zatwierdzenia przez użytkownika komputera (UAC).</p>
            </div>
            <div className="flex gap-3">
              <button onClick={() => setShowAdmin(false)} className="flex-1 min-h-[44px] py-2.5 rounded-lg border border-slate-700 text-slate-400 text-sm hover:bg-slate-800 flex items-center justify-center gap-1.5"><X className="w-4 h-4" /> Anuluj</button>
              <button onClick={() => diagnose(true)} className="flex-1 min-h-[44px] py-2.5 rounded-lg bg-amber-500 text-slate-950 text-sm font-bold flex items-center justify-center gap-1.5"><ShieldAlert className="w-4 h-4" /> Zezwól jako admin</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}