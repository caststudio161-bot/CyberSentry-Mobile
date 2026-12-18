import React, { useEffect, useState } from "react";
import { base44 } from "@/api/base44Client";
import { ExternalLink, ImageOff } from "lucide-react";

// Renders a reserved / active ad banner slot in CyberDiscover.
// Admin reserves a slot with an ADS number; the creative (image/gif/video/html/text)
// auto-fits to the banner's aspect ratio and max width. Banners are hidden from
// Pro/Ultimate/Business subscribers unless the banner's visible_to_paid flag is on.
//
// <AdSlot placement="start_top" profile={profile} onTrack={(b)=>...} />
export default function AdSlot({ placement, profile, onTrack }) {
  const [banner, setBanner] = useState(null);
  const [loading, setLoading] = useState(true);

  const isPaid = ["pro", "ultimate", "business"].includes(profile?.package_tier);

  useEffect(() => {
    let active = true;
    (async () => {
      try {
        const all = await base44.entities.AdBanner.list("-updated_date", 50);
        const now = Date.now();
        const live = all.find((b) => {
          if (b.placement !== placement) return false;
          if (b.status !== "active") return false;
          if (isPaid && !b.visible_to_paid) return false;
          if (b.start_at && new Date(b.start_at).getTime() > now) return false;
          if (b.end_at && new Date(b.end_at).getTime() < now) return false;
          return true;
        });
        if (active) setBanner(live || null);
      } catch (_) {}
      if (active) setLoading(false);
    })();
    return () => { active = false; };
  }, [placement, isPaid]);

  if (loading) return null;
  if (!banner) return null;

  const trackClick = async () => {
    try {
      await base44.entities.AdBanner.update(banner.id, { click_count: (banner.click_count || 0) + 1 });
    } catch (_) {}
    if (onTrack) onTrack(banner);
    if (banner.link_url) {
      try {
        const u = new URL(banner.link_url);
        if (u.protocol === "http:" || u.protocol === "https:") window.open(banner.link_url, "_blank", "noopener,noreferrer");
      } catch (_) {}
    }
  };

  // Auto-fit: compute container style from aspect ratio + max width.
  const [aw, ah] = (banner.aspect_ratio || "8:1").split(":").map((n) => parseInt(n, 10) || 8);
  const ratioPct = (ah / aw) * 100;
  const containerStyle = {
    maxWidth: `${banner.max_width || 768}px`,
    background: banner.bg_color || "#0a0f1c",
  };
  const accent = banner.accent_color || "#06b6d4";

  const renderCreative = () => {
    if (banner.ad_type === "image" || banner.ad_type === "gif") {
      return <img src={banner.file_url} alt={banner.title || "Ad"} className="absolute inset-0 w-full h-full object-cover" loading="lazy" />;
    }
    if (banner.ad_type === "video" && banner.file_url) {
      return <video src={banner.file_url} className="absolute inset-0 w-full h-full object-cover" autoPlay muted loop playsInline />;
    }
    if (banner.ad_type === "html" && banner.html_payload) {
      // Render admin-authored HTML ad creative inside a sandboxed iframe with NO
      // allow-same-origin: scripts run but the iframe gets a unique opaque origin, so
      // it cannot touch the parent app's DOM or localStorage (no token theft / session hijack).
      return (
        <iframe
          title="ad-creative"
          sandbox="allow-scripts"
          srcDoc={banner.html_payload}
          className="absolute inset-0 w-full h-full"
          style={{ border: "none", background: "transparent" }}
          loading="lazy"
        />
      );
    }
    // text / reserved fallback
    return (
      <div className="absolute inset-0 flex flex-col items-center justify-center text-center px-4 gap-1">
        {banner.file_url ? <img src={banner.file_url} alt={banner.title || ""} className="max-h-full max-w-full object-contain" /> : null}
        {banner.title && <p className="text-sm font-bold text-white leading-tight">{banner.title}</p>}
        {banner.subtitle && <p className="text-[11px] text-slate-300 leading-tight line-clamp-2">{banner.subtitle}</p>}
      </div>
    );
  };

  return (
    <div className="w-full flex justify-center my-3">
      <button
        type="button"
        onClick={trackClick}
        className="relative w-full rounded-2xl overflow-hidden border border-white/10 group focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400"
        style={containerStyle}
      >
        <div className="relative w-full" style={{ paddingBottom: `${ratioPct}%` }}>
          {renderCreative()}
          {/* CTA overlay */}
          {banner.cta_label && (
            <span
              className="absolute bottom-2 right-2 text-[10px] font-bold px-2.5 py-1 rounded-full text-slate-950 flex items-center gap-1 opacity-90 group-hover:opacity-100"
              style={{ background: accent }}
            >
              {banner.cta_label} <ExternalLink className="w-2.5 h-2.5" />
            </span>
          )}
          {/* ADS number tag */}
          <span className="absolute top-1.5 left-2 text-[9px] font-mono text-slate-500/70 uppercase tracking-wider select-none">
            {banner.ads_number}
          </span>
        </div>
      </button>
    </div>
  );
}

// Empty-slot placeholder (reserved, not yet filled) — shows the ADS number so
// the admin knows which slot to fill. Only shown when no live banner exists.
export function ReservedSlot({ placement, adsNumber }) {
  return (
    <div className="w-full flex justify-center my-3">
      <div className="relative w-full max-w-3xl rounded-2xl border border-dashed border-slate-700/50 bg-slate-900/30 flex items-center justify-center py-3">
        <div className="flex items-center gap-2 text-slate-600">
          <ImageOff className="w-3.5 h-3.5" />
          <span className="text-[10px] font-mono uppercase tracking-wider">Ad space · {adsNumber || placement}</span>
        </div>
      </div>
    </div>
  );
}