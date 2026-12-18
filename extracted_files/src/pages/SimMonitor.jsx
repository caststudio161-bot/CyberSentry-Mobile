import React, { useState, useEffect } from "react";
import { Wifi, Loader2, Settings2, Save, MessageSquare, Video, PhoneForwarded, Signal, History } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { useRefresh } from "@/lib/refreshContext";
import { toast } from "@/components/ui/use-toast";
import SimStatusCard from "@/components/sim/SimStatusCard";
import SimAutoScan from "@/components/sim/SimAutoScan";

const FWD_OPTIONS = [
  { value: "none", label: "Brak" },
  { value: "unconditional", label: "Bezwarunkowe (operator)" },
  { value: "busy", label: "Zajęte (operator)" },
  { value: "no_answer", label: "Brak odpowiedzi (operator)" },
  { value: "non_operator", label: "Na inną usługę niż operator ⚠️" },
];

function useLiveNet() {
  const conn = navigator.connection || navigator.mozConnection || navigator.webkitConnection;
  const [live, setLive] = useState({
    online: navigator.onLine,
    downlink: conn?.downlink || 0,
    rtt: conn?.rtt || 0,
    effectiveType: conn?.effectiveType || "",
    type: conn?.type || "",
  });
  useEffect(() => {
    const update = () => setLive({
      online: navigator.onLine,
      downlink: conn?.downlink || 0,
      rtt: conn?.rtt || 0,
      effectiveType: conn?.effectiveType || "",
      type: conn?.type || "",
    });
    window.addEventListener("online", update);
    window.addEventListener("offline", update);
    conn?.addEventListener?.("change", update);
    return () => {
      window.removeEventListener("online", update);
      window.removeEventListener("offline", update);
      conn?.removeEventListener?.("change", update);
    };
  }, [conn]);
  return live;
}

