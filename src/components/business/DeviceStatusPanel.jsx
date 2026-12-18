import React, { useMemo } from "react";
import { base44 } from "@/api/base44Client";
import { Smartphone, Laptop, Monitor, Wifi, Signal, Scan, Activity, WifiOff, CheckCircle2, Loader2, Router as RouterIcon } from "lucide-react";
import { deviceStatus, getConnectionType, networkLabel, getDeviceKind, deviceWordEn } from "@/lib/deviceType";

export default function DeviceStatusPanel({ profile, devices, scans, onReload }) {
  const [busy, setBusy] = React.useState(false);
  const [busyId, setBusyId] = React.useState(null);
  const [feedback, setFeedback] = React.useState("");
  const connType = getConnectionType();
  const adminKind = getDeviceKind();

  const scansByDevice = useMemo(() => {
    const map = {};
    for (const s of scans) {
      const k = s.device_id || `kind:${s.device_kind || "phone"}`;
      (map[k] = map[k] || []).push(s);
    }
    return map;
  }, [scans]);

  const lastScanFor = (d) => {
    const arr = (scansByDevice[d.id] || scansByDevice[`kind:${d.device_type === "phone" ? "phone" : "computer"}`] || [])
      .sort((a, b) => new Date(b.scan_date) - new Date(a.scan_date));
    return arr[0] || null;
  };

  const triggerScan = async (d) => {
    setBusy(true); setBusyId(d.id);
    try {
      const now = new Date().toISOString();
      await base44.entities.ScanLog.create({
        profile_id: profile?.id || "unknown",
        device_id: d.id,
        device_kind: d.device_type === "phone" ? "phone" : "computer",
        device_name: d.device_name,
        scan_type: "full",
        status: "scanning",
        threats_found: 0, threats_blocked: 0,
        scan_date: now,
        details: `Scan triggered from Account Admin Panel for ${d.device_name}`,
      });
      await base44.entities.Device.update(d.id, { last_scan: now });
      await base44.entities.DeviceActivityLog.create({ device_id: d.id, device_name: d.device_name, action: "scan_network", details: "Remote scan triggered from Account Admin Panel", performed_at: now });
      setFeedback(`Scan triggered on ${d.device_name}`);
      onReload();
    } catch (e) {} finally { setBusy(false); setBusyId(null); }
  };

  const scanAll = async () => {
    if (devices.length === 0) return;
    setBusy(true);
    let n = 0;
    try {
      const now = new Date().toISOString();
      for (const d of devices) {
        await base44.entities.ScanLog.create({
          profile_id: profile?.id || "unknown",
          device_id: d.id,
          device_kind: d.device_type === "phone" ? "phone" : "computer",
          device_name: d.device_name,
          scan_type: "full", status: "scanning", threats_found: 0, threats_blocked: 0,
          scan_date: now, details: `Bulk scan triggered from Account Admin Panel for ${d.device_name}`,
        });
        await base44.entities.Device.update(d.id, { last_scan: now });
        await base44.entities.DeviceActivityLog.create({ device_id: d.id, device_name: d.device_name, action: "scan_network", details: "Bulk scan triggered from Account Admin Panel", performed_at: now });
        n++;
      }
      setFeedback(`Scan triggered on ${n} device${n === 1 ? "" : "s"}`);
      onReload();
    } catch (e) {} finally { setBusy(false); }
  };

  const activeCount = devices.filter((d) => deviceStatus(d.last_scan || d.last_located_at || d.created_date) === "active").length;

  return (
    <div className="max-w-5xl space-y-4">
      <div className="flex items-center justify-between flex-wrap gap-3">
        <div>
          <h1 className="text-xl font-bold text-white">Device Status & Scan</h1>
          <p className="text-xs text-slate-400 mt-0.5">Check active/offline devices, trigger scanning per device or all at once. Scans run on each device and sync when connected.</p>
        </div>
        <button onClick={scanAll} disabled={busy || devices.length === 0} className="flex items-center gap-2 px-4 py-2 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold hover:bg-cyan-400 disabled:opacity-50">
          {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Scan className="w-4 h-4" />} Scan All Devices
        </button>
      </div>

      {/* Admin console device-type note + network */}
      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4 flex items-center gap-3 flex-wrap">
        <div className="flex items-center gap-2 text-xs text-slate-300">
          <Monitor className="w-4 h-4 text-cyan-400" />
          This admin console is running on a <span className="font-semibold text-white">{deviceWordEn(adminKind)}</span>
        </div>
        <span className="text-slate-600">·</span>
        <div className="flex items-center gap-2 text-xs text-slate-300">
          {connType === "cellular" ? <Signal className="w-4 h-4 text-amber-400" /> : <RouterIcon className="w-4 h-4 text-emerald-400" />}
          Network: <span className="font-semibold text-white">{networkLabel(connType)}</span>
        </div>
        <span className="text-slate-600">·</span>
        <div className="flex items-center gap-2 text-xs">
          <span className="px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/30">{activeCount} Active</span>
          <span className="px-2 py-0.5 rounded-full bg-slate-500/10 text-slate-400 border border-slate-500/30">{devices.length - activeCount} Offline</span>
        </div>
      </div>

      {feedback && (
        <div className="rounded-lg bg-emerald-500/10 border border-emerald-500/30 text-emerald-300 text-xs px-3 py-2 flex items-center gap-2">
          <CheckCircle2 className="w-4 h-4 shrink-0" /> {feedback}
        </div>
      )}

      <div className="grid md:grid-cols-2 gap-3">
        {devices.map((d) => {
          const isPhone = d.device_type === "phone";
          const Icon = isPhone ? Smartphone : (d.device_type === "laptop" ? Laptop : Monitor);
          const status = deviceStatus(d.last_scan || d.last_located_at || d.created_date);
          const ls = lastScanFor(d);
          const devScans = scansByDevice[d.id] || scansByDevice[`kind:${isPhone ? "phone" : "computer"}`] || [];
          const threats = devScans.reduce((a, s) => a + (s.threats_found || 0), 0);
          return (
            <div key={d.id} className="bg-[#0d1424] border border-slate-800 rounded-xl p-4">
              <div className="flex items-start justify-between gap-3">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="w-10 h-10 rounded-lg bg-cyan-500/10 flex items-center justify-center shrink-0"><Icon className="w-5 h-5 text-cyan-400" /></div>
                  <div className="min-w-0">
                    <div className="text-sm font-bold text-white truncate">{d.device_name}</div>
                    <div className="text-xs text-slate-400 truncate">{d.model} · {deviceWordEn(isPhone ? "phone" : "computer")}</div>
                  </div>
                </div>
                <span className={`text-[10px] px-2 py-1 rounded-full border flex items-center gap-1 shrink-0 ${status === "active" ? "bg-emerald-500/10 text-emerald-400 border-emerald-500/30" : "bg-slate-500/10 text-slate-400 border-slate-500/30"}`}>
                  {status === "active" ? <Activity className="w-3 h-3" /> : <WifiOff className="w-3 h-3" />}
                  {status === "active" ? "Active" : "Device Offline"}
                </span>
              </div>

              <div className="mt-3 grid grid-cols-2 gap-2 text-xs">
                <div><span className="text-slate-500">UID:</span> <span className="font-mono text-slate-300">{d.device_uid || "—"}</span></div>
                <div><span className="text-slate-500">Protected:</span> <span className="text-slate-300">{d.is_protected ? "Yes" : "No"}</span></div>
                <div><span className="text-slate-500">Last scan:</span> <span className="text-slate-300">{ls ? new Date(ls.scan_date).toLocaleString("en-GB", { hour: "2-digit", minute: "2-digit", day: "2-digit", month: "2-digit" }) : "Never"}</span></div>
                <div><span className="text-slate-500">Threats (this device):</span> <span className={`font-semibold ${threats > 0 ? "text-red-400" : "text-emerald-400"}`}>{threats}</span></div>
              </div>

              <div className="mt-3 flex items-center justify-between gap-2">
                <span className="text-[10px] text-slate-500 flex items-center gap-1">
                  {isPhone ? <Signal className="w-3 h-3" /> : <RouterIcon className="w-3 h-3" />}
                  {isPhone ? "Mobile data / Wi-Fi" : "Home router / wired"}
                </span>
                <button onClick={() => triggerScan(d)} disabled={busy} className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-300 hover:bg-cyan-500/20 disabled:opacity-50">
                  {busyId === d.id ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Scan className="w-3.5 h-3.5" />} Scan
                </button>
              </div>
            </div>
          );
        })}
        {devices.length === 0 && (
          <div className="col-span-2 text-center py-12 text-slate-500 text-sm bg-[#0d1424] border border-slate-800 rounded-xl">
            <Monitor className="w-8 h-8 mx-auto mb-2 text-slate-600" />
            No devices on this account yet. Add devices in Device Management.
          </div>
        )}
      </div>

      <div className="bg-[#0d1424] border border-slate-800 rounded-xl p-4 text-xs text-slate-400 leading-relaxed">
        <div className="flex items-center gap-2 text-slate-300 font-semibold mb-1"><Wifi className="w-4 h-4 text-cyan-400" /> Offline protection</div>
        Scanning and protection run locally on each device and work without internet. Scan results and threat data sync to the account automatically once the device reconnects (home router or mobile data). Security is maintained even while offline.
      </div>
    </div>
  );
}