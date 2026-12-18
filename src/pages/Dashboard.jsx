import React, { useState, useEffect, lazy, Suspense } from "react";
import { Link } from "react-router-dom";
import { useLanguage } from "@/lib/LanguageContext";
import { ShieldCheck, Wifi, Bug, Smartphone, Activity, TrendingUp, Clock, CheckCircle2 } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { PACKAGES, APP_VERSION } from "@/lib/packages";
import { useRefresh } from "@/lib/refreshContext";
const ThreatCharts = lazy(() => import("@/components/ThreatCharts"));
import WeeklyThreatTrend from "@/components/WeeklyThreatTrend";
import BlockedThreatsTrend from "@/components/BlockedThreatsTrend";
import BlockedThreatsPieChart from "@/components/BlockedThreatsPieChart";
import { ensureWelcomeBonus } from "@/lib/wallet";
import ActiveNumbersCard from "@/components/dashboard/ActiveNumbersCard";
import VpnStatusCard from "@/components/dashboard/VpnStatusCard";
import TelecomShortcuts from "@/components/dashboard/TelecomShortcuts";
import NetworkDiagnosticsTerminal from "@/components/dashboard/NetworkDiagnosticsTerminal";
import NetworkPerformanceCharts from "@/components/dashboard/NetworkPerformanceCharts";
import SecurityPermissionsCard from "@/components/dashboard/SecurityPermissionsCard";
import ServicesSummary from "@/components/dashboard/ServicesSummary";
import DeviceSpeedCharts from "@/components/dashboard/DeviceSpeedCharts";
import { quickLiveMeasure } from "@/lib/quickNetwork";
import DeviceProtectedHero from "@/components/dashboard/DeviceProtectedHero";
import DeviceManager from "@/components/dashboard/DeviceManager";
import { ensureIdentifiers } from "@/lib/deviceIdentity";
import BusinessAudit from "@/components/dashboard/BusinessAudit";
import InternetSharing from "@/components/dashboard/InternetSharing";
import QuarantineVault from "@/components/dashboard/QuarantineVault";
import SecurityReportCard from "@/components/dashboard/SecurityReportCard";
import SecurityHub from "@/components/dashboard/SecurityHub";
import VulnerabilityScannerPanel from "@/components/dashboard/VulnerabilityScannerPanel";
import RealtimeRadarWidget from "@/components/dashboard/RealtimeRadarWidget";
import CyberSentryTvPlayer from "@/components/dashboard/CyberSentryTvPlayer";
import CloudVaultSyncCard from "@/components/dashboard/CloudVaultSyncCard";

