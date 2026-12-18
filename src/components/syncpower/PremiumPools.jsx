import React, { useState } from "react";
import { Crown, QrCode } from "lucide-react";
import EsimQrModal from "./EsimQrModal";

export default function PremiumPools({ reservations, numbers }) {
  const [qr, setQr] = useState(null);

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5 space-y-4">
      <h3 className="font-bold flex items-center gap-2"><Crown className="w-4 h-4 text-amber-400" />Pule Premium & Wewnętrzna Centrala PBX</h3>
      {reservations.length === 0 ? (
        <p className="text-sm text-slate-500 text-center py-4">Brak rezerwacji. Wygeneruj pulę numerów powyżej, aby zarezerwować kolejne końcówki dla zespołu/rodziny.</p>
      ) : (
        <div className="space-y-3">
          {reservations.map((r) => {
            const pool = numbers.filter((n) => n.pool_id === r.id);
            return (
              <div key={r.id} className="rounded-xl border border-slate-800 bg-slate-950/50 p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="font-mono text-white font-bold">+44 {r.base_number}</p>
                    <p className="text-xs max-lg:text-sm text-slate-400">{r.type === "premium" ? "Premium VIP" : "Standard"} · {r.count} końcówek · {r.status}</p>
                  </div>
                  <span className="text-[11px] max-lg:text-sm px-2 py-0.5 rounded-full bg-cyan-500/10 text-cyan-400 border border-cyan-500/30">PBX</span>
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 mt-3">
                  {pool.map((n) => (
                    <div key={n.id} className="flex items-center justify-between p-2.5 rounded-lg bg-slate-900 border border-slate-800">
                      <div>
                        <p className="font-mono text-sm text-white">{n.phone_number}</p>
                        <p className="text-xs max-lg:text-sm text-slate-500">ext {n.extension} · {n.esim_slot}</p>
                      </div>
                      <button onClick={() => setQr(n)} className="min-h-[44px] px-3 py-1.5 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-xs max-lg:text-sm flex items-center gap-1.5">
                        <QrCode className="w-3.5 h-3.5" /> eSIM
                      </button>
                    </div>
                  ))}
                  {pool.length === 0 && <p className="text-xs max-lg:text-sm text-slate-500 col-span-full">Brak numerów powiązanych z tą pulą.</p>}
                </div>
              </div>
            );
          })}
        </div>
      )}
      <EsimQrModal number={qr} onClose={() => setQr(null)} />
    </div>
  );
}