import React, { useMemo } from "react";
import { ResponsiveContainer, AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, Legend } from "recharts";
import { Activity, ShieldCheck } from "lucide-react";

export default function WeeklyThreatTrend({ scans = [], t, lang = "en" }) {
  const isPl = lang === "pl";
  const data = useMemo(() => {
    const days = [];
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    for (let i = 6; i >= 0; i--) {
      const d = new Date(today);
      d.setDate(d.getDate() - i);
      days.push({
        key: d.toISOString().slice(0, 10),
        label: d.toLocaleDateString(isPl ? "pl-PL" : "en-GB", { weekday: "short" }),
        found: 0,
        blocked: 0,
      });
    }
    const map = Object.fromEntries(days.map((d) => [d.key, d]));
    scans.forEach((s) => {
      if (!s.scan_date) return;
      const key = new Date(s.scan_date).toISOString().slice(0, 10);
      if (map[key]) {
        map[key].found += s.threats_found || 0;
        map[key].blocked += s.threats_blocked || 0;
      }
    });
    return days;
  }, [scans, isPl]);

  const totalFound = data.reduce((s, d) => s + d.found, 0);
  const totalBlocked = data.reduce((s, d) => s + d.blocked, 0);

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
      <div className="flex flex-wrap items-center justify-between gap-2 mb-1">
        <h3 className="font-semibold flex items-center gap-2 text-base">
          <Activity className="w-5 h-5 text-cyan-400" />
          {isPl ? "Tygodniowy trend zagrożeń" : "Weekly threat trend"}
        </h3>
        <div className="flex items-center gap-4 text-sm">
          <span className="flex items-center gap-1.5 text-amber-400">
            <span className="w-2.5 h-2.5 rounded-full bg-amber-400" />
            {isPl ? "Wykryte" : "Detected"} <b className="text-white">{totalFound}</b>
          </span>
          <span className="flex items-center gap-1.5 text-emerald-400">
            <span className="w-2.5 h-2.5 rounded-full bg-emerald-400" />
            {isPl ? "Zablokowane" : "Blocked"} <b className="text-white">{totalBlocked}</b>
          </span>
        </div>
      </div>
      <p className="text-sm text-slate-500 mb-4">
        {isPl
          ? "Ostatnie 7 dni — wykryte vs zablokowane zagrożenia z logów skanowania."
          : "Last 7 days — detected vs blocked threats from scan logs."}
      </p>

      {totalFound === 0 && totalBlocked === 0 ? (
        <div className="h-[260px] flex flex-col items-center justify-center text-center text-slate-500">
          <ShieldCheck className="w-10 h-10 text-emerald-400/60 mb-2" />
          <p className="text-sm">
            {isPl ? "Brak zagrożeń w tym tygodniu — urządzenie jest czyste." : "No threats this week — your device is clean."}
          </p>
        </div>
      ) : (
        <ResponsiveContainer width="100%" height={280}>
          <AreaChart data={data} margin={{ top: 5, right: 10, left: -15, bottom: 0 }}>
            <defs>
              <linearGradient id="wkFound" x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%" stopColor="#f59e0b" stopOpacity={0.5} />
                <stop offset="95%" stopColor="#f59e0b" stopOpacity={0} />
              </linearGradient>
              <linearGradient id="wkBlocked" x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%" stopColor="#10b981" stopOpacity={0.5} />
                <stop offset="95%" stopColor="#10b981" stopOpacity={0} />
              </linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
            <XAxis dataKey="label" tick={{ fill: "#94a3b8", fontSize: 13 }} tickLine={false} axisLine={{ stroke: "#1e293b" }} />
            <YAxis tick={{ fill: "#94a3b8", fontSize: 13 }} allowDecimals={false} tickLine={false} axisLine={{ stroke: "#1e293b" }} />
            <Tooltip
              contentStyle={{ backgroundColor: "#0a0f1c", border: "1px solid #1e293b", borderRadius: "0.75rem", color: "#e2e8f0", fontSize: 14 }}
            />
            <Legend
              wrapperStyle={{ fontSize: 14, paddingTop: 8 }}
              formatter={(v) => (v === "found" ? (isPl ? "Wykryte" : "Detected") : isPl ? "Zablokowane" : "Blocked")}
            />
            <Area type="monotone" dataKey="found" name="found" stroke="#f59e0b" strokeWidth={2.5} fill="url(#wkFound)" />
            <Area type="monotone" dataKey="blocked" name="blocked" stroke="#10b981" strokeWidth={2.5} fill="url(#wkBlocked)" />
          </AreaChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}