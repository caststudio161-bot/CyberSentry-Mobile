import React, { useState } from "react";
import JSZip from "jszip";
import { Archive, Trash2, Download, Loader2, AlertTriangle, Check, FileArchive, X } from "lucide-react";
import { base44 } from "@/api/base44Client";

// Czyszczenie starych danych statystycznych z potwierdzeniem i opcjonalną
// kopią zapasową ZIP (pliki posegregowane w folderach) przed usunięciem.
export default function DataCleanup({ profile }) {
  const [threshold, setThreshold] = useState(90);
  const [scanning, setScanning] = useState(false);
  const [counts, setCounts] = useState(null);
  const [cutoff, setCutoff] = useState(null);
  const [dialog, setDialog] = useState(false);
  const [backupChoice, setBackupChoice] = useState(null); // null | "backup" | "delete-only"
  const [working, setWorking] = useState(false);
  const [phase, setPhase] = useState("");
  const [done, setDone] = useState(null); // {deleted, backedUp}
  const [error, setError] = useState("");

  if (!profile) return null;

  const TYPES = [
    { key: "ScanLog", label: "Logi skanów", ent: base44.entities.ScanLog },
    { key: "NetworkDiagnostic", label: "Diagnostyki sieci", ent: base44.entities.NetworkDiagnostic },
    { key: "SimReport", label: "Raporty SIM", ent: base44.entities.SimReport },
    { key: "UsageSample", label: "Próbki użycia", ent: base44.entities.UsageSample },
    { key: "DeviceActivityLog", label: "Dziennik aktywności", ent: base44.entities.DeviceActivityLog },
  ];

  const cutoffISO = () => new Date(Date.now() - threshold * 86400000).toISOString();

  const findOld = async () => {
    setScanning(true); setError(""); setDone(null);
    const c = cutoffISO(); setCutoff(c);
    const q = { created_date: { $lt: c } };
    const result = {};
    for (const t of TYPES) {
      try {
        const items = await t.ent.filter(q, "-created_date", 5000);
        result[t.key] = items.length;
      } catch { result[t.key] = 0; }
    }
    setCounts(result);
    setScanning(false);
  };

  const totalOld = counts ? Object.values(counts).reduce((a, b) => a + b, 0) : 0;

  const openCleanup = () => { setDialog(true); setBackupChoice(null); };

  const runCleanup = async (withBackup) => {
    setDialog(false); setWorking(true); setError(""); setDone(null);
    const c = cutoffISO();
    const q = { created_date: { $lt: c } };
    let deleted = 0;
    let backedUp = 0;
    try {
      if (withBackup) {
        setPhase("Zbieranie danych do kopii...");
        const zip = new JSZip();
        const root = zip.folder("CyberSentry-Backup");
        let anyData = false;
        for (const t of TYPES) {
          if ((counts[t.key] || 0) === 0) continue;
          let items = [];
          try { items = await t.ent.filter(q, "-created_date", 5000); } catch {}
          if (items.length === 0) continue;
          anyData = true;
          const folder = root.folder(t.key);
          // posegregowane wg daty, jeden plik JSON per rekord
          items.forEach((it) => {
            const d = (it.created_date || it.scan_date || it.scanned_at || it.recorded_at || it.performed_at || "").slice(0, 19).replace(/[:T]/g, "-");
            folder.file(`${d || "record"}_${it.id}.json`, JSON.stringify(it, null, 2));
          });
          folder.file(`_summary.json`, JSON.stringify({ type: t.key, count: items.length, cutoff: c }, null, 2));
          backedUp += items.length;
        }
        root.file("_backup_manifest.json", JSON.stringify({ created_at: new Date().toISOString(), profile: profile.email, threshold_days: threshold, counts, cutoff: c }, null, 2));
        if (anyData) {
          setPhase("Pakowanie ZIP...");
          const blob = await zip.generateAsync({ type: "blob" });
          const url = URL.createObjectURL(blob);
          const a = document.createElement("a");
          a.href = url;
          a.download = `cybersentry-backup-${new Date().toISOString().slice(0, 10)}.zip`;
          a.click();
          URL.revokeObjectURL(url);
        }
      }

      setPhase("Usuwanie starych rekordów...");
      for (const t of TYPES) {
        if ((counts[t.key] || 0) === 0) continue;
        try { const r = await t.ent.deleteMany(q); deleted += (counts[t.key] || 0); } catch {}
      }

      setDone({ deleted, backedUp });
      setCounts(null);
    } catch (e) { setError("Wystąpił błąd podczas czyszczenia. Spróbuj ponownie."); }
    setWorking(false); setPhase("");
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
      <h3 className="font-semibold mb-1 flex items-center gap-2"><Archive className="w-5 h-5 text-cyan-400" /> Czyszczenie danych i kopia zapasowa</h3>
      <p className="text-xs text-slate-500 mb-4">Automatycznie wykrywa stare statystyki (logi skanów, diagnostyki, raporty SIM, próbki użycia, dziennik aktywności) i przed usunięciem pyta o kopię zapasową ZIP — pliki posegregowane w folderach, aby zaoszczędzić czas i miejsce.</p>

      {/* Threshold */}
      <div className="mb-4">
        <p className="text-sm text-slate-300 mb-2">Usuń rekordy starsze niż:</p>
        <div className="grid grid-cols-3 gap-2">
          {[30, 90, 180].map((d) => (
            <button key={d} onClick={() => setThreshold(d)} disabled={working} className={`p-2.5 rounded-lg border text-xs transition-all ${threshold === d ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400 disabled:opacity-50"}`}>{d} dni</button>
          ))}
        </div>
      </div>

      <div className="flex gap-3 flex-wrap">
        <button onClick={findOld} disabled={scanning || working} className="min-h-[44px] px-4 rounded-lg border border-cyan-500/40 text-cyan-300 text-sm font-bold flex items-center gap-2 disabled:opacity-50">
          {scanning ? <Loader2 className="w-4 h-4 animate-spin" /> : <Archive className="w-4 h-4" />} Znajdź stare dane
        </button>
        {counts && totalOld > 0 && (
          <button onClick={openCleanup} disabled={working} className="min-h-[44px] px-4 rounded-lg bg-red-500/15 border border-red-500/30 text-red-400 text-sm font-bold flex items-center gap-2 disabled:opacity-50">
            <Trash2 className="w-4 h-4" /> Wyczyść ({totalOld})
          </button>
        )}
      </div>

      {/* Counts */}
      {counts && (
        <div className="mt-4">
          {totalOld === 0 ? (
            <p className="text-sm text-emerald-400 flex items-center gap-2"><Check className="w-4 h-4" /> Brak starych danych (starszych niż {threshold} dni).</p>
          ) : (
            <>
              <p className="text-xs text-slate-400 mb-2">Rekordy starsze niż <span className="font-mono text-slate-300">{new Date(cutoff).toLocaleDateString()}</span>:</p>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {TYPES.map((t) => (
                  <div key={t.key} className="flex items-center justify-between p-2.5 rounded-lg bg-slate-800/30">
                    <span className="text-sm text-slate-300">{t.label}</span>
                    <span className={`text-sm font-mono ${(counts[t.key] || 0) > 0 ? "text-amber-400" : "text-slate-500"}`}>{counts[t.key] || 0}</span>
                  </div>
                ))}
              </div>
            </>
          )}
        </div>
      )}

      {/* Working phase */}
      {working && (
        <div className="mt-4 p-3 rounded-lg bg-cyan-500/5 border border-cyan-500/20 text-cyan-300 text-sm flex items-center gap-2">
          <Loader2 className="w-4 h-4 animate-spin" /> {phase || "Pracuję..."}
        </div>
      )}

      {/* Done */}
      {done && (
        <div className="mt-4 p-3 rounded-lg bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-sm flex items-start gap-2">
          <Check className="w-4 h-4 mt-0.5" />
          <span>Usunięto {done.deleted} starych rekordów{done.backedUp > 0 ? `; kopia zapasowa ZIP (${done.backedUp} plików) pobrana na telefon.` : "."}</span>
        </div>
      )}

      {error && <p className="mt-4 text-sm text-red-400 flex items-center gap-2"><AlertTriangle className="w-4 h-4" /> {error}</p>}

      {/* Confirmation dialog with backup choice */}
      {dialog && (
        <div className="fixed inset-0 bg-black/80 z-[60] flex items-center justify-center p-4" onClick={() => setDialog(false)}>
          <div className="bg-[#0a0f1c] border border-slate-800 rounded-2xl p-6 max-w-md w-full" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-start gap-3 mb-4">
              <div className="w-10 h-10 rounded-lg bg-red-500/15 flex items-center justify-center shrink-0"><AlertTriangle className="w-5 h-5 text-red-400" /></div>
              <div>
                <h3 className="font-bold text-lg">Usunąć {totalOld} starych rekordów?</h3>
                <p className="text-sm text-slate-400 mt-1">Dane starsze niż {threshold} dni ({new Date(cutoff).toLocaleDateString()}) zostaną trwale usunięte.</p>
              </div>
            </div>
            <div className="rounded-lg bg-amber-500/10 border border-amber-500/30 p-3 mb-4 flex items-start gap-2">
              <FileArchive className="w-4 h-4 text-amber-400 mt-0.5 shrink-0" />
              <p className="text-xs text-amber-300">Czy przed usunięciem chcesz wykonać <b>kopię zapasową</b>? Aplikacja spakuje dane do pliku <span className="font-mono">.zip</span> (posegregowane w folderach) i pobierze go na telefon — zanim dane znikną.</p>
            </div>
            <div className="space-y-2">
              <button onClick={() => runCleanup(true)} disabled={working} className="w-full min-h-[44px] py-2.5 rounded-lg bg-cyan-500 text-white text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-50">
                <Download className="w-4 h-4" /> Pobierz ZIP i usuń
              </button>
              <button onClick={() => runCleanup(false)} disabled={working} className="w-full min-h-[44px] py-2.5 rounded-lg bg-red-500/15 border border-red-500/30 text-red-400 text-sm font-medium flex items-center justify-center gap-2 disabled:opacity-50">
                <Trash2 className="w-4 h-4" /> Usuń bez kopii zapasowej
              </button>
              <button onClick={() => setDialog(false)} className="w-full min-h-[44px] py-2.5 rounded-lg border border-slate-700 text-slate-400 text-sm flex items-center justify-center gap-2">
                <X className="w-4 h-4" /> Anuluj
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}