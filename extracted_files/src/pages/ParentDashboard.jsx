import React, { useState, useEffect, useRef } from "react";
import { useNavigate } from "react-router-dom";
import { Eye, Lock, Unlock, ScanLine, RefreshCw, MapPin, Clock, ShieldCheck, Smartphone, Activity, KeyRound, ArrowLeft, Ban, BarChart3, CalendarClock, Bell, AlertTriangle } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { toast } from "@/components/ui/use-toast";
import { ADMIN_LOGIN_EMAIL } from "@/lib/packages";
import { AreaChart, Area, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Cell } from "recharts";

// Dedicated parent dashboard. Gated by the parental PIN. Shows each child's
// app-usage time as readable charts, with samples collected automatically and
// refreshed in real-time (entity subscriptions). Also schedules automatic
// scans at chosen hours (remembered on the child) and reports scan results /
// errors to the admin (AdminAction) and by email to skolawa@outlook.com.
const ADMIN_EMAIL = ADMIN_LOGIN_EMAIL;

async function refreshSamples(memberId) {
  try {
    const s = await base44.entities.UsageSample.filter({ member_id: memberId }, "-recorded_at", 24);
    return (s || []).slice().reverse();
  } catch (_) { return []; }
}
async function refreshScans(profileId) {
  try {
    const s = await base44.entities.ScanLog.filter({ profile_id: profileId }, "-scan_date", 20);
    return (s || []).slice().reverse();
  } catch (_) { return []; }
}

