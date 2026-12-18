import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { ChevronLeft, Smartphone, Monitor, Trash2, History as HistoryIcon, Globe } from "lucide-react";
import { useLanguage } from "@/lib/LanguageContext";

const HIST_KEY = "cyberdiscover_history";
const THIRTY_DAYS = 30 * 24 * 60 * 60 * 1000;

function loadHistory() {
  try { return JSON.parse(localStorage.getItem(HIST_KEY) || "[]"); } catch (_) { return []; }
}
function saveHistory(h) { try { localStorage.setItem(HIST_KEY, JSON.stringify(h)); } catch (_) {} }

// Browsing history view with mobile/desktop layout toggle and an option to
// delete entries older than 30 days (with confirmation).
export default function DiscoverHistory() {
  const navigate = useNavigate();
  const { lang } = useLanguage();
  const en = lang !== "pl";
  const [items, setItems] = useState([]);
  const [view, setView] = useState("mobile");
  const [confirmOld, setConfirmOld] = useState(false);
  const [confirmAll, setConfirmAll] = useState(false);

  useEffect(() => { setItems(loadHistory()); }, []);

  const host = (u) => { try { return new URL(u).hostname.replace(/^www\./, ""); } catch (_) { return u; } };

  const remove = (i) => { const n = items.filter((_, idx) => idx !== i); setItems(n); saveHistory(n); };
  const clearAll = () => { setItems([]); saveHistory([]); setConfirmAll(false); };
  const deleteOld = () => {
    const cutoff = Date.now() - THIRTY_DAYS;
    const n = items.filter((h) => h.at >= cutoff);
    setItems(n); saveHistory(n); setConfirmOld(false);
  };

  const open = (h) => { navigate("/discover"); setTimeout(() => { /* re-open handled by start page */ }, 0); };

  return (
    <div className="min-h-[100dvh] bg-[#0a0f1c] text-slate-100">
      <div className="sticky top-0 z-20 bg-[#0a0f1c] border-b border-slate-800 flex items-center gap-2 px-3 py-3">
        <button onClick={() => navigate(-1)} className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-300 hover:bg-slate-800"><ChevronLeft className="w-5 h-5" /></button>
        <h1 className="font-semibold text-lg flex-1">{en ? "Browsing history" : "Historia przeglądania"}</h1>
      </div>

      <div className="px-4 py-4 space-y-4 max-w-2xl mx-auto">
        {/* View toggle */}
        <div className="flex items-center gap-2 rounded-xl bg-slate-900/50 border border-slate-800 p-1">
          <button onClick={() => setView("mobile")} className={`flex-1 min-h-[40px] rounded-lg text-sm font-bold flex items-center justify-center gap-1.5 ${view === "mobile" ? "bg-cyan-500 text-slate-950" : "text-slate-400"}`}><Smartphone className="w-4 h-4" /> {en ? "Mobile" : "Mobilny"}</button>
          <button onClick={() => setView("desktop")} className={`flex-1 min-h-[40px] rounded-lg text-sm font-bold flex items-center justify-center gap-1.5 ${view === "desktop" ? "bg-cyan-500 text-slate-950" : "text-slate-400"}`}><Monitor className="w-4 h-4" /> {en ? "Desktop" : "Pulpit"}</button>
        </div>

        {/* Actions */}
        <div className="flex gap-2">
          <button onClick={() => setConfirmOld(true)} className="flex-1 min-h-[44px] rounded-lg bg-amber-500/10 border border-amber-500/30 text-amber-400 text-sm font-bold flex items-center justify-center gap-2"><Trash2 className="w-4 h-4" /> {en ? "Delete > 30 days" : "Usuń > 30 dni"}</button>
          <button onClick={() => setConfirmAll(true)} className="flex-1 min-h-[44px] rounded-lg bg-red-500/10 border border-red-500/30 text-red-400 text-sm font-bold flex items-center justify-center gap-2"><Trash2 className="w-4 h-4" /> {en ? "Clear all" : "Wyczyść wszystko"}</button>
        </div>

        {items.length === 0 ? (
          <div className="text-center py-12 text-slate-500">
            <HistoryIcon className="w-10 h-10 mx-auto mb-2 opacity-50" />
            <p className="text-sm">{en ? "No browsing history yet." : "Brak historii przeglądania."}</p>
          </div>
        ) : view === "mobile" ? (
          <div className="space-y-1.5">
            {items.map((h, i) => (
              <div key={i} className="flex items-center gap-3 p-3 rounded-xl bg-slate-900/50 border border-slate-800">
                <img src={`https://www.google.com/s2/favicons?domain=${host(h.url)}&sz=32`} className="w-5 h-5 rounded shrink-0" alt="" onError={(e) => { e.currentTarget.style.display = "none"; }} />
                <div className="min-w-0 flex-1">
                  <p className="text-sm text-slate-100 truncate">{h.title}</p>
                  <p className="text-xs text-slate-500 truncate">{host(h.url)} · {new Date(h.at).toLocaleString()}</p>
                </div>
                <button onClick={() => remove(i)} className="text-slate-500 hover:text-red-400 shrink-0"><Trash2 className="w-4 h-4" /></button>
              </div>
            ))}
          </div>
        ) : (
          <div className="rounded-xl overflow-hidden border border-slate-800">
            <div className="grid grid-cols-12 text-xs font-bold text-slate-400 bg-slate-900/60 px-3 py-2">
              <div className="col-span-6">{en ? "Page" : "Strona"}</div>
              <div className="col-span-4">{en ? "Domain" : "Domena"}</div>
              <div className="col-span-2 text-right">{en ? "Time" : "Czas"}</div>
            </div>
            {items.map((h, i) => (
              <div key={i} className="grid grid-cols-12 items-center text-xs px-3 py-2.5 border-t border-slate-800/60 hover:bg-slate-800/30">
                <div className="col-span-6 flex items-center gap-2 min-w-0"><Globe className="w-3.5 h-3.5 text-cyan-400 shrink-0" /><span className="text-slate-100 truncate">{h.title}</span></div>
                <div className="col-span-4 text-slate-400 truncate">{host(h.url)}</div>
                <div className="col-span-2 text-right text-slate-500 flex items-center justify-end gap-1">{new Date(h.at).toLocaleDateString()}<button onClick={() => remove(i)} className="text-slate-600 hover:text-red-400 ml-1"><Trash2 className="w-3.5 h-3.5" /></button></div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Confirm dialogs */}
      {confirmOld && (
        <div className="fixed inset-0 bg-black/70 z-[80] flex items-center justify-center p-4" onClick={() => setConfirmOld(false)}>
          <div className="bg-[#0a0f1c] border border-slate-700 rounded-2xl p-5 max-w-sm w-full" onClick={(e) => e.stopPropagation()}>
            <h3 className="font-bold text-base mb-1">{en ? "Delete history older than 30 days?" : "Usunąć historię starszą niż 30 dni?"}</h3>
            <p className="text-sm text-slate-400 mb-4">{en ? "This will remove all entries older than 30 days. This cannot be undone." : "Spowoduje to usunięcie wpisów starszych niż 30 dni. Nie można cofnąć."}</p>
            <div className="flex gap-2">
              <button onClick={() => setConfirmOld(false)} className="flex-1 min-h-[44px] rounded-lg border border-slate-700 text-slate-300 text-sm">{en ? "Cancel" : "Anuluj"}</button>
              <button onClick={deleteOld} className="flex-1 min-h-[44px] rounded-lg bg-amber-500 text-slate-950 text-sm font-bold">{en ? "Delete" : "Usuń"}</button>
            </div>
          </div>
        </div>
      )}
      {confirmAll && (
        <div className="fixed inset-0 bg-black/70 z-[80] flex items-center justify-center p-4" onClick={() => setConfirmAll(false)}>
          <div className="bg-[#0a0f1c] border border-slate-700 rounded-2xl p-5 max-w-sm w-full" onClick={(e) => e.stopPropagation()}>
            <h3 className="font-bold text-base mb-1">{en ? "Clear all history?" : "Wyczyścić całą historię?"}</h3>
            <p className="text-sm text-slate-400 mb-4">{en ? "All browsing history will be permanently deleted." : "Cała historia przeglądania zostanie trwale usunięta."}</p>
            <div className="flex gap-2">
              <button onClick={() => setConfirmAll(false)} className="flex-1 min-h-[44px] rounded-lg border border-slate-700 text-slate-300 text-sm">{en ? "Cancel" : "Anuluj"}</button>
              <button onClick={clearAll} className="flex-1 min-h-[44px] rounded-lg bg-red-500 text-white text-sm font-bold">{en ? "Clear" : "Wyczyść"}</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}