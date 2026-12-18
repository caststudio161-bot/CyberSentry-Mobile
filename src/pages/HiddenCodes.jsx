import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { useToast } from "@/components/ui/use-toast";
import { Delete, Loader2, KeyRound, Gift, Unlock, Cpu, Tag, CheckCircle2 } from "lucide-react";
import { detectDeviceInfo } from "@/lib/deviceInfo";

const KEYS = ["1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#"];

function detectPlatform() {
  const ua = navigator.userAgent;
  if (/android/i.test(ua)) return "android";
  if (/iphone|ipad|ipod/i.test(ua)) return "ios";
  return "web";
}

export default function HiddenCodes() {
  const { toast } = useToast();
  const [entry, setEntry] = useState("");
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState(null);
  const [redeemed, setRedeemed] = useState([]);
  const [profile, setProfile] = useState(null);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      const ps = await base44.entities.UserProfile.filter({ email: me.email });
      if (ps.length) {
        const p = ps[0];
        setProfile(p);
        const r = await base44.entities.RedeemedCode.filter({ profile_id: p.id }, "-redeemed_at", 50);
        setRedeemed(r);
      }
    } catch (e) {}
  };
  useEffect(() => { load(); }, []);

  const press = (k) => setEntry((prev) => (prev.length < 24 ? prev + k : prev));
  const backspace = () => setEntry((prev) => prev.slice(0, -1));
  const clear = () => { setEntry(""); setResult(null); };

  const submit = async () => {
    if (!entry.trim() || busy) return;
    setBusy(true);
    setResult(null);
    try {
      const di = detectDeviceInfo();
      const res = await base44.functions.invoke("redeemHiddenCode", {
        code: entry.trim(),
        device_info: { ...di, platform: detectPlatform() },
      });
      const data = res?.data || res;
      if (data?.ok) {
        const rw = data.reward || {};
        setResult(rw);
        toast({ title: "Kod zaakceptowany", description: rw.description || rw.title || "" });
        load();
      } else {
        toast({ title: data?.message || "Nieznany kod", variant: "destructive" });
      }
    } catch (e) {
      toast({ title: "Błąd weryfikacji", variant: "destructive" });
    }
    setBusy(false);
  };

  return (
    <div className="p-6 max-w-md mx-auto space-y-5 pb-24">
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2"><KeyRound className="w-6 h-6 text-amber-400" /> Kody ukryte</h1>
        <p className="text-slate-400 text-sm mt-1">Wpisz ukryty kod na klawiaturze telefonu, aby odblokować zniżki, funkcje i ukryte dane urządzenia.</p>
      </div>

      {/* Display */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <div className="flex items-center justify-between mb-4">
          <div className="w-10 h-10 rounded-full bg-amber-500/10 flex items-center justify-center"><KeyRound className="w-5 h-5 text-amber-400" /></div>
          <div className="flex-1 mx-3 text-right font-mono text-2xl tracking-wider min-h-[2.5rem] flex items-center justify-end" aria-live="polite">
            {entry || <span className="text-slate-600 text-base">••••</span>}
          </div>
          <button onClick={backspace} aria-label="Backspace" className="min-w-[44px] min-h-[44px] p-2 rounded-lg text-slate-300 hover:bg-slate-800 flex items-center justify-center"><Delete className="w-5 h-5" /></button>
        </div>

        {/* Keypad */}
        <div className="grid grid-cols-3 gap-3">
          {KEYS.map((k) => (
            <button key={k} onClick={() => press(k)} className="h-14 rounded-xl bg-slate-800/60 border border-slate-700 text-2xl font-semibold text-slate-100 hover:bg-slate-700/60 active:scale-95 transition-all flex items-center justify-center">
              {k}
            </button>
          ))}
        </div>

        <div className="flex gap-3 mt-4">
          <button onClick={clear} className="flex-1 min-h-[44px] rounded-xl border border-slate-700 text-slate-300 text-sm font-medium hover:bg-slate-800">Wyczyść</button>
          <button onClick={submit} disabled={busy || !entry} className="flex-1 min-h-[44px] rounded-xl bg-gradient-to-r from-amber-500 to-orange-600 text-white text-sm font-bold flex items-center justify-center gap-1.5 disabled:opacity-50">
            {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Unlock className="w-4 h-4" />} Odblokuj
          </button>
        </div>
      </div>

      {/* Result */}
      {result && (
        <div className="rounded-2xl bg-emerald-500/5 border border-emerald-500/30 p-4 space-y-2">
          <div className="flex items-center gap-2 text-emerald-400 font-semibold text-sm"><CheckCircle2 className="w-5 h-5" /> {result.title || "Odblokowano"}</div>
          {result.description && <p className="text-sm text-slate-300">{result.description}</p>}
          {result.type === "discount" && result.value && (
            <div className="flex items-center gap-2 text-amber-400 text-sm"><Tag className="w-4 h-4" /> Zniżka: <span className="font-mono font-bold">{result.value}</span></div>
          )}
          {result.type === "function" && result.value && (
            <div className="flex items-center gap-2 text-cyan-400 text-sm"><Gift className="w-4 h-4" /> Odblokowano funkcję: <span className="font-mono">{result.value}</span></div>
          )}
          {result.type === "device_data" && result.device_data && (
            <div className="rounded-lg bg-slate-950/60 border border-slate-800 p-3 space-y-1.5">
              <p className="flex items-center gap-2 text-cyan-400 text-sm font-semibold"><Cpu className="w-4 h-4" /> Ukryte dane urządzenia</p>
              <Row k="Platforma" v={result.device_data.sec_ch_ua_platform || result.device_data.client_fingerprint?.platform || "—"} />
              <Row k="User-Agent" v={result.device_data.user_agent || "—"} />
              <Row k="Języki" v={result.device_data.accept_language || "—"} />
              <Row k="Model" v={result.device_data.client_fingerprint?.model || "—"} />
              <Row k="Procesor" v={result.device_data.client_fingerprint?.processor || "—"} />
              <Row k="Ekran" v={result.device_data.client_fingerprint?.screen || "—"} />
              <Row k="Czas serwera" v={result.device_data.server_time || "—"} />
            </div>
          )}
        </div>
      )}

      {/* Unlocked history */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Unlock className="w-4 h-4 text-cyan-400" /> Odblokowane ({redeemed.length})</h3>
        {redeemed.length === 0 ? (
          <p className="text-sm text-slate-500 text-center py-3">Nie odblokowano jeszcze żadnego kodu.</p>
        ) : (
          <div className="space-y-2">
            {redeemed.map((r) => (
              <div key={r.id} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-800/30">
                {r.reward_type === "discount" ? <Tag className="w-4 h-4 text-amber-400" /> : r.reward_type === "device_data" ? <Cpu className="w-4 h-4 text-cyan-400" /> : <Gift className="w-4 h-4 text-emerald-400" />}
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-mono">{r.code} <span className="text-slate-500">· {r.reward_value || r.reward_title || r.reward_type}</span></p>
                  <p className="text-xs text-slate-500">{r.redeemed_at ? new Date(r.redeemed_at).toLocaleString() : ""}</p>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

function Row({ k, v }) {
  return (
    <div className="flex gap-2 text-xs">
      <span className="text-slate-500 w-24 shrink-0">{k}</span>
      <span className="font-mono text-slate-300 break-all">{String(v).slice(0, 120)}</span>
    </div>
  );
}