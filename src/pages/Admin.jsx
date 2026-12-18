import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { ADMIN_LOGIN_EMAIL, ADMIN_LOGIN_PASSWORD, SERVER_IP, SERVER_DOMAIN, APP_VERSION } from "@/lib/packages";
import { Shield, Users, Smartphone, CreditCard, Lock, Unlock, Mail, Server, Cpu, Loader2, LogOut, Search, Ban, CheckCircle2, AlertTriangle, Bot, Send, Download, Activity, Settings as SettingsIcon, Key, Siren, MapPin, Wrench, Cloud, Image as ImageIcon, Terminal, ShieldAlert, UploadCloud } from "lucide-react";
import DevicesUpdatesPanel from "@/components/admin/DevicesUpdatesPanel";
import AppBuilderAgent from "@/components/admin/AppBuilderAgent";
import AdminActivityViz from "@/components/admin/AdminActivityViz";
import HostDeploymentsPanel from "@/components/admin/HostDeploymentsPanel";
import HiddenCodesPanel from "@/components/admin/HiddenCodesPanel";
import AdBannerManager from "@/components/admin/AdBannerManager";
import VirtualNumberManager from "@/components/admin/VirtualNumberManager";
import ApkBuilderPanel from "@/components/admin/ApkBuilderPanel";
import ProgrammingTerminal from "@/components/admin/ProgrammingTerminal";
import SecurityMonitor24h from "@/components/admin/SecurityMonitor24h";
import OtaFirmwarePanel from "@/components/admin/OtaFirmwarePanel";

