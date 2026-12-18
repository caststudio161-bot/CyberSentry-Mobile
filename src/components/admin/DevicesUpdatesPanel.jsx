import React, { useState, useEffect, useRef } from "react";
import { base44 } from "@/api/base44Client";
import { Smartphone, Trash2, Lock, Unlock, RefreshCw, Plus, Loader2, Cpu, Download, UploadCloud, Send, KeyRound, FileArchive, ShieldCheck, Mail } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { Select, SelectTrigger, SelectValue, SelectContent, SelectItem } from "@/components/ui/select";

const UPDATE_TYPES = [
  { id: "os", label: "OS update" },
  { id: "firmware", label: "Firmware" },
  { id: "app", label: "App / config" },
];

const NEXT_STATUS = { pending: "approved", approved: "installing", installing: "completed" };

export default function DevicesUpdatesPanel({ devices, profiles, logAction, reload }) {
  const [tasks, setTasks] = useState([]);
  const [loadingTasks, setLoadingTasks] = useState(true);
  const [form, setForm] = useState({ device_id: "", update_type: "os", update_label: "", version: "", ota_code: "", activation_code: "", require_charger: true });
  const [file, setFile] = useState(null);
  const [busy, setBusy] = useState(false);
  const [uploading, setUploading] = useState(false);
  const fileInput = useRef(null);

  const loadTasks = async () => {
    setLoadingTasks(true);
    try {
      const t = await base44.entities.UpdateTask.list("-created_date", 50);
      setTasks(t);
    } catch (e) {}
    setLoadingTasks(false);
  };
  useEffect(() => { loadTasks(); }, []);

  const profileOf = (pid) => profiles?.find((p) => p.id === pid);
  const deviceOf = (did) => devices?.find((d) => d.id === did);

  const removeDevice = async (dev) => {
    if (!confirm(`Remove device "${dev.device_name || dev.model}" from the system?`)) return;
    setBusy(true);
    try {
      await base44.entities.Device.delete(dev.id);
      const prof = profileOf(dev.profile_id);
      logAction("remove_device", dev.profile_id, `Removed device: ${dev.device_name || dev.model} (${dev.device_uid || dev.imei || "no ID"}) — owner ${prof?.email || "unknown"}`);
      toast({ title: "Device removed" });
    } catch (e) { toast({ title: "Remove failed", variant: "destructive" }); }
    setBusy(false);
  };

  const toggleLock = async (dev) => {
    try {
      await base44.entities.Device.update(dev.id, { is_locked: !dev.is_locked });
      logAction("device_lock", dev.profile_id, `${dev.is_locked ? "Unlocked" : "Locked"} device: ${dev.device_name || dev.model} (${dev.device_uid || "—"})`);
      reload();
    } catch (e) {}
  };

  const createTask = async () => {
    if (!form.version.trim()) { toast({ title: "Version required", variant: "destructive" }); return; }
    if (!form.activation_code.trim()) { toast({ title: "Activation code required", description: "Communicate it outside the app (meeting/SMS).", variant: "destructive" }); return; }
    setBusy(true);
    let file_url = "";
    let file_name = "";
    if (file) {
      setUploading(true);
      try {
        const up = await base44.integrations.Core.UploadPublicFile({ file });
        file_url = up.file_url;
        file_name = file.name;
      } catch (e) { toast({ title: "File upload failed", variant: "destructive" }); setUploading(false); setBusy(false); return; }
      setUploading(false);
    }
    try {
      await base44.entities.UpdateTask.create({
        business_id: "admin-panel",
        target: form.device_id ? "single" : "all",
        device_id: form.device_id || "",
        update_type: form.update_type,
        update_label: form.update_label || "",
        version: form.version,
        ota_code: form.ota_code || "",
        activation_code: form.activation_code,
        file_url,
        file_name,
        status: "pending",
        notify_sent: false,
        require_charger: form.require_charger,
      });
      const dev = form.device_id ? deviceOf(form.device_id) : null;
      logAction("ota_update", dev?.profile_id || "", `Created ${form.update_type} update v${form.version}${file_name ? ` · file ${file_name}` : ""} → ${dev ? `${dev.device_name} (${dev.device_uid || "—"})` : "all devices"} · activation code set (sent outside app)`);
      toast({ title: "Update task created", description: "Approve & send to notify recipients." });
      setForm({ ...form, update_label: "", version: "", ota_code: "", activation_code: "" });
      setFile(null);
      if (fileInput.current) fileInput.current.value = "";
      loadTasks();
    } catch (e) { toast({ title: "Create failed", variant: "destructive" }); }
    setBusy(false);
  };

  // Approve & send: marks the update as approved and activates the recipient
  // notification ("This Device is Protected by CyberSentry…"). The activation
  // code is NOT shown to the recipient here — it must be communicated outside
  // the app (work meeting / SMS) for security.
  const approveAndSend = async (task) => {
    try {
      await base44.entities.UpdateTask.update(task.id, { status: "approved", notify_sent: true });
      const dev = task.device_id ? deviceOf(task.device_id) : null;
      logAction("ota_update", dev?.profile_id || "", `Approved & sent ${task.update_type} update v${task.version || ""} → ${dev ? `${dev.device_name} (${dev.device_uid || "—"})` : "all devices"}. Recipient notification active.`);
      toast({ title: "Update approved & sent", description: "Recipients will see the CyberSentry update notification." });
      loadTasks();
    } catch (e) { toast({ title: "Send failed", variant: "destructive" }); }
  };

  const advanceTask = async (task) => {
    const next = NEXT_STATUS[task.status];
    if (!next) return;
    try {
      await base44.entities.UpdateTask.update(task.id, { status: next, notify_sent: next === "installing" ? true : task.notify_sent });
      const dev = task.device_id ? deviceOf(task.device_id) : null;
      logAction("ota_update", dev?.profile_id || "", `Update ${task.update_type} v${task.version} → ${next} (${dev ? dev.device_name : "all"})`);
      loadTasks();
    } catch (e) {}
  };
  const failTask = async (task) => {
    try { await base44.entities.UpdateTask.update(task.id, { status: "failed" }); logAction("ota_update", task.device_id, `Update v${task.version} failed`); loadTasks(); } catch (e) {}
  };

  // Po zakończeniu aktualizacji: wyślij powiadomienie „chronione urządzenie" + raport mailowy
  const sendProtectedReport = async (task) => {
    const dev = task.device_id ? deviceOf(task.device_id) : null;
    const prof = dev ? profileOf(dev.profile_id) : null;
    const email = prof?.email || "";
    if (!email) { toast({ title: "No recipient email", variant: "destructive" }); return; }
    try {
      const res = await base44.functions.invoke("sendUpdateReport", {
        recipient_email: email,
        recipient_name: prof ? `${prof.first_name} ${prof.last_name}` : "",
        task: { update_type: task.update_type, version: task.version, update_label: task.update_label, device_name: dev?.device_name || "device" },
      });
      if (res?.data?.ok) {
        toast({ title: "Protected-device report sent", description: email });
        logAction("ota_update", dev?.profile_id || "", `Sent protected-device report for ${task.update_type} v${task.version} → ${email}`);
      } else {
        toast({ title: "Send failed", variant: "destructive" });
      }
    } catch (e) { toast({ title: "Send failed", variant: "destructive" }); }
  };

  const statusColor = (s) => s === "completed" ? "text-emerald-400 bg-emerald-500/10" : s === "installing" ? "text-cyan-400 bg-cyan-500/10" : s === "failed" ? "text-red-400 bg-red-500/10" : s === "approved" ? "text-blue-400 bg-blue-500/10" : "text-amber-400 bg-amber-500/10";

  return (
    <div className="space-y-5">
      <div>
        <h2 className="text-xl font-bold flex items-center gap-2"><Smartphone className="w-6 h-6 text-cyan-400" /> Devices & Updates</h2>
        <p className="text-sm text-slate-500 mt-1">Remote device removal, OTA update management, activation codes & file packages.</p>
      </div>

      {/* Devices */}
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <div className="flex items-center justify-between mb-3">
          <h3 className="font-semibold text-sm flex items-center gap-2"><Smartphone className="w-4 h-4 text-cyan-400" /> Registered Devices ({devices?.length || 0})</h3>
          <button onClick={reload} className="min-h-[36px] px-2.5 rounded-lg border border-slate-700 text-xs text-slate-300 flex items-center gap-1.5"><RefreshCw className="w-3.5 h-3.5" /> Refresh</button>
        </div>
        {devices?.length === 0 ? <p className="text-sm text-slate-500 py-3 text-center">No devices registered.</p> : (
          <div className="space-y-2">
            {(devices || []).map((d) => {
              const prof = profileOf(d.profile_id);
              return (
                <div key={d.id} className="flex flex-wrap items-center gap-3 p-3 rounded-lg bg-slate-950 border border-slate-800">
                  <div className="w-9 h-9 rounded-lg bg-violet-500/10 text-violet-400 flex items-center justify-center"><Smartphone className="w-4 h-4" /></div>
                  <div className="flex-1 min-w-[160px]">
                    <p className="text-sm font-medium">{d.device_name || d.model || "Unknown device"}</p>
                    <p className="text-xs text-slate-500 truncate">{d.manufacturer} {d.model} · {prof?.email || "no owner"} · ID <span className="font-mono text-emerald-400">{d.device_uid || "—"}</span></p>
                  </div>
                  <span className={`text-[10px] px-2 py-0.5 rounded-full ${d.is_locked ? "bg-red-500/10 text-red-400" : "bg-emerald-500/10 text-emerald-400"}`}>{d.is_locked ? "Locked" : "Active"}</span>
                  <button onClick={() => toggleLock(d)} aria-label="Toggle device lock" className="min-w-[40px] min-h-[40px] p-2 rounded-lg bg-amber-500/10 text-amber-400 hover:bg-amber-500/20 flex items-center justify-center">{d.is_locked ? <Unlock className="w-4 h-4" /> : <Lock className="w-4 h-4" />}</button>
                  <button onClick={() => removeDevice(d)} aria-label="Remove device" disabled={busy} className="min-w-[40px] min-h-[40px] p-2 rounded-lg bg-red-500/10 text-red-400 hover:bg-red-500/20 flex items-center justify-center disabled:opacity-50"><Trash2 className="w-4 h-4" /></button>
                </div>
              );
            })}
          </div>
        )}
      </div>

      {/* Create update task */}
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <h3 className="font-semibold text-sm mb-3 flex items-center gap-2"><Download className="w-4 h-4 text-cyan-400" /> Create OTA Update</h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <label className="text-xs text-slate-500 sm:col-span-1">Target device
            <Select value={form.device_id || "__all__"} onValueChange={(v) => setForm({ ...form, device_id: v === "__all__" ? "" : v })}>
              <SelectTrigger className="mt-1 w-full h-11 bg-slate-950 border-slate-700 text-sm text-slate-200 rounded-lg focus:ring-cyan-500"><SelectValue /></SelectTrigger>
              <SelectContent className="bg-slate-950 border-slate-700 text-slate-200 max-h-[60vh]">
                <SelectItem value="__all__">All devices</SelectItem>
                {(devices || []).map((d) => <SelectItem key={d.id} value={d.id}>{d.device_name || d.model} · {d.device_uid || d.imei || "no ID"}</SelectItem>)}
              </SelectContent>
            </Select>
          </label>
          <label className="text-xs text-slate-500">Update type
            <Select value={form.update_type} onValueChange={(v) => setForm({ ...form, update_type: v })}>
              <SelectTrigger className="mt-1 w-full h-11 bg-slate-950 border-slate-700 text-sm text-slate-200 rounded-lg focus:ring-cyan-500"><SelectValue /></SelectTrigger>
              <SelectContent className="bg-slate-950 border-slate-700 text-slate-200 max-h-[60vh]">
                {UPDATE_TYPES.map((u) => <SelectItem key={u.id} value={u.id}>{u.label}</SelectItem>)}
              </SelectContent>
            </Select>
          </label>
          <label className="text-xs text-slate-500">Update label
            <input value={form.update_label} onChange={(e) => setForm({ ...form, update_label: e.target.value })} placeholder="e.g. Security patch Sept 2026" className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm text-slate-200" />
          </label>
          <label className="text-xs text-slate-500">Version
            <input value={form.version} onChange={(e) => setForm({ ...form, version: e.target.value })} placeholder="e.g. 2.4.1" className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm text-slate-200" />
          </label>
          <label className="text-xs text-slate-500">OTA code (optional)
            <input value={form.ota_code} onChange={(e) => setForm({ ...form, ota_code: e.target.value })} placeholder="OTA code" className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm text-slate-200" />
          </label>
          <label className="text-xs text-slate-500 flex items-center gap-1.5"><KeyRound className="w-3.5 h-3.5 text-cyan-400" /> Activation code (PIN)
            <input value={form.activation_code} onChange={(e) => setForm({ ...form, activation_code: e.target.value.replace(/\D/g, "").slice(0, 8) })} inputMode="numeric" placeholder="e.g. 482913" className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm font-mono text-slate-200" />
          </label>
          <label className="text-xs text-slate-500 sm:col-span-2">Update package file (optional)
            <div className="mt-1 flex items-center gap-2">
              <button type="button" onClick={() => fileInput.current?.click()} className="min-h-[44px] px-3 rounded-lg border border-slate-700 text-sm text-slate-300 flex items-center gap-1.5"><UploadCloud className="w-4 h-4" /> Choose file</button>
              <span className="text-xs text-slate-400 truncate flex-1">{file ? file.name : "No file selected"}</span>
              <input type="file" ref={fileInput} className="hidden" onChange={(e) => setFile((e.target.files || [])[0] || null)} />
            </div>
          </label>
          <label className="text-xs text-slate-500 flex items-center gap-2 sm:col-span-2 mt-1">
            <input type="checkbox" checked={form.require_charger} onChange={(e) => setForm({ ...form, require_charger: e.target.checked })} className="w-4 h-4 accent-cyan-500" />
            Require charger connected
          </label>
        </div>
        <p className="text-[11px] text-amber-400/80 mt-2 flex items-center gap-1.5"><ShieldCheck className="w-3.5 h-3.5" /> The activation code must be communicated outside the app (work meeting / SMS). Recipients contact their IT administrator for access or the PIN.</p>
        <button onClick={createTask} disabled={busy || uploading} className="mt-3 min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-1.5 disabled:opacity-50">{uploading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Plus className="w-4 h-4" />} {uploading ? "Uploading…" : "Create update task"}</button>
      </div>

      {/* Update tasks */}
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <h3 className="font-semibold text-sm mb-3 flex items-center gap-2"><Cpu className="w-4 h-4 text-cyan-400" /> Update Tasks ({tasks?.length || 0})</h3>
        {loadingTasks ? <Loader2 className="w-5 h-5 animate-spin mx-auto" /> : tasks?.length === 0 ? <p className="text-sm text-slate-500 py-3 text-center">No update tasks yet.</p> : (
          <div className="space-y-2">
            {tasks?.map((tk) => {
              const dev = tk.device_id ? deviceOf(tk.device_id) : null;
              return (
                <div key={tk.id} className="flex flex-wrap items-center gap-3 p-3 rounded-lg bg-slate-950 border border-slate-800">
                  <div className="flex-1 min-w-[180px]">
                    <p className="text-sm font-medium capitalize">{tk.update_type} update · v{tk.version || "—"}{tk.update_label ? ` · ${tk.update_label}` : ""}</p>
                    <p className="text-xs text-slate-500 truncate">Target: {dev ? `${dev.device_name} (${dev.device_uid || "—"})` : "All devices"}{tk.activation_code ? ` · activation ${tk.activation_code}` : ""}{tk.file_url ? " · package attached" : ""}{tk.notify_sent ? " · notified" : ""}</p>
                    {tk.file_url && <a href={tk.file_url} target="_blank" rel="noreferrer" className="text-[11px] text-emerald-400 flex items-center gap-1 mt-0.5"><FileArchive className="w-3 h-3" /> {tk.file_name || "package"}</a>}
                  </div>
                  <span className={`text-[10px] px-2 py-0.5 rounded-full capitalize ${statusColor(tk.status)}`}>{tk.status}</span>
                  {tk.status === "pending" && <button onClick={() => approveAndSend(tk)} className="min-h-[36px] px-2.5 rounded-lg bg-cyan-500 text-slate-950 text-xs font-bold flex items-center gap-1"><Send className="w-3.5 h-3.5" /> Approve & Send</button>}
                  {NEXT_STATUS[tk.status] && tk.status !== "pending" && <button onClick={() => advanceTask(tk)} className="min-h-[36px] px-2.5 rounded-lg border border-cyan-500/30 text-cyan-400 text-xs font-bold">→ {NEXT_STATUS[tk.status]}</button>}
                  {tk.status === "completed" && <button onClick={() => sendProtectedReport(tk)} className="min-h-[36px] px-2.5 rounded-lg bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-bold flex items-center gap-1"><Mail className="w-3.5 h-3.5" /> Protected report</button>}
                  {tk.status !== "failed" && tk.status !== "completed" && <button onClick={() => failTask(tk)} className="min-h-[36px] px-2.5 rounded-lg border border-red-500/30 text-red-400 text-xs">Fail</button>}
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}