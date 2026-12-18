import React, { useMemo } from "react";
import { ResponsiveContainer, PieChart, Pie, Cell, Legend, Tooltip } from "recharts";
import { ShieldCheck, ShieldOff } from "lucide-react";

const COLORS = ["#06b6d4", "#10b981", "#f59e0b", "#8b5cf6", "#f43f5e", "#3b82f6", "#ec4899"];

const LABELS = {
  pl: { antivirus: "Antywirus", network: "Sieć", wifi: "Wi-Fi", dns: "DNS", data_leak: "Wyciek danych", full: "Pełny skan", other: "Inne" },
  en: { antivirus: "Antivirus", network: "Network", wifi: "Wi-Fi", dns: "DNS", data_leak: "Data leak", full: "Full scan", other: "Other" },
};

// Pie chart of blocked threats over the last 7 days, broken down by scan type.
export default function BlockedThreatsPieChart({ scans = [], lang = "en" }) {
  const isPl = lang === "pl";
  const L = isPl ? LABELS.pl : LABELS.en;

  const data = useMemo(() => {
    const since = new Date();
    since.setDate(since.getDate() - 7);
    since.setHours(0, 0, 0, 0);
    const byType = {};
    scans.forEach((s) => {
      if (!s.scan_date) return;
      if (new Date(s.scan_date) < since) return;
      const b = s.threats_blocked || 0;
      if (b <= 0) return;
      const t = s.scan_type || "other";
      byType[t] = (byType[t] || 0) + b;
    });
    return Object.entries(byType).map(([key, value]) => ({ name: L[key] || key, key, value }));
  }, [scans, L]);

  const total = data.reduce((s, d) => s + d.value, 0);

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
      <div className="flex flex-wrap items-center justify-between gap-2 mb-1">
        <h3 className="font-semibold flex items-center gap-2 text-base">
          <ShieldCheck className="w-5 h-5 text-cyan-400" />
          {isPl ? "Zablokowane zagrożenia (7 dni)" : "Blocked threats (7 days)"}
        </h3>
        <span className="text-sm text-slate-400">{isPl ? "Suma" : "Total"} <b className="text-cyan-400">{total}</b></span>
      </div>
      <p className="text-sm text-slate-500 mb-4">
        {isPl ? "Rozkład zablokowanych zagrożeń sieciowych według typu skanu — ostatni tydzień." : "Breakdown of blocked network threats by scan type — last week."}
      </p>

      {total === 0 ? (
        <div className="h-[260px] flex flex-col items-center justify-center text-center text-slate-500">
          <ShieldOff className="w-10 h-10 text-slate-600 mb-2" />
          <p className="text-sm">{isPl ? "Brak zablokowanych zagrożeń w ostatnim tygodniu." : "No blocked threats in the last week."}</p>
        </div>
      ) : (
        <ResponsiveContainer width="100%" height={280}>
          <PieChart>
            <Pie
              data={data}
              dataKey="value"
              nameKey="name"
              cx="50%"
              cy="50%"
              outerRadius={90}
              innerRadius={45}
              paddingAngle={2}
              label={({ name, value }) => `${name}: ${value}`}
              labelLine={false}
            >
              {data.map((entry, i) => (
                <Cell key={entry.key} fill={COLORS[i % COLORS.length]} stroke="#0a0f1c" strokeWidth={2} />
              ))}
            </Pie>
            <Tooltip
              contentStyle={{ backgroundColor: "#0a0f1c", border: "1px solid #1e293b", borderRadius: "0.75rem", color: "#e2e8f0", fontSize: 14 }}
              formatter={(v) => [v, isPl ? "Zablokowane" : "Blocked"]}
            />
            <Legend wrapperStyle={{ fontSize: 12, color: "#94a3b8" }} iconType="circle" />
          </PieChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}