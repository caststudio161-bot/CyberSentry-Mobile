import React from "react";
import { useNavigate, useParams } from "react-router-dom";
import { ChevronLeft, Search } from "lucide-react";
import { discoverContent, DISCOVER_SECTION_KEYS, getBrowserLanguage } from "@/lib/cyberDiscoverContent";
import ThemeGallery from "@/components/cyberdiscover/ThemeGallery";
import QuickSiteManager from "@/components/cyberdiscover/QuickSiteManager";
import DiscoverControls from "@/components/cyberdiscover/DiscoverControls";

// A dedicated resource page for each CyberDiscover settings item. Content is
// in English by default and follows the browser/app language.
export default function DiscoverSettingsSection() {
  const { key } = useParams();
  const navigate = useNavigate();
  const browserLang = getBrowserLanguage();
  const content = discoverContent(browserLang);
  const valid = DISCOVER_SECTION_KEYS.includes(key);
  const section = valid ? content.sections[key] : null;

  return (
    <div className="min-h-[100dvh] bg-[#0a0f1c] text-slate-100">
      <div className="sticky top-0 z-20 bg-[#0a0f1c] border-b border-slate-800 flex items-center gap-2 px-3 py-3">
        <button onClick={() => navigate(-1)} className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-300 hover:bg-slate-800"><ChevronLeft className="w-5 h-5" /></button>
        <h1 className="font-semibold text-lg flex-1">{section?.title || t("settings")}</h1>
        <button className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-300 hover:bg-slate-800"><Search className="w-5 h-5" /></button>
      </div>

      <div className="px-4 py-4 space-y-4">
        {!section ? (
          <p className="text-sm text-slate-400">Unknown settings section.</p>
        ) : (
          <>
            <div className="rounded-2xl bg-slate-900/50 border border-slate-800 p-4">
              <h2 className="font-bold text-base mb-1">{section.title}</h2>
              <p className="text-sm text-slate-300">{section.intro}</p>
            </div>
            <div className="rounded-2xl bg-slate-900/30 border border-slate-800 p-4 space-y-2">
              {section.points.map((p, i) => (
                <div key={i} className="flex items-start gap-2 text-sm text-slate-300">
                  <span className="w-1.5 h-1.5 rounded-full bg-cyan-400 mt-2 shrink-0" />
                  <span>{p}</span>
                </div>
              ))}
            </div>
            {key === "home" && (
              <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-4 space-y-5">
                <ThemeGallery />
                <QuickSiteManager />
              </div>
            )}
            {key !== "home" && (
              <DiscoverControls
                sectionKey={key}
                onClearData={() => { try { localStorage.setItem("cyberdiscover_history", "[]"); localStorage.setItem("cyberdiscover_searches", "[]"); } catch (_) {} }}
              />
            )}
          </>
        )}
      </div>
    </div>
  );
}