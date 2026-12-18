import React, { useMemo } from "react";
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  PieChart,
  Pie,
  Cell,
} from "recharts";
import { ShieldCheck, ShieldX, Percent, Activity } from "lucide-react";

const SCAN_TYPE_COLORS = {
  antivirus: "#06b6d4",
  network: "#8b5cf6",
  data_leak: "#f59e0b",
  wifi: "#10b981",
  dns: "#3b82f6",
  full: "#ec4899",
};

const PIE_COLORS = ["#10b981", "#ef4444", "#64748b"];

function formatDate(d, lang) {
  try {
    return new Date(d).toLocaleDateString(lang === "pl" ? "pl-PL" : "en-GB", {
      day: "2-digit",
      month: "short",
    });
  } catch {
    return d;
  }
}

export default function ThreatCharts({ scans, t, lang }) {
  const totalDetected = scans.reduce((s, x) => s + (x.threats_found || 0), 0);
  const totalBlocked = scans.reduce((s, x) => s + (x.threats_blocked || 0), 0);
  const cleanScans = scans.filter((s) => s.status === "clean").length;
  const threatScans = scans.filter((s) => s.status === "threats_found").length;
  const blockRate = totalDetected > 0 ? Math.round((totalBlocked / totalDetected) * 100) : 100;

  // Group by day for time series
  const byDay = useMemo(() => {
    const map = {};
    scans.forEach((s) => {
      if (!s.scan_date) return;
      const day = new Date(s.scan_date).toISOString().slice(0, 10);
      if (!map[day]) map[day] = { date: day, found: 0, blocked: 0 };
      map[day].found += s.threats_found || 0;
      map[day].blocked += s.threats_blocked || 0;
    });
    return Object.values(map).sort((a, b) => a.date.localeCompare(b.date));
  }, [scans]);

  // Group by scan type
  const byType = useMemo(() => {
    const map = {};
    scans.forEach((s) => {
      const key = s.scan_type || "unknown";
      if (!map[key]) map[key] = { type: key, found: 0, blocked: 0 };
      map[key].found += s.threats_found || 0;
      map[key].blocked += s.threats_blocked || 0;
    });
    return Object.values(map);
  }, [scans]);

  // Pie: clean vs threats
  const pieData = [
    { name: t("clean") || "Clean", value: cleanScans },
    { name: t("threatsFound") || "Threats", value: threatScans },
    { name: t("other") || "Other", value: Math.max(0, scans.length - cleanScans - threatScans) },
  ].filter((x) => x.value > 0);

  const hasData = scans.length > 0;

  const chartLabel = (key) => {
    const labels = {
      antivirus: t("antivirus"),
      network: t("networkProtection"),
      data_leak: t("dataLeakScan"),
      wifi: t("wifiSecurity"),
      dns: t("dnsProtection"),
      full: t("securityScan"),
    };
    return labels[key] || key;
  };

  return (
    <div className="space-y-4">
      {/* Summary cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <SummaryCard
          icon={Activity}
          label={t("detected") || "Detected"}
          value={totalDetected}
          color="text-amber-400 bg-amber-500/10"
        />
        <SummaryCard
          icon={ShieldCheck}
          label={t("blocked") || "Blocked"}
          value={totalBlocked}
          color="text-emerald-400 bg-emerald-500/10"
        />
        <SummaryCard
          icon={Percent}
          label={t("blockRate") || "Block Rate"}
          value={`${blockRate}%`}
          color="text-cyan-400 bg-cyan-500/10"
        />
        <SummaryCard
          icon={ShieldX}
          label={t("missed") || "Missed"}
          value={Math.max(0, totalDetected - totalBlocked)}
          color="text-red-400 bg-red-500/10"
        />
      </div>

      {/* Time series area chart */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-1 flex items-center gap-2">
          <Activity className="w-5 h-5 text-cyan-400" />
          {t("threatsOverTime") || "Threats Over Time"}
        </h3>
        <p className="text-xs text-slate-500 mb-4">
          {t("threatsChartDesc") || "Detected vs blocked threats across all scans"}
        </p>
        {hasData && byDay.length > 0 ? (
          <ResponsiveContainer width="100%" height={260}>
            <AreaChart data={byDay} margin={{ top: 5, right: 10, left: -20, bottom: 0 }}>
              <defs>
                <linearGradient id="gradFound" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#f59e0b" stopOpacity={0.5} />
                  <stop offset="95%" stopColor="#f59e0b" stopOpacity={0} />
                </linearGradient>
                <linearGradient id="gradBlocked" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#10b981" stopOpacity={0.5} />
                  <stop offset="95%" stopColor="#10b981" stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis
                dataKey="date"
                tickFormatter={(d) => formatDate(d, lang)}
                tick={{ fill: "#64748b", fontSize: 11 }}
              />
              <YAxis tick={{ fill: "#64748b", fontSize: 11 }} allowDecimals={false} />
              <Tooltip
                contentStyle={{
                  backgroundColor: "#0a0f1c",
                  border: "1px solid #1e293b",
                  borderRadius: "0.75rem",
                  color: "#e2e8f0",
                }}
                labelFormatter={(d) => formatDate(d, lang)}
              />
              <Legend
                wrapperStyle={{ fontSize: 12 }}
                formatter={(value) =>
                  value === "found"
                    ? t("detected") || "Detected"
                    : t("blocked") || "Blocked"
                }
              />
              <Area
                type="monotone"
                dataKey="found"
                name="found"
                stroke="#f59e0b"
                strokeWidth={2}
                fill="url(#gradFound)"
              />
              <Area
                type="monotone"
                dataKey="blocked"
                name="blocked"
                stroke="#10b981"
                strokeWidth={2}
                fill="url(#gradBlocked)"
              />
            </AreaChart>
          </ResponsiveContainer>
        ) : (
          <div className="h-[260px] flex items-center justify-center text-sm text-slate-500">
            {t("noChartData") || "No scan data yet — run a scan to see threat trends."}
          </div>
        )}
      </div>

      {/* Bar chart by type + pie */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
          <h3 className="font-semibold mb-1 flex items-center gap-2">
            <ShieldCheck className="w-5 h-5 text-cyan-400" />
            {t("threatsByType") || "Threats by Scan Type"}
          </h3>
          <p className="text-xs text-slate-500 mb-4">
            {t("threatsByTypeDesc") || "Detected vs blocked by scan category"}
          </p>
          {hasData && byType.length > 0 ? (
            <ResponsiveContainer width="100%" height={240}>
              <BarChart data={byType} margin={{ top: 5, right: 10, left: -20, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                <XAxis
                  dataKey="type"
                  tickFormatter={(d) => chartLabel(d)}
                  tick={{ fill: "#64748b", fontSize: 10 }}
                  interval={0}
                  angle={-20}
                  textAnchor="end"
                  height={50}
                />
                <YAxis tick={{ fill: "#64748b", fontSize: 11 }} allowDecimals={false} />
                <Tooltip
                  contentStyle={{
                    backgroundColor: "#0a0f1c",
                    border: "1px solid #1e293b",
                    borderRadius: "0.75rem",
                    color: "#e2e8f0",
                  }}
                  formatter={(value, name) => [
                    value,
                    name === "found" ? t("detected") || "Detected" : t("blocked") || "Blocked",
                  ]}
                  labelFormatter={(d) => chartLabel(d)}
                />
                <Legend
                  wrapperStyle={{ fontSize: 12 }}
                  formatter={(value) =>
                    value === "found"
                      ? t("detected") || "Detected"
                      : t("blocked") || "Blocked"
                  }
                />
                <Bar dataKey="found" fill="#f59e0b" radius={[4, 4, 0, 0]} />
                <Bar dataKey="blocked" fill="#10b981" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <div className="h-[240px] flex items-center justify-center text-sm text-slate-500">
              {t("noChartData") || "No scan data yet."}
            </div>
          )}
        </div>

        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
          <h3 className="font-semibold mb-1 flex items-center gap-2">
            <Percent className="w-5 h-5 text-cyan-400" />
            {t("scanResults") || "Scan Results"}
          </h3>
          <p className="text-xs text-slate-500 mb-4">
            {t("scanResultsDesc") || "Clean vs threat scans distribution"}
          </p>
          {hasData && pieData.length > 0 ? (
            <ResponsiveContainer width="100%" height={240}>
              <PieChart>
                <Pie
                  data={pieData}
                  dataKey="value"
                  nameKey="name"
                  cx="50%"
                  cy="50%"
                  outerRadius={80}
                  innerRadius={45}
                  paddingAngle={3}
                  label={(e) => `${e.name}: ${e.value}`}
                  labelLine={{ stroke: "#475569" }}
                >
                  {pieData.map((entry, i) => (
                    <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip
                  contentStyle={{
                    backgroundColor: "#0a0f1c",
                    border: "1px solid #1e293b",
                    borderRadius: "0.75rem",
                    color: "#e2e8f0",
                  }}
                />
                <Legend wrapperStyle={{ fontSize: 12 }} />
              </PieChart>
            </ResponsiveContainer>
          ) : (
            <div className="h-[240px] flex items-center justify-center text-sm text-slate-500">
              {t("noChartData") || "No scan data yet."}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

function SummaryCard({ icon: Icon, label, value, color }) {
  return (
    <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
      <div className={`w-9 h-9 rounded-lg ${color} flex items-center justify-center mb-2`}>
        <Icon className="w-5 h-5" />
      </div>
      <p className="text-xs text-slate-500">{label}</p>
      <p className="font-semibold text-lg mt-0.5">{value}</p>
    </div>
  );
}