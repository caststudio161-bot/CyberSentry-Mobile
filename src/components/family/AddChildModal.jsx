import React, { useState } from "react";
import { KeyRound } from "lucide-react";

const CATEGORIES = ["porn", "gambling", "violence", "social", "games"];
const COLORS = ["cyan", "emerald", "amber", "violet"];
const COLOR_CLASS = { cyan: "from-cyan-400 to-blue-600", emerald: "from-emerald-400 to-teal-600", amber: "from-amber-400 to-orange-600", violet: "from-violet-400 to-purple-600" };

export default function AddChildModal({ open, onClose, onAdd }) {
  const [form, setForm] = useState({
    name: "", age: "", device_name: "", daily_limit_min: 120, bedtime: "21:00",
    web_filter_categories: ["porn", "gambling", "violence"], avatar_color: "cyan",
  });
  // 4-digit pairing PIN — shown to the parent, entered on the child's phone
  // (same account) to link the 2nd device and enable monitoring.
  const [pairingPin] = useState(() => Math.floor(1000 + Math.random() * 9000).toString());
  const [parentalPin, setParentalPin] = useState("");
  if (!open) return null;

  const toggleCat = (c) => setForm((f) => ({
    ...f,
    web_filter_categories: f.web_filter_categories.includes(c) ? f.web_filter_categories.filter((x) => x !== c) : [...f.web_filter_categories, c],
  }));

  const submit = () => {
    if (!form.name.trim()) return;
    onAdd({
      ...form,
      age: Number(form.age) || 0,
      daily_limit_min: Number(form.daily_limit_min) || 120,
      web_filter_categories: form.web_filter_categories.join(","),
      pairing_pin: pairingPin,
      paired: false,
      auto_scan: false,
      parental_pin: parentalPin.replace(/\D/g, "").slice(0, 4),
    });
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-md flex items-center justify-center p-4" style={{ paddingTop: "max(env(safe-area-inset-top), 1rem)", paddingBottom: "max(env(safe-area-inset-bottom), 1rem)" }}>
      <div className="bg-slate-900 border border-slate-800 rounded-2xl p-6 max-w-md w-full space-y-4 max-h-[90vh] overflow-y-auto">
        <div className="flex items-center justify-between">
          <h3 className="font-bold text-white">Dodaj członka rodziny</h3>
          <button onClick={onClose} aria-label="Close" className="min-w-[44px] min-h-[44px] flex items-center justify-center text-slate-400 hover:text-white">✕</button>
        </div>
        <div className="space-y-3">
          <Field label="Imię">
            <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm" placeholder="np. Kasia" />
          </Field>
          <div className="grid grid-cols-2 gap-3">
            <Field label="Wiek"><input type="number" value={form.age} onChange={(e) => setForm({ ...form, age: e.target.value })} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm" /></Field>
            <Field label="Urządzenie"><input value={form.device_name} onChange={(e) => setForm({ ...form, device_name: e.target.value })} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm" placeholder="np. Pixel 8" /></Field>
          </div>
          <div className="grid grid-cols-2 gap-3">
            <Field label="Limit dzienny (min)"><input type="number" value={form.daily_limit_min} onChange={(e) => setForm({ ...form, daily_limit_min: e.target.value })} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm" /></Field>
            <Field label="Blokada po"><input type="time" value={form.bedtime} onChange={(e) => setForm({ ...form, bedtime: e.target.value })} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm" /></Field>
          </div>

          {/* Pairing PIN — 2 devices, same account */}
          <div className="rounded-xl bg-cyan-500/5 border border-cyan-500/20 p-3">
            <p className="text-xs max-lg:text-sm text-cyan-300 flex items-center gap-1.5 mb-1"><KeyRound className="w-3.5 h-3.5" /> PIN parowania urządzenia</p>
            <p className="text-2xl font-mono font-bold tracking-[0.4em] text-cyan-400 text-center my-1">{pairingPin}</p>
            <p className="text-[11px] max-lg:text-sm text-slate-500">Zaloguj się tym samym kontem na telefonie dziecka, otwórz Family Safe i wpisz ten PIN, aby sparować 2. urządzenie i włączyć nadzór.</p>
          </div>

          <Field label="PIN rodzicielski (opcjonalny, 4 cyfry)">
            <input value={parentalPin} onChange={(e) => setParentalPin(e.target.value.replace(/\D/g, "").slice(0, 4))} inputMode="numeric" placeholder="••••" className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono tracking-widest" />
            <p className="text-[11px] max-lg:text-sm text-slate-500 mt-1">Zablokuje aplikację na telefonie dziecka — dziecko nie użyje jej bez tego PINu.</p>
          </Field>

          <div>
            <p className="text-xs max-lg:text-sm text-slate-400 mb-2">Filtrowane kategorie</p>
            <div className="flex flex-wrap gap-2">
              {CATEGORIES.map((c) => (
                <button key={c} onClick={() => toggleCat(c)} className={`px-3 py-1.5 rounded-full text-xs max-lg:text-sm border transition ${form.web_filter_categories.includes(c) ? "bg-cyan-500/20 text-cyan-300 border-cyan-500/40" : "bg-slate-800 text-slate-400 border-slate-700"}`}>{c}</button>
              ))}
            </div>
          </div>
          <div>
            <p className="text-xs max-lg:text-sm text-slate-400 mb-2">Kolor awatara</p>
            <div className="flex gap-2">
              {COLORS.map((c) => (
                <button key={c} onClick={() => setForm({ ...form, avatar_color: c })} className={`w-8 h-8 rounded-full bg-gradient-to-br ${COLOR_CLASS[c]} ${form.avatar_color === c ? "ring-2 ring-white" : ""}`} aria-label={c} />
              ))}
            </div>
          </div>
        </div>
        <button onClick={submit} className="w-full py-3 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold text-sm">Dodaj</button>
      </div>
    </div>
  );
}

function Field({ label, children }) {
  return <div><label className="text-xs max-lg:text-sm text-slate-400 block mb-1.5">{label}</label>{children}</div>;
}