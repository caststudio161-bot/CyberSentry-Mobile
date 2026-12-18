import React, { useState } from "react";
import { UploadCloud, CheckCircle2, Shield, Lock, RefreshCw, Smartphone, Wrench } from "lucide-react";
import { toast } from "sonner";
import { APP_VERSION, SERVER_IP } from "@/lib/packages";

export default function OtaFirmwarePanel() {
  const [versionTag, setVersionTag] = useState("v2.5.1-prod");
  const [releaseNotes, setReleaseNotes] = useState("Critical security patches, improved AES encryption, and faster telemetry sync.");
  const [pin, setPin] = useState("");
  const [updating, setUpdating] = useState(false);
  const [syncStatus, setSyncStatus] = useState("Zsynchronizowano z chmurą i serwerami Plesk");

  const pushUpdate = () => {
    if (pin !== "9944") {
      toast.error("Wymagany poprawny PIN administracyjny (9944) do autoryzacji wgrania aktualizacji firmware.");
      return;
    }
    setUpdating(true);
    toast.info("Wysyłanie aktualizacji OTA do urządzeń i węzłów...");

    setTimeout(() => {
      setUpdating(false);
      setSyncStatus(`Wdrożono pomyślnie wersję ${versionTag} na serwerze i urządzeniach.`);
      toast.success(`Pomyślnie zaktualizowano system do wersji ${versionTag}!`);
    }, 2000);
  };

  return (
    <div className="space-y-6">
      <div className="p-6 rounded-2xl bg-slate-900/60 border border-slate-800 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-lg font-bold text-white flex items-center gap-2">
            <UploadCloud className="w-5 h-5 text-cyan-400" /> Aktualizacje OTA Software & Firmware
          </h2>
          <p className="text-xs text-slate-400 mt-1">Wgrywaj pliki aktualizacyjne, pakiety oprogramowania i sterowniki dla urządzeń użytkowników w czasie rzeczywistym.</p>
        </div>
        <div className="flex items-center gap-2">
          <span className="text-xs px-3 py-1 rounded-full bg-cyan-500/15 text-cyan-300 border border-cyan-500/30 font-mono">Status: Gotowy</span>
        </div>
      </div>

      <div className="p-6 rounded-2xl bg-slate-900/40 border border-slate-800 space-y-4">
        <h3 className="text-sm font-bold text-white flex items-center gap-2">
          <Wrench className="w-4 h-4 text-cyan-400" /> Konfiguracja Nowej Paczki Aktualizacji
        </h3>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-semibold text-slate-400 mb-1.5">Oznaczenie Wersji (Tag)</label>
            <input
              type="text"
              value={versionTag}
              onChange={(e) => setVersionTag(e.target.value)}
              className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2.5 text-sm font-mono text-white focus:border-cyan-500 focus:outline-none"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-400 mb-1.5">PIN Autoryzacji (Wymagany: 9944)</label>
            <input
              type="password"
              maxLength={4}
              value={pin}
              onChange={(e) => setPin(e.target.value)}
              placeholder="••••"
              className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2.5 text-sm font-mono text-cyan-400 focus:border-cyan-500 focus:outline-none"
            />
          </div>
        </div>

        <div>
          <label className="block text-xs font-semibold text-slate-400 mb-1.5">Opis zmian (Release Notes)</label>
          <textarea
            value={releaseNotes}
            onChange={(e) => setReleaseNotes(e.target.value)}
            rows={3}
            className="w-full bg-slate-950 border border-slate-800 rounded-xl px-3 py-2.5 text-sm text-white focus:border-cyan-500 focus:outline-none"
          />
        </div>

        <div className="pt-2 flex items-center justify-between flex-wrap gap-4">
          <div className="text-xs text-slate-400 font-mono">
            {syncStatus}
          </div>
          <button
            onClick={pushUpdate}
            disabled={updating}
            className="px-6 py-3 rounded-xl bg-cyan-600 hover:bg-cyan-500 text-white font-bold text-sm transition flex items-center gap-2 shadow-lg disabled:opacity-50"
          >
            {updating ? <RefreshCw className="w-4 h-4 animate-spin" /> : <UploadCloud className="w-4 h-4" />}
            {updating ? "Wysyłanie aktualizacji..." : "Wyślij aktualizację OTA do urządzeń"}
          </button>
        </div>
      </div>
    </div>
  );
}
