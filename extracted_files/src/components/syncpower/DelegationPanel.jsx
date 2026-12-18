import React, { useState, useEffect } from "react";
import { Users, UserPlus, Trash2, CheckCircle2 } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { toast } from "@/components/ui/use-toast";

export default function DelegationPanel({ numbers }) {
  const [delegations, setDelegations] = useState([]);
  const [expanded, setExpanded] = useState(null);
  const [form, setForm] = useState({});
  const [loading, setLoading] = useState(true);

  const load = async () => {
    if (!numbers.length) { setLoading(false); return; }
    try {
      const all = await Promise.all(numbers.map((n) => base44.entities.NumberDelegation.filter({ phone_number_id: n.id })));
      setDelegations(all.flat());
    } catch (e) { console.error(e); }
    setLoading(false);
  };

  useEffect(() => { load(); }, [numbers]);

  const forNumber = (id) => delegations.filter((d) => d.phone_number_id === id && d.status === "active");

  const addDelegate = async (num) => {
    const f = form[num.id] || {};
    if (!f.email?.trim()) return;
    try {
      const created = await base44.entities.NumberDelegation.create({
        phone_number_id: num.id,
        phone_number: num.phone_number,
        delegate_email: f.email.trim(),
        delegate_name: f.name || "",
        role: f.role || "agent",
        status: "active",
      });
      setDelegations((p) => [...p, created]);
      setForm((p) => ({ ...p, [num.id]: {} }));
      toast({ title: "Delegowano dostęp", description: `${f.email} → ${num.phone_number}` });
    } catch (e) {
      toast({ title: "Błąd delegowania", description: e.message, variant: "destructive" });
    }
  };

  const revoke = async (d) => {
    const updated = await base44.entities.NumberDelegation.update(d.id, { status: "revoked" });
    setDelegations((p) => p.map((x) => (x.id === d.id ? updated : x)));
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5 space-y-4">
      <h3 className="font-bold flex items-center gap-2"><Users className="w-4 h-4 text-cyan-400" />Delegowanie numeru (Multi-Agent Routing)</h3>
      <p className="text-xs max-lg:text-sm text-slate-400">Przypisz uprawnienia do obsługi numeru innym członkom zespołu. Dostęp do współdzielonych wątków SMS i rejestru połączeń wymaga aplikacji i autoryzacji w profilu biznesowym.</p>
      {numbers.length === 0 ? (
        <p className="text-sm text-slate-500 text-center py-4">Brak numerów do delegowania.</p>
      ) : (
        <div className="space-y-2">
          {numbers.map((n) => {
            const open = expanded === n.id;
            const dels = forNumber(n.id);
            return (
              <div key={n.id} className="rounded-xl border border-slate-800 bg-slate-950/50">
                <button onClick={() => setExpanded(open ? null : n.id)} className="w-full flex items-center justify-between p-3">
                  <div className="text-left">
                    <p className="font-mono text-sm text-white">{n.phone_number}</p>
                    <p className="text-xs max-lg:text-sm text-slate-500">{dels.length} aktywnych delegatów</p>
                  </div>
                  <span className="text-xs max-lg:text-sm text-cyan-400">{open ? "Zwiń" : "Zarządzaj"}</span>
                </button>
                {open && (
                  <div className="p-3 pt-0 space-y-3">
                    <div className="flex flex-wrap gap-2">
                      <input value={form[n.id]?.email || ""} onChange={(e) => setForm((p) => ({ ...p, [n.id]: { ...(p[n.id] || {}), email: e.target.value } }))} placeholder="Email delegata" className="flex-1 min-w-[140px] bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
                      <input value={form[n.id]?.name || ""} onChange={(e) => setForm((p) => ({ ...p, [n.id]: { ...(p[n.id] || {}), name: e.target.value } }))} placeholder="Imię" className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
                      <button onClick={() => addDelegate(n)} className="min-h-[44px] px-3 py-2 rounded-lg bg-cyan-500 hover:bg-cyan-400 text-slate-950 text-sm font-bold flex items-center gap-1.5"><UserPlus className="w-4 h-4" /> Dodaj</button>
                    </div>
                    <div className="space-y-1.5">
                      {dels.map((d) => (
                        <div key={d.id} className="flex items-center justify-between p-2 rounded-lg bg-slate-900 border border-slate-800">
                          <div className="flex items-center gap-2 min-w-0">
                            <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 shrink-0" />
                            <div className="min-w-0">
                              <p className="text-sm text-white truncate">{d.delegate_email}</p>
                              {d.delegate_name && <p className="text-xs max-lg:text-sm text-slate-500">{d.delegate_name} · {d.role}</p>}
                            </div>
                          </div>
                          <button onClick={() => revoke(d)} aria-label="Revoke" className="min-h-[44px] px-3 py-2 rounded-lg bg-slate-800 text-red-400 text-xs max-lg:text-sm flex items-center gap-1"><Trash2 className="w-3.5 h-3.5" /> Cofnij</button>
                        </div>
                      ))}
                      {dels.length === 0 && <p className="text-xs max-lg:text-sm text-slate-500">Brak aktywnych delegatów.</p>}
                    </div>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}