import React, { useEffect, useState } from "react";
import { base44 } from "@/api/base44Client";
import { Server, Plus, RefreshCw, Trash2, Loader2, CheckCircle2, XCircle, Globe, Cloud, Copy, Check, ExternalLink, Code2 } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { APP_VERSION, SERVER_IP, SERVER_DOMAIN } from "@/lib/packages";

const PUBLISHED_URL = "https://cybersentry-app.base44.app";
const EMBED_SNIPPET = `<iframe src="${PUBLISHED_URL}" style="position:fixed;top:0;left:0;width:100vw;height:100vh;border:0" allow="geolocation; microphone; camera" title="CyberSentry Mobile Security"></iframe>`;

// Admin: zarządzanie wdrożeniami hostów + informacje o hostowaniu aplikacji +
// kod do osadzenia (embed) aplikacji na innym serwerze.
export default function HostDeploymentsPanel() {
  const [hosts, setHosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null);
  const [adding, setAdding] = useState(false);
  const [form, setForm] = useState({ label: "", host_ip: "", url: "", expected_version: "" });
  const [copied, setCopied] = useState(false);

  const load = async () => {
    try { setHosts(await base44.entities.HostDeployment.list("-created_date", 50)); } catch (_) {}
    setLoading(false);
  };
  useEffect(() => { load(); }, []);

  const addHost = async () => {
    if (!form.label || !form.url) { toast({ title: "Wymagane: nazwa i URL", variant: "destructive" }); return; }
    setAdding(true);
    try {
      await base44.entities.HostDeployment.create({ ...form, online: false });
      setForm({ label: "", host_ip: "", url: "", expected_version: "" });
      toast({ title: "Host wdrożenia dodany" });
      await load();
    } catch (e) { toast({ title: "Błąd dodawania", description: e?.message, variant: "destructive" }); }
    setAdding(false);
  };

  const check = async (h) => {
    setBusyId(h.id);
    try {
      const res = await base44.functions.invoke("checkHostStatus", { id: h.id });
      const data = res?.data || res;
      toast({ title: data?.online ? "Host online" : "Host offline", description: data?.note || "" });
      await load();
    } catch (e) { toast({ title: "Sprawdzanie nieudane", description: e?.message, variant: "destructive" }); }
    setBusyId(null);
  };

  const remove = async (h) => {
    try { await base44.entities.HostDeployment.delete(h.id); await load(); } catch (_) {}
  };

  const copyEmbed = async () => {
    try { await navigator.clipboard.writeText(EMBED_SNIPPET); setCopied(true); setTimeout(() => setCopied(false), 2000); toast({ title: "Kod osadzenia skopiowany" }); }
    catch (_) { toast({ title: "Nie udało się skopiować", variant: "destructive" }); }
  };

  return (
    <div className="space-y-4">
      <h2 className="text-xl font-bold flex items-center gap-2"><Cloud className="w-6 h-6 text-cyan-400" /> Wdrożenia hosta</h2>

      {/* App hosting info */}
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Server className="w-4 h-4 text-cyan-400" /> Hostowanie aplikacji</h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-sm">
          <Row label="Adres publikacji" value={PUBLISHED_URL} mono link />
          <Row label="Domena serwera" value={SERVER_DOMAIN} mono />
          <Row label="IP serwera" value={SERVER_IP} mono />
          <Row label="Wersja aplikacji" value={APP_VERSION} mono />
        </div>
        <a href={PUBLISHED_URL} target="_blank" rel="noreferrer" className="mt-3 inline-flex items-center gap-1.5 text-xs text-cyan-400 hover:underline">
          <ExternalLink className="w-3.5 h-3.5" /> Otwórz opublikowaną aplikację
        </a>
      </div>

      {/* Embed on another server */}
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-1 flex items-center gap-2 text-sm"><Code2 className="w-4 h-4 text-cyan-400" /> Osadź aplikację na innym serwerze</h3>
        <p className="text-xs text-slate-500 mb-3">Wklej ten fragment kodu HTML na dowolnym innym serwerze/stronie, aby osadzić aplikację w pełnym oknie.</p>
        <pre className="text-[11px] font-mono text-cyan-300 bg-slate-950 border border-slate-800 rounded-lg p-3 overflow-x-auto whitespace-pre-wrap break-all">{EMBED_SNIPPET}</pre>
        <button onClick={copyEmbed} className="mt-3 px-3 py-2 min-h-[40px] rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-medium hover:bg-cyan-500/20 flex items-center gap-2">
          {copied ? <Check className="w-4 h-4" /> : <Copy className="w-4 h-4" />} {copied ? "Skopiowano" : "Kopiuj kod osadzenia"}
        </button>
      </div>

      {/* Host targets */}
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-5">
        <div className="flex items-center justify-between mb-3">
          <h3 className="font-semibold flex items-center gap-2 text-sm"><Server className="w-4 h-4 text-cyan-400" /> Docelowe hosty wdrożenia</h3>
          <span className="text-[11px] text-slate-500">{hosts.length} hostów</span>
        </div>
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 mb-4">
          <input value={form.label} onChange={(e) => setForm({ ...form, label: e.target.value })} placeholder="Nazwa" className="min-h-[40px] bg-slate-950 border border-slate-700 rounded-lg px-2.5 text-sm focus:border-cyan-500 focus:outline-none" />
          <input value={form.host_ip} onChange={(e) => setForm({ ...form, host_ip: e.target.value })} placeholder="Host IP" className="min-h-[40px] bg-slate-950 border border-slate-700 rounded-lg px-2.5 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
          <input value={form.url} onChange={(e) => setForm({ ...form, url: e.target.value })} placeholder="https://host/health" className="min-h-[40px] bg-slate-950 border border-slate-700 rounded-lg px-2.5 text-sm font-mono focus:border-cyan-500 focus:outline-none col-span-2 sm:col-span-1" />
          <button onClick={addHost} disabled={adding} className="min-h-[40px] rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center justify-center gap-1.5 disabled:opacity-60">
            {adding ? <Loader2 className="w-4 h-4 animate-spin" /> : <Plus className="w-4 h-4" />} Dodaj
          </button>
        </div>
        {loading ? (
          <div className="flex justify-center py-6"><Loader2 className="w-6 h-6 text-cyan-400 animate-spin" /></div>
        ) : hosts.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-4">Brak hostów. Dodaj docelowy serwer, aby monitorować status wdrożenia.</p>
        ) : (
          <div className="space-y-2">
            {hosts.map((h) => (
              <div key={h.id} className="flex items-center gap-3 p-3 rounded-xl bg-slate-950/50 border border-slate-800">
                <div className={`w-9 h-9 rounded-lg flex items-center justify-center shrink-0 ${h.online ? "bg-emerald-500/10 text-emerald-400" : "bg-slate-800/60 text-slate-500"}`}>
                  {h.online ? <CheckCircle2 className="w-5 h-5" /> : <XCircle className="w-5 h-5" />}
                </div>
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-semibold truncate">{h.label}</p>
                  <p className="text-[11px] text-slate-500 truncate flex items-center gap-1.5"><Globe className="w-3 h-3 shrink-0" /> {h.url}{h.host_ip ? ` · ${h.host_ip}` : ""}</p>
                  <p className="text-[11px] text-slate-500">{h.status_note || "brak sprawdzenia"}{h.last_check_at ? ` · ${new Date(h.last_check_at).toLocaleString()}` : ""}</p>
                </div>
                {h.last_version && <span className="hidden sm:block text-[10px] px-2 py-0.5 rounded-full bg-cyan-500/10 text-cyan-400 font-mono">{h.last_version}</span>}
                <button onClick={() => check(h)} disabled={busyId === h.id} aria-label="Sprawdź teraz" className="min-w-[44px] min-h-[44px] rounded-lg bg-cyan-500/10 text-cyan-400 hover:bg-cyan-500/20 flex items-center justify-center disabled:opacity-60">
                  {busyId === h.id ? <Loader2 className="w-4 h-4 animate-spin" /> : <RefreshCw className="w-4 h-4" />}
                </button>
                <button onClick={() => remove(h)} aria-label="Usuń host" className="min-w-[44px] min-h-[44px] rounded-lg bg-red-500/10 text-red-400 hover:bg-red-500/20 flex items-center justify-center">
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

function Row({ label, value, mono, link }) {
  return (
    <div className="flex justify-between items-center gap-2 p-2.5 rounded-lg bg-slate-950/40 border border-slate-800">
      <span className="text-slate-500 text-xs shrink-0">{label}</span>
      {link ? (
        <a href={value} target="_blank" rel="noreferrer" className={`text-cyan-400 text-xs truncate hover:underline ${mono ? "font-mono" : ""}`}>{value}</a>
      ) : (
        <span className={`text-slate-200 text-xs truncate ${mono ? "font-mono" : ""}`}>{value}</span>
      )}
    </div>
  );
}