import React, { useEffect, useState, useRef } from "react";
import { base44 } from "@/api/base44Client";
import { ADMIN_LOGIN_EMAIL } from "@/lib/packages";
import { Plus, Trash2, X, Upload, Play, Pause, Ban, Image as ImageIcon, FileCode, Type, Film, Loader2, Eye, Save, RefreshCw } from "lucide-react";

// AdBannerManager — admin "korektor" for CyberDiscover ad banners.
// Reserve a slot (generates an ADS number), then place a creative (image/gif/
// video/html/text) that auto-fits to the banner size. Manage schedule, status
// (active/paused/closed) and delete. English UI per request.
const PLACEMENTS = [
  { key: "start_top", label: "Start page — top" },
  { key: "start_inline", label: "Start page — inline" },
  { key: "url_bar_under", label: "Under URL bar" },
  { key: "reader_footer", label: "Reading mode — footer" },
  { key: "news_inline", label: "News strip — inline" },
  { key: "downloads_top", label: "Downloads — top" },
  { key: "history_top", label: "History — top" },
];
const AD_TYPES = [
  { key: "image", label: "Image", icon: ImageIcon },
  { key: "gif", label: "GIF", icon: ImageIcon },
  { key: "video", label: "Video", icon: Film },
  { key: "html", label: "HTML", icon: FileCode },
  { key: "text", label: "Text", icon: Type },
];
const RATIOS = ["16:1", "8:1", "4:1", "2:1", "1:1"];

function genAdsNumber() {
  const n = Math.floor(1000 + Math.random() * 9000);
  return `ADS-${n}`;
}

