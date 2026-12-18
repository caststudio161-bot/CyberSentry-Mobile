import React, { useEffect, useState, useMemo } from "react";
import { Link } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import { ShieldCheck, ShieldAlert, Menu, X } from "lucide-react";
import FamilyOverviewPanel from "@/components/familyadmin/FamilyOverviewPanel";
import ParentalControlPanel from "@/components/familyadmin/ParentalControlPanel";
import UsageHistoryPanel from "@/components/familyadmin/UsageHistoryPanel";
import ThreatsAntivirusPanel from "@/components/familyadmin/ThreatsAntivirusPanel";
import LocationActivityPanel from "@/components/familyadmin/LocationActivityPanel";
import TelecomPanel from "@/components/familyadmin/TelecomPanel";
import NetworkSignalPanel from "@/components/familyadmin/NetworkSignalPanel";
import ScanStatusWidget from "@/components/familyadmin/ScanStatusWidget";
import AntivirusToast from "@/components/business/AntivirusToast";

const SECTIONS = [
  { key: "overview", label: "Family Overview", icon: ShieldCheck },
  { key: "parental", label: "Parental Control", icon: ShieldCheck },
  { key: "usage", label: "Usage & Device History", icon: ShieldCheck },
  { key: "threats", label: "Threats & Antivirus", icon: ShieldAlert },
  { key: "location", label: "Location & Connections", icon: ShieldCheck },
  { key: "telecom", label: "Telecom (SMS / Calls / Web)", icon: ShieldCheck },
  { key: "network", label: "Network & Signal", icon: ShieldCheck },
];

