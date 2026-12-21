import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Cloud, Copy, CheckCircle2, AlertTriangle, ArrowLeftRight, ShieldCheck, KeyRound, UserCheck } from "lucide-react";
import {
  UNIFIED_ADMIN_EMAIL,
  buildWebSnapshot,
  computeAccountSyncCodeAsync,
  parseUnifiedSnapshot,
  compareAccountSnapshots,
  isUnifiedAdminEmail,
  loadUnifiedPayoutConfig,
} from "@/lib/unifiedBridge";

export default function UnifiedSyncCard({ profile, devicesCount = 0, compact = false }) {
  const [showCompare, setShowCompare] = useState(false);
  const [androidJson, setAndroidJson] = useState("");
  const [parseError, setParseError] = useState("");
  const [report, setReport] = useState(null);
  const [copied, setCopied] = useState(false);
  const [codeCopied, setCodeCopied] = useState(false);
  const [accountSyncCode, setAccountSyncCode] = useState("");

  const isAdmin = isUnifiedAdminEmail(profile?.email);
  const payout = isAdmin ? loadUnifiedPayoutConfig() : null;

  useEffect(() => {
    try {
      Object.keys(localStorage)
        .filter((k) => k.startsWith("cs_account_pwd_"))
        .forEach((k) => localStorage.removeItem(k));
    } catch (_) {}
  }, []);

  useEffect(() => {
    let active = true;
    computeAccountSyncCodeAsync(profile?.id || "", profile?.email || "")
      .then((code) => {
        if (active) setAccountSyncCode(code);
      })
      .catch(() => {});
    return () => {
      active = false;
    };
  }, [profile?.id, profile?.email]);

  const webSnapshot = buildWebSnapshot(profile, devicesCount, payout, accountSyncCode);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(JSON.stringify(webSnapshot, null, 2));
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch (_) {}
  };

  const handleCopyCode = async () => {
    if (!accountSyncCode) return;
    try {
      await navigator.clipboard.writeText(accountSyncCode);
      setCodeCopied(true);
      setTimeout(() => setCodeCopied(false), 2000);
    } catch (_) {}
  };

  const handleCompare = () => {
    try {
      const parsed = parseUnifiedSnapshot(androidJson);
      setReport(compareAccountSnapshots(webSnapshot, parsed));
      setParseError("");
    } catch (e) {
      setParseError(e.message || "Invalid JSON snapshot");
      setReport(null);
    }
  };

  return (
    <div className="rounded-2xl bg-slate-900/60 border border-cyan-500/30 p-5 space-y-4">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-cyan-500/15 border border-cyan-500/30 flex items-center justify-center">
            <Cloud className="w-5 h-5 text-cyan-400" />
          </div>
          <div>
            <h3 className="font-bold text-base text-slate-100">Unified Web ↔ Android Secure Bridge</h3>
            <p className="text-xs text-cyan-400 font-mono">
              UID: {webSnapshot.uid || "active"} · {webSnapshot.email || "user"} · {webSnapshot.planTier}
            </p>
          </div>
        </div>
        <span className="text-[11px] font-semibold px-2.5 py-1 rounded-full bg-emerald-500/15 text-emerald-300 border border-emerald-500/30 flex items-center gap-1">
          <UserCheck className="w-3.5 h-3.5" /> ISOLATED ACCOUNT
        </span>
      </div>

      <div className="rounded-xl bg-slate-950/80 border border-slate-800 p-3 text-xs text-slate-300 space-y-2">
        <div className="flex items-center justify-between text-cyan-400 font-semibold">
          <span>Individual Account Snapshot (No Cross-Account Data)</span>
          <span className="font-mono text-[10px] bg-cyan-950 px-2 py-0.5 rounded border border-cyan-800">
            {webSnapshot.schemaVersion}
          </span>
        </div>
        <p className="text-slate-400 text-[11px]">
          Each user account on <a href="https://cybersentry.ai.studio" className="text-cyan-400 underline" target="_blank" rel="noreferrer">cybersentry.ai.studio</a> exports only its own isolated UID snapshot. Admin payout data is strictly restricted to the verified admin account.
        </p>
        <div className="relative">
          <pre className="p-2.5 rounded-lg bg-slate-900 border border-slate-800 font-mono text-[11px] text-emerald-300 overflow-x-auto max-h-36">
            {JSON.stringify(webSnapshot, null, 2)}
          </pre>
        </div>
      </div>

      {/* Individual Per-Account Pairing Code & Sign-In Info */}
      <div className="rounded-xl bg-slate-950/80 border border-slate-800 p-3.5 space-y-2">
        <div className="flex items-center gap-2 text-xs font-bold text-cyan-300">
          <KeyRound className="w-4 h-4" /> Individual Account Pairing Code (Web ↔ Android)
        </div>
        <p className="text-[11px] text-slate-400">
          Use this unique SHA-256 verification code to confirm parity for <span className="text-slate-200">{webSnapshot.email || "your account"}</span> between <a href="https://cybersentry.ai.studio" className="text-cyan-400 underline" target="_blank" rel="noreferrer">cybersentry.ai.studio</a> and the Android app. Sign in on both platforms with your same verified Google / Firebase account — passwords are never stored in browser storage.
        </p>
        <div className="flex items-center gap-2 pt-1">
          <div className="flex-1 rounded-lg bg-slate-900 border border-emerald-500/40 px-3 py-2 text-xs font-mono font-bold text-emerald-300 tracking-wider">
            {accountSyncCode || "Generating..."}
          </div>
          <button
            type="button"
            onClick={handleCopyCode}
            disabled={!accountSyncCode}
            className="px-4 py-2 rounded-lg bg-emerald-500 text-slate-950 text-xs font-bold hover:bg-emerald-400 shrink-0 disabled:opacity-40"
          >
            {codeCopied ? "Copied" : "Copy Code"}
          </button>
        </div>
      </div>

      <div className="flex flex-wrap gap-2">
        <button
          onClick={handleCopy}
          className="px-3.5 py-2 rounded-lg bg-cyan-500 text-slate-950 text-xs font-bold hover:bg-cyan-400 flex items-center gap-1.5"
        >
          {copied ? <CheckCircle2 className="w-4 h-4" /> : <Copy className="w-4 h-4" />}
          {copied ? "Copied Individual JSON" : "Export Account JSON Code"}
        </button>
        {!compact && (
          <button
            onClick={() => setShowCompare((v) => !v)}
            className="px-3.5 py-2 rounded-lg border border-amber-500/40 text-amber-300 text-xs font-semibold hover:bg-amber-500/10 flex items-center gap-1.5"
          >
            <ArrowLeftRight className="w-4 h-4" /> Compare with Android Snapshot
          </button>
        )}
        <Link
          to="/pricing"
          className="px-3.5 py-2 rounded-lg border border-emerald-500/40 text-emerald-300 text-xs font-semibold hover:bg-emerald-500/10"
        >
          Unified Plans
        </Link>
        {isAdmin && (
          <Link
            to="/admin"
            className="px-3.5 py-2 rounded-lg border border-violet-500/40 text-violet-300 text-xs font-semibold hover:bg-violet-500/10 flex items-center gap-1.5"
          >
            <ShieldCheck className="w-4 h-4" /> Admin ({UNIFIED_ADMIN_EMAIL})
          </Link>
        )}
      </div>

      {!compact && showCompare && (
        <div className="space-y-3 pt-2 border-t border-slate-800">
          <p className="text-xs text-slate-400">
            Paste the JSON snapshot copied from Android to verify 100% account parity:
          </p>
          <textarea
            value={androidJson}
            onChange={(e) => {
              setAndroidJson(e.target.value);
              setParseError("");
            }}
            rows={4}
            placeholder='{ "platform": "ANDROID", "email": "..." }'
            className="w-full rounded-lg bg-slate-950 border border-slate-700 p-3 text-xs font-mono text-slate-200 focus:border-cyan-500 focus:outline-none"
          />
          {parseError && <p className="text-xs text-amber-400">{parseError}</p>}
          <button
            onClick={handleCompare}
            disabled={!androidJson.trim()}
            className="px-4 py-2 rounded-lg bg-emerald-500 text-slate-950 text-xs font-bold hover:bg-emerald-400 disabled:opacity-40"
          >
            Run Comparison
          </button>

          {report && (
            <div className="rounded-xl bg-slate-950 border border-slate-800 p-4 space-y-2">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2 text-xs font-bold">
                  {report.isFullySynced ? (
                    <CheckCircle2 className="w-4 h-4 text-emerald-400" />
                  ) : (
                    <AlertTriangle className="w-4 h-4 text-amber-400" />
                  )}
                  <span className={report.isFullySynced ? "text-emerald-300" : "text-amber-300"}>
                    {report.isFullySynced
                      ? `100% synced (${report.matchedCount}/${report.totalCount})`
                      : report.isSameAccount
                      ? `Same account verified (${report.matchedCount}/${report.totalCount} matched)`
                      : "Different accounts detected across Web & Android"}
                  </span>
                </div>
              </div>
              <div className="divide-y divide-slate-800/70">
                {report.rows.map((r, i) => (
                  <div key={i} className="py-2 flex items-center justify-between gap-2 text-xs">
                    <div className="min-w-0">
                      <p className="font-semibold text-cyan-400">{r.field}</p>
                      <p className="text-slate-400 truncate">
                        Web: {r.web} · Android: {r.android}
                      </p>
                    </div>
                    <span
                      className={`shrink-0 px-2 py-0.5 rounded-full text-[10px] font-bold ${
                        r.matched ? "bg-emerald-500/20 text-emerald-300" : "bg-amber-500/20 text-amber-300"
                      }`}
                    >
                      {r.matched ? "MATCH" : "DIFF"}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
