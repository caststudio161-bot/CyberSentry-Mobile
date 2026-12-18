import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import { Users, Plus, Trash2, Link2, Link2Off, X, Eye } from "lucide-react";

export default function ParentalControlPanel({ profile, members, onReload }) {
  const [adding, setAdding] = useState(false);
  const [form, setForm] = useState({ name: "", age: 10, device_name: "", daily_limit_min: 120, bedtime: "21:00" });
  const [busy, setBusy] = useState(false);

  const add = async () => {
    if (!form.name) return;
    setBusy(true);
    try {
      await base44.entities.FamilyMember.create({ ...form, avatar_color: "cyan", paired: false });
      setAdding(false); setForm({ name: "", age: 10, device_name: "", daily_limit_min: 120, bedtime: "21:00" });
      onReload();
    } catch (e) {} finally { setBusy(false); }
  };

  const togglePair = async (m) => {
    setBusy(true);
    try { await base44.entities.FamilyMember.update(m.id, { paired: !m.paired }); onReload(); } catch (e) {} finally { setBusy(false); }
  };

  const remove = async (id) => {
    if (!confirm("Remove this family member?")) return;
    setBusy(true);
    try { await base44.entities.FamilyMember.delete(id); onReload(); } catch (e) {} finally { setBusy(false); }
  };

  const lock = async (m) => {
    setBusy(true);
    try { await base44.entities.FamilyMember.update(m.id, { is_locked: !m.is_locked }); onReload(); } catch (e) {} finally { setBusy(false); }
  };

  return (
    <div className="max-w-5xl space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-white">Parental Control</h1>
          <p className="text-xs text-slate-400 mt-0.5">Manage devices added to Safe Family — pair, lock, or remove.</p>
        </div>
        <button onClick={() => setAdding(true)} className="flex items-center gap-2 px-4 py-2 rounded-lg bg-emerald-500 text-slate-950 text-sm font-bold hover:bg-emerald-400">
          <Plus className="w-4 h-4" /> Add Member
        </button>
      </div>

      <div className="grid md:grid-cols-2 gap-3">
        {members.map((m) => (
          <div key={m.id} className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
            <div className="flex items-start justify-between">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-full bg-emerald-500/10 flex items-center justify-center"><Users className="w-5 h-5 text-emerald-400" /></div>
                <div>
                  <div className="text-sm font-bold text-white">{m.name}</div>
                  <div className="text-xs text-slate-400">{m.age} yrs · {m.device_name || "no device"}</div>
                </div>
              </div>
              {m.paired
                ? <span className="text-[10px] px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/30 flex items-center gap-1"><Link2 className="w-3 h-3" /> Paired</span>
                : <span className="text-[10px] px-2 py-0.5 rounded-full bg-slate-700 text-slate-400 flex items-center gap-1"><Link2Off className="w-3 h-3" /> Unpaired</span>}
            </div>
            <div className="mt-3 grid grid-cols-2 gap-2 text-xs">
              <div><span className="text-slate-500">Screen time:</span> <span className="text-slate-300">{m.screen_time_today_min || 0}/{m.daily_limit_min || 120} min</span></div>
              <div><span className="text-slate-500">Bedtime:</span> <span className="text-slate-300">{m.bedtime || "21:00"}</span></div>
            </div>
            <div className="mt-3 flex gap-2 flex-wrap">
              <button onClick={() => togglePair(m)} disabled={busy} className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg bg-slate-800 text-slate-200 hover:bg-slate-700">
                {m.paired ? <><Link2Off className="w-3.5 h-3.5" /> Unpair</> : <><Link2 className="w-3.5 h-3.5" /> Pair</>}
              </button>
              <button onClick={() => lock(m)} disabled={busy} className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg bg-amber-500/10 text-amber-400 hover:bg-amber-500/20">
                <Eye className="w-3.5 h-3.5" /> {m.is_locked ? "Unlock" : "Lock"}
              </button>
              <button onClick={() => remove(m.id)} disabled={busy} className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg bg-red-500/10 text-red-400 hover:bg-red-500/20">
                <Trash2 className="w-3.5 h-3.5" /> Remove
              </button>
            </div>
          </div>
        ))}
        {members.length === 0 && (
          <div className="col-span-2 text-center py-12 text-slate-500 text-sm bg-[#0d1424] border border-slate-800 rounded-xl">
            <Users className="w-8 h-8 mx-auto mb-2 text-slate-600" />No family members yet.
          </div>
        )}
      </div>

      {adding && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 p-4" onClick={() => setAdding(false)}>
          <div className="bg-[#0d1424] border border-slate-700 rounded-2xl p-5 w-full max-w-md" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-sm font-bold text-white">Add Family Member</h3>
              <button onClick={() => setAdding(false)}><X className="w-4 h-4 text-slate-400" /></button>
            </div>
            <div className="space-y-3">
              <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Name" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input type="number" value={form.age} onChange={(e) => setForm({ ...form, age: parseInt(e.target.value) || 0 })} placeholder="Age" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input value={form.device_name} onChange={(e) => setForm({ ...form, device_name: e.target.value })} placeholder="Device name" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <div className="grid grid-cols-2 gap-3">
                <input type="number" value={form.daily_limit_min} onChange={(e) => setForm({ ...form, daily_limit_min: parseInt(e.target.value) || 0 })} placeholder="Daily limit (min)" className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
                <input value={form.bedtime} onChange={(e) => setForm({ ...form, bedtime: e.target.value })} placeholder="Bedtime" className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              </div>
              <button onClick={add} disabled={busy} className="w-full py-2.5 rounded-lg bg-emerald-500 text-slate-950 text-sm font-bold disabled:opacity-50">{busy ? "Adding…" : "Add Member"}</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}