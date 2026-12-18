import React, { useState, useEffect } from "react";
import { Camera, MapPin, Mic, Bell, ShieldCheck, Loader2, CheckCircle2, XCircle, AlertCircle } from "lucide-react";
import { notifyPermission, requestNotifyPermission } from "@/lib/notify";
import { toast } from "@/components/ui/use-toast";

// "Security gallery" — requests the phone permissions required for the app's
// security features & locks to work (protected-lock photo, SOS location/
// camera/mic, notifications, diagnostics). Shown on the dashboard so the user
// can grant oversight access in one place.
const PERMS = [
  {
    key: "notifications",
    label: "Powiadomienia",
    desc: "Alarmy SOS, SMS, połączenia i blokady na ekranie.",
    icon: Bell,
    status: () => {
      const p = notifyPermission();
      return p === "granted" ? "granted" : p === "denied" ? "denied" : "prompt";
    },
    request: async () => {
      const r = await requestNotifyPermission();
      return r === "granted" ? "granted" : "denied";
    },
  },
  {
    key: "camera",
    label: "Kamera",
    desc: "Ukryte zdjęcie w chronionej blokadzie i SOS.",
    icon: Camera,
    status: async () => {
      try { const r = await navigator.permissions.query({ name: "camera" }); return r.state; }
      catch { return "prompt"; }
    },
    request: async () => {
      try {
        const s = await navigator.mediaDevices.getUserMedia({ video: true });
        s.getTracks().forEach((t) => t.stop());
        return "granted";
      } catch { return "denied"; }
    },
  },
  {
    key: "location",
    label: "Lokalizacja",
    desc: "SOS z lokalizacją dziecka i diagnostyka sieci.",
    icon: MapPin,
    status: async () => {
      try { const r = await navigator.permissions.query({ name: "geolocation" }); return r.state; }
      catch { return "prompt"; }
    },
    request: async () => {
      try {
        await new Promise((res, rej) => navigator.geolocation.getCurrentPosition(res, rej, { timeout: 6000, maximumAge: 60000 }));
        return "granted";
      } catch { return "denied"; }
    },
  },
  {
    key: "microphone",
    label: "Mikrofon",
    desc: "Nagranie audio w SOS i asystent głosowy.",
    icon: Mic,
    status: async () => {
      try { const r = await navigator.permissions.query({ name: "microphone" }); return r.state; }
      catch { return "prompt"; }
    },
    request: async () => {
      try {
        const s = await navigator.mediaDevices.getUserMedia({ audio: true });
        s.getTracks().forEach((t) => t.stop());
        return "granted";
      } catch { return "denied"; }
    },
  },
];

export default function SecurityPermissionsCard() {
  const [statuses, setStatuses] = useState({});
  const [busy, setBusy] = useState(false);

  const refresh = async () => {
    const next = {};
    for (const p of PERMS) {
      try { next[p.key] = await p.status(); } catch { next[p.key] = "prompt"; }
    }
    setStatuses(next);
  };

  useEffect(() => { refresh(); }, []);

  const grantAll = async () => {
    setBusy(true);
    const next = { ...statuses };
    for (const p of PERMS) {
      try { next[p.key] = await p.request(); } catch { next[p.key] = "denied"; }
    }
    setStatuses(next);
    setBusy(false);
    const granted = Object.values(next).filter((s) => s === "granted").length;
    toast({ title: `Dostęp przyznany (${granted}/${PERMS.length})`, description: granted < PERMS.length ? "Niektóre uprawnienia odrzucone — funkcje mogą być ograniczone." : "Wszystkie funkcje bezpieczeństwa aktywne." });
  };

  const meta = (st) =>
    st === "granted" ? { icon: CheckCircle2, color: "text-emerald-400", tag: "Aktywny" }
    : st === "denied" ? { icon: XCircle, color: "text-red-400", tag: "Zablokowany" }
    : { icon: AlertCircle, color: "text-amber-400", tag: "Wymagany" };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
      <div className="flex items-center justify-between flex-wrap gap-2 mb-3">
        <div className="flex items-center gap-2">
          <ShieldCheck className="w-5 h-5 text-cyan-400" />
          <div>
            <h3 className="font-semibold text-sm">Galeria zabezpieczeń · uprawnienia telefonu</h3>
            <p className="text-xs text-slate-500">Wymagane do nadzoru, blokad, SOS i diagnostyki.</p>
          </div>
        </div>
        <button onClick={grantAll} disabled={busy} className="min-h-[40px] px-3 rounded-lg bg-cyan-500 text-slate-950 text-xs font-bold flex items-center gap-1.5 disabled:opacity-60">
          {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <ShieldCheck className="w-4 h-4" />} Udziel dostępu
        </button>
      </div>
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-2">
        {PERMS.map((p) => {
          const Icon = p.icon;
          const st = statuses[p.key] || "prompt";
          const m = meta(st);
          const MIcon = m.icon;
          return (
            <div key={p.key} className="rounded-xl bg-slate-950/50 border border-slate-800 p-3">
              <div className="flex items-center justify-between mb-1.5">
                <Icon className="w-4.5 h-4.5 text-slate-300" style={{ width: 18, height: 18 }} />
                <MIcon className={`w-4 h-4 ${m.color}`} />
              </div>
              <p className="text-xs font-semibold">{p.label}</p>
              <p className="text-[11px] text-slate-500 leading-tight mt-0.5">{p.desc}</p>
              <span className={`text-[10px] font-bold ${m.color}`}>{m.tag}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
}