export default function Dashboard() {
  const { t } = useLanguage();
  const { setRefreshHandler } = useRefresh();
  const [profile, setProfile] = useState(null);
  const [devices, setDevices] = useState([]);
  const [scans, setScans] = useState([]);
  const [protections, setProtections] = useState({
    antivirus: true,
    vpn: false,
    wifi: true,
    dns: true,
    spam: true,
    antiSpy: true,
  });
  const [loading, setLoading] = useState(true);
  const [activeNumber, setActiveNumber] = useState(null);
  const [balance, setBalance] = useState(0);
  const [unlockLogs, setUnlockLogs] = useState([]);

  useEffect(() => {
    loadDashboard();
  }, []);

  useEffect(() => {
    setRefreshHandler(loadDashboard);
    return () => setRefreshHandler(null);
  }, [setRefreshHandler]);

  // Auto-refresh the dashboard whenever the antivirus detects and blocks a threat.
  useEffect(() => {
    const unsub = base44.entities.ScanLog.subscribe((event) => {
      if (event.type === "create" || event.type === "update") {
        const d = event.data || {};
        if ((d.threats_blocked || 0) > 0) loadDashboard();
      }
    });
    return unsub;
  }, []);

  // Seed the performance chart with a quick live measurement once per session
  // so "szybkość połączenia" is visible at a glance without a manual diagnostics run.
  useEffect(() => {
    if (!profile?.id) return;
    if (sessionStorage.getItem("cs_quick_net_seeded") === "1") return;
    sessionStorage.setItem("cs_quick_net_seeded", "1");
    quickLiveMeasure(profile).catch(() => {});
  }, [profile?.id]);

  // Restore saved protection toggles from the profile so they persist across sessions.
  useEffect(() => {
    if (profile && typeof profile.protection_toggles === "string") {
      const active = profile.protection_toggles.split(",").filter(Boolean);
      setProtections((prev) => {
        const next = {};
        Object.keys(prev).forEach((k) => { next[k] = active.includes(k); });
        return next;
      });
    }
  }, [profile]);

  const loadDashboard = async () => {
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      if (profiles.length > 0) {
        let p = profiles[0];
        p = await ensureWelcomeBonus(base44, p);
        setProfile(p);
        setBalance(p.mobile_credits || 0);
        let devs = await base44.entities.Device.filter({ profile_id: p.id });
        const ensured = await ensureIdentifiers(base44, p, devs);
        p = ensured.profile;
        devs = ensured.devices;
        setProfile(p);
        setDevices(devs);
        const sl = await base44.entities.ScanLog.filter({ profile_id: p.id }, "-scan_date", 50);
        setScans(sl);
        try {
          const nums = await base44.entities.PhoneNumber.filter({ profile_id: p.id });
          const active = nums.find((n) => n.is_active) || nums[0];
          setActiveNumber(active?.phone_number || null);
        } catch (_) {}
        try {
          const ul = await base44.entities.UnlockLog.filter({ profile_id: p.id }, "-unlocked_at", 8);
          setUnlockLogs(ul);
        } catch (_) {}
      }
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const toggleProtection = (key) => {
    setProtections((prev) => {
      const next = { ...prev, [key]: !prev[key] };
      // Persist so the toggle's position survives across sessions.
      if (profile) {
        const active = Object.keys(next).filter((k) => next[k]).join(",");
        base44.entities.UserProfile.update(profile.id, { protection_toggles: active }).catch(() => {});
      }
      return next;
    });
  };

  const activeCount = Object.values(protections).filter(Boolean).length;
  const allProtected = activeCount === Object.keys(protections).length;
  const pkg = profile ? PACKAGES[profile.package_tier] : PACKAGES.free;
  const isBusiness = profile?.is_company || profile?.package_tier === "business" || profile?.account_role === "business_admin" || profile?.account_role === "employee";

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full min-h-[60vh]">
        <div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" />
      </div>
    );
  }

  return (
    <div className="p-4 space-y-4">
      {/* Header */}
      <div className="flex items-center justify-between flex-wrap gap-2">
        <div>
          <h1 className="text-2xl font-bold">{t("dashboard")}</h1>
          <p className="text-slate-400 text-sm">{t("welcome")}, {profile ? `${profile.first_name} ${profile.last_name}` : "User"}</p>
        </div>
      </div>

      {/* Security & Data Protection — all features in one place */}
      <SecurityHub />

      {/* Real-Time Threat Detection Radar & CyberSentry TV Stream */}
      <div className="grid grid-cols-1 gap-4">
        <RealtimeRadarWidget />
        <CyberSentryTvPlayer />
        <CloudVaultSyncCard />
      </div>

      {/* Real-Time System Vulnerability Scanner for Mobile & PC connected devices */}
      <VulnerabilityScannerPanel profile={profile} devices={devices} />

      {/* Widget #1 — Device Protected: name, member number, Device ID, company */}
      <DeviceProtectedHero profile={profile} devices={devices} protections={protections} />
      {/* Complete device management: add, remove, locate, company signature */}
      <DeviceManager profile={profile} onDevicesChange={setDevices} />

      {/* Business audit + internet sharing — business accounts only */}
      {isBusiness && <BusinessAudit profile={profile} devices={devices} />}
      {isBusiness && <InternetSharing profile={profile} devices={devices} />}

      {/* Summary of all services + active eSIM — top of the dashboard */}
      <ServicesSummary profile={profile} protections={protections} />

      {/* Security gallery — phone permissions for oversight, locks, and SOS */}
      <SecurityPermissionsCard />

      {/* Connection speed — charts per device */}
      <DeviceSpeedCharts profile={profile} devices={devices} />

      {/* Telecom hub — active numbers, VPN status, shortcuts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
        <ActiveNumbersCard profile={profile} />
        <VpnStatusCard profile={profile} />
      </div>
      <TelecomShortcuts />

      {/* Network diagnostics — terminal with PDF report */}
      <NetworkDiagnosticsTerminal profile={profile} />

      {/* Network performance charts — automatically from diagnostic results */}
      <NetworkPerformanceCharts profile={profile} />

      {/* Quick stats */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard icon={Bug} label={t("antivirus")} value={protections.antivirus ? t("active") : t("inactive")} color={protections.antivirus ? "emerald" : "slate"} />
        <StatCard icon={Wifi} label={t("vpn")} value={protections.vpn ? t("connected") : t("disconnected")} color={protections.vpn ? "cyan" : "slate"} />
        <StatCard icon={Activity} label={t("securityScan")} value={scans.length > 0 ? `${scans.length}` : "0"} color="violet" />
        <StatCard icon={Smartphone} label={t("myDevices")} value={`${devices.length}/${pkg.maxDevices}`} color="amber" />
      </div>

      {/* Weekly threat trend */}
      <WeeklyThreatTrend scans={scans} t={t} lang={profile?.language || "en"} />

      {/* Blocked threats — last 30 days */}
      <BlockedThreatsTrend scans={scans} lang={profile?.language || "en"} />

      {/* Blocked threats — pie chart (last week) */}
      <BlockedThreatsPieChart scans={scans} lang={profile?.language || "en"} />

      {/* File quarantine — threat details hidden by mosaic (app PIN) */}
      <QuarantineVault profile={profile} devices={devices} />

      {/* CyberSentry security report — publishing parameters, protection, threats, trust limitations */}
      <SecurityReportCard profile={profile} devices={devices} scans={scans} protections={protections} />

      {/* Threat charts */}
      <Suspense fallback={<div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 flex items-center justify-center"><div className="w-6 h-6 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>}>
        <ThreatCharts scans={scans} t={t} lang={profile?.language || "en"} />
      </Suspense>

      {/* Recent scans + scan interval */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
          <h3 className="font-semibold mb-4 flex items-center gap-2"><Clock className="w-5 h-5 text-cyan-400" />{t("protectionHistory")}</h3>
          {scans.length === 0 ? (
            <p className="text-sm text-slate-500 py-4 text-center">No scans yet. Run your first scan from the Antivirus tab.</p>
          ) : (
            <div className="space-y-2">
              {scans.slice(0, 5).map((s) => (
                <div key={s.id} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-800/30">
                  <CheckCircle2 className={`w-4 h-4 ${s.status === "clean" ? "text-emerald-400" : "text-amber-400"}`} />
                  <div className="flex-1">
                    <p className="text-sm capitalize">{s.scan_type}</p>
                    <p className="text-xs text-slate-500">{new Date(s.scan_date).toLocaleString()}</p>
                  </div>
                  <span className={`text-xs ${s.status === "clean" ? "text-emerald-400" : "text-amber-400"}`}>{s.status}</span>
                </div>
              ))}
            </div>
          )}
          {scans.length > 5 && (
            <Link to="/antivirus" className="mt-3 inline-flex items-center gap-1 text-xs font-bold text-cyan-400 hover:text-cyan-300">{t("seeMore")} →</Link>
          )}
        </div>

        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
          <h3 className="font-semibold mb-4 flex items-center gap-2"><TrendingUp className="w-5 h-5 text-cyan-400" />{t("recommendations")}</h3>
          <div className="space-y-3">
            <Recommendation text="Enable VPN for encrypted browsing" done={protections.vpn} />
            <Recommendation text="Run a full device scan weekly" done={scans.length > 0} />
            <Recommendation text="Keep auto-scan enabled (24h)" done={true} />
            <Recommendation text="Review data leak scan results" done={false} />
          </div>
        </div>
      </div>

      {/* Protected lock + unlock log */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <div className="flex items-center justify-between flex-wrap gap-2 mb-4">
          <h3 className="font-semibold flex items-center gap-2"><ShieldCheck className="w-5 h-5 text-cyan-400" /> {t("navProtectedLock", "Protected Lock")} · {t("unlockLogsTitle", "Unlock Logs")}</h3>
          <Link to="/protected-lock" className="text-xs px-3 py-2 rounded-lg bg-cyan-500/10 text-cyan-400 border border-cyan-500/30 font-bold">{t("open", "Open")}</Link>
        </div>
        {unlockLogs.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-3">{t("noUnlockLogs", "No unlock events recorded.")}</p>
        ) : (
          <div className="space-y-2">
            {unlockLogs.map((l) => (
              <div key={l.id} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-800/30">
                <CheckCircle2 className="w-4 h-4 text-cyan-400 shrink-0" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm capitalize">{l.method} {l.protected_lock_active && <span className="text-amber-400 text-xs">· {t("protected", "protected")}</span>}</p>
                  <p className="text-xs text-slate-500 truncate">{new Date(l.unlocked_at).toLocaleString()}</p>
                </div>
                {l.photo_url && <a href={l.photo_url} target="_blank" rel="noreferrer" className="text-cyan-400 text-xs">{t("photo", "photo")}</a>}
              </div>
            ))}
          </div>
        )}
      </div>

      <p className="text-center text-xs text-slate-600 pt-2">{t("poweredBy")} • {APP_VERSION}</p>
    </div>
  );
}

function StatCard({ icon: Icon, label, value, color }) {
  const colors = {
    emerald: "text-emerald-400 bg-emerald-500/10",
    cyan: "text-cyan-400 bg-cyan-500/10",
    violet: "text-violet-400 bg-violet-500/10",
    amber: "text-amber-400 bg-amber-500/10",
    slate: "text-slate-400 bg-slate-500/10",
  };
  return (
    <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
      <div className={`w-9 h-9 rounded-lg ${colors[color]} flex items-center justify-center mb-2`}>
        <Icon className="w-5 h-5" />
      </div>
      <p className="text-xs text-slate-500">{label}</p>
      <p className="font-semibold text-sm mt-0.5">{value}</p>
    </div>
  );
}

function Recommendation({ text, done }) {
  return (
    <div className="flex items-center gap-3">
      <div className={`w-5 h-5 rounded-full flex items-center justify-center ${done ? "bg-emerald-500/20" : "bg-slate-800"}`}>
        {done ? <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400" /> : <div className="w-2 h-2 rounded-full bg-slate-600" />}
      </div>
      <span className={`text-sm ${done ? "text-slate-300" : "text-slate-500"}`}>{text}</span>
    </div>
  );
}