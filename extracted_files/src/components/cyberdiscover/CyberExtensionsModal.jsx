import React, { useState, useEffect } from "react";
import {
  Puzzle,
  X,
  ShieldAlert,
  Film,
  ShoppingCart,
  EyeOff,
  Moon,
  Wifi,
  Download,
  Languages,
  Star,
  Plus,
  Trash2,
  Sparkles,
  ToggleLeft,
  ToggleRight
} from "lucide-react";
import { toast } from "sonner";
import {
  AVAILABLE_EXTENSIONS,
  getInstalledExtensions,
  installExtension,
  uninstallExtension,
  toggleExtensionState
} from "@/lib/cyberExtensions";

const ICON_MAP = {
  ShieldAlert,
  Film,
  ShoppingCart,
  EyeOff,
  Moon,
  Wifi,
  Download,
  Languages,
};

export default function CyberExtensionsModal({ open, onClose }) {
  const [installed, setInstalled] = useState(() => getInstalledExtensions());
  const [category, setCategory] = useState("all");

  useEffect(() => {
    const handler = (e) => {
      setInstalled(e.detail || getInstalledExtensions());
    };
    window.addEventListener("cyber_extensions_changed", handler);
    return () => window.removeEventListener("cyber_extensions_changed", handler);
  }, []);

  if (!open) return null;

  const categories = [
    { key: "all", label: "Wszystkie" },
    { key: "security", label: "Bezpieczeństwo" },
    { key: "video", label: "Wideo" },
    { key: "shopping", label: "Zakupy" },
    { key: "privacy", label: "Prywatność" },
    { key: "tools", label: "Narzędzia" },
  ];

  const handleInstall = (ext) => {
    const next = installExtension(ext.id);
    setInstalled(next);
    toast.success(`Zainstalowano rozszerzenie: ${ext.name}`);
  };

  const handleUninstall = (ext) => {
    const next = uninstallExtension(ext.id);
    setInstalled(next);
    toast.info(`Odinstalowano rozszerzenie: ${ext.name}`);
  };

  const handleToggle = (ext) => {
    const next = toggleExtensionState(ext.id);
    setInstalled(next);
    const curr = next.find((e) => e.id === ext.id);
    toast.info(
      curr?.enabled
        ? `Włączono rozszerzenie: ${ext.name}`
        : `Wyłączono rozszerzenie: ${ext.name}`
    );
  };

  const filtered = AVAILABLE_EXTENSIONS.filter(
    (e) => category === "all" || e.category === category
  );

  const activeCount = installed.filter((e) => e.enabled).length;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-6 bg-black/80 backdrop-blur-md animate-in fade-in">
      <div className="relative w-full max-w-3xl max-h-[90vh] flex flex-col rounded-3xl bg-[#090e1a] border border-cyan-500/30 shadow-2xl text-slate-100 overflow-hidden">
        {/* Header */}
        <div className="px-5 py-4 border-b border-white/10 flex items-center justify-between bg-[#0e1628]">
          <div className="flex items-center gap-3">
            <div className="p-2.5 rounded-2xl bg-cyan-500/20 border border-cyan-500/40 text-cyan-300">
              <Puzzle className="w-6 h-6" />
            </div>
            <div>
              <h3 className="font-extrabold text-base sm:text-lg text-white flex items-center gap-2">
                CyberDiscovery Web Extensions
                <span className="text-[11px] font-mono px-2.5 py-0.5 rounded-full bg-cyan-500/20 text-cyan-300 border border-cyan-500/30">
                  {activeCount} aktywnych
                </span>
              </h3>
              <p className="text-xs text-slate-400">
                Pakiet oficjalnych rozszerzeń zwiększających możliwości przeglądarki
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-2 rounded-xl text-slate-400 hover:text-white hover:bg-white/10 transition"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Category bar */}
        <div className="flex items-center gap-1.5 px-5 py-2.5 bg-[#0b1220] border-b border-white/10 overflow-x-auto no-scrollbar">
          {categories.map((c) => (
            <button
              key={c.key}
              onClick={() => setCategory(c.key)}
              className={`px-3 py-1.5 rounded-xl text-xs font-semibold whitespace-nowrap transition ${
                category === c.key
                  ? "bg-cyan-500 text-slate-950 font-bold"
                  : "bg-white/5 text-slate-300 hover:bg-white/10"
              }`}
            >
              {c.label}
            </button>
          ))}
        </div>

        {/* List of Extensions */}
        <div className="flex-1 overflow-y-auto p-4 sm:p-5 space-y-3.5">
          {filtered.map((ext) => {
            const isInst = installed.some((e) => e.id === ext.id);
            const isEn = installed.find((e) => e.id === ext.id)?.enabled;
            const IconComponent = ICON_MAP[ext.icon] || Puzzle;

            return (
              <div
                key={ext.id}
                className="p-4 rounded-2xl bg-white/5 border border-white/10 hover:border-cyan-400/30 transition-all flex flex-col sm:flex-row gap-4 justify-between items-start"
              >
                <div className="flex items-start gap-3.5 min-w-0">
                  <div
                    className={`p-3 rounded-2xl border shrink-0 ${
                      ext.color === "emerald"
                        ? "bg-emerald-500/15 border-emerald-500/30 text-emerald-400"
                        : ext.color === "red"
                        ? "bg-red-500/15 border-red-500/30 text-red-400"
                        : ext.color === "amber"
                        ? "bg-amber-500/15 border-amber-500/30 text-amber-400"
                        : ext.color === "cyan"
                        ? "bg-cyan-500/15 border-cyan-500/30 text-cyan-400"
                        : ext.color === "violet"
                        ? "bg-violet-500/15 border-violet-500/30 text-violet-400"
                        : "bg-blue-500/15 border-blue-500/30 text-blue-400"
                    }`}
                  >
                    <IconComponent className="w-6 h-6" />
                  </div>

                  <div className="min-w-0 space-y-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <h4 className="font-bold text-sm text-white">{ext.name}</h4>
                      <span className="text-[10px] text-slate-400 font-mono">
                        v{ext.version}
                      </span>
                      <span className="text-[10px] px-2 py-0.5 rounded-full bg-white/10 text-slate-300">
                        {ext.categoryLabel}
                      </span>
                    </div>

                    <div className="flex items-center gap-2 text-[11px] text-slate-400">
                      <span>{ext.author}</span>
                      <span>•</span>
                      <span className="flex items-center gap-0.5 text-amber-300 font-bold">
                        <Star className="w-3 h-3 fill-amber-300" /> {ext.rating}
                      </span>
                      <span>({ext.reviews} opinii)</span>
                    </div>

                    <p className="text-xs text-slate-300 pt-1 leading-relaxed">
                      {ext.description}
                    </p>

                    <div className="flex flex-wrap gap-1.5 pt-2">
                      {ext.features.map((feat, i) => (
                        <span
                          key={i}
                          className="text-[10px] px-2 py-0.5 rounded-lg bg-black/40 border border-white/10 text-cyan-200/90"
                        >
                          ✓ {feat}
                        </span>
                      ))}
                    </div>
                  </div>
                </div>

                {/* Actions */}
                <div className="flex sm:flex-col items-center sm:items-end justify-between w-full sm:w-auto gap-2 shrink-0 pt-2 sm:pt-0 border-t sm:border-t-0 border-white/10">
                  {isInst ? (
                    <div className="flex items-center gap-2">
                      <button
                        onClick={() => handleToggle(ext)}
                        className={`flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-bold transition ${
                          isEn
                            ? "bg-emerald-500/20 text-emerald-300 border border-emerald-500/40"
                            : "bg-slate-800 text-slate-400 border border-slate-700"
                        }`}
                        title={isEn ? "Kliknij, aby wyłączyć" : "Kliknij, aby włączyć"}
                      >
                        {isEn ? (
                          <>
                            <ToggleRight className="w-4 h-4 text-emerald-400" /> Włączone
                          </>
                        ) : (
                          <>
                            <ToggleLeft className="w-4 h-4" /> Wyłączone
                          </>
                        )}
                      </button>

                      <button
                        onClick={() => handleUninstall(ext)}
                        className="p-1.5 rounded-xl text-slate-400 hover:text-red-400 hover:bg-red-500/10 transition"
                        title="Odinstaluj rozszerzenie"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  ) : (
                    <button
                      onClick={() => handleInstall(ext)}
                      className="px-4 py-2 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 text-xs font-bold flex items-center gap-1.5 transition shadow-lg shadow-cyan-500/20"
                    >
                      <Plus className="w-3.5 h-3.5" /> Dodaj do CyberDiscovery
                    </button>
                  )}
                </div>
              </div>
            );
          })}
        </div>

        {/* Footer */}
        <div className="px-5 py-3 border-t border-white/10 bg-[#0a0f1c] flex items-center justify-between text-xs text-slate-400">
          <span className="flex items-center gap-1 text-cyan-400 font-medium">
            <Sparkles className="w-3.5 h-3.5" />
            Wszystkie rozszerzenia są weryfikowane przez laboratorium SyncPower Security
          </span>
          <button
            onClick={onClose}
            className="px-4 py-1.5 rounded-xl bg-white/10 hover:bg-white/15 text-white font-semibold"
          >
            Zamknij
          </button>
        </div>
      </div>
    </div>
  );
}
