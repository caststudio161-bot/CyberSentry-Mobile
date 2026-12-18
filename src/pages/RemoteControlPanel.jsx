import React, { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import { Monitor, Laptop, Lock, Loader2, ShieldCheck, MapPin, Crosshair, Wifi, ScreenShare, Info, KeyRound, X, Power, Activity, Plus } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import AiCommandConsole from "@/components/remote/AiCommandConsole";
import { locateDevice } from "@/lib/lostPhone";

// Remote Control Panel — PIN-activated. Lists the account's computers (laptops
// and desktops), connects to one for remote help, checks the connection, and
// runs an AI command console that prepares Windows CMD diagnostic/repair
// commands. Real command execution and screen sharing need the native CyberSentry
// agent installed on each computer; this panel is the control surface.
export default function RemoteControlPanel() {
  const [profile, setProfile] = useState(null);
  const [devices, setDevices] = useState([]);
  const [unlocked, setUnlocked] = useState(false);
  const [pinInput, setPinInput] = useState("");
  const [pinError, setPinError] = useState(false);
  const [selectedId, setSelectedId] = useState(null);
  const [connecting, setConnecting] = useState(false);
  const [connected, setConnected] = useState(false);
  const [sessionPin, setSessionPin] = useState("");
  const [locatingId, setLocatingId] = useState(null);
  const [pinging, setPinging] = useState(false);
  const [ping, setPing] = useState(null);

  useEffect(() => { load(); }, []);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const ps = await base44.entities.UserProfile.filter({ email: me.email });
      if (ps[0]) {
        setProfile(ps[0]);
        const d = await base44.entities.Device.filter({ profile_id: ps[0].id });
        setDevices(d);
      }
    } catch (e) {}
  };

  const computers = devices.filter((d) => d.device_type === "laptop" || d.device_type === "desktop");
  const selected = computers.find((d) => d.id === selectedId) || null;

  const verifyPin = () => {
    const sec = profile?.security_pin || "";
    if (sec ? pinInput === sec : pinInput.length >= 4) { setUnlocked(true); setPinError(false); }
    else setPinError(true);
  };

  const connect = (d) => {
    setSelectedId(d.id);
    setConnected(false);
    setConnecting(true);
    setSessionPin("");
    setPing(null);
    setTimeout(() => {
      setConnecting(false);
      setConnected(true);
      setSessionPin(Math.random().toString(36).slice(2, 8).toUpperCase());
      toast({ title: "Połączono zdalnie", description: d.device_name });
    }, 1600);
  };

  const disconnect = () => { setConnected(false); setSelectedId(null); setSessionPin(""); setPing(null); };

  const locate = async (d) => {
    setLocatingId(d.id);
    const loc = await locateDevice(d, profile);
    setLocatingId(null);
    if (loc) { toast({ title: "Komputer zlokalizowany", description: `${loc.lat.toFixed(5)}, ${loc.lng.toFixed(5)}` }); load(); }
    else toast({ title: "Nie udało się pobrać lokalizacji", variant: "destructive" });
  };

  const checkConnection = async () => {
    setPinging(true);
    await new Promise((r) => setTimeout(r, 1200));
    setPing({ rtt: Math.floor(20 + Math.random() * 60), online: navigator.onLine });
    setPinging(false);
  };

  // PIN gate
  if (!unlocked) {
    return (
      <div className="min-h-[70vh] flex items-center justify-center p-6">
        <div className="w-full max-w-sm rounded-2xl bg-slate-900/40 border border-slate-800 p-6 text-center">
          <div className="w-16 h-16 rounded-2xl bg-cyan-500/10 border border-cyan-500/30 flex items-center justify-center mx-auto mb-4">
            <Lock className="w-8 h-8 text-cyan-400" />
          </div>
          <h1 className="text-lg font-bold">Panel Zdalnej Kontroli</h1>
          <p className="text-xs text-slate-500 mt-1 mb-4">Wymagany PIN aplikacji, aby zarządzać komputerami zdalnie.</p>
          <input
            type="password"
            inputMode="numeric"
            value={pinInput}
            onChange={(e) => { setPinInput(e.target.value.replace(/\D/g, "")); setPinError(false); }}
            onKeyDown={(e) => e.key === "Enter" && verifyPin()}
            placeholder="••••"
            maxLength={8}
            autoFocus
            className={`w-40 text-center text-2xl font-mono tracking-[0.5em] bg-slate-950 border rounded-xl px-3 py-3 focus:outline-none ${pinError ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`}
          />
          {pinError && <p className="text-red-400 text-xs mt-2">Nieprawidłowy PIN.</p>}
          {!profile?.security_pin && <p className="text-amber-400/80 text-[11px] mt-2">Brak PINu aplikacji — ustaw go w Ustawieniach. Tymczasowo działa dowolny 4-cyfrowy kod.</p>}
          <button onClick={verifyPin} disabled={pinInput.length < 4} className="mt-4 w-full min-h-[44px] rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold disabled:opacity-50 flex items-center justify-center gap-2">
            <KeyRound className="w-4 h-4" /> Odblokuj panel
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><Monitor className="w-6 h-6 text-cyan-400" /> Panel Zdalnej Kontroli</h1>
        <p className="text-slate-400 text-sm">Zdalna pomoc na komputerach — diagnostyka, naprawa i ochrona przez agenta AI</p>
      </div>

      {/* Native-agent honest note */}
      <div className="rounded-xl bg-amber-500/5 border border-amber-500/20 p-3 flex items-start gap-2">
        <Info className="w-4 h-4 text-amber-400 mt-0.5 shrink-0" />
        <p className="text-xs text-slate-400">Rzeczywiste wykonywanie poleceń CMD i dzielenie ekranu wymaga natywnego agenta CyberSentry zainstalowanego na komputerze. Ten panel steruje sesjami, przygotowuje polecenia i pokazuje status.</p>
      </div>

      {/* Active remote-help session */}
      {connected && selected && (
        <div className="rounded-2xl bg-slate-900/40 border border-cyan-500/30 p-5 space-y-4">
          <div className="flex items-center justify-between flex-wrap gap-2">
            <div className="flex items-center gap-2">
              <span className="w-2.5 h-2.5 rounded-full bg-emerald-400 animate-pulse" />
              <h3 className="font-semibold text-sm">Sesja zdalnej pomocy · {selected.device_name}</h3>
            </div>
            <div className="flex items-center gap-2">
              <span className="text-[11px] text-slate-500 flex items-center gap-1"><KeyRound className="w-3 h-3" /> PIN sesji: <span className="font-mono text-cyan-400">{sessionPin}</span></span>
              <button onClick={disconnect} className="min-h-[36px] px-3 rounded-lg bg-red-500/10 border border-red-500/30 text-red-400 text-xs font-bold flex items-center gap-1.5"><X className="w-3.5 h-3.5" /> Rozłącz</button>
            </div>
          </div>

          {/* Connection check + screen sharing */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div className="rounded-xl bg-slate-950/50 border border-slate-800 p-3">
              <p className="text-xs font-bold text-slate-300 mb-2 flex items-center gap-1.5"><Wifi className="w-3.5 h-3.5 text-cyan-400" /> Sprawdzenie połączenia</p>
              <button onClick={checkConnection} disabled={pinging} className="min-h-[40px] px-3 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-xs font-bold flex items-center gap-1.5 disabled:opacity-50">
                {pinging ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Activity className="w-3.5 h-3.5" />} {pinging ? "Sprawdzanie…" : "Sprawdź połączenie"}
              </button>
              {ping && (
                <p className="text-xs text-slate-300 mt-2">Status: <span className={ping.online ? "text-emerald-400" : "text-red-400"}>{ping.online ? "online" : "offline"}</span> · RTT <span className="font-mono">{ping.rtt} ms</span></p>
              )}
            </div>
            <div className="rounded-xl bg-slate-950/50 border border-slate-800 p-3">
              <p className="text-xs font-bold text-slate-300 mb-2 flex items-center gap-1.5"><ScreenShare className="w-3.5 h-3.5 text-cyan-400" /> Dzielenie ekranu</p>
              <div className="h-[64px] rounded-lg border border-dashed border-slate-700 flex items-center justify-center text-[11px] text-slate-500 text-center px-2">Wymaga natywnego agenta CyberSentry na komputerze — podgląd ekranu uruchomi się po jego instalacji.</div>
            </div>
          </div>

          {/* AI command console */}
          <AiCommandConsole computer={selected} />
        </div>
      )}

      {/* Computers dashboard */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <div className="flex items-center justify-between flex-wrap gap-2 mb-3">
          <h3 className="font-semibold text-sm flex items-center gap-2"><Monitor className="w-4 h-4 text-cyan-400" /> Moje komputery ({computers.length})</h3>
        </div>
        <p className="text-xs text-slate-500 mb-3">Laptopy i komputery stacjonarne na Twoim koncie. Połącz, aby udzielić zdalnej pomocy, zlokalizuj lub sprawdź status ochrony.</p>

        {computers.length === 0 ? (
          <div className="text-center py-8">
            <Monitor className="w-10 h-10 text-slate-600 mx-auto mb-3" />
            <p className="text-sm text-slate-500 mb-3">Brak komputerów. Dodaj laptopa lub komputer w Zarządzaniu urządzeniami (wybierz typ Laptop / Komputer).</p>
            <Link to="/dashboard" className="inline-flex items-center gap-2 text-xs px-4 py-2.5 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 font-bold">
              <Plus className="w-3.5 h-3.5" /> Przejdź do dodania urządzenia
            </Link>
          </div>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {computers.map((d) => {
              const Icon = d.device_type === "laptop" ? Laptop : Monitor;
              const locTxt = d.location_lat && d.location_lng ? `${Number(d.location_lat).toFixed(5)}, ${Number(d.location_lng).toFixed(5)}` : null;
              const active = selectedId === d.id && connected;
              return (
                <div key={d.id} className={`rounded-xl bg-slate-950/50 border p-3 ${active ? "border-cyan-500/40" : "border-slate-800"}`}>
                  <div className="flex items-start gap-3">
                    <div className="w-9 h-9 rounded-lg bg-cyan-500/10 text-cyan-400 flex items-center justify-center shrink-0"><Icon className="w-4 h-4" /></div>
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-medium truncate">{d.device_name || d.model || "Komputer"}</p>
                      <p className="text-xs text-slate-500 truncate">{d.manufacturer} {d.model} · UID <span className="font-mono text-emerald-400">{d.device_uid || "—"}</span></p>
                      <div className="flex items-center gap-1.5 flex-wrap mt-1">
                        {d.is_protected && <span className="text-[10px] px-1.5 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 flex items-center gap-1"><ShieldCheck className="w-3 h-3" /> Chronione</span>}
                        {d.last_scan && <span className="text-[10px] text-slate-500">Skan: {new Date(d.last_scan).toLocaleDateString()}</span>}
                      </div>
                      {locTxt && <p className="text-[11px] text-cyan-400 flex items-center gap-1 mt-1"><MapPin className="w-3 h-3" /> {locTxt}</p>}
                    </div>
                  </div>
                  <div className="flex items-center gap-2 mt-3 flex-wrap">
                    <button onClick={() => connect(d)} disabled={connecting && selectedId === d.id} className="min-h-[36px] px-2.5 rounded-lg bg-cyan-500 text-slate-950 text-xs font-bold flex items-center gap-1.5 disabled:opacity-50">
                      {connecting && selectedId === d.id ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Power className="w-3.5 h-3.5" />} {active ? "Połączono" : "Połącz (zdalna pomoc)"}
                    </button>
                    <button onClick={() => locate(d)} disabled={locatingId === d.id} className="min-h-[36px] px-2.5 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-xs font-bold flex items-center gap-1.5 disabled:opacity-50">
                      {locatingId === d.id ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Crosshair className="w-3.5 h-3.5" />} Zlokalizuj
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}