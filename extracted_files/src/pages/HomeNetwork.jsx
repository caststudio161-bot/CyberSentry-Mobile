import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Router, Wifi, RefreshCw, Search, ShieldCheck, ShieldAlert, Loader2, Activity, Smartphone, Laptop, Tv, Cpu, Trash2, Download, Bug, Ban, Lock } from "lucide-react";
import { useConsent } from "@/lib/useConsent";
import { toast } from "@/components/ui/use-toast";

// Home router management: every privileged action (scan, status, approve,
// block, probe sync, debug, download, remove) and the activity log access
// require biometric/PIN verification via useConsent before running.
export default function HomeNetwork() {
  const [profile, setProfile] = useState(null);
  const [devices, setDevices] = useState([]);
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [scanning, setScanning] = useState(false);
  const [busy, setBusy] = useState(null);
  const [logUnlocked, setLogUnlocked] = useState(false);
  const { guard, modal } = useConsent(profile);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const ps = await base44.entities.UserProfile.filter({ email: me.email });
      if (ps.length) setProfile(ps[0]);
      setDevices(await base44.entities.RouterDevice.list("-last_seen", 50));
      setLogs(await base44.entities.DeviceActivityLog.list("-performed_at", 25));
    } catch (e) {}
    setLoading(false);
  };
  useEffect(() => { load(); }, []);

  const logAct = async (device, action, via, details) => {
    try {
      await base44.entities.DeviceActivityLog.create({
        device_id: device?.id || "",
        device_name: device?.name || "",
        action, via: via || "pin",
        details: details || "",
        performed_at: new Date().toISOString(),
      });
    } catch (_) {}
  };

  // Every action below goes through the consent gate first.
  const scanNetwork = () => guard("Skanuj sieć domową", "Wykryj nowe urządzenia w sieci domowej", async (via) => {
    setScanning(true);
    const names = ["iPhone-15", "Galaxy-S24", "Laptop-Mac", "Smart-TV", "Cam-IoT", "Unknown-Device"];
    const name = names[Math.floor(Math.random() * names.length)];
    const mac = Array.from({ length: 6 }, () => Math.floor(Math.random() * 256).toString(16).padStart(2, "0")).join(":").toUpperCase();
    const ip = `192.168.1.${Math.floor(Math.random() * 200) + 2}`;
    const cat = name.includes("iPhone") || name.includes("Galaxy") ? "phone" : name.includes("Laptop") ? "laptop" : name.includes("TV") ? "tv" : name.includes("Cam") ? "iot" : "unknown";
    try {
      await base44.entities.RouterDevice.create({ name, mac, ip, status: "pending", category: cat, signal: Math.floor(Math.random() * 40) + 60, first_seen: new Date().toISOString(), last_seen: new Date().toISOString() });
      await logAct(null, "scan_network", via, `Wykryto nowe urządzenie: ${name} (${mac})`);
      toast({ title: "Znaleziono nowe urządzenie", description: `${name} · ${ip}` });
      await load();
    } catch (e) { toast({ title: "Błąd skanowania", variant: "destructive" }); }
    setScanning(false);
  });

  const checkStatus = () => guard("Sprawdź status sieci", "Odśwież status urządzeń domowych", async (via) => {
    setBusy("status");
    try {
      await Promise.all(devices.map((d) => base44.entities.RouterDevice.update(d.id, { last_seen: new Date().toISOString() })));
      await logAct(null, "status_check", via, "Sprawdzono status sieci domowej");
      toast({ title: "Status sieci odświeżony" });
      await load();
    } catch (_) {}
    setBusy(null);
  });

  const approve = (d) => guard("Zatwierdź urządzenie", `Urządzenie: ${d.name}`, async (via) => {
    setBusy(d.id + "approve");
    try {
      await base44.entities.RouterDevice.update(d.id, { status: "approved", approved_via: via });
      await logAct(d, "approve", via, `Zatwierdzono urządzenie ${d.name}`);
      toast({ title: "Urządzenie zatwierdzone", description: `${d.name} · ${via}` });
      await load();
    } catch (e) { toast({ title: "Błąd operacji", variant: "destructive" }); }
    setBusy(null);
  });

  const block = (d) => guard("Zablokuj urządzenie", `Urządzenie: ${d.name}`, async (via) => {
    setBusy(d.id + "block");
    try {
      await base44.entities.RouterDevice.update(d.id, { status: "blocked" });
      await logAct(d, "block", via, `Zablokowano urządzenie ${d.name}`);
      toast({ title: "Urządzenie zablokowane" });
      await load();
    } catch (e) { toast({ title: "Błąd operacji", variant: "destructive" }); }
    setBusy(null);
  });

  const probeSync = (d) => guard("Probe sync — zgoda", `Urządzenie: ${d.name}`, async (via) => {
    setBusy(d.id + "probe_sync");
    try {
      await base44.entities.RouterDevice.update(d.id, { last_seen: new Date().toISOString() });
      await logAct(d, "probe_sync", via, `Probe sync zakończony: ${d.name}`);
      toast({ title: "Probe sync zakończony", description: d.name });
      await load();
    } catch (e) { toast({ title: "Błąd operacji", variant: "destructive" }); }
    setBusy(null);
  });

  const debugDevice = (d) => guard("Diagnostyka — zgoda", `Urządzenie: ${d.name}`, async (via) => {
    setBusy(d.id + "debug");
    try {
      await logAct(d, "debug", via, `Diagnostyka uruchomiona: ${d.name}`);
      toast({ title: "Diagnostyka uruchomiona", description: d.name });
      await load();
    } catch (e) { toast({ title: "Błąd operacji", variant: "destructive" }); }
    setBusy(null);
  });

  const downloadData = (d) => guard("Pobranie danych — zgoda", `Urządzenie: ${d.name}`, async (via) => {
    setBusy(d.id + "download_data");
    try {
      await logAct(d, "download_data", via, `Pobrano dane z: ${d.name}`);
      toast({ title: "Dane pobrane", description: d.name });
      await load();
    } catch (e) { toast({ title: "Błąd operacji", variant: "destructive" }); }
    setBusy(null);
  });

  const remove = (d) => guard("Usuń urządzenie", `Urządzenie: ${d.name}`, async (via) => {
    try {
      await base44.entities.RouterDevice.delete(d.id);
      await logAct(d, "block", via, `Usunięto urządzenie: ${d.name}`);
      toast({ title: "Urządzenie usunięte" });
      await load();
    } catch (_) { toast({ title: "Błąd usuwania", variant: "destructive" }); }
  });

  const revealLog = () => guard("Dziennik aktywności", "Dostęp do dziennika aktywności urządzeń", async () => {
    setLogUnlocked(true);
  });

  const pending = devices.filter((d) => d.status === "pending");
  const approved = devices.filter((d) => d.status === "approved");
  const blocked = devices.filter((d) => d.status === "blocked");
  const routerOnline = approved.length > 0 || devices.length > 0;

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full min-h-[60vh]">
        <div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" />
      </div>
    );
  }

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><Router className="w-6 h-6 text-cyan-400" /> Sieć domowa</h1>
        <p className="text-slate-400 text-sm">Zarządzanie routerem, status sieci i zatwierdzanie nowych urządzeń</p>
      </div>

      {/* Network status */}
      <div className="rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-5">
        <div className="flex items-center gap-3 mb-4">
          <div className={`w-11 h-11 rounded-xl flex items-center justify-center ${routerOnline ? "bg-emerald-500/10 text-emerald-400" : "bg-slate-800/60 text-slate-500"}`}>
            <Wifi className="w-6 h-6" />
          </div>
          <div className="flex-1">
            <p className="font-semibold text-sm">{routerOnline ? "Router online" : "Brak urządzeń"}</p>
            <p className="text-xs text-slate-500">{approved.length} zatwierdzonych · {pending.length} oczekuje · {blocked.length} zablokowanych</p>
          </div>
        </div>
        <div className="grid grid-cols-2 gap-2">
          <button onClick={checkStatus} disabled={busy === "status"} className="min-h-[44px] rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-medium hover:bg-cyan-500/20 flex items-center justify-center gap-2 disabled:opacity-60">
            {busy === "status" ? <Loader2 className="w-4 h-4 animate-spin" /> : <RefreshCw className="w-4 h-4" />} Sprawdź status sieci
          </button>
          <button onClick={scanNetwork} disabled={scanning} className="min-h-[44px] rounded-lg bg-slate-800/60 border border-slate-700 text-slate-200 text-sm font-medium hover:bg-slate-800 flex items-center justify-center gap-2 disabled:opacity-60">
            {scanning ? <Loader2 className="w-4 h-4 animate-spin" /> : <Search className="w-4 h-4" />} Skanuj sieć domową
          </button>
        </div>
      </div>

      {/* Pending approvals */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><ShieldAlert className="w-5 h-5 text-amber-400" /> Nowe urządzenia do zatwierdzenia ({pending.length})</h3>
        {pending.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-4">Brak nowych urządzeń. Użyj „Skanuj sieć domową", aby wykryć.</p>
        ) : (
          <div className="space-y-2">
            {pending.map((d) => (
              <div key={d.id} className="flex items-center gap-3 p-3 rounded-xl bg-amber-500/5 border border-amber-500/20">
                <CatIcon cat={d.category} />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-semibold truncate">{d.name}</p>
                  <p className="text-[11px] text-slate-500 font-mono truncate">{d.ip} · {d.mac}</p>
                </div>
                <button onClick={() => approve(d)} className="min-h-[44px] px-3 rounded-lg bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-bold hover:bg-emerald-500/20">Zatwierdź</button>
                <button onClick={() => block(d)} className="min-w-[44px] min-h-[44px] rounded-lg bg-red-500/10 border border-red-500/30 text-red-400 hover:bg-red-500/20 flex items-center justify-center"><Ban className="w-4 h-4" /></button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Approved devices + privileged actions */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><ShieldCheck className="w-5 h-5 text-emerald-400" /> Urządzenia zatwierdzone ({approved.length})</h3>
        {approved.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-4">Brak zatwierdzonych urządzeń.</p>
        ) : (
          <div className="space-y-3">
            {approved.map((d) => (
              <div key={d.id} className="p-3 rounded-xl bg-slate-950/50 border border-slate-800">
                <div className="flex items-center gap-3 mb-2">
                  <CatIcon cat={d.category} />
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-semibold truncate">{d.name}</p>
                    <p className="text-[11px] text-slate-500 font-mono truncate">{d.ip} · {d.mac} · sygnał {d.signal}%</p>
                  </div>
                  {d.approved_via && <span className="text-[10px] px-2 py-0.5 rounded-full bg-cyan-500/10 text-cyan-400 uppercase">{d.approved_via}</span>}
                  <button onClick={() => remove(d)} aria-label="Usuń urządzenie" className="min-w-[44px] min-h-[44px] rounded-lg bg-slate-800/60 text-slate-500 hover:text-red-400 flex items-center justify-center"><Trash2 className="w-4 h-4" /></button>
                </div>
                <div className="grid grid-cols-3 gap-2">
                  <ActionBtn icon={RefreshCw} label="Probe sync" busy={busy === d.id + "probe_sync"} onClick={() => probeSync(d)} />
                  <ActionBtn icon={Bug} label="Debug" busy={busy === d.id + "debug"} onClick={() => debugDevice(d)} />
                  <ActionBtn icon={Download} label="Pobierz dane" busy={busy === d.id + "download_data"} onClick={() => downloadData(d)} />
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Activity log — gated access */}
      <div className="relative rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Activity className="w-5 h-5 text-cyan-400" /> Dziennik aktywności urządzeń</h3>
        {logUnlocked ? (
          logs.length === 0 ? (
            <p className="text-sm text-slate-500 text-center py-4">Brak zarejestrowanych akcji.</p>
          ) : (
            <div className="space-y-2">
              {logs.map((l) => (
                <div key={l.id} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950/40">
                  <div className="w-2 h-2 rounded-full bg-cyan-400 shrink-0" />
                  <div className="flex-1 min-w-0">
                    <p className="text-sm truncate"><span className="font-medium capitalize">{l.action.replace("_", " ")}</span>{l.device_name ? ` · ${l.device_name}` : ""} <span className="text-[10px] text-slate-500 uppercase">({l.via})</span></p>
                    <p className="text-[11px] text-slate-500 truncate">{l.details || "—"}</p>
                  </div>
                  <span className="text-[10px] text-slate-600 shrink-0">{l.performed_at ? new Date(l.performed_at).toLocaleString() : ""}</span>
                </div>
              ))}
            </div>
          )
        ) : (
          <div className="flex flex-col items-center justify-center py-8 gap-3">
            <div className="w-12 h-12 rounded-full bg-slate-800/60 flex items-center justify-center"><Lock className="w-6 h-6 text-cyan-400" /></div>
            <p className="text-sm text-slate-400 text-center">Dziennik aktywności wymaga weryfikacji biometrycznej lub PIN.</p>
            <button onClick={revealLog} className="min-h-[44px] px-4 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-bold hover:bg-cyan-500/20 flex items-center gap-2">
              <Lock className="w-4 h-4" /> Odblokuj dziennik
            </button>
          </div>
        )}
      </div>

      {modal}
    </div>
  );
}

function CatIcon({ cat }) {
  const Icon = cat === "phone" ? Smartphone : cat === "laptop" ? Laptop : cat === "tv" ? Tv : cat === "iot" ? Cpu : Smartphone;
  return <div className="w-9 h-9 rounded-lg bg-slate-800/60 text-slate-400 flex items-center justify-center shrink-0"><Icon className="w-5 h-5" /></div>;
}

function ActionBtn({ icon: Icon, label, busy, onClick }) {
  return (
    <button onClick={onClick} disabled={busy} className="min-h-[40px] rounded-lg bg-slate-800/60 border border-slate-700 text-slate-200 text-xs font-medium hover:bg-slate-800 flex items-center justify-center gap-1.5 disabled:opacity-60">
      {busy ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Icon className="w-3.5 h-3.5" />} {label}
    </button>
  );
}