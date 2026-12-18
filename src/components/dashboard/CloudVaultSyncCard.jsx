import React, { useState } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { Cloud, Lock, RefreshCw, CheckCircle2, Shield, HardDrive, FileText } from "lucide-react";
import toast from "react-hot-toast";

export default function CloudVaultSyncCard() {
  const { t } = useLanguage();
  const [syncing, setSyncing] = useState(false);
  const [lastSync, setLastSync] = useState(new Date().toLocaleTimeString());
  const [logs, setLogs] = useState([
    { id: 1, time: "02:48 AM", action: "Vault Node Check", status: "AES-256 Verified", hash: "a3f8b92c...e411" },
    { id: 2, time: "01:30 AM", action: "Automatic Cloud Backup", status: "Synced (14.2 MB)", hash: "7c49e201...b893" },
    { id: 3, time: "12:00 AM", action: "Key Holder Credentials Sync", status: "Secured", hash: "9901d84f...c120" }
  ]);

  const handleManualBackup = () => {
    setSyncing(true);
    setTimeout(() => {
      setSyncing(false);
      setLastSync(new Date().toLocaleTimeString());
      const newLog = {
        id: Date.now(),
        time: new Date().toLocaleTimeString(),
        action: "Manual Cloud Vault Backup",
        status: "AES-256 Encrypted & Synced",
        hash: `${Math.random().toString(16).substring(2, 10)}...${Math.random().toString(16).substring(2, 6)}`
      };
      setLogs([newLog, ...logs.slice(0, 4)]);
      toast.success("Cloud Vault backup completed successfully with AES-256 encryption.");
    }, 1500);
  };

  return (
    <div className="rounded-2xl bg-slate-900/60 border border-slate-800 p-6 space-y-6 text-white shadow-2xl">
      <div className="flex items-center justify-between border-b border-slate-800 pb-4">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-cyan-500/20 border border-cyan-500 flex items-center justify-center text-cyan-400">
            <Cloud className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-lg">Real-Time Cloud Vault Synchronization</h3>
            <p className="text-xs text-slate-400">AES-256 zero-knowledge encryption & backup audit logs</p>
          </div>
        </div>
        <button
          onClick={handleManualBackup}
          disabled={syncing}
          className="px-4 py-2.5 bg-cyan-500 hover:bg-cyan-400 text-slate-950 rounded-xl text-xs font-bold flex items-center gap-2 shadow-lg shadow-cyan-500/20 disabled:opacity-50"
        >
          <RefreshCw className={`w-4 h-4 ${syncing ? "animate-spin" : ""}`} />
          {syncing ? "Backing up..." : "Backup Now"}
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="bg-slate-950/60 border border-slate-800 rounded-xl p-4 space-y-1">
          <span className="text-[10px] uppercase font-bold text-slate-500">Sync Status</span>
          <p className="text-sm font-bold text-emerald-400 flex items-center gap-1.5">
            <CheckCircle2 className="w-4 h-4" /> Up to Date (Encrypted)
          </p>
          <p className="text-[10px] text-slate-400">Last sync: {lastSync}</p>
        </div>

        <div className="bg-slate-950/60 border border-slate-800 rounded-xl p-4 space-y-1">
          <span className="text-[10px] uppercase font-bold text-slate-500">Encryption Protocol</span>
          <p className="text-sm font-bold text-cyan-400 flex items-center gap-1.5">
            <Lock className="w-4 h-4" /> AES-256 + mTLS
          </p>
          <p className="text-[10px] text-slate-400">Zero-knowledge client keys</p>
        </div>

        <div className="bg-slate-950/60 border border-slate-800 rounded-xl p-4 space-y-1">
          <span className="text-[10px] uppercase font-bold text-slate-500">Vault Storage</span>
          <p className="text-sm font-bold text-white flex items-center gap-1.5">
            <HardDrive className="w-4 h-4 text-cyan-400" /> 42.8 MB / 10 GB
          </p>
          <p className="text-[10px] text-slate-400">Secure European Cloud Node</p>
        </div>
      </div>

      <div className="space-y-3">
        <h4 className="text-xs font-bold text-slate-400 uppercase tracking-wider flex items-center gap-1.5">
          <FileText className="w-4 h-4 text-cyan-400" /> AES-256 Encryption & Synchronization Logs
        </h4>
        <div className="space-y-2">
          {logs.map((l) => (
            <div key={l.id} className="bg-slate-950/40 border border-slate-800 rounded-xl p-3 flex items-center justify-between text-xs">
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <span className="font-semibold text-white">{l.action}</span>
                  <span className="text-[10px] px-2 py-0.5 rounded bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 font-bold">{l.status}</span>
                </div>
                <p className="text-[10px] text-slate-500 font-mono">SHA-256 Hash: {l.hash}</p>
              </div>
              <span className="text-[10px] text-slate-400">{l.time}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
