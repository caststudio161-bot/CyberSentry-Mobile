import React, { useEffect, useMemo, useRef, useState } from "react";
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ReferenceLine,
} from "recharts";
import {
  Activity,
  Gauge,
  Thermometer,
  BatteryCharging,
  Play,
  Pause,
  RotateCcw,
  AlertTriangle,
  Upload,
} from "lucide-react";

const MAX_POINTS = 36;

function formatSampleTime(date = new Date()) {
  return date.toLocaleTimeString("en-GB", {
    hour12: false,
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
}

function generateNextTelemetryPoint(prev, tick) {
  const baseRpm = prev ? prev.rpm : 840;
  const targetWave = 900 + Math.sin(tick * 0.35) * 650 + Math.cos(tick * 0.14) * 900;
  const nextRpm = Math.round(
    Math.min(6200, Math.max(680, baseRpm * 0.58 + targetWave * 0.42 + (Math.random() - 0.5) * 220))
  );

  const prevTemp = prev ? prev.coolantTemp : 78;
  const warmTarget = nextRpm > 2200 ? 96 : 89;
  const nextTemp = Number(
    Math.min(112, Math.max(65, prevTemp + (warmTarget - prevTemp) * 0.08 + (Math.random() - 0.5) * 0.8)).toFixed(1)
  );

  const prevVolt = prev ? prev.batteryVoltage : 13.8;
  const altTarget = nextRpm > 1200 ? 14.25 : 13.65;
  const nextVolt = Number(
    Math.min(14.9, Math.max(11.6, prevVolt + (altTarget - prevVolt) * 0.2 + (Math.random() - 0.5) * 0.16)).toFixed(2)
  );

  return {
    time: formatSampleTime(),
    rpm: nextRpm,
    coolantTemp: nextTemp,
    batteryVoltage: nextVolt,
  };
}

function computeStats(data, key) {
  if (!data.length) return { current: 0, min: 0, avg: 0, max: 0 };
  const vals = data.map((d) => Number(d[key]) || 0);
  const min = Math.min(...vals);
  const max = Math.max(...vals);
  const avg = vals.reduce((s, v) => s + v, 0) / vals.length;
  return {
    current: vals[vals.length - 1],
    min,
    avg,
    max,
  };
}

function TelemetryTooltip({ active, payload, label, unit, color }) {
  if (!active || !payload?.length) return null;
  const val = payload[0]?.value;
  return (
    <div className="rounded-lg border border-slate-700 bg-slate-950/95 px-3 py-2 text-xs shadow-xl">
      <p className="font-mono text-slate-400">{label}</p>
      <p className="mt-0.5 font-mono font-bold" style={{ color }}>
        {val} {unit}
      </p>
    </div>
  );
}

/**
 * Real-time OBD-II vehicle telemetry dashboard powered by Recharts.
 * Plots RPM, coolant temperature (°C), and battery voltage (V) with safe thresholds,
 * live polling controls, CSV snapshot import, and clear Safety Simulation labeling.
 */
export default function ObdTelemetryRecharts({ isPl = false }) {
  const [samples, setSamples] = useState(() => {
    const seed = [];
    let prev = null;
    for (let i = 0; i < 12; i++) {
      prev = generateNextTelemetryPoint(prev, i);
      seed.push(prev);
    }
    return seed;
  });
  const [isStreaming, setIsStreaming] = useState(true);
  const [intervalMs, setIntervalMs] = useState(1000);
  const [dataSource, setDataSource] = useState("SIMULATION");
  const [importError, setImportError] = useState("");
  const tickRef = useRef(12);
  const fileInputRef = useRef(null);

  useEffect(() => {
    if (!isStreaming || dataSource !== "SIMULATION") return undefined;
    const timer = setInterval(() => {
      tickRef.current += 1;
      setSamples((prev) => {
        const next = generateNextTelemetryPoint(prev[prev.length - 1], tickRef.current);
        return [...prev.slice(-(MAX_POINTS - 1)), next];
      });
    }, intervalMs);
    return () => clearInterval(timer);
  }, [isStreaming, intervalMs, dataSource]);

  const rpmStats = useMemo(() => computeStats(samples, "rpm"), [samples]);
  const tempStats = useMemo(() => computeStats(samples, "coolantTemp"), [samples]);
  const voltStats = useMemo(() => computeStats(samples, "batteryVoltage"), [samples]);

  const tempWarning = tempStats.current >= 102;
  const voltWarning = voltStats.current < 12.1 || voltStats.current > 14.8;

  const handleReset = () => {
    tickRef.current = 1;
    setDataSource("SIMULATION");
    setImportError("");
    const first = generateNextTelemetryPoint(null, 1);
    setSamples([first]);
    setIsStreaming(true);
  };

  const handleCsvImport = async (event) => {
    const file = event.target.files?.[0];
    if (!file) return;
    setImportError("");
    try {
      const text = await file.text();
      const lines = text
        .split(/\r?\n/)
        .map((l) => l.trim())
        .filter(Boolean);
      const parsed = [];
      for (let i = 0; i < lines.length; i++) {
        const cols = lines[i].split(",").map((c) => c.trim());
        if (cols.length < 4) continue;
        const rpm = Number(cols[1]);
        const temp = Number(cols[2]);
        const volt = Number(cols[3]);
        if (Number.isFinite(rpm) && Number.isFinite(temp) && Number.isFinite(volt)) {
          parsed.push({
            time: cols[0] || `#${parsed.length + 1}`,
            rpm,
            coolantTemp: temp,
            batteryVoltage: volt,
          });
        }
      }
      if (parsed.length === 0) {
        setImportError(
          isPl
            ? "Nie znaleziono wierszy CSV. Oczekiwany format: time,rpm,coolantTemp,batteryVoltage"
            : "No valid CSV rows found. Expected format: time,rpm,coolantTemp,batteryVoltage"
        );
        return;
      }
      setSamples(parsed.slice(-MAX_POINTS));
      setDataSource("CSV");
      setIsStreaming(false);
    } catch (_) {
      setImportError(isPl ? "Nie udało się odczytać pliku CSV." : "Failed to read CSV file.");
    } finally {
      event.target.value = "";
    }
  };

  return (
    <div className="rounded-2xl border border-cyan-500/30 bg-slate-900/50 p-5 space-y-5">
      {/* Header + Controls */}
      <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <div className="space-y-1">
          <div className="flex flex-wrap items-center gap-2">
            <Activity className="h-5 w-5 text-cyan-400" />
            <h3 className="text-base font-bold text-slate-100">
              {isPl
                ? "Telemetria OBD-II na żywo (Recharts)"
                : "Real-Time OBD-II Telemetry (Recharts)"}
            </h3>
            <span
              className={`rounded-full px-2.5 py-0.5 text-[10px] font-bold uppercase tracking-wider border ${
                dataSource === "SIMULATION"
                  ? "border-amber-500/40 bg-amber-500/10 text-amber-300"
                  : "border-emerald-500/40 bg-emerald-500/10 text-emerald-300"
              }`}
            >
              {dataSource === "SIMULATION"
                ? isPl
                  ? "Tryb symulacji bezpieczeństwa"
                  : "Safety Simulation Mode"
                : isPl
                ? "Dane z pliku CSV"
                : "Imported CSV Log"}
            </span>
          </div>
          <p className="text-xs text-slate-400">
            {isPl
              ? "Podgląd parametrów silnika: obroty RPM, temperatura płynu chłodzącego (°C) i napięcie akumulatora (V)."
              : "Live engine PID stream: RPM, coolant temperature (°C), and battery voltage (V)."}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <select
            value={intervalMs}
            onChange={(e) => setIntervalMs(Number(e.target.value))}
            aria-label="Polling interval"
            className="min-h-[44px] rounded-lg border border-slate-700 bg-slate-950 px-2.5 text-xs text-slate-200 focus:border-cyan-500 focus:outline-none"
          >
            <option value={500}>500 ms</option>
            <option value={1000}>1 s</option>
            <option value={2000}>2 s</option>
          </select>

          <button
            type="button"
            onClick={() => {
              if (dataSource === "CSV") {
                setDataSource("SIMULATION");
                setIsStreaming(true);
              } else {
                setIsStreaming((s) => !s);
              }
            }}
            className="min-h-[44px] rounded-lg bg-cyan-500 px-3 text-xs font-bold text-slate-950 flex items-center gap-1.5 hover:bg-cyan-400"
          >
            {isStreaming ? <Pause className="h-3.5 w-3.5" /> : <Play className="h-3.5 w-3.5" />}
            {isStreaming ? (isPl ? "Pauza" : "Pause") : isPl ? "Start" : "Resume"}
          </button>

          <button
            type="button"
            onClick={handleReset}
            className="min-h-[44px] rounded-lg border border-slate-700 bg-slate-950 px-3 text-xs font-semibold text-slate-200 flex items-center gap-1.5 hover:bg-slate-800"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            {isPl ? "Reset" : "Reset"}
          </button>

          <button
            type="button"
            onClick={() => fileInputRef.current?.click()}
            className="min-h-[44px] rounded-lg border border-emerald-500/40 bg-emerald-500/10 px-3 text-xs font-semibold text-emerald-300 flex items-center gap-1.5 hover:bg-emerald-500/20"
          >
            <Upload className="h-3.5 w-3.5" />
            CSV
          </button>
          <input
            ref={fileInputRef}
            type="file"
            accept=".csv,text/csv"
            onChange={handleCsvImport}
            className="hidden"
          />
        </div>
      </div>

      {importError && (
        <div className="rounded-lg border border-amber-500/40 bg-amber-500/10 px-3 py-2 text-xs text-amber-200 flex items-center gap-2">
          <AlertTriangle className="h-4 w-4 shrink-0" />
          <span>{importError}</span>
        </div>
      )}

      {/* KPI Readout Cards */}
      <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
        <div className="rounded-xl border border-slate-800 bg-slate-950 p-3.5">
          <div className="flex items-center justify-between">
            <span className="text-xs font-medium text-slate-400 flex items-center gap-1.5">
              <Gauge className="h-4 w-4 text-cyan-400" />
              {isPl ? "Obroty silnika (PID 0C)" : "Engine RPM (PID 0C)"}
            </span>
            <span className="text-[10px] font-mono text-cyan-400">RPM</span>
          </div>
          <p className="mt-1 font-mono text-2xl font-extrabold text-cyan-300">
            {rpmStats.current.toLocaleString()}
          </p>
          <p className="mt-1 font-mono text-[11px] text-slate-500">
            MIN {Math.round(rpmStats.min)} · AVG {Math.round(rpmStats.avg)} · MAX {Math.round(rpmStats.max)}
          </p>
        </div>

        <div
          className={`rounded-xl border p-3.5 ${
            tempWarning
              ? "border-amber-500/60 bg-amber-950/20"
              : "border-slate-800 bg-slate-950"
          }`}
        >
          <div className="flex items-center justify-between">
            <span className="text-xs font-medium text-slate-400 flex items-center gap-1.5">
              <Thermometer className={`h-4 w-4 ${tempWarning ? "text-amber-400" : "text-emerald-400"}`} />
              {isPl ? "Płyn chłodzący (PID 05)" : "Coolant Temp (PID 05)"}
            </span>
            <span className="text-[10px] font-mono text-emerald-400">°C</span>
          </div>
          <p className={`mt-1 font-mono text-2xl font-extrabold ${tempWarning ? "text-amber-300" : "text-emerald-300"}`}>
            {tempStats.current.toFixed(1)}°C
          </p>
          <p className="mt-1 font-mono text-[11px] text-slate-500">
            MIN {tempStats.min.toFixed(1)} · AVG {tempStats.avg.toFixed(1)} · MAX {tempStats.max.toFixed(1)}
          </p>
        </div>

        <div
          className={`rounded-xl border p-3.5 ${
            voltWarning
              ? "border-rose-500/60 bg-rose-950/20"
              : "border-slate-800 bg-slate-950"
          }`}
        >
          <div className="flex items-center justify-between">
            <span className="text-xs font-medium text-slate-400 flex items-center gap-1.5">
              <BatteryCharging className={`h-4 w-4 ${voltWarning ? "text-rose-400" : "text-violet-400"}`} />
              {isPl ? "Napięcie akumulatora (PID 42)" : "Battery Voltage (PID 42)"}
            </span>
            <span className="text-[10px] font-mono text-violet-400">V</span>
          </div>
          <p className={`mt-1 font-mono text-2xl font-extrabold ${voltWarning ? "text-rose-300" : "text-violet-300"}`}>
            {voltStats.current.toFixed(2)} V
          </p>
          <p className="mt-1 font-mono text-[11px] text-slate-500">
            MIN {voltStats.min.toFixed(2)} · AVG {voltStats.avg.toFixed(2)} · MAX {voltStats.max.toFixed(2)}
          </p>
        </div>
      </div>

      {/* Charts Grid */}
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        {/* RPM Chart */}
        <div className="rounded-xl border border-slate-800 bg-slate-950 p-4 lg:col-span-2">
          <div className="mb-2 flex items-center justify-between">
            <h4 className="text-xs font-semibold text-slate-200">
              {isPl ? "Obroty silnika (RPM)" : "Engine Speed (RPM)"}
            </h4>
            <span className="text-[10px] text-slate-500">
              {isPl ? "Próg ostrzegawczy: 5500 RPM" : "Redline threshold: 5500 RPM"}
            </span>
          </div>
          <div className="h-52 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={samples} margin={{ top: 6, right: 12, left: -12, bottom: 0 }}>
                <defs>
                  <linearGradient id="obdRpmFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#06b6d4" stopOpacity={0.42} />
                    <stop offset="95%" stopColor="#06b6d4" stopOpacity={0.02} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                <XAxis dataKey="time" stroke="#64748b" tick={{ fontSize: 10 }} />
                <YAxis domain={[0, 6500]} stroke="#64748b" tick={{ fontSize: 10 }} />
                <Tooltip content={<TelemetryTooltip unit="RPM" color="#22d3ee" />} />
                <ReferenceLine y={5500} stroke="#f43f5e" strokeDasharray="4 4" />
                <Area
                  type="monotone"
                  dataKey="rpm"
                  stroke="#06b6d4"
                  strokeWidth={2}
                  fill="url(#obdRpmFill)"
                  isAnimationActive={false}
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Coolant Temperature Chart */}
        <div className="rounded-xl border border-slate-800 bg-slate-950 p-4">
          <div className="mb-2 flex items-center justify-between">
            <h4 className="text-xs font-semibold text-slate-200">
              {isPl ? "Temperatura płynu chłodzącego (°C)" : "Coolant Temperature (°C)"}
            </h4>
            <span className="text-[10px] text-amber-400">MAX 102°C</span>
          </div>
          <div className="h-44 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={samples} margin={{ top: 6, right: 10, left: -18, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                <XAxis dataKey="time" stroke="#64748b" tick={{ fontSize: 10 }} />
                <YAxis domain={[60, 120]} stroke="#64748b" tick={{ fontSize: 10 }} />
                <Tooltip content={<TelemetryTooltip unit="°C" color="#34d399" />} />
                <ReferenceLine y={102} stroke="#f59e0b" strokeDasharray="4 4" />
                <Line
                  type="monotone"
                  dataKey="coolantTemp"
                  stroke="#10b981"
                  strokeWidth={2.2}
                  dot={false}
                  isAnimationActive={false}
                />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Battery Voltage Chart */}
        <div className="rounded-xl border border-slate-800 bg-slate-950 p-4">
          <div className="mb-2 flex items-center justify-between">
            <h4 className="text-xs font-semibold text-slate-200">
              {isPl ? "Napięcie akumulatora (V)" : "Battery Voltage (V)"}
            </h4>
            <span className="text-[10px] text-violet-400">12.2–14.8 V</span>
          </div>
          <div className="h-44 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={samples} margin={{ top: 6, right: 10, left: -18, bottom: 0 }}>
                <defs>
                  <linearGradient id="obdVoltFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#8b5cf6" stopOpacity={0.38} />
                    <stop offset="95%" stopColor="#8b5cf6" stopOpacity={0.02} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                <XAxis dataKey="time" stroke="#64748b" tick={{ fontSize: 10 }} />
                <YAxis domain={[10.5, 15.5]} stroke="#64748b" tick={{ fontSize: 10 }} />
                <Tooltip content={<TelemetryTooltip unit="V" color="#a78bfa" />} />
                <ReferenceLine y={12.2} stroke="#f59e0b" strokeDasharray="4 4" />
                <ReferenceLine y={14.8} stroke="#f43f5e" strokeDasharray="4 4" />
                <Area
                  type="monotone"
                  dataKey="batteryVoltage"
                  stroke="#8b5cf6"
                  strokeWidth={2}
                  fill="url(#obdVoltFill)"
                  isAnimationActive={false}
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <p className="text-[11px] text-slate-500">
        {isPl
          ? "Uwaga bezpieczeństwa: bez fizycznego adaptera ELM327 wykresy działają w trybie podglądu symulacyjnego. Możesz zaimportować własny log CSV z adaptera (kolumny: time,rpm,coolantTemp,batteryVoltage)."
          : "Safety notice: without an attached physical ELM327 adapter, charts run in labeled simulation preview mode. Import your adapter log CSV (columns: time,rpm,coolantTemp,batteryVoltage) for real readings."}
      </p>
    </div>
  );
}
