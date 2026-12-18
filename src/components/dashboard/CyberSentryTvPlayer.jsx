import React, { useState } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { Tv, Play, Radio, Calendar, Shield, Volume2 } from "lucide-react";

const TV_CHANNELS = [
  { 
    id: 1, 
    title: "CyberSentry 24/7 Security Live Stream", 
    category: "Live Feed", 
    videoUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
    desc: "Live monitoring of global threat intelligence, firewall telemetry, and security protocols." 
  },
  { 
    id: 2, 
    title: "How VPN & Encryption Work", 
    category: "Education", 
    videoUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
    desc: "Deep dive into WireGuard, mTLS, and encrypted packet tunneling." 
  },
  { 
    id: 3, 
    title: "Mobile & PC Security Life Hacks", 
    category: "Tutorial", 
    videoUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
    desc: "Essential steps to harden your devices against phishing and zero-day exploits." 
  }
];

const RAMOWKA = [
  { time: "00:00 - 04:00", show: "Global Threat Intelligence Digest", host: "CyberSentry Bot" },
  { time: "04:00 - 08:00", show: "Secure Networking & VPN Masterclass", host: "SyncPower IT" },
  { time: "08:00 - 12:00", show: "Mobile Antivirus & Malware Defense", host: "Dr. Cyber" },
  { time: "12:00 - 16:00", show: "Family Safe & Parental Control Setup", host: "Safety Team" },
  { time: "16:00 - 20:00", show: "Live Penetration Testing & Q&A", host: "Lead Security Eng." },
  { time: "20:00 - 24:00", show: "Cybersecurity News & Zero-Day Alerts", host: "Sentry AI" }
];

export default function CyberSentryTvPlayer() {
  const { t } = useLanguage();
  const [activeChannel, setActiveChannel] = useState(TV_CHANNELS[0]);
  const [showRamowka, setShowRamowka] = useState(false);

  return (
    <div className="rounded-2xl bg-slate-900/60 border border-slate-800 p-6 space-y-6 text-white shadow-2xl relative overflow-hidden">
      <div className="flex items-center justify-between border-b border-slate-800 pb-4">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-red-600/20 border border-red-500 flex items-center justify-center text-red-400">
            <Tv className="w-5 h-5 animate-pulse" />
          </div>
          <div>
            <h3 className="font-bold text-lg flex items-center gap-2">
              CyberSentry TV <span className="text-[10px] bg-red-600/20 text-red-400 px-2 py-0.5 rounded border border-red-500/30 uppercase font-bold">● LIVE 24/7</span>
            </h3>
            <p className="text-xs text-slate-400">Open-license security streams, tutorials, and network protection guides</p>
          </div>
        </div>
        <button 
          onClick={() => setShowRamowka(!showRamowka)}
          className="px-4 py-2 bg-slate-800 text-slate-200 rounded-xl text-xs font-bold hover:bg-slate-700 flex items-center gap-1.5"
        >
          <Calendar className="w-4 h-4 text-cyan-400" /> {showRamowka ? "Hide Schedule" : "Ramówka (Schedule)"}
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Video Player */}
        <div className="lg:col-span-2 space-y-3">
          <div className="rounded-2xl overflow-hidden border border-slate-800 aspect-video bg-slate-950 relative shadow-2xl">
            <video
              key={activeChannel.videoUrl}
              src={activeChannel.videoUrl}
              controls
              autoPlay
              muted
              loop
              playsInline
              className="w-full h-full object-cover"
            />
            {/* Top-Right CyberSentry TV Logo Overlay */}
            <div className="absolute top-3 right-3 bg-slate-950/80 backdrop-blur border border-red-500/40 px-3 py-1.5 rounded-xl flex items-center gap-2 shadow-lg z-10 pointer-events-none">
              <div className="w-2.5 h-2.5 rounded-full bg-red-500 animate-ping" />
              <span className="text-[10px] font-black tracking-widest text-white uppercase">CYBERSENTRY TV</span>
            </div>
          </div>

          <div>
            <h4 className="font-bold text-base text-white">{activeChannel.title}</h4>
            <p className="text-xs text-slate-400 mt-1">{activeChannel.desc}</p>
          </div>
        </div>

        {/* Channel Playlist */}
        <div className="space-y-3">
          <h4 className="text-xs font-bold text-slate-400 uppercase tracking-wider">Broadcast Channels & Playlist</h4>
          <div className="space-y-2">
            {TV_CHANNELS.map((ch) => (
              <button
                key={ch.id}
                onClick={() => setActiveChannel(ch)}
                className={`w-full text-left p-3.5 rounded-xl border transition-all flex items-center justify-between ${
                  activeChannel.id === ch.id 
                    ? "bg-red-600/15 border-red-500/50 text-white" 
                    : "bg-slate-950/60 border-slate-800 text-slate-300 hover:border-slate-700"
                }`}
              >
                <div className="space-y-1">
                  <span className="text-[10px] font-bold text-red-400 uppercase tracking-wider">{ch.category}</span>
                  <p className="text-xs font-semibold">{ch.title}</p>
                </div>
                <Play className={`w-4 h-4 shrink-0 ${activeChannel.id === ch.id ? "text-red-400 fill-red-400" : "text-slate-500"}`} />
              </button>
            ))}
          </div>

          {showRamowka && (
            <div className="bg-slate-950/80 border border-slate-800 rounded-xl p-4 space-y-2 animate-fadeIn">
              <h5 className="text-xs font-bold text-cyan-400 uppercase tracking-wider mb-2">Today's Ramówka (Broadcast Schedule)</h5>
              {RAMOWKA.map((r, i) => (
                <div key={i} className="text-[11px] flex items-center justify-between py-1 border-b border-slate-800/60 last:border-0">
                  <span className="font-mono text-slate-400">{r.time}</span>
                  <span className="font-semibold text-slate-200">{r.show}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
