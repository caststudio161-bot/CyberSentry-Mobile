import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { Radar, ShieldAlert, Wifi, Globe, Lock, CheckCircle2 } from "lucide-react";
import toast from "react-hot-toast";

export default function RealtimeRadarWidget() {
  const { t } = useLanguage();
  const [threats, setThreats] = useState([
    { id: 1, ip: "185.220.101.5", country: "Unknown Node", type: "Port Scan / Brute Force", status: "Blocked" },
    { id: "2", ip: "45.154.255.88", country: "External Proxy", type: "Unauthorized Connection", status: "Intercepted" }
  ]);
  const [scanning, setScanning] = useState(true);

  useEffect(() => {
    const interval = setInterval(() => {
      // Simulate real-time radar blips and threat detection
      const ips = ["104.244.42.1", "192.241.18.9", "172.67.182.4", "91.240.118.25"];
      const types = ["Unauthorized Probe", "DDoS Signature", "Packet Intercept", "Malware C2 Ping"];
      const randomIp = ips[Math.floor(Math.random() * ips.length)];
      const randomType = types[Math.floor(Math.random() * types.length)];
      
      const newThreat = {
        id: Date.now(),
        ip: randomIp,
        country: "Secure Filtered Node",
        type: randomType,
        status: "Blocked by Firewall"
      };

      setThreats(prev => [newThreat, ...prev.slice(0, 4)]);
    }, 8000);

    return () => clearInterval(interval);
  }, []);

  return (
    <div className="rounded-2xl bg-slate-900/60 border border-slate-800 p-6 space-y-6 text-white relative overflow-hidden">
      <div className="flex items-center justify-between border-b border-slate-800 pb-4">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-cyan-500/20 border border-cyan-500 flex items-center justify-center text-cyan-400 animate-pulse">
            <Radar className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-lg">Real-Time Threat Radar & Connection Monitor</h3>
            <p className="text-xs text-slate-400">Active scanning for unauthorized connection attempts and packet anomalies</p>
          </div>
        </div>
        <span className="text-xs px-3 py-1 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/30 flex items-center gap-1.5 font-bold">
          <span className="w-2 h-2 rounded-full bg-emerald-400 animate-ping" /> Live Radar Active
        </span>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 items-center">
        {/* Radar Circular Animation */}
        <div className="flex flex-col items-center justify-center p-4 bg-slate-950/80 rounded-2xl border border-slate-800 aspect-square relative overflow-hidden">
          <div className="absolute inset-0 flex items-center justify-center">
            <div className="w-48 h-48 rounded-full border border-cyan-500/20 absolute" />
            <div className="w-32 h-32 rounded-full border border-cyan-500/30 absolute" />
            <div className="w-16 h-16 rounded-full border border-cyan-500/40 absolute" />
            <div className="w-0.5 h-24 bg-cyan-400/40 absolute origin-bottom animate-spin duration-1000" style={{ animationDuration: '4s' }} />
            <div className="w-3 h-3 bg-cyan-400 rounded-full shadow-lg shadow-cyan-400/50 absolute" />
            
            {/* Blips */}
            <div className="absolute top-12 right-14 w-2 h-2 rounded-full bg-red-500 animate-ping" />
            <div className="absolute bottom-16 left-12 w-2.5 h-2.5 rounded-full bg-amber-400 animate-pulse" />
          </div>
          <div className="absolute bottom-3 text-center z-10">
            <p className="text-[10px] text-cyan-400 font-mono tracking-widest">RADAR SWEEP 360°</p>
            <p className="text-[9px] text-slate-500">Zero Unauthorized Entries</p>
          </div>
        </div>

        {/* Live Detected Threats Table */}
        <div className="lg:col-span-2 space-y-3">
          <h4 className="text-xs font-bold text-slate-400 uppercase tracking-wider">Detected & Blocked Connection Attempts</h4>
          <div className="space-y-2 max-h-[220px] overflow-y-auto pr-1">
            {threats.map((t) => (
              <div key={t.id} className="bg-slate-950/60 border border-slate-800 rounded-xl p-3 flex items-center justify-between text-xs hover:border-cyan-500/40 transition">
                <div className="flex items-center gap-3">
                  <div className="w-8 h-8 rounded-lg bg-red-500/20 text-red-400 flex items-center justify-center">
                    <ShieldAlert className="w-4 h-4" />
                  </div>
                  <div>
                    <span className="font-mono font-bold text-cyan-400">{t.ip}</span>
                    <p className="text-[10px] text-slate-400">{t.type}</p>
                  </div>
                </div>
                <div className="text-right">
                  <span className="text-[10px] px-2 py-0.5 rounded bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 font-bold">
                    {t.status}
                  </span>
                  <p className="text-[9px] text-slate-500 mt-1">{t.country}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
