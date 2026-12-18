import React, { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import { ShieldCheck, Smartphone, Laptop, Monitor, AlertTriangle, CheckCircle2, Stethoscope, RotateCcw, Trash2, Activity, Ban } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { detectDeviceInfo } from "@/lib/deviceInfo";

// Dedicated antivirus dashboard: one view for the phone's and the connected
// computer's security status, a list of detected threats with quick-quarantine,
// and an entry to remote diagnostics.
export default function AntivirusDashboard() {
  const [profile, setProfile] = useState(null);
  const [devices, setDevices] = useState([]);
  const [scans, setScans] = useState([]);
  const [quarantine, setQuarantine] = useState([]);
  const [deviceInfo, setDeviceInfo] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState({});

  useEffect(() => { setDeviceInfo(detectDeviceInfo()); load(); }, []);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const ps = await base44.entities.UserProfile.filter({ email: me.email });
      const p = ps[0]; setProfile(p);
      const [ds, sc, q] = await Promise.all([
        base44.entities.Device.filter({ profile_id: p.id }),
        base44.entities.ScanLog.filter({ profile_id: p.id }, "-scan_date", 20),
        base44.entities.Quarantine.filter({ profile_id: p.id }, "-created_date", 50),
      ]);
      setDevices(ds); setScans(sc); setQuarantine(q);
    } catch (e) {}
    setLoading(false);
  };

  const computers = devices.filter((d) => d.device_type === "laptop" || d.device_type === "desktop");
  const computer = computers[0] || null;
  const phoneScans = scans.filter((s) => !s.device_id);
  const computerScans = scans.filter((s) => s.device_id);
  const phoneThreats = phoneScans.reduce((n, s) => n + (s.threats_found || 0), 0);
  const computerThreats = computerScans.reduce((n, s) => n + (s.threats_found || 0), 0);
  const phoneLast = phoneScans[0]?.scan_date;
  const phoneStatus = phoneScans[0]?.status || "clean";

  // Detected threats from recent scans that are not yet quarantined
  const quarantinedNames = new Set(quarantine.filter((q) => q.status === "quarantined").map((q) => q.name));
  const detected = [];
  scans.forEach((s) => {
    let arr = [];
    try { arr = s.threat_details ? JSON.parse(s.threat_details) : []; } catch (e) {}
    const comp = s.device_id && computers.find((c) => c.id === s.device_id);
    arr.forEach((th) => detected.push({ ...th, scan_id: s.id, device: comp ? comp.device_name : "Telefon", device_type: comp ? comp.device_type : "phone", key: (th.file || th.type) + s.id }));
  });
  const pendingThreats = detected.filter((th) => th.file && !quarantinedNames.has(th.file));
  const qThreats = quarantine.filter((q) => q.item_type === "threat" && q.status === "quarantined");

  const quickQuarantine = async (th) => {
    setBusy((b) => ({ ...b, [th.key]: true }));
    try {
      await base44.entities.Quarantine.create({
        profile_id: profile.id, item_type: "threat", name: th.file, threat_type: th.type,
        severity: th.severity, source: "dashboard", status: "quarantined",
        detail: `Szybka kwarantanna z pulpitu antywirusowego · ${th.device}`,
      });
      toast({ title: "Zagrożenie poddane kwarantannie", description: th.file });
      load();
    } catch (e) { toast({ title: "Błąd kwarantanny", variant: "destructive" }); }
    setBusy((b) => ({ ...b, [th.key]: false }));
  };
  const restore = async (q) => { try { await base44.entities.Quarantine.update(q.id, { status: "restored" }); toast({ title: "Przywrócono" }); load(); } catch (e) {} };
  const remove = async (q) => { try { await base44.entities.Quarantine.delete(q.id); toast({ title: "Usunięto" }); load(); } catch (e) {} };

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6 pb-24">
      <div className="flex items-center justify-between flex-wrap gap-2">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2"><ShieldCheck className="w-6 h-6 text-cyan-400" /> Pulpit Antywirusowy</h1>
          <p className="text-slate-400 text-sm">Stan bezpieczeństwa telefonu i komputera w jednym widoku</p>
        </div>
        <Link to="/remote" className="min-h-[44px] px-3 rounded-lg border border-cyan-500/30 text-cyan-400 text-sm font-bold flex items-center gap-1.5"><Stethoscope className="w-4 h-4" /> Zdalna diagnostyka</Link>
      </div>

      {/* Status: phone + computer */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <StatusCard
          icon={Smartphone}
          title="Telefon (to urządzenie)"
          subtitle={deviceInfo ? `${deviceInfo.manufacturer} ${deviceInfo.model}` : "—"}
          protectedOk={phoneStatus !== "threats_found"}
          lastScan={phoneLast}
          threats={phoneThreats}
        />
        <StatusCard
          icon={computer?.device_type === "laptop" ? Laptop : Monitor}
          title={computer ? computer.device_name : "Brak komputera"}
          subtitle={computer ? `${computer.manufacturer} ${computer.model}` : "Dodaj laptopa/komputer w Zarządzaniu urządzeniami"}
          protectedOk={computer ? !!computer.is_protected && !computerThreats : false}
          lastScan={computer?.last_scan}
          threats={computerThreats}
          dimmed={!computer}
        />
      </div>

      {/* Detected threats — quick quarantine */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><AlertTriangle className="w-5 h-5 text-amber-400" /> Wykryte zagrożenia ({pendingThreats.length})</h3>
        {pendingThreats.length === 0 ? (
          <p className="text-sm text-slate-500 py-3 text-center flex items-center justify-center gap-1.5"><CheckCircle2 className="w-4 h-4 text-emerald-400" /> Brak nowych wykrytych zagrożeń — wszystkie poddane kwarantannie.</p>
        ) : (
          <div className="space-y-2">
            {pendingThreats.map((th) => (
              <div key={th.key} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950">
                <AlertTriangle className="w-4 h-4 text-amber-400 shrink-0" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-mono truncate">{th.file}</p>
                  <p className="text-xs text-slate-500">{th.type} · {th.device} · {th.severity}</p>
                </div>
                <button onClick={() => quickQuarantine(th)} disabled={busy[th.key]} className="min-h-[36px] px-3 rounded-lg bg-amber-500/10 border border-amber-500/30 text-amber-400 text-xs font-bold flex items-center gap-1.5 disabled:opacity-50">
                  {busy[th.key] ? <Activity className="w-3.5 h-3.5 animate-pulse" /> : <Ban className="w-3.5 h-3.5" />} Kwarantanna
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Quarantined items */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Ban className="w-5 h-5 text-red-400" /> Kwarantanna ({qThreats.length})</h3>
        {qThreats.length === 0 ? (
          <p className="text-sm text-slate-500 py-3 text-center">Brak elementów w kwarantannie.</p>
        ) : (
          <div className="space-y-2">
            {qThreats.map((q) => (
              <div key={q.id} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950">
                <Ban className="w-4 h-4 text-red-400 shrink-0" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-mono truncate">{q.name}</p>
                  <p className="text-xs text-slate-500 truncate">{q.threat_type}{q.detail ? ` · ${q.detail}` : ""}</p>
                </div>
                <button onClick={() => restore(q)} className="min-h-[36px] px-2 rounded-lg border border-slate-700 text-slate-300 text-xs flex items-center gap-1 hover:bg-slate-800"><RotateCcw className="w-3.5 h-3.5" /> Przywróć</button>
                <button onClick={() => remove(q)} className="min-h-[36px] px-2 rounded-lg border border-red-500/30 text-red-400 text-xs flex items-center gap-1 hover:bg-red-500/10"><Trash2 className="w-3.5 h-3.5" /> Usuń</button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Remote diagnostics CTA */}
      <Link to="/remote" className="block rounded-2xl bg-gradient-to-br from-cyan-500/10 to-blue-600/10 border border-cyan-500/20 p-4 hover:border-cyan-500/40 transition-all">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-cyan-500/15 text-cyan-400 flex items-center justify-center"><Stethoscope className="w-5 h-5" /></div>
          <div className="flex-1">
            <p className="text-sm font-semibold">Zdalna diagnostyka komputera</p>
            <p className="text-xs text-slate-400">Połącz się z komputerem i uruchom konsolę poleceń AI (CMD) z uprawnieniami administratora.</p>
          </div>
          <span className="text-cyan-400 text-sm font-bold">Otwórz →</span>
        </div>
      </Link>
    </div>
  );
}

function StatusCard({ icon: Icon, title, subtitle, protectedOk, lastScan, threats, dimmed }) {
  return (
    <div className={`rounded-2xl bg-slate-900/40 border p-4 ${dimmed ? "border-slate-800 opacity-70" : protectedOk ? "border-emerald-500/20" : "border-amber-500/30"}`}>
      <div className="flex items-center gap-3 mb-3">
        <div className={`w-10 h-10 rounded-xl flex items-center justify-center ${protectedOk ? "bg-emerald-500/10 text-emerald-400" : "bg-amber-500/10 text-amber-400"}`}><Icon className="w-5 h-5" /></div>
        <div className="flex-1 min-w-0">
          <p className="text-sm font-semibold truncate">{title}</p>
          <p className="text-xs text-slate-500 truncate">{subtitle}</p>
        </div>
        {protectedOk ? <span className="text-[10px] px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 flex items-center gap-1"><ShieldCheck className="w-3 h-3" /> Chronione</span> : <span className="text-[10px] px-2 py-0.5 rounded-full bg-amber-500/10 text-amber-400 border border-amber-500/20 flex items-center gap-1"><AlertTriangle className="w-3 h-3" /> Uwaga</span>}
      </div>
      <div className="grid grid-cols-2 gap-3 text-xs">
        <div>
          <p className="text-slate-500">Ostatni skan</p>
          <p className="text-slate-200">{lastScan ? new Date(lastScan).toLocaleString() : "—"}</p>
        </div>
        <div>
          <p className="text-slate-500">Wykryte zagrożenia</p>
          <p className={threats > 0 ? "text-amber-400 font-bold" : "text-emerald-400"}>{threats}</p>
        </div>
      </div>
    </div>
  );
}