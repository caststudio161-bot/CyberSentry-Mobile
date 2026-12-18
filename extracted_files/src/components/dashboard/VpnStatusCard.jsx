import React from "react";
import { Link } from "react-router-dom";
import { Wifi, Shield, ChevronRight, Lock } from "lucide-react";
import { VPN_SERVERS } from "@/lib/packages";

// VPN connection status — restored from the persisted profile session.
export default function VpnStatusCard({ profile }) {
  const connected = !!(profile && profile.vpn_connected);
  const srv = profile && profile.vpn_server_id ? VPN_SERVERS.find((s) => s.id === profile.vpn_server_id) : null;

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
      <h3 className="font-semibold flex items-center gap-2 text-sm mb-3"><Shield className="w-4 h-4 text-cyan-400" /> Status VPN</h3>
      <div className="flex items-center gap-3">
        <div className={`w-11 h-11 rounded-xl flex items-center justify-center shrink-0 ${connected ? "bg-cyan-500/15 border border-cyan-500/40" : "bg-slate-800/50 border border-slate-700"}`}>
          <Wifi className={`w-5 h-5 ${connected ? "text-cyan-400" : "text-slate-500"}`} />
        </div>
        <div className="flex-1 min-w-0">
          <p className={`text-sm font-semibold ${connected ? "text-cyan-300" : "text-slate-300"}`}>{connected ? "Połączony" : "Rozłączony"}</p>
          <p className="text-xs text-slate-500 truncate">
            {connected ? (srv ? `${srv.flag} ${srv.city}, ${srv.country}` : "Serwer VPN") : "Ruch nieszyfrowany"}
          </p>
          <p className="text-[11px] text-slate-600 flex items-center gap-1 mt-0.5"><Lock className="w-3 h-3" /> AES-256 · WireGuard</p>
        </div>
      </div>
      <Link to="/vpn" className="mt-3 flex items-center justify-center gap-1 text-xs text-slate-400 hover:text-cyan-400"><span>{connected ? "Zarządzaj połączeniem" : "Połącz VPN"}</span><ChevronRight className="w-3.5 h-3.5" /></Link>
    </div>
  );
}