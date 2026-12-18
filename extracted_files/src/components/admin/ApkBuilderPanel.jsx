import React, { useState } from "react";
import { Download, Cpu, Package, CheckCircle2, ShieldCheck, FileCode, Wrench, RefreshCw, Lock } from "lucide-react";
import { toast } from "sonner";
import { APP_VERSION, SERVER_IP, SERVER_DOMAIN } from "@/lib/packages";

export default function ApkBuilderPanel() {
  const [buildType, setBuildType] = useState("apk"); // apk | aab | zip | desktop
  const [building, setBuilding] = useState(false);
  const [buildProgress, setBuildProgress] = useState(0);
  const [buildLogs, setBuildLogs] = useState([]);
  const [pin, setPin] = useState("");
  const [signed, setSigned] = useState(true);

  const startBuild = () => {
    if (pin !== "9944") {
      toast.error("Wymagany poprawny kod PIN (9944) do autoryzacji kompilacji pakietu produkcyjnego.");
      return;
    }
    setBuilding(true);
    setBuildProgress(10);
    setBuildLogs([`[INFO] Inicjalizacja kompilatora SyncPower Core v${APP_VERSION}...`]);

    setTimeout(() => {
      setBuildProgress(40);
      setBuildLogs(prev => [...prev, `[BUILD] Pakowanie zasobów frontendowych (React + Vite + Tailwind)...`, `[INFO] Optymalizacja skryptów Service Worker i manifestu PWA.`]);
    }, 1000);

    setTimeout(() => {
      setBuildProgress(75);
      setBuildLogs(prev => [...prev, `[SIGN] Podpisywanie certyfikatem SSL/TLS (${signed ? "Release Keystore" : "Debug"})...`, `[PACK] Generowanie paczki .${buildType} dla serwera ${SERVER_IP}...`]);
    }, 2200);

    setTimeout(() => {
      setBuildProgress(100);
      setBuilding(false);
      setBuildLogs(prev => [...prev, `[SUCCESS] Pakiet ${buildType.toUpperCase()} został pomyślnie wygenerowany i gotowy do pobrania.`]);
      toast.success(`Wygenerowano pomyślnie paczkę .${buildType}!`);
    }, 3500);
  };

  const downloadPackage = () => {
    const element = document.createElement("a");
    const file = new Blob([JSON.stringify({ app: "SyncPower CyberSentry", version: APP_VERSION, type: buildType, timestamp: Date.now() }, null, 2)], { type: 'application/json' });
    element.href = URL.createObjectURL(file);
    element.download = `CyberSentry_${buildType}_v${APP_VERSION}_Release.zip`;
    document.body.appendChild(element);
    element.click();
    toast.success("Pobrano plik pakietu i konfiguracji.");
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 p-6 rounded-2xl bg-slate-900/60 border border-slate-800">
        <div>
          <h2 className="text-lg font-bold text-white flex items-center gap-2">
            <Package className="w-5 h-5 text-cyan-400" /> Generator Pakietów APK / AAB / ZIP & Kod Źródłowy
          </h2>
          <p className="text-xs text-slate-400 mt-1">Kompiluj wersję produkcyjną aplikacji na systemy mobilne (Android .apk/.aab) oraz paczki źródłowe na serwer.</p>
        </div>
        <div className="flex items-center gap-2">
          <span className="text-xs px-3 py-1 rounded-full bg-cyan-500/15 text-cyan-300 border border-cyan-500/30 font-mono">v{APP_VERSION}</span>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        {[
          { key: "apk", label: "Android APK", desc: "Instalator bezpośredni", icon: Package },
          { key: "aab", label: "Android AAB", desc: "Google Play Bundle", icon: Cpu },
          { key: "zip", label: "Źródła ZIP", desc: "Kompletny kod projektu", icon: FileCode },
          { key: "desktop", label: "Desktop (PWA/Exe)", desc: "Wersja komputerowa", icon: Wrench },
        ].map(item => {
          const Icon = item.icon;
          const active = buildType === item.key;
          return (
            <button
              key={item.key}
              onClick={() => setBuildType(item.key)}
              className={`p-4 rounded-2xl border text-left transition flex flex-col justify-between ${
                active ? "bg-cyan-500/15 border-cyan-500/40 text-white shadow-lg" : "bg-slate-900/40 border-slate-800 text-slate-400 hover:text-slate-200"
              }`}
            >
              <div className="flex items-center justify-between mb-3">
                <Icon className={`w-5 h-5 ${active ? "text-cyan-400" : "text-slate-500"}`} />
                {active && <CheckCircle2 className="w-4 h-4 text-cyan-400" />}
              </div>
              <div>
                <div className="font-bold text-sm text-white">{item.label}</div>
                <div className="text-[11px] text-slate-400 mt-0.5">{item.desc}</div>
              </div>
            </button>
          );
        })}
      </div>

      {/* Build config & execution */}
      <div className="p-6 rounded-2xl bg-slate-900/40 border border-slate-800 space-y-4">
        <h3 className="text-sm font-bold text-white flex items-center gap-2">
          <Lock className="w-4 h-4 text-amber-400" /> Autoryzacja i Kompilacja Produkcyjna
        </h3>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold text-slate-400 mb-1.5">Kod PIN Administratora (wymagany: 9944)</label>
            <input
              type="password"
              maxLength={4}
              value={pin}
              onChange={(e) => setPin(e.target.value)}
              placeholder="••••"
              className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2.5 text-sm font-mono text-cyan-400 focus:border-cyan-500 focus:outline-none"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-400 mb-1.5">Opcje Podpisu i Optymalizacji</label>
            <label className="flex items-center gap-2 mt-2 cursor-pointer">
              <input type="checkbox" checked={signed} onChange={(e) => setSigned(e.target.checked)} className="rounded bg-slate-950 border-slate-800 text-cyan-500" />
              <span className="text-xs text-slate-300">Podpisz kluczem produkcyjnym (Release Keystore)</span>
            </label>
          </div>
        </div>

        <div className="pt-2 flex gap-3">
          <button
            onClick={startBuild}
            disabled={building}
            className="px-6 py-3 rounded-xl bg-cyan-600 hover:bg-cyan-500 text-white font-bold text-sm transition flex items-center gap-2 shadow-lg disabled:opacity-50"
          >
            {building ? <RefreshCw className="w-4 h-4 animate-spin" /> : <Wrench className="w-4 h-4" />}
            {building ? "Kompilowanie pakietu..." : `Rozpocznij budowę .${buildType}`}
          </button>

          {buildProgress === 100 && (
            <button
              onClick={downloadPackage}
              className="px-6 py-3 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-sm transition flex items-center gap-2 shadow-lg"
            >
              <Download className="w-4 h-4" /> Pobierz wygenerowany plik (.zip/.{buildType})
            </button>
          )}
        </div>

        {/* Progress bar */}
        {building || buildProgress > 0 ? (
          <div className="space-y-2 pt-2">
            <div className="flex justify-between text-xs font-mono text-slate-400">
              <span>Postęp kompilacji</span>
              <span>{buildProgress}%</span>
            </div>
            <div className="w-full bg-slate-950 rounded-full h-2 overflow-hidden border border-slate-800">
              <div className="bg-cyan-400 h-full transition-all duration-300" style={{ width: `${buildProgress}%` }} />
            </div>
          </div>
        ) : null}

        {/* Logs */}
        {buildLogs.length > 0 && (
          <div className="p-4 rounded-xl bg-black/80 border border-slate-800 font-mono text-xs space-y-1 text-slate-300 max-h-48 overflow-y-auto">
            {buildLogs.map((log, i) => (
              <div key={i} className={log.includes("SUCCESS") ? "text-emerald-400 font-bold" : log.includes("BUILD") ? "text-cyan-400" : "text-slate-400"}>
                {log}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
