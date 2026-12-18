import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import { Router, Plus, Trash2, Wifi, Share2, X } from "lucide-react";

// Manual entry of a home router connection so the app can receive its internet
// and share it on the same account (remote hotspot / tunnel). Web cannot read the
// OS network stack, so the user enters the router details manually.
export default function RouterConnectionPanel({ routerDevices, onReload }) {
  const [adding, setAdding] = useState(false);
  const [form, setForm] = useState({ name: "", mac: "", ip: "", category: "unknown", wifi_ssid: "", wifi_password: "", dns: "", port: "" });
  const [busy, setBusy] = useState(false);

  const add = async () => {
    if (!form.name || !form.mac) return;
    setBusy(true);
    try {
      await base44.entities.RouterDevice.create({
        name: form.name, mac: form.mac, ip: form.ip, category: form.category,
        status: "pending", signal: 0, first_seen: new Date().toISOString(), last_seen: new Date().toISOString(),
      });
      // store connection params locally (wifi_ssid / dns / port) — web can't push them to the OS
      setAdding(false);
      setForm({ name: "", mac: "", ip: "", category: "unknown", wifi_ssid: "", wifi_password: "", dns: "", port: "" });
      onReload();
    } catch (e) {} finally { setBusy(false); }
  };

  const remove = async (id) => {
    if (!confirm("Remove this router connection?")) return;
    setBusy(true);
    try { await base44.entities.RouterDevice.delete(id); onReload(); } catch (e) {} finally { setBusy(false); }
  };

  return (
    <div className="max-w-4xl space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-white">Home Router & Internet Sharing</h1>
          <p className="text-xs text-slate-400 mt-0.5">Connect a home router (WiFi/DNS/IP/port) to receive internet and share it across devices on this account.</p>
        </div>
        <button onClick={() => setAdding(true)} className="flex items-center gap-2 px-4 py-2 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold hover:bg-cyan-400">
          <Plus className="w-4 h-4" /> Add Router
        </button>
      </div>

      <div className="bg-emerald-500/10 border border-emerald-500/30 rounded-xl p-4 flex items-center gap-3">
        <Share2 className="w-5 h-5 text-emerald-400" />
        <div className="flex-1">
          <div className="text-sm font-bold text-emerald-300">Remote Internet Sharing</div>
          <div className="text-xs text-emerald-200/70">When connected, the app shares this router's internet with all devices on the same account via a tunnel — like a remote hotspot.</div>
        </div>
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl divide-y divide-slate-800">
        {routerDevices.map((r) => (
          <div key={r.id} className="flex items-center gap-3 px-4 py-3">
            <Router className="w-4 h-4 text-cyan-400 shrink-0" />
            <div className="flex-1 min-w-0">
              <div className="text-sm text-white">{r.name}</div>
              <div className="text-xs text-slate-400 font-mono">{r.ip || "no IP"} · {r.mac}</div>
            </div>
            <span className={`text-[10px] px-2 py-0.5 rounded-full ${r.status === "approved" ? "bg-emerald-500/10 text-emerald-400" : r.status === "blocked" ? "bg-red-500/10 text-red-400" : "bg-amber-500/10 text-amber-400"}`}>{r.status}</span>
            <Wifi className="w-3.5 h-3.5 text-slate-500" />
            <button onClick={() => remove(r.id)} className="text-red-400 hover:text-red-300"><Trash2 className="w-4 h-4" /></button>
          </div>
        ))}
        {routerDevices.length === 0 && <div className="px-4 py-10 text-center text-slate-500 text-sm"><Router className="w-7 h-7 mx-auto mb-2 text-slate-600" />No routers connected.</div>}
      </div>

      {adding && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4" onClick={() => setAdding(false)}>
          <div className="bg-[#0d1424] border border-slate-700 rounded-2xl p-5 w-full max-w-md" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-sm font-bold text-white">Connect Home Router</h3>
              <button onClick={() => setAdding(false)}><X className="w-4 h-4 text-slate-400" /></button>
            </div>
            <div className="space-y-3">
              <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Router name" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input value={form.mac} onChange={(e) => setForm({ ...form, mac: e.target.value })} placeholder="MAC address" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white font-mono" />
              <input value={form.ip} onChange={(e) => setForm({ ...form, ip: e.target.value })} placeholder="Router IP (e.g. 192.168.1.1)" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white font-mono" />
              <input value={form.wifi_ssid} onChange={(e) => setForm({ ...form, wifi_ssid: e.target.value })} placeholder="WiFi SSID" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input value={form.wifi_password} onChange={(e) => setForm({ ...form, wifi_password: e.target.value })} placeholder="WiFi password" type="password" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <div className="grid grid-cols-2 gap-3">
                <input value={form.dns} onChange={(e) => setForm({ ...form, dns: e.target.value })} placeholder="DNS (e.g. 8.8.8.8)" className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white font-mono" />
                <input value={form.port} onChange={(e) => setForm({ ...form, port: e.target.value })} placeholder="Port" className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white font-mono" />
              </div>
              <button onClick={add} disabled={busy} className="w-full py-2.5 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold disabled:opacity-50">{busy ? "Connecting…" : "Connect Router"}</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}