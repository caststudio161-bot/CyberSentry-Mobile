import React, { useState, useEffect } from "react";
import { Cpu, Smartphone, CheckCircle2, Phone, MessageSquare, Image as ImageIcon, Wifi, RefreshCw } from "lucide-react";
import { getOrGenerateDeviceVirtualImei, getOrGenerateDeviceEid } from "@/lib/syncpowerMobile";
import { toast } from "@/components/ui/use-toast";
import { audioSynth } from "@/lib/audioSynth";
import { useLanguage } from "@/lib/LanguageContext";

export default function VirtualEsimSlotCard({ activeNumber }) {
  const { t, lang } = useLanguage();
  const [imei, setImei] = useState("");
  const [eid, setEid] = useState("");

  useEffect(() => {
    setImei(getOrGenerateDeviceVirtualImei());
    setEid(getOrGenerateDeviceEid());
  }, []);

  const handleRegenerateSlot = () => {
    localStorage.removeItem("syncpower_virtual_imei_v2");
    localStorage.removeItem("syncpower_virtual_eid_v2");
    const newImei = getOrGenerateDeviceVirtualImei();
    const newEid = getOrGenerateDeviceEid();
    setImei(newImei);
    setEid(newEid);
    audioSynth.playTone(880, "sine", 0.15);
    toast({
      title: t("slotRefreshedToast"),
      description: lang === "pl"
        ? `Nowy unikalny IMEI: ${newImei} przypisany do tej instalacji.`
        : lang === "es"
        ? `Nuevo IMEI único: ${newImei} asignado a esta instalación.`
        : `New unique IMEI: ${newImei} assigned to this installation.`
    });
  };

  return (
    <div className="p-5 rounded-3xl bg-slate-900/60 border border-slate-800 space-y-4">
      {/* Title Bar */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 pb-3 border-b border-white/10">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-2xl bg-cyan-500/10 border border-cyan-500/30 flex items-center justify-center text-cyan-400">
            <Cpu className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-white text-sm flex items-center gap-2">
              <span>{t("virtualEsimContainer")}</span>
              <span className="px-2 py-0.5 rounded text-[10px] font-mono bg-cyan-500/20 text-cyan-300 border border-cyan-500/30">
                ACTIVE
              </span>
            </h3>
            <p className="text-xs text-slate-400">
              {t("vEsimSlotFullDesc")}
            </p>
          </div>
        </div>
        <button
          onClick={handleRegenerateSlot}
          className="px-3 py-1.5 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 text-slate-300 text-xs font-medium flex items-center gap-1.5 transition"
          title={t("newSlotImeiBtn")}
        >
          <RefreshCw className="w-3.5 h-3.5 text-cyan-400" />
          <span>{t("newSlotImeiBtn")}</span>
        </button>
      </div>

      {/* Virtual Device Specs Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs font-mono">
        <div className="p-3 rounded-2xl bg-slate-950/80 border border-slate-800 space-y-1">
          <span className="text-[10px] text-slate-500 uppercase tracking-wider block">{t("virtualImeiLabel")}</span>
          <p className="text-sm font-bold text-cyan-300 truncate">{imei || "..."}</p>
          <span className="text-[10px] text-emerald-400 flex items-center gap-1">
            <CheckCircle2 className="w-3 h-3" /> {t("gsmaCompliant")}
          </span>
        </div>
        <div className="p-3 rounded-2xl bg-slate-950/80 border border-slate-800 space-y-1">
          <span className="text-[10px] text-slate-500 uppercase tracking-wider block">{t("slotEidId")}</span>
          <p className="text-xs font-bold text-slate-200 truncate">{eid || "..."}</p>
          <span className="text-[10px] text-slate-400">eUICC v3.2 Emulation</span>
        </div>
        <div className="p-3 rounded-2xl bg-slate-950/80 border border-slate-800 space-y-1">
          <span className="text-[10px] text-slate-500 uppercase tracking-wider block">{t("mobileServicesSupported")}</span>
          <div className="flex items-center gap-2 text-white font-bold text-xs pt-0.5">
            <span className="px-1.5 py-0.5 rounded bg-emerald-500/20 text-emerald-300">{t("voiceService")}</span>
            <span className="px-1.5 py-0.5 rounded bg-cyan-500/20 text-cyan-300">{t("smsService")}</span>
            <span className="px-1.5 py-0.5 rounded bg-indigo-500/20 text-indigo-300">{t("mmsService")}</span>
            <span className="px-1.5 py-0.5 rounded bg-purple-500/20 text-purple-300">{t("dataService")}</span>
          </div>
        </div>
      </div>

      {/* Bound Profile & Features */}
      <div className="p-4 rounded-2xl bg-gradient-to-r from-cyan-950/20 to-slate-950 border border-cyan-500/20 space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Smartphone className="w-4 h-4 text-cyan-400" />
            <span className="text-xs font-bold text-white">
              {t("profileInstalled")} <b className="text-cyan-300">{activeNumber?.phone_number || "—"}</b>
            </span>
          </div>
          <span className="text-xs font-mono text-emerald-400 bg-emerald-500/10 px-2.5 py-0.5 rounded-full border border-emerald-500/30">
            {activeNumber?.carrier || "SyncPower Mobile 5G"}
          </span>
        </div>

        <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 text-xs">
          <div className="p-2.5 rounded-xl bg-slate-900/80 border border-slate-800 flex items-center gap-2">
            <Phone className="w-4 h-4 text-emerald-400 shrink-0" />
            <div>
              <p className="font-bold text-white">{t("voiceService")}</p>
              <p className="text-[10px] text-slate-400">HD Voice & VoLTE</p>
            </div>
          </div>
          <div className="p-2.5 rounded-xl bg-slate-900/80 border border-slate-800 flex items-center gap-2">
            <MessageSquare className="w-4 h-4 text-cyan-400 shrink-0" />
            <div>
              <p className="font-bold text-white">{t("smsService")} & 2FA</p>
              <p className="text-[10px] text-slate-400">{t("instantOtp")}</p>
            </div>
          </div>
          <div className="p-2.5 rounded-xl bg-slate-900/80 border border-slate-800 flex items-center gap-2">
            <ImageIcon className="w-4 h-4 text-indigo-400 shrink-0" />
            <div>
              <p className="font-bold text-white">{t("mmsService")}</p>
              <p className="text-[10px] text-slate-400">{t("mmsAttachments")}</p>
            </div>
          </div>
          <div className="p-2.5 rounded-xl bg-slate-900/80 border border-slate-800 flex items-center gap-2">
            <Wifi className="w-4 h-4 text-purple-400 shrink-0" />
            <div>
              <p className="font-bold text-white">{t("dataService")}</p>
              <p className="text-[10px] text-slate-400">{t("ultraSpeedData")}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
