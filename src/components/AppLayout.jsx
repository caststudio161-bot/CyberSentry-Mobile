import React, { useState, useEffect } from "react";
import { Link, useLocation, useNavigate, useNavigationType, Outlet } from "react-router-dom";
import { useLanguage } from "@/lib/LanguageContext";
import {   Shield, LayoutDashboard, Wifi, Bug, Smartphone, User, Users, Radio, PhoneForwarded, Settings, CreditCard, Mail, FileText, Lock, LogOut, Menu, ChevronRight, PhoneCall, ShoppingBag, ClipboardList, Stethoscope, Bot, Eye, Router, Newspaper, HelpCircle, UploadCloud, KeyRound, Radar, Signal, Monitor, ShieldCheck, Globe, Cloud } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { APP_VERSION } from "@/lib/packages";
import { showNotification } from "@/lib/notify";
import AppNotifier from "@/components/AppNotifier";
import StealthMode from "@/components/StealthMode";
import ScrollAssistant from "@/components/ScrollAssistant";
import BottomNav from "@/components/BottomNav";
import BackButton from "@/components/BackButton";
import PullToRefresh from "@/components/PullToRefresh";
import CallOverlay from "@/components/telecom/CallOverlay";
import { RefreshProvider } from "@/lib/refreshContext";
import SupportInboxModal from "@/components/SupportInboxModal";

