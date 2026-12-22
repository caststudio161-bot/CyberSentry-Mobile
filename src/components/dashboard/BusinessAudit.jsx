import React, { useState, useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { ShieldCheck, Download, Loader2, FileCheck2, Clock, CalendarClock, Mail, RefreshCw } from "lucide-react";
import { toast } from "@/components/ui/use-toast";
import { Select, SelectTrigger, SelectValue, SelectContent, SelectItem } from "@/components/ui/select";
import { generateAuditReportPdf, genReportNumber, genSealNumber, genSecurityCode } from "@/lib/auditReport";

// Business-only: monthly / scheduled security audit. Collects devices,
// antivirus scan history, network diagnostics and leaks/quarantine into a
// professional PDF report (with report number, security bar, QR code and gold
// seal), emails it and saves it to the profile for "Pobierz teraz".
export default function BusinessAudit({ profile, devices }) {
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [running, setRunning] = useState(false);
  const [step, setStep] = useState("");
  const [schedule, setSchedule] = useState(profile?.audit_schedule || "monthly");

  const load = async () => {
    if (!profile?.id) return;
    try {
      const r = await base44.entities.AuditReport.filter({ profile_id: profile.id }, "-generated_at", 20);
      setReports(r);
    } catch (_) {}
    setLoading(false);
  };
  useEffect(() => { load(); }, [profile?.id]);
  useEffect(() => { setSchedule(profile?.audit_schedule || "monthly"); }, [profile?.audit_schedule]);

  const saveSchedule = async () => {
    if (!profile?.id) return;
    try {
      await base44.entities.UserProfile.update(profile.id, { audit_schedule: schedule });
      toast({ title: "Harmonogram audytu zapisany", description: schedule === "monthly" ? "Co miesiąc" : `Dzień ${schedule}` });
    } catch (_) { toast({ title: "Błąd zapisu harmonogramu", variant: "destructive" }); }
  };

  const runAudit = async () => {
    if (!profile?.id || running) return;
    setRunning(true);
    setStep("Sprawdzanie urządzeń…");
    try {
      const [scans, diagnostics, quarantine] = await Promise.all([
        base44.entities.ScanLog.filter({ profile_id: profile.id }, "-scan_date", 50),
        base44.entities.NetworkDiagnostic.filter({ profile_id: profile.id }, "-created_date", 30),
        base44.entities.Quarantine.filter({ profile_id: profile.id }, "-created_date", 50),
      ]);

      setStep("Generowanie raportu PDF…");
      const reportNumber = genReportNumber();
      const sealNumber = genSealNumber();
      const securityCode = genSecurityCode();
      const qrPayload = `${window.location.origin}/?audit=${reportNumber}&seal=${sealNumber}`;
      // generateAuditReportPdf fetches the QR image, builds + downloads the PDF, returns blob
      const { filename, blob } = await generateAuditReportPdf({
        profile, devices, scans, diagnostics, quarantine,
        reportNumber, sealNumber, securityCode, qrDataUrl: await fetchQr(qrPayload),
      });

      setStep("Zapisywanie do profilu…");
      let file_url = "";
      try {
        const up = await base44.integrations.Core.UploadPublicFile({ file: new File([blob], filename, { type: "application/pdf" }) });
        file_url = up.file_url;
      } catch (_) {}

      const threatsFound = scans.reduce((a, s) => a + (s.threats_found || 0), 0);
      const threatsBlocked = scans.reduce((a, s) => a + (s.threats_blocked || 0), 0);
      const leaksFound = quarantine.filter((q) => q.item_type === "threat").length;

      const rec = await base44.entities.AuditReport.create({
        profile_id: profile.id,
        business_id: profile.business_id || profile.company_name || "",
        report_number: reportNumber,
        seal_number: sealNumber,
        security_code: securityCode,
        qr_payload: qrPayload,
        generated_at: new Date().toISOString(),
        file_url,
        file_name: filename,
        status: "completed",
        device_count: devices.length,
        threats_found: threatsFound,
        threats_blocked: threatsBlocked,
        leaks_found: leaksFound,
        scan_count: scans.length,
        summary: `Urządzenia: ${devices.length} · skany: ${scans.length} · zagrożenia: ${threatsFound} · wycieki: ${leaksFound}`,
      });

      setStep("Wysyłanie e-mailem…");
      const to = profile.reports_email || profile.email;
      if (to) {
        try {
          await base44.integrations.Core.SendEmail({
            to,
            subject: `CyberSentry Audit Raport ${reportNumber}`,
            body: `Raport audytu bezpieczeństwa firmy ${profile.company_name || ""}\n\nNr raportu: ${reportNumber}\nPieczęć: ${sealNumber}\nKod zabezpieczający: ${securityCode}\nWygenerowano: ${new Date().toLocaleString()}\n\nZałączony dokument PDF jest oryginalny — zweryfikuj kod QR na innym urządzeniu.`,
            attachments: file_url ? [{ filename, file_url }] : [],
          });
        } catch (_) {}
      }

      await base44.entities.UserProfile.update(profile.id, { audit_last_at: new Date().toISOString() });
      toast({ title: "Audyt zakończony", description: reportNumber });
      load();
    } catch (e) {
      toast({ title: "Audyt nie powiódł się", description: e?.message || "", variant: "destructive" });
    }
    setRunning(false);
    setStep("");
  };

  const downloadNow = (r) => {
    const ALLOWED_HOSTS = []; // ACTION REQUIRED: Add your allowed hosts before merging
    function isSafeExternalUrl(url, allowedHosts) {
      if (!url) return false;
      try {
        var parsed = new URL(String(url).replace(/[\t\n\r]/g, ''));
        if (parsed.protocol !== 'http:' && parsed.protocol !== 'https:') return false;
        return allowedHosts.some(function (h) {
          return parsed.hostname === h || parsed.hostname.endsWith('.' + h);
        });
      } catch (e) { return false; }
    }
    if (r.file_url && isSafeExternalUrl(r.file_url, ALLOWED_HOSTS)) window.open(r.file_url, "_blank");
    else toast({ title: "Plik niedostępny", variant: "destructive" });
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-violet-500/20 p-5">
      <div className="flex items-center gap-2 mb-3">
        <ShieldCheck className="w-5 h-5 text-violet-400" />
        <h3 className="font-semibold text-sm">Audyt bezpieczeństwa (Business)</h3>
      </div>

      {/* Audit-in-progress notice */}
      {running && (
        <div className="rounded-xl bg-amber-500/10 border border-amber-500/30 p-3 mb-4">
          <div className="flex items-center gap-2 text-amber-400 text-sm font-bold"><Loader2 className="w-4 h-4 animate-spin" /> Trwa proces audytu — {step}</div>
          <p className="text-xs text-slate-300 mt-1.5">Nie korzystaj z urządzeń do momentu zakończenia sprawdzenia. Upewnij się, że wszystkie urządzenia mają aplikację, aktualizacje zainstalowane, są podpięte do sieci/internetu i naładowane. Audyt trwa do 2 h — nadal możesz korzystać z telefonu w koniecznych sprawach.</p>
        </div>
      )}

      {/* Schedule */}
      <div className="flex flex-col sm:flex-row gap-2 mb-4">
        <div className="flex-1">
          <label className="text-xs text-slate-500 flex items-center gap-1.5 mb-1"><CalendarClock className="w-3.5 h-3.5" /> Harmonogram audytu</label>
          <Select value={schedule} onValueChange={(v) => setSchedule(v)}>
            <SelectTrigger className="w-full h-11 bg-slate-950 border-slate-700 text-sm text-slate-200 rounded-lg focus:ring-cyan-500"><SelectValue /></SelectTrigger>
            <SelectContent className="bg-slate-950 border-slate-700 text-slate-200 max-h-[60vh]">
              <SelectItem value="monthly">Co miesiąc (1. dzień)</SelectItem>
              {[1, 5, 10, 15, 20, 25, 28].map((d) => <SelectItem key={d} value={String(d)}>Dzień {d} miesiąca</SelectItem>)}
            </SelectContent>
          </Select>
        </div>
        <button onClick={saveSchedule} className="min-h-[44px] px-3 rounded-lg border border-slate-700 text-slate-300 text-sm flex items-center gap-1.5 self-end"><RefreshCw className="w-3.5 h-3.5" /> Zapisz harmonogram</button>
      </div>

      <div className="flex flex-col sm:flex-row gap-2">
        <button onClick={runAudit} disabled={running} className="flex-1 min-h-[48px] rounded-xl bg-gradient-to-r from-violet-500 to-blue-600 text-white text-sm font-bold flex items-center justify-center gap-2 disabled:opacity-60">
          {running ? <Loader2 className="w-4 h-4 animate-spin" /> : <ShieldCheck className="w-4 h-4" />} {running ? "Audyt w toku…" : "Rozpocznij audyt teraz"}
        </button>
      </div>

      {profile?.audit_last_at && (
        <p className="text-[11px] text-slate-500 mt-2 flex items-center gap-1.5"><Clock className="w-3.5 h-3.5" /> Ostatni audyt: {new Date(profile.audit_last_at).toLocaleString()}</p>
      )}

      {/* Reports history */}
      <div className="mt-4 pt-4 border-t border-slate-800">
        <h4 className="text-xs text-slate-400 mb-2 flex items-center gap-1.5"><FileCheck2 className="w-3.5 h-3.5" /> Raporty audytu ({reports.length})</h4>
        {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : reports.length === 0 ? (
          <p className="text-sm text-slate-500">Brak raportów. Uruchom pierwszy audyt.</p>
        ) : (
          <div className="space-y-2">
            {reports.map((r) => (
              <div key={r.id} className="flex items-center gap-3 p-3 rounded-lg bg-slate-950 border border-slate-800">
                <FileCheck2 className="w-4 h-4 text-violet-400 shrink-0" />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-mono text-slate-200 truncate">{r.report_number}</p>
                  <p className="text-[11px] text-slate-500 truncate">{new Date(r.generated_at).toLocaleString()} · {r.summary || ""}</p>
                </div>
                <button onClick={() => downloadNow(r)} className="min-h-[40px] px-3 rounded-lg bg-violet-500/10 border border-violet-500/30 text-violet-400 text-xs font-bold flex items-center gap-1.5"><Download className="w-3.5 h-3.5" /> Pobierz teraz</button>
              </div>
            ))}
          </div>
        )}
        <p className="text-[11px] text-slate-500 mt-2 flex items-center gap-1.5"><Mail className="w-3.5 h-3.5" /> Każdy raport jest wysyłany e-mailem i zapisywany w profilu do pobrania.</p>
      </div>
    </div>
  );
}

async function fetchQr(payload) {
  try {
    const url = `https://api.qrserver.com/v1/create-qr-code/?size=240x240&margin=0&data=${encodeURIComponent(payload)}`;
    const resp = await fetch(url);
    if (!resp.ok) return null;
    const blob = await resp.blob();
    return await new Promise((resolve, reject) => {
      const fr = new FileReader();
      fr.onload = () => resolve(fr.result);
      fr.onerror = reject;
      fr.readAsDataURL(blob);
    });
  } catch (_) { return null; }
}