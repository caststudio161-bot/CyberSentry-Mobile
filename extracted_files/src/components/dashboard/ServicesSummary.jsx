import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import { Bug, Wifi, Globe, Activity, AlertTriangle, Zap, Users, PhoneCall, Smartphone, Lock, ShieldCheck, ScanLine, Signal } from "lucide-react";

// Visual summary of ALL services at the top of the Dashboard: a compact grid
// of protection/feature status + an active eSIM card when an eSIM was purchased
// in the app (PhoneNumber with an activation_code). The detailed cards stay
// below — this is the at-a-glance overview the user asked for.
export default function ServicesSummary({ profile, protections }) {
  const [esim, setEsim] = useState(null);
  const [numCount, setNumCount] = useState(0);

  useEffect(() => {
    if (!profile?.id) return;
    (async () => {
      try {
        const nums = await base44.entities.PhoneNumber.filter({ profile_id: profile.id });
        setNumCount(nums.length);
        const e = nums.find((n) => n.activation_code || n.esim_slot) || nums.find((n) => n.is_active);
        if (e && (e.activation_code || e.esim_slot)) setEsim(e);
      } catch (_) {}
    })();
  }, [profile?.id]);

  const services = [
    { key: "antivirus", label: "Antivirus", icon: Bug, on: protections?.antivirus, to: "/antivirus" },
    { key: "vpn", label: "VPN", icon: Wifi, on: protections?.vpn, to: "/vpn" },
    { key: "wifi", label: "WiFi", icon: Globe, on: protections?.wifi, to: "/vpn" },
    { key: "dns", label: "DNS", icon: Activity, on: protections?.dns, to: "/antivirus" },
    { key: "spam", label: "Spam", icon: AlertTriangle, on: protections?.spam, to: "/antivirus" },
    { key: "antiSpy", label: "Anti-Spy", icon: Zap, on: protections?.antiSpy, to: "/antivirus" },
    { key: "family", label: "Family", icon: Users, on: true, to: "/family" },
    { key: "parent", label: "Parent", icon: ShieldCheck, on: true, to: "/parent" },
    { key: "telecom", label: "Telecom", icon: PhoneCall, on: numCount > 0, to: "/telecom" },
    { key: "mobile", label: "Mobile", icon: Smartphone, on: true, to: "/mobile" },
    { key: "vault", label: "Vault", icon: Lock, on: true, to: "/profile" },
    { key: "diag", label: "Diagnostics", icon: ScanLine, on: true, to: "/diagnostics" },
  ];
  const activeCount = services.filter((s) => s.on).length;

  return (
    <div className="rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-5">
      <div className="flex items-center justify-between mb-3">
        <h2 className="font-bold text-sm flex items-center gap-2"><ShieldCheck className="w-5 h-5 text-cyan-400" /> Podsumowanie usług</h2>
        <span className="text-[11px] text-slate-400">{activeCount}/{services.length} aktywnych</span>
      </div>
      <div className="grid grid-cols-3 sm:grid-cols-4 lg:grid-cols-6 gap-2.5">
        {services.map((s) => {
          const Icon = s.icon;
          return (
            <Link key={s.key} to={s.to} className={`flex flex-col items-center justify-center gap-1.5 p-3 rounded-xl border transition ${s.on ? "bg-cyan-500/5 border-cyan-500/20" : "bg-slate-950/40 border-slate-800"}`}>
              <div className={`w-9 h-9 rounded-lg flex items-center justify-center ${s.on ? "bg-cyan-500/10 text-cyan-400" : "bg-slate-800/60 text-slate-500"}`}>
                <Icon className="w-5 h-5" />
              </div>
              <span className={`text-[11px] ${s.on ? "text-slate-200" : "text-slate-500"}`}>{s.label}</span>
              <span className={`w-1.5 h-1.5 rounded-full ${s.on ? "bg-emerald-400" : "bg-slate-600"}`} />
            </Link>
          );
        })}
      </div>

      {esim && (
        <div className="mt-4 rounded-xl bg-cyan-500/5 border border-cyan-500/20 p-4">
          <div className="flex items-center gap-2 mb-2">
            <Signal className="w-4 h-4 text-cyan-400" />
            <h3 className="font-semibold text-sm">Aktywny eSIM</h3>
            <span className="ml-auto text-[10px] px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400">zainstalowany</span>
          </div>
          <div className="grid grid-cols-2 gap-3 text-xs">
            <Field label="Numer" value={esim.phone_number || "—"} />
            <Field label="Etykieta" value={esim.label || "—"} />
            <Field label="ICCID" value={esim.iccid || "—"} mono />
            <Field label="Operator" value={esim.carrier || "SyncPower Mobile"} />
          </div>
          {esim.activation_code && (
            <div className="mt-3">
              <p className="text-[10px] text-slate-500 mb-1">Kod aktywacyjny LPA (można skopiować)</p>
              <code className="block w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-cyan-400 font-mono text-[11px] break-all select-text">{esim.activation_code}</code>
            </div>
          )}
        </div>
      )}
    </div>
  );
}

function Field({ label, value, mono }) {
  return (
    <div>
      <p className="text-[10px] text-slate-500">{label}</p>
      <p className={`text-slate-200 truncate ${mono ? "font-mono" : ""}`}>{value}</p>
    </div>
  );
}