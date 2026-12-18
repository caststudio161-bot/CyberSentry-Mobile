import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import { Monitor, Plus, Trash2, UserCog, Laptop, Smartphone, X } from "lucide-react";

export default function DeviceManagementPanel({ profile, devices, onReload }) {
  const [adding, setAdding] = useState(false);
  const [ownerFor, setOwnerFor] = useState(null);
  const [form, setForm] = useState({ device_name: "", model: "", manufacturer: "", imei: "", device_type: "laptop" });
  const [ownerForm, setOwnerForm] = useState({ company_name: "" });
  const [busy, setBusy] = useState(false);

  const addDevice = async () => {
    if (!form.device_name || !form.model) return;
    setBusy(true);
    try {
      await base44.entities.Device.create({
        ...form,
        profile_id: profile?.id,
        is_company_device: true,
        company_name: profile?.company_name || "",
        is_protected: true,
      });
      setAdding(false);
      setForm({ device_name: "", model: "", manufacturer: "", imei: "", device_type: "laptop" });
      onReload();
    } catch (e) {} finally { setBusy(false); }
  };

  const removeDevice = async (id) => {
    if (!confirm("Remove this device from the account?")) return;
    setBusy(true);
    try { await base44.entities.Device.delete(id); onReload(); } catch (e) {} finally { setBusy(false); }
  };

  const changeOwner = async (id) => {
    if (!ownerForm.company_name) return;
    setBusy(true);
    try {
      await base44.entities.Device.update(id, { company_name: ownerForm.company_name });
      setOwnerFor(null); setOwnerForm({ company_name: "" }); onReload();
    } catch (e) {} finally { setBusy(false); }
  };

  return (
    <div className="max-w-5xl space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-white">Device Management</h1>
          <p className="text-xs text-slate-400 mt-0.5">Add, remove, or transfer ownership of devices on this account.</p>
        </div>
        <button onClick={() => setAdding(true)} className="flex items-center gap-2 px-4 py-2 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold hover:bg-cyan-400">
          <Plus className="w-4 h-4" /> Add Device
        </button>
      </div>

      <div className="grid md:grid-cols-2 gap-3">
        {devices.map((d) => {
          const Icon = d.device_type === "phone" ? Smartphone : Laptop;
          return (
            <div key={d.id} className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
              <div className="flex items-start justify-between">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-lg bg-cyan-500/10 flex items-center justify-center"><Icon className="w-5 h-5 text-cyan-400" /></div>
                  <div>
                    <div className="text-sm font-bold text-white">{d.device_name}</div>
                    <div className="text-xs text-slate-400">{d.model} · {d.manufacturer || "—"}</div>
                  </div>
                </div>
                {d.is_protected && <span className="text-[10px] px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/30">Protected</span>}
              </div>
              <div className="mt-3 grid grid-cols-2 gap-2 text-xs">
                <div><span className="text-slate-500">UID:</span> <span className="font-mono text-slate-300">{d.device_uid || "—"}</span></div>
                <div><span className="text-slate-500">Owner:</span> <span className="text-slate-300">{d.company_name || profile?.company_name || "—"}</span></div>
                <div><span className="text-slate-500">IMEI:</span> <span className="font-mono text-slate-300">{d.imei || "—"}</span></div>
                <div><span className="text-slate-500">Type:</span> <span className="text-slate-300 capitalize">{d.device_type}</span></div>
              </div>
              <div className="mt-3 flex gap-2">
                <button onClick={() => { setOwnerFor(d.id); setOwnerForm({ company_name: d.company_name || "" }); }} className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg bg-slate-800 text-slate-200 hover:bg-slate-700">
                  <UserCog className="w-3.5 h-3.5" /> Change Owner
                </button>
                <button onClick={() => removeDevice(d.id)} className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg bg-red-500/10 text-red-400 hover:bg-red-500/20">
                  <Trash2 className="w-3.5 h-3.5" /> Remove
                </button>
              </div>
            </div>
          );
        })}
        {devices.length === 0 && (
          <div className="col-span-2 text-center py-12 text-slate-500 text-sm bg-[#0d1424] border border-slate-800 rounded-xl">
            <Monitor className="w-8 h-8 mx-auto mb-2 text-slate-600" />
            No devices added yet. Click "Add Device" to get started.
          </div>
        )}
      </div>

      {/* Add modal */}
      {adding && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4" onClick={() => setAdding(false)}>
          <div className="bg-[#0d1424] border border-slate-700 rounded-2xl p-5 w-full max-w-md" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-sm font-bold text-white">Add Device</h3>
              <button onClick={() => setAdding(false)}><X className="w-4 h-4 text-slate-400" /></button>
            </div>
            <div className="space-y-3">
              <input value={form.device_name} onChange={(e) => setForm({ ...form, device_name: e.target.value })} placeholder="Device name" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input value={form.model} onChange={(e) => setForm({ ...form, model: e.target.value })} placeholder="Model" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input value={form.manufacturer} onChange={(e) => setForm({ ...form, manufacturer: e.target.value })} placeholder="Manufacturer" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input value={form.imei} onChange={(e) => setForm({ ...form, imei: e.target.value })} placeholder="IMEI (optional)" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white font-mono" />
              <select value={form.device_type} onChange={(e) => setForm({ ...form, device_type: e.target.value })} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="laptop">Laptop</option>
                <option value="desktop">Desktop</option>
                <option value="phone">Phone</option>
              </select>
              <button onClick={addDevice} disabled={busy} className="w-full py-2.5 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold disabled:opacity-50">{busy ? "Adding…" : "Add Device"}</button>
            </div>
          </div>
        </div>
      )}

      {/* Owner modal */}
      {ownerFor && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4" onClick={() => setOwnerFor(null)}>
          <div className="bg-[#0d1424] border border-slate-700 rounded-2xl p-5 w-full max-w-sm" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-sm font-bold text-white">Change Owner</h3>
              <button onClick={() => setOwnerFor(null)}><X className="w-4 h-4 text-slate-400" /></button>
            </div>
            <input value={ownerForm.company_name} onChange={(e) => setOwnerForm({ ...ownerForm, company_name: e.target.value })} placeholder="New owner / company name" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white mb-3" />
            <button onClick={() => changeOwner(ownerFor)} disabled={busy} className="w-full py-2.5 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold disabled:opacity-50">{busy ? "Saving…" : "Transfer Ownership"}</button>
          </div>
        </div>
      )}
    </div>
  );
}