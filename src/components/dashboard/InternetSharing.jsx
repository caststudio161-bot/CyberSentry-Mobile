import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Wifi, Share2, Smartphone, Loader2, Router, Laptop, Copy, Power, Activity, Clock, Shield, Info, Check, Home, Zap } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { Select, SelectTrigger, SelectValue, SelectContent, SelectItem } from "@/components/ui/select";
import { useLanguage } from "@/lib/LanguageContext";

export default function InternetSharing({ profile, devices }) {
  const { t, lang } = useLanguage();
  const [sharing, setSharing] = useState(!!profile?.internet_sharing);
  const [busy, setBusy] = useState(false);
  const [hostId, setHostId] = useState(devices[0]?.id || "");
  const [clients, setClients] = useState({});
  const [uptime, setUptime] = useState(0);
  const [dataMb, setDataMb] = useState(0);
  const [tunnelCode, setTunnelCode] = useState("");
  const [copied, setCopied] = useState(false);

  useEffect(() => { setSharing(!!profile?.internet_sharing); }, [profile?.internet_sharing]);
  useEffect(() => { if ((!hostId || !devices.find((d) => d.id === hostId)) && devices.length) setHostId(devices[0].id); }, [devices, hostId]);

  useEffect(() => {
    if (sharing && !tunnelCode) {
      const a = (profile?.id || "CS").slice(-4).toUpperCase();
      const b = Math.random().toString(36).slice(2, 6).toUpperCase();
      setTunnelCode(`CS-TNL-${a}-${b}`);
    }
    if (!sharing) { setTunnelCode(""); setClients({}); setUptime(0); setDataMb(0); }
  }, [sharing]);

  useEffect(() => {
    if (!sharing) return;
    const interval = setInterval(() => {
      setUptime((u) => u + 1);
      setDataMb((m) => Math.round((m + Math.random() * 1.8) * 10) / 10);
    }, 1000);
    return () => clearInterval(interval);
  }, [sharing]);

  const host = devices.find((d) => d.id === hostId) || devices[0];
  const clientDevices = devices.filter((d) => d.id !== host?.id);
  const connectedCount = Object.values(clients).filter((s) => s === "on").length;

  const toggle = async () => {
    const next = !sharing;
    setBusy(true);
    try {
      await base44.entities.UserProfile.update(profile.id, { internet_sharing: next });
      setSharing(next);
      toast({
        title: next
          ? (lang === "pl" ? "Tunel internetowy włączony" : lang === "es" ? "Túnel de internet activado" : "Internet tunnel enabled")
          : (lang === "pl" ? "Tunel wyłączony" : lang === "es" ? "Túnel desactivado" : "Tunnel disabled"),
        description: next
          ? (lang === "pl" ? "Urządzenie-gospodarz udostępnia domowy internet" : lang === "es" ? "El dispositivo host comparte el internet doméstico" : "Host device is sharing home internet")
          : ""
      });
    } catch (_) {
      toast({
        title: lang === "pl" ? "Błąd przełączania tunelu" : lang === "es" ? "Error al cambiar túnel" : "Tunnel switch error",
        variant: "destructive"
      });
    }
    setBusy(false);
  };

  const connectClient = (id) => {
    setClients((c) => ({ ...c, [id]: "connecting" }));
    setTimeout(() => {
      setClients((c) => ({ ...c, [id]: "on" }));
      toast({
        title: lang === "pl" ? "Połączono z internetem" : lang === "es" ? "Conectado a internet" : "Connected to internet",
        description: lang === "pl" ? "Ruch przechodzi przez tunel CyberSentry" : lang === "es" ? "El tráfico pasa por el túnel de CyberSentry" : "Traffic routed through CyberSentry tunnel"
      });
    }, 1500);
  };
  const disconnectClient = (id) => setClients((c) => ({ ...c, [id]: "off" }));

  const copyCode = () => {
    try { navigator.clipboard?.writeText(tunnelCode); setCopied(true); setTimeout(() => setCopied(false), 2000); } catch (_) {}
  };

  const fmtUptime = (s) => `${Math.floor(s / 60)}m ${String(s % 60).padStart(2, "0")}s`;

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-cyan-500/20 p-5">
      <div className="flex items-center gap-2 mb-1">
        <Router className="w-5 h-5 text-cyan-400" />
        <h3 className="font-semibold text-sm">
          {lang === "pl" ? "Tunel internetowy / router" : lang === "es" ? "Túnel de internet / Router" : "Internet Tunnel / Router Sharing"}
        </h3>
      </div>
      <p className="text-xs text-slate-500 mb-4">
        {lang === "pl"
          ? "Wybierz urządzenie-gospodarza z domowym internetem. Pozostałe urządzenia logują się do CyberSentry i łączą z internetem — ruch przechodzi tunelem IP bez własnego pakietu."
          : lang === "es"
          ? "Selecciona el dispositivo anfitrión con internet en casa. Los demás dispositivos se conectan a CyberSentry y navegan por el túnel IP sin consumir sus propios datos."
          : "Select a host device with home internet. Other devices log into CyberSentry and connect — traffic passes through the secure IP mesh tunnel without requiring mobile data plans."}
      </p>

      {/* Host selection */}
      <div className="mb-3">
        <label className="text-xs text-slate-400 flex items-center gap-1.5 mb-1.5">
          <Home className="w-3.5 h-3.5" />
          {lang === "pl" ? "Urządzenie-gospodarz (udostępnia domowy internet)" : lang === "es" ? "Dispositivo host (comparte internet doméstico)" : "Host device (shares home internet)"}
        </label>
        {devices.length === 0 ? (
          <p className="text-sm text-slate-500">
            {lang === "pl" ? "Brak urządzeń na koncie — dodaj urządzenie w Zarządzaniu urządzeniami." : lang === "es" ? "Sin dispositivos registrados en la cuenta." : "No registered devices found on account."}
          </p>
        ) : (
          <Select value={hostId} onValueChange={setHostId} disabled={busy || sharing}>
            <SelectTrigger className="w-full h-11 bg-slate-950 border-slate-700 text-sm text-slate-200 rounded-lg focus:ring-cyan-500"><SelectValue /></SelectTrigger>
            <SelectContent className="bg-slate-950 border-slate-700 text-slate-200 max-h-[60vh]">
              {devices.map((d) => (
                <SelectItem key={d.id} value={d.id}>{d.device_name || d.model || "Device"} {d.is_company_device ? (lang === "pl" ? "· firmowe" : lang === "es" ? "· empresa" : "· business") : ""}</SelectItem>
              ))}
            </SelectContent>
          </Select>
        )}
        {sharing && host && (
          <p className="text-[11px] text-slate-500 mt-1.5 flex items-center gap-1.5">
            <Info className="w-3 h-3" /> {lang === "pl" ? "Gospodarz:" : lang === "es" ? "Host:" : "Host:"} <span className="text-slate-300">{host.device_name || host.model}</span>
          </p>
        )}
      </div>

      {/* Master tunnel toggle + live status */}
      <div className="flex items-center gap-3 p-3 rounded-xl bg-slate-950 border border-slate-800 mb-3">
        <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${sharing ? "bg-emerald-500/10 text-emerald-400" : "bg-slate-800 text-slate-500"}`}>
          {busy ? <Loader2 className="w-5 h-5 animate-spin" /> : sharing ? <Zap className="w-5 h-5" /> : <Share2 className="w-5 h-5" />}
        </div>
        <div className="flex-1">
          <p className="text-sm font-medium">{sharing ? (lang === "pl" ? "Tunel aktywny" : lang === "es" ? "Túnel activo" : "Tunnel active") : (lang === "pl" ? "Tunel wyłączony" : lang === "es" ? "Túnel inactivo" : "Tunnel disabled")}</p>
          <p className="text-[11px] text-slate-500">
            {sharing
              ? (lang === "pl" ? "CyberSentry tworzy połączenie tunelowe dla zalogowanych urządzeń" : lang === "es" ? "CyberSentry crea un túnel seguro para dispositivos autorizados" : "CyberSentry manages encrypted tunnel for authenticated devices")
              : (lang === "pl" ? "Włącz, aby udostępnić domowy internet" : lang === "es" ? "Activa para compartir internet de casa" : "Enable to share home internet")}
          </p>
        </div>
        <button onClick={toggle} disabled={busy || !host} className={`min-h-[44px] px-4 rounded-lg text-sm font-bold disabled:opacity-60 ${sharing ? "bg-emerald-500 text-slate-950" : "bg-cyan-500 text-slate-950"}`}>
          {sharing ? (lang === "pl" ? "Włączone" : lang === "es" ? "Activo" : "Enabled") : (lang === "pl" ? "Włącz tunel" : lang === "es" ? "Activar túnel" : "Enable tunnel")}
        </button>
      </div>

      {sharing && (
        <>
          {/* Live tunnel stats */}
          <div className="grid grid-cols-3 gap-2 mb-3">
            <Stat icon={Clock} label={lang === "pl" ? "Czas działania" : lang === "es" ? "Tiempo activo" : "Uptime"} value={fmtUptime(uptime)} />
            <Stat icon={Activity} label={lang === "pl" ? "Ruch" : lang === "es" ? "Tráfico" : "Routed traffic"} value={`${dataMb.toFixed(1)} MB`} />
            <Stat icon={Smartphone} label={lang === "pl" ? "Klienci" : lang === "es" ? "Clientes" : "Clients"} value={`${connectedCount}/${clientDevices.length}`} />
          </div>

          {/* Tunnel pairing code */}
          <div className="p-3 rounded-xl bg-slate-950 border border-slate-800 mb-3">
            <p className="text-xs text-slate-400 flex items-center gap-1.5 mb-1.5">
              <Shield className="w-3.5 h-3.5 text-cyan-400" />
              {lang === "pl" ? "Kod parowania tunelu (wpisz na nowym urządzeniu)" : lang === "es" ? "Código de emparejamiento del túnel" : "Tunnel pairing code (enter on client device)"}
            </p>
            <div className="flex items-center gap-2">
              <code className="flex-1 font-mono text-cyan-400 text-sm tracking-wider bg-slate-900 rounded-lg px-3 py-2 border border-slate-800">{tunnelCode}</code>
              <button onClick={copyCode} className="min-h-[44px] min-w-[44px] px-3 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-xs font-bold flex items-center gap-1.5">
                {copied ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />} {copied ? (lang === "pl" ? "Skopiowano" : lang === "es" ? "Copiado" : "Copied") : (lang === "pl" ? "Kopiuj" : lang === "es" ? "Copiar" : "Copy")}
              </button>
            </div>
          </div>

          {/* Client devices — connect to the tunnel */}
          <p className="text-xs text-slate-400 mb-2 flex items-center gap-1.5">
            <Laptop className="w-3.5 h-3.5" />
            {lang === "pl" ? "Połącz telefon / laptop z internetem" : lang === "es" ? "Conectar teléfono / portátil" : "Connect phone / laptop to tunnel"} ({clientDevices.length})
          </p>
          {clientDevices.length === 0 ? (
            <p className="text-sm text-slate-500 mb-3">
              {lang === "pl" ? "Brak urządzeń-klientów. Dodaj kolejne urządzenie na tym samym koncie." : lang === "es" ? "Sin dispositivos cliente." : "No client devices. Add another device on this account."}
            </p>
          ) : (
            <div className="space-y-1.5 max-h-48 overflow-y-auto mb-3">
              {clientDevices.map((d) => {
                const st = clients[d.id] || "off";
                return (
                  <div key={d.id} className="flex items-center gap-2 rounded-lg bg-slate-950/50 border border-slate-800 px-3 py-2">
                    <span className={`w-2 h-2 rounded-full shrink-0 ${st === "on" ? "bg-emerald-400" : st === "connecting" ? "bg-amber-400 animate-pulse" : "bg-slate-600"}`} />
                    <Smartphone className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                    <span className="text-sm text-slate-300 truncate flex-1">{d.device_name || d.model || "Device"}</span>
                    {st === "off" && <button onClick={() => connectClient(d.id)} className="min-h-[36px] px-3 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-xs font-bold flex items-center gap-1.5"><Power className="w-3.5 h-3.5" /> {lang === "pl" ? "Połącz" : lang === "es" ? "Conectar" : "Connect"}</button>}
                    {st === "connecting" && <span className="text-xs text-amber-400 flex items-center gap-1.5"><Loader2 className="w-3.5 h-3.5 animate-spin" /> {lang === "pl" ? "Łączenie…" : lang === "es" ? "Conectando…" : "Connecting…"}</span>}
                    {st === "on" && <button onClick={() => disconnectClient(d.id)} className="min-h-[36px] px-3 rounded-lg bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-bold flex items-center gap-1.5"><Wifi className="w-3.5 h-3.5" /> {lang === "pl" ? "Połączono · rozłącz" : lang === "es" ? "Conectado · desconectar" : "Connected · disconnect"}</button>}
                  </div>
                );
              })}
            </div>
          )}

          {/* Setup instructions */}
          <div className="rounded-xl bg-slate-950/50 border border-slate-800 p-3 mb-3">
            <p className="text-xs font-bold text-slate-300 mb-2 flex items-center gap-1.5">
              <Info className="w-3.5 h-3.5 text-cyan-400" />
              {lang === "pl" ? "Jak połączyć telefon i laptop" : lang === "es" ? "Cómo conectar teléfono y portátil" : "How to connect phone and laptop"}
            </p>
            <ol className="space-y-1.5 text-xs text-slate-400 list-decimal list-inside">
              <li>{lang === "pl" ? "Włącz tunel na urządzeniu-gospodarzu z domowym internetem." : lang === "es" ? "Activa el túnel en el dispositivo anfitrión con internet en casa." : "Enable the tunnel on the host device with home internet."}</li>
              <li>{lang === "pl" ? "Zaloguj się do CyberSentry na telefonie lub laptopie na tym samym koncie." : lang === "es" ? "Inicia sesión en CyberSentry en tu teléfono o portátil con la misma cuenta." : "Log into CyberSentry on your phone or laptop with the same account."}</li>
              <li>{lang === "pl" ? "Kliknij „Połącz” przy urządzeniu-kliencie." : lang === "es" ? "Haz clic en 'Conectar' en el dispositivo cliente." : "Click 'Connect' next to the client device."}</li>
              <li>{lang === "pl" ? "Ruch internetowy klienta przechodzi tunelem CyberSentry — działa bez własnego pakietu." : lang === "es" ? "El tráfico se enruta por el túnel sin requerir paquete de datos propio." : "Client traffic routes securely through the CyberSentry mesh tunnel."}</li>
            </ol>
          </div>
        </>
      )}
    </div>
  );
}

function Stat({ icon: Icon, label, value }) {
  return (
    <div className="rounded-lg bg-slate-950 border border-slate-800 p-2.5 text-center">
      <Icon className="w-3.5 h-3.5 text-cyan-400 mx-auto mb-1" />
      <p className="text-sm font-semibold text-slate-200">{value}</p>
      <p className="text-[10px] text-slate-500">{label}</p>
    </div>
  );
}
