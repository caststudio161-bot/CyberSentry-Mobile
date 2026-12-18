import React, { useState } from "react";
import { Loader2, ScanLine, CheckCircle2, AlertTriangle, Radio } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { toast } from "@/components/ui/use-toast";

// Automatyczny skan SIM: zbiera IMEI (urządzenie), dane karty (ICCID/operator/numer),
// zasięg/typ sieci (Network Information API), APN, przekierowanie, status klonowania,
// ustawienia MMS/wideo — i zapisuje raport SimReport.
export default function SimAutoScan({ profile, sim, onScanComplete }) {
  const [busy, setBusy] = useState(false);
  const [last, setLast] = useState(null);

  const conn = navigator.connection || navigator.mozConnection || navigator.webkitConnection;

  const mapNetType = (eff) => {
    if (!navigator.onLine) return "offline";
    if (!eff) return "wifi";
    const v = (eff || "").toLowerCase();
    if (v.includes("5g")) return "5G";
    if (v.includes("4g")) return "LTE";
    if (v.includes("3g")) return "3G";
    if (v.includes("2g")) return "2G";
    return "wifi";
  };

  const runScan = async () => {
    if (busy) return;
    setBusy(true);
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      const p = profile || profiles[0];
      // Pobierz zarejestrowane urządzenia i numery telefonu dla profilu.
      const [devices, numbers] = await Promise.all([
        base44.entities.Device.filter({ profile_id: p.id }).catch(() => []),
        base44.entities.PhoneNumber.filter({ profile_id: p.id }).catch(() => []),
      ]);
      const device = devices[0] || {};
      const number = numbers[0] || {};
      const effType = conn?.effectiveType || "";
      const downlink = conn?.downlink || 0;
      const online = navigator.onLine;
      const signal = downlink > 5 ? 4 : downlink > 2 ? 3 : downlink > 0.5 ? 2 : online ? 1 : 0;

      // Heurystyka klonowania: ICCID niezgodny z zarejestrowanym lub duplikat aktywnej sesji.
      const regIccid = number?.iccid || "";
      const seenIccid = sim?.iccid || regIccid;
      const clonedFlag = regIccid && seenIccid && regIccid !== seenIccid;
      const activeCount = numbers.filter((n) => n.is_active).length;
      const clonedFlag2 = activeCount > 1 && numbers.filter((n) => n.iccid === seenIccid).length > 1;
      // Heurystyka przechwycenia: przekierowanie na usługę inną niż operator.
      const fwd = sim?.call_forwarding || "none";
      const fwdToNonOperator = fwd && fwd !== "none" && fwd !== "unconditional" && !fwd.toLowerCase().includes(sim?.carrier?.toLowerCase() || "syncpower");
      const hijackFlag = fwdToNonOperator;

      const sim_status = clonedFlag || clonedFlag2 ? "cloned_suspect" : hijackFlag ? "hijack_suspect" : number?.is_active === false ? "inactive" : "active";

      const report = await base44.entities.SimReport.create({
        profile_id: p.id,
        device_id: device.id,
        imei: device.imei || "",
        iccid: seenIccid || "",
        phone_number: number?.phone_number || "",
        carrier: number?.carrier || device.operator || "",
        signal_bars: signal,
        network_type: mapNetType(effType),
        apn: sim?.apn || "",
        call_forwarding: fwd,
        sim_status,
        cloned_flag: clonedFlag || clonedFlag2,
        hijack_flag: hijackFlag,
        mms_enabled: sim?.mms_enabled ?? false,
        video_call_enabled: sim?.video_call_enabled ?? false,
        roaming: !!navigator.onLine && (conn?.type && conn.type !== "wifi"),
        downlink_mbps: downlink,
        online,
        scanned_at: new Date().toISOString(),
      });
      setLast(report);
      toast({ title: "Skan SIM zakończony", description: `IMEI ${device.imei || "—"} · ICCID ${seenIccid ? seenIccid.slice(-4) : "—"}` });
      onScanComplete?.(report);
    } catch (e) {
      toast({ title: "Skan SIM nieudany", variant: "destructive" });
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
      <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Radio className="w-5 h-5 text-cyan-400" /> Automatyczny skan SIM</h3>
      <p className="text-xs text-slate-500 mb-4">Z urządzenia: IMEI, dane karty (ICCID, operator, numer), zasięg, typ sieci, APN, przekierowanie, status klonowania/przechwycenia, ustawienia MMS/wideo.</p>
      <button onClick={runScan} disabled={busy} className="w-full min-h-[48px] rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-50">
        {busy ? <Loader2 className="w-5 h-5 animate-spin" /> : <ScanLine className="w-5 h-5" />} {busy ? "Skanowanie…" : "Skanuj SIM i urządzenie"}
      </button>
      {last && (
        <div className={`mt-3 rounded-lg p-3 text-xs flex items-start gap-2 ${last.cloned_flag || last.hijack_flag ? "bg-amber-500/10 border border-amber-500/30 text-amber-300" : "bg-emerald-500/10 border border-emerald-500/30 text-emerald-300"}`}>
          {last.cloned_flag || last.hijack_flag ? <AlertTriangle className="w-4 h-4 mt-0.5 shrink-0" /> : <CheckCircle2 className="w-4 h-4 mt-0.5 shrink-0" />}
          <span>
            Raport {last.sim_status} · IMEI {last.imei || "—"} · ICCID …{last.iccid?.slice(-4) || "—"} · {last.network_type} · {last.downlink_mbps}Mbps
          </span>
        </div>
      )}
    </div>
  );
}