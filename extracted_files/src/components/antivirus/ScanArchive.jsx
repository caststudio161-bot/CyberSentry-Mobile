import React, { useState, useEffect } from "react";
import { Archive, Download, Info, Loader2, Clock } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { useLanguage } from "@/lib/LanguageContext";
import { toast } from "@/components/ui/use-toast";
import { generateSecurityReportPdf } from "@/lib/securityReport";
import { detectDeviceInfo } from "@/lib/deviceInfo";

const RETENTION_DAYS = 60;
const KEEP_ON_SCREEN = 15;

export default function ScanArchive({ profile, deviceInfo, onArchived }) {
  const { t } = useLanguage();
  const [meta, setMeta] = useState(null);
  const [busy, setBusy] = useState(false);
  const [olderCount, setOlderCount] = useState(0);

  const load = async () => {
    try {
      const me = await base44.auth.me();
      if (me?.scan_archive_expires_at) {
        setMeta({ generated_at: me.scan_archive_generated_at, expires_at: me.scan_archive_expires_at });
      } else setMeta(null);
      if (profile?.id) {
        const all = await base44.entities.ScanLog.filter({ profile_id: profile.id }, "-scan_date", 500);
        setOlderCount(Math.max(0, all.length - KEEP_ON_SCREEN));
      }
    } catch (e) {}
  };
  useEffect(() => { load(); }, [profile]);

  const generate = async () => {
    if (!profile?.id) return;
    setBusy(true);
    try {
      const all = await base44.entities.ScanLog.filter({ profile_id: profile.id }, "-scan_date", 500);
      const older = all.slice(KEEP_ON_SCREEN);
      const scans = older.length ? older : all;
      const q = await base44.entities.Quarantine.filter({ profile_id: profile.id }, "-created_date", 50);
      generateSecurityReportPdf({ profile, scans, quarantine: q, deviceInfo: deviceInfo || detectDeviceInfo() });
      const now = new Date();
      const expires = new Date(now.getTime() + RETENTION_DAYS * 86400000);
      await base44.auth.updateMe({
        scan_archive_generated_at: now.toISOString(),
        scan_archive_expires_at: expires.toISOString(),
      });
      setMeta({ generated_at: now.toISOString(), expires_at: expires.toISOString() });
      toast({ title: t("avReportReady"), description: `${scans.length} · 60 ${RETENTION_DAYS ? "dni" : ""}` });
      if (onArchived) onArchived();
      load();
    } catch (e) { toast({ title: "Archive failed", variant: "destructive" }); }
    setBusy(false);
  };

  const expired = meta && new Date(meta.expires_at) < new Date();

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-cyan-500/20 p-5">
      <h3 className="font-semibold mb-2 flex items-center gap-2 text-sm"><Archive className="w-5 h-5 text-cyan-400" /> {t("avArchive")}</h3>
      <p className="text-xs text-slate-500 flex items-start gap-1.5 mb-3"><Info className="w-3.5 h-3.5 mt-0.5 shrink-0" /> {t("avArchiveDesc")}</p>

      <div className="flex flex-wrap items-center gap-2 mb-3">
        {olderCount > 0 && <span className="text-xs px-2.5 py-1 rounded-full bg-amber-500/10 text-amber-400 border border-amber-500/20">{olderCount} {t("avArchiveOlder")}</span>}
        {meta && !expired && (
          <span className="text-xs px-2.5 py-1 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 flex items-center gap-1.5"><Clock className="w-3.5 h-3.5" /> {t("avArchiveRetainedUntil")} {new Date(meta.expires_at).toLocaleDateString()}</span>
        )}
        {meta && expired && <span className="text-xs px-2.5 py-1 rounded-full bg-red-500/10 text-red-400 border border-red-500/20">{t("avArchiveExpired")}</span>}
      </div>

      <button onClick={generate} disabled={busy} className="min-h-[44px] w-full px-4 rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-60">
        {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <Download className="w-4 h-4" />} {t("avArchiveGenerate")}
      </button>
    </div>
  );
}