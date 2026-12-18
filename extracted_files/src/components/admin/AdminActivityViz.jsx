import React, { useEffect, useState } from "react";
import { base44 } from "@/api/base44Client";
import { Activity, MapPin, Siren, ScanLine, Users, Smartphone, Loader2 } from "lucide-react";
import { AreaChart, Area, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from "recharts";

// Admin activity visualization: trend charts (scans, SOS, new accounts, device
// activations over the last 14 days) + a live location map of recent LocationPing
// pings (OpenStreetMap embed — no extra deps). Self-contained; loaded by the
// Admin "Activity" tab.
const DAYS = 14;

function dayKey(d) { return d.toISOString().slice(0, 10); }
function dayLabel(d) { return d.toLocaleDateString([], { month: "2-digit", day: "2-digit" }); }

export default function AdminActivityViz() {
  const [loading, setLoading] = useState(true);
  const [scans, setScans] = useState([]);
  const [sos, setSos] = useState([]);
  const [profiles, setProfiles] = useState([]);
  const [devices, setDevices] = useState([]);
  const [pings, setPings] = useState([]);

  useEffect(() => {
    (async () => {
      try {
        const since = new Date(Date.now() - DAYS * 24 * 60 * 60 * 1000).toISOString();
        const [s, so, pr, dv, pg] = await Promise.all([
          base44.entities.ScanLog.filter({ scan_date: { $gte: since } }, "-scan_date", 500),
          base44.entities.SosAlert.filter({ triggered_at: { $gte: since } }, "-triggered_at", 200),
          base44.entities.UserProfile.filter({ created_date: { $gte: since } }, "-created_date", 200),
          base44.entities.Device.filter({ created_date: { $gte: since } }, "-created_date", 200),
          base44.entities.LocationPing.list("-created_date", 50),
        ]);
        setScans(s || []); setSos(so || []); setProfiles(pr || []); setDevices(dv || []); setPings((pg || []).filter((p) => p.lat && p.lng));
      } catch (_) {}
      setLoading(false);
    })();
  }, []);

  if (loading) return <div className="flex justify-center py-16"><Loader2 className="w-8 h-8 text-cyan-400 animate-spin" /></div>;

  // Build per-day buckets for the last DAYS days
  const buckets = [];
  for (let i = DAYS - 1; i >= 0; i--) {
    const d = new Date(Date.now() - i * 86400000);
    const k = dayKey(d);
    buckets.push({
      date: dayLabel(d),
      scans: (scans.filter((s) => (s.scan_date || "").slice(0, 10) === k)).length,
      sos: (sos.filter((s) => (s.triggered_at || "").slice(0, 10) === k)).length,
      accounts: (profiles.filter((p) => (p.created_date || "").slice(0, 10) === k)).length,
      devices: (devices.filter((p) => (p.created_date || "").slice(0, 10) === k)).length,
    });
  }
  const totals = buckets.reduce((a, b) => ({ scans: a.scans + b.scans, sos: a.sos + b.sos, accounts: a.accounts + b.accounts, devices: a.devices + b.devices }), { scans: 0, sos: 0, accounts: 0, devices: 0 });

  // Map bbox from pings
  let mapSrc = "";
  if (pings.length) {
    const lats = pings.map((p) => p.lat), lngs = pings.map((p) => p.lng);
    const minLat = Math.min(...lats), maxLat = Math.max(...lats);
    const minLng = Math.min(...lngs), maxLng = Math.max(...lngs);
    const pad = 0.02;
    const bbox = `${minLng - pad},${minLat - pad},${maxLng + pad},${maxLat + pad}`;
    const marker = pings.slice(0, 5).map((p) => `${p.lat},${p.lng}`).join(",");
    mapSrc = `https://www.openstreetmap.org/export/embed.html?bbox=${bbox}&layer=mapnik&marker=${marker}`;
  }

  return (
    <div className="space-y-4">
      <h2 className="text-xl font-bold flex items-center gap-2"><Activity className="w-6 h-6 text-cyan-400" /> Aktywność (ostatnie {DAYS} dni)</h2>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <Stat icon={ScanLine} label="Skany" value={totals.scans} color="cyan" />
        <Stat icon={Siren} label="Alerty SOS" value={totals.sos} color="red" />
        <Stat icon={Users} label="Nowe konta" value={totals.accounts} color="emerald" />
        <Stat icon={Smartphone} label="Aktywacje urządzeń" value={totals.devices} color="violet" />
      </div>

      {/* Scans + SOS trend */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
        <h3 className="font-semibold text-sm mb-3">Skany i SOS — trend</h3>
        <ResponsiveContainer width="100%" height={200}>
          <AreaChart data={buckets} margin={{ top: 5, right: 10, left: -20, bottom: 0 }}>
            <defs>
              <linearGradient id="aScans" x1="0" y1="0" x2="0" y2="1"><stop offset="5%" stopColor="#06b6d4" stopOpacity={0.5} /><stop offset="95%" stopColor="#06b6d4" stopOpacity={0} /></linearGradient>
              <linearGradient id="aSos" x1="0" y1="0" x2="0" y2="1"><stop offset="5%" stopColor="#ef4444" stopOpacity={0.5} /><stop offset="95%" stopColor="#ef4444" stopOpacity={0} /></linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
            <XAxis dataKey="date" tick={{ fill: "#94a3b8", fontSize: 10 }} tickLine={false} />
            <YAxis allowDecimals={false} tick={{ fill: "#94a3b8", fontSize: 11 }} tickLine={false} axisLine={false} />
            <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #1e293b", borderRadius: 8, fontSize: 12 }} />
            <Area type="monotone" dataKey="scans" name="Skany" stroke="#06b6d4" strokeWidth={2} fill="url(#aScans)" />
            <Area type="monotone" dataKey="sos" name="SOS" stroke="#ef4444" strokeWidth={2} fill="url(#aSos)" />
          </AreaChart>
        </ResponsiveContainer>
      </div>

      {/* Accounts + devices bars */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
        <h3 className="font-semibold text-sm mb-3">Nowe konta i aktywacje urządzeń</h3>
        <ResponsiveContainer width="100%" height={200}>
          <BarChart data={buckets} margin={{ top: 5, right: 10, left: -20, bottom: 0 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
            <XAxis dataKey="date" tick={{ fill: "#94a3b8", fontSize: 10 }} tickLine={false} />
            <YAxis allowDecimals={false} tick={{ fill: "#94a3b8", fontSize: 11 }} tickLine={false} axisLine={false} />
            <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #1e293b", borderRadius: 8, fontSize: 12 }} />
            <Bar dataKey="accounts" name="Konta" fill="#10b981" radius={[4, 4, 0, 0]} />
            <Bar dataKey="devices" name="Urządzenia" fill="#8b5cf6" radius={[4, 4, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>

      {/* Live location map */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
        <h3 className="font-semibold text-sm mb-3 flex items-center gap-2"><MapPin className="w-4 h-4 text-cyan-400" /> Mapa aktywnych lokalizacji ({pings.length})</h3>
        {pings.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-6">Brak lokalizacji urządzeń.</p>
        ) : (
          <>
            <iframe title="Aktywne lokalizacje" src={mapSrc} className="w-full h-64 rounded-xl border border-slate-800" loading="lazy" />
            <div className="mt-3 space-y-1.5 max-h-40 overflow-y-auto">
              {pings.slice(0, 8).map((p) => (
                <a key={p.id} href={`https://www.openstreetmap.org/?mlat=${p.lat}&mlon=${p.lng}#map=17/${p.lat}/${p.lng}`} target="_blank" rel="noreferrer" className="flex items-center gap-2 text-xs text-cyan-400 hover:underline">
                  <MapPin className="w-3 h-3" /> <span className="font-mono">{p.lat?.toFixed(5)}, {p.lng?.toFixed(5)}</span>
                  <span className="text-slate-500 ml-auto">{new Date(p.created_date).toLocaleString()}</span>
                </a>
              ))}
            </div>
          </>
        )}
      </div>
    </div>
  );
}

function Stat({ icon: Icon, label, value, color }) {
  const colors = { cyan: "text-cyan-400 bg-cyan-500/10", red: "text-red-400 bg-red-500/10", emerald: "text-emerald-400 bg-emerald-500/10", violet: "text-violet-400 bg-violet-500/10" };
  return (
    <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
      <div className={`w-9 h-9 rounded-lg ${colors[color]} flex items-center justify-center mb-2`}><Icon className="w-5 h-5" /></div>
      <p className="text-xs text-slate-500">{label}</p>
      <p className="text-2xl font-bold">{value}</p>
    </div>
  );
}