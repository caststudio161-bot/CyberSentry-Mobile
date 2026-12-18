import React, { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import {
  Workflow, Server, Smartphone, ShieldCheck, Activity, Mail, Clock,
  Loader2, ArrowLeft, Boxes, Calendar, FileText, RefreshCw, CheckCircle2, XCircle, Send,
} from "lucide-react";

// Makieta panelu zarządzania — przegląd wdrożeń, floty urządzeń i automatyzacji.
// Działa na realnych danych (HostDeployment / Device / ScanLog) i pozwala
// uruchomić dzienny digest ręcznie.
export default function ManagementDashboard() {
  const [hosts, setHosts] = useState([]);
  const [devices, setDevices] = useState([]);
  const [scans, setScans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [digestBusy, setDigestBusy] = useState(false);
  const [digestMsg, setDigestMsg] = useState("");

  const load = async () => {
    setLoading(true);
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      const p = profiles[0];
      if (p) {
        const [h, d, s] = await Promise.all([
          base44.entities.HostDeployment.list("-created_date"),
          base44.entities.Device.filter({ profile_id: p.id }),
          base44.entities.ScanLog.filter({ profile_id: p.id }, "-scan_date", 8),
        ]);
        setHosts(h);
        setDevices(d);
        setScans(s);
      }
    } catch (e) {}
    setLoading(false);
  };

  useEffect(() => { load(); }, []);

  const runDigest = async () => {
    setDigestBusy(true);
    setDigestMsg("");
    try {
      const res = await base44.functions.invoke("sendDailyDigest", {});
      const d = res?.data || res;
      setDigestMsg(`Wysłano digest: ${d?.scans ?? 0} skanów, ${d?.sos ?? 0} SOS, ${d?.new_accounts ?? 0} nowych kont.`);
    } catch (e) {
      setDigestMsg("Błąd: " + (e?.message || "nie udało się wysłać"));
    }
    setDigestBusy(false);
  };

  const onlineHosts = hosts.filter((h) => h.online).length;
  const protectedDevices = devices.filter((d) => d.is_protected).length;
  const scans24 = scans.filter((s) => s.scan_date && Date.now() - new Date(s.scan_date) < 86400000).length;

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex items-center gap-3 flex-wrap">
        <Link
          to="/dashboard"
          aria-label="Wróć do pulpitu"
          className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg border border-slate-700 text-slate-300 hover:bg-slate-800"
        >
          <ArrowLeft className="w-5 h-5" />
        </Link>
        <div className="flex-1 min-w-[180px]">
          <h1 className="text-2xl font-bold flex items-center gap-2">
            <Workflow className="w-6 h-6 text-cyan-400" /> Panel zarządzania
          </h1>
          <p className="text-slate-400 text-sm">Makieta — przegląd wdrożeń, floty urządzeń i automatyzacji</p>
        </div>
        <span className="text-[11px] px-2.5 py-1 rounded-full bg-amber-500/10 text-amber-400 border border-amber-500/20 font-semibold tracking-wide">MAKIETA</span>
      </div>

      {loading ? (
        <div className="flex items-center justify-center py-20">
          <Loader2 className="w-8 h-8 text-cyan-400 animate-spin" />
        </div>
      ) : (
        <>
          {/* KPI */}
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            <Kpi icon={Server} label="Wdrożenia online" value={`${onlineHosts}/${hosts.length}`} color="cyan" />
            <Kpi icon={Smartphone} label="Urządzenia" value={String(devices.length)} color="violet" />
            <Kpi icon={ShieldCheck} label="Chronione" value={`${protectedDevices}/${devices.length}`} color="emerald" />
            <Kpi icon={Activity} label="Skany (24h)" value={String(scans24)} color="amber" />
          </div>

          {/* Wdrożenia */}
          <Section icon={Server} title="Wdrożenia — hosty">
            {hosts.length === 0 ? (
              <Empty text="Brak zdefiniowanych hostów. Dodaj je na pulpicie (panel wdrożenia)." />
            ) : (
              <div className="space-y-2">
                {hosts.map((h) => (
                  <div key={h.id} className="flex items-center gap-3 p-3 rounded-lg bg-slate-950/40 border border-slate-800">
                    {h.online ? <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0" /> : <XCircle className="w-4 h-4 text-red-400 shrink-0" />}
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-medium truncate">{h.label}</p>
                      <p className="text-xs text-slate-500 truncate font-mono">{h.host_ip || h.url}</p>
                    </div>
                    <span className="text-xs text-slate-500 hidden sm:block">{h.last_check_at ? new Date(h.last_check_at).toLocaleString() : "—"}</span>
                    <span className={`text-xs px-2 py-0.5 rounded-full ${h.online ? "bg-emerald-500/10 text-emerald-400" : "bg-red-500/10 text-red-400"}`}>
                      {h.online ? "online" : "offline"}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </Section>

          {/* Flota urządzeń */}
          <Section icon={Smartphone} title="Flota urządzeń">
            {devices.length === 0 ? (
              <Empty text="Brak zarejestrowanych urządzeń." />
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {devices.map((d) => (
                  <div key={d.id} className="flex items-center gap-3 p-3 rounded-lg bg-slate-950/40 border border-slate-800">
                    <Smartphone className="w-4 h-4 text-slate-400 shrink-0" />
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-medium truncate">{d.device_name || d.model}</p>
                      <p className="text-xs text-slate-500 truncate">{[d.manufacturer, d.model].filter(Boolean).join(" · ") || d.operator || "—"}</p>
                    </div>
                    <span className={`text-xs px-2 py-0.5 rounded-full ${d.is_protected ? "bg-emerald-500/10 text-emerald-400" : "bg-amber-500/10 text-amber-400"}`}>
                      {d.is_protected ? "chronione" : "niechronione"}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </Section>

          {/* Automatyzacje */}
          <Section icon={Calendar} title="Automatyzacje i raporty">
            <div className="space-y-2">
              <div className="flex items-center gap-3 p-3 rounded-lg bg-slate-950/40 border border-slate-800">
                <Clock className="w-4 h-4 text-cyan-400 shrink-0" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium">Dzienny digest aktywności</p>
                  <p className="text-xs text-slate-500">Codziennie 08:00 — skany, SOS, odblokowania, nowe konta</p>
                </div>
                <span className="text-xs px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400">aktywny</span>
              </div>
              <div className="flex items-center gap-3 p-3 rounded-lg bg-slate-950/40 border border-slate-800">
                <Mail className="w-4 h-4 text-violet-400 shrink-0" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium">Raporty natychmiastowe</p>
                  <p className="text-xs text-slate-500">SOS i chroniona blokada → e-mail do admina (ze zdjęciem)</p>
                </div>
                <span className="text-xs px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400">aktywny</span>
              </div>
              <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3 p-3 rounded-lg bg-slate-950/40 border border-slate-800">
                <RefreshCw className="w-4 h-4 text-amber-400 shrink-0" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium">Uruchom digest teraz</p>
                  <p className="text-xs text-slate-500">Ręczne wyzwolenie podsumowania 24h</p>
                </div>
                <button
                  onClick={runDigest}
                  disabled={digestBusy}
                  className="px-3 py-2 min-h-[44px] rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-medium hover:bg-cyan-500/20 disabled:opacity-50 flex items-center justify-center gap-2"
                >
                  {digestBusy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
                  Wyślij
                </button>
              </div>
              {digestMsg && <p className="text-xs text-slate-400 px-1">{digestMsg}</p>}
            </div>
          </Section>

          {/* Ostatnie raporty / skany */}
          <Section icon={FileText} title="Ostatnie raporty skanów">
            {scans.length === 0 ? (
              <Empty text="Brak skanów." />
            ) : (
              <div className="space-y-2">
                {scans.map((s) => (
                  <div key={s.id} className="flex items-center gap-3 p-3 rounded-lg bg-slate-950/40 border border-slate-800">
                    <Boxes className="w-4 h-4 text-slate-500 shrink-0" />
                    <div className="flex-1 min-w-0">
                      <p className="text-sm capitalize">{s.scan_type}</p>
                      <p className="text-xs text-slate-500">{s.scan_date ? new Date(s.scan_date).toLocaleString() : "—"}</p>
                    </div>
                    <span className={`text-xs px-2 py-0.5 rounded-full ${s.status === "clean" ? "bg-emerald-500/10 text-emerald-400" : "bg-amber-500/10 text-amber-400"}`}>
                      {s.status}
                    </span>
                    <span className="text-xs text-slate-500 hidden sm:block">{s.threats_found || 0} zagr.</span>
                  </div>
                ))}
              </div>
            )}
          </Section>
        </>
      )}
    </div>
  );
}

function Kpi({ icon: Icon, label, value, color }) {
  const colors = {
    cyan: "text-cyan-400 bg-cyan-500/10",
    violet: "text-violet-400 bg-violet-500/10",
    emerald: "text-emerald-400 bg-emerald-500/10",
    amber: "text-amber-400 bg-amber-500/10",
  };
  return (
    <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
      <div className={`w-9 h-9 rounded-lg ${colors[color]} flex items-center justify-center mb-2`}>
        <Icon className="w-5 h-5" />
      </div>
      <p className="text-xs text-slate-500">{label}</p>
      <p className="text-xl font-bold mt-0.5">{value}</p>
    </div>
  );
}

function Section({ icon: Icon, title, children }) {
  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
      <h3 className="font-semibold text-sm flex items-center gap-2 mb-3">
        <Icon className="w-4 h-4 text-cyan-400" /> {title}
      </h3>
      {children}
    </div>
  );
}

function Empty({ text }) {
  return <p className="text-sm text-slate-500 text-center py-6">{text}</p>;
}