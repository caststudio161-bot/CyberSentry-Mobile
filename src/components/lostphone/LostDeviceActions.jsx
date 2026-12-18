import React from "react";
import { MapPin, Volume2, Lock, Trash2, Camera, Crown } from "lucide-react";
import { Link } from "react-router-dom";

// Action grid for a lost device. Locate / ring / lock are available on every
// tier; remote wipe and the one-time camera/mic capture are gated to
// ultimate+ by the package capabilities.
export default function LostDeviceActions({ caps, busy, onLocate, onRing, onLock, onWipe, onCapture }) {
  const Btn = ({ icon: Icon, label, sub, onClick, disabled, tone, gated }) => (
    <button onClick={onClick} disabled={disabled || gated}
      className={`text-left p-3 rounded-xl border transition-all disabled:opacity-40 ${tone === "danger" ? "border-red-500/30 hover:bg-red-500/10 text-red-400" : "border-slate-800 hover:border-cyan-500/30 text-slate-200"}`}>
      <div className="flex items-center gap-2 mb-1">
        <Icon className="w-5 h-5" />
        <span className="text-sm font-medium">{label}</span>
        {gated && <Crown className="w-3.5 h-3.5 text-amber-400 ml-auto" />}
      </div>
      <p className="text-xs text-slate-500">{sub}</p>
    </button>
  );

  return (
    <div className="grid grid-cols-2 gap-3">
      <Btn icon={MapPin} label="Zlokalizuj live" sub="Pobierz bieżące współrzędne GPS" onClick={onLocate} disabled={busy} />
      <Btn icon={Volume2} label="Zadzwoń" sub="Głośny sygnał w aplikacji" onClick={onRing} disabled={busy} />
      <Btn icon={Lock} label="Zablokuj" sub="Zdalna blokada urządzenia" onClick={onLock} disabled={busy} />
      <Btn icon={Trash2} label="Wyczyść" sub="Wipe danych aplikacji + blokada" onClick={onWipe} disabled={busy} tone="danger" gated={!caps.remoteWipe} />
      <button onClick={onCapture} disabled={busy || !caps.remoteCamera}
        className={`col-span-2 text-left p-3 rounded-xl border transition-all disabled:opacity-40 ${caps.remoteCamera ? "border-cyan-500/30 hover:bg-cyan-500/10 text-cyan-300" : "border-slate-800 text-slate-400"}`}>
        <div className="flex items-center gap-2 mb-1">
          <Camera className="w-5 h-5" />
          <span className="text-sm font-medium">Zrób zrzut (aparat + mikrofon)</span>
          {!caps.remoteCamera && <Crown className="w-3.5 h-3.5 text-amber-400 ml-auto" />}
        </div>
        <p className="text-xs text-slate-500">Jednorazowe zdjęcie + 3s audio. Wymaga zgody i otwartej aplikacji.</p>
      </button>
      {!caps.remoteWipe && (
        <p className="col-span-2 text-xs text-slate-500 flex items-center gap-1.5">
          <Crown className="w-3.5 h-3.5 text-amber-400" /> Wipe i monitoring aparatu/mikrofonu są w pakiecie Ultimate+.
          <Link to="/pricing" className="text-cyan-400 underline">Ulepsz</Link>
        </p>
      )}
    </div>
  );
}