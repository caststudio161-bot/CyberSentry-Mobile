import React, { useState, useEffect } from "react";
import { Sliders, Shield, ShieldAlert, ShieldCheck } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { audioSynth } from "@/lib/audioSynth";
import { useLanguage } from "@/lib/LanguageContext";

export default function PermissionsRadarChart() {
  const { t, lang } = useLanguage();
  const [interferenceLevel, setInterferenceLevel] = useState(() => {
    return localStorage.getItem("syncpower_system_interference_level") || "balanced";
  });

  const PERMISSION_METRICS = [
    { key: "camera", label: t("cameraPerm"), current: 85, desc: t("cameraPermDesc") },
    { key: "microphone", label: t("micPerm"), current: 70, desc: t("micPermDesc") },
    { key: "location", label: t("locationPerm"), current: 95, desc: t("locationPermDesc") },
    { key: "storage", label: t("storagePerm"), current: 60, desc: t("storagePermDesc") },
    { key: "admin", label: t("adminPerm"), current: 90, desc: t("adminPermDesc") },
    { key: "network", label: t("networkPerm"), current: 85, desc: t("networkPermDesc") },
  ];

  const [metrics, setMetrics] = useState(PERMISSION_METRICS);

  useEffect(() => {
    let multiplier = 1.0;
    if (interferenceLevel === "minimal") multiplier = 0.45;
    else if (interferenceLevel === "balanced") multiplier = 0.8;
    else if (interferenceLevel === "deep") multiplier = 1.0;

    setMetrics(
      PERMISSION_METRICS.map((m) => ({
        ...m,
        score: Math.round(m.current * multiplier)
      }))
    );
  }, [interferenceLevel, lang]);

  const handleSelectLevel = (level) => {
    setInterferenceLevel(level);
    localStorage.setItem("syncpower_system_interference_level", level);
    audioSynth.playTone(level === "deep" ? 950 : level === "balanced" ? 750 : 550, "sine", 0.15);
    toast({
      title: t("interferenceLevelChangedToast"),
      description: `${t("profileSetLabel")} ${
        level === "minimal"
          ? t("minimalInterferenceToast")
          : level === "balanced"
          ? t("balancedProtectionToast")
          : t("deepShieldToast")
      }`
    });
  };

  const avgScore = Math.round(
    metrics.reduce((acc, m) => acc + (m.score || m.current), 0) / metrics.length
  );

  return (
    <div className="p-5 rounded-3xl bg-slate-900/60 border border-slate-800 space-y-5">
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 pb-3 border-b border-white/10">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-2xl bg-cyan-500/10 border border-cyan-500/30 flex items-center justify-center text-cyan-400">
            <Sliders className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-white text-sm flex items-center gap-2">
              <span>{t("permissionsRadarHeader")}</span>
              <span className="px-2 py-0.5 rounded text-[10px] font-mono bg-cyan-500/20 text-cyan-300 border border-cyan-500/30">
                AUDIT
              </span>
            </h3>
            <p className="text-xs text-slate-400">
              {t("permissionsRadarSub")}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-slate-950 border border-slate-800 text-xs font-mono">
          <span className="text-slate-400">{t("interferenceLevelLabel")}</span>
          <span className="text-cyan-400 font-bold">{avgScore}%</span>
        </div>
      </div>

      {/* Interference Level Selector */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
        <button
          onClick={() => handleSelectLevel("minimal")}
          className={`p-3 rounded-2xl border text-left transition flex flex-col justify-between ${
            interferenceLevel === "minimal"
              ? "bg-emerald-500/15 border-emerald-500/50 shadow-md shadow-emerald-500/20"
              : "bg-slate-950/70 border-slate-800 hover:border-slate-700"
          }`}
        >
          <div className="flex items-center justify-between mb-1.5">
            <span className="font-bold text-xs text-white">{t("minimalInterferenceTitle")}</span>
            <Shield className="w-4 h-4 text-emerald-400" />
          </div>
          <p className="text-[11px] text-slate-400">
            {t("minimalInterferenceDesc")}
          </p>
        </button>

        <button
          onClick={() => handleSelectLevel("balanced")}
          className={`p-3 rounded-2xl border text-left transition flex flex-col justify-between ${
            interferenceLevel === "balanced"
              ? "bg-cyan-500/15 border-cyan-500/50 shadow-md shadow-cyan-500/20"
              : "bg-slate-950/70 border-slate-800 hover:border-slate-700"
          }`}
        >
          <div className="flex items-center justify-between mb-1.5">
            <span className="font-bold text-xs text-white">{t("balancedProtectionTitle")}</span>
            <ShieldCheck className="w-4 h-4 text-cyan-400" />
          </div>
          <p className="text-[11px] text-slate-400">
            {t("balancedProtectionDesc")}
          </p>
        </button>

        <button
          onClick={() => handleSelectLevel("deep")}
          className={`p-3 rounded-2xl border text-left transition flex flex-col justify-between ${
            interferenceLevel === "deep"
              ? "bg-indigo-500/15 border-indigo-500/50 shadow-md shadow-indigo-500/20"
              : "bg-slate-950/70 border-slate-800 hover:border-slate-700"
          }`}
        >
          <div className="flex items-center justify-between mb-1.5">
            <span className="font-bold text-xs text-white">{t("deepShieldTitle")}</span>
            <ShieldAlert className="w-4 h-4 text-indigo-400" />
          </div>
          <p className="text-[11px] text-slate-400">
            {t("deepShieldDesc")}
          </p>
        </button>
      </div>

      {/* Permissions Visual Bar Chart Matrix */}
      <div className="p-4 rounded-2xl bg-slate-950/80 border border-slate-800 space-y-3.5">
        <h4 className="text-xs font-bold text-slate-300 uppercase tracking-wider font-mono">
          {t("permissionsRadarTitle")}
        </h4>

        <div className="space-y-3">
          {metrics.map((m) => {
            const val = m.score || m.current;
            return (
              <div key={m.key} className="space-y-1">
                <div className="flex items-center justify-between text-xs font-mono">
                  <span className="text-slate-300 font-bold">{m.label}</span>
                  <span className="text-cyan-400 font-bold">{val}%</span>
                </div>
                {/* Visual Bar */}
                <div className="w-full h-2.5 rounded-full bg-slate-900 border border-slate-800 overflow-hidden relative">
                  <div
                    className="h-full bg-gradient-to-r from-cyan-500 to-indigo-500 rounded-full transition-all duration-500 shadow-sm shadow-cyan-500/50"
                    style={{ width: `${val}%` }}
                  />
                </div>
                <p className="text-[10px] text-slate-500">{m.desc}</p>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
