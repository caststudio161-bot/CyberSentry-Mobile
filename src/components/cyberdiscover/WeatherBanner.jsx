import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import { CloudSun, Loader2, MapPin } from "lucide-react";

// Weather banner — current conditions pulled live from the web via InvokeLLM
// (add_context_from_internet). Falls back gracefully if offline.
export default function WeatherBanner({ country }) {
  const [w, setW] = useState(null);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState(false);

  const load = async () => {
    setLoading(true); setErr(false);
    try {
      const res = await base44.integrations.Core.InvokeLLM({
        prompt: `Return the current weather for ${country || "the user's region"}. Provide the temperature in Celsius, a short condition word (e.g. Clear, Rain, Clouds), the city/area name, humidity percent and wind speed in km/h. Pick a matching emoji for the condition.`,
        add_context_from_internet: true,
        model: "gemini_3_flash",
        response_json_schema: {
          type: "object",
          properties: {
            temp_c: { type: "number" },
            condition: { type: "string" },
            city: { type: "string" },
            humidity: { type: "number" },
            wind_kph: { type: "number" },
            emoji: { type: "string" },
          },
        },
      });
      setW(res);
    } catch (e) { setErr(true); }
    setLoading(false);
  };

  React.useEffect(() => { load(); }, []);

  return (
    <div className="rounded-2xl bg-gradient-to-br from-sky-500/10 to-indigo-500/10 border border-sky-400/20 p-4">
      <div className="flex items-center gap-3">
        <div className="w-12 h-12 rounded-xl bg-sky-400/15 flex items-center justify-center text-2xl">
          {loading ? <Loader2 className="w-5 h-5 text-sky-300 animate-spin" /> : <span>{w?.emoji || "🌐"}</span>}
        </div>
        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-1.5 text-xs text-sky-300">
            <MapPin className="w-3 h-3" /> {w?.city || country || "Your area"}
          </div>
          <div className="flex items-baseline gap-2">
            <span className="text-2xl font-bold text-white">{w ? `${Math.round(w.temp_c)}°` : "—"}</span>
            <span className="text-sm text-slate-300">{w?.condition || ""}</span>
          </div>
          <div className="text-xs text-slate-400">{w ? `Humidity ${w.humidity}% · Wind ${w.wind_kph} km/h` : "Loading live conditions…"}</div>
        </div>
        <CloudSun className="w-6 h-6 text-sky-300/60" />
      </div>
      {err && <p className="text-xs text-amber-400 mt-2">Live weather unavailable — try again later.</p>}
    </div>
  );
}