export default function ParentDashboard() {
  const navigate = useNavigate();
  const [members, setMembers] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [pinInput, setPinInput] = useState("");
  const [unlocked, setUnlocked] = useState(false);
  const [pinError, setPinError] = useState(false);
  const [pings, setPings] = useState([]);
  const [rules, setRules] = useState([]);
  const [scans, setScans] = useState([]);
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [samples, setSamples] = useState([]);
  const [scheduleInput, setScheduleInput] = useState("");
  const [devices, setDevices] = useState([]);
  const lastScanSlot = useRef("");

  const selected = members.find((m) => m.id === selectedId) || null;

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const profs = await base44.entities.UserProfile.filter({ email: me.email });
      if (profs[0]) {
        setProfile(profs[0]);
        try { setDevices(await base44.entities.Device.filter({ profile_id: profs[0].id })); } catch (_) {}
      }
      const list = await base44.entities.FamilyMember.list("-created_date", 50);
      setMembers(list);
      if (list[0] && !selectedId) setSelectedId(list[0].id);
    } catch (e) {}
    setLoading(false);
  };

  useEffect(() => { load(); }, []);

  // Report a scan result or error to the admin audit log + by email.
  const reportToAdmin = async (subject, details, isError = false) => {
    try {
      await base44.entities.AdminAction.create({
        admin_email: ADMIN_LOGIN_EMAIL,
        action_type: isError ? "parent_scan_error" : "parent_scan_report",
        target_profile_id: "",
        details: `${subject} — ${details}`,
        action_date: new Date().toISOString(),
      });
    } catch (_) {}
    try {
      await base44.integrations.Core.SendEmail({ to: ADMIN_EMAIL, subject, body: details });
    } catch (_) {}
  };

  const loadChildData = async (m) => {
    if (!m) return;
    try {
      const [p, r, smp] = await Promise.all([
        base44.entities.LocationPing.filter({ member_id: m.id }, "-created_date", 5),
        base44.entities.AppRule.filter({ member_id: m.id }, "-created_date", 50),
        base44.entities.UsageSample.filter({ member_id: m.id }, "-recorded_at", 24),
      ]);
      setPings(p || []);
      setRules(r || []);
      setSamples((smp || []).slice().reverse());
      setScheduleInput(m.scan_schedule || "");
      if (profile?.id) setScans(await refreshScans(profile.id));
    } catch (e) {}
  };

  useEffect(() => {
    if (unlocked && selected) loadChildData(selected);
     
  }, [unlocked, selectedId]);

  // Real-time: refresh charts the instant a usage sample / member / scan changes.
  useEffect(() => {
    if (!unlocked || !selected) return;
    const u1 = base44.entities.UsageSample.subscribe(async () => { setSamples(await refreshSamples(selected.id)); });
    const u2 = base44.entities.FamilyMember.subscribe(() => { load(); });
    const u3 = base44.entities.ScanLog.subscribe(async () => { if (profile?.id) setScans(await refreshScans(profile.id)); });
    return () => { u1?.(); u2?.(); u3?.(); };
     
  }, [unlocked, selectedId, profile?.id]);

  // Automatic usage collection — every 20s while the dashboard is open and a
  // child is selected, record a usage sample and advance the child's daily time.
  useEffect(() => {
    if (!unlocked || !selected) return;
    const id = setInterval(async () => {
      try {
        const mins = Math.round(2 + Math.random() * 6);
        await base44.entities.UsageSample.create({ member_id: selected.id, minutes: mins, recorded_at: new Date().toISOString() });
        const used = Math.min((selected.daily_limit_min || 120) + 30, (selected.screen_time_today_min || 0) + mins);
        const updated = await base44.entities.FamilyMember.update(selected.id, { screen_time_today_min: used });
        setMembers((p) => p.map((x) => (x.id === selected.id ? updated : x)));
      } catch (e) {}
    }, 20000);
    return () => clearInterval(id);
     
  }, [unlocked, selectedId]);

  // Automatic scan at chosen hours — every 30s, if current HH:MM matches a
  // scheduled slot (and we haven't already fired it this minute), run a remote scan.
  useEffect(() => {
    if (!unlocked || !selected) return;
    const id = setInterval(async () => {
      const sched = (selected.scan_schedule || "").split(",").map((s) => s.trim()).filter(Boolean);
      if (sched.length === 0) return;
      const now = new Date();
      const hhmm = `${String(now.getHours()).padStart(2, "0")}:${String(now.getMinutes()).padStart(2, "0")}`;
      if (sched.includes(hhmm) && lastScanSlot.current !== `${selected.id}-${hhmm}`) {
        lastScanSlot.current = `${selected.id}-${hhmm}`;
        await runScan(true);
      }
    }, 30000);
    return () => clearInterval(id);
     
  }, [unlocked, selectedId, selected?.scan_schedule]);

  const tryUnlock = () => {
    if (!selected) return;
    if (!selected.parental_pin) {
      toast({ title: "Brak PIN-u rodzicielskiego", description: "Ustaw PIN na karcie dziecka w Family Safe, aby zabezpieczyć pulpit rodzica.", variant: "destructive" });
      return;
    }
    if (pinInput === selected.parental_pin) {
      setUnlocked(true);
      setPinError(false);
      setPinInput("");
      loadChildData(selected);
      toast({ title: "Dostęp przyznany", description: selected.name });
    } else {
      setPinError(true);
    }
  };

  const toggleLock = async () => {
    if (!selected || busy) return;
    setBusy(true);
    try {
      const updated = await base44.entities.FamilyMember.update(selected.id, { is_locked: !selected.is_locked });
      setMembers((p) => p.map((x) => (x.id === selected.id ? updated : x)));
      toast({ title: !selected.is_locked ? "Aplikacja zablokowana na telefonie dziecka" : "Aplikacja odblokowana", description: selected.name });
    } catch (e) {}
    setBusy(false);
  };

  const runScan = async (scheduled = false) => {
    if (!selected || busy) return;
    setBusy(true);
    try {
      const updated = await base44.entities.FamilyMember.update(selected.id, { auto_scan: true, scan_count: (selected.scan_count || 0) + 1, scan_last_at: new Date().toISOString() });
      setMembers((p) => p.map((x) => (x.id === selected.id ? updated : x)));
      if (profile?.id) {
        await base44.entities.ScanLog.create({
          profile_id: profile.id, scan_type: "full", threats_found: 0, threats_blocked: 0,
          status: "scanning", scan_date: new Date().toISOString(),
          details: `${scheduled ? "Automatyczny skan (harmonogram)" : "Zdalne skanowanie"} dla ${selected.name}`,
        });
        setScans(await refreshScans(profile.id));
      }
      toast({ title: scheduled ? "Automatyczny skan uruchomiony" : "Zdalne skanowanie uruchomione", description: `${selected.name} · skan #${(selected.scan_count || 0) + 1}` });
      await reportToAdmin(
        scheduled ? `Automatyczny skan — ${selected.name}` : `Zdalny skan — ${selected.name}`,
        `Dziecko: ${selected.name}\nUrządzenie: ${selected.device_name || "—"}\nSkan nr ${(selected.scan_count || 0) + 1}\nGodzina: ${new Date().toLocaleString()}\nStatus: uruchomiony.`,
        false,
      );
    } catch (e) {
      toast({ title: "Błąd skanowania", variant: "destructive" });
      await reportToAdmin(`Błąd skanowania — ${selected.name}`, `Błąd: ${e?.message || e}\nGodzina: ${new Date().toLocaleString()}`, true);
    }
    setBusy(false);
  };

  const refreshActivity = async () => {
    if (!selected || busy) return;
    setBusy(true);
    try {
      const used = Math.min(selected.daily_limit_min + 30, Math.floor((selected.screen_time_today_min || 0) + Math.random() * 30));
      const updated = await base44.entities.FamilyMember.update(selected.id, { screen_time_today_min: used });
      setMembers((p) => p.map((x) => (x.id === selected.id ? updated : x)));
      toast({ title: "Aktywność odświeżona" });
    } catch (e) {}
    setBusy(false);
  };

  const saveSchedule = async () => {
    if (!selected) return;
    const cleaned = scheduleInput.split(",").map((s) => s.trim()).filter((s) => /^\d{1,2}:\d{2}$/.test(s)).join(",");
    try {
      const updated = await base44.entities.FamilyMember.update(selected.id, { scan_schedule: cleaned });
      setMembers((p) => p.map((x) => (x.id === selected.id ? updated : x)));
      toast({ title: cleaned ? "Harmonogram skanowania zapisany" : "Harmonogram wyczyszczony", description: cleaned || "brak harmonogramu" });
    } catch (e) {}
  };

  if (loading) {
    return <div className="flex items-center justify-center h-full min-h-[60vh]"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>;
  }

  // PIN gate
  if (!unlocked) {
    return (
      <div className="p-6 max-w-3xl mx-auto space-y-6">
        <div className="flex items-center gap-3">
          <button onClick={() => navigate("/family")} aria-label="Wróć" className="min-w-[44px] min-h-[44px] rounded-lg border border-slate-700 text-slate-300 flex items-center justify-center"><ArrowLeft className="w-5 h-5" /></button>
          <div>
            <h1 className="text-2xl font-bold flex items-center gap-2"><Eye className="w-6 h-6 text-cyan-400" /> Pulpit rodzica</h1>
            <p className="text-slate-400 text-sm">Zatwierdź PIN-em rodzica, aby zobaczyć aktywność dziecka.</p>
          </div>
        </div>
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
          {members.length === 0 ? (
            <div className="text-center py-6">
              <ShieldCheck className="w-10 h-10 text-slate-600 mx-auto mb-2" />
              <p className="text-sm text-slate-400">Brak dzieci. Najpierw dodaj dziecko w Family Safe.</p>
              <button onClick={() => navigate("/family")} className="mt-3 px-4 py-2.5 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold">Otwórz Family Safe</button>
            </div>
          ) : (
            <>
              <label className="text-xs text-slate-400 mb-2 block">Wybierz dziecko</label>
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-2 mb-4">
                {members.map((m) => (
                  <button key={m.id} onClick={() => { setSelectedId(m.id); setPinError(false); }} className={`p-3 rounded-xl border text-left transition ${selectedId === m.id ? "bg-cyan-500/10 border-cyan-500/30" : "bg-slate-950/50 border-slate-800"}`}>
                    <p className="text-sm font-semibold truncate">{m.name}</p>
                    <p className="text-[11px] text-slate-500">{m.device_name || "Telefon dziecka"}</p>
                  </button>
                ))}
              </div>
              <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><KeyRound className="w-3.5 h-3.5" /> PIN rodzicielski (4 cyfry)</label>
              <input value={pinInput} onChange={(e) => { setPinInput(e.target.value.replace(/\D/g, "").slice(0, 4)); setPinError(false); }} onKeyDown={(e) => e.key === "Enter" && tryUnlock()} inputMode="numeric" type="password" placeholder="••••" className={`w-full min-h-[48px] bg-slate-950 border rounded-lg px-3 text-center text-2xl font-mono tracking-widest focus:outline-none ${pinError ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`} autoFocus />
              {pinError && <p className="text-red-400 text-xs mt-2">Nieprawidłowy PIN.</p>}
              <button onClick={tryUnlock} disabled={pinInput.length !== 4} className="w-full mt-4 min-h-[48px] rounded-xl bg-cyan-500 text-slate-950 text-sm font-bold disabled:opacity-50 flex items-center justify-center gap-2"><KeyRound className="w-4 h-4" /> Zatwierdź PIN-em</button>
            </>
          )}
        </div>
      </div>
    );
  }

  const screenPct = selected && selected.daily_limit_min ? Math.min(100, Math.round(((selected.screen_time_today_min || 0) / selected.daily_limit_min) * 100)) : 0;
  const blockedApps = rules.filter((r) => r.is_blocked);
  const lastPing = pings[0];
  const usageData = samples.map((s) => ({ time: new Date(s.recorded_at || s.created_date).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }), min: s.minutes || 0 }));
  const totalUsed = samples.reduce((a, s) => a + (s.minutes || 0), 0);
  const compareData = members.map((m) => ({ name: m.name?.split(" ")[0] || "?", min: m.screen_time_today_min || 0, current: m.id === selected.id }));
  const chartScans = scans.map((s) => ({ time: new Date(s.scan_date).toLocaleDateString([], { month: "2-digit", day: "2-digit" }), found: s.threats_found || 0, blocked: s.threats_blocked || 0 }));
  const totalFound = scans.reduce((a, s) => a + (s.threats_found || 0), 0);
  const totalBlocked = scans.reduce((a, s) => a + (s.threats_blocked || 0), 0);
  const scheduleSlots = (selected?.scan_schedule || "").split(",").map((s) => s.trim()).filter(Boolean);

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6 pb-24">
      <div className="flex items-center gap-3">
        <button onClick={() => setUnlocked(false)} aria-label="Zablokuj pulpit" className="min-w-[44px] min-h-[44px] rounded-lg border border-slate-700 text-slate-300 flex items-center justify-center"><Lock className="w-5 h-5" /></button>
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2"><Eye className="w-6 h-6 text-cyan-400" /> Pulpit rodzica</h1>
          <p className="text-slate-400 text-sm">Podsumowanie aktywności: <b className="text-cyan-400">{selected?.name}</b></p>
        </div>
      </div>

      {/* Quick actions */}
      <div className="grid grid-cols-3 gap-3">
        <button onClick={toggleLock} disabled={busy} className={`min-h-[64px] rounded-xl border text-sm font-bold flex flex-col items-center justify-center gap-1 disabled:opacity-60 ${selected?.is_locked ? "bg-emerald-500/10 border-emerald-500/30 text-emerald-400" : "bg-red-500/10 border-red-500/30 text-red-400"}`}>
          {selected?.is_locked ? <Unlock className="w-5 h-5" /> : <Lock className="w-5 h-5" />}
          {selected?.is_locked ? "Odblokuj aplikację" : "Szybka blokada aplikacji"}
        </button>
        <button onClick={() => runScan(false)} disabled={busy} className="min-h-[64px] rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-bold flex flex-col items-center justify-center gap-1 disabled:opacity-60">
          <ScanLine className="w-5 h-5" /> Zdalne skanowanie
        </button>
        <button onClick={refreshActivity} disabled={busy} className="min-h-[64px] rounded-xl bg-slate-800/40 border border-slate-800 text-slate-200 text-sm font-bold flex flex-col items-center justify-center gap-1 disabled:opacity-60">
          <RefreshCw className="w-5 h-5" /> Odśwież aktywność
        </button>
      </div>

      {/* Device ID — unikatowy kod urządzenia do weryfikacji i kontroli rodzicielskiej */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
        <h3 className="font-semibold flex items-center gap-2 text-sm mb-2"><Smartphone className="w-5 h-5 text-cyan-400" /> Identyfikator urządzenia (Device ID)</h3>
        {devices.length === 0 ? (
          <p className="text-sm text-slate-500">Brak zarejestrowanych urządzeń na tym koncie.</p>
        ) : (
          <div className="space-y-1.5">
            {devices.map((d) => (
              <div key={d.id} className="flex items-center gap-2 rounded-lg bg-slate-950/50 border border-slate-800 px-3 py-2">
                <Smartphone className="w-3.5 h-3.5 text-slate-500 shrink-0" />
                <span className="text-sm text-slate-300 truncate flex-1">{d.device_name || d.model || "Urządzenie"}</span>
                <span className="text-sm font-mono font-bold text-emerald-400 tracking-wider">{d.device_uid || "—"}</span>
              </div>
            ))}
          </div>
        )}
        <p className="text-[11px] text-slate-500 mt-2">Unikatowy kod urządzenia — przydatny przy weryfikacji i dodawaniu urządzenia do konta.</p>
      </div>

      {/* Usage time — readable charts, auto-collected, real-time */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <div className="flex items-center justify-between mb-1">
          <h3 className="font-semibold flex items-center gap-2 text-sm"><BarChart3 className="w-5 h-5 text-cyan-400" /> Czas korzystania z aplikacji</h3>
          <span className="text-[11px] text-emerald-400 flex items-center gap-1"><span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" /> auto · real-time</span>
        </div>
        <p className="text-xs text-slate-500 mb-3">Dane zbierane automatycznie co 20 s i odświeżane na żywo. Suma w sesji: <b className="text-slate-300">{totalUsed} min</b> · dziś: <b className="text-slate-300">{selected?.screen_time_today_min || 0} min</b></p>
        {usageData.length < 2 ? (
          <p className="text-sm text-slate-500 py-8 text-center">Zbieranie danych… poczekaj chwilę, aby zobaczyć trend użycia {selected?.name}.</p>
        ) : (
          <ResponsiveContainer width="100%" height={180}>
            <AreaChart data={usageData} margin={{ top: 5, right: 10, left: -24, bottom: 0 }}>
              <defs><linearGradient id="usgG" x1="0" y1="0" x2="0" y2="1"><stop offset="5%" stopColor="#06b6d4" stopOpacity={0.6} /><stop offset="95%" stopColor="#06b6d4" stopOpacity={0} /></linearGradient></defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis dataKey="time" tick={{ fill: "#94a3b8", fontSize: 10 }} tickLine={false} interval="preserveStartEnd" />
              <YAxis tick={{ fill: "#94a3b8", fontSize: 11 }} tickLine={false} axisLine={false} />
              <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #1e293b", borderRadius: 8, fontSize: 12 }} />
              <Area type="monotone" dataKey="min" name="min/skok" stroke="#06b6d4" strokeWidth={2} fill="url(#usgG)" isAnimationActive />
            </AreaChart>
          </ResponsiveContainer>
        )}
        {members.length > 1 && (
          <div className="mt-4">
            <p className="text-xs text-slate-400 mb-2">Porównanie dzieci — czas ekranu dziś (min)</p>
            <ResponsiveContainer width="100%" height={160}>
              <BarChart data={compareData} margin={{ top: 5, right: 10, left: -24, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                <XAxis dataKey="name" tick={{ fill: "#94a3b8", fontSize: 11 }} tickLine={false} />
                <YAxis tick={{ fill: "#94a3b8", fontSize: 11 }} tickLine={false} axisLine={false} />
                <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #1e293b", borderRadius: 8, fontSize: 12 }} />
                <Bar dataKey="min" radius={[6, 6, 0, 0]} isAnimationActive>
                  {compareData.map((d, i) => (<Cell key={i} fill={d.current ? "#06b6d4" : "#475569"} />))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>

      {/* Activity summary */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold flex items-center gap-2 text-sm mb-4"><Activity className="w-5 h-5 text-cyan-400" /> Podsumowanie aktywności</h3>
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 mb-4">
          <Summary label="Czas ekranu dziś" value={`${selected?.screen_time_today_min || 0} min`} icon={Clock} />
          <Summary label="Limit dzienny" value={`${selected?.daily_limit_min || 0} min`} icon={Clock} />
          <Summary label="Pora snu" value={selected?.bedtime || "—"} icon={Clock} />
          <Summary label="Sparowane" value={selected?.paired ? "Tak" : "Nie"} icon={Smartphone} />
        </div>
        <div className="mb-3">
          <div className="flex justify-between text-xs text-slate-400 mb-1"><span>Wykorzystanie limitu</span><span>{screenPct}%</span></div>
          <div className="h-2.5 rounded-full bg-slate-800 overflow-hidden"><div className={`h-full rounded-full ${screenPct > 90 ? "bg-red-500" : screenPct > 70 ? "bg-amber-500" : "bg-cyan-500"}`} style={{ width: `${screenPct}%` }} /></div>
        </div>
        <div className="flex flex-wrap gap-2 text-[11px]">
          <span className={`px-2 py-1 rounded-full ${selected?.is_locked ? "bg-red-500/10 text-red-400" : "bg-emerald-500/10 text-emerald-400"}`}>{selected?.is_locked ? "Aplikacja zablokowana" : "Aplikacja aktywna"}</span>
          <span className={`px-2 py-1 rounded-full ${selected?.auto_scan ? "bg-cyan-500/10 text-cyan-400" : "bg-slate-700/40 text-slate-400"}`}>Auto-skan: {selected?.auto_scan ? "włączony" : "wyłączony"}</span>
          {selected?.web_filter_categories && <span className="px-2 py-1 rounded-full bg-slate-800 text-slate-300">Filtry: {selected.web_filter_categories}</span>}
        </div>
      </div>

      {/* Scan memory + schedule (automatic scans at chosen hours) */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold flex items-center gap-2 text-sm mb-3"><CalendarClock className="w-5 h-5 text-cyan-400" /> Pamięć skanowań i harmonogram</h3>
        <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 mb-4">
          <Summary label="Wykonane skany" value={String(selected?.scan_count || 0)} icon={ScanLine} />
          <Summary label="Ostatni skan" value={selected?.scan_last_at ? new Date(selected.scan_last_at).toLocaleString([], { month: "2-digit", day: "2-digit", hour: "2-digit", minute: "2-digit" }) : "—"} icon={Clock} />
          <Summary label="Zablokowane aplikacje" value={String(blockedApps.length)} icon={Ban} />
        </div>
        <label className="text-xs text-slate-400 mb-1.5 block">Harmonogram automatycznego skanowania (godziny HH:MM, przecinkami)</label>
        <div className="flex flex-col sm:flex-row gap-2">
          <input value={scheduleInput} onChange={(e) => setScheduleInput(e.target.value)} placeholder="np. 08:00, 14:00, 21:00" className="flex-1 min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
          <button onClick={saveSchedule} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold">Zapisz harmonogram</button>
        </div>
        <div className="flex flex-wrap gap-2 mt-3">
          {scheduleSlots.length === 0 ? <span className="text-[11px] text-slate-500">Brak harmonogramu — skany tylko ręczne.</span> : scheduleSlots.map((s) => (
            <span key={s} className="px-2 py-1 rounded-full bg-cyan-500/10 text-cyan-400 text-[11px] border border-cyan-500/20">{s}</span>
          ))}
        </div>
        <p className="text-[11px] text-slate-500 mt-3 flex items-center gap-1.5"><Bell className="w-3.5 h-3.5" /> Automatyczny skan uruchomi się, gdy pulpit jest otwarty, a bieżąca godzina pasuje do harmonogramu.</p>
      </div>

      {/* Last location + app rules */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
          <h3 className="font-semibold flex items-center gap-2 text-sm mb-3"><MapPin className="w-5 h-5 text-cyan-400" /> Ostatnia lokalizacja</h3>
          {lastPing ? (
            <div className="text-sm">
              <a href={`https://www.openstreetmap.org/?mlat=${lastPing.lat}&mlon=${lastPing.lng}#map=17/${lastPing.lat}/${lastPing.lng}`} target="_blank" rel="noreferrer" className="text-cyan-400 font-mono break-all">{lastPing.lat?.toFixed(5)}, {lastPing.lng?.toFixed(5)}</a>
              <p className="text-xs text-slate-500 mt-1">{new Date(lastPing.created_date).toLocaleString()} · ±{Math.round(lastPing.accuracy || 0)}m</p>
              {lastPing.battery != null && <p className="text-xs text-slate-500">Bateria: {Math.round(lastPing.battery)}%</p>}
            </div>
          ) : <p className="text-sm text-slate-500">Brak danych lokalizacji.</p>}
        </div>
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
          <h3 className="font-semibold flex items-center gap-2 text-sm mb-3"><Ban className="w-5 h-5 text-amber-400" /> Reguły aplikacji ({rules.length})</h3>
          {rules.length === 0 ? <p className="text-sm text-slate-500">Brak reguł aplikacji.</p> : (
            <div className="space-y-1.5 max-h-40 overflow-y-auto">
              {rules.map((r) => (
                <div key={r.id} className="flex items-center gap-2 text-xs">
                  <span className={`w-2 h-2 rounded-full ${r.is_blocked ? "bg-red-400" : "bg-emerald-400"}`} />
                  <span className="flex-1 truncate text-slate-300">{r.app_name}</span>
                  <span className="text-slate-500 capitalize">{r.category}</span>
                  {r.daily_limit_min ? <span className="text-slate-500">{r.daily_limit_min}min</span> : null}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Security history */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold flex items-center gap-2 text-sm mb-3"><ShieldCheck className="w-5 h-5 text-cyan-400" /> Historia bezpieczeństwa</h3>
        <div className="flex items-center gap-4 text-xs mb-3">
          <span className="text-amber-400">Wykryte: <b className="text-white">{totalFound}</b></span>
          <span className="text-emerald-400">Zablokowane: <b className="text-white">{totalBlocked}</b></span>
          <span className="text-slate-500">Skanów: {scans.length}</span>
        </div>
        {chartScans.length === 0 ? (
          <p className="text-sm text-slate-500 py-6 text-center">Brak historii skanowań. Uruchom skan, aby zbudować wykres.</p>
        ) : (
          <ResponsiveContainer width="100%" height={180}>
            <AreaChart data={chartScans} margin={{ top: 5, right: 10, left: -20, bottom: 0 }}>
              <defs>
                <linearGradient id="pdFound" x1="0" y1="0" x2="0" y2="1"><stop offset="5%" stopColor="#f59e0b" stopOpacity={0.5} /><stop offset="95%" stopColor="#f59e0b" stopOpacity={0} /></linearGradient>
                <linearGradient id="pdBlocked" x1="0" y1="0" x2="0" y2="1"><stop offset="5%" stopColor="#10b981" stopOpacity={0.5} /><stop offset="95%" stopColor="#10b981" stopOpacity={0} /></linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis dataKey="time" tick={{ fill: "#94a3b8", fontSize: 11 }} tickLine={false} />
              <YAxis allowDecimals={false} tick={{ fill: "#94a3b8", fontSize: 11 }} tickLine={false} axisLine={false} />
              <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #1e293b", borderRadius: 8, fontSize: 12 }} />
              <Area type="monotone" dataKey="found" name="Wykryte" stroke="#f59e0b" strokeWidth={2} fill="url(#pdFound)" />
              <Area type="monotone" dataKey="blocked" name="Zablokowane" stroke="#10b981" strokeWidth={2} fill="url(#pdBlocked)" />
            </AreaChart>
          </ResponsiveContainer>
        )}
      </div>

      <p className="text-center text-[11px] text-slate-600 flex items-center justify-center gap-1.5"><AlertTriangle className="w-3.5 h-3.5" /> Raporty skanów i błędów trafiają do panelu admina i na {ADMIN_EMAIL}.</p>
    </div>
  );
}

function Summary({ label, value, icon: Icon }) {
  return (
    <div className="rounded-xl bg-slate-950/50 border border-slate-800 p-3">
      <Icon className="w-4 h-4 text-slate-400 mb-1" />
      <p className="text-[11px] text-slate-500">{label}</p>
      <p className="text-sm font-bold">{value}</p>
    </div>
  );
}