export default function Admin() {
  const { t } = useLanguage();
  const navigate = useNavigate();
  const [authed, setAuthed] = useState(false);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loginError, setLoginError] = useState("");
  const [tab, setTab] = useState("dashboard");
  const [profiles, setProfiles] = useState([]);
  const [devices, setDevices] = useState([]);
  const [tickets, setTickets] = useState([]);
  const [actions, setActions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [search, setSearch] = useState("");
  const [geminiPrompt, setGeminiPrompt] = useState("");
  const [geminiResponse, setGeminiResponse] = useState("");
  const [geminiLoading, setGeminiLoading] = useState(false);
  const [alarmEvents, setAlarmEvents] = useState([]);
  const [telemetry, setTelemetry] = useState([]);
  const [banners, setBanners] = useState([]);

  const handleLogin = (e) => {
    e.preventDefault();
    if (email === ADMIN_LOGIN_EMAIL && password === ADMIN_LOGIN_PASSWORD) {
      setAuthed(true);
      setLoginError("");
      loadData();
    } else {
      setLoginError("Invalid admin credentials");
    }
  };

  const loadData = async () => {
    setLoading(true);
    try {
      const [p, d, tk, ac, ae, tm, bn] = await Promise.all([
        base44.entities.UserProfile.list(),
        base44.entities.Device.list(),
        base44.entities.SupportTicket.list(),
        base44.entities.AdminAction.list("-action_date", 20),
        base44.entities.AlarmEvent.list("-triggered_at", 30),
        base44.entities.TelemetryReport.list("-created_date", 30),
        base44.entities.AdBanner.list("-updated_date", 50),
      ]);
      setProfiles(p);
      setDevices(d);
      setTickets(tk);
      setActions(ac);
      setAlarmEvents(ae);
      setTelemetry(tm);
      setBanners(bn);
    } catch (e) {}
    setLoading(false);
  };

  const logAction = async (actionType, targetId, details) => {
    try {
      await base44.entities.AdminAction.create({
        admin_email: ADMIN_LOGIN_EMAIL,
        action_type: actionType,
        target_profile_id: targetId || "",
        details,
        action_date: new Date().toISOString(),
      });
      loadData();
    } catch (e) {}
  };

  const toggleLockUser = async (profile) => {
    const newStatus = profile.account_status === "locked" ? "active" : "locked";
    await base44.entities.UserProfile.update(profile.id, { account_status: newStatus });
    logAction(newStatus === "locked" ? "lock_account" : "unlock_account", profile.id, `${newStatus === "locked" ? "Locked" : "Unlocked"} account: ${profile.email}`);
  };

  const triggerRemoteAlarm = async (profile) => {
    await base44.entities.UserProfile.update(profile.id, {
      alarm_active: true,
      alarm_triggered_at: new Date().toISOString(),
      alarm_trigger_reason: "remote_alarm"
    });
    logAction("remote_alarm", profile.id, `Triggered remote alarm on: ${profile.email}`);
  };

  const triggerRemoteLock = async (profile) => {
    await base44.entities.UserProfile.update(profile.id, { device_locked: true });
    logAction("remote_lock", profile.id, `Remotely locked device: ${profile.email}`);
  };

  const triggerRemoteTrack = async (profile) => {
    const devs = await base44.entities.Device.filter({ profile_id: profile.id });
    const dev = devs[0];
    await base44.entities.AlarmEvent.create({
      profile_id: profile.id,
      trigger_type: "remote_track",
      triggered_by: ADMIN_LOGIN_EMAIL,
      location_lat: dev?.location_lat,
      location_lng: dev?.location_lng,
      triggered_at: new Date().toISOString(),
      notes: `Remote track requested for ${profile.email}`,
    });
    logAction("remote_track", profile.id, `Tracked device: ${profile.email}`);
    loadData();
  };

  const resolveTicket = async (ticket) => {
    await base44.entities.SupportTicket.update(ticket.id, { status: "resolved", admin_response: "Issue resolved by admin" });
    logAction("resolve_ticket", ticket.profile_id, `Resolved ticket: ${ticket.subject}`);
  };

  const sendGemini = async () => {
    if (!geminiPrompt) return;
    setGeminiLoading(true);
    setGeminiResponse("");
    try {
      const res = await base44.integrations.Core.InvokeLLM({
        prompt: `You are the Gemini AI assistant for the SyncPower CyberSentry admin panel. ${geminiPrompt}`,
        model: "gemini_3_flash",
      });
      setGeminiResponse(typeof res === "string" ? res : JSON.stringify(res));
      logAction("gemini_ai", "", `Gemini AI query: ${geminiPrompt.substring(0, 100)}`);
    } catch (e) {
      setGeminiResponse("Error: " + (e.message || "AI service unavailable"));
    }
    setGeminiLoading(false);
  };

  // Login screen
  if (!authed) {
    return (
      <div className="min-h-screen bg-slate-950 text-white flex items-center justify-center p-4">
        <div className="w-full max-w-md bg-slate-900 border border-slate-800 rounded-2xl p-8 shadow-2xl">
          <h1 className="text-2xl font-bold mb-6 text-center">Admin Panel</h1>
          <p className="text-slate-400 text-sm mb-6 text-center">SyncPower CyberSentry — Restricted Access</p>
          <form onSubmit={handleLogin} className="space-y-4">
            <div>
              <label className="block text-sm font-medium mb-1.5 text-slate-400">Admin Email</label>
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none" required />
            </div>
            <div>
              <label className="block text-sm font-medium mb-1.5 text-slate-400">Password</label>
              <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none" required />
            </div>
            {loginError && <p className="text-red-400 text-xs">{loginError}</p>}
            <button type="submit" className="w-full py-2.5 rounded-lg bg-cyan-600 text-white text-sm font-semibold hover:bg-cyan-500 transition">{t("unlock")}</button>
          </form>
          <button onClick={() => navigate("/dashboard")} className="mt-4 text-sm text-slate-500 hover:text-slate-300 block mx-auto">← Back to app</button>
        </div>
      </div>
    );
  }

  const filteredProfiles = profiles.filter((p) =>
    !search || p.email?.toLowerCase().includes(search.toLowerCase()) || `${p.first_name} ${p.last_name}`.toLowerCase().includes(search.toLowerCase())
  );

  const tabs = [
    { id: "dashboard", label: "Overview", icon: Activity },
    { id: "users", label: "Accounts", icon: Users },
    { id: "apk_builder", label: "Generator APK/AAB", icon: Download },
    { id: "terminal", label: "Terminal CLI", icon: Terminal },
    { id: "security_24h", label: "Monitor 24h", icon: ShieldAlert },
    { id: "ota_firmware", label: "OTA Firmware", icon: UploadCloud },
    { id: "devices", label: "Devices & Updates", icon: Smartphone },
    { id: "payments", label: "Payments", icon: CreditCard },
    { id: "security", label: "Security", icon: Shield },
    { id: "email", label: "Email Settings", icon: Mail },
    { id: "gemini", label: "Gemini AI", icon: Bot },
    { id: "builder", label: "App Builder", icon: Wrench },
    { id: "deploy", label: "Wdrożenia", icon: Cloud },
    { id: "server", label: "Server & Build", icon: Server },
    { id: "logs", label: "Audit Log", icon: Shield },
  ];

  return (
    <div className="min-h-screen bg-slate-950 text-slate-200 p-4 md:p-6">
      {/* Admin header */}
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-xl font-bold">Admin Panel <span className="text-slate-500 font-normal">| SyncPower CyberSentry</span></h1>
        <div className="flex gap-2">
          <button onClick={() => navigate("/dashboard")} className="px-3 py-1.5 rounded-lg border border-slate-700 text-xs text-slate-300 hover:bg-slate-800">Exit to App</button>
          <button onClick={() => setAuthed(false)} className="px-3 py-1.5 rounded-lg bg-red-500/10 border border-red-500/20 text-xs text-red-400 hover:bg-red-500/20 flex items-center gap-1.5">Logout</button>
        </div>
      </div>
      
      <div className="grid md:grid-cols-[240px,1fr] gap-6">
        {/* Tab strip */}
        <div className="flex flex-row md:flex-col overflow-x-auto gap-2 md:gap-1 no-scrollbar">
          {tabs.map((tb) => {
            const Icon = tb.icon;
            return (
              <button
                key={tb.id}
                onClick={() => setTab(tb.id)}
                aria-current={tab === tb.id ? "page" : undefined}
                className={`whitespace-nowrap shrink-0 md:w-full flex items-center gap-2.5 px-3 py-2.5 min-h-[44px] rounded-lg text-sm transition-all ${
                  tab === tb.id ? "bg-red-500/10 text-red-400 border border-red-500/20" : "text-slate-400 hover:bg-slate-800/40"
                }`}
              >
                <Icon className="w-4 h-4" />
                {tb.label}
              </button>
            );
          })}
        </div>

        {/* Content */}
        <div className="min-h-[500px]">
          {loading && <div className="text-slate-500 text-center py-20">Loading...</div>}
          {!loading && tab === "dashboard" && (
            <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
              <AdminStat icon={Activity} label="Paid Accounts" value={profiles.filter((p) => p.package_tier !== "free").length} color="emerald" />
              <AdminStat icon={Mail} label="Open Tickets" value={tickets.filter((t) => t.status === "open").length} color="amber" />
              <AdminStat icon={ImageIcon} label="Active Banners" value={banners.filter((b) => b.status === "active").length} color="cyan" />
              <AdminStat icon={Lock} label="Locked Accounts" value={profiles.filter((p) => p.account_status === "locked").length} color="red" />
              <AdminStat icon={CheckCircle2} label="Active Accounts" value={profiles.filter((p) => p.account_status === "active").length} color="emerald" />
              <AdminStat icon={AlertTriangle} label="Security Incidents" value={tickets.filter((t) => t.category === "security_incident").length} color="amber" />
            </div>
          )}
          {!loading && tab === "activity" && <AdminActivityViz />}
          {!loading && tab === "apk_builder" && <ApkBuilderPanel />}
          {!loading && tab === "terminal" && <ProgrammingTerminal />}
          {!loading && tab === "security_24h" && <SecurityMonitor24h alarmEvents={alarmEvents} devices={devices} />}
          {!loading && tab === "ota_firmware" && <OtaFirmwarePanel />}
          {!loading && tab === "devices" && <DevicesUpdatesPanel />}
          {!loading && tab === "payments" && <div className="p-6 rounded-xl bg-slate-900/40 border border-slate-800 text-slate-400">Payments Panel (Under Construction: Stripe/PayPal Integration)</div>}
          {!loading && tab === "security" && <div className="p-6 rounded-xl bg-slate-900/40 border border-slate-800 text-slate-400">Security Panel (Under Construction: IP/VPN/File Scanning)</div>}
          {!loading && tab === "email" && <div className="p-6 rounded-xl bg-slate-900/40 border border-slate-800 text-slate-400">Email Settings Panel (Under Construction: OAuth/Notifications)</div>}
          {!loading && tab === "codes" && <HiddenCodesPanel />}
          {!loading && tab === "banners" && <AdBannerManager />}
          {!loading && tab === "users" && (
            <div className="space-y-4">
              <h2 className="text-xl font-bold">Account Management</h2>
              <input type="text" value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search..." className="w-full bg-slate-900 border border-slate-700 rounded-lg pl-9 pr-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
              {filteredProfiles.map((p) => (
                <div key={p.id} className="p-4 rounded-xl bg-slate-900/40 border border-slate-800 space-y-3">
                  <div className="flex items-center gap-4">
                    <div className="w-10 h-10 rounded-full bg-slate-800 flex items-center justify-center font-bold text-slate-500">
                      {p.first_name?.[0]}{p.last_name?.[0]}
                    </div>
                    <div className="flex-1">
                      <p className="font-semibold">{p.first_name} {p.last_name}</p>
                      <p className="text-xs text-slate-500">{p.email}</p>
                    </div>
                    <div className="text-xs text-slate-400">{p.package_tier} | {p.account_status}</div>
                    <div className="flex gap-2">
                      <button onClick={() => toggleLockUser(p)} className={`p-2 rounded-lg ${p.account_status === "locked" ? "bg-emerald-500/10 text-emerald-400" : "bg-red-500/10 text-red-400"}`}>
                        {p.account_status === "locked" ? <Unlock className="w-4 h-4" /> : <Lock className="w-4 h-4" />}
                      </button>
                      <button onClick={() => triggerRemoteLock(p)} className="p-2 rounded-lg bg-amber-500/10 text-amber-400"><Smartphone className="w-4 h-4" /></button>
                      <button onClick={() => triggerRemoteAlarm(p)} className="p-2 rounded-lg bg-red-500/10 text-red-400"><Siren className="w-4 h-4" /></button>
                      <button onClick={() => triggerRemoteTrack(p)} className="p-2 rounded-lg bg-violet-500/10 text-violet-400"><MapPin className="w-4 h-4" /></button>
                    </div>
                  </div>
                  <VirtualNumberManager profile={p} />
                </div>
            ))}
            </div>
          )}
          {!loading && tab === "gemini" && (
            <div className="space-y-4">
              <h2 className="text-xl font-bold">Gemini AI Assistant</h2>
              <textarea value={geminiPrompt} onChange={(e) => setGeminiPrompt(e.target.value)} rows={4} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500" />
              <button onClick={sendGemini} disabled={geminiLoading} className="px-5 py-2.5 rounded-lg bg-cyan-600 text-white text-sm font-medium hover:bg-cyan-500">Send</button>
              {geminiResponse && <div className="p-4 bg-slate-900 border border-slate-800 rounded-lg whitespace-pre-wrap text-sm">{geminiResponse}</div>}
            </div>
          )}
          {!loading && tab === "server" && (
            <div className="space-y-4">
              <h2 className="text-xl font-bold">Server & Build Info</h2>
              <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-6 space-y-3">
                <div className="flex justify-between p-3 rounded-lg bg-slate-800/30"><span className="text-slate-500 text-sm">Server IP</span><span className="font-mono text-cyan-400 text-sm">{SERVER_IP}</span></div>
                <div className="flex justify-between p-3 rounded-lg bg-slate-800/30"><span className="text-slate-500 text-sm">Domain</span><span className="font-mono text-cyan-400 text-sm">{SERVER_DOMAIN}</span></div>
                <div className="flex justify-between p-3 rounded-lg bg-slate-800/30"><span className="text-slate-500 text-sm">App Version</span><span className="font-mono text-cyan-400 text-sm">{APP_VERSION}</span></div>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

function AdminStat({ icon: Icon, label, value, color }) {
  const colors = {
    cyan: "text-cyan-400 bg-cyan-500/10",
    violet: "text-violet-400 bg-violet-500/10",
    emerald: "text-emerald-400 bg-emerald-500/10",
    amber: "text-amber-400 bg-amber-500/10",
    red: "text-red-400 bg-red-500/10",
  };
  return (
    <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
      <div className={`w-9 h-9 rounded-lg ${colors[color]} flex items-center justify-center mb-2`}>
        <Icon className="w-5 h-5" />
      </div>
      <p className="text-xs text-slate-500">{label}</p>
      <p className="text-2xl font-bold mt-0.5">{value}</p>
    </div>
  );
}
