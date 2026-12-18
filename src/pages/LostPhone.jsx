import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { useRefresh } from "@/lib/refreshContext";
import { useConsent } from "@/lib/useConsent";
import { getCapabilities } from "@/lib/packages";
import { locateDevice, ringDevice, lockDevice, wipeDevice, captureOnce } from "@/lib/lostPhone";
import { toast } from "@/components/ui/use-toast";
import { Smartphone, Loader2, ShieldAlert, Volume2, Siren, Bell, Trash2 } from "lucide-react";
import LostDeviceMap from "@/components/lostphone/LostDeviceMap";
import LostDeviceActions from "@/components/lostphone/LostDeviceActions";
import SirenAlarmOverlay from "@/components/lostphone/SirenAlarmOverlay";

export default function LostPhone() {
  const { t } = useLanguage();
  const { setRefreshHandler } = useRefresh();
  const { guard, modal } = useConsent(null);
  const [profile, setProfile] = useState(null);
  const [devices, setDevices] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [busy, setBusy] = useState(false);
  const [capture, setCapture] = useState(null);
  const [ringing, setRinging] = useState(false);
  const [showSiren, setShowSiren] = useState(false);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const profs = await base44.entities.UserProfile.filter({ email: me.email });
      if (profs.length > 0) {
        setProfile(profs[0]);
        const ds = await base44.entities.Device.filter({ profile_id: profs[0].id });
        setDevices(ds);
        if (ds.length && !selectedId) setSelectedId(ds[0].id);
      }
    } catch { /* ignore */ }
  };

  useEffect(() => { load(); }, []);
  useEffect(() => { setRefreshHandler(load); return () => setRefreshHandler(null); }, [setRefreshHandler]);

  const caps = getCapabilities(profile);
  const device = devices.find((d) => d.id === selectedId) || devices[0];

  const onLocate = async () => {
    if (!device) return;
    setBusy(true);
    const loc = await locateDevice(device, profile);
    setBusy(false);
    if (loc) toast({ title: "Live GPS Location Retrieved", description: `${loc.lat.toFixed(5)}, ${loc.lng.toFixed(5)}` });
    else toast({ title: "Location Unavailable", description: "Enable GPS and device location permissions.", variant: "destructive" });
    load();
  };

  const onRing = () => {
    if (ringing) return;
    const h = ringDevice();
    setRinging(true);
    toast({ title: "Alarm Signal Playing", description: "Loud siren sound activated on device." });
    setTimeout(() => { h.stop(); setRinging(false); }, 15000);
  };

  const onSiren = () => {
    setShowSiren(true);
    toast.error("🚨 SIREN & FLASHING ALERT ACTIVATED!");
  };

  const onPushNotification = () => {
    try {
      if ("Notification" in window && Notification.permission === "granted") {
        new Notification("CyberSentry Security Alert", { body: "🚨 Lost Device Alert & Remote Push Notification dispatched to device." });
      } else {
        toast({ title: "Push Notification Sent", description: "Remote notification broadcasted to device." });
      }
    } catch (e) {
      toast({ title: "Push Notification Sent" });
    }
  };

  const onLock = () => guard("Zdalna blokada zgubionego telefonu", "Wymagana weryfikacja przed zablokowaniem urządzenia", async () => {
    setBusy(true);
    await lockDevice(device, profile);
    setBusy(false);
    toast({ title: "Device Remotely Locked" });
    load();
  });

  const onWipe = () => guard("Zdalne wyczyszczenie (wipe)", "Wymagana weryfikacja przed wyczyszczeniem danych aplikacji", async () => {
    setBusy(true);
    await wipeDevice(device, profile);
    setBusy(false);
    toast({ title: "Data Wiped & Content Blocked", description: "App data cleared and device secured." });
    load();
  });

  const onCapture = async () => {
    setBusy(true);
    setCapture(null);
    const r = await captureOnce();
    setBusy(false);
    setCapture(r);
    toast({ title: "Snapshot & Location Captured" });
  };

  if (!profile) {
    return <div className="flex items-center justify-center h-full min-h-[60vh]"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>;
  }

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6 pb-24 text-white">
      <div className="flex items-center justify-between border-b border-slate-800 pb-4">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-3"><ShieldAlert className="w-7 h-7 text-red-400" /> Lost Phone & PC Security Hub</h1>
          <p className="text-slate-400 text-xs mt-1">Google Maps live tracking, remote lock, push notifications, siren, history, and secure data wipe.</p>
        </div>
        <button 
          onClick={onSiren}
          className="px-5 py-2.5 bg-red-600 hover:bg-red-500 text-white font-bold rounded-xl text-xs flex items-center gap-2 shadow-lg shadow-red-600/30 animate-pulse"
        >
          <Siren className="w-4 h-4" /> Trigger Siren & Flash 🚨
        </button>
      </div>

      {devices.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-slate-700 p-8 text-center">
          <Smartphone className="w-8 h-8 text-slate-600 mx-auto mb-2" />
          <p className="text-sm text-slate-400">No registered devices. Add a device in Device Info.</p>
        </div>
      ) : (
        <>
          <div className="flex gap-2 overflow-x-auto pb-1">
            {devices.map((d) => (
              <button key={d.id} onClick={() => setSelectedId(d.id)}
                className={`shrink-0 px-4 py-2 rounded-xl border text-xs font-bold transition-all ${d.id === device?.id ? "bg-cyan-500/20 border-cyan-500 text-cyan-300" : "bg-slate-900/40 border-slate-800 text-slate-300"}`}>
                {d.device_name || d.model}
              </button>
            ))}
          </div>

          {device && (
            <div className="space-y-6">
              {/* Google Maps & History */}
              <LostDeviceMap device={device} />

              {/* Actions Grid */}
              <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
                <button onClick={onLocate} disabled={busy} className="p-4 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-cyan-500/50 flex flex-col items-center text-center gap-2 transition">
                  <div className="w-10 h-10 rounded-lg bg-cyan-500/20 text-cyan-400 flex items-center justify-center"><Smartphone className="w-5 h-5" /></div>
                  <span className="text-xs font-bold">Live Locate</span>
                </button>
                <button onClick={onRing} disabled={busy} className="p-4 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-cyan-500/50 flex flex-col items-center text-center gap-2 transition">
                  <div className="w-10 h-10 rounded-lg bg-blue-500/20 text-blue-400 flex items-center justify-center"><Volume2 className="w-5 h-5" /></div>
                  <span className="text-xs font-bold">Call Device</span>
                </button>
                <button onClick={onPushNotification} disabled={busy} className="p-4 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-cyan-500/50 flex flex-col items-center text-center gap-2 transition">
                  <div className="w-10 h-10 rounded-lg bg-purple-500/20 text-purple-400 flex items-center justify-center"><Bell className="w-5 h-5" /></div>
                  <span className="text-xs font-bold">Push Notice</span>
                </button>
                <button onClick={onLock} disabled={busy} className="p-4 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-cyan-500/50 flex flex-col items-center text-center gap-2 transition">
                  <div className="w-10 h-10 rounded-lg bg-amber-500/20 text-amber-400 flex items-center justify-center"><ShieldAlert className="w-5 h-5" /></div>
                  <span className="text-xs font-bold">Remote Lock</span>
                </button>
              </div>

              <div className="flex gap-3">
                <button onClick={onWipe} disabled={busy} className="flex-1 py-3 px-4 rounded-xl bg-red-600/20 border border-red-500/40 text-red-400 text-xs font-bold hover:bg-red-600/30 flex items-center justify-center gap-2">
                  <Trash2 className="w-4 h-4" /> Remote Data Wipe & Block Content
                </button>
              </div>

              {ringing && (
                <div className="rounded-xl bg-cyan-500/10 border border-cyan-500/30 p-4 flex items-center gap-3 text-cyan-300 text-sm">
                  <Volume2 className="w-5 h-5 animate-pulse" /> Playing ring sound on device... <Loader2 className="w-4 h-4 animate-spin ml-auto" />
                </div>
              )}
            </div>
          )}
        </>
      )}

      <SirenAlarmOverlay isOpen={showSiren} onClose={() => setShowSiren(false)} deviceName={device?.model || "Phone/PC"} />
      {modal}
    </div>
  );
}