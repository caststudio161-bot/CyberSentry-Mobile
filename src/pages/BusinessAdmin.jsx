import React, { useEffect, useState, useMemo } from "react";
import { Link } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import { ShieldCheck, ShieldAlert, Monitor, Cpu, Lock, Menu, X } from "lucide-react";
import AdminSidebar from "@/components/business/AdminSidebar";
import OverviewPanel from "@/components/business/OverviewPanel";
import DeviceManagementPanel from "@/components/business/DeviceManagementPanel";
import LocationHistoryPanel from "@/components/business/LocationHistoryPanel";
import LoginHistoryPanel from "@/components/business/LoginHistoryPanel";
import SecurityActivityPanel from "@/components/business/SecurityActivityPanel";
import DamageAlertsPanel from "@/components/business/DamageAlertsPanel";
import DeviceReportsPanel from "@/components/business/DeviceReportsPanel";
import ProgrammingTerminal from "@/components/business/ProgrammingTerminal";
import NetworkScanPanel from "@/components/business/NetworkScanPanel";
import RouterConnectionPanel from "@/components/business/RouterConnectionPanel";
import SecurityChartsPanel from "@/components/business/SecurityChartsPanel";
import DeviceStatusPanel from "@/components/business/DeviceStatusPanel";
import AntivirusToast from "@/components/business/AntivirusToast";
import IncomingCallOverlay from "@/components/business/IncomingCallOverlay";

const SECTIONS = [
  { key: "overview", label: "Security Overview", icon: ShieldCheck },
  { key: "devices", label: "Device Management", icon: Monitor },
  { key: "status", label: "Device Status & Scan", icon: Monitor },
  { key: "location", label: "Location History", icon: Monitor },
  { key: "logins", label: "Login History", icon: Monitor },
  { key: "activity", label: "Activity & Violations", icon: ShieldAlert },
  { key: "charts", label: "Security Charts & Connections", icon: ShieldCheck },
  { key: "diagnostics", label: "Damage & Diagnostics", icon: ShieldAlert },
  { key: "reports", label: "Reports & Audits", icon: ShieldAlert },
  { key: "terminal", label: "Programming Terminal", icon: Cpu },
  { key: "network", label: "Network Scan", icon: Monitor },
  { key: "router", label: "Home Router / Internet Sharing", icon: Monitor },
];

