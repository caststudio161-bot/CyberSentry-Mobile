import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { CalendarClock, Mail, Globe, Bell, Loader2, Check, Play, ShieldCheck } from "lucide-react";

// Automatyczne skanowanie wszystkich podpiętych telefonów + raporty e-mail.
// Wszystkie zmiany zapisują się automatycznie w profilu użytkownika.
export default function AutoScanReports({ profile, onProfileChange }) {
  const [schedule, setSchedule] = useState("");
  const [optIn, setOptIn] = useState(false);
  const [frequency, setFrequency] = useState("per_scan");
  const [email, setEmail] = useState("");
  const [lang, setLang] = useState("en");
  const [saving, setSaving] = useState(false);
  const [savedAt, setSavedAt] = useState(0);
  const [running, setRunning] = useState(false);
  const [runResult, setRunResult] = useState("");

  useEffect(() => {
    if (!profile) return;
    setSchedule(profile.auto_scan_schedule || "");
    setOptIn(!!profile.reports_opt_in);
    setFrequency(profile.reports_frequency || "per_scan");
    setEmail(profile.reports_email || "");
    setLang(profile.reports_language || "en");
  }, [profile?.id]);

  const persist = async (patch) => {
    if (!profile) return;
    setSaving(true);
    try {
      const updated = await base44.entities.UserProfile.update(profile.id, patch);
      onProfileChange?.(updated);
      setSavedAt(Date.now());
    } catch (e) {}
    setSaving(false);
  };

  // auto-save on blur — read the field's current value from the event so it
  // is never stale relative to React's async state update.
  const saveSchedule = (e) => {
    const val = (e?.target?.value ?? schedule) || "";
    const cleaned = val.split(",").map((s) => s.trim()).filter((s) => /^\d{1,2}:\d{2}$/.test(s)).join(",");
    if (cleaned !== (profile.auto_scan_schedule || "")) persist({ auto_scan_schedule: cleaned });
  };

  // auto-save while typing: persist the cleaned value as soon as it holds at
  // least one valid HH:MM slot and differs from what is stored.
  const onScheduleInput = (e) => {
    const val = e.target.value;
    setSchedule(val);
    const cleaned = val.split(",").map((s) => s.trim()).filter((s) => /^\d{1,2}:\d{2}$/.test(s)).join(",");
    if (cleaned && cleaned !== (profile.auto_scan_schedule || "")) persist({ auto_scan_schedule: cleaned });
  };

  const runNow = async () => {
    setRunning(true);
    setRunResult("");
    try {
      const res = await base44.functions.invoke("runAutoScanAudit", { force: true, profile_id: profile?.id });
      const d = res?.data || res;
      setRunResult(`Audyt zakończony: ${d.scans ?? 0} telefonów, ${d.emails ?? 0} e-mail(i) wysłane.`);
    } catch (e) {
      setRunResult("Błąd: " + (e?.message || "nie udało się uruchomić"));
    }
    setRunning(false);
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
      <div className="flex items-center justify-between mb-4 flex-wrap gap-2">
        <h3 className="font-semibold flex items-center gap-2"><CalendarClock className="w-5 h-5 text-cyan-400" /> Automatyczne skanowanie i raporty</h3>
        <span className="text-[11px] text-slate-500 flex items-center gap-1.5">
          {saving ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : (Date.now() - savedAt < 3000 ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : null)}
          {saving ? "zapisywanie…" : (Date.now() - savedAt < 3000 ? "zapisano" : "auto-zapis")}
        </span>
      </div>

      {/* Harmonogram */}
      <label className="text-xs text-slate-400 mb-1.5 block">Harmonogram audytu wszystkich podpiętych telefonów (godziny HH:MM, przecinkami, czas Europa/London)</label>
      <input
        value={schedule}
        onChange={onScheduleInput}
        onBlur={saveSchedule}
        placeholder="np. 08:00, 21:00"
        className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm font-mono focus:border-cyan-500 focus:outline-none mb-1"
      />
      <p className="text-[11px] text-slate-500 mb-4">Aplikacja sama przeprowadzi audyt plików i zapisze raporty w historii o podanych godzinach.</p>

      <button
        onClick={runNow}
        disabled={running || !profile}
        className="w-full sm:w-auto mb-4 px-4 py-2.5 min-h-[44px] rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-medium hover:bg-cyan-500/20 disabled:opacity-50 flex items-center justify-center gap-2"
      >
        {running ? <Loader2 className="w-4 h-4 animate-spin" /> : <Play className="w-4 h-4" />}
        Uruchom audyt teraz
      </button>
      {runResult && <p className="text-xs text-slate-400 -mt-2 mb-4">{runResult}</p>}

      {/* Raporty e-mail */}
      <div className="rounded-xl bg-slate-950/40 border border-slate-800 p-4 space-y-3">
        <div className="flex items-center justify-between">
          <span className="text-sm text-slate-300 flex items-center gap-2"><Bell className="w-4 h-4 text-cyan-400" /> Otrzymuj raporty e-mail</span>
          <Toggle value={optIn} onChange={(v) => { setOptIn(v); persist({ reports_opt_in: v }); }} />
        </div>

        {optIn && (
          <>
            <div>
              <label className="text-xs text-slate-400 mb-1.5 block flex items-center gap-1.5"><CalendarClock className="w-3.5 h-3.5" /> Częstotliwość raportów</label>
              <div className="grid grid-cols-3 gap-2">
                {[{ id: "per_scan", l: "Po każdym skanie" }, { id: "daily", l: "Codziennie" }, { id: "weekly", l: "Tygodniowo" }].map((o) => (
                  <button
                    key={o.id}
                    onClick={() => { setFrequency(o.id); persist({ reports_frequency: o.id }); }}
                    className={`p-2.5 rounded-lg border text-xs transition-all ${frequency === o.id ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}
                  >
                    {o.l}
                  </button>
                ))}
              </div>
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-1.5 block flex items-center gap-1.5"><Mail className="w-3.5 h-3.5" /> Adres e-mail raportów</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                onBlur={() => { if ((email || "") !== (profile.reports_email || "")) persist({ reports_email: email }); }}
                placeholder={profile?.email || "Twój e-mail"}
                className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm focus:border-cyan-500 focus:outline-none"
              />
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-1.5 block flex items-center gap-1.5"><Globe className="w-3.5 h-3.5" /> Język raportu (domyślnie angielski)</label>
              <div className="grid grid-cols-2 gap-2">
                {[{ id: "en", l: "English" }, { id: "pl", l: "Polski" }].map((o) => (
                  <button
                    key={o.id}
                    onClick={() => { setLang(o.id); persist({ reports_language: o.id }); }}
                    className={`p-2.5 rounded-lg border text-xs transition-all ${lang === o.id ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}
                  >
                    {o.l}
                  </button>
                ))}
              </div>
            </div>
            <p className="text-[11px] text-slate-500 flex items-start gap-1.5"><ShieldCheck className="w-3.5 h-3.5 text-emerald-400 mt-0.5 shrink-0" /> Raporty mają profesjonalny szablon: „CyberSentry Raport" / „SyncPower Mobile Service and eSIM Operator". E-mail do adresów spoza aplikacji wymaga własnej domeny.</p>
          </>
        )}
      </div>
    </div>
  );
}

function Toggle({ value, onChange }) {
  return (
    <button
      onClick={() => onChange(!value)}
      aria-pressed={value}
      className="w-11 h-11 flex items-center justify-center rounded-full focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400"
    >
      <span className="w-11 h-6 rounded-full p-0.5 transition-colors" style={{ background: value ? "#06b6d4" : "#334155" }}>
        <span className={`block w-5 h-5 rounded-full bg-white transition-transform ${value ? "translate-x-5" : ""}`} />
      </span>
    </button>
  );
}