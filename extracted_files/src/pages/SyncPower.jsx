import React, { useState, useEffect, useCallback } from "react";
import { Radio } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { useRefresh } from "@/lib/refreshContext";
import NumberGenerator from "@/components/syncpower/NumberGenerator";
import PremiumPools from "@/components/syncpower/PremiumPools";
import DelegationPanel from "@/components/syncpower/DelegationPanel";

export default function SyncPower() {
  const [profile, setProfile] = useState(null);
  const [numbers, setNumbers] = useState([]);
  const [reservations, setReservations] = useState([]);
  const [loading, setLoading] = useState(true);
  const { setRefreshHandler } = useRefresh();

  const load = useCallback(async () => {
    if (!profile?.id) return;
    try {
      const nums = await base44.entities.PhoneNumber.filter({ profile_id: profile.id }, "-created_date", 100);
      setNumbers(nums);
      const res = await base44.entities.NumberReservation.filter({ business_id: profile.id }, "-created_date", 50);
      setReservations(res);
    } catch (e) { console.error(e); }
  }, [profile?.id]);

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const profs = await base44.entities.UserProfile.filter({ email: me.email });
        if (profs[0]) setProfile(profs[0]);
      } catch (e) {}
      setLoading(false);
    })();
  }, []);

  useEffect(() => { if (profile?.id) load(); }, [profile?.id, load]);
  useEffect(() => { setRefreshHandler(load); return () => setRefreshHandler(null); }, [setRefreshHandler, load]);

  const handleReserve = async (payload) => {
    const res = await base44.functions.invoke("syncpowerReserveNumbers", { ...payload, profile_id: profile.id, business_id: profile.id });
    return res?.data;
  };

  if (loading) {
    return <div className="flex items-center justify-center h-full min-h-[60vh]"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>;
  }
  if (!profile) {
    return <div className="p-6 text-center text-slate-400">Profil biznesowy wymagany do konsoli operatora.</div>;
  }

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><Radio className="w-6 h-6 text-cyan-400" />SyncPower Mobile Operator</h1>
        <p className="text-slate-400 text-sm">White-label eSIM/VoIP — generator numerów, pule premium (PBX), delegowanie multi-agent.</p>
      </div>
      <NumberGenerator onReserve={handleReserve} />
      <PremiumPools reservations={reservations} numbers={numbers} />
      <DelegationPanel numbers={numbers} />
    </div>
  );
}