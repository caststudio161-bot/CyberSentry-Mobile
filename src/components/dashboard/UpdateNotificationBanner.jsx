import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { ShieldCheck, KeyRound, Download, Bell, BellOff, Loader2, Cpu, FileArchive } from "lucide-react";
import { toast } from "@/components/ui/use-toast";

// Recipient-side banner: shows update tasks the administrator approved & sent
// for the user's devices (or all devices). Displays the CyberSentry protection
// message, lets the recipient enter the activation code (communicated outside
// the app) to confirm the update, and toggles a daily reminder to allow
// automatic app/OS updates.
export default function UpdateNotificationBanner({ profile, devices }) {
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [codeByTask, setCodeByTask] = useState({});
  const [busy, setBusy] = useState(null);
  const [reminder, setReminder] = useState(!!profile?.auto_update_reminder);

  const deviceIds = (devices || []).map((d) => d.id);
  const deviceUidOf = (did) => devices?.find((d) => d.id === did)?.device_uid;

  const load = async () => {
    try {
      const all = await base44.entities.UpdateTask.list("-created_date", 30);
      // Relevant: approved/installing, targeting all or one of my devices, not yet completed by me.
      const mine = (all || []).filter((t) =>
        (t.status === "approved" || t.status === "installing") &&
        (t.target === "all" || deviceIds.includes(t.device_id)) &&
        t.acknowledged_by !== profile?.id
      );
      setTasks(mine);
    } catch (_) {}
    setLoading(false);
  };

  useEffect(() => { load(); }, [profile?.id, deviceIds.join(",")]);
  useEffect(() => {
    const u = base44.entities.UpdateTask.subscribe(() => load());
    return u;
  }, []);
  useEffect(() => { setReminder(!!profile?.auto_update_reminder); }, [profile?.auto_update_reminder]);

  const toggleReminder = async () => {
    const next = !reminder;
    setReminder(next);
    if (profile?.id) {
      try { await base44.entities.UserProfile.update(profile.id, { auto_update_reminder: next }); } catch (_) {}
    }
  };

  const confirmCode = async (task) => {
    const entered = (codeByTask[task.id] || "").trim();
    if (!entered) { toast({ title: "Enter the activation code", variant: "destructive" }); return; }
    if (task.activation_code && entered !== task.activation_code) {
      toast({ title: "Wrong activation code", description: "Contact your IT administrator for the correct code.", variant: "destructive" });
      return;
    }
    setBusy(task.id);
    try {
      await base44.entities.UpdateTask.update(task.id, { status: "completed", acknowledged_by: profile?.id || "self" });
      toast({ title: "Update confirmed", description: `${task.update_type} v${task.version || ""} installed.` });
      setCodeByTask((p) => { const n = { ...p }; delete n[task.id]; return n; });
      load();
    } catch (_) { toast({ title: "Confirm failed", variant: "destructive" }); }
    setBusy(null);
  };

  if (loading) {
    return null;
  }

  return (
    <div className="space-y-3">
      {tasks.length === 0 ? (
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 flex items-center gap-3">
          <ShieldCheck className="w-5 h-5 text-emerald-400 shrink-0" />
          <p className="text-sm text-slate-400 flex-1">This Device is Protected by CyberSentry. No pending administrator updates.</p>
          <button onClick={toggleReminder} className="min-h-[40px] px-3 rounded-lg border border-slate-700 text-xs text-slate-300 flex items-center gap-1.5">
            {reminder ? <Bell className="w-3.5 h-3.5 text-cyan-400" /> : <BellOff className="w-3.5 h-3.5" />} Daily reminder
          </button>
        </div>
      ) : (
        tasks.map((t) => (
          <div key={t.id} className="relative overflow-hidden rounded-2xl bg-gradient-to-br from-cyan-500/10 to-blue-600/5 border border-cyan-500/30 p-4">
            <div className="flex items-start gap-3">
              <div className="w-10 h-10 rounded-lg bg-cyan-500/15 flex items-center justify-center shrink-0">
                <ShieldCheck className="w-5 h-5 text-cyan-400" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-bold text-cyan-300">This Device is Protected by CyberSentry</p>
                <p className="text-xs text-slate-300 mt-1">Your Administrator sent new updates — please use PIN activation to install.</p>
                <p className="text-[11px] text-slate-500 mt-0.5">Contact your IT administrator if you need access to the Application or the PIN to update.</p>

                <div className="flex flex-wrap items-center gap-2 mt-2.5 text-[11px]">
                  <span className="px-2 py-0.5 rounded-full bg-slate-950/60 border border-slate-700 capitalize flex items-center gap-1"><Cpu className="w-3 h-3" /> {t.update_type}</span>
                  {t.version && <span className="px-2 py-0.5 rounded-full bg-slate-950/60 border border-slate-700 font-mono">v{t.version}</span>}
                  <span className="px-2 py-0.5 rounded-full bg-slate-950/60 border border-slate-700">{t.target === "all" ? "All devices" : deviceUidOf(t.device_id) || "Your device"}</span>
                  {t.file_url && <a href={t.file_url} target="_blank" rel="noreferrer" className="px-2 py-0.5 rounded-full bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 flex items-center gap-1"><FileArchive className="w-3 h-3" /> Package</a>}
                </div>

                {/* Activation code entry */}
                <div className="flex flex-col sm:flex-row gap-2 mt-3">
                  <div className="flex-1 flex items-center gap-2 min-h-[44px] px-3 rounded-lg bg-slate-950 border border-slate-700">
                    <KeyRound className="w-4 h-4 text-cyan-400 shrink-0" />
                    <input
                      value={codeByTask[t.id] || ""}
                      onChange={(e) => setCodeByTask((p) => ({ ...p, [t.id]: e.target.value.replace(/\D/g, "").slice(0, 8) }))}
                      inputMode="numeric"
                      type="password"
                      placeholder="Activation code (from IT admin / meeting / SMS)"
                      className="flex-1 bg-transparent border-0 outline-0 text-sm font-mono tracking-widest text-slate-100 placeholder:text-slate-600 placeholder:font-sans placeholder:tracking-normal"
                    />
                  </div>
                  <button
                    onClick={() => confirmCode(t)}
                    disabled={busy === t.id}
                    className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center justify-center gap-1.5 disabled:opacity-60"
                  >
                    {busy === t.id ? <Loader2 className="w-4 h-4 animate-spin" /> : <Download className="w-4 h-4" />} Install
                  </button>
                </div>
              </div>
            </div>

            <button onClick={toggleReminder} className="mt-3 min-h-[36px] px-3 rounded-lg border border-slate-700 text-[11px] text-slate-300 flex items-center gap-1.5">
              {reminder ? <Bell className="w-3.5 h-3.5 text-cyan-400" /> : <BellOff className="w-3.5 h-3.5" />} Daily reminder for automatic updates: {reminder ? "ON" : "OFF"}
            </button>
          </div>
        ))
      )}
    </div>
  );
}