import React, { useState, useEffect } from "react";
import { Plus, Trash2, Loader2, Smartphone, Phone, Server } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { toast } from "@/components/ui/use-toast";

// Zarządzanie numerami drugiej linii: dodawanie własnego numeru (z APN/serwerem
// API operatora z ustawień SIM), usuwanie numerów oraz podgląd wygenerowanych/eSIM.
export default function NumberManager({ profile, onChanged }) {
  const [numbers, setNumbers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [form, setForm] = useState({ phone_number: "", label: "Własny numer", apn: "", carrier: "" });
  const [saving, setSaving] = useState(false);
  const [removing, setRemoving] = useState(null);

  const load = async () => {
    if (!profile?.id) return;
    setLoading(true);
    try {
      const ns = await base44.entities.PhoneNumber.filter({ profile_id: profile.id, line_role: "second" });
      setNumbers(ns);
    } catch (_) {}
    setLoading(false);
  };

  useEffect(() => { load(); }, [profile?.id]);

  const addOwn = async () => {
    const num = form.phone_number.trim();
    if (!num) { toast({ title: "Wpisz numer telefonu", variant: "destructive" }); return; }
    setSaving(true);
    try {
      await base44.entities.PhoneNumber.create({
        profile_id: profile.id,
        phone_number: num,
        label: form.label.trim() || "Własny numer",
        apn: form.apn.trim(),
        carrier: form.carrier.trim() || "Własny operator",
        line_role: "second",
        type: "standard",
        is_active: false,
        sim_status: "active",
      });
      toast({ title: "Numer dodany", description: num });
      setForm({ phone_number: "", label: "Własny numer", apn: "", carrier: "" });
      load();
      onChanged?.();
    } catch (e) {
      toast({ title: "Nie udało się dodać", description: e.message, variant: "destructive" });
    }
    setSaving(false);
  };

  const remove = async (n) => {
    if (!window.confirm(`Usunąć numer ${n.phone_number}? Tej operacji nie można cofnąć.`)) return;
    setRemoving(n.id);
    try {
      await base44.entities.PhoneNumber.delete(n.id);
      toast({ title: "Numer usunięty" });
      load();
      onChanged?.();
    } catch (e) {
      toast({ title: "Nie udało się usunąć", description: e.message, variant: "destructive" });
    }
    setRemoving(null);
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5 space-y-4">
      <div className="flex items-center gap-2">
        <Smartphone className="w-5 h-5 text-cyan-400" />
        <h3 className="font-semibold">Zarządzanie numerami (własny / wygenerowany / eSIM)</h3>
      </div>

      {/* Dodaj własny numer */}
      <div className="rounded-xl bg-slate-950/40 border border-slate-800 p-4 space-y-3">
        <p className="text-sm text-slate-300 font-medium flex items-center gap-1.5"><Plus className="w-4 h-4 text-cyan-400" /> Dodaj własny numer</p>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
          <label className="text-xs text-slate-400 space-y-1 block">
            <span className="flex items-center gap-1"><Phone className="w-3 h-3" /> Numer telefonu (E.164)</span>
            <input value={form.phone_number} onChange={(e) => setForm({ ...form, phone_number: e.target.value })} placeholder="+48 600 000 000" className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
          </label>
          <label className="text-xs text-slate-400 space-y-1 block">
            <span className="flex items-center gap-1"><Server className="w-3 h-3" /> APN / nazwa serwera API operatora (z ustawień SIM)</span>
            <input value={form.apn} onChange={(e) => setForm({ ...form, apn: e.target.value })} placeholder="np. internet / syncpower.mnc.mcc.gprs" className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
          </label>
          <label className="text-xs text-slate-400 space-y-1 block">
            <span>Etykieta</span>
            <input value={form.label} onChange={(e) => setForm({ ...form, label: e.target.value })} placeholder="Własny numer" className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm focus:border-cyan-500 focus:outline-none" />
          </label>
          <label className="text-xs text-slate-400 space-y-1 block">
            <span>Operator / port</span>
            <input value={form.carrier} onChange={(e) => setForm({ ...form, carrier: e.target.value })} placeholder="np. SyncPower Mobile" className="w-full min-h-[44px] bg-slate-900 border border-slate-700 rounded-lg px-3 text-sm focus:border-cyan-500 focus:outline-none" />
          </label>
        </div>
        <button onClick={addOwn} disabled={saving} className="w-full sm:w-auto min-h-[44px] px-4 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-50">
          {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Plus className="w-4 h-4" />} Dodaj numer
        </button>
        <p className="text-[11px] text-slate-500">Nazwę APN / serwera API operatora znajdziesz w ustawieniach SIM w telefonie (Ustawienia → Sieć → Nazwy punktów dostępu / APN).</p>
      </div>

      {/* Istniejące numery — usuwanie */}
      <div>
        <p className="text-sm text-slate-300 font-medium mb-2">Twoje numery drugiej linii</p>
        {loading ? (
          <div className="flex items-center justify-center py-4"><Loader2 className="w-5 h-5 text-cyan-400 animate-spin" /></div>
        ) : numbers.length === 0 ? (
          <p className="text-xs text-slate-500 text-center py-3">Brak numerów. Wygeneruj nowy lub dodaj własny powyżej.</p>
        ) : (
          <div className="space-y-2">
            {numbers.map((n) => (
              <div key={n.id} className="flex items-center gap-3 p-3 rounded-lg bg-slate-950/40 border border-slate-800">
                <Phone className="w-4 h-4 text-slate-400 shrink-0" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-mono truncate">{n.phone_number}</p>
                  <p className="text-xs text-slate-500 truncate">{n.label}{n.carrier ? ` · ${n.carrier}` : ""}{n.apn ? ` · APN: ${n.apn}` : ""}</p>
                </div>
                <span className="text-[10px] px-1.5 py-0.5 rounded bg-cyan-500/10 text-cyan-300 border border-cyan-500/20 shrink-0">II linia</span>
                <button onClick={() => remove(n)} disabled={removing === n.id} aria-label={`Usuń ${n.phone_number}`} className="shrink-0 min-w-[40px] min-h-[40px] flex items-center justify-center rounded-lg bg-red-500/10 border border-red-500/30 text-red-400 hover:bg-red-500/20 disabled:opacity-60">
                  {removing === n.id ? <Loader2 className="w-4 h-4 animate-spin" /> : <Trash2 className="w-4 h-4" />}
                </button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}