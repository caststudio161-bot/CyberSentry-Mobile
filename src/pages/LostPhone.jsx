import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { useRefresh } from "@/lib/refreshContext";
import { useConsent } from "@/lib/useConsent";
import { getCapabilities } from "@/lib/packages";
import { locateDevice, ringDevice, lockDevice, wipeDevice, captureOnce } from "@/lib/lostPhone";
import { toast } from "@/components/ui/use-toast";
import { Smartphone, Loader2, ShieldAlert, Volume2 } from "lucide-react";
import LostDeviceMap from "@/components/lostphone/LostDeviceMap";
import LostDeviceActions from "@/components/lostphone/LostDeviceActions";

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
    if (loc) toast({ title: "Lokalizacja pobrana", description: `${loc.lat.toFixed(5)}, ${loc.lng.toFixed(5)}` });
    else toast({ title: "Lokalizacja niedostępna", description: "Włącz GPS i uprawnienia lokalizacji.", variant: "destructive" });
    load();
  };

  const onRing = () => {
    if (ringing) return;
    const h = ringDevice();
    setRinging(true);
    toast({ title: "Sygnał uruchomiony", description: "Głośny sygnał w aplikacji. Stop aby wyciszyć." });
    setTimeout(() => { h.stop(); setRinging(false); }, 15000);
  };

  const onLock = () => guard("Zdalna blokada zgubionego telefonu", "Wymagana weryfikacja przed zablokowaniem urządzenia", async () => {
    setBusy(true);
    await lockDevice(device, profile);
    setBusy(false);
    toast({ title: "Urządzenie zablokowane zdalnie" });
    load();
  });

  const onWipe = () => guard("Zdalne wyczyszczenie (wipe)", "Wymagana weryfikacja przed wyczyszczeniem danych aplikacji", async () => {
    if (!caps.remoteWipe) { toast({ title: "Wipe w pakiecie Ultimate+", variant: "destructive" }); return; }
    setBusy(true);
    const res = await wipeDevice(device, profile);
    setBusy(false);
    if (res?.executedLocally) {
      window.location.href = "/login";
      return;
    }
    toast({ title: "Wipe zlecony", description: "Urządzenie zablokowane. Dane aplikacji i sesja zostaną usunięte na wybranym urządzeniu przy jego następnym uruchomieniu aplikacji." });
    load();
  });

  const onCapture = async () => {
    if (!caps.remoteCamera) { toast({ title: "Monitoring w pakiecie Ultimate+", variant: "destructive" }); return; }
    setBusy(true);
    setCapture(null);
    const r = await captureOnce();
    setBusy(false);
    setCapture(r);
    if (!r.photo_url && !r.audio_url) toast({ title: "Brak dostępu", description: "Wymagana zgoda na aparat/mikrofon.", variant: "destructive" });
    else toast({ title: "Zrzut pobrany" });
  };

  if (!profile) {
    return <div className="flex items-center justify-center h-full min-h-[60vh]"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>;
  }

  return (
    <div className="p-6 max-w-3xl mx-auto space-y-5 pb-24">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><ShieldAlert className="w-6 h-6 text-red-400" /> Zgubiony telefon</h1>
        <p className="text-slate-400 text-sm">Zlokalizuj, zadzwoń, zablokuj lub wyczyść zgubione urządzenie.</p>
      </div>

      {devices.length === 0 ? (
        <div className="rounded-2xl border border-dashed border-slate-700 p-8 text-center">
          <Smartphone className="w-8 h-8 text-slate-600 mx-auto mb-2" />
          <p className="text-sm text-slate-400">Brak zarejestrowanych urządzeń. Dodaj urządzenie w sekcji Device Info.</p>
        </div>
      ) : (
        <>
          <div className="flex gap-2 overflow-x-auto pb-1">
            {devices.map((d) => (
              <button key={d.id} onClick={() => setSelectedId(d.id)}
                className={`shrink-0 px-3 py-2 rounded-lg border text-sm transition-all ${d.id === device?.id ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-900/40 border-slate-800 text-slate-300"}`}>
                {d.device_name || d.model}
              </button>
            ))}
          </div>

          {device && (
            <>
              <LostDeviceMap device={device} />
              <LostDeviceActions caps={caps} busy={busy} onLocate={onLocate} onRing={onRing} onLock={onLock} onWipe={onWipe} onCapture={onCapture} />
              {ringing && (
                <div className="rounded-xl bg-cyan-500/10 border border-cyan-500/30 p-3 flex items-center gap-2 text-cyan-300 text-sm">
                  <Volume2 className="w-4 h-4 animate-pulse" /> Sygnał odtwarzany... <Loader2 className="w-3.5 h-3.5 animate-spin ml-auto" />
                </div>
              )}
              {capture && (capture.photo_url || capture.audio_url) && (
                <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-3">
                  <h3 className="font-semibold text-sm flex items-center gap-2"><Smartphone className="w-5 h-5 text-cyan-400" /> Zrzut z urządzenia</h3>
                  {capture.photo_url && <img src={capture.photo_url} alt="capture" className="rounded-lg w-full border border-slate-800" />}
                  {capture.audio_url && <audio src={capture.audio_url} controls className="w-full" />}
                </div>
              )}
              <p className="text-xs text-slate-500">Uwaga: web nie wyczyści systemu ani nie zadzwoni przez wyciszony głośnik — wipe działa na poziomie aplikacji, dzwonek odtwarza się w aplikacji.</p>
            </>
          )}
        </>
      )}
      {modal}
    </div>
  );
}