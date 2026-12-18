import React, { useState } from "react";
import { Film, Search, Sparkles, ShieldCheck, Heart, MessageSquare, Play, ThumbsUp, Eye, Share2, Compass, Flame } from "lucide-react";
import { toast } from "sonner";

const SAMPLE_VIDEOS = [
  { id: "dQw4w9WgXcQ", title: "CyberSentry 2026 Advanced AI Threat Defense Overview", channel: "SyncPower Security", views: "1.2M views", time: "2 days ago", duration: "10:45", category: "Security" },
  { id: "jNQXAC9IVRw", title: "Me at the zoo (Historical First YouTube Video)", channel: "Jawed", views: "320M views", time: "19 years ago", duration: "0:19", category: "History" },
  { id: "9bZkp7q19f0", title: "PSY - GANGNAM STYLE(강남스타일) M/V", channel: "officialpsy", views: "5.1B views", time: "14 years ago", duration: "4:13", category: "Music" },
  { id: "kJQP7kiw5Fk", title: "Luis Fonsi - Despacito ft. Daddy Yankee", channel: "LuisFonsiVEVO", views: "8.3B views", time: "9 years ago", duration: "4:41", category: "Music" },
  { id: "L_LUpnjgPso", title: "Smart Home Security Setup & Wi-Fi Router Hardening", channel: "CyberSentry Labs", views: "450K views", time: "1 week ago", duration: "15:20", category: "Tech" },
  { id: "3JZ_D3ELwOQ", title: "Quantum Encryption & Mobile Defense Systems", channel: "Tech Insights UK", views: "89K views", time: "3 days ago", duration: "8:12", category: "Tech" }
];

