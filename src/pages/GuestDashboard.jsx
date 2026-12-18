import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useLanguage } from "@/lib/LanguageContext";
import { Shield, Wifi, Bug, LayoutDashboard, UserPlus, CheckCircle2, Zap, ChevronRight, Lock } from "lucide-react";
import { APP_VERSION } from "@/lib/packages";

export default function GuestDashboard() {
  const { t } = useLanguage();
  const navigate = useNavigate();
  const [tab, setTab] = useState("dashboard");
  const [vpnOn, setVpnOn] = useState(false);
  const [scanning, setScanning] = useState(false);
  const [scanResult, setScanResult] = useState(null);

  const runDemoScan = () => {
    setScanning(true);
    setScanResult(null);
    setTimeout(() => {
      setScanning(false);
      setScanResult({ threats: 0, status: "clean" });
    }, 2000);
  };

  return (
    <div className="min-h-[100dvh] bg-[#080c14] text-slate-100 flex flex-col">
      {/* Header */}
      <header className="bg-[#0a0f1c] border-b border-slate-800/60 px-4 py-3 flex items-center gap-3 sticky top-0 z-30" style={{ paddingTop: "max(env(safe-area-inset-top), 0.75rem)" }}>
        <div className="w-9 h-9 rounded-lg bg-gradient-to-br from-cyan-400 to-blue-600 flex items-center justify-center">
          <Shield className="w-5 h-5 text-white" />
        </div>
        <div className="flex-1">
          <p className="font-bold text-sm leading-tight">SyncPower CyberSentry</p>
          <p className="text-xs text-cyan-400 leading-tight">Mobile Security & VPN</p>
        </div>
        <span className="text-xs px-2.5 py-1 rounded-full bg-amber-500/10 text-amber-400 border border-amber-500/20">{t("guestMode")}</span>
      </header>

      {/* Upgrade banner */}
      <div className="bg-gradient-to-r from-cyan-500/10 to-blue-600/10 border-b border-cyan-500/20 px-4 py-2.5 flex items-center gap-2">
        <Lock className="w-4 h-4 text-cyan-400 shrink-0" />
        <p className="text-xs text-slate-300 flex-1">{t("guestLimitedFeatures")}</p>
        <button onClick={() => navigate("/register")} className="text-xs text-cyan-400 font-medium hover:text-cyan-300 shrink-0 flex items-center gap-0.5">
          {t("upgradeToFull")} <ChevronRight className="w-3 h-3" />
        </button>
      </div>

      {/* Content */}
      <main className="flex-1 overflow-y-auto p-4 pb-20 max-w-2xl mx-auto w-full">
        {tab === "dashboard" && (
          <div className="space-y-4">
            {/* Protection hero */}
            <div className="relative overflow-hidden rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-5">
              <div className="absolute top-0 right-0 w-48 h-48 bg-cyan-500/10 rounded-full blur-[60px]" />
              <div className="relative flex items-center gap-4">
                <div className="w-16 h-16 rounded-full bg-emerald-500/10 border-2 border-emerald-500/30 flex items-center justify-center">
                  <Shield className="w-8 h-8 text-emerald-400" />
                </div>
                <div>
                  <h2 className="font-bold">{t("deviceProtected")}</h2>
                  <p className="text-slate-400 text-xs mt-0.5">{t("protectedBy")}</p>
                </div>
              </div>
            </div>

            {/* Quick stats */}
            <div className="grid grid-cols-2 gap-3">
              <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
                <Bug className="w-5 h-5 text-emerald-400 mb-2" />
                <p className="text-xs text-slate-500">{t("antivirus")}</p>
                <p className="font-semibold text-sm">{t("active")}</p>
              </div>
              <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
                <Wifi className={`w-5 h-5 mb-2 ${vpnOn ? "text-cyan-400" : "text-slate-500"}`} />
                <p className="text-xs text-slate-500">{t("vpn")}</p>
                <p className="font-semibold text-sm">{vpnOn ? t("connected") : t("disconnected")}</p>
              </div>
            </div>

            {/* Demo features */}
            <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
              <h3 className="font-semibold mb-3 text-sm">{t("demoMode")}</h3>
              <div className="space-y-2">
                <DemoFeature label={t("securityScan")} desc={t("antivirus")} onClick={() => setTab("antivirus")} />
                <DemoFeature label={t("vpn")} desc={t("selectServer")} onClick={() => setTab("vpn")} />
              </div>
            </div>

            {/* Sign up CTA */}
            <div className="rounded-2xl bg-gradient-to-br from-cyan-500/10 to-blue-600/10 border border-cyan-500/20 p-5 text-center">
              <UserPlus className="w-8 h-8 text-cyan-400 mx-auto mb-2" />
              <h3 className="font-bold text-sm mb-1">{t("signUpToUnlock")}</h3>
              <p className="text-xs text-slate-400 mb-4">{t("guestLimitedFeatures")}</p>
              <div className="flex gap-2">
                <button onClick={() => navigate("/register")} className="flex-1 py-2.5 rounded-lg bg-gradient-to-r from-cyan-500 to-blue-600 text-white text-sm font-medium hover:opacity-90">
                  {t("register")}
                </button>
                <button onClick={() => navigate("/login")} className="flex-1 py-2.5 rounded-lg border border-slate-700 text-slate-300 text-sm font-medium hover:bg-slate-800">
                  {t("login")}
                </button>
              </div>
            </div>
          </div>
        )}

        {tab === "vpn" && (
          <div className="space-y-4">
            <h2 className="text-xl font-bold">{t("vpn")}</h2>
            <div className="rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-6 text-center">
              <div className={`w-24 h-24 rounded-full mx-auto mb-4 flex items-center justify-center border-2 transition-all ${vpnOn ? "bg-cyan-500/10 border-cyan-500/40" : "bg-slate-800/40 border-slate-700"}`}>
                <Wifi className={`w-12 h-12 ${vpnOn ? "text-cyan-400" : "text-slate-500"}`} />
              </div>
              <p className="font-semibold mb-1">{vpnOn ? t("connected") : t("disconnected")}</p>
              <p className="text-xs text-slate-500 mb-4">{vpnOn ? "London, UK 🇬🇧" : "Not connected"}</p>
              <button onClick={() => setVpnOn(!vpnOn)} className={`px-6 py-2.5 rounded-xl font-medium text-sm transition-all ${vpnOn ? "bg-red-500/15 border border-red-500/30 text-red-400 hover:bg-red-500/25" : "bg-gradient-to-r from-cyan-500 to-blue-600 text-white hover:opacity-90"}`}>
                {vpnOn ? t("disconnect") : t("connect")}
              </button>
              <p className="text-xs text-amber-400/70 mt-3">{t("demoMode")} — {t("guestMode")}</p>
            </div>
            <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
              <h3 className="font-semibold text-sm mb-3">{t("selectServer")}</h3>
              <div className="space-y-2">
                {["🇬🇧 London", "🇺🇸 New York", "🇩🇪 Frankfurt"].map((s, i) => (
                  <div key={i} className="flex items-center gap-3 p-3 rounded-lg bg-slate-800/30 border border-slate-800">
                    <span className="text-lg">{s.split(" ")[0]}</span>
                    <span className="text-sm flex-1">{s.split(" ").slice(1).join(" ")}</span>
                    <Lock className="w-4 h-4 text-slate-600" />
                  </div>
                ))}
              </div>
              <p className="text-xs text-slate-500 mt-3 text-center">{t("signUpToUnlock")}</p>
            </div>
          </div>
        )}

        {tab === "antivirus" && (
          <div className="space-y-4">
            <h2 className="text-xl font-bold">{t("antivirus")}</h2>
            <div className="rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-6 text-center">
              {scanning ? (
                <>
                  <div className="w-20 h-20 mx-auto mb-4 relative">
                    <div className="absolute inset-0 rounded-full border-4 border-slate-700" />
                    <div className="absolute inset-0 rounded-full border-4 border-t-cyan-400 animate-spin" />
                    <Bug className="w-10 h-10 text-cyan-400 absolute inset-0 m-auto" />
                  </div>
                  <p className="font-semibold">{t("scanning")}</p>
                </>
              ) : scanResult ? (
                <>
                  <CheckCircle2 className="w-16 h-16 text-emerald-400 mx-auto mb-3" />
                  <p className="font-semibold text-lg">{t("scanComplete")}</p>
                  <p className="text-sm text-emerald-400 mt-1">{t("noThreats")}</p>
                  <button onClick={runDemoScan} className="mt-4 px-6 py-2.5 rounded-xl bg-cyan-500 text-white text-sm font-medium hover:bg-cyan-400">
                    {t("scanNow")}
                  </button>
                </>
              ) : (
                <>
                  <Bug className="w-16 h-16 text-slate-600 mx-auto mb-3" />
                  <p className="text-sm text-slate-400 mb-4">{t("securityScan")}</p>
                  <button onClick={runDemoScan} className="px-6 py-2.5 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white text-sm font-medium hover:opacity-90">
                    {t("scanNow")}
                  </button>
                </>
              )}
              <p className="text-xs text-amber-400/70 mt-3">{t("demoMode")} — {t("guestMode")}</p>
            </div>
          </div>
        )}
      </main>

      {/* Bottom nav */}
      <nav className="bg-[#0a0f1c] border-t border-slate-800/60 px-2 py-2 flex items-center justify-around sticky bottom-0 z-30" style={{ paddingBottom: "max(env(safe-area-inset-bottom), 0.5rem)" }}>
        <NavBtn icon={LayoutDashboard} label={t("dashboard")} active={tab === "dashboard"} onClick={() => setTab("dashboard")} />
        <NavBtn icon={Wifi} label={t("vpn")} active={tab === "vpn"} onClick={() => setTab("vpn")} />
        <NavBtn icon={Bug} label={t("antivirus")} active={tab === "antivirus"} onClick={() => setTab("antivirus")} />
        <NavBtn icon={UserPlus} label={t("register")} active={false} onClick={() => navigate("/register")} highlight />
      </nav>

      <p className="text-center text-xs text-slate-600 py-2">{t("poweredBy")} • {APP_VERSION}</p>
    </div>
  );
}

function DemoFeature({ label, desc, onClick }) {
  return (
    <button onClick={onClick} className="w-full flex items-center gap-3 p-3 rounded-lg bg-slate-800/30 border border-slate-800 hover:border-slate-700 transition-all text-left">
      <Zap className="w-4 h-4 text-cyan-400" />
      <div className="flex-1">
        <p className="text-sm">{label}</p>
        <p className="text-xs text-slate-500">{desc}</p>
      </div>
      <ChevronRight className="w-4 h-4 text-slate-600" />
    </button>
  );
}

function NavBtn({ icon: Icon, label, active, onClick, highlight }) {
  return (
    <button onClick={onClick} aria-label={label} aria-current={active ? "page" : undefined} className={`flex flex-col items-center gap-0.5 min-h-[44px] justify-center px-3 py-1.5 rounded-lg transition-colors focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400 ${highlight ? "text-cyan-400" : active ? "text-cyan-400" : "text-slate-500 hover:text-slate-300"}`}>
      <Icon className="w-5 h-5" />
      <span className="text-sm leading-none">{label}</span>
    </button>
  );
}