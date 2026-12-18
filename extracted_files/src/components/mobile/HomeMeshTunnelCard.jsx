import React, { useState } from "react";
import { Wifi, Router, Share2, Lock } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { audioSynth } from "@/lib/audioSynth";
import { useLanguage } from "@/lib/LanguageContext";

export default function HomeMeshTunnelCard() {
  const { t, lang } = useLanguage();
  const [hotspotActive, setHotspotActive] = useState(false);
  const [hotspotSsid, setHotspotSsid] = useState("SyncPower-Secure-5G");
  const [hotspotPassword, setHotspotPassword] = useState("sp-secure-9921");
  const [clientsCount, setClientsCount] = useState(0);

  // Remote Home Router Mesh Tunnel
  const [tunnelActive, setTunnelActive] = useState(false);
  const [tunnelStatus, setTunnelStatus] = useState("IDLE"); // IDLE | CONNECTING | CONNECTED
  const [routerName, setRouterName] = useState("SyncPower Home Gateway (Fritz/OpenWrt)");
  const [meshIp, setMeshIp] = useState("10.77.44.12");
  const [routerIp, setRouterIp] = useState("192.168.1.1");
  const [ping, setPing] = useState(14);
  const [bytesShared, setBytesShared] = useState(1.4); // GB

  const toggleHotspot = () => {
    const next = !hotspotActive;
    setHotspotActive(next);
    if (next) {
      setClientsCount(1);
      audioSynth.playTone(800, "sine", 0.15);
      toast({
        title: t("hotspotEnabledToast"),
        description: lang === "pl"
          ? `Sieć "${hotspotSsid}" jest gotowa do udostępniania internetu.`
          : lang === "es"
          ? `La red "${hotspotSsid}" está lista para compartir internet.`
          : `Network "${hotspotSsid}" is ready to share internet.`
      });
    } else {
      setClientsCount(0);
      audioSynth.playTone(400, "sine", 0.1);
      toast({ title: t("hotspotDisabledToast") });
    }
  };

  const toggleTunnel = () => {
    if (tunnelActive) {
      setTunnelActive(false);
      setTunnelStatus("IDLE");
      audioSynth.playTone(400, "sine", 0.1);
      toast({ title: t("tunnelDisconnectedToast") });
    } else {
      setTunnelStatus("CONNECTING");
      audioSynth.playTone(700, "sine", 0.1);
      setTimeout(() => {
        setTunnelActive(true);
        setTunnelStatus("CONNECTED");
        audioSynth.playTone(950, "sine", 0.2);
        toast({
          title: t("remoteMeshTunnelActiveToast"),
          description: t("remoteMeshTunnelDesc")
        });
      }, 1200);
    }
  };

  return (
    <div className="p-5 rounded-3xl bg-slate-900/60 border border-slate-800 space-y-5">
      {/* Title */}
      <div className="flex items-center justify-between pb-3 border-b border-white/10">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-2xl bg-indigo-500/10 border border-indigo-500/30 flex items-center justify-center text-indigo-400">
            <Share2 className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-white text-sm flex items-center gap-2">
              <span>{t("hotspotMeshShareTitle")}</span>
              <span className="px-2 py-0.5 rounded text-[10px] font-mono bg-indigo-500/20 text-indigo-300 border border-indigo-500/30">
                MESH SHARE
              </span>
            </h3>
            <p className="text-xs text-slate-400">
              {t("hotspotMeshShareSubtitle")}
            </p>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {/* 1. Hotspot Card */}
        <div className="p-4 rounded-2xl bg-slate-950/80 border border-slate-800 space-y-3">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Wifi className="w-4 h-4 text-cyan-400" />
              <span className="font-bold text-xs text-white">{t("mobileWifiHotspotTitle")}</span>
            </div>
            <button
              onClick={toggleHotspot}
              className={`px-3 py-1 rounded-xl text-xs font-bold transition ${
                hotspotActive
                  ? "bg-cyan-500 text-slate-950 shadow-md shadow-cyan-500/30"
                  : "bg-slate-800 text-slate-300 hover:bg-slate-700"
              }`}
            >
              {hotspotActive ? t("enabled") : t("disabled")}
            </button>
          </div>

          <div className="space-y-1.5 text-xs font-mono">
            <div className="flex justify-between p-2 rounded-xl bg-slate-900 border border-slate-800">
              <span className="text-slate-400">{t("networkSsidLabel")}</span>
              <span className="text-white font-bold">{hotspotSsid}</span>
            </div>
            <div className="flex justify-between p-2 rounded-xl bg-slate-900 border border-slate-800">
              <span className="text-slate-400">{t("accessPasswordLabel")}</span>
              <span className="text-cyan-300 font-bold">{hotspotPassword}</span>
            </div>
            <div className="flex justify-between p-2 rounded-xl bg-slate-900 border border-slate-800">
              <span className="text-slate-400">{t("connectedDevicesLabel")}</span>
              <span className="text-emerald-400 font-bold">{clientsCount}</span>
            </div>
          </div>
        </div>

        {/* 2. Remote Home Router Mesh Tunnel */}
        <div className="p-4 rounded-2xl bg-slate-950/80 border border-slate-800 space-y-3">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Router className="w-4 h-4 text-indigo-400" />
              <span className="font-bold text-xs text-white">{t("remoteRouterTunnelTitle")}</span>
            </div>
            <button
              onClick={toggleTunnel}
              className={`px-3 py-1 rounded-xl text-xs font-bold transition ${
                tunnelActive
                  ? "bg-indigo-500 text-white shadow-md shadow-indigo-500/30"
                  : "bg-slate-800 text-slate-300 hover:bg-slate-700"
              }`}
            >
              {tunnelStatus === "CONNECTING"
                ? t("connectingMeshBtn")
                : tunnelActive
                ? t("connectedMeshBtn")
                : t("connectMeshBtn")}
            </button>
          </div>

          <div className="space-y-1.5 text-xs font-mono">
            <div className="flex justify-between p-2 rounded-xl bg-slate-900 border border-slate-800">
              <span className="text-slate-400">{t("homeGatewayLabel")}</span>
              <span className="text-white truncate max-w-[170px]">{routerName}</span>
            </div>
            <div className="flex justify-between p-2 rounded-xl bg-slate-900 border border-slate-800">
              <span className="text-slate-400">{t("meshIpLabel")}</span>
              <span className="text-indigo-300 font-bold">{meshIp} ⇄ {routerIp}</span>
            </div>
            <div className="flex justify-between p-2 rounded-xl bg-slate-900 border border-slate-800">
              <span className="text-slate-400">{t("latencyTransferLabel")}</span>
              <span className="text-emerald-400 font-bold">
                {tunnelActive ? `${ping} ms • ${bytesShared} GB` : t("meshTunnelDormantDesc")}
              </span>
            </div>
          </div>
        </div>
      </div>

      {/* Info Banner */}
      <div className="p-3 rounded-2xl bg-indigo-500/10 border border-indigo-500/20 text-xs text-slate-300 flex items-start gap-2.5">
        <Lock className="w-4 h-4 text-indigo-400 shrink-0 mt-0.5" />
        <p className="leading-relaxed">
          {t("meshExplanationText")}
        </p>
      </div>
    </div>
  );
}
