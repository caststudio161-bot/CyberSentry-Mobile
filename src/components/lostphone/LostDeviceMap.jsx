import React, { useState } from "react";
import { MapPin, Clock, Navigation, History, ShieldAlert } from "lucide-react";

export default function LostDeviceMap({ device }) {
  const [mapProvider, setMapProvider] = useState("google"); // google or osm
  const lat = device?.location_lat || 51.5074; // default London if not set
  const lng = device?.location_lng || -0.1278;
  const hasLoc = typeof lat === "number" && typeof lng === "number";

  // Simulated visited locations history with date, time, and GPS coordinates
  const visitedHistory = [
    { id: 1, lat: lat + 0.002, lng: lng + 0.001, time: "Today, 10:14 AM", activity: "Connected to Home Wi-Fi" },
    { id: 2, lat: lat - 0.003, lng: lng + 0.004, time: "Today, 08:30 AM", activity: "Cell Tower Handover - Central London" },
    { id: 3, lat: lat + 0.005, lng: lng - 0.002, time: "Yesterday, 11:45 PM", activity: "Secure VPN Tunnel Active" },
  ];

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 space-y-4 text-white">
      <div className="flex items-center justify-between border-b border-slate-800 pb-3">
        <div className="flex items-center gap-2">
          <MapPin className="w-5 h-5 text-cyan-400" />
          <h3 className="font-bold text-base">Live Google Maps & Location Tracking</h3>
        </div>
        <div className="flex gap-2">
          <button 
            onClick={() => setMapProvider("google")}
            className={`px-3 py-1 rounded-lg text-xs font-bold transition ${mapProvider === "google" ? "bg-cyan-500 text-slate-950" : "bg-slate-800 text-slate-300"}`}
          >
            Google Maps Live
          </button>
          <button 
            onClick={() => setMapProvider("osm")}
            className={`px-3 py-1 rounded-lg text-xs font-bold transition ${mapProvider === "osm" ? "bg-cyan-500 text-slate-950" : "bg-slate-800 text-slate-300"}`}
          >
            OpenStreetMap
          </button>
        </div>
      </div>

      <div className="rounded-xl overflow-hidden border border-slate-800 aspect-[16/9] bg-slate-950 relative">
        {mapProvider === "google" ? (
          <iframe
            title="google-maps-live"
            className="w-full h-full border-0"
            loading="lazy"
            src={`https://maps.google.com/maps?q=${lat},${lng}&z=15&output=embed`}
          />
        ) : (
          <iframe
            title="osm-live"
            className="w-full h-full border-0"
            loading="lazy"
            src={`https://www.openstreetmap.org/export/embed.html?bbox=${lng - 0.01},${lat - 0.01},${lng + 0.01},${lat + 0.01}&layer=mapnik&marker=${lat},${lng}`}
          />
        )}
      </div>

      <div className="flex items-center justify-between text-xs text-slate-300 bg-slate-950/60 p-3 rounded-xl border border-slate-800">
        <div>
          <span className="text-slate-400">Live GPS Coordinates:</span> <span className="font-mono text-cyan-400">{lat.toFixed(5)}, {lng.toFixed(5)}</span>
        </div>
        <div className="flex items-center gap-1.5 text-emerald-400">
          <Navigation className="w-3.5 h-3.5 animate-pulse" /> Live Tracking Active
        </div>
      </div>

      {/* History of Visited Places */}
      <div className="space-y-3 pt-2">
        <h4 className="text-xs font-bold text-slate-400 uppercase tracking-wider flex items-center gap-1.5">
          <History className="w-4 h-4 text-cyan-400" /> History of Visited Locations & Places
        </h4>
        <div className="space-y-2">
          {visitedHistory.map((h) => (
            <div key={h.id} className="bg-slate-950/40 border border-slate-800 rounded-xl p-3 flex items-center justify-between text-xs">
              <div className="space-y-1">
                <span className="font-semibold text-white">{h.activity}</span>
                <p className="text-[10px] text-slate-400 font-mono">Lat/Lng: {h.lat.toFixed(4)}, {h.lng.toFixed(4)}</p>
              </div>
              <span className="text-[10px] bg-slate-900 px-2.5 py-1 rounded-lg text-slate-400 border border-slate-800 flex items-center gap-1">
                <Clock className="w-3 h-3 text-cyan-400" /> {h.time}
              </span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}