export default function AdBannerManager({ logAction }) {
  const [banners, setBanners] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(null); // banner being edited
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);
  const fileRef = useRef(null);

  const load = async () => {
    setLoading(true);
    try {
      const all = await base44.entities.AdBanner.list("-updated_date", 100);
      setBanners(all);
    } catch (_) {}
    setLoading(false);
  };

  useEffect(() => { load(); }, []);

  const reserveSlot = async (placement) => {
    const ads = genAdsNumber();
    try {
      const created = await base44.entities.AdBanner.create({
        ads_number: ads,
        placement,
        ad_type: "reserved",
        status: "reserved",
        aspect_ratio: "8:1",
        max_width: 768,
        visible_to_paid: false,
        created_by_email: ADMIN_LOGIN_EMAIL,
      });
      if (logAction) logAction("banner_reserve", created?.id || "", `Reserved ad slot ${ads} at ${placement}`);
      await load();
      // open editor for the new slot, using the create() return directly
      if (created) setEditing(created);
    } catch (e) { alert("Failed to reserve slot: " + (e.message || e)); }
  };

  const uploadFile = async (file) => {
    setUploading(true);
    try {
      const res = await base44.integrations.Core.UploadPublicFile({ file });
      setUploading(false);
      return res.file_url;
    } catch (e) {
      setUploading(false);
      alert("Upload failed: " + (e.message || e));
      return null;
    }
  };

  const saveBanner = async () => {
    setSaving(true);
    try {
      const patch = { ...editing };
      delete patch.id; delete patch.created_date; delete patch.updated_date; delete patch.created_by_id;
      await base44.entities.AdBanner.update(editing.id, patch);
      if (logAction) logAction("banner_update", editing.id, `Updated banner ${editing.ads_number} (${editing.status})`);
      await load();
      setEditing(null);
    } catch (e) { alert("Save failed: " + (e.message || e)); }
    setSaving(false);
  };

  const setStatus = async (b, status) => {
    try {
      await base44.entities.AdBanner.update(b.id, { status });
      if (logAction) logAction(`banner_${status}`, b.id, `Banner ${b.ads_number} → ${status}`);
      await load();
    } catch (e) { alert("Update failed: " + (e.message || e)); }
  };

  const removeBanner = async (b) => {
    if (!confirm(`Delete banner ${b.ads_number}? This cannot be undone.`)) return;
    try {
      await base44.entities.AdBanner.delete(b.id);
      if (logAction) logAction("banner_delete", b.id, `Deleted banner ${b.ads_number}`);
      await load();
    } catch (e) { alert("Delete failed: " + (e.message || e)); }
  };

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between flex-wrap gap-2">
        <h2 className="text-xl font-bold flex items-center gap-2"><ImageIcon className="w-5 h-5 text-cyan-400" />Ad Banner Manager</h2>
        <button onClick={load} className="min-h-[44px] px-3 rounded-lg border border-slate-700 text-slate-300 text-sm hover:bg-slate-800 flex items-center gap-2"><RefreshCw className="w-4 h-4" /> Refresh</button>
      </div>

      {/* Reserve a new slot */}
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <p className="text-sm font-semibold mb-1">Reserve an ad space</p>
        <p className="text-xs text-slate-500 mb-3">Pick where the banner appears — a new ADS number is generated for the slot.</p>
        <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
          {PLACEMENTS.map((p) => (
            <button key={p.key} onClick={() => reserveSlot(p.key)} className="min-h-[44px] px-3 py-2 rounded-lg bg-cyan-500/10 border border-cyan-500/20 text-cyan-300 text-xs hover:bg-cyan-500/20 flex items-center gap-2">
              <Plus className="w-3.5 h-3.5" /> {p.label}
            </button>
          ))}
        </div>
      </div>

      {/* Banner list */}
      <div className="space-y-2">
        <p className="text-xs text-slate-500 uppercase tracking-wider">All banners ({banners.length})</p>
        {loading ? (
          <div className="flex justify-center py-8"><Loader2 className="w-6 h-6 text-cyan-400 animate-spin" /></div>
        ) : banners.length === 0 ? (
          <p className="text-center text-slate-500 py-8 text-sm">No banners reserved yet.</p>
        ) : (
          banners.map((b) => {
            const pl = PLACEMENTS.find((p) => p.key === b.placement);
            return (
              <div key={b.id} className="flex flex-wrap items-center gap-3 p-3 rounded-xl bg-slate-900/40 border border-slate-800">
                <span className="font-mono text-xs text-cyan-400 shrink-0">{b.ads_number}</span>
                <div className="flex-1 min-w-[140px]">
                  <p className="text-sm font-medium truncate">{b.title || pl?.label || b.placement}</p>
                  <p className="text-xs text-slate-500">{pl?.label} · {b.ad_type}</p>
                </div>
                <span className={`text-xs px-2 py-1 rounded-full ${b.status === "active" ? "bg-emerald-500/10 text-emerald-400" : b.status === "paused" ? "bg-amber-500/10 text-amber-400" : b.status === "closed" ? "bg-slate-700 text-slate-400" : "bg-slate-800 text-slate-400"}`}>{b.status}</span>
                <div className="flex flex-wrap gap-1">
                  <button onClick={() => setEditing({ ...b })} className="min-w-[40px] min-h-[40px] p-2 rounded-lg bg-cyan-500/10 text-cyan-400 hover:bg-cyan-500/20 flex items-center justify-center" title="Edit"><Eye className="w-4 h-4" /></button>
                  {b.status === "active" ? (
                    <button onClick={() => setStatus(b, "paused")} className="min-w-[40px] min-h-[40px] p-2 rounded-lg bg-amber-500/10 text-amber-400 hover:bg-amber-500/20 flex items-center justify-center" title="Pause"><Pause className="w-4 h-4" /></button>
                  ) : (
                    <button onClick={() => setStatus(b, "active")} className="min-w-[40px] min-h-[40px] p-2 rounded-lg bg-emerald-500/10 text-emerald-400 hover:bg-emerald-500/20 flex items-center justify-center" title="Activate"><Play className="w-4 h-4" /></button>
                  )}
                  <button onClick={() => setStatus(b, "closed")} className="min-w-[40px] min-h-[40px] p-2 rounded-lg bg-slate-700/40 text-slate-400 hover:bg-slate-700 flex items-center justify-center" title="Close"><Ban className="w-4 h-4" /></button>
                  <button onClick={() => removeBanner(b)} className="min-w-[40px] min-h-[40px] p-2 rounded-lg bg-red-500/10 text-red-400 hover:bg-red-500/20 flex items-center justify-center" title="Delete"><Trash2 className="w-4 h-4" /></button>
                </div>
              </div>
            );
          })
        )}
      </div>

      {/* Editor modal */}
      {editing && (
        <div className="fixed inset-0 bg-black/80 z-[70] flex items-center justify-center p-4" onClick={() => setEditing(null)}>
          <div className="bg-[#0a0f1c] border border-slate-800 rounded-2xl p-5 max-w-lg w-full max-h-[90vh] overflow-y-auto" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-4">
              <div>
                <h3 className="font-bold text-base">Banner Editor</h3>
                <p className="text-xs font-mono text-cyan-400">{editing.ads_number}</p>
              </div>
              <button onClick={() => setEditing(null)} className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-400 hover:bg-slate-800"><X className="w-5 h-5" /></button>
            </div>

            <div className="space-y-3">
              <div>
                <label className="text-xs text-slate-400 mb-1 block">Ad type</label>
                <div className="flex flex-wrap gap-2">
                  {AD_TYPES.map((a) => {
                    const Icon = a.icon;
                    return (
                      <button key={a.key} type="button" onClick={() => setEditing({ ...editing, ad_type: a.key })} className={`px-3 py-2 rounded-lg text-xs flex items-center gap-1.5 ${editing.ad_type === a.key ? "bg-cyan-500 text-slate-950" : "bg-slate-800 text-slate-300 hover:bg-slate-700"}`}>
                        <Icon className="w-3.5 h-3.5" /> {a.label}
                      </button>
                    );
                  })}
                </div>
              </div>

              <div>
                <label className="text-xs text-slate-400 mb-1 block">Upload image / GIF / video</label>
                <div className="flex items-center gap-2">
                  <input ref={fileRef} type="file" accept="image/*,video/*" onChange={async (e) => { const f = e.target.files?.[0]; if (f) { const url = await uploadFile(f); if (url) setEditing({ ...editing, file_url: url }); } }} className="hidden" />
                  <button type="button" onClick={() => fileRef.current?.click()} disabled={uploading} className="px-3 py-2 rounded-lg bg-slate-800 text-slate-200 text-xs hover:bg-slate-700 flex items-center gap-2 disabled:opacity-50">
                    {uploading ? <Loader2 className="w-3.5 h-3.5 animate-spin" /> : <Upload className="w-3.5 h-3.5" />} {uploading ? "Uploading…" : "Choose file"}
                  </button>
                  {editing.file_url && <span className="text-xs text-cyan-400 truncate max-w-[180px]">file set</span>}
                </div>
                <p className="text-[10px] text-slate-500 mt-1">The creative auto-fits to the banner size below.</p>
              </div>

              {editing.ad_type === "html" && (
                <div>
                  <label className="text-xs text-slate-400 mb-1 block">HTML payload</label>
                  <textarea value={editing.html_payload || ""} onChange={(e) => setEditing({ ...editing, html_payload: e.target.value })} rows={4} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs font-mono focus:border-cyan-500 focus:outline-none" placeholder="<a href='...'><img src='...' /></a>" />
                </div>
              )}

              <div className="grid grid-cols-2 gap-2">
                <div>
                  <label className="text-xs text-slate-400 mb-1 block">Title (EN)</label>
                  <input value={editing.title || ""} onChange={(e) => setEditing({ ...editing, title: e.target.value })} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
                </div>
                <div>
                  <label className="text-xs text-slate-400 mb-1 block">CTA label (EN)</label>
                  <input value={editing.cta_label || ""} onChange={(e) => setEditing({ ...editing, cta_label: e.target.value })} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" placeholder="Learn more" />
                </div>
              </div>
              <div>
                <label className="text-xs text-slate-400 mb-1 block">Subtitle / body (EN)</label>
                <textarea value={editing.subtitle || ""} onChange={(e) => setEditing({ ...editing, subtitle: e.target.value })} rows={2} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
              </div>
              <div>
                <label className="text-xs text-slate-400 mb-1 block">Click-through URL</label>
                <input value={editing.link_url || ""} onChange={(e) => setEditing({ ...editing, link_url: e.target.value })} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none" placeholder="https://" />
              </div>

              <div className="grid grid-cols-3 gap-2">
                <div>
                  <label className="text-xs text-slate-400 mb-1 block">Aspect ratio</label>
                  <select value={editing.aspect_ratio || "8:1"} onChange={(e) => setEditing({ ...editing, aspect_ratio: e.target.value })} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-2 py-2 text-sm focus:border-cyan-500 focus:outline-none">
                    {RATIOS.map((r) => <option key={r} value={r}>{r}</option>)}
                  </select>
                </div>
                <div>
                  <label className="text-xs text-slate-400 mb-1 block">Max width (px)</label>
                  <input type="number" value={editing.max_width || 768} onChange={(e) => setEditing({ ...editing, max_width: parseInt(e.target.value) || 768 })} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-2 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
                </div>
                <div>
                  <label className="text-xs text-slate-400 mb-1 block">Status</label>
                  <select value={editing.status || "reserved"} onChange={(e) => setEditing({ ...editing, status: e.target.value })} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-2 py-2 text-sm focus:border-cyan-500 focus:outline-none">
                    <option value="reserved">Reserved</option>
                    <option value="active">Active</option>
                    <option value="paused">Paused</option>
                    <option value="closed">Closed</option>
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-2">
                <div>
                  <label className="text-xs text-slate-400 mb-1 block">Start at (live from)</label>
                  <input type="datetime-local" value={editing.start_at ? editing.start_at.slice(0, 16) : ""} onChange={(e) => setEditing({ ...editing, start_at: e.target.value ? new Date(e.target.value).toISOString() : "" })} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-2 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
                </div>
                <div>
                  <label className="text-xs text-slate-400 mb-1 block">End at (expires)</label>
                  <input type="datetime-local" value={editing.end_at ? editing.end_at.slice(0, 16) : ""} onChange={(e) => setEditing({ ...editing, end_at: e.target.value ? new Date(e.target.value).toISOString() : "" })} className="w-full bg-slate-900 border border-slate-700 rounded-lg px-2 py-2 text-sm focus:border-cyan-500 focus:outline-none" />
                </div>
              </div>

              <label className="flex items-center gap-2 text-sm text-slate-300">
                <input type="checkbox" checked={!!editing.visible_to_paid} onChange={(e) => setEditing({ ...editing, visible_to_paid: e.target.checked })} className="w-4 h-4 accent-cyan-500" />
                Show to paid (Pro/Ultimate/Business) subscribers too
              </label>

              {/* Preview */}
              <div>
                <p className="text-xs text-slate-400 mb-1">Preview (auto-fit)</p>
                <div className="rounded-lg overflow-hidden border border-slate-700" style={{ background: editing.bg_color || "#0a0f1c" }}>
                  <div className="relative w-full" style={{ paddingBottom: `${((parseInt((editing.aspect_ratio || "8:1").split(":")[1]) || 1) / (parseInt((editing.aspect_ratio || "8:1").split(":")[0]) || 8)) * 100}%` }}>
                    {editing.ad_type === "image" && editing.file_url && <img src={editing.file_url} alt="" className="absolute inset-0 w-full h-full object-cover" />}
                    {editing.ad_type === "video" && editing.file_url && <video src={editing.file_url} className="absolute inset-0 w-full h-full object-cover" autoPlay muted loop />}
                    {editing.ad_type === "html" && editing.html_payload && <div className="absolute inset-0" dangerouslySetInnerHTML={{ __html: editing.html_payload }} />}
                    {editing.ad_type === "text" && (
                      <div className="absolute inset-0 flex flex-col items-center justify-center text-center px-2">
                        <p className="text-sm font-bold text-white">{editing.title}</p>
                        <p className="text-[10px] text-slate-300">{editing.subtitle}</p>
                      </div>
                    )}
                  </div>
                </div>
              </div>

              <button onClick={saveBanner} disabled={saving} className="w-full min-h-[48px] py-3 rounded-xl bg-cyan-500 text-slate-950 font-bold text-sm hover:bg-cyan-400 disabled:opacity-50 flex items-center justify-center gap-2">
                {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />} Save banner
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}