export default function AppLayout({ children }) {
  const { t } = useLanguage();
  const location = useLocation();
  const navigate = useNavigate();
  const isRoot = location.pathname === "/dashboard";
  const navType = useNavigationType();
  const [desktopExpanded, setDesktopExpanded] = useState(true);
  const [desktopVisible, setDesktopVisible] = useState(true);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [sidebarVisible, setSidebarVisible] = useState(true);
  const [showAdminUnlock, setShowAdminUnlock] = useState(false);
  const [pinInput, setPinInput] = useState("");
  const [pinError, setPinError] = useState(false);
  const [accountRole, setAccountRole] = useState("home_user");
  const [adminPanelUnlocked, setAdminPanelUnlocked] = useState(false);
  const [activeCall, setActiveCall] = useState({ contactName: "SyncPower Support", phoneNumber: "+44 20 7946 0999", status: "idle", duration: "00:00" });

  useEffect(() => {
    let unsub = () => {};
    (async () => {
      try {
        const me = await base44.auth.me();
        const profiles = await base44.entities.UserProfile.filter({ email: me.email });
        if (profiles.length > 0) {
          const p = profiles[0];
          setAccountRole(p.account_role || "home_user");
          setAdminPanelUnlocked(!!p.admin_panel_unlocked);
          // Alert logowania — raz na sesję przeglądarki (SMS na numer z profilu + email).
          if (sessionStorage.getItem("cs_login_alert_sent") !== "1") {
            sessionStorage.setItem("cs_login_alert_sent", "1");
            try {
              await base44.functions.invoke("sendLoginAlert", {
                event_type: "login",
                platform: navigator.platform || "unknown",
                userAgent: navigator.userAgent || "",
                language: navigator.language || "",
                screen: `${window.screen?.width || 0}x${window.screen?.height || 0}`,
                tz: Intl.DateTimeFormat().resolvedOptions().timeZone || "",
              });
            } catch (_) {}
          }
          if (p.alarm_active) { navigate(p.alarm_mode === "lock_screen" ? "/alarm-lock" : "/alarm"); return; }
          if (p.device_locked && p.security_pin) { navigate("/lock"); return; }
          // Parental app-lock: if this device is paired as the child's phone and a
          // parental PIN is set, require it before the child can use the app.
          const childMemberId = localStorage.getItem("cs_child_member_id");
          if (localStorage.getItem("cs_this_device_is_child") === "1" && childMemberId && sessionStorage.getItem("cs_parental_unlocked") !== "1") {
            try {
              const m = await base44.entities.FamilyMember.get(childMemberId);
              if (m?.parental_pin) { navigate("/app-lockout?app=Parental"); return; }
            } catch (_) {}
          }
          unsub = base44.entities.UserProfile.subscribe((event) => {
            if (event.type === "update") {
              if (event.data?.alarm_active) { showNotification("CyberSentry · Security Alert", { body: "Security alarm triggered on your device." }); navigate(event.data?.alarm_mode === "lock_screen" ? "/alarm-lock" : "/alarm"); }
              else if (event.data?.device_locked && event.data?.security_pin) { showNotification("CyberSentry · Device Locked", { body: "Your device was remotely locked." }); navigate("/lock"); }
            }
          });
        }
      } catch (_) {}
    })();
    return () => unsub();
  }, []);

  const handleCallAction = (action) => {
    if (action === 'end') setActiveCall({ ...activeCall, status: 'idle' });
    else if (action === 'hold') setActiveCall({ ...activeCall, status: 'on_hold' });
    else if (action === 'resume') setActiveCall({ ...activeCall, status: 'active' });
  };

  // Pogrupowana nawigacja ze wsparciem wielojęzycznym
  const navGroups = [
    { title: null, items: [
      { to: "/dashboard", label: t("dashboard"), icon: LayoutDashboard },
    ]},
    { title: t("navSecGroup"), items: [
      { to: "/antivirus", label: t("antivirus"), icon: Bug },
      { to: "/vpn", label: t("vpn"), icon: Wifi },
      { to: "/cloud-protection", label: t("navCloudProtection"), icon: Cloud },
      { to: "/lost-phone", label: t("navLostPhone"), icon: Radar },
      { to: "/home-network", label: t("navHomeNetwork"), icon: Router },
      { to: "/diagnostics", label: t("navDiagnostics"), icon: Stethoscope },
      { to: "/remote", label: t("navRemote"), icon: Monitor },
      { to: "/business-admin", label: t("navBusinessAdmin"), icon: ShieldCheck },
      { to: "/family-admin", label: t("navFamilyAdmin"), icon: ShieldCheck },
      { to: "/protected-lock", label: t("navProtectedLock"), icon: Lock },
    ]},
    { title: t("navTelecomGroup"), items: [
      { to: "/telecom", label: t("navMobile"), icon: PhoneCall },
      { to: "/second-line", label: t("navSecondLine"), icon: PhoneForwarded },
      { to: "/syncpower", label: t("navSyncPower"), icon: Radio },
      { to: "/webshop", label: t("navWebShop"), icon: ShoppingBag },
      { to: "/orders", label: t("navOrders"), icon: ClipboardList },
    ]},
    { title: t("navFamilyGroup"), items: [
      { to: "/family", label: t("navFamily"), icon: Users },
      { to: "/parent", label: t("navParent"), icon: Eye },
    ]},
    { title: t("navDiscoverGroup"), items: [
      { to: "/discover", label: "CyberDiscovery Browse", icon: Globe },
    ]},
    { title: t("navHelpGroup"), items: [
      { to: "/assistant", label: t("navAssistant"), icon: Bot },
      { to: "/news", label: t("navNews"), icon: Newspaper },
      { to: "/faq", label: t("navFaq"), icon: HelpCircle },
      { to: "/updates", label: t("navBusinessUpdates"), icon: UploadCloud },
      { to: "/codes", label: t("navHiddenCodes"), icon: KeyRound },
      { to: "/device", label: t("deviceInfo"), icon: Smartphone },
      { to: "/profile", label: t("profile"), icon: User },
      { to: "/pricing", label: t("pricing"), icon: CreditCard },
      { to: "/settings", label: t("settings"), icon: Settings },
      { to: "/contact", label: t("contact"), icon: Mail },
      { to: "/terms", label: t("terms"), icon: FileText },
      { to: "/legal", label: "Legal & Compliance Hub", icon: ShieldCheck },
    ]},
  ];

  // Role-gated navigation: employees/children get the dedicated SyncPower Mobile
  // shortcut (dialer/SMS/history) without supervisor or system modules.
  const ROLE_NAV = {
    business_admin: null,
    employee: ["/dashboard", "/mobile", "/profile", "/contact", "/news", "/faq", "/updates"],
    child: ["/dashboard", "/mobile", "/profile", "/news", "/faq"],
    home_user: ["/dashboard", "/vpn", "/antivirus", "/discover", "/device", "/telecom", "/webshop", "/orders", "/diagnostics", "/assistant", "/mobile", "/second-line", "/profile", "/pricing", "/settings", "/contact", "/terms", "/legal", "/family", "/parent", "/home-network", "/news", "/faq", "/codes", "/lost-phone", "/remote", "/cloud-protection", "/protected-lock", "/syncpower", "/updates", "/business-admin", "/family-admin"],
  };
  const allowed = ROLE_NAV[accountRole] ?? ROLE_NAV.home_user;

  const handleAdminUnlock = () => {
    // Secret: typing the admin PIN in the "App Version" area opens admin
    if (pinInput === "6913102") {
      setPinError(false);
      setPinInput("");
      setShowAdminUnlock(false);
      navigate("/admin");
    } else {
      setPinError(true);
    }
  };

  const handleLogout = async () => {
    // Alert wylogowania — zanim sesja zgaśnie.
    try {
      await base44.functions.invoke("sendLoginAlert", {
        event_type: "logout",
        platform: navigator.platform || "unknown",
        userAgent: navigator.userAgent || "",
        language: navigator.language || "",
        screen: `${window.screen?.width || 0}x${window.screen?.height || 0}`,
        tz: Intl.DateTimeFormat().resolvedOptions().timeZone || "",
      });
    } catch (_) {}
    sessionStorage.removeItem("cs_login_alert_sent");
    try {
      await base44.auth.logout();
    } catch (e) {}
    window.location.href = "/login";
  };

  const isActive = (path) => location.pathname === path;

  return (
    <RefreshProvider>
    <AppNotifier />
    <StealthMode />
    <div className="min-h-[100dvh] bg-[#080c14] text-slate-100 flex">
      {activeCall.status === 'active' && <CallOverlay call={activeCall} onAction={handleCallAction} />}
      {/* Sidebar - fully hidable */}
      {sidebarVisible && (
        <aside
          className={`fixed lg:static inset-y-0 left-0 z-50 ${desktopExpanded ? 'w-72' : 'w-20'} bg-[#0a0f1c] border-r border-slate-800/60 transform transition-all duration-300 ${
            sidebarOpen ? "translate-x-0" : "-translate-x-full lg:translate-x-0"
          } flex flex-col`}
        >
          {/* Logo / Header */}
          <div className="p-6 border-b border-slate-800/60 flex items-center justify-between">
            <Link to="/dashboard" className="flex items-center gap-3 overflow-hidden" onClick={() => setSidebarOpen(false)}>
              <div className="relative shrink-0">
                <div className="w-11 h-11 rounded-xl bg-gradient-to-br from-cyan-400 to-blue-600 flex items-center justify-center shadow-lg shadow-cyan-500/20">
                  <Shield className="w-6 h-6 text-white" />
                </div>
                <div className="absolute -bottom-0.5 -right-0.5 w-3.5 h-3.5 bg-emerald-400 rounded-full border-2 border-[#0a0f1c]" />
              </div>
              {desktopExpanded && (
                <div className="whitespace-nowrap">
                  <h1 className="font-bold text-base leading-tight">SyncPower</h1>
                  <p className="text-xs text-cyan-400 leading-tight">{accountRole === "business_admin" || accountRole === "employee" ? "CyberSentry Business" : "CyberSentry"}</p>
                </div>
              )}
            </Link>
            <div className="flex gap-1">
              <button onClick={() => setDesktopExpanded(!desktopExpanded)} className="hidden lg:block p-1.5 rounded hover:bg-slate-800">
                <Menu className="w-4 h-4 text-slate-400" />
              </button>
              <button onClick={() => setSidebarVisible(false)} className="flex items-center gap-1 p-1.5 rounded hover:bg-slate-800 text-xs text-slate-400">
                <ChevronRight className="w-4 h-4 rotate-180" />
                <span className="hidden sm:inline">Ukryj</span>
              </button>
            </div>
          </div>

        {/* Nav */}
        <nav className="flex-1 overflow-y-auto py-4 px-3 space-y-1">
          {navGroups.map((g, gi) => {
            const items = (allowed === null ? g.items : g.items.filter((i) => allowed.includes(i.to)))
              .filter((i) => i.to !== "/business-admin" || adminPanelUnlocked);
            if (items.length === 0) return null;
            return (
              <div key={gi} className="space-y-1">
                {g.title && <p className="px-3 pt-3 pb-1 text-[10px] uppercase tracking-wider text-slate-600 font-semibold">{g.title}</p>}
                {items.map((item) => {
                  const Icon = item.icon;
                  return (
                    <Link
                      key={item.to}
                      to={item.to}
                      onClick={() => setSidebarOpen(false)}
                      className={`flex items-center ${desktopExpanded ? 'gap-3 px-3' : 'justify-center px-0'} py-2.5 rounded-lg text-sm transition-all ${
                        isActive(item.to)
                          ? "bg-cyan-500/10 text-cyan-400 border border-cyan-500/20"
                          : "text-slate-400 hover:text-slate-200 hover:bg-slate-800/40"
                      }`}
                      title={!desktopExpanded ? item.label : undefined}
                    >
                      <Icon className="w-4.5 h-4.5 shrink-0" style={{ width: 18, height: 18 }} />
                      {desktopExpanded && <span>{item.label}</span>}
                      {desktopExpanded && isActive(item.to) && <ChevronRight className="w-4 h-4 ml-auto" />}
                    </Link>
                  );
                })}
              </div>
            );
          })}

          {/* Hidden admin trigger */}
          <button
            onClick={() => setShowAdminUnlock(true)}
            className={`w-full flex items-center ${desktopExpanded ? 'gap-3 px-3' : 'justify-center'} py-2.5 rounded-lg text-sm text-slate-600 hover:text-slate-400 hover:bg-slate-800/40 transition-all mt-4`}
            title={!desktopExpanded ? t("appVersion") : undefined}
          >
            <Lock className="w-4.5 h-4.5 shrink-0" style={{ width: 18, height: 18 }} />
            {desktopExpanded && <span>{t("appVersion")}</span>}
          </button>
        </nav>

        {/* Footer */}
        <div className="p-4 border-t border-slate-800/60 space-y-3">
          {desktopExpanded && (
            <div className="px-3 py-2 rounded-lg bg-slate-800/30 border border-slate-800">
              <p className="text-xs text-slate-500">App Version</p>
              <p className="text-xs text-cyan-400 font-mono">{APP_VERSION}</p>
            </div>
          )}
          <button
            onClick={() => setShowSupportModal(true)}
            className={`w-full flex items-center ${desktopExpanded ? 'gap-3 px-3' : 'justify-center'} py-2.5 rounded-lg text-sm text-cyan-400 hover:bg-cyan-500/10 transition-all`}
            title={!desktopExpanded ? "Support & Inbox" : undefined}
          >
            <Mail className="w-4.5 h-4.5 shrink-0" style={{ width: 18, height: 18 }} />
            {desktopExpanded && <span>Support & Inbox</span>}
          </button>
          <button
            onClick={handleLogout}
            className={`w-full flex items-center ${desktopExpanded ? 'gap-3 px-3' : 'justify-center'} py-2.5 rounded-lg text-sm text-slate-400 hover:text-red-400 hover:bg-red-500/10 transition-all`}
            title={!desktopExpanded ? t("logout") : undefined}
          >
            <LogOut className="w-4.5 h-4.5 shrink-0" style={{ width: 18, height: 18 }} />
            {desktopExpanded && <span>{t("logout")}</span>}
          </button>
          {desktopExpanded && <p className="text-center text-xs text-slate-600">{t("poweredBy")}</p>}
        </div>
      </aside>
      )}

      {/* Overlay */}
      {sidebarOpen && (
        <div className="fixed inset-0 bg-black/60 z-40 lg:hidden" onClick={() => setSidebarOpen(false)} />
      )}

      {/* Open Sidebar Button (visible only when hidden) */}
      {!sidebarVisible && (
        <button 
          onClick={() => setSidebarVisible(true)}
          className="fixed top-4 left-4 z-50 p-2 rounded-lg bg-[#0a0f1c] border border-slate-800 text-slate-400 hover:text-cyan-400"
        >
          <ChevronRight className="w-5 h-5" />
        </button>
      )}

      {/* Main */}
      <div className="flex-1 flex flex-col min-w-0 relative">
        {/* Mobile header */}
        <header
          className="lg:hidden flex items-center gap-2 p-4 bg-[#0a0f1c] border-b border-slate-800/60 sticky top-0 z-30"
          style={{ paddingTop: "max(env(safe-area-inset-top), 1rem)" }}
        >
          <button
            onClick={() => setSidebarOpen(true)}
            aria-label="Open menu"
            className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-300 hover:bg-slate-800/60 focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400"
          >
            <Menu className="w-6 h-6" />
          </button>
          {isRoot ? (
            <div className="flex items-center gap-2">
              <Shield className="w-5 h-5 text-cyan-400" />
              <span className="font-bold text-sm">CyberSentry</span>
            </div>
          ) : (
            <BackButton />
          )}
          <div className="ml-auto w-6" />
        </header>

        <main className="flex-1 min-h-0">
          <PullToRefresh>
            <div key={location.pathname} className={`page-transition ${navType === "POP" ? "page-pop" : "page-push"} min-h-full`}>
              <Outlet />
            </div>
          </PullToRefresh>
        </main>
      </div>

      <ScrollAssistant />
      <BottomNav />

      {/* Admin unlock modal */}
      {showAdminUnlock && (
        <div className="fixed inset-0 bg-black/80 z-[60] flex items-center justify-center p-4" onClick={() => setShowAdminUnlock(false)}>
          <div className="bg-[#0a0f1c] border border-slate-800 rounded-2xl p-6 max-w-sm w-full" onClick={(e) => e.stopPropagation()}>
            <div className="text-center mb-4">
              <Lock className="w-10 h-10 text-cyan-400 mx-auto mb-2" />
              <h3 className="font-bold text-lg">{t("enterAdminPin")}</h3>
              <p className="text-xs text-slate-500 mt-1">{t("appVersion")}</p>
            </div>
            <input
              type="password"
              value={pinInput}
              onChange={(e) => { setPinInput(e.target.value); setPinError(false); }}
              onKeyDown={(e) => e.key === "Enter" && handleAdminUnlock()}
              placeholder={t("enterCode")}
              className={`w-full bg-slate-900 border rounded-lg px-4 py-3 text-center text-lg font-mono tracking-widest focus:outline-none transition-colors ${
                pinError ? "border-red-500" : "border-slate-700 focus:border-cyan-500"
              }`}
              autoFocus
            />
            {pinError && <p className="text-red-400 text-xs mt-2 text-center">{t("wrongPin")}</p>}
            <div className="flex gap-3 mt-4">
              <button onClick={() => setShowAdminUnlock(false)} className="flex-1 py-2.5 rounded-lg border border-slate-700 text-slate-400 text-sm hover:bg-slate-800">
                {t("cancel")}
              </button>
              <button onClick={handleAdminUnlock} className="flex-1 py-2.5 rounded-lg bg-cyan-500 text-white text-sm font-medium hover:bg-cyan-400">
                {t("unlock")}
              </button>
            </div>
          </div>
        </div>
      )}

      <SupportInboxModal isOpen={showSupportModal} onClose={() => setShowSupportModal(false)} />
    </div>
    </RefreshProvider>
  );
}
