import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import { ADMIN_LOGIN_EMAIL } from "@/lib/packages";
import {
  Cloud, ShieldCheck, Loader2, RefreshCw, FileWarning, AlertTriangle,
  CheckCircle2, XCircle, HardDrive, Database, Bug, ChevronDown, ChevronUp, ScanLine, Trash2, Bell, PieChart as PieChartIcon,
} from "lucide-react";
import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip, Legend } from "recharts";

function formatSize(bytes) {
  if (!bytes) return "—";
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1048576) return `${(bytes / 1024).toFixed(1)} KB`;
  if (bytes < 1073741824) return `${(bytes / 1048576).toFixed(1)} MB`;
  return `${(bytes / 1073741824).toFixed(2)} GB`;
}

const SEV_STYLE = {
  high: "bg-red-500/10 border-red-500/30 text-red-300",
  medium: "bg-amber-500/10 border-amber-500/30 text-amber-300",
  low: "bg-slate-500/10 border-slate-500/30 text-slate-300",
};

export default function CloudProtection() {
  const navigate = useNavigate();
  const [authed, setAuthed] = useState(null);
  const [scanning, setScanning] = useState(false);
  const [report, setReport] = useState(null);
  const [error, setError] = useState("");
  const [history, setHistory] = useState([]);
  const [conn, setConn] = useState(null);
  const [connLoading, setConnLoading] = useState(false);
  const [expanded, setExpanded] = useState({ high: true, medium: true, low: false });
  const [deleting, setDeleting] = useState(null);
  const [deletedIds, setDeletedIds] = useState([]);
  const [scanProgress, setScanProgress] = useState(0);

  // Uprawnienia wymagane do skanowania — stałe per dostawca (nadane przez OAuth).
  const REQUIRED_SCOPES = {
    one_drive: ["Files.ReadWrite.All", "User.Read", "offline_access"],
    googledrive: ["drive", "email"],
  };

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const isAdmin = me?.email === ADMIN_LOGIN_EMAIL || me?.role === "admin";
        setAuthed(isAdmin);
        if (isAdmin) {
          loadHistory();
          loadConn();
        }
      } catch {
        setAuthed(false);
      }
    })();
  }, []);

  const loadConn = async () => {
    setConnLoading(true);
    try {
      const res = await base44.functions.invoke("getCloudConnectionStatus", {});
      setConn(res?.data?.providers || res?.providers || []);
    } catch (_) {}
    setConnLoading(false);
  };

  const deleteThreat = async (t) => {
    if (!t?.id) { setError("Brak ID pliku — nie można usunąć."); return; }
    if (!window.confirm(`Usunąć plik "${t.name}" z ${t.provider === "one_drive" ? "OneDrive" : "Google Drive"}? Tej operacji nie można cofnąć.`)) return;
    setDeleting(t.id);
    try {
      const res = await base44.functions.invoke("deleteCloudThreat", { provider: t.provider, file_id: t.id });
      if (res?.error) { setError(res.error); return; }
      setDeletedIds((p) => [...p, t.id]);
      setReport((r) => {
        if (!r) return r;
        const list = (() => { try { return JSON.parse(r.threats || "[]"); } catch (_) { return []; } })();
        const next = list.filter((x) => x.id !== t.id);
        const counts = { high: next.filter((x) => x.severity === "high").length, medium: next.filter((x) => x.severity === "medium").length, low: next.filter((x) => x.severity === "low").length };
        return { ...r, threats: JSON.stringify(next), threats_found: next.length, high_severity: counts.high, medium_severity: counts.medium, low_severity: counts.low };
      });
    } catch (e) {
      setError(e?.response?.data?.error || e.message || "Usunięcie nie powiodło się");
    }
    setDeleting(null);
  };

  const loadHistory = async () => {
    try {
      const rows = await base44.entities.CloudScanResult.list("-scanned_at", 10);
      setHistory(rows);
    } catch (_) {}
  };

  const runScan = async () => {
    setScanning(true);
    setError("");
    setReport(null);
    setScanProgress(0);
    const progTimer = setInterval(() => setScanProgress((p) => (p < 90 ? p + Math.random() * 7 + 2 : p)), 400);
    try {
      const res = await base44.functions.invoke("scanCloudFiles", {});
      setReport(res.data);
      loadHistory();
    } catch (e) {
      setError(e?.response?.data?.error || e.message || "Scan failed");
    }
    clearInterval(progTimer);
    setScanProgress(100);
    setTimeout(() => setScanProgress(0), 800);
    setScanning(false);
  };

  if (authed === null) {
    return <div className="flex items-center justify-center py-24"><Loader2 className="w-8 h-8 text-cyan-400 animate-spin" /></div>;
  }

  if (!authed) {
    return (
      <div className="max-w-md mx-auto px-6 py-16 text-center">
        <Cloud className="w-12 h-12 text-slate-600 mx-auto mb-4" />
        <h1 className="text-xl font-bold text-slate-200 mb-2">Cloud Protection</h1>
        <p className="text-sm text-slate-400 mb-6">
          Skanowanie chmury OneDrive i Google Drive pod kątem wirusów oraz trojanów jest dostępne tylko dla administratora konta SyncPower.
        </p>
        <button onClick={() => navigate("/dashboard")} className="min-h-[44px] px-5 rounded-xl bg-cyan-500 text-slate-950 text-sm font-bold">
          Wróć do pulpitu
        </button>
      </div>
    );
  }

  const threats = report ? (() => { try { return JSON.parse(report.threats || "[]"); } catch (_) { return []; } })() : [];
  const bySev = (s) => threats.filter((t) => t.severity === s);
  const pieData = report ? [
    { name: "Bezpieczne", value: Math.max(0, (report.files_scanned || 0) - (report.threats_found || 0)), color: "#10b981" },
    { name: "Wysokie ryzyko", value: report.high_severity || 0, color: "#ef4444" },
    { name: "Średnie ryzyko", value: report.medium_severity || 0, color: "#f59e0b" },
    { name: "Niskie ryzyko", value: report.low_severity || 0, color: "#64748b" },
  ].filter((d) => d.value > 0) : [];

  return (
    <div className="max-w-3xl mx-auto px-4 py-6 pb-24 space-y-5">
      <div className="flex items-center gap-3">
        <div className="w-11 h-11 rounded-xl bg-gradient-to-br from-cyan-400 to-blue-600 flex items-center justify-center">
          <Cloud className="w-6 h-6 text-white" />
        </div>
        <div>
          <h1 className="text-xl font-bold">Cloud Protection</h1>
          <p className="text-xs text-slate-500">Skanowanie plików OneDrive i Google Drive pod kątem zagrożeń</p>
        </div>
        <span className="ml-auto inline-flex items-center gap-1.5 text-[11px] px-2.5 py-1 rounded-full border bg-emerald-500/10 border-emerald-500/30 text-emerald-300">
          <Bell className="w-3 h-3" /> 24/7 Live Scan
        </span>
      </div>

      {/* Connections & permissions configuration */}
      <div className="rounded-2xl bg-slate-900/50 border border-slate-800 p-4 space-y-3">
        <div className="flex items-center gap-2">
          <ShieldCheck className="w-4 h-4 text-cyan-400" />
          <h2 className="font-bold text-sm">Połączenia i uprawnienia</h2>
          <button onClick={loadConn} disabled={connLoading} className="ml-auto min-w-[36px] min-h-[36px] flex items-center justify-center rounded-lg text-slate-400 hover:bg-slate-800 disabled:opacity-50" aria-label="Odświeź stan połączeń">
            <RefreshCw className={`w-4 h-4 ${connLoading ? "animate-spin" : ""}`} />
          </button>
        </div>
        <div className="space-y-2.5">
          {[
            { key: "one_drive", label: "OneDrive", Icon: HardDrive },
            { key: "googledrive", label: "Google Drive", Icon: Database },
          ].map((p) => {
            const live = (conn || []).find((c) => c.key === p.key);
            const connected = !!live?.connected;
            const scopes = REQUIRED_SCOPES[p.key] || [];
            const I = p.Icon;
            return (
              <div key={p.key} className="rounded-xl bg-slate-800/40 border border-slate-800 p-3">
                <div className="flex items-center gap-2 mb-2">
                  <I className="w-4 h-4 text-slate-300" />
                  <span className="text-sm font-semibold">{p.label}</span>
                  <span className={`ml-auto inline-flex items-center gap-1.5 text-[11px] px-2 py-1 rounded-full border ${connected ? "bg-emerald-500/10 border-emerald-500/30 text-emerald-300" : "bg-red-500/10 border-red-500/30 text-red-300"}`}>
                    {connected ? <CheckCircle2 className="w-3 h-3" /> : <XCircle className="w-3 h-3" />}
                    {connected ? "Połączone" : "Brak połączenia"}
                  </span>
                </div>
                <div className="flex flex-wrap gap-1.5">
                  {scopes.map((s) => (
                    <span key={s} className="text-[10px] font-mono px-1.5 py-0.5 rounded bg-cyan-500/10 border border-cyan-500/20 text-cyan-200">{s}</span>
                  ))}
                </div>
              </div>
            );
          })}
        </div>
        {!conn && !connLoading && (
          <p className="text-xs text-slate-500">Stan połączeń niedostępny — uruchom skanowanie, aby zweryfikować dostęp.</p>
        )}
        <p className="text-[11px] text-slate-500">
          Połączenia są współdzielone dla całego konta (model shared-account OAuth). Aby zmienić uprawnienia, połącz konto ponownie w panelu integracji Base44 (Dashboard → Integracje).
        </p>
      </div>

      {/* Provider cards */}
      <div className="grid grid-cols-2 gap-3">
        <ProviderCard
          icon={HardDrive}
          name="OneDrive"
          status={report?.one_drive_status}
          files={report?.one_drive_files}
        />
        <ProviderCard
          icon={Database}
          name="Google Drive"
          status={report?.google_drive_status}
          files={report?.google_drive_files}
        />
      </div>

      {report?.google_drive_status === "needs_permission" && (
        <div className="rounded-xl bg-amber-500/10 border border-amber-500/30 text-amber-200 text-xs px-3 py-2.5 flex items-start gap-2">
          <AlertTriangle className="w-4 h-4 shrink-0 mt-0.5" />
          <span>
            Google Drive ma tylko zakres <code className="font-mono">email</code> — brak dostępu do plików. Aby przeskanować Google Drive, połącz konto ponownie z zakresem <code className="font-mono">drive.readonly</code> w panelu integracji (Dashboard → Integracje → Google Drive).
          </span>
        </div>
      )}

      {/* Scan action */}
      <button
        onClick={runScan}
        disabled={scanning}
        className="w-full min-h-[52px] rounded-2xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-bold flex items-center justify-center gap-2 disabled:opacity-60"
      >
        {scanning ? <><Loader2 className="w-5 h-5 animate-spin" /> Skanowanie…</> : <><ScanLine className="w-5 h-5" /> Uruchom skanowanie chmury</>}
      </button>

      {(scanning || scanProgress > 0) && (
        <div className="rounded-2xl bg-slate-900/50 border border-slate-800 p-4">
          <div className="flex items-center justify-between text-xs mb-2">
            <span className="text-slate-400">{scanning ? "Skanowanie plików w chmurze…" : "Skan zakończony"}</span>
            <span className="font-mono text-cyan-300">{Math.round(scanProgress)}%</span>
          </div>
          <div className="h-2 rounded-full bg-slate-800 overflow-hidden">
            <div className="h-full bg-gradient-to-r from-cyan-500 to-blue-600 transition-all duration-300" style={{ width: `${scanProgress}%` }} />
          </div>
        </div>
      )}

      {error && (
        <div className="rounded-xl bg-red-500/10 border border-red-500/30 text-red-300 text-sm px-4 py-3 flex items-center gap-2">
          <XCircle className="w-4 h-4" /> {error}
        </div>
      )}

      {/* Report summary */}
      {report && (
        <div className="space-y-4">
          <div className="rounded-2xl bg-slate-900/50 border border-slate-800 p-5">
            <div className="flex items-center gap-2 mb-4">
              <ShieldCheck className="w-5 h-5 text-cyan-400" />
              <h2 className="font-bold">Raport skanowania</h2>
              <span className="ml-auto text-xs text-slate-500">{new Date(report.scanned_at).toLocaleString()}</span>
            </div>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
              <Stat label="Przeskanowane pliki" value={report.files_scanned} tone="cyan" />
              <Stat label="Zagrożenia" value={report.threats_found} tone={report.threats_found ? "red" : "emerald"} />
              <Stat label="Wysokie ryzyko" value={report.high_severity} tone="red" />
              <Stat label="Średnie ryzyko" value={report.medium_severity} tone="amber" />
            </div>
            {report.threats_found === 0 && report.files_scanned > 0 && (
              <div className="mt-4 flex items-center gap-2 text-emerald-300 text-sm">
                <CheckCircle2 className="w-4 h-4" /> Nie wykryto podejrzanych plików w przeskanowanych metadanych.
              </div>
            )}
            {report.error_note && (
              <p className="mt-3 text-xs text-slate-500">Uwagi: {report.error_note}</p>
            )}
          </div>

          {/* Pie chart — security status overview */}
          {pieData.length > 0 && (
            <div className="rounded-2xl bg-slate-900/50 border border-slate-800 p-5">
              <h2 className="font-bold flex items-center gap-2 mb-3"><PieChartIcon className="w-5 h-5 text-cyan-400" /> Status bezpieczeństwa</h2>
              <div className="h-52">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie data={pieData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={75} innerRadius={42} paddingAngle={2}>
                      {pieData.map((d, i) => <Cell key={i} fill={d.color} stroke="#0a0f1c" strokeWidth={2} />)}
                    </Pie>
                    <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #1e293b", borderRadius: 8, fontSize: 12 }} />
                    <Legend wrapperStyle={{ fontSize: 12 }} />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </div>
          )}

          {/* Threat list */}
          {threats.length > 0 && (
            <div className="rounded-2xl bg-slate-900/50 border border-slate-800 p-4 space-y-3">
              <h3 className="font-semibold text-sm flex items-center gap-2"><Bug className="w-4 h-4 text-red-400" /> Wykryte zagrożenia ({threats.length})</h3>
              {["high", "medium", "low"].map((sev) => {
                const list = bySev(sev);
                if (list.length === 0) return null;
                const open = expanded[sev];
                return (
                  <div key={sev} className="rounded-xl border border-slate-800 overflow-hidden">
                    <button
                      onClick={() => setExpanded((p) => ({ ...p, [sev]: !p[sev] }))}
                      className={`w-full flex items-center gap-2 px-3 py-2.5 text-sm ${SEV_STYLE[sev]} border-b border-slate-800/60`}
                    >
                      <span className="font-semibold uppercase">{sev === "high" ? "Wysokie" : sev === "medium" ? "Średnie" : "Niskie"} ryzyko</span>
                      <span className="ml-1">· {list.length}</span>
                      {open ? <ChevronUp className="w-4 h-4 ml-auto" /> : <ChevronDown className="w-4 h-4 ml-auto" />}
                    </button>
                    {open && (
                      <div className="divide-y divide-slate-800/60">
                        {list.map((t, i) => {
                          const isDeleted = deletedIds.includes(t.id);
                          return (
                            <div key={i} className="p-3">
                              <div className="flex items-start gap-2">
                                <FileWarning className={`w-4 h-4 mt-0.5 shrink-0 ${sev === "high" ? "text-red-400" : sev === "medium" ? "text-amber-400" : "text-slate-400"}`} />
                                <div className="flex-1 min-w-0">
                                  <p className="text-sm font-medium text-slate-200 break-all">{t.name}</p>
                                  <p className="text-xs text-slate-500 mt-0.5">{t.provider === "one_drive" ? "OneDrive" : "Google Drive"} · {formatSize(t.size)} · {t.threat_type}</p>
                                  <p className="text-xs text-slate-400 mt-1">{t.reason}</p>
                                </div>
                                {isDeleted ? (
                                  <span className="shrink-0 inline-flex items-center gap-1 text-[11px] text-emerald-300 bg-emerald-500/10 border border-emerald-500/30 px-2 py-1 rounded-lg"><CheckCircle2 className="w-3 h-3" /> Usunięto</span>
                                ) : (
                                  <button
                                    onClick={() => deleteThreat(t)}
                                    disabled={deleting === t.id}
                                    aria-label={`Usuń ${t.name}`}
                                    className="shrink-0 min-w-[40px] min-h-[40px] flex items-center justify-center gap-1.5 rounded-lg bg-red-500/10 border border-red-500/30 text-red-300 text-xs hover:bg-red-500/20 disabled:opacity-60"
                                  >
                                    {deleting === t.id ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <><Trash2 className="w-3.5 h-3.5" /> Usuń</>}
                                  </button>
                                )}
                              </div>
                            </div>
                          );
                        })}
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}

      {/* History */}
      {history.length > 0 && (
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
          <h3 className="font-semibold text-sm flex items-center gap-2 mb-3"><RefreshCw className="w-4 h-4 text-cyan-400" /> Historia skanowań</h3>
          <div className="space-y-1.5">
            {history.slice(0, 10).map((h) => (
              <button
                key={h.id}
                onClick={() => { setReport(h); setExpanded({ high: true, medium: true, low: false }); window.scrollTo({ top: 0, behavior: "smooth" }); }}
                className="w-full flex items-center gap-3 p-2.5 rounded-lg hover:bg-slate-800/40 text-left"
              >
                <span className={`w-2 h-2 rounded-full shrink-0 ${h.threats_found > 0 ? "bg-red-400" : "bg-emerald-400"}`} />
                <div className="flex-1 min-w-0">
                  <p className="text-xs text-slate-300 truncate">
                    {h.files_scanned} plików · {h.threats_found} zagrożeń
                    {h.high_severity > 0 && <span className="text-red-400"> · {h.high_severity} wysokie</span>}
                  </p>
                  <p className="text-[11px] text-slate-500">{new Date(h.scanned_at).toLocaleString()}</p>
                </div>
              </button>
            ))}
          </div>
        </div>
      )}

      <p className="text-center text-[10px] text-slate-600 pt-2">
        Skanowanie heurystyczne metadanych plików. Cloud Protection nie pobiera ani nie analizuje zawartości binarnej — pełny antywirus wymaga agenta na urządzeniu.
      </p>
    </div>
  );
}

function Stat({ label, value, tone }) {
  const tones = {
    cyan: "text-cyan-300",
    emerald: "text-emerald-300",
    red: "text-red-300",
    amber: "text-amber-300",
  };
  return (
    <div className="rounded-xl bg-slate-800/40 border border-slate-800 p-3">
      <p className="text-xs text-slate-500">{label}</p>
      <p className={`text-2xl font-bold mt-0.5 ${tones[tone]}`}>{value}</p>
    </div>
  );
}

function ProviderCard({ icon: Icon, name, status, files }) {
  const map = {
    ok: { color: "text-emerald-300 bg-emerald-500/10 border-emerald-500/30", label: "Połączone", Icon: CheckCircle2 },
    needs_permission: { color: "text-amber-300 bg-amber-500/10 border-amber-500/30", label: "Wymaga uprawnień", Icon: AlertTriangle },
    error: { color: "text-red-300 bg-red-500/10 border-red-500/30", label: "Błąd", Icon: XCircle },
    skipped: { color: "text-slate-400 bg-slate-800/40 border-slate-700", label: "Nie przeskanowano", Icon: Cloud },
  };
  const s = map[status] || map.skipped;
  const SIcon = s.Icon;
  return (
    <div className="rounded-2xl bg-slate-900/50 border border-slate-800 p-4">
      <div className="flex items-center gap-2 mb-2">
        <Icon className="w-4 h-4 text-slate-300" />
        <span className="text-sm font-semibold">{name}</span>
      </div>
      <div className={`inline-flex items-center gap-1.5 text-[11px] px-2 py-1 rounded-full border ${s.color}`}>
        <SIcon className="w-3 h-3" /> {s.label}
      </div>
      {typeof files === "number" && status === "ok" && (
        <p className="text-xs text-slate-500 mt-2">{files} plików przeskanowanych</p>
      )}
    </div>
  );
}