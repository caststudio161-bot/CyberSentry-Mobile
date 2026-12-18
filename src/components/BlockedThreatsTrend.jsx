import React, { useMemo } from "react";
import { ResponsiveContainer, LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip } from "recharts";
import { ShieldCheck, ShieldOff } from "lucide-react";

export default function BlockedThreatsTrend({ scans = [], lang = "en" }) {
  const isPl = lang === "pl";
  const data = useMemo(() => {
    const days = [];
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    for (let i = 29; i >= 0; i--) {
      const d = new Date(today);
      d.setDate(d.getDate() - i);
      days.push({
        key: d.toISOString().slice(0, 10),
        label: d.toLocaleDateString(isPl ? "pl-PL" : "en-GB", { day: "2-digit", month: "short" }),
        blocked: 0,
      });
    }
    const map = Object.fromEntries(days.map((d) => [d.key, d]));
    scans.forEach((s) => {
      if (!s.scan_date) return;
      const key = new Date(s.scan_date).toISOString().slice(0, 10);
      if (map[key]) map[key].blocked += s.threats_blocked || 0;
    });
    return days;
  }, [scans, isPl]);

  const total = data.reduce((s, d) => s + d.blocked, 0);
  const peak = Math.max(...data.map((d) => d.blocked), 0);

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
      <div className="flex flex-wrap items-center justify-between gap-2 mb-1">
        <h3 className="font-semibold flex items-center gap-2 text-base">
          <ShieldCheck className="w-5 h-5 text-emerald-400" />
          {isPl ? "Zablokowane zagrożenia (30 dni)" : "Blocked threats (30 days)"}
        </h3>
        <div className="flex items-center gap-4 text-sm">
          <span className="text-slate-400">
            {isPl ? "Suma" : "Total"} <b className="text-emerald-400">{total}</b>
          </span>
          <span className="text-slate-400">
            {isPl ? "Szczyt" : "Peak"} <b className="text-white">{peak}</b>
          </span>
        </div>
      </div>
      <p className="text-sm text-slate-500 mb-4">
        {isPl
          ? "Liczba zagrożeń zablokowanych w ciągu ostatnich 30 dni."
          : "Number of threats blocked over the last 30 days."}
      </p>

      {total === 0 ? (
        <div className="h-[260px] flex flex-col items-center justify-center text-center text-slate-500">
          <ShieldOff className="w-10 h-10 text-slate-600 mb-2" />
          <p className="text-sm">
            {isPl ? "Brak zablokowanych zagrożeń w tym okresie." : "No blocked threats in this period."}
          </p>
        </div>
      ) : (
        <ResponsiveContainer width="100%" height={280}>
          <LineChart data={data} margin={{ top: 5, right: 12, left: -15, bottom: 0 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" vertical={false} />
            <XAxis
              dataKey="label"
              tick={{ fill: "#94a3b8", fontSize: 12 }}
              tickLine={false}
              axisLine={{ stroke: "#1e293b" }}
              interval={4}
            />
            <YAxis
              tick={{ fill: "#94a3b8", fontSize: 12 }}
              allowDecimals={false}
              tickLine={false}
              axisLine={{ stroke: "#1e293b" }}
            />
            <Tooltip
              contentStyle={{
                backgroundColor: "#0a0f1c",
                border: "1px solid #1e293b",
                borderRadius: "0.75rem",
                color: "#e2e8f0",
                fontSize: 14,
              }}
              labelStyle={{ color: "#94a3b8" }}
              formatter={(v) => [v, isPl ? "Zablokowane" : "Blocked"]}
            />
            <Line
              type="monotone"
              dataKey="blocked"
              name={isPl ? "Zablokowane" : "Blocked"}
              stroke="#10b981"
              strokeWidth={2.5}
              dot={{ r: 2.5, fill: "#10b981" }}
              activeDot={{ r: 5 }}
            />
          </LineChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}