export default function BusinessAdmin() {
  const [profile, setProfile] = useState(null);
  const [devices, setDevices] = useState([]);
  const [activity, setActivity] = useState([]);
  const [logins, setLogins] = useState([]);
  const [scans, setScans] = useState([]);
  const [diagnostics, setDiagnostics] = useState([]);
  const [routerDevices, setRouterDevices] = useState([]);
  const [section, setSection] = useState("overview");
  const [loading, setLoading] = useState(true);
  const [callOverlay, setCallOverlay] = useState(null);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const ps = await base44.entities.UserProfile.filter({ email: me.email });
      const p = ps[0] || null;
      setProfile(p);
      const [ds, acts, logs, scs, diags, rds] = await Promise.all([
        base44.entities.Device.list("-created_date", 100),
        base44.entities.DeviceActivityLog.list("-created_date", 100),
        base44.entities.UnlockLog.list("-created_date", 50),
        base44.entities.ScanLog.list("-created_date", 50),
        base44.entities.NetworkDiagnostic.list("-created_date", 30),
        base44.entities.RouterDevice.list("-created_date", 50),
      ]);
      setDevices(ds || []);
      setActivity(acts || []);
      setLogins(logs || []);
      setScans(scs || []);
      setDiagnostics(diags || []);
      setRouterDevices(rds || []);
    } catch (e) {
      // errors bubble; state stays empty
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const isBusiness = profile?.account_role === "business_admin" || profile?.is_company;
  const companyDevices = useMemo(() => devices.filter((d) => d.is_company_device || d.created_by_id), [devices]);
  const lastScan = scans[0] || null;

  const [adminMenuOpen, setAdminMenuOpen] = useState(false);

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
              <div className="text-sm font-bold text-white leading-tight">CyberSentry Business Admin</div>
              <div className="text-[10px] text-cyan-400 tracking-wide capitalize">Section: {section}</div>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <span className="text-xs font-mono text-slate-400 hidden md:inline">{profile?.company_name || profile?.email || ""}</span>
          <Link to="/dashboard" className="px-3 py-1.5 rounded-lg border border-slate-700 text-xs text-slate-300 hover:bg-slate-800">Exit</Link>
        </div>
      </div>

      {/* Top protection status bar */}
      <div className={`flex items-center gap-3 px-6 py-3 border-b ${lastScan?.status === "threats_found" ? "bg-red-500/10 border-red-500/30" : "bg-emerald-500/10 border-emerald-500/30"}`}>
        {lastScan?.status === "threats_found"
          ? <ShieldAlert className="w-6 h-6 text-red-400" />
          : <ShieldCheck className="w-6 h-6 text-emerald-400" />}
        <div className="flex-1">
          <div className="text-sm font-semibold">{lastScan?.status === "threats_found" ? "Threats Detected" : "You Are Protected"}</div>
          <div className="text-xs text-slate-400">{companyDevices.length} devices · CyberSentry Business Admin · SyncPower Dev & IT Solutions</div>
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
                  <div className="text-sm font-bold text-white">Admin Menu</div>
                  <div className="text-[10px] text-cyan-400">CyberSentry Business</div>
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
              {profile?.company_name ? <div className="text-slate-300 font-semibold mb-0.5 truncate">{profile.company_name}</div> : null}
              Protected by CyberSentry
            </div>
          </div>
        </div>
      )}

      {/* Main Content Full Width */}
      <main className="flex-1 flex flex-col w-full max-w-7xl mx-auto p-6 md:p-8">
        {loading ? (
          <div className="flex items-center justify-center py-32"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>
        ) : !profile?.admin_panel_unlocked ? (
          <div className="flex-1 flex items-center justify-center p-6">
            <div className="text-center max-w-sm">
              <Lock className="w-12 h-12 text-amber-400 mx-auto mb-3" />
              <h2 className="text-lg font-bold text-white">Account Admin Panel Locked</h2>
              <p className="text-xs text-slate-400 mt-2">Unlock it with a hidden code. Business accounts use <span className="font-mono text-amber-300">*#9944#</span>, personal accounts use <span className="font-mono text-amber-300">*#0044#</span>. Enter the code in Hidden Codes.</p>
              <Link to="/codes" className="mt-4 inline-flex px-5 py-2.5 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold">Go to Hidden Codes</Link>
            </div>
          </div>
        ) : (
          <div className="w-full">
            {section === "overview" && <OverviewPanel profile={profile} devices={companyDevices} scans={scans} activity={activity} diagnostics={diagnostics} />}
            {section === "devices" && <DeviceManagementPanel profile={profile} devices={companyDevices} onReload={load} />}
            {section === "status" && <DeviceStatusPanel profile={profile} devices={companyDevices} scans={scans} onReload={load} />}
            {section === "location" && <LocationHistoryPanel devices={companyDevices} />}
            {section === "logins" && <LoginHistoryPanel logins={logins} />}
            {section === "activity" && <SecurityActivityPanel devices={companyDevices} activity={activity} diagnostics={diagnostics} />}
            {section === "charts" && <SecurityChartsPanel devices={companyDevices} activity={activity} scans={scans} />}
            {section === "diagnostics" && <DamageAlertsPanel devices={companyDevices} diagnostics={diagnostics} />}
            {section === "reports" && <DeviceReportsPanel profile={profile} devices={companyDevices} scans={scans} />}
            {section === "terminal" && <ProgrammingTerminal profile={profile} devices={companyDevices} onReload={load} />}
            {section === "network" && <NetworkScanPanel devices={companyDevices} diagnostics={diagnostics} />}
            {section === "router" && <RouterConnectionPanel routerDevices={routerDevices} onReload={load} />}
          </div>
        )}
      </main>

      <AntivirusToast profile={profile} lastScan={lastScan} />
      <IncomingCallOverlay call={callOverlay} onClose={() => setCallOverlay(null)} />
    </div>
  );

}