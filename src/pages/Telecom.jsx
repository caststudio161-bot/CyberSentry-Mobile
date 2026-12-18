import React, { useState, useEffect } from "react";
import { PhoneCall, Phone, MessageSquare, UserPlus, Smartphone, Wifi, Copy, Loader2 } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { rpGet } from "@/lib/resellportal";
import TelecomDialer from "@/components/telecom/TelecomDialer";
import TelecomSms from "@/components/telecom/TelecomSms";
import TelecomContacts from "@/components/telecom/TelecomContacts";
import TelecomEsims from "@/components/telecom/TelecomEsims";

const SIP = { server: "sip.syncpower.net:5060", codecs: "Opus, G.711a" };
const APN = { name: "syncpower.net", roaming: "Enabled", ip: "IPv4/IPv6" };

export default function Telecom() {
  const [profile, setProfile] = useState(null);
  const [activeNumber, setActiveNumber] = useState(null);
  const [tab, setTab] = useState("dialer");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const ps = await base44.entities.UserProfile.filter({ email: me.email });
        setProfile(ps.length ? ps[0] : { id: me.id, package_tier: "free" });
        const r = await rpGet("/services");
        if (r.ok) {
          const did = (r.data?.services || []).find((s) => (s.type || "").toLowerCase().includes("phone") || s.number);
          if (did?.number) setActiveNumber(did.number);
        }
      } catch (e) {}
      setLoading(false);
    })();
  }, []);

  const copy = (t) => { try { navigator.clipboard?.writeText(t); } catch (e) {} };

  if (loading) return <div className="flex items-center justify-center h-full min-h-[60vh]"><Loader2 className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>;

  const tabs = [
    { id: "dialer", label: "Dialer", icon: Phone },
    { id: "sms", label: "SMS / MMS", icon: MessageSquare },
    { id: "contacts", label: "Contacts", icon: UserPlus },
    { id: "esim", label: "eSIM", icon: Smartphone },
  ];

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-5">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><PhoneCall className="w-6 h-6 text-cyan-400" /> SyncPower Mobile</h1>
        <p className="text-slate-400 text-sm">Telecom Center — eSIM, DID, SIP/VoIP, SMS/MMS. Numbers ordered & generated from the ResellPortal API.</p>
      </div>

      <div className="flex flex-wrap gap-2">
        {tabs.map((t) => {
          const Icon = t.icon;
          return <button key={t.id} onClick={() => setTab(t.id)} className={`flex items-center gap-2 px-3.5 py-2 min-h-[44px] rounded-xl text-xs font-bold transition ${tab === t.id ? "bg-gradient-to-r from-cyan-500 to-blue-600 text-slate-950" : "bg-slate-950 text-slate-300 border border-slate-800 hover:border-slate-700"}`}><Icon className="w-3.5 h-3.5" /> {t.label}</button>;
        })}
      </div>

      {tab === "dialer" && <TelecomDialer profile={profile} activeNumber={activeNumber} />}
      {tab === "sms" && <TelecomSms profile={profile} activeNumber={activeNumber} />}
      {tab === "contacts" && <TelecomContacts profile={profile} activeNumber={activeNumber} />}
      {tab === "esim" && <TelecomEsims profile={profile} />}

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
          <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Wifi className="w-5 h-5 text-cyan-400" /> APN</h3>
          <div className="space-y-1.5 text-sm">
            <CfgRow k="APN" v={APN.name} onCopy={() => copy(APN.name)} />
            <CfgRow k="Roaming" v={APN.roaming} />
            <CfgRow k="IP" v={APN.ip} />
          </div>
        </div>
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
          <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><PhoneCall className="w-5 h-5 text-cyan-400" /> SIP</h3>
          <div className="space-y-1.5 text-sm">
            <CfgRow k="Server" v={SIP.server} onCopy={() => copy(SIP.server)} />
            <CfgRow k="Codecs" v={SIP.codecs} onCopy={() => copy(SIP.codecs)} />
            <CfgRow k="Transport" v="UDP / TLS" />
          </div>
        </div>
      </div>
    </div>
  );
}

function CfgRow({ k, v, onCopy }) {
  return <div className="flex items-center justify-between py-1.5 border-b border-slate-800/60 last:border-0"><span className="text-slate-500">{k}</span><span className="flex items-center gap-2 font-mono text-slate-200">{v}{onCopy && <button onClick={onCopy} className="text-slate-500 hover:text-cyan-400"><Copy className="w-3.5 h-3.5" /></button>}</span></div>;
}