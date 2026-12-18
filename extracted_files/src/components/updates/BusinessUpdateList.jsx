import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import { toast } from "@/components/ui/use-toast";
import { Send, Mail, FileArchive, Loader2 } from "lucide-react";

const NEXT_STATUS = { pending: "approved", approved: "installing", installing: "completed" };

const statusColor = (s) =>
  s === "completed" ? "text-emerald-400 bg-emerald-500/10"
  : s === "installing" ? "text-cyan-400 bg-cyan-500/10"
  : s === "failed" ? "text-red-400 bg-red-500/10"
  : s === "approved" ? "text-blue-400 bg-blue-500/10"
  : "text-amber-400 bg-amber-500/10";

export default function BusinessUpdateList({ tasks, devices, profiles, reload }) {
  const [sending, setSending] = useState(null);
  const deviceOf = (did) => devices.find((d) => d.id === did);
  const profileOf = (pid) => profiles.find((p) => p.id === pid);

  const advance = async (task) => {
    const next = NEXT_STATUS[task.status];
    if (!next) return;
    try {
      await base44.entities.UpdateTask.update(task.id, { status: next, notify_sent: next === "installing" ? true : task.notify_sent });
      toast({ title: `Status → ${next}` });
      reload?.();
    } catch (e) {}
  };

  const approveAndSend = async (task) => {
    try {
      await base44.entities.UpdateTask.update(task.id, { status: "approved", notify_sent: true });
      toast({ title: "Zatwierdzono i wysłano", description: "Odbiorca zobaczy powiadomienie CyberSentry." });
      reload?.();
    } catch (e) {}
  };

  // Po zakończeniu aktualizacji: wyślij powiadomienie „chronione urządzenie" + raport mailowy
  const sendProtectedReport = async (task) => {
    const dev = task.device_id ? deviceOf(task.device_id) : null;
    const prof = dev ? profileOf(dev.profile_id) : null;
    const email = prof?.email || "";
    if (!email) return toast({ title: "Brak e-maila odbiorcy", variant: "destructive" });
    setSending(task.id);
    try {
      const res = await base44.functions.invoke("sendUpdateReport", {
        recipient_email: email,
        recipient_name: prof ? `${prof.first_name} ${prof.last_name}` : "",
        task: {
          update_type: task.update_type,
          version: task.version,
          update_label: task.update_label,
          device_name: dev?.device_name || "urządzenie",
        },
      });
      if (res?.data?.ok) toast({ title: "Wysłano raport chronionego urządzenia", description: email });
      else toast({ title: "Wysyłka nie powiodła się", variant: "destructive" });
    } catch (e) {
      toast({ title: "Wysyłka nie powiodła się", variant: "destructive" });
    }
    setSending(null);
  };

  if (tasks.length === 0) {
    return <p className="text-sm text-slate-500 py-6 text-center">Brak zadań aktualizacji. Utwórz pierwsze powyżej.</p>;
  }

  return (
    <div className="space-y-2">
      {tasks.map((tk) => {
        const dev = tk.device_id ? deviceOf(tk.device_id) : null;
        const prof = dev ? profileOf(dev.profile_id) : null;
        return (
          <div key={tk.id} className="flex flex-wrap items-center gap-3 p-3 rounded-lg bg-slate-950 border border-slate-800">
            <div className="flex-1 min-w-[180px]">
              <p className="text-sm font-medium capitalize">{tk.update_type} · v{tk.version || "—"}{tk.update_label ? ` · ${tk.update_label}` : ""}</p>
              <p className="text-xs text-slate-500 truncate">
                Cel: {dev ? `${dev.device_name} (${dev.device_uid || "—"})` : "Wszystkie urządzenia"}
                {tk.activation_code ? ` · kod ${tk.activation_code}` : ""}
                {tk.file_url ? " · pakiet" : ""}
              </p>
              {tk.file_url && (
                <a href={tk.file_url} target="_blank" rel="noreferrer" className="text-[11px] text-emerald-400 flex items-center gap-1 mt-0.5">
                  <FileArchive className="w-3 h-3" /> {tk.file_name || "pakiet"}
                </a>
              )}
            </div>
            <span className={`text-[10px] px-2 py-0.5 rounded-full capitalize ${statusColor(tk.status)}`}>{tk.status}</span>
            {tk.status === "pending" && (
              <button onClick={() => approveAndSend(tk)} className="min-h-[36px] px-2.5 rounded-lg bg-cyan-500 text-slate-950 text-xs font-bold flex items-center gap-1">
                <Send className="w-3.5 h-3.5" /> Zatwierdź i wyślij
              </button>
            )}
            {NEXT_STATUS[tk.status] && tk.status !== "pending" && (
              <button onClick={() => advance(tk)} className="min-h-[36px] px-2.5 rounded-lg border border-cyan-500/30 text-cyan-400 text-xs font-bold">
                → {NEXT_STATUS[tk.status]}
              </button>
            )}
            {tk.status === "completed" && (
              <button
                onClick={() => sendProtectedReport(tk)}
                disabled={sending === tk.id}
                className="min-h-[36px] px-2.5 rounded-lg bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-bold flex items-center gap-1.5 disabled:opacity-50"
              >
                {sending === tk.id ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Mail className="w-3.5 h-3.5" />}
                Wyślij powiadomienie chronionego urządzenia
              </button>
            )}
          </div>
        );
      })}
    </div>
  );
}