import React from "react";
import { MapPin, Clock } from "lucide-react";

// Live location of a lost device. Uses an OpenStreetMap embed (no API key
// required) so the owner can pan/zoom. Falls back to a "no location yet"
// prompt until the first locate ping.
export default function LostDeviceMap({ device }) {
  const lat = device?.location_lat;
  const lng = device?.location_lng;
  const hasLoc = typeof lat === "number" && typeof lng === "number" && lat !== 0 && lng !== 0;

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
      <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><MapPin className="w-5 h-5 text-cyan-400" /> Live location</h3>
      {hasLoc ? (
        <>
          <div className="rounded-xl overflow-hidden border border-slate-800 aspect-[4/3] bg-slate-950">
            <iframe
              title="device-map"
              className="w-full h-full"
              loading="lazy"
              src={`https://www.openstreetmap.org/export/embed.html?bbox=${lng - 0.01},${lat - 0.01},${lng + 0.01},${lat + 0.01}&layer=mapnik&marker=${lat},${lng}`}
            />
          </div>
          <div className="flex items-center justify-between mt-3 text-xs text-slate-400">
            <span className="font-mono">{lat.toFixed(5)}, {lng.toFixed(5)}</span>
            <a href={`https://www.openstreetmap.org/?mlat=${lat}&mlon=${lng}#map=17/${lat}/${lng}`} target="_blank" rel="noreferrer" className="text-cyan-400">Otwórz w mapach</a>
          </div>
          {device.last_located_at && (
            <p className="text-xs text-slate-500 mt-1 flex items-center gap-1.5"><Clock className="w-3.5 h-3.5" /> {new Date(device.last_located_at).toLocaleString()}</p>
          )}
        </>
      ) : (
        <div className="rounded-xl border border-dashed border-slate-700 p-8 text-center">
          <MapPin className="w-8 h-8 text-slate-600 mx-auto mb-2" />
          <p className="text-sm text-slate-400">Brak lokalizacji. Naciśnij „Zlokalizuj live", aby pobrać bieżące współrzędne urządzenia.</p>
        </div>
      )}
    </div>
  );
}