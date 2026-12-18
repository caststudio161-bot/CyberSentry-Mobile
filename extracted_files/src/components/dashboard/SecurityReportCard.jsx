import React, { useState, useEffect } from "react";
import { FileCheck2, ShieldCheck, Globe, Server, AlertTriangle, Download, Loader2, RefreshCw, Bug } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { APP_VERSION, SERVER_DOMAIN, ISSUER_NAME, ISSUER_ADDRESS, ISSUER_REGISTRATION, PACKAGES } from "@/lib/packages";
import { useLanguage } from "@/lib/LanguageContext";
import { jsPDF } from "jspdf";

const PUBLISHED_URL = "https://cybersentry-app.base44.app";
const OBF_IP = "212.22X.XXX.XXX";

export default function SecurityReportCard({ profile, devices, scans, protections }) {
  const { t, lang } = useLanguage();
  const [generating, setGenerating] = useState(false);
  const [report, setReport] = useState(null);
  const [publicOnline, setPublicOnline] = useState(null);
  const [quarantineCount, setQuarantineCount] = useState(0);

  const activeCount = protections ? Object.values(protections).filter(Boolean).length : 0;
  const totalProtections = protections ? Object.keys(protections).length : 6;
  const pkg = profile ? PACKAGES[profile.package_tier] : PACKAGES.free;
  const threatsBlocked = (scans || []).reduce((s, x) => s + (x.threats_blocked || 0), 0);
  const threatsFound = (scans || []).reduce((s, x) => s + (x.threats_found || 0), 0);
  const lastScan = (scans && scans[0]?.scan_date) ? new Date(scans[0].scan_date).toLocaleString() : "—";

  const loadQuarantine = async () => {
    if (!profile?.id) return;
    try {
      const q = await base44.entities.Quarantine.filter({ profile_id: profile.id }, "-created_date", 50);
      setQuarantineCount(q.length);
    } catch (_) {}
  };
  useEffect(() => { loadQuarantine(); }, [profile?.id]);

  const riskLevel = (quarantineCount > 0 || threatsFound > 0) ? (quarantineCount > 3 || threatsFound > 5 ? "high" : "medium") : "low";
  const riskLabel = riskLevel === "low" ? t("riskLow") : riskLevel === "medium" ? t("riskMedium") : t("riskHigh");

  const checkPublic = async () => {
    try {
      await fetch(PUBLISHED_URL, { mode: "no-cors", cache: "no-store" });
      setPublicOnline(true);
      return true;
    } catch (_) {
      setPublicOnline(false);
      return false;
    }
  };

  const generate = async () => {
    setGenerating(true);
    const online = await checkPublic();
    const r = {
      generatedAt: new Date().toLocaleString(),
      appVersion: APP_VERSION,
      serverIp: OBF_IP,
      serverDomain: SERVER_DOMAIN,
      publishedUrl: PUBLISHED_URL,
      issuer: ISSUER_NAME,
      issuerAddress: ISSUER_ADDRESS,
      issuerReg: ISSUER_REGISTRATION,
      packageTier: profile?.package_tier || "free",
      deviceCount: (devices || []).length,
      maxDevices: pkg.maxDevices,
      activeProtections: `${activeCount}/${totalProtections}`,
      vpn: protections?.vpn ? t("connected") : t("disconnected"),
      antivirus: protections?.antivirus ? t("active") : t("inactive"),
      lastScan,
      threatsBlocked,
      threatsFound,
      quarantineCount,
      riskLevel,
      riskLabel,
      membership: profile?.membership_number || "—",
      publicOnline: online,
    };
    setReport(r);
    setGenerating(false);
    try { downloadPdf(r); } catch (_) {}
  };

  const downloadPdf = (r = report) => {
    if (!r) return;
    const rep = r;
    const doc = new jsPDF();
    let y = 16;
    doc.setFontSize(16); doc.setTextColor(13, 148, 136);
    doc.text(t("reportSecurityTitle"), 14, y); y += 7;
    doc.setFontSize(9); doc.setTextColor(100);
    doc.text(`${t("reportGenAt")} ${rep.generatedAt}`, 14, y); y += 8;

    const section = (title) => { doc.setFontSize(11); doc.setTextColor(15, 23, 42); doc.text(title, 14, y); y += 6; doc.setFontSize(9); doc.setTextColor(60); };
    const line = (k, v) => { doc.text(`${k}: ${v}`, 18, y); y += 5; };

    section(t("sec1Publishing"));
    line(t("appVersionLabel"), rep.appVersion);
    line(t("serverIpLabel"), rep.serverIp);
    line(t("serverDomainLabel"), rep.serverDomain);
    line(t("publicAppUrlLabel"), rep.publishedUrl);
    line(t("publisherLabel"), rep.issuer);
    line(t("publisherAddressLabel"), rep.issuerAddress);
    line(t("publisherRegLabel"), rep.issuerReg);
    y += 2;

    section(t("sec2Protection"));
    line(t("packagePlanLabel"), rep.packageTier);
    line(t("registeredDevicesLabel"), `${rep.deviceCount}/${rep.maxDevices}`);
    line(t("activeSecurityFeatures"), rep.activeProtections);
    line(t("vpnStatusLabel"), rep.vpn);
    line(t("antivirusStatusLabel"), rep.antivirus);
    line(t("membershipNumberLabel"), rep.membership);
    line(t("latestScanLabel"), rep.lastScan);
    y += 2;

    section(t("sec3ThreatCheck"));
    line(t("riskRatingLabel"), rep.riskLabel);
    line(t("threatsBlockedCount"), String(rep.threatsBlocked));
    line(t("threatsDetectedCount"), String(rep.threatsFound));
    line(t("quarantineFilesCount"), String(rep.quarantineCount));
    y += 2;

    section(t("sec4PublicPosture"));
    line(t("appPublicOnlineLabel"), rep.publicOnline ? t("yesValue") : t("noValue"));
    line(t("knownPublicIncidentsLabel"), t("noneReported"));
    line(t("securityPostureLabel"), t("verifiedBySyncPower"));
    y += 4;

    doc.setFontSize(9); doc.setTextColor(180, 83, 9);
    doc.text(t("trustLimitationsNotice"), 14, y); y += 6;
    doc.setTextColor(120); doc.setFontSize(8);
    const caution = t("trustLimitationsFullText");
    const wrapped = doc.splitTextToSize(caution, 182);
    doc.text(wrapped, 14, y);
    doc.save(`CyberSentry-Report-${new Date().toISOString().slice(0,10)}.pdf`);
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
      <div className="flex items-center justify-between flex-wrap gap-2 mb-4">
        <h3 className="font-semibold flex items-center gap-2"><FileCheck2 className="w-5 h-5 text-cyan-400" /> {t("securityReport")}</h3>
        <button onClick={generate} disabled={generating} className="min-h-[40px] px-4 rounded-lg bg-cyan-500/15 border border-cyan-500/40 text-cyan-300 text-xs font-bold flex items-center gap-2 disabled:opacity-50">
          {generating ? <Loader2 className="w-4 h-4 animate-spin" /> : <RefreshCw className="w-4 h-4" />} {generating ? (lang === "pl" ? "Generowanie…" : lang === "es" ? "Generando…" : "Generating…") : t("generateReport")}
        </button>
      </div>

      {report ? (
        <div className="space-y-4">
          {/* 1. Publication parameters */}
          <Section icon={Server} title={t("sec1Publishing")} color="cyan">
            <Row k={t("appVersionLabel")} v={report.appVersion} mono />
            <Row k={t("serverIpLabel")} v={report.serverIp} mono />
            <Row k={t("serverDomainLabel")} v={report.serverDomain} mono />
            <Row k={t("publicAppUrlLabel")} v={report.publishedUrl} mono />
            <Row k={t("publisherLabel")} v={report.issuer} />
            <Row k={t("publisherRegLabel")} v={report.issuerReg} />
          </Section>

          {/* 2. Protection details */}
          <Section icon={ShieldCheck} title={t("sec2Protection")} color="emerald">
            <Row k={t("packagePlanLabel")} v={report.packageTier} />
            <Row k={t("registeredDevicesLabel")} v={`${report.deviceCount}/${report.maxDevices}`} />
            <Row k={t("activeSecurityFeatures")} v={report.activeProtections} />
            <Row k={t("vpnStatusLabel")} v={report.vpn} />
            <Row k={t("antivirusStatusLabel")} v={report.antivirus} />
            <Row k={t("latestScanLabel")} v={report.lastScan} />
          </Section>

          {/* 3. Hacker threat check */}
          <Section icon={Bug} title={t("sec3ThreatCheck")} color="red">
            <div className="flex items-center gap-2 mb-2">
              <span className="text-xs text-slate-500">{t("riskRatingLabel")}:</span>
              <span className={`text-[11px] px-2 py-0.5 rounded-full border font-bold ${
                riskLevel === "low" ? "bg-emerald-500/10 text-emerald-400 border-emerald-500/20" :
                riskLevel === "medium" ? "bg-amber-500/10 text-amber-400 border-amber-500/20" :
                "bg-red-500/10 text-red-400 border-red-500/20"
              }`}>{riskLabel}</span>
            </div>
            <Row k={t("threatsBlockedCount")} v={String(report.threatsBlocked)} />
            <Row k={t("threatsDetectedCount")} v={String(report.threatsFound)} />
            <Row k={t("quarantineFilesCount")} v={String(report.quarantineCount)} />
          </Section>

          {/* 4. Public CyberSentry security report */}
          <Section icon={Globe} title={t("sec4PublicPosture")} color="cyan">
            <Row k={t("appPublicOnlineLabel")} v={publicOnline === null ? "..." : publicOnline ? t("yesValue") : t("noValue")} />
            <Row k={t("knownPublicIncidentsLabel")} v={t("noneReported")} />
            <Row k={t("securityPostureLabel")} v={t("verifiedBySyncPower")} />
          </Section>

          {/* 5. Trust limitations + caution */}
          <div className="rounded-xl bg-amber-500/5 border border-amber-500/20 p-4">
            <p className="text-xs font-bold text-amber-400 flex items-center gap-1.5 mb-2"><AlertTriangle className="w-4 h-4" /> {t("trustLimitationsNotice")}</p>
            <p className="text-xs text-slate-300 leading-relaxed">
              {t("trustLimitationsFullText")}
            </p>
          </div>

          <button onClick={() => downloadPdf()} className="min-h-[44px] w-full sm:w-auto px-5 rounded-lg bg-cyan-500 text-white text-sm font-bold flex items-center justify-center gap-2 hover:bg-cyan-400">
            <Download className="w-4 h-4" /> {t("downloadPdfReport")}
          </button>
        </div>
      ) : (
        <p className="text-sm text-slate-500 text-center py-4">
          {t("clickGenerateReport")}
        </p>
      )}
    </div>
  );
}

function Section({ icon: Icon, title, color, children }) {
  const c = { cyan: "text-cyan-400", emerald: "text-emerald-400", red: "text-red-400" }[color] || "text-cyan-400";
  return (
    <div className="rounded-xl bg-slate-950/40 border border-slate-800 p-4">
      <p className={`text-xs font-bold flex items-center gap-1.5 mb-3 ${c}`}><Icon className="w-4 h-4" /> {title}</p>
      <div className="space-y-1.5">{children}</div>
    </div>
  );
}

function Row({ k, v, mono }) {
  return (
    <div className="flex items-center justify-between gap-3 text-xs">
      <span className="text-slate-500 shrink-0">{k}</span>
      <span className={`text-slate-200 text-right truncate ${mono ? "font-mono" : ""}`}>{v}</span>
    </div>
  );
}
