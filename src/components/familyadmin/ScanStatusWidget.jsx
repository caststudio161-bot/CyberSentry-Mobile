import React, { useEffect, useState } from "react";
import { Smartphone, Laptop, ScanLine, ShieldCheck, ShieldAlert, Cpu } from "lucide-react";

// Visual scan status — the look depends on the device type.
// Phone: a phone mockup with a circular radar scan ring.
// Laptop/Desktop: a monitor mockup with a horizontal sweep scan bar.
// Shows the last scan result and an animated "scanning" state.
export default function ScanStatusWidget({ devices, lastScan }) {
  const [scanning, setScanning] = useState(false);
  const [progress, setProgress] = useState(0);

  // pick a representative device to decide the look (phone vs PC)
  const rep = devices[0];
  const isPhone = rep?.device_type === "phone" || (!rep && window.innerWidth < 768);

  // animate a scan cycle when triggered
  useEffect(() => {
    if (!scanning) return;
    setProgress(0);
    const iv = setInterval(() => {
      setProgress((p) => {
        if (p >= 100) { clearInterval(iv); setScanning(false); return 100; }
        return p + 4;
      });
    }, 60);
    return () => clearInterval(iv);
  }, [scanning]);

  const threat = lastScan?.status === "threats_found";
  const dateStr = lastScan?.scan_date ? new Date(lastScan.scan_date).toLocaleString("en-GB", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" }) : "—";

  const startScan = () => { setScanning(true); };

  return (
    <div className="max-w-3xl">
      <div className={`rounded-2xl border p-5 ${threat ? "bg-red-500/5 border-red-500/30" : "bg-emerald-500/5 border-emerald-500/30"}`}>
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-sm font-bold text-white flex items-center gap-2">
            {isPhone ? <Smartphone className="w-4 h-4 text-cyan-400" /> : <Laptop className="w-4 h-4 text-cyan-400" />}
            Scan Status · {isPhone ? "Mobile Device" : "Computer"}
          </h3>
          <button onClick={startScan} disabled={scanning} className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg bg-cyan-500 text-slate-950 font-bold disabled:opacity-50">
            <ScanLine className="w-3.5 h-3.5" /> {scanning ? "Scanning…" : "Scan Now"}
          </button>
        </div>

        <div className="flex items-center gap-5">
          {/* Device mockup */}
          {isPhone ? (
            <PhoneMockup scanning={scanning} progress={progress} threat={threat} />
          ) : (
            <MonitorMockup scanning={scanning} progress={progress} threat={threat} />
          )}

          {/* Status text */}
          <div className="flex-1">
            {scanning ? (
              <div>
                <div className="text-sm font-bold text-cyan-300 flex items-center gap-2"><Cpu className="w-4 h-4 animate-pulse" /> Scanning in progress…</div>
                <div className="mt-2 h-2 bg-slate-800 rounded-full overflow-hidden"><div className="h-full bg-cyan-500 transition-all" style={{ width: `${progress}%` }} /></div>
                <div className="text-[10px] text-slate-500 mt-1 font-mono">{progress}%</div>
              </div>
            ) : threat ? (
              <div className="flex items-start gap-2">
                <ShieldAlert className="w-5 h-5 text-red-400 shrink-0 mt-0.5" />
                <div>
                  <div className="text-sm font-bold text-red-400">Threats Found</div>
                  <div className="text-xs text-slate-400 mt-0.5">Your device is at risk. Take action now.</div>
                  <div className="text-[10px] text-slate-500 mt-1">Last scan: {dateStr}</div>
                </div>
              </div>
            ) : (
              <div className="flex items-start gap-2">
                <ShieldCheck className="w-5 h-5 text-emerald-400 shrink-0 mt-0.5" />
                <div>
                  <div className="text-sm font-bold text-emerald-400">No Threats Found</div>
                  <div className="text-xs text-slate-400 mt-0.5">Your device is safe. Protected by CyberSentry.</div>
                  <div className="text-[10px] text-slate-500 mt-1">Last scan: {dateStr}</div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

function PhoneMockup({ scanning, progress, threat }) {
  return (
    <div className="relative w-28 h-52 shrink-0">
      <div className="absolute inset-0 rounded-[1.5rem] border-2 border-slate-700 bg-[#0a0f1c] overflow-hidden">
        {/* notch */}
        <div className="absolute top-1.5 left-1/2 -translate-x-1/2 w-10 h-1.5 rounded-full bg-slate-800" />
        {/* radar scan ring */}
        <div className="absolute inset-0 flex items-center justify-center">
          <div className={`relative w-20 h-20 rounded-full border-2 ${threat ? "border-red-500/40" : "border-emerald-500/40"}`}>
            {scanning && (
              <div className="absolute inset-0 rounded-full" style={{ background: `conic-gradient(from 0deg, transparent ${progress * 3.6}deg, rgba(6,182,212,0.5) ${progress * 3.6}deg ${progress * 3.6 + 40}deg, transparent ${progress * 3.6 + 40}deg)` }} />
            )}
            <div className={`absolute inset-3 rounded-full border ${threat ? "border-red-500/30" : "border-emerald-500/30"}`} />
            {threat
              ? <ShieldAlert className="absolute inset-0 m-auto w-7 h-7 text-red-400" />
              : <ShieldCheck className="absolute inset-0 m-auto w-7 h-7 text-emerald-400" />}
          </div>
        </div>
      </div>
    </div>
  );
}

function MonitorMockup({ scanning, progress, threat }) {
  return (
    <div className="relative w-48 shrink-0">
      <div className="rounded-lg border-2 border-slate-700 bg-[#0a0f1c] overflow-hidden h-28 relative">
        {/* horizontal sweep scan bar */}
        {scanning && (
          <div className="absolute left-0 right-0 h-1 bg-cyan-400/70 shadow-[0_0_12px_rgba(6,182,212,0.8)]" style={{ top: `${progress}%` }} />
        )}
        {/* content lines */}
        <div className="p-3 space-y-1.5">
          <div className="h-1.5 w-1/2 bg-slate-700 rounded" />
          <div className="h-1.5 w-3/4 bg-slate-800 rounded" />
          <div className="h-1.5 w-2/3 bg-slate-800 rounded" />
        </div>
        <div className="absolute bottom-2 right-2">
          {threat ? <ShieldAlert className="w-5 h-5 text-red-400" /> : <ShieldCheck className="w-5 h-5 text-emerald-400" />}
        </div>
      </div>
      {/* stand */}
      <div className="mx-auto w-12 h-3 bg-slate-700 rounded-b" />
      <div className="mx-auto w-20 h-1 bg-slate-800 rounded" />
    </div>
  );
}