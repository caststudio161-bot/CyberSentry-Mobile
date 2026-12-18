import React, { useState, useEffect } from "react";
import { UserPlus, Trash2, Loader2, Contact } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { audioSynth } from "@/lib/audioSynth";

export default function TelecomContacts({ profile, activeNumber }) {
  const [contacts, setContacts] = useState([]);
  const [name, setName] = useState("");
  const [number, setNumber] = useState("");
  const [loading, setLoading] = useState(true);

  const load = async () => {
    if (!profile) return;
    const c = await base44.entities.SecondLineContact.filter({ profile_id: profile.id }, "-created_date", 50);
    setContacts(c); setLoading(false);
  };
  useEffect(() => { load(); }, [profile]);

  const add = async () => {
    if (!name.trim() || !number.trim() || !profile) return;
    const created = await base44.entities.SecondLineContact.create({ profile_id: profile.id, name, number, line_number: activeNumber || "" });
    setContacts((prev) => [created, ...prev]); setName(""); setNumber("");
    audioSynth.playTone(800, "sine", 0.1);
  };
  const remove = async (id) => { await base44.entities.SecondLineContact.delete(id); setContacts((prev) => prev.filter((c) => c.id !== id)); audioSynth.playTone(300, "sine", 0.08); };

  return (
    <div className="space-y-4">
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <h4 className="font-semibold mb-3 flex items-center gap-2 text-sm"><UserPlus className="w-4 h-4 text-cyan-400" /> Add contact</h4>
        <div className="flex flex-col sm:flex-row gap-2">
          <input value={name} onChange={(e) => setName(e.target.value)} placeholder="Name" className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none" />
          <input value={number} onChange={(e) => setNumber(e.target.value)} placeholder="Number" className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
          <button onClick={add} disabled={!name.trim() || !number.trim()} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold disabled:opacity-50">Add</button>
        </div>
      </div>
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <h4 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Contact className="w-4 h-4 text-cyan-400" /> Contacts</h4>
        {loading ? <Loader2 className="w-5 h-5 animate-spin mx-auto" /> : contacts.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-4">No contacts.</p>
        ) : (
          <div className="space-y-2 max-h-72 overflow-y-auto">
            {contacts.map((c) => (
              <div key={c.id} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950">
                <div className="w-8 h-8 rounded-full bg-cyan-500/10 border border-cyan-500/30 flex items-center justify-center text-xs font-bold text-cyan-400">{c.name?.[0]}</div>
                <div className="flex-1"><p className="text-sm">{c.name}</p><p className="text-xs text-slate-500 font-mono">{c.number}</p></div>
                <button onClick={() => remove(c.id)} aria-label="Remove contact" className="min-w-[44px] min-h-[44px] flex items-center justify-center text-red-400 hover:bg-red-500/10 rounded-lg"><Trash2 className="w-4 h-4" /></button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}