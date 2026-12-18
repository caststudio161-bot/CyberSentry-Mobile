import React, { useState, useRef, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { TerminalSquare, Send } from "lucide-react";

// One terminal manages all devices on the account, or a specific one.
// Web cannot execute real OS commands — this runs a controlled command set that
// logs an audit entry and updates device state (the real agent lives on the device).
const COMMANDS = ["status", "lock", "unlock", "scan", "wipe", "reboot", "locate", "ping"];

export default function ProgrammingTerminal({ profile, devices, onReload }) {
  const [target, setTarget] = useState("all");
  const [lines, setLines] = useState([{ t: "sys", m: "CyberSentry Terminal ready. Type 'help' for commands." }]);
  const [input, setInput] = useState("");
  const [busy, setBusy] = useState(false);
  const endRef = useRef(null);

  useEffect(() => { endRef.current?.scrollIntoView({ behavior: "smooth" }); }, [lines]);

  const targets = target === "all" ? devices : devices.filter((d) => d.id === target);

  const out = (m) => setLines((p) => [...p, { t: "sys", m }]);

  const run = async (cmd) => {
    const [action, ...rest] = cmd.trim().split(/\s+/);
    if (!action) return;
    setLines((p) => [...p, { t: "in", m: cmd }]);
    if (action === "help") {
      out(`Available: ${COMMANDS.join(", ")} | target <all|device_name> | clear`);
      return;
    }
    if (action === "clear") { setLines([]); return; }
    if (action === "target") { out(`Target: ${rest[0] || "all"}`); return; }
    if (!COMMANDS.includes(action)) { out(`Unknown command: ${action}`); return; }
    setBusy(true);
    for (const d of targets) {
      try {
        let detail = `${action.toUpperCase()} executed on ${d.device_name}`;
        let patch = {};
        if (action === "lock") patch = { is_locked: true };
        if (action === "unlock") patch = { is_locked: false };
        if (action === "wipe") patch = { wipe_requested: true, is_locked: true };
        if (action === "scan") patch = { last_scan: new Date().toISOString() };
        if (Object.keys(patch).length) await base44.entities.Device.update(d.id, patch);
        await base44.entities.DeviceActivityLog.create({
          device_id: d.id, device_name: d.device_name,
          action: action === "ping" ? "status_check" : action === "scan" ? "probe_sync" : "block",
          via: "pin", details: detail, performed_at: new Date().toISOString(),
        });
        out(`✓ ${d.device_name}: ${detail}`);
      } catch (e) { out(`✗ ${d.device_name}: ${e.message}`); }
    }
    onReload();
    setBusy(false);
  };

  const submit = (e) => { e.preventDefault(); run(input); setInput(""); };

  return (
    <div className="max-w-4xl space-y-3">
      <div>
        <h1 className="text-xl font-bold text-white">Programming Terminal</h1>
        <p className="text-xs text-slate-400 mt-0.5">One terminal manages all devices on this account — or select a specific device.</p>
      </div>

      <div className="flex flex-wrap items-center gap-2">
        <TerminalSquare className="w-4 h-4 text-cyan-400" />
        <span className="text-xs text-slate-400">Target:</span>
        <select value={target} onChange={(e) => setTarget(e.target.value)} className="bg-slate-900 border border-slate-700 rounded-lg px-2 py-1.5 text-xs text-white">
          <option value="all">All Devices ({devices.length})</option>
          {devices.map((d) => <option key={d.id} value={d.id}>{d.device_name}</option>)}
        </select>
        <span className="text-[10px] text-slate-500 ml-auto font-mono">commands: {COMMANDS.join(" · ")}</span>
      </div>

      <div className="bg-black border border-slate-700 rounded-xl h-80 overflow-y-auto p-3 font-mono text-xs">
        {lines.map((l, i) => (
          <div key={i} className={l.t === "in" ? "text-cyan-400" : l.t === "sys" ? "text-slate-400" : "text-emerald-400"}>
            {l.t === "in" ? `> ${l.m}` : l.m}
          </div>
        ))}
        <div ref={endRef} />
      </div>

      <form onSubmit={submit} className="flex items-center gap-2">
        <span className="text-cyan-400 font-mono text-sm">cybersentry@{target === "all" ? "all" : "device"}:~$</span>
        <input value={input} onChange={(e) => setInput(e.target.value)} placeholder="type a command…" disabled={busy}
          className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white font-mono focus:border-cyan-400" />
        <button type="submit" disabled={busy} className="px-4 py-2 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold disabled:opacity-50">
          <Send className="w-4 h-4" />
        </button>
      </form>
    </div>
  );
}