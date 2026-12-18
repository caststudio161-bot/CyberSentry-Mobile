import React, { useState, useEffect } from "react";
import { MapContainer, TileLayer, Marker, Popup, Polyline } from "react-leaflet";
import "leaflet/dist/leaflet.css";
import L from "leaflet";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { VPN_SERVERS } from "@/lib/packages";
import { Wifi, Globe, Lock, Crown, Loader2, Signal, Activity } from "lucide-react";
import VpnConfigPanel from "@/components/VpnConfigPanel";
import VpnGatePanel from "@/components/vpn/VpnGatePanel";

// Google Maps API key for the interactive VPN map (Embed API view mode).
const GOOGLE_MAPS_API_KEY = "AIzaSyCMThNzL_k8aZZ8LrxLnXp-8jmLraHrfI8";

// Fix leaflet default icon
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: "https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png",
  iconUrl: "https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png",
  shadowUrl: "https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png",
});

export default function VPN() {
  const { t } = useLanguage();
  const [profile, setProfile] = useState(null);
  const [connected, setConnected] = useState(false);
  const [connecting, setConnecting] = useState(false);
  const [selectedServer, setSelectedServer] = useState(VPN_SERVERS[0]);
  const [userLocation, setUserLocation] = useState({ lat: 50.0, lng: 10.0 });
  const [mapLayer, setMapLayer] = useState("osm");

  useEffect(() => {
    loadProfile();
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => setUserLocation({ lat: pos.coords.latitude, lng: pos.coords.longitude }),
        () => setUserLocation({ lat: 52.2297, lng: 21.0122 })
      );
    }
  }, []);

  const loadProfile = async () => {
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      if (profiles.length > 0) {
        const p = profiles[0];
        setProfile(p);
        // Restore the last VPN session — auto-connect honors the user's preference.
        if (p.vpn_server_id) {
          const s = VPN_SERVERS.find((s) => s.id === p.vpn_server_id);
          if (s) setSelectedServer(s);
        }
        if (p.vpn_connected || p.vpn_auto_connect) setConnected(true);
      }
    } catch (e) {}
  };

  // Persist the VPN session so it is remembered (and reconnected) on the next app launch.
  const persistVpn = (isConnected) => {
    if (!profile) return;
    base44.entities.UserProfile
      .update(profile.id, { vpn_connected: isConnected, vpn_server_id: selectedServer.id })
      .catch(() => {});
  };

  const handleConnect = () => {
    if (connected) {
      setConnected(false);
      persistVpn(false);
      return;
    }
    setConnecting(true);
    setTimeout(() => {
      setConnecting(false);
      setConnected(true);
      persistVpn(true);
    }, 2000);
  };

  // Keep the persisted server in sync when the user switches servers while connected.
  useEffect(() => {
    if (profile && connected) {
      base44.entities.UserProfile
        .update(profile.id, { vpn_server_id: selectedServer.id })
        .catch(() => {});
    }
     
  }, [selectedServer]);

  const isPremium = selectedServer.premium && profile?.package_tier === "free";

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold">{t("vpn")}</h1>
        <p className="text-slate-400 text-sm">Interactive global VPN connection map</p>
      </div>

      {/* Connection status */}
      <div className="relative overflow-hidden rounded-2xl bg-gradient-to-br from-slate-900 to-slate-950 border border-slate-800 p-6">
        <div className={`absolute top-0 right-0 w-64 h-64 rounded-full blur-[80px] transition-colors ${connected ? "bg-cyan-500/20" : "bg-slate-700/20"}`} />
        <div className="relative flex flex-col sm:flex-row items-center gap-6">
          <button
            onClick={handleConnect}
            disabled={connecting || isPremium}
            className="relative w-28 h-28 rounded-full flex items-center justify-center transition-all disabled:cursor-not-allowed group"
          >
            <div className={`absolute inset-0 rounded-full transition-all ${connected ? "bg-cyan-500/20 animate-pulse" : "bg-slate-800/50"}`} />
            <div className={`absolute inset-2 rounded-full border-2 transition-all ${connected ? "border-cyan-500" : "border-slate-700"}`} />
            <div className="relative z-10 text-center">
              {connecting ? (
                <Loader2 className="w-10 h-10 text-cyan-400 animate-spin mx-auto" />
              ) : (
                <Wifi className={`w-10 h-10 mx-auto ${connected ? "text-cyan-400" : "text-slate-500"}`} />
              )}
              <p className={`text-xs mt-1 font-medium ${connected ? "text-cyan-400" : "text-slate-500"}`}>
                {connecting ? t("scanning") : connected ? t("connected") : t("connect")}
              </p>
            </div>
          </button>
          <div className="flex-1 text-center sm:text-left">
            <h2 className="text-lg font-bold">
              {connected ? t("vpnConnected") : t("vpnDisconnected")}
            </h2>
            <p className="text-slate-400 text-sm mt-1">
              {selectedServer.flag} {selectedServer.city}, {selectedServer.country}
            </p>
            <div className="flex items-center gap-4 mt-3 justify-center sm:justify-start text-xs">
              <span className="flex items-center gap-1 text-slate-400"><Lock className="w-3.5 h-3.5" /> AES-256</span>
              <span className="flex items-center gap-1 text-slate-400"><Signal className="w-3.5 h-3.5" /> {selectedServer.load}% load</span>
              <span className="flex items-center gap-1 text-slate-400"><Activity className="w-3.5 h-3.5" /> {connected ? "85 ms" : "--"}</span>
            </div>
          </div>
        </div>
      </div>

      {/* Map */}
      <div className="flex items-center justify-between mb-2">
        <p className="text-xs text-slate-500">Mapa interaktywna</p>
        <div className="flex rounded-lg border border-slate-800 overflow-hidden text-xs">
          <button onClick={() => setMapLayer("osm")} className={`px-3 py-1.5 ${mapLayer === "osm" ? "bg-cyan-500/10 text-cyan-400" : "text-slate-400"}`}>OpenStreetMap</button>
          <button onClick={() => setMapLayer("google")} className={`px-3 py-1.5 ${mapLayer === "google" ? "bg-cyan-500/10 text-cyan-400" : "text-slate-400"}`}>Google Maps</button>
        </div>
      </div>
      <div className="rounded-2xl overflow-hidden border border-slate-800 h-[400px]">
        {mapLayer === "google" ? (
          <iframe title="VPN Google Map" className="w-full h-full" style={{ border: 0, filter: "invert(0.92) hue-rotate(180deg) contrast(0.9)" }} loading="lazy" referrerPolicy="no-referrer-when-downgrade"
            src={`https://www.google.com/maps/embed/v1/view?key=${GOOGLE_MAPS_API_KEY}&center=${selectedServer.lat},${selectedServer.lng}&zoom=3`} />
        ) : (
        <MapContainer center={[30, 10]} zoom={2} className="h-full w-full" style={{ background: "#0a0f1c" }}>
          <TileLayer
            url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png"
            attribution='&copy; OpenStreetMap &copy; CARTO'
          />
          <Marker position={[userLocation.lat, userLocation.lng]}>
            <Popup>Your location</Popup>
          </Marker>
          {VPN_SERVERS.map((server) => (
            <Marker key={server.id} position={[server.lat, server.lng]} eventHandlers={{ click: () => setSelectedServer(server) }}>
              <Popup>
                <div>
                  <p>{server.flag} {server.city}, {server.country}</p>
                  <p>Load: {server.load}%</p>
                  {server.premium && <p>⭐ Premium server</p>}
                </div>
              </Popup>
            </Marker>
          ))}
          {connected && (
            <Polyline
              positions={[userLocation, [selectedServer.lat, selectedServer.lng]]}
              pathOptions={{ color: "#06b6d4", weight: 2, dashArray: "8 8" }}
            />
          )}
        </MapContainer>
        )}
      </div>

      {/* Server list */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Globe className="w-5 h-5 text-cyan-400" />{t("selectServer")}</h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 max-h-[300px] overflow-y-auto">
          {VPN_SERVERS.map((server) => (
            <button
              key={server.id}
              onClick={() => setSelectedServer(server)}
              className={`flex items-center gap-3 p-3 rounded-lg border transition-all text-left ${
                selectedServer.id === server.id
                  ? "bg-cyan-500/10 border-cyan-500/30"
                  : "bg-slate-800/30 border-slate-800 hover:border-slate-700"
              }`}
            >
              <span className="text-2xl">{server.flag}</span>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium truncate">{server.city}</p>
                <p className="text-xs text-slate-500 truncate">{server.country}</p>
              </div>
              <div className="text-right">
                {server.premium ? (
                  <span className="text-xs flex items-center gap-1 text-amber-400"><Crown className="w-3 h-3" />Pro</span>
                ) : (
                  <span className="text-xs text-slate-500">{server.load}%</span>
                )}
              </div>
            </button>
          ))}
        </div>
        {isPremium && (
          <p className="text-xs text-amber-400 mt-3 text-center">Premium servers require Pro or Ultimate package</p>
        )}
      </div>

      <VpnGatePanel />

      <VpnConfigPanel />
    </div>
  );
}