import React, { useRef, useEffect } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { LayoutDashboard, Wifi, Bug, PhoneCall, User } from "lucide-react";
import { useLanguage } from "@/lib/LanguageContext";

const TABS = [
  { to: "/dashboard", labelKey: "dashboard", icon: LayoutDashboard },
  { to: "/vpn", labelKey: "vpn", icon: Wifi },
  { to: "/antivirus", labelKey: "antivirus", icon: Bug },
  { to: "/telecom", labelKey: "navMobile", icon: PhoneCall },
  { to: "/profile", labelKey: "profile", icon: User },
];

// Find the tab that owns a path (root, or a child route nested under it).
const ownerOf = (pathname) =>
  TABS.find((t) => pathname === t.to || pathname.startsWith(t.to + "/"));

export default function BottomNav() {
  const { t } = useLanguage();
  const { pathname } = useLocation();
  const navigate = useNavigate();
  const lastVisited = useRef({});

  useEffect(() => {
    const owner = ownerOf(pathname);
    if (owner) lastVisited.current[owner.to] = pathname;
  }, [pathname]);

  return (
    <nav
      aria-label="Primary"
      className="lg:hidden fixed bottom-0 inset-x-0 z-40 bg-[#0a0f1c]/95 backdrop-blur border-t border-slate-800/60 flex items-stretch"
      style={{ paddingBottom: "env(safe-area-inset-bottom)" }}
    >
      {TABS.map((tab) => {
        const active = pathname === tab.to;
        const Icon = tab.icon;
        const label = t(tab.labelKey);
        return (
          <Link
            key={tab.to}
            to={tab.to}
            aria-label={label}
            aria-current={active ? "page" : undefined}
            onClick={(e) => {
              if (active) {
                if (pathname !== tab.to) {
                  e.preventDefault();
                  navigate(tab.to, { replace: true });
                }
                window.scrollTo({ top: 0, behavior: "smooth" });
              } else {
                const restore = lastVisited.current[tab.to];
                if (restore && restore !== tab.to) {
                  e.preventDefault();
                  navigate(restore);
                }
              }
            }}
            className={`flex-1 flex flex-col items-center justify-center gap-1 min-h-[56px] text-sm transition-colors focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400 ${
              active ? "text-cyan-400" : "text-slate-500 hover:text-slate-300"
            }`}
          >
            <Icon className="w-5 h-5" />
            <span className="text-sm leading-none">{label}</span>
          </Link>
        );
      })}
    </nav>
  );
}