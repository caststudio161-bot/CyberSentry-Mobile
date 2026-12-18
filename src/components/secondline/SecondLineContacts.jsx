import React, { useState, useEffect } from "react";
import { UserPlus, Trash2, Phone, Users } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { audioSynth } from "@/lib/audioSynth";

export default function SecondLineContacts({ profile, secondNumber, dialInput, setDialInput, setSubTab }) {
  const [contacts, setContacts] = useState([]);
  const [name, setName] = useState("");
  const [number, setNumber] = useState("");

  const load = async () => {
    try {
      const list = await base44.entities.SecondLineContact.filter({ profile_id: profile.id, line_number: secondNumber.phone_number }, "-created_date", 100);
      setContacts(list);
    } catch (e) {}
  };
  useEffect(() => { load(); }, [profile.id, secondNumber.phone_number]);

  const add = async () => {
    if (!name.trim() || !number.trim()) return;
    try {
      const created = await base44.entities.SecondLineContact.create({ profile_id: profile.id, name: name.trim(), number: number.trim(), line_number: secondNumber.phone_number });
      setContacts((p) => [created, ...p]);
      setName(""); setNumber("");
      audioSynth.playTone(800, "sine", 0.1);
    } catch (e) {}
  };

  const remove = async (c) => {
    try { await base44.entities.SecondLineContact.delete(c.id); } catch (e) {}
    setContacts((p) => p.filter((x) => x.id !== c.id));
  };

  const call = (c) => {
    setDialInput(c.number);
    setSubTab("dialer");
    audioSynth.playTone(650, "sine", 0.08);
  };

  return (
    <div className="space-y-4">
      <div className="rounded-2xl bg-slate-950/80 border border-slate-800 p-4 space-y-2">
        <h4 className="text-xs font-bold text-white uppercase tracking-wider flex items-center gap-1.5"><Users className="w-3.5 h-3.5 text-cyan-400" /> Kontakty drugiej linii</h4>
        <div className="flex flex-wrap gap-2">
          <input value={name} onChange={(e) => setName(e.target.value)} placeholder="Imię" className="flex-1 min-w-[100px] bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
          <input value={number} onChange={(e) => setNumber(e.target.value)} placeholder="Numer" className="flex-1 min-w-[120px] bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
          <button onClick={add} className="min-h-[44px] px-3 rounded-lg bg-cyan-500 hover:bg-cyan-400 text-slate-950 text-sm font-bold flex items-center gap-1.5">
            <UserPlus className="w-4 h-4" /> Dodaj
          </button>
        </div>
      </div>

      <div className="space-y-2">
        {contacts.length === 0 ? (
          <p className="text-xs text-slate-500 text-center py-4">Brak kontaktów. Dodaj kontakt, aby szybko dzwonić z drugiego numeru.</p>
        ) : (
          contacts.map((c) => (
            <div key={c.id} className="flex items-center justify-between p-3 rounded-xl bg-slate-950 border border-slate-800">
              <div>
                <p className="text-sm text-white">{c.name}</p>
                <p className="text-xs font-mono text-slate-400">{c.number}</p>
              </div>
              <div className="flex gap-1.5">
                <button onClick={() => call(c)} className="min-h-[44px] px-3 py-1.5 rounded-lg bg-emerald-500 hover:bg-emerald-400 text-slate-950 text-xs font-bold flex items-center gap-1">
                  <Phone className="w-3.5 h-3.5" /> Zadzwoń
                </button>
                <button onClick={() => remove(c)} aria-label="Usuń kontakt" className="min-w-[44px] min-h-[44px] flex items-center justify-center text-red-400 hover:text-red-300">
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}