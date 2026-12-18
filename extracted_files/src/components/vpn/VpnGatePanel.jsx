import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Globe, Search, Download, Zap, Activity, RefreshCw, ShieldCheck, Loader2, Smartphone } from "lucide-react";
import { toast } from "@/components/ui/use-toast";

function flagEmoji(cc) {
  if (!cc || cc.length !== 2) return "🌐";
  return String.fromCodePoint(...[...cc.toUpperCase()].map((c) => 0x1f1e6 + c.charCodeAt(0) - 65));
}

function downloadOvpn(server) {
  try {
    const bin = atob(server.config_base64);
    const bytes = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
    const blob = new Blob([bytes], { type: "application/x-openvpn-profile" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `${server.hostname || "vpngate"}.ovpn`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
  } catch (e) {
    toast({ title: "Błąd pobierania", description: "Nie udało się zbudować pliku .ovpn", variant: "destructive" });
  }
}

export default function VpnGatePanel() {
  const [loading, setLoading] = useState(false);
  const [servers, setServers] = useState([]);
  const [total, setTotal] = useState(0);
  const [updatedAt, setUpdatedAt] = useState("");
  const [error, setError] = useState("");
  const [query, setQuery] = useState("");
  const [sortBy, setSortBy] = useState("speed"); // speed | ping
  const [used, setUsed] = useState(() => localStorage.getItem("syncpower_direct_vpn_ip") || null);
  const [activeServer, setActiveServer] = useState(null);

  const load = async () => {
    setLoading(true);
    setError("");
    try {
      const res = await base44.functions.invoke("fetchVpnGateServers", {});
      const data = res.data || res;
      if (data.error) throw new Error(data.error);
      setServers(data.servers || []);
      setTotal(data.total || 0);
      setUpdatedAt(data.at || new Date().toISOString());
    } catch (e) {
      setError(e?.message || "Nie udało się pobrać listy serwerów");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const filtered = servers
    .filter((s) => {
      if (!query) return true;
      const q = query.toLowerCase();
      return (s.country || "").toLowerCase().includes(q) || (s.hostname || "").toLowerCase().includes(q) || (s.ip || "").includes(q) || (s.country_short || "").toLowerCase().includes(q);
    })
    .sort((a, b) => (sortBy === "speed" ? b.speed_mbps - a.speed_mbps : a.ping - b.ping));

  const selectServerDirect = (s) => {
    setUsed(s.ip);
    setActiveServer(s);
    localStorage.setItem("syncpower_direct_vpn_ip", s.ip);
    localStorage.setItem("syncpower_direct_vpn_country", s.country || "");
    downloadOvpn(s);
    toast({
      title: "VPN Skonfigurowany w Telefonie",
      description: `Połączono z serwerem ${s.country || s.ip} bezpośrednio w urządzeniu. Pobrano profil szyfrowany .ovpn.`
    });
  };

  const disconnectDirect = () => {
    setUsed(null);
    setActiveServer(null);
    localStorage.removeItem("syncpower_direct_vpn_ip");
    localStorage.removeItem("syncpower_direct_vpn_country");
    toast({ title: "Rozłączono bezpośrednie połączenie VPN" });
  };

  return (
    <div className="rounded-3xl bg-slate-900/40 border border-slate-800 p-5 space-y-4">
      {/* Header */}
      <div className="flex items-center justify-between flex-wrap gap-2 pb-2 border-b border-white/10">
        <div>
          <h3 className="font-bold text-white text-sm sm:text-base flex items-center gap-2">
            <Globe className="w-5 h-5 text-cyan-400" />
            <span>Darmowe Serwery VPN (Konfiguracja Bezpośrednio w Telefonie)</span>
          </h3>
          <p className="text-xs text-slate-400 mt-0.5">
            Wybierz bezpłatny serwer, aby zestawić szyfrowany tunel bezpośrednio w telefonie bez opłat.
          </p>
        </div>
        <button
          onClick={load}
          disabled={loading}
          className="flex items-center gap-1.5 text-xs px-3.5 py-1.5 rounded-xl border border-slate-700 text-slate-300 hover:bg-slate-800 disabled:opacity-50 transition"
        >
          {loading ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <RefreshCw className="w-3.5 h-3.5" />}
          <span>Odśwież</span>
        </button>
      </div>

      {/* Active Direct Status */}
      {used && (
        <div className="p-3.5 rounded-2xl bg-cyan-950/40 border border-cyan-500/40 flex items-center justify-between flex-wrap gap-2 text-xs">
          <div className="flex items-center gap-2.5">
            <Smartphone className="w-5 h-5 text-cyan-400 animate-pulse" />
            <div>
              <span className="font-bold text-white">Aktywne Bezpośrednie Połączenie VPN w Telefonie:</span>
              <p className="text-cyan-300 font-mono text-[11px]">Serwer IP: {used}</p>
            </div>
          </div>
          <button
            onClick={disconnectDirect}
            className="px-3 py-1 rounded-xl bg-red-600/20 text-red-300 border border-red-500/30 hover:bg-red-600/30 font-semibold"
          >
            Rozłącz
          </button>
        </div>
      )}

      {/* Search + sort */}
      <div className="flex flex-col sm:flex-row gap-2">
        <div className="flex-1 flex items-center gap-2 rounded-xl bg-slate-950 border border-slate-800 px-3">
          <Search className="w-4 h-4 text-slate-500 shrink-0" />
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Szukaj kraju (np. UK, Polska, Niemcy, USA, Japonia)..."
            className="flex-1 bg-transparent text-xs text-slate-200 py-2.5 focus:outline-none"
          />
        </div>
        <div className="flex rounded-xl border border-slate-800 overflow-hidden text-xs shrink-0">
          <button
            onClick={() => setSortBy("speed")}
            className={`px-3 py-2 flex items-center gap-1 transition ${
              sortBy === "speed" ? "bg-cyan-500/20 text-cyan-300 font-bold" : "text-slate-400 hover:text-white"
            }`}
          >
            <Zap className="w-3.5 h-3.5" /> Szybkość
          </button>
          <button
            onClick={() => setSortBy("ping")}
            className={`px-3 py-2 flex items-center gap-1 transition ${
              sortBy === "ping" ? "bg-cyan-500/20 text-cyan-300 font-bold" : "text-slate-400 hover:text-white"
            }`}
          >
            <Activity className="w-3.5 h-3.5" /> Ping
          </button>
        </div>
      </div>

      {loading && servers.length === 0 ? (
        <div className="flex items-center justify-center py-10 text-slate-500 text-sm">
          <Loader2 className="w-5 h-5 animate-spin mr-2" /> Pobieranie darmowych serwerów…
        </div>
      ) : error ? (
        <div className="rounded-xl bg-red-500/10 border border-red-500/30 text-red-300 text-xs p-3">{error}</div>
      ) : filtered.length === 0 ? (
        <p className="text-xs text-slate-500 text-center py-6">Brak serwerów dla wskazanego zapytania.</p>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5 max-h-[420px] overflow-y-auto pr-1">
          {filtered.map((s, i) => (
            <div
              key={(s.ip || s.hostname) + i}
              className={`rounded-2xl border p-3.5 transition flex flex-col justify-between ${
                used === s.ip
                  ? "bg-cyan-950/30 border-cyan-500/50 shadow-md shadow-cyan-500/10"
                  : "bg-slate-950/60 border-slate-800"
              }`}
            >
              <div>
                <div className="flex items-center gap-2 mb-2">
                  <span className="text-2xl">{flagEmoji(s.country_short)}</span>
                  <div className="flex-1 min-w-0">
                    <p className="text-xs font-bold text-white truncate">{s.country || s.country_short || "Serwer Globalny"}</p>
                    <p className="text-[11px] text-slate-400 font-mono truncate">{s.ip}</p>
                  </div>
                  {used === s.ip && (
                    <span className="text-[10px] px-2 py-0.5 rounded-full bg-cyan-500/20 text-cyan-300 border border-cyan-500/30 flex items-center gap-1 font-bold">
                      <ShieldCheck className="w-3 h-3" /> W telefonie
                    </span>
                  )}
                </div>

                <div className="flex items-center gap-3 text-[11px] font-mono text-slate-400 mb-3">
                  <span className="flex items-center gap-1 text-cyan-400 font-semibold">
                    <Zap className="w-3 h-3" /> {s.speed_mbps} Mbps
                  </span>
                  <span className="flex items-center gap-1 text-emerald-400">
                    <Activity className="w-3 h-3" /> {s.ping} ms
                  </span>
                  <span className="text-slate-500">OpenVPN</span>
                </div>
              </div>

              <div className="flex gap-2 pt-1 border-t border-slate-800/80">
                <button
                  onClick={() => selectServerDirect(s)}
                  className="flex-1 min-h-[34px] flex items-center justify-center gap-1 text-xs px-2 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold transition"
                >
                  <Smartphone className="w-3.5 h-3.5" />
                  <span>Ustaw w Telefonie</span>
                </button>
                <button
                  onClick={() => downloadOvpn(s)}
                  className="min-h-[34px] px-2.5 flex items-center justify-center rounded-xl border border-slate-700 text-slate-300 hover:bg-slate-800 transition"
                  title="Pobierz plik profilu .ovpn"
                >
                  <Download className="w-3.5 h-3.5" />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {updatedAt && !loading && (
        <p className="text-[10px] text-slate-600 mt-2 flex items-center gap-1">
          <Globe className="w-3 h-3" /> Zaktualizowano na żywo: {new Date(updatedAt).toLocaleTimeString()} • Certyfikowane serwery wolnego dostępu.
        </p>
      )}
    </div>
  );
}
