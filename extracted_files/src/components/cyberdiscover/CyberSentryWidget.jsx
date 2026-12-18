import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { Sparkles, Play, Shield, Loader2 } from "lucide-react";

// CyberSentry curiosity of the day + embedded video player widget. The video
// element supports any URL the user pastes (HTML5 playback).
export default function CyberSentryWidget({ profile }) {
  const [fact, setFact] = useState("");
  const [loading, setLoading] = useState(true);
  const [videoUrl, setVideoUrl] = useState("");

  useEffect(() => {
    (async () => {
      try {
        const res = await base44.integrations.Core.InvokeLLM({
          prompt: "Give one short, surprising cybersecurity fact or tip (max 2 sentences) that a mobile user would find interesting. Plain text only.",
          model: "gemini_3_flash",
        });
        setFact(typeof res === "string" ? res : res?.text || "");
      } catch (e) {}
      setLoading(false);
    })();
  }, []);

  return (
    <div className="rounded-2xl bg-gradient-to-br from-cyan-500/10 to-indigo-500/10 border border-cyan-400/20 p-4 space-y-3">
      <div className="flex items-center gap-2">
        <Shield className="w-5 h-5 text-cyan-300" />
        <h3 className="font-semibold text-sm text-white">Ciekawostka CyberSentry</h3>
      </div>
      {loading ? (
        <div className="flex items-center gap-2 text-slate-400 text-xs"><Loader2 className="w-3.5 h-3.5 animate-spin" /> Ładowanie…</div>
      ) : (
        <p className="text-sm text-slate-200 leading-relaxed flex items-start gap-2"><Sparkles className="w-4 h-4 text-cyan-300 mt-0.5 shrink-0" />{fact || "Cyberbezpieczeństwo zaczyna się od jednego mocnego hasła i włączonej weryfikacji dwuetapowej."}</p>
      )}

      {/* Video player */}
      <div className="rounded-xl overflow-hidden bg-slate-950 border border-slate-800">
        {videoUrl ? (
          <video src={videoUrl} controls className="w-full max-h-48 bg-black" />
        ) : (
          <div className="p-4 text-center">
            <Play className="w-8 h-8 text-cyan-400 mx-auto mb-2" />
            <p className="text-xs text-slate-400 mb-2">Odtwarzacz wideo CyberDiscover</p>
            <input value={videoUrl} onChange={(e) => setVideoUrl(e.target.value)} placeholder="Wklej URL wideo (mp4, webm…)" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-2.5 py-2 text-xs font-mono focus:border-cyan-500 focus:outline-none" />
          </div>
        )}
        {videoUrl && <button onClick={() => setVideoUrl("")} className="w-full text-[11px] text-slate-400 py-1.5 hover:bg-slate-800">Zmień wideo</button>}
      </div>
    </div>
  );
}