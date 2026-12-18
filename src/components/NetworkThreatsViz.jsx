import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Network, ShieldAlert, Ban, Loader2, AlertTriangle } from "lucide-react";
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid, PieChart, Pie, Cell, Legend } from "recharts";

// Wizualizacja zagrożeń sieciowych: skany sieci/Wi-Fi/DNS, zablokowane IP.
// Pokazuje podsumowanie, wykres słupkowy (7 dni) podziału wg typu, wykres
// kołowy wg źródła oraz listę ostatnio zablokowanych adresów IP.
const NET_TYPES = ["network", "wifi", "dns"];
const TYPE_META = {
  network: { label: "Skan sieci", color: "#06b6d4" },
  wifi: { label: "Wi-Fi", color: "#8b5cf6" },
  dns: { label: "DNS", color: "#f59e0b" },
  ip: { label: "Zablokowane IP", color: "#ef4444" },
};

export default function NetworkThreatsViz({ profile }) {
  const [scans, setScans] = useState([]);
  const [ips, setIps] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    if (!profile?.id) { setLoading(false); return; }
    try {
      const [all, q] = await Promise.all([
        base44.entities.ScanLog.filter({ profile_id: profile.id }, "-scan_date", 120),
        base44.entities.Quarantine.filter({ profile_id: profile.id, item_type: "ip" }, "-created_date", 50),
      ]);
      setScans((all || []).filter((s) => NET_TYPES.includes(s.scan_type)));
      setIps((q || []).filter((x) => x.status === "quarantined"));
    } catch (e) {}
    setLoading(false);
  };
  useEffect(() => { load(); }, [profile?.id]);

  const days = Array.from({ length: 7 }, (_, i) => {
    const d = new Date(); d.setDate(d.getDate() - (6 - i)); d.setHours(0, 0, 0, 0);
    return d;
  });
  const dayLabel = (d) => d.toLocaleDateString("pl-PL", { weekday: "short", day: "numeric" });
  const byDay = days.map((d) => {
    const next = new Date(d); next.setDate(next.getDate() + 1);
    const inDay = scans.filter((s) => { const sd = new Date(s.scan_date); return sd >= d && sd < next; });
    return {
      label: dayLabel(d),
      network: inDay.filter((s) => s.scan_type === "network").reduce((a, s) => a + (s.threats_found || 0), 0),
      wifi: inDay.filter((s) => s.scan_type === "wifi").reduce((a, s) => a + (s.threats_found || 0), 0),
      dns: inDay.filter((s) => s.scan_type === "dns").reduce((a, s) => a + (s.threats_found || 0), 0),
    };
  });

  const totalThreats = scans.reduce((a, s) => a + (s.threats_found || 0), 0);
  const totalBlocked = scans.reduce((a, s) => a + (s.threats_blocked || 0), 0);
  const netScans = scans.length;

  const pieData = NET_TYPES
    .map((tk) => ({ name: TYPE_META[tk].label, value: scans.filter((s) => s.scan_type === tk).reduce((a, s) => a + (s.threats_found || 0), 0), color: TYPE_META[tk].color }))
    .filter((x) => x.value > 0);
  if (ips.length) pieData.push({ name: TYPE_META.ip.label, value: ips.length, color: TYPE_META.ip.color });

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
      <h3 className="font-semibold mb-4 flex items-center gap-2 text-sm"><ShieldAlert className="w-5 h-5 text-cyan-400" /> Zagrożenia sieciowe</h3>

      {loading ? (
        <div className="flex items-center justify-center py-8"><Loader2 className="w-6 h-6 text-cyan-400 animate-spin" /></div>
      ) : totalThreats === 0 && ips.length === 0 ? (
        <div className="text-center py-8">
          <ShieldAlert className="w-10 h-10 text-emerald-400/60 mx-auto mb-2" />
          <p className="text-sm text-slate-400">Brak zagrożeń sieciowych. Uruchom skan sieci, Wi-Fi lub DNS, aby zebrać dane.</p>
        </div>
      ) : (
        <>
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 mb-5">
            <Stat icon={Network} label="Skanów sieci" value={netScans} color="cyan" />
            <Stat icon={AlertTriangle} label="Wykryte zagrożenia" value={totalThreats} color="amber" />
            <Stat icon={ShieldAlert} label="Zablokowane" value={totalBlocked} color="emerald" />
            <Stat icon={Ban} label="Zablokowane IP" value={ips.length} color="red" />
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
            <div className="rounded-xl bg-slate-950/40 border border-slate-800 p-4">
              <p className="text-xs text-slate-500 mb-3">Zagrożenia sieciowe · ostatnie 7 dni</p>
              <ResponsiveContainer width="100%" height={180}>
                <BarChart data={byDay} margin={{ top: 4, right: 4, left: -18, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" vertical={false} />
                  <XAxis dataKey="label" tick={{ fill: "#64748b", fontSize: 11 }} axisLine={{ stroke: "#1e293b" }} tickLine={false} />
                  <YAxis tick={{ fill: "#64748b", fontSize: 11 }} axisLine={false} tickLine={false} allowDecimals={false} />
                  <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #1e293b", borderRadius: 8, fontSize: 12 }} labelStyle={{ color: "#cbd5e1" }} />
                  <Bar dataKey="network" stackId="a" fill="#06b6d4" name="Sieć" />
                  <Bar dataKey="wifi" stackId="a" fill="#8b5cf6" name="Wi-Fi" />
                  <Bar dataKey="dns" stackId="a" fill="#f59e0b" name="DNS" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
              <div className="flex flex-wrap gap-3 mt-2">
                {NET_TYPES.map((tk) => (<Leg key={tk} color={TYPE_META[tk].color} label={TYPE_META[tk].label} />))}
              </div>
            </div>

            <div className="rounded-xl bg-slate-950/40 border border-slate-800 p-4">
              <p className="text-xs text-slate-500 mb-3">Podział wg źródła</p>
              {pieData.length === 0 ? <p className="text-xs text-slate-500 py-8 text-center">Brak danych</p> : (
                <ResponsiveContainer width="100%" height={180}>
                  <PieChart>
                    <Pie data={pieData} dataKey="value" nameKey="name" cx="50%" cy="50%" innerRadius={45} outerRadius={75} paddingAngle={2}>
                      {pieData.map((d, i) => (<Cell key={i} fill={d.color} />))}
                    </Pie>
                    <Tooltip contentStyle={{ background: "#0a0f1c", border: "1px solid #1e293b", borderRadius: 8, fontSize: 12 }} />
                    <Legend iconType="circle" wrapperStyle={{ fontSize: 11, color: "#94a3b8" }} />
                  </PieChart>
                </ResponsiveContainer>
              )}
            </div>
          </div>

          {ips.length > 0 && (
            <div className="mt-4">
              <p className="text-xs text-slate-500 mb-2 flex items-center gap-1.5"><Ban className="w-3.5 h-3.5 text-red-400" /> Ostatnio zablokowane adresy IP</p>
              <div className="space-y-1.5 max-h-40 overflow-y-auto">
                {ips.slice(0, 8).map((q) => (
                  <div key={q.id} className="flex items-center gap-2 p-2 rounded-lg bg-slate-950/50">
                    <Ban className="w-3.5 h-3.5 text-red-400 shrink-0" />
                    <span className="text-xs font-mono text-slate-300 truncate flex-1">{q.name}</span>
                    <span className="text-[10px] text-slate-500 truncate hidden sm:inline">{q.detail || q.threat_type}</span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
}

function Stat({ icon: Icon, label, value, color }) {
  const c = { cyan: "text-cyan-400 bg-cyan-500/10", amber: "text-amber-400 bg-amber-500/10", emerald: "text-emerald-400 bg-emerald-500/10", red: "text-red-400 bg-red-500/10" }[color];
  return (
    <div className="rounded-xl bg-slate-950/40 border border-slate-800 p-3">
      <div className={`w-8 h-8 rounded-lg ${c} flex items-center justify-center mb-1.5`}><Icon className="w-4 h-4" /></div>
      <p className="text-[11px] text-slate-500">{label}</p>
      <p className="text-lg font-bold">{value}</p>
    </div>
  );
}
function Leg({ color, label }) {
  return <span className="flex items-center gap-1.5 text-[11px] text-slate-400"><span className="w-2.5 h-2.5 rounded-full" style={{ background: color }} /> {label}</span>;
}