import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { useLanguage } from "@/lib/LanguageContext";
import { UploadCloud, Smartphone, RefreshCw, Loader2 } from "lucide-react";
import BusinessUpdateCreator from "@/components/updates/BusinessUpdateCreator";
import BusinessUpdateList from "@/components/updates/BusinessUpdateList";

export default function BusinessUpdates() {
  const { t } = useLanguage();
  const [profile, setProfile] = useState(null);
  const [devices, setDevices] = useState([]);
  const [profiles, setProfiles] = useState([]);
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => { load(); }, []);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const profs = await base44.entities.UserProfile.filter({ email: me.email });
      const p = profs[0];
      setProfile(p);
      if (!p) return;
      const isBusiness = p.is_company || p.package_tier === "business" || p.account_role === "business_admin" || p.account_role === "employee";
      if (!isBusiness) return;
      const devs = await base44.entities.Device.filter({ profile_id: p.id });
      setDevices(devs);
      try {
        const allProfs = await base44.entities.UserProfile.list("-created_date", 100);
        setProfiles(allProfs);
      } catch (_) {}
      const bizId = p.business_id || p.id || "business";
      const all = await base44.entities.UpdateTask.list("-created_date", 100);
      setTasks(all.filter((tk) => tk.business_id === bizId || tk.created_by_id === me.id));
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="flex items-center justify-center h-full min-h-[60vh]"><Loader2 className="w-7 h-7 text-cyan-400 animate-spin" /></div>;
  }

  const isBusiness = profile?.is_company || profile?.package_tier === "business" || profile?.account_role === "business_admin" || profile?.account_role === "employee";

  if (!isBusiness) {
    return (
      <div className="p-6 max-w-3xl mx-auto">
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-10 text-center">
          <UploadCloud className="w-10 h-10 text-slate-600 mx-auto mb-3" />
          <p className="text-sm text-slate-400">Ten panel jest dostępny tylko dla kont firmowych.</p>
        </div>
      </div>
    );
  }

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6 pb-24">
      <div className="flex items-center justify-between flex-wrap gap-3">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2"><UploadCloud className="w-6 h-6 text-cyan-400" /> Aktualizacje firmowe</h1>
          <p className="text-slate-400 text-sm">Wgraj pakiet i zaktualizuj urządzenia lub aplikacje firmowe. Aktualizacja nie dotyczy aplikacji CyberSentry.</p>
        </div>
        <button onClick={load} className="min-h-[44px] px-3 rounded-lg border border-slate-700 text-slate-300 text-sm flex items-center gap-1.5"><RefreshCw className="w-4 h-4" /> Odśwież</button>
      </div>

      <BusinessUpdateCreator profile={profile} devices={devices} onCreated={load} />

      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold text-sm mb-3 flex items-center gap-2"><Smartphone className="w-4 h-4 text-cyan-400" /> Zadania aktualizacji ({tasks.length})</h3>
        <BusinessUpdateList tasks={tasks} devices={devices} profiles={profiles} reload={load} />
      </div>
    </div>
  );
}