import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { useToast } from "@/components/ui/use-toast";
import { KeyRound, Plus, Trash2, Loader2, Smartphone, Apple } from "lucide-react";

const REWARD_TYPES = [
  { id: "discount", label: "Zniżka" },
  { id: "function", label: "Funkcja" },
  { id: "device_data", label: "Dane urządzenia" },
];
const PLATFORMS = [
  { id: "both", label: "Android + iOS" },
  { id: "android", label: "Android" },
  { id: "ios", label: "iOS" },
];

export default function HiddenCodesPanel({ logAction }) {
  const { toast } = useToast();
  const [codes, setCodes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    code: "", title: "", description: "", reward_type: "function",
    reward_value: "", platform: "both", one_time: false, active: true,
  });

  const load = async () => {
    setLoading(true);
    try {
      const list = await base44.entities.HiddenCode.list("-created_date", 100);
      setCodes(list);
    } catch (e) {}
    setLoading(false);
  };
  useEffect(() => { load(); }, []);

  const create = async () => {
    if (!form.code.trim()) { toast({ title: "Podaj kod", variant: "destructive" }); return; }
    setSaving(true);
    try {
      await base44.entities.HiddenCode.create({
        code: form.code.trim(),
        title: form.title.trim(),
        description: form.description.trim(),
        reward_type: form.reward_type,
        reward_value: form.reward_value.trim(),
        platform: form.platform,
        one_time: form.one_time,
        active: form.active,
      });
      if (logAction) logAction("hidden_code", "", `Utworzono kod ${form.code.trim()} (${form.reward_type})`);
      toast({ title: "Kod zapisany" });
      setForm({ code: "", title: "", description: "", reward_type: "function", reward_value: "", platform: "both", one_time: false, active: true });
      load();
    } catch (e) {
      toast({ title: "Błąd zapisu", variant: "destructive" });
    }
    setSaving(false);
  };

  const remove = async (c) => {
    try {
      await base44.entities.HiddenCode.delete(c.id);
      if (logAction) logAction("hidden_code", "", `Usunięto kod ${c.code}`);
      toast({ title: "Kod usunięty" });
      load();
    } catch (e) {}
  };

  return (
    <div className="space-y-4">
      <div>
        <h2 className="text-xl font-bold flex items-center gap-2"><KeyRound className="w-5 h-5 text-amber-400" /> Pakiet kodów ukrytych (Android / iOS)</h2>
        <p className="text-sm text-slate-400 mt-1">Kody są przechowywane wyłącznie tutaj — nie są udostępniane publicznie. Użytkownicy wpisują je na klawiaturze telefonu w aplikacji.</p>
      </div>

      {/* Creator */}
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4 space-y-3">
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <Field label="Kod (np. *#06# lub CS-100)">
            <input value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} placeholder="*#06#" className="inp" />
          </Field>
          <Field label="Etykieta (tylko dla admina)">
            <input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} placeholder="Zniżka 20% / Odblokuj funkcję" className="inp" />
          </Field>
        </div>
        <Field label="Opis (pokazuje się użytkownikowi po odblokowaniu)">
          <input value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} placeholder="Odblokowano zniżkę 20% na pakiet Pro" className="inp" />
        </Field>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          <Field label="Typ nagrody">
            <select value={form.reward_type} onChange={(e) => setForm({ ...form, reward_type: e.target.value })} className="inp">
              {REWARD_TYPES.map((r) => <option key={r.id} value={r.id}>{r.label}</option>)}
            </select>
          </Field>
          <Field label="Wartość (np. 20% lub klucz funkcji)">
            <input value={form.reward_value} onChange={(e) => setForm({ ...form, reward_value: e.target.value })} placeholder="20%" className="inp" />
          </Field>
          <Field label="Platforma">
            <select value={form.platform} onChange={(e) => setForm({ ...form, platform: e.target.value })} className="inp">
              {PLATFORMS.map((p) => <option key={p.id} value={p.id}>{p.label}</option>)}
            </select>
          </Field>
        </div>
        <div className="flex flex-wrap items-center gap-4">
          <label className="flex items-center gap-2 text-sm text-slate-300">
            <input type="checkbox" checked={form.one_time} onChange={(e) => setForm({ ...form, one_time: e.target.checked })} className="w-4 h-4 accent-cyan-500" />
            Jednorazowy (jeden użytkownik = jedno wykorzystanie)
          </label>
          <label className="flex items-center gap-2 text-sm text-slate-300">
            <input type="checkbox" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} className="w-4 h-4 accent-cyan-500" />
            Aktywny
          </label>
          <button onClick={create} disabled={saving} className="ml-auto min-h-[44px] px-4 rounded-lg bg-gradient-to-r from-amber-500 to-orange-600 text-white text-sm font-bold flex items-center gap-1.5 disabled:opacity-50">
            {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Plus className="w-4 h-4" />} Zapisz kod
          </button>
        </div>
      </div>

      {/* List */}
      <div className="space-y-2">
        {loading ? (
          <div className="flex justify-center py-8"><Loader2 className="w-6 h-6 text-cyan-400 animate-spin" /></div>
        ) : codes.length === 0 ? (
          <p className="text-center text-slate-500 py-8 text-sm">Brak kodów. Utwórz pierwszy kod powyżej.</p>
        ) : codes.map((c) => (
          <div key={c.id} className="flex items-center gap-3 p-3 rounded-xl bg-slate-900/40 border border-slate-800">
            <KeyRound className="w-4 h-4 text-amber-400 shrink-0" />
            <div className="flex-1 min-w-0">
              <p className="text-sm font-mono font-bold">{c.code} {c.platform === "android" && <Smartphone className="w-3 h-3 inline text-emerald-400" />} {c.platform === "ios" && <Apple className="w-3 h-3 inline text-slate-300" />}</p>
              <p className="text-xs text-slate-500 truncate">{c.title || c.description || "—"} · {c.reward_type} · {c.platform} · {c.times_redeemed || 0}× użyty</p>
            </div>
            {!c.active && <span className="text-xs text-red-400">nieaktywny</span>}
            <button onClick={() => remove(c)} aria-label="Usuń kod" className="min-w-[44px] min-h-[44px] p-2 rounded-lg border border-red-500/30 text-red-400 hover:bg-red-500/10 flex items-center justify-center"><Trash2 className="w-4 h-4" /></button>
          </div>
        ))}
      </div>

      <style>{`.inp{width:100%;min-height:44px;background:#020617;border:1px solid #1e293b;border-radius:0.5rem;padding:0 0.75rem;font-size:0.875rem;color:#e2e8f0;outline:none}.inp:focus{border-color:#06b6d4}`}</style>
    </div>
  );
}

function Field({ label, children }) {
  return (
    <div>
      <label className="text-xs text-slate-400 mb-1 block">{label}</label>
      {children}
    </div>
  );
}