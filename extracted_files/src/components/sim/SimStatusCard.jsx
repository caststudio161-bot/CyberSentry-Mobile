import React from "react";
import { Signal, CreditCard, Phone, Network as NetworkIcon, AlertTriangle, ShieldCheck, Copy, PhoneForwarded } from "lucide-react";

// Karta statusu karty SIM: zasięg, sieć, numer, ICCID, operator, status klonowania/przechwycenia.
export default function SimStatusCard({ sim, live }) {
  const bars = live?.signal_bars ?? sim?.signal_bars ?? 0;
  const netType = live?.network_type ?? sim?.network_type ?? "—";
  const status = sim?.sim_status || "active";
  const statusColor =
    status === "active" ? "text-emerald-400"
    : status === "inactive" ? "text-slate-400"
    : "text-amber-400";
  const statusLabel =
    status === "active" ? "Aktywna"
    : status === "inactive" ? "Nieaktywna"
    : status === "cloned_suspect" ? "Podejrzenie klonowania"
    : "Podejrzenie przechwycenia";

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
      <div className="flex items-center justify-between mb-4">
        <h3 className="font-semibold text-sm flex items-center gap-2"><CreditCard className="w-5 h-5 text-cyan-400" /> Karta SIM</h3>
        <span className={`text-xs font-bold flex items-center gap-1 ${statusColor}`}>
          {sim?.cloned_flag || sim?.hijack_flag ? <AlertTriangle className="w-3.5 h-3.5" /> : <ShieldCheck className="w-3.5 h-3.5" />}
          {statusLabel}
        </span>
      </div>
      <div className="grid grid-cols-2 gap-3 text-sm">
        <Param icon={Phone} label="Numer z SIM" value={sim?.phone_number || "—"} mono />
        <Param icon={CreditCard} label="ICCID" value={sim?.iccid ? `${sim.iccid.slice(0, 6)}…${sim.iccid.slice(-4)}` : "—"} mono />
        <Param icon={NetworkIcon} label="Operator" value={sim?.carrier || "—"} />
        <Param icon={Signal} label="Zasięg" value={`${bars}/4 ${"▮".repeat(bars)}${"▯".repeat(4 - bars)}`} mono />
        <Param icon={NetworkIcon} label="Typ sieci" value={netType} />
        <Param icon={PhoneForwarded} label="Przekierowanie" value={sim?.call_forwarding || "—"} />
      </div>
      {(sim?.cloned_flag || sim?.hijack_flag) && (
        <div className="mt-4 rounded-lg bg-amber-500/10 border border-amber-500/30 p-3 text-xs text-amber-300 flex items-start gap-2">
          <Copy className="w-4 h-4 mt-0.5 shrink-0" />
          <span>
            {sim?.cloned_flag && "Wykryto podejrzenie klonowania — ICCID niezgodny z zarejestrowanym lub wykryto duplikat aktywnej sesji. "}
            {sim?.hijack_flag && "Przekierowanie połączeń na usługę inną niż operator — możliwe przechwycenie."}
          </span>
        </div>
      )}
    </div>
  );
}

function Param({ icon: Icon, label, value, mono }) {
  return (
    <div>
      <p className="text-xs text-slate-500 flex items-center gap-1"><Icon className="w-3.5 h-3.5" /> {label}</p>
      <p className={`text-sm text-slate-200 ${mono ? "font-mono" : ""} truncate`}>{value}</p>
    </div>
  );
}