export default function FamilyAdmin() {
  const [profile, setProfile] = useState(null);
  const [members, setMembers] = useState([]);
  const [devices, setDevices] = useState([]);
  const [scans, setScans] = useState([]);
  const [sms, setSms] = useState([]);
  const [calls, setCalls] = useState([]);
  const [pings, setPings] = useState([]);
  const [diagnostics, setDiagnostics] = useState([]);
  const [activity, setActivity] = useState([]);
  const [section, setSection] = useState("overview");
  const [loading, setLoading] = useState(true);
  const [adminMenuOpen, setAdminMenuOpen] = useState(false);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const ps = await base44.entities.UserProfile.filter({ email: me.email });
      const p = ps[0] || null;
      setProfile(p);
      const [ms, ds, scs, sm, cl, pg, dg, ac] = await Promise.all([
        base44.entities.FamilyMember.list("-created_date", 100),
        base44.entities.Device.list("-created_date", 100),
        base44.entities.ScanLog.list("-created_date", 50),
        base44.entities.SmsMessage.list("-created_date", 50),
        base44.entities.CallLog.list("-created_date", 50),
        base44.entities.LocationPing.list("-created_date", 100),
        base44.entities.NetworkDiagnostic.list("-created_date", 30),
        base44.entities.DeviceActivityLog.list("-created_date", 50),
      ]);
      setMembers(ms || []); setDevices(ds || []); setScans(scs || []);
      setSms(sm || []); setCalls(cl || []); setPings(pg || []);
      setDiagnostics(dg || []); setActivity(ac || []);
    } catch (e) {} finally { setLoading(false); }
  };

  useEffect(() => { load(); }, []);

  const pairedMembers = useMemo(() => members.filter((m) => m.paired), [members]);
  const lastScan = scans[0] || null;

  return (
    <div className="min-h-[100dvh] bg-[#070b14] text-slate-100 flex flex-col relative">
      {/* Top Header Bar */}
      <div className="sticky top-0 z-40 bg-[#070b14]/90 backdrop-blur border-b border-slate-800 px-6 h-16 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <button
            onClick={() => setAdminMenuOpen(true)}
            className="p-2 rounded-lg bg-slate-800/60 border border-slate-700/60 text-slate-300 hover:bg-slate-800 hover:text-white transition flex items-center gap-2"
          >
            <Menu className="w-5 h-5 text-cyan-400" />
            <span className="text-xs font-semibold uppercase tracking-wider hidden sm:inline">Menu</span>
          </button>
          <div className="flex items-center gap-2.5">
            <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-cyan-500 to-blue-600 flex items-center justify-center shadow">
              <ShieldCheck className="w-4 h-4 text-white" />
            </div>
            <div>
              <div className="text-sm font-bold text-white leading-tight">CyberSentry Safe Family</div>
              <div className="text-[10px] text-cyan-400 tracking-wide capitalize">Section: {section}</div>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <span className="text-xs font-mono text-slate-400 hidden md:inline">{profile?.first_name || profile?.email || ""}</span>
          <Link to="/dashboard" className="px-3 py-1.5 rounded-lg border border-slate-700 text-xs text-slate-300 hover:bg-slate-800">Exit</Link>
        </div>
      </div>

      {/* Top protection status bar */}
      <div className={`flex items-center gap-3 px-4 sm:px-6 py-3 border-b ${lastScan?.status === "threats_found" ? "bg-red-500/10 border-red-500/30" : "bg-emerald-500/10 border-emerald-500/30"}`}>
        {lastScan?.status === "threats_found" ? <ShieldAlert className="w-6 h-6 text-red-400" /> : <ShieldCheck className="w-6 h-6 text-emerald-400" />}
        <div className="flex-1 min-w-0">
          <div className="text-sm font-semibold truncate">{lastScan?.status === "threats_found" ? "Threats Detected" : "Family Protected"}</div>
          <div className="text-xs text-slate-400 truncate">{pairedMembers.length} paired · {members.length} family members · CyberSentry Safe Family</div>
        </div>
      </div>

      {/* Slide-out Drawer Menu */}
      {adminMenuOpen && (
        <div className="fixed inset-0 z-50 flex">
          {/* Backdrop */}
          <div className="fixed inset-0 bg-black/70 backdrop-blur-sm transition-opacity" onClick={() => setAdminMenuOpen(false)} />
          
          {/* Drawer content */}
          <div className="relative w-80 bg-[#0a0f1c] border-r border-slate-800 flex flex-col h-full shadow-2xl z-10 animate-in slide-in-from-left duration-200">
            <div className="flex items-center justify-between px-6 h-16 border-b border-slate-800">
              <div className="flex items-center gap-2.5">
                <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-cyan-500 to-blue-600 flex items-center justify-center">
                  <ShieldCheck className="w-4 h-4 text-white" />
                </div>
                <div>
                  <div className="text-sm font-bold text-white">Family Menu</div>
                  <div className="text-[10px] text-cyan-400">CyberSentry Safe Family</div>
                </div>
              </div>
              <button onClick={() => setAdminMenuOpen(false)} className="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800">
                <X className="w-5 h-5" />
              </button>
            </div>

            <nav className="flex-1 overflow-y-auto py-3 px-3 space-y-1">
              {SECTIONS.map((s) => {
                const Icon = s.icon;
                const on = section === s.key;
                return (
                  <button
                    key={s.key}
                    onClick={() => { setSection(s.key); setAdminMenuOpen(false); }}
                    className={`w-full flex items-center gap-3 px-4 py-3 rounded-xl text-sm transition font-medium ${
                      on ? "bg-cyan-500/15 text-cyan-300 border border-cyan-500/30 shadow-sm" : "text-slate-400 hover:text-slate-200 hover:bg-white/5"
                    }`}
                  >
                    <Icon className="w-4 h-4 shrink-0 text-cyan-400" />
                    <span className="text-left">{s.label}</span>
                  </button>
                );
              })}
            </nav>

            <div className="p-4 border-t border-slate-800 text-xs text-slate-500">
              Protected by CyberSentry Safe Family
            </div>
          </div>
        </div>
      )}

      {/* Main Content Full Width */}
      <main className="flex-1 flex flex-col w-full max-w-7xl mx-auto p-4 sm:p-6 md:p-8">
        {loading ? (
          <div className="flex items-center justify-center py-32"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>
        ) : (
          <div className="w-full">
            {section === "overview" && <FamilyOverviewPanel profile={profile} members={members} devices={devices} scans={scans} pings={pings} />}
            {section === "parental" && <ParentalControlPanel profile={profile} members={members} onReload={load} />}
            {section === "usage" && <UsageHistoryPanel members={members} devices={devices} scans={scans} />}
            {section === "threats" && <ThreatsAntivirusPanel profile={profile} scans={scans} activity={activity} />}
            {section === "location" && <LocationActivityPanel members={members} pings={pings} />}
            {section === "telecom" && <TelecomPanel sms={sms} calls={calls} />}
            {section === "network" && <NetworkSignalPanel diagnostics={diagnostics} />}

            {/* Visual scan status — look depends on the device */}
            <div className="mt-6">
              <ScanStatusWidget devices={devices} lastScan={lastScan} />
            </div>
          </div>
        )}
      </main>

      <AntivirusToast profile={profile} lastScan={lastScan} />
    </div>
  );
}