export default function YouTubeAppView({ initialUrl, onNavigate }) {
  const [searchQuery, setSearchQuery] = useState("");
  const [activeVideo, setActiveVideo] = useState(SAMPLE_VIDEOS[0]);
  const [filter, setFilter] = useState("All");

  const filteredVideos = SAMPLE_VIDEOS.filter(v => 
    filter === "All" || v.category === filter
  ).filter(v => 
    !searchQuery || v.title.toLowerCase().includes(searchQuery.toLowerCase()) || v.channel.toLowerCase().includes(searchQuery.toLowerCase())
  );

  return (
    <div className="w-full min-h-[calc(100dvh-150px)] bg-slate-950 text-slate-100 flex flex-col p-4 sm:p-6 overflow-y-auto">
      {/* YouTube App Top Header */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-white/10">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-2xl bg-red-600 flex items-center justify-center shadow-lg shadow-red-600/30">
            <Film className="w-6 h-6 text-white" />
          </div>
          <div>
            <h2 className="text-lg font-bold text-white flex items-center gap-2">
              CyberDiscover YouTube Hub
              <span className="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-red-500/20 text-red-300 border border-red-500/30">Ad-Free Stream</span>
            </h2>
            <p className="text-xs text-slate-400">Bezpieczny odtwarzacz YouTube z wbudowanym filtrem reklam i ochroną prywatności</p>
          </div>
        </div>

        {/* Search Bar */}
        <div className="flex-1 max-w-md flex items-center gap-2">
          <div className="flex-1 flex items-center gap-2 px-3 py-2 rounded-2xl bg-white/5 border border-white/15 focus-within:border-red-400">
            <Search className="w-4 h-4 text-red-400 shrink-0" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Szukaj filmów, kanałów lub treści…"
              className="w-full bg-transparent text-xs text-white placeholder-slate-400 focus:outline-none"
            />
          </div>
          <button
            onClick={() => {
              if (searchQuery) toast.success(`Wyszukano: ${searchQuery}`);
            }}
            className="px-4 py-2 rounded-2xl bg-red-600 hover:bg-red-500 text-white text-xs font-bold transition shadow"
          >
            Szukaj
          </button>
        </div>
      </div>

      {/* Main active video player */}
      {activeVideo && (
        <div className="my-6 grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 space-y-3">
            <div className="relative w-full aspect-video rounded-3xl overflow-hidden bg-black border border-white/15 shadow-2xl">
              <iframe
                src={`https://www.youtube-nocookie.com/embed/${activeVideo.id}?autoplay=0&modestbranding=1&rel=0`}
                title={activeVideo.title}
                className="w-full h-full border-0"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                allowFullScreen
              />
            </div>
            <div>
              <h3 className="text-base sm:text-lg font-bold text-white">{activeVideo.title}</h3>
              <div className="flex flex-wrap items-center justify-between gap-3 mt-2 text-xs text-slate-400 border-b border-white/10 pb-3">
                <div className="flex items-center gap-2">
                  <div className="w-8 h-8 rounded-full bg-red-500/20 text-red-400 font-bold flex items-center justify-center">
                    {activeVideo.channel[0]}
                  </div>
                  <div>
                    <div className="font-semibold text-white">{activeVideo.channel}</div>
                    <div className="text-[10px]">128K subskrybentów</div>
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  <button onClick={() => toast.success("Polubiono film")} className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 text-slate-200">
                    <ThumbsUp className="w-4 h-4 text-red-400" /> 45K
                  </button>
                  <button onClick={() => toast.success("Skopiowano link do schowka")} className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 text-slate-200">
                    <Share2 className="w-4 h-4" /> Udostępnij
                  </button>
                </div>
              </div>
            </div>
          </div>

          {/* Recommendations sidebar */}
          <div className="space-y-3">
            <h4 className="text-xs font-bold text-slate-400 uppercase tracking-wider flex items-center gap-1.5">
              <Flame className="w-3.5 h-3.5 text-red-400" /> Polecane filmy
            </h4>
            <div className="space-y-2.5 max-h-[400px] overflow-y-auto pr-1">
              {SAMPLE_VIDEOS.map((vid) => (
                <div
                  key={vid.id}
                  onClick={() => setActiveVideo(vid)}
                  className={`flex gap-3 p-2.5 rounded-2xl border transition cursor-pointer ${
                    activeVideo.id === vid.id
                      ? "bg-red-500/10 border-red-500/40"
                      : "bg-white/5 border-white/10 hover:bg-white/10"
                  }`}
                >
                  <div className="w-24 aspect-video rounded-xl bg-slate-900 overflow-hidden relative shrink-0 flex items-center justify-center">
                    <img src={`https://img.youtube.com/vi/${vid.id}/mqdefault.jpg`} alt={vid.title} className="w-full h-full object-cover" />
                    <div className="absolute inset-0 bg-black/30 flex items-center justify-center opacity-0 hover:opacity-100 transition">
                      <Play className="w-6 h-6 text-white fill-white" />
                    </div>
                  </div>
                  <div className="flex-1 min-w-0">
                    <h5 className="text-xs font-semibold text-white line-clamp-2">{vid.title}</h5>
                    <p className="text-[10px] text-slate-400 mt-1">{vid.channel}</p>
                    <p className="text-[10px] text-slate-500">{vid.views} · {vid.time}</p>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* Category filters */}
      <div className="flex items-center gap-2 overflow-x-auto pb-2 mb-4">
        {["All", "Security", "Tech", "Music", "History"].map((cat) => (
          <button
            key={cat}
            onClick={() => setFilter(cat)}
            className={`px-4 py-1.5 rounded-xl text-xs font-semibold transition shrink-0 ${
              filter === cat
                ? "bg-red-600 text-white shadow-lg shadow-red-600/30"
                : "bg-white/10 text-slate-300 hover:bg-white/15"
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* Video Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4">
        {filteredVideos.map((vid) => (
          <div
            key={vid.id}
            onClick={() => { setActiveVideo(vid); window.scrollTo({ top: 0, behavior: 'smooth' }); }}
            className="group rounded-3xl bg-white/5 border border-white/10 hover:border-red-500/40 p-3 transition cursor-pointer flex flex-col justify-between"
          >
            <div>
              <div className="relative aspect-video rounded-2xl overflow-hidden bg-slate-900 mb-3">
                <img src={`https://img.youtube.com/vi/${vid.id}/hqdefault.jpg`} alt={vid.title} className="w-full h-full object-cover group-hover:scale-105 transition duration-300" />
                <div className="absolute bottom-2 right-2 px-2 py-0.5 rounded-lg bg-black/80 text-[10px] font-mono font-bold text-white">
                  {vid.duration}
                </div>
                <div className="absolute inset-0 bg-black/40 flex items-center justify-center opacity-0 group-hover:opacity-100 transition">
                  <div className="w-12 h-12 rounded-full bg-red-600 flex items-center justify-center shadow-lg">
                    <Play className="w-5 h-5 text-white fill-white ml-0.5" />
                  </div>
                </div>
              </div>
              <h4 className="text-xs font-bold text-white line-clamp-2 group-hover:text-red-400 transition">{vid.title}</h4>
            </div>
            <div className="mt-3 pt-3 border-t border-white/10 flex items-center justify-between text-[11px] text-slate-400">
              <span className="truncate font-medium">{vid.channel}</span>
              <span>{vid.views}</span>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
