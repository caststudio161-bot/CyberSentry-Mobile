import React, { useState, useEffect, useCallback } from "react";
import { PhoneForwarded, Phone, MessageSquare, Users } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { ensureWelcomeBonus } from "@/lib/wallet";
import { useRefresh } from "@/lib/refreshContext";
import { toast } from "@/components/ui/use-toast";
import { audioSynth } from "@/lib/audioSynth";
import NetworkStatusBar from "@/components/NetworkStatusBar";
import NumberPicker from "@/components/secondline/NumberPicker";
import SecondLineDialer from "@/components/secondline/SecondLineDialer";
import SecondLineSms from "@/components/secondline/SecondLineSms";
import SecondLineContacts from "@/components/secondline/SecondLineContacts";
import NumberManager from "@/components/secondline/NumberManager";

const REGISTRATION_FEE = 5;

export default function SecondLine() {
  const [profile, setProfile] = useState(null);
  const [secondNumber, setSecondNumber] = useState(null);
  const [balance, setBalance] = useState(0);
  const [loading, setLoading] = useState(true);
  const [subTab, setSubTab] = useState("dialer");
  const [dialInput, setDialInput] = useState("");
  const { setRefreshHandler } = useRefresh();

  const load = useCallback(async () => {
    if (!profile?.id) return;
    try {
      const nums = await base44.entities.PhoneNumber.filter({ profile_id: profile.id, line_role: "second" });
      setSecondNumber(nums[0] || null);
      setBalance(profile.mobile_credits || 0);
    } catch (e) {}
  }, [profile?.id]);

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const profs = await base44.entities.UserProfile.filter({ email: me.email });
        if (profs[0]) {
          let p = profs[0];
          p = await ensureWelcomeBonus(base44, p);
          setProfile(p);
          setBalance(p.mobile_credits || 0);
        }
      } catch (e) {}
      setLoading(false);
    })();
  }, []);

  useEffect(() => { if (profile?.id) load(); }, [profile?.id, load]);
  useEffect(() => { setRefreshHandler(load); return () => setRefreshHandler(null); }, [setRefreshHandler, load]);

// ... inside SecondLine.jsx ...
  const handleProvision = async (prefix, type = 'mobile') => {
    if ((profile.mobile_credits || 0) < REGISTRATION_FEE) {
      toast({ title: "Brak środków na rejestrację", description: `Wymagane ${REGISTRATION_FEE} creditów.`, variant: "destructive" });
      return null;
    }
    try {
      // Use the newly mocked reserveLandline or the existing reserveNumbers
      const functionName = type === 'landline' ? 'reserveLandline' : 'syncpowerReserveNumbers';
      const res = await base44.functions.invoke(functionName, { mode: "reserve", profile_id: profile.id, type });
      
      // ... rest of the logic ...
      const num = res.number || res.numbers?.[0];
      // ...
    } catch (e) {
      // ...
    }
  };
// ... rest of the component ...

  if (loading) {
    return <div className="flex items-center justify-center h-full min-h-[60vh]"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>;
  }
  if (!profile) {
    return <div className="p-6 text-center text-slate-400">Profil wymagany do aktywacji drugiej linii.</div>;
  }

  const subTabs = [
    { id: "dialer", label: "Dialer", icon: Phone },
    { id: "sms", label: "SMS", icon: MessageSquare },
    { id: "contacts", label: "Kontakty", icon: Users },
  ];

  return (
    <div className="p-6 max-w-3xl mx-auto space-y-5">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><PhoneForwarded className="w-6 h-6 text-cyan-400" />Second Phone Line</h1>
        <p className="text-slate-400 text-sm">Wirtualny drugi numer w telefonie — równolegle do głównej karty SIM (VoIP/WebRTC).</p>
      </div>

      <NetworkStatusBar profile={profile} balance={balance} activeNumber={secondNumber?.phone_number} secondLine />

      <NumberManager profile={profile} onChanged={load} />

      {!secondNumber ? (
        <NumberPicker onProvision={handleProvision} balance={balance} fee={REGISTRATION_FEE} />
      ) : (
        <>
          <div className="rounded-xl border border-cyan-500/30 bg-cyan-500/5 p-4 flex items-center justify-between">
            <div>
              <p className="text-xs text-slate-400">Aktywny drugi numer (E.164)</p>
              <p className="text-lg font-mono font-bold text-cyan-400">{secondNumber.phone_number}</p>
            </div>
            <span className="text-xs px-2 py-1 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/30">Registered · VoIP</span>
          </div>

          <div className="flex gap-2">
            {subTabs.map((s) => {
              const Icon = s.icon;
              return (
                <button key={s.id} onClick={() => { setSubTab(s.id); audioSynth.playTone(650, "sine", 0.05); }} className={`flex-1 flex items-center justify-center gap-1.5 py-2.5 rounded-xl text-xs font-bold transition ${subTab === s.id ? "bg-gradient-to-r from-cyan-500 to-blue-600 text-white" : "bg-slate-900 text-slate-300 border border-slate-800"}`}>
                  <Icon className="w-3.5 h-3.5" /> {s.label}
                </button>
              );
            })}
          </div>

          {subTab === "dialer" && <SecondLineDialer profile={profile} secondNumber={secondNumber} balance={balance} setBalance={setBalance} dialInput={dialInput} setDialInput={setDialInput} />}
          {subTab === "sms" && <SecondLineSms profile={profile} secondNumber={secondNumber} balance={balance} setBalance={setBalance} />}
          {subTab === "contacts" && <SecondLineContacts profile={profile} secondNumber={secondNumber} dialInput={dialInput} setDialInput={setDialInput} setSubTab={setSubTab} />}
        </>
      )}
    </div>
  );
}