export default function SimMonitor() {
  const { setRefreshHandler } = useRefresh();
  const live = useLiveNet();
  const [profile, setProfile] = useState(null);
  const [sim, setSim] = useState(null);
  const [device, setDevice] = useState(null);
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [apn, setApn] = useState("");
  const [callForwarding, setCallForwarding] = useState("none");
  const [mms, setMms] = useState(false);
  const [video, setVideo] = useState(false);

  const loadAll = async () => {
    setLoading(true);
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      const p = profiles[0];
      setProfile(p);
      const [devices, numbers, reps] = await Promise.all([
        base44.entities.Device.filter({ profile_id: p.id }),
        base44.entities.PhoneNumber.filter({ profile_id: p.id }),
        base44.entities.SimReport.filter({ profile_id: p.id }, "-scanned_at", 15).catch(() => []),
      ]);
      setDevice(devices[0] || null);
      const line = numbers.find((n) => n.line_role === "primary" && n.is_active) || numbers[0] || null;
      setSim(line);
      setApn(line?.apn || "");
      setCallForwarding(line?.call_forwarding || "none");
      setMms(!!line?.mms_enabled);
      setVideo(!!line?.video_call_enabled);
      setReports(reps);
    } catch (_) {} finally { setLoading(false); }
  };

  useEffect(() => { loadAll(); }, []);
  useEffect(() => { setRefreshHandler(loadAll); return () => setRefreshHandler(null); }, [setRefreshHandler]);

  const saveSettings = async () => {
    if (!sim?.id) { toast({ title: "Brak aktywnej karty SIM", variant: "destructive" }); return; }
    setSaving(true);
    try {
      const fwd = callForwarding;
      const hijack = fwd === "non_operator";
      await base44.entities.PhoneNumber.update(sim.id, {
        apn, call_forwarding: fwd, mms_enabled: mms, video_call_enabled: video,
        hijack_flag: hijack,
        sim_status: hijack ? "hijack_suspect" : (sim.cloned_flag ? "cloned_suspect" : sim.is_active === false ? "inactive" : "active"),
      });
      toast({ title: "Ustawienia SIM zapisane" });
      loadAll();
    } catch (e) { toast({ title: "Zapis nieudany", variant: "destructive" }); } finally { setSaving(false); }
  };

  const liveNet = {
    signal_bars: live.downlink > 5 ? 4 : live.downlink > 2 ? 3 : live.downlink > 0.5 ? 2 : live.online ? 1 : 0,
    network_type: !live.online ? "offline" : live.effectiveType ? live.effectiveType.toUpperCase() : "wifi",
  };

  if (loading) return <div className="p-6 flex items-center justify-center min-h-[60vh]"><Loader2 className="w-8 h-8 text-cyan-400 animate-spin" /></div>;

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6 pb-24">
      <div>
        <h1 className="text-2xl font-bold">Monitor SIM</h1>
        <p className="text-slate-400 text-sm">Nadór karty SIM: zasięg, sieć, APN, przekierowania, klonowanie, MMS, wideo, internet.</p>
      </div>

      {/* Live network */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Wifi className="w-5 h-5 text-cyan-400" /> Sieć & internet (na żywo)</h3>
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-sm">
          <Stat label="Stan" value={live.online ? "Online" : "Offline"} color={live.online ? "text-emerald-400" : "text-red-400"} />
          <Stat label="Typ sieci" value={liveNet.network_type} mono />
          <Stat label="Pobieranie" value={`${live.downlink || 0} Mbps`} mono />
          <Stat label="Opóźnienie" value={`${live.rtt || 0} ms`} mono />
          <Stat label="Zasięg" value={`${liveNet.signal_bars}/4 ${"▮".repeat(liveNet.signal_bars)}${"▯".repeat(4 - liveNet.signal_bars)}`} mono />
          <Stat label="Połączenie" value={live.type || "wifi"} />
        </div>
      </div>

      {/* SIM status */}
      <SimStatusCard sim={sim} live={liveNet} />

      {/* Device IMEI */}
      {device && (
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
          <h3 className="font-semibold mb-3 text-sm">Urządzenie (IMEI)</h3>
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 text-sm">
            <Stat label="Model" value={device.device_name || "—"} />
            <Stat label="IMEI" value={device.imei || "—"} mono />
            <Stat label="UID urządzenia" value={device.device_uid || "—"} mono />
          </div>
        </div>
      )}

      {/* Settings: APN, call forwarding, MMS, video */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Settings2 className="w-5 h-5 text-cyan-400" /> Ustawienia SIM</h3>
        <label className="text-xs text-slate-500">APN (dane)</label>
        <input value={apn} onChange={(e) => setApn(e.target.value)} placeholder="np. internet.syncpower.com" className="w-full min-h-[44px] rounded-lg bg-slate-950 border border-slate-800 px-3 text-sm font-mono mb-3" />
        <label className="text-xs text-slate-500 flex items-center gap-1"><PhoneForwarded className="w-3.5 h-3.5" /> Przekierowanie połączeń</label>
        <select value={callForwarding} onChange={(e) => setCallForwarding(e.target.value)} className="w-full min-h-[44px] rounded-lg bg-slate-950 border border-slate-800 px-3 text-sm mb-3">
          {FWD_OPTIONS.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
        </select>
        <div className="flex flex-col sm:flex-row gap-3 mb-4">
          <Toggle icon={MessageSquare} label="MMS" value={mms} onChange={setMms} />
          <Toggle icon={Video} label="Video call (VoLTE / aplikacja)" value={video} onChange={setVideo} />
        </div>
        <button onClick={saveSettings} disabled={saving} className="w-full min-h-[48px] rounded-xl bg-cyan-500 text-slate-950 text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-50">
          {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />} Zapisz ustawienia SIM
        </button>
      </div>

      {/* Auto-scan */}
      <SimAutoScan profile={profile} sim={sim} onScanComplete={loadAll} />

      {/* History */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><History className="w-5 h-5 text-cyan-400" /> Historia skanów SIM</h3>
        {reports.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-4">Brak skanów — uruchom automatyczny skan powyżej.</p>
        ) : (
          <div className="space-y-2">
            {reports.map((r) => (
              <div key={r.id} className="flex items-center gap-3 p-3 rounded-lg bg-slate-950">
                <Signal className={`w-4 h-4 shrink-0 ${r.cloned_flag || r.hijack_flag ? "text-amber-400" : "text-emerald-400"}`} />
                <div className="flex-1 min-w-0">
                  <p className="text-xs font-mono truncate">IMEI {r.imei || "—"} · ICCID …{r.iccid?.slice(-4) || "—"} · {r.phone_number || "—"}</p>
                  <p className="text-xs text-slate-500">{r.network_type} · {r.downlink_mbps}Mbps · {r.sim_status}{r.call_forwarding && r.call_forwarding !== "none" ? ` · fwd: ${r.call_forwarding}` : ""}</p>
                </div>
                <span className="text-xs text-slate-500">{r.scanned_at ? new Date(r.scanned_at).toLocaleString() : ""}</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

function Stat({ label, value, color, mono }) {
  return (
    <div>
      <p className="text-xs text-slate-500">{label}</p>
      <p className={`text-sm ${color || "text-slate-200"} ${mono ? "font-mono" : ""} truncate`}>{value}</p>
    </div>
  );
}

function Toggle({ icon: Icon, label, value, onChange }) {
  return (
    <button onClick={() => onChange(!value)} className="flex-1 min-h-[44px] rounded-lg border px-3 flex items-center gap-2 text-sm text-left" style={{ borderColor: value ? "rgb(34 211 238 / 0.4)" : "rgb(30 41 59)", background: value ? "rgb(34 211 238 / 0.08)" : "transparent", color: value ? "rgb(103 232 249)" : "rgb(148 163 184)" }}>
      <Icon className="w-4 h-4" /> {label}
      <span className="ml-auto text-xs font-bold">{value ? "WŁ" : "WYŁ"}</span>
    </button>
  );
}