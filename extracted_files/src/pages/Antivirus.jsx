import React, { useState, useEffect, useRef } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { useRefresh } from "@/lib/refreshContext";
import { toast } from "@/components/ui/use-toast";
import { Bug, Shield, Loader2, CheckCircle2, AlertTriangle, Zap, Scan, Activity, FileSearch, FileCheck2, FileX2, Ban, Network, Download, Smartphone, Trash2, RotateCcw, X, ShieldX, Laptop, Monitor, WifiOff } from "lucide-react";
import { detectDeviceInfo } from "@/lib/deviceInfo";
import { scanFile } from "@/lib/fileScanner";
import { getDeviceKind, deviceWordPl, deviceGenPl } from "@/lib/deviceType";
import { queueOfflineScan, flushOfflineQueue } from "@/lib/scanSync";
import { generateSecurityReportPdf } from "@/lib/securityReport";
import ScanArchive from "@/components/antivirus/ScanArchive";
import FullPhoneScan from "@/components/antivirus/FullPhoneScan";
import DataLeakScanner from "@/components/antivirus/DataLeakScanner";
import ComputerAntivirus from "@/components/antivirus/ComputerAntivirus";
import NetworkThreatsViz from "@/components/NetworkThreatsViz";

// Known connections the app communicates with. A web app cannot enumerate all
// OS-level network connections, so we list the app's own endpoints and let the
// user block any suspicious IP manually.
const KNOWN_CONNECTIONS = [
  { ip: "api.base44.app", label: "Base44 API", note: "App backend & data" },
  { ip: "ResellPortal API", label: "eSIM / phone numbers", note: "ResellPortal" },
  { ip: "api.stripe.com", label: "Stripe payments", note: "Checkout" },
  { ip: "VPN servers", label: "CyberSentry VPN", note: "Encrypted tunnel" },
];

const SCAN_MODES = [
  { id: "full", labelKey: "fullScan", descKey: "fullScanDesc", icon: Shield, accept: "*/*" },
  { id: "quick", labelKey: "quickScan", descKey: "quickScanDesc", icon: Zap, accept: "*/*" },
  { id: "data_leak", labelKey: "dataLeakScan", descKey: "dataLeakScanDesc", icon: Activity, accept: ".pdf,.doc,.docx,.xls,.xlsx,.csv,.txt,.zip" },
  { id: "network", labelKey: "networkScan", descKey: "networkScanDesc", icon: Bug, accept: "*/*" },
];

export default function Antivirus() {
  const { t } = useLanguage();
  const { setRefreshHandler } = useRefresh();
  const [profile, setProfile] = useState(null);
  const [deviceInfo, setDeviceInfo] = useState(null);
  const [scanning, setScanning] = useState(false);
  const [progress, setProgress] = useState(0);
  const [scannedFiles, setScannedFiles] = useState([]);
  const [currentFile, setCurrentFile] = useState(null);
  const [scanResult, setScanResult] = useState(null);
  const [scanInterval, setScanInterval] = useState("24h");
  const [history, setHistory] = useState([]);
  const [quarantine, setQuarantine] = useState([]);
  const [ipInput, setIpInput] = useState("");
  const [ipReason, setIpReason] = useState("");
  const [docPrompt, setDocPrompt] = useState(null); // { file, result }
  const [fullScanTrigger, setFullScanTrigger] = useState(0);
  const [devices, setDevices] = useState([]);
  const [targetId, setTargetId] = useState("phone");
  const [deviceKind] = useState(() => getDeviceKind());
  const [online, setOnline] = useState(() => navigator.onLine);
  const [scope, setScope] = useState("this");
  const filesInput = useRef(null);
  const docInput = useRef(null);
  const pendingMode = useRef("full");
  const fullScanRef = useRef(null);

  useEffect(() => { setDeviceInfo(detectDeviceInfo()); }, []);
  useEffect(() => { loadAll(); }, []);
  useEffect(() => { setRefreshHandler(loadAll); return () => setRefreshHandler(null); }, [setRefreshHandler]);
  useEffect(() => {
    const onOnline = async () => {
      setOnline(true);
      const r = await flushOfflineQueue(async (p) => { try { await base44.entities.ScanLog.create(p); } catch (e) {} });
      if (r.synced > 0) { toast({ title: `Zsynchronizowano ${r.synced} skan(ów) offline` }); loadAll(); }
    };
    const onOffline = () => setOnline(false);
    window.addEventListener("online", onOnline);
    window.addEventListener("offline", onOffline);
    return () => { window.removeEventListener("online", onOnline); window.removeEventListener("offline", onOffline); };
  }, []);

  const loadAll = async () => {
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      if (profiles.length > 0) {
        const p = profiles[0];
        setProfile(p);
        const [scans, q, ds] = await Promise.all([
          base44.entities.ScanLog.filter({ profile_id: p.id }, "-scan_date", 15),
          base44.entities.Quarantine.filter({ profile_id: p.id }, "-created_date", 50),
          base44.entities.Device.filter({ profile_id: p.id }),
        ]);
        setHistory(scans);
        setQuarantine(q);
        setDevices(ds);
      }
    } catch (e) {}
  };

  const pickFiles = (mode) => {
    pendingMode.current = mode;
    if (filesInput.current) {
      filesInput.current.accept = SCAN_MODES.find((m) => m.id === mode)?.accept || "*/*";
      filesInput.current.value = "";
      filesInput.current.click();
    }
  };

  const onFilesPicked = async (e) => {
    const files = Array.from(e.target.files || []);
    if (!files.length) return;
    await runFileScan(files, pendingMode.current);
  };

  const runFileScan = async (files, mode) => {
    setScanning(true);
    setProgress(0);
    setScanResult(null);
    setScannedFiles([]);
    const allThreats = [];
    const collected = [];
    for (let i = 0; i < files.length; i++) {
      const f = files[i];
      setCurrentFile(f.name);
      const res = await scanFile(f);
      collected.push({ ...res, status: res.threats.length ? "threat" : "clean" });
      setScannedFiles((prev) => [...prev, { ...res, status: res.threats.length ? "threat" : "clean" }]);
      if (res.threats.length) res.threats.forEach((th) => allThreats.push(th));
      setProgress(Math.round(((i + 1) / files.length) * 100));
    }
    setCurrentFile(null);
    setScanning(false);

    const result = {
      threatsFound: allThreats.length,
      threatsBlocked: allThreats.length,
      status: allThreats.length ? "threats_found" : "clean",
      detected: allThreats,
      filesScanned: files.length,
      mode,
    };
    setScanResult(result);

    // Quarantine every detected threat
    try {
      if (profile?.id && allThreats.length) {
        await base44.entities.Quarantine.bulkCreate(
          allThreats.map((th) => ({
            profile_id: profile.id,
            item_type: "threat",
            name: th.file,
            threat_type: th.type,
            severity: th.severity,
            source: mode,
            status: "quarantined",
            detail: `Heuristic detection · ${th.type}`,
          }))
        );
        toast({ title: t("avThreatQuarantined"), description: `${allThreats.length} ${t("avThreatFound")}` });
      }
    } catch (e) {}

    // Per-device scan: tag the log with the device this scan ran on (phone or a
    // specific computer), so stats stay individual per device — not per account.
    const targetDevice = targetId === "phone"
      ? devices.find((d) => d.device_type === "phone")
      : devices.find((d) => d.id === targetId);
    const scanDeviceKind = targetId === "phone" ? "phone" : "computer";
    const scanPayload = {
      profile_id: profile?.id || "unknown",
      device_id: targetDevice?.id || "",
      device_kind: scanDeviceKind,
      device_name: targetDevice?.device_name || (scanDeviceKind === "phone" ? "Telefon" : "Komputer"),
      scan_type: mode,
      threats_found: allThreats.length,
      threats_blocked: allThreats.length,
      status: result.status,
      scan_date: new Date().toISOString(),
      duration_sec: 1,
      details: collected.map((c) => `${c.name} (${c.status})`).join("; ").slice(0, 500) || "Scan completed",
      threat_details: allThreats.length ? JSON.stringify(allThreats) : "",
    };
    if (navigator.onLine) {
      try { await base44.entities.ScanLog.create(scanPayload); } catch (e) {}
    } else {
      queueOfflineScan(scanPayload);
      toast({ title: "Skan zakończony (offline)", description: "Wynik zapisano lokalnie — zsynchronizuje się po połączeniu z internetem." });
    }
    loadAll();
  };

  const pickDoc = () => {
    if (docInput.current) { docInput.current.value = ""; docInput.current.click(); }
  };
  const onDocPicked = async (e) => {
    const file = (e.target.files || [])[0];
    if (!file) return;
    const res = await scanFile(file);
    setDocPrompt({ file, result: res });
    if (res.threats.length && profile?.id) {
      try {
        await base44.entities.Quarantine.create({
          profile_id: profile.id, item_type: "threat", name: res.name,
          threat_type: res.threats[0].type, severity: res.threats[0].severity,
          source: "document_open", status: "quarantined", detail: `Blocked before opening · ${res.threats[0].type}`,
        });
        toast({ title: t("avThreatQuarantined"), description: res.name, variant: "destructive" });
      } catch (e) {}
      loadAll();
    }
  };
  const openDoc = () => {
    if (!docPrompt) return;
    const url = URL.createObjectURL(docPrompt.file);
    window.open(url, "_blank");
    setDocPrompt(null);
  };

  const blockIp = async () => {
    if (!ipInput.trim() || !profile?.id) return;
    try {
      await base44.entities.Quarantine.create({
        profile_id: profile.id, item_type: "ip", name: ipInput.trim(),
        threat_type: "Blocked IP", severity: "medium", source: "manual", status: "quarantined",
        detail: ipReason.trim() || "Manually blocked connection",
      });
      setIpInput(""); setIpReason("");
      toast({ title: t("avIpBlocked") });
      loadAll();
    } catch (e) {}
  };
  const restoreItem = async (q) => {
    try { await base44.entities.Quarantine.update(q.id, { status: "restored" }); toast({ title: t("avRestored") }); loadAll(); } catch (e) {}
  };
  const deleteItem = async (q) => {
    try { await base44.entities.Quarantine.delete(q.id); toast({ title: t("avDeleted") }); loadAll(); } catch (e) {}
  };

  const downloadReport = async () => {
    const di = deviceInfo || detectDeviceInfo();
    let device_uid = "";
    try {
      if (profile?.id) {
        const ds = await base44.entities.Device.filter({ profile_id: profile.id });
        device_uid = ds[0]?.device_uid || "";
      }
    } catch (_) {}
    generateSecurityReportPdf({ profile, scans: history, quarantine, deviceInfo: { ...di, device_uid } });
    toast({ title: t("avReportReady") });
  };

  const computers = devices.filter((d) => d.device_type === "laptop" || d.device_type === "desktop");
  const selectedComputer = computers.find((d) => d.id === targetId) || null;
  const visibleHistory = scope === "this" ? history.filter((s) => (s.device_kind || "phone") === deviceKind) : history;
  const qThreats = quarantine.filter((q) => q.item_type === "threat" && q.status === "quarantined");
  const qIps = quarantine.filter((q) => q.item_type === "ip" && q.status === "quarantined");
  const blockedIpSet = new Set(qIps.map((q) => q.name));

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6 pb-24">
      <div className="flex items-center justify-between flex-wrap gap-2">
        <div>
          <h1 className="text-2xl font-bold">{t("antivirus")}</h1>
          <p className="text-slate-400 text-sm">{t("avSubtitle")}</p>
        </div>
        <button onClick={downloadReport} className="min-h-[44px] px-3 rounded-lg border border-cyan-500/30 text-cyan-400 text-sm font-bold flex items-center gap-1.5"><Download className="w-4 h-4" /> {t("avDownloadReport")}</button>
      </div>

      {!online && (
        <div className="rounded-2xl bg-amber-500/10 border border-amber-500/30 p-4 flex items-center gap-3">
          <WifiOff className="w-5 h-5 text-amber-400 shrink-0" />
          <div>
            <p className="text-sm font-semibold text-amber-300">Tryb offline — skanowanie działa bez internetu</p>
            <p className="text-xs text-amber-200/80 mt-0.5">Skan i ochrona działają lokalnie na tym {deviceGenPl(deviceKind)}. Wyniki i zagrożenia zapiszą się na koncie automatycznie po ponownym połączeniu z internetem (router domowy lub dane komórkowe).</p>
          </div>
        </div>
      )}

      {/* Recognized device */}
      {deviceInfo && (
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
          <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm">
            {deviceKind === "phone" ? <Smartphone className="w-5 h-5 text-cyan-400" /> : <Monitor className="w-5 h-5 text-cyan-400" />}
            {t("avDeviceRecognized")} <span className="ml-1 text-[11px] px-2 py-0.5 rounded-full bg-cyan-500/10 text-cyan-300 border border-cyan-500/30">{deviceWordPl(deviceKind)}</span>
          </h3>
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 text-sm">
            <Param label={t("avModel")} value={deviceInfo.model} />
            <Param label={t("avManufacturer")} value={deviceInfo.manufacturer} />
            <Param label={t("avOs")} value={deviceInfo.os_version} />
            <Param label={t("avCores")} value={deviceInfo.processor} />
            <Param label={t("avScreen")} value={deviceInfo.screen} />
          </div>
        </div>
      )}

      {/* Protection target: phone or computer */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Shield className="w-5 h-5 text-cyan-400" /> Wybierz urządzenie do ochrony</h3>
        <div className="flex flex-wrap gap-2">
          <button onClick={() => setTargetId("phone")} className={`min-h-[44px] px-4 rounded-lg border text-sm font-bold flex items-center gap-2 ${targetId === "phone" ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>
            <Smartphone className="w-4 h-4" /> Telefon (to urządzenie)
          </button>
          {computers.map((d) => {
            const Ic = d.device_type === "laptop" ? Laptop : Monitor;
            return (
              <button key={d.id} onClick={() => setTargetId(d.id)} className={`min-h-[44px] px-4 rounded-lg border text-sm font-bold flex items-center gap-2 ${targetId === d.id ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>
                <Ic className="w-4 h-4" /> {d.device_name}
              </button>
            );
          })}
          {computers.length === 0 && <p className="text-xs text-slate-500 self-center">Brak komputerów — dodaj laptopa/komputer w Zarządzaniu urządzeniami (Zarządzanie urządzeniami na pulpicie).</p>}
        </div>
      </div>

      {selectedComputer && (
        <ComputerAntivirus device={selectedComputer} profile={profile} history={history} quarantine={quarantine} />
      )}

      {/* Scan hero */}
      <div className="relative overflow-hidden rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-6">
        <div className="absolute top-0 left-1/2 -translate-x-1/2 w-64 h-64 bg-cyan-500/10 rounded-full blur-[80px]" />
        <div className="relative text-center">
          <div className="relative inline-flex items-center justify-center w-28 h-28 mb-3">
            {scanning && (
              <svg className="absolute inset-0 w-full h-full -rotate-90" viewBox="0 0 100 100">
                <circle cx="50" cy="50" r="46" fill="none" stroke="#1e293b" strokeWidth="4" />
                <circle cx="50" cy="50" r="46" fill="none" stroke="#06b6d4" strokeWidth="4" strokeDasharray={`${progress * 2.89} 1000`} strokeLinecap="round" />
              </svg>
            )}
            <div className={`relative z-10 w-20 h-20 rounded-full flex items-center justify-center transition-colors ${scanning ? "bg-cyan-500/10" : scanResult?.status === "clean" ? "bg-emerald-500/10" : scanResult?.status === "threats_found" ? "bg-amber-500/10" : "bg-slate-800/50"}`}>
              {scanning ? <Loader2 className="w-10 h-10 text-cyan-400 animate-spin" /> : scanResult?.status === "clean" ? <CheckCircle2 className="w-10 h-10 text-emerald-400" /> : scanResult?.status === "threats_found" ? <AlertTriangle className="w-10 h-10 text-amber-400" /> : <Scan className="w-10 h-10 text-slate-500" />}
            </div>
          </div>
          {scanning ? (
            <><p className="text-lg font-semibold">{t("avScanningFiles")}</p><p className="text-cyan-400 text-2xl font-bold mt-1">{progress}%</p></>
          ) : scanResult ? (
            <><p className="text-lg font-semibold">{t("scanComplete")}</p><p className={`text-sm mt-1 ${scanResult.status === "clean" ? "text-emerald-400" : "text-amber-400"}`}>{scanResult.status === "clean" ? `${scanResult.filesScanned} ${t("avFilesScanned")} · ${t("noThreats")}` : `${scanResult.threatsBlocked} ${t("threatsBlocked")}`}</p></>
          ) : (
            <><p className="text-lg font-semibold">{t("securityScan")}</p><p className="text-slate-400 text-sm mt-1">{t("avNoFiles")}</p></>
          )}
          <button onClick={() => pickFiles("full")} disabled={scanning} className="mt-4 px-7 py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium disabled:opacity-50 flex items-center gap-2 mx-auto">
            {scanning ? <Loader2 className="w-5 h-5 animate-spin" /> : <Scan className="w-5 h-5" />}
            {scanning ? t("scanning") : t("avScanFiles")}
          </button>
          <button
            onClick={() => { setFullScanTrigger((n) => n + 1); fullScanRef.current?.scrollIntoView({ behavior: "smooth", block: "center" }); }}
            disabled={scanning}
            className="mt-3 px-5 py-2.5 rounded-xl border border-cyan-500/40 bg-cyan-500/10 text-cyan-300 text-sm font-bold disabled:opacity-50 flex items-center gap-2 mx-auto"
          >
            <Scan className="w-4 h-4" /> Skanuj wszystkie zasoby {deviceGenPl(deviceKind)}
          </button>
          <p className="text-xs text-slate-500 mt-2">Automatyczne skanowanie wszystkich zasobów — bez wybierania plików.</p>
        </div>

        {/* Live scanned files list */}
        {(scanning || scannedFiles.length > 0) && (
          <div className="relative mt-5 rounded-xl bg-slate-950/60 border border-slate-800 p-3 max-h-56 overflow-y-auto">
            {currentFile && <p className="text-xs text-cyan-400 mb-2 flex items-center gap-1.5"><Loader2 className="w-3.5 h-3.5 animate-spin" /> {currentFile}</p>}
            {scannedFiles.map((f, i) => (
              <div key={i} className="flex items-center gap-2 py-1.5 border-b border-slate-800/60 last:border-0">
                {f.status === "clean" ? <FileCheck2 className="w-4 h-4 text-emerald-400 shrink-0" /> : <FileX2 className="w-4 h-4 text-amber-400 shrink-0" />}
                <span className="text-xs font-mono text-slate-300 truncate flex-1">{f.name}</span>
                {f.hash && <span className="text-[10px] text-slate-600 hidden sm:inline">{f.hash.slice(0, 8)}</span>}
                <span className={`text-[10px] px-1.5 rounded ${f.status === "clean" ? "text-emerald-400" : "text-amber-400"}`}>{f.status === "clean" ? t("avClean") : t("avThreatFound")}</span>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Scan modes + scan document before opening */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
        {SCAN_MODES.map((st) => {
          const Icon = st.icon;
          return (
            <button key={st.id} onClick={() => pickFiles(st.id)} disabled={scanning} className="text-left p-4 rounded-xl bg-slate-900/40 border border-slate-800 hover:border-cyan-500/30 transition-all disabled:opacity-50">
              <Icon className="w-6 h-6 text-cyan-400 mb-2" />
              <p className="text-sm font-medium">{t(st.labelKey) || st.id}</p>
              <p className="text-xs text-slate-500 mt-0.5">{t(st.descKey) || ""}</p>
            </button>
          );
        })}
      </div>

      <button onClick={pickDoc} disabled={scanning} className="w-full min-h-[48px] rounded-xl border border-emerald-500/30 text-emerald-400 text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-50">
        <FileSearch className="w-4 h-4" /> {t("avScanDoc")}
      </button>

      {/* Data leak scan — internet-wide exposure check with OTP authorization */}
      <DataLeakScanner profile={profile} />

      {/* Connections & IP scan */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Network className="w-5 h-5 text-cyan-400" /> {t("avIpScan")}</h3>
        <div className="space-y-2 mb-4">
          {KNOWN_CONNECTIONS.map((c) => (
            <div key={c.ip} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950">
              <Network className="w-4 h-4 text-slate-400 shrink-0" />
              <div className="flex-1"><p className="text-sm font-mono">{c.ip}</p><p className="text-xs text-slate-500">{c.label} · {c.note}</p></div>
              {blockedIpSet.has(c.ip) ? <span className="text-xs text-red-400 flex items-center gap-1"><Ban className="w-3.5 h-3.5" /> {t("avBlock")}</span> : <CheckCircle2 className="w-4 h-4 text-emerald-400" />}
            </div>
          ))}
        </div>
        <div className="flex flex-col sm:flex-row gap-2">
          <input value={ipInput} onChange={(e) => setIpInput(e.target.value)} placeholder={t("avIpPlaceholder")} className="flex-1 min-h-[44px] rounded-lg bg-slate-950 border border-slate-800 px-3 text-sm font-mono text-slate-200" />
          <input value={ipReason} onChange={(e) => setIpReason(e.target.value)} placeholder={t("avBlockReason")} className="flex-1 min-h-[44px] rounded-lg bg-slate-950 border border-slate-800 px-3 text-sm text-slate-200" />
          <button onClick={blockIp} disabled={!ipInput.trim()} className="min-h-[44px] px-4 rounded-lg bg-red-500/10 border border-red-500/30 text-red-400 text-sm font-bold flex items-center gap-1.5 disabled:opacity-50"><Ban className="w-4 h-4" /> {t("avBlock")}</button>
        </div>
      </div>

      {/* Wizualizacja zagrożeń sieciowych */}
      <NetworkThreatsViz profile={profile} />

      {/* Quarantine */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><ShieldX className="w-5 h-5 text-amber-400" /> {t("avQuarantine")}</h3>
        {qThreats.length === 0 && qIps.length === 0 ? (
          <p className="text-sm text-slate-500 py-3 text-center">{t("avQuarantineEmpty")}</p>
        ) : (
          <div className="space-y-2">
            {qThreats.map((q) => (
              <QRow key={q.id} q={q} icon={AlertTriangle} color="amber" onRestore={() => restoreItem(q)} onDelete={() => deleteItem(q)} t={t} />
            ))}
            {qIps.map((q) => (
              <QRow key={q.id} q={q} icon={Ban} color="red" onRestore={() => restoreItem(q)} onDelete={() => deleteItem(q)} t={t} />
            ))}
          </div>
        )}
      </div>

      {/* Automatyczne skanowanie całego telefonu (schema + manual) */}
      <div ref={fullScanRef}>
        <FullPhoneScan profile={profile} onScanComplete={loadAll} triggerSignal={fullScanTrigger} />
      </div>

      {/* Scan history */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <div className="flex items-center justify-between mb-3 flex-wrap gap-2">
          <h3 className="font-semibold text-sm">{t("protectionHistory")}</h3>
          <div className="flex items-center gap-1 text-xs">
            <span className="text-slate-500 mr-1">Statystyki:</span>
            <button onClick={() => setScope("this")} className={`px-2.5 py-1 rounded-lg border ${scope === "this" ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-300" : "border-slate-800 text-slate-400"}`}>Ten {deviceWordPl(deviceKind).toLowerCase()}</button>
            <button onClick={() => setScope("all")} className={`px-2.5 py-1 rounded-lg border ${scope === "all" ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-300" : "border-slate-800 text-slate-400"}`}>Wszystkie</button>
          </div>
        </div>
        {visibleHistory.length === 0 ? <p className="text-sm text-slate-500 text-center py-4">No scans yet</p> : (
          <div className="space-y-2">
            {visibleHistory.map((s) => {
              let detected = [];
              try { detected = s.threat_details ? JSON.parse(s.threat_details) : []; } catch (e) {}
              return (
                <div key={s.id} className="rounded-lg bg-slate-800/30">
                  <div className="flex items-center gap-3 p-3">
                    {s.status === "clean" ? <CheckCircle2 className="w-5 h-5 text-emerald-400" /> : <AlertTriangle className="w-5 h-5 text-amber-400" />}
                    <div className="flex-1"><p className="text-sm capitalize">{s.scan_type} scan</p><p className="text-xs text-slate-500">{new Date(s.scan_date).toLocaleString()}</p></div>
                    <span className={`text-xs ${s.status === "clean" ? "text-emerald-400" : "text-amber-400"}`}>{s.threats_found > 0 ? `${s.threats_found} threats` : "Clean"}</span>
                  </div>
                  {detected.length > 0 && (
                    <div className="px-3 pb-3 space-y-1.5">
                      <p className="text-[11px] text-slate-500 uppercase tracking-wide">Detected threats:</p>
                      {detected.map((d, i) => (
                        <div key={i} className="flex items-center gap-2 text-xs bg-slate-950/50 rounded px-2 py-1.5">
                          <AlertTriangle className="w-3.5 h-3.5 text-amber-400 shrink-0" />
                          <span className="font-mono text-slate-300 truncate flex-1">{d.file}</span>
                          <span className="text-slate-400 hidden sm:inline">{d.type}</span>
                          <span className={`px-1.5 rounded text-[10px] ${d.severity === "high" ? "bg-red-500/20 text-red-400" : d.severity === "medium" ? "bg-amber-500/20 text-amber-400" : "bg-slate-600/30 text-slate-400"}`}>{d.severity}</span>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        )}
      </div>

      <ScanArchive profile={profile} deviceInfo={deviceInfo} onArchived={loadAll} />

      {/* Hidden file inputs */}
      <input type="file" multiple ref={filesInput} className="hidden" onChange={onFilesPicked} />
      <input type="file" ref={docInput} className="hidden" onChange={onDocPicked} />

      {/* Scan-before-open prompt */}
      {docPrompt && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4">
          <div className="w-full max-w-md rounded-2xl bg-slate-900 border border-slate-700 p-5">
            <div className="flex items-center justify-between mb-3">
              <h3 className="font-bold flex items-center gap-2"><FileSearch className="w-5 h-5 text-cyan-400" /> {t("avScanDoc")}</h3>
              <button onClick={() => setDocPrompt(null)} className="text-slate-400 hover:text-slate-200"><X className="w-5 h-5" /></button>
            </div>
            <p className="text-sm text-slate-300 mb-1 font-mono truncate">{docPrompt.file.name}</p>
            <p className="text-xs text-slate-500 mb-4">{t("avDocPrompt")}</p>
            {docPrompt.result.threats.length === 0 ? (
              <div className="flex items-center gap-3 p-3 rounded-lg bg-emerald-500/10 border border-emerald-500/30 mb-4">
                <CheckCircle2 className="w-5 h-5 text-emerald-400" />
                <span className="text-sm text-emerald-400">{t("avClean")} · SHA-256: {docPrompt.result.hash?.slice(0, 12)}…</span>
              </div>
            ) : (
              <div className="flex items-center gap-3 p-3 rounded-lg bg-amber-500/10 border border-amber-500/30 mb-4">
                <AlertTriangle className="w-5 h-5 text-amber-400" />
                <span className="text-sm text-amber-400">{docPrompt.result.threats[0].type} · {t("avThreatFound")}</span>
              </div>
            )}
            <div className="flex gap-2">
              {docPrompt.result.threats.length === 0 && <button onClick={openDoc} className="flex-1 min-h-[44px] rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center justify-center gap-1.5"><FileCheck2 className="w-4 h-4" /> {t("avOpenFile")}</button>}
              <button onClick={() => setDocPrompt(null)} className="flex-1 min-h-[44px] rounded-lg border border-slate-700 text-sm text-slate-300">{t("avCancel")}</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function Param({ label, value }) {
  return (
    <div>
      <p className="text-xs text-slate-500">{label}</p>
      <p className="text-sm text-slate-200 font-mono truncate">{value}</p>
    </div>
  );
}

function QRow({ q, icon: Icon, color, onRestore, onDelete, t }) {
  const c = color === "amber" ? "text-amber-400" : "text-red-400";
  return (
    <div className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950">
      <Icon className={`w-4 h-4 ${c} shrink-0`} />
      <div className="flex-1 min-w-0">
        <p className="text-sm font-mono truncate">{q.name}</p>
        <p className="text-xs text-slate-500 truncate">{q.threat_type}{q.detail ? ` · ${q.detail}` : ""}</p>
      </div>
      <button onClick={onRestore} className="min-h-[36px] min-w-[36px] px-2 rounded-lg border border-slate-700 text-slate-300 hover:bg-slate-800 flex items-center gap-1" title={t("avRestore")}><RotateCcw className="w-3.5 h-3.5" /></button>
      <button onClick={onDelete} className="min-h-[36px] min-w-[36px] px-2 rounded-lg border border-red-500/30 text-red-400 hover:bg-red-500/10 flex items-center gap-1" title={t("avDelete")}><Trash2 className="w-3.5 h-3.5" /></button>
    </div>
  );
}