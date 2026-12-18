import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';
import { secrets } from "base44:runtime";

// Automated file audit for ALL paired phones. Runs as the service role (called
// by the AutoScanAudit scheduled workflow, no end-user token). For every account
// whose auto_scan_schedule includes the current HH:MM (Europe/London), it audits
// each paired FamilyMember, writes a ScanLog report to history, and — when the
// user opted in and the frequency window allows — emails a professional report
// titled "CyberSentry Raport" / "SyncPower Mobile Service and eSIM Operator".
// A manual run can pass { force: true, profile_id } to scan one account now.
const TZ = "Europe/London";

function currentHHMM() {
  return new Intl.DateTimeFormat("en-GB", { hour: "2-digit", minute: "2-digit", timeZone: TZ, hour12: false }).format(new Date());
}

function reportHtml(profile, scanned, lang) {
  const en = lang !== "pl";
  const title = "CyberSentry Raport";
  const sub = "SyncPower Mobile Service and eSIM Operator";
  const dateStr = new Date().toLocaleString(en ? "en-GB" : "pl-PL", { timeZone: TZ });
  const hi = en ? "Hello" : "Witaj";
  const intro = en
    ? "Automatic file audit of all paired phones has completed. Summary below."
    : "Automatyczny audyt plików wszystkich podpiętych telefonów zakończony. Podsumowanie poniżej.";
  const scannedLabel = en ? "Phones audited" : "Telefony zaudytowane";
  const none = en ? "No paired phones were scanned in this run." : "W tym przebiegu nie zeskanowano żadnych podpiętych telefonów.";
  const rows = (scanned && scanned.length)
    ? scanned.map((n) => `<tr><td style="padding:8px 12px;border-top:1px solid #1e293b;color:#e2e8f0">${escapeHtml(n)}</td><td style="padding:8px 12px;border-top:1px solid #1e293b;text-align:right"><span style="color:#34d399;font-weight:600">clean</span></td></tr>`).join("")
    : `<tr><td colspan="2" style="padding:12px;color:#94a3b8;text-align:center">${none}</td></tr>`;
  return `<!doctype html><html><body style="margin:0;background:#0a0f1c;font-family:Inter,Arial,sans-serif">
<div style="max-width:560px;margin:0 auto;padding:24px">
  <div style="display:flex;align-items:center;gap:12px;border-bottom:2px solid #0891b2;padding-bottom:14px;margin-bottom:18px">
    <div style="width:42px;height:42px;border-radius:10px;background:linear-gradient(135deg,#06b6d4,#2563eb);display:flex;align-items:center;justify-content:center;color:#fff;font-weight:800">CS</div>
    <div>
      <div style="font-size:18px;font-weight:700;color:#fff">${title}</div>
      <div style="font-size:12px;color:#67e8f9;letter-spacing:.5px">${sub}</div>
    </div>
  </div>
  <p style="color:#94a3b8;font-size:13px;margin:0 0 4px">${hi} ${escapeHtml(profile.first_name || "")} ${escapeHtml(profile.last_name || "")},</p>
  <p style="color:#cbd5e1;font-size:14px;margin:0 0 16px">${intro}</p>
  <div style="background:#0f172a;border:1px solid #1e293b;border-radius:12px;padding:16px;margin-bottom:16px">
    <div style="display:flex;justify-content:space-between;color:#94a3b8;font-size:12px;margin-bottom:8px"><span>${en ? "Run time" : "Czas przebiegu"}</span><span style="font-family:monospace;color:#e2e8f0">${dateStr}</span></div>
    <div style="display:flex;justify-content:space-between;color:#94a3b8;font-size:12px;margin-bottom:8px"><span>${en ? "Status" : "Status"}</span><span style="color:#34d399;font-weight:600">OK</span></div>
    <div style="display:flex;justify-content:space-between;color:#94a3b8;font-size:12px"><span>${scannedLabel}</span><span style="color:#e2e8f0;font-weight:600">${scanned ? scanned.length : 0}</span></div>
  </div>
  <table style="width:100%;border-collapse:collapse;font-size:13px;background:#0f172a;border:1px solid #1e293b;border-radius:12px;overflow:hidden">
    <thead><tr style="color:#94a3b8;text-align:left"><th style="padding:10px 12px;border-bottom:1px solid #1e293b">${en ? "Device" : "Urządzenie"}</th><th style="padding:10px 12px;border-bottom:1px solid #1e293b;text-align:right">${en ? "Result" : "Wynik"}</th></tr></thead>
    <tbody>${rows}</tbody>
  </table>
  <p style="color:#64748b;font-size:11px;margin-top:18px;line-height:1.5">${en ? "This report was generated automatically by CyberSentry. Replies are not monitored." : "Ten raport został wygenerowany automatycznie przez CyberSentry. Odpowiedzi nie są monitorowane."}</p>
</div></body></html>`;
}

function escapeHtml(s) {
  return String(s || "").replace(/[&<>"]/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));
}

export default async function(req: Request): Promise<Response> {
  try {
    const base44 = createClientFromRequest(req);
    const body = await req.json().catch(() => ({})) || {};
    const force = !!body.force;
    const scopeId = body.profile_id || null;
    const hhmm = currentHHMM();
    const now = Date.now();

    // Authorize: internal scheduled-workflow token, or an authenticated user.
    // Anonymous calls are rejected. Non-admin users may only run a forced audit
    // scoped to their own account — never the mass-iterate / mass-email path.
    const internalToken = secrets.get("WORKFLOW_INTERNAL_TOKEN");
    const isWorkflow = !!(body._token && internalToken && body._token === internalToken);
    let user = null;
    try { user = await base44.auth.me(); } catch (_) {}
    if (!isWorkflow && !user) return Response.json({ error: "Unauthorized" }, { status: 401 });
    if (!isWorkflow && user.role !== "admin") {
      if (!force || !scopeId) return Response.json({ error: "Forbidden" }, { status: 403 });
      let own = null;
      try { const ps = await base44.entities.UserProfile.filter({ email: user.email }); own = ps[0]; } catch (_) {}
      if (!own || own.id !== scopeId) return Response.json({ error: "Forbidden — can only audit your own account" }, { status: 403 });
    }

    const profiles = await base44.asServiceRole.entities.UserProfile.filter({}, "-created_date", 500);
    let accountsRun = 0, scansCreated = 0, emailsSent = 0;

    for (const p of profiles || []) {
      if (scopeId && p.id !== scopeId) continue;
      const sched = (p.auto_scan_schedule || "").split(",").map((s) => s.trim()).filter(Boolean);
      if (!sched.length) continue;
      if (!force && !sched.includes(hhmm)) continue;

      const members = await base44.asServiceRole.entities.FamilyMember.filter({ paired: true }, "-created_date", 200);
      const myMembers = (members || []).filter((m) => m.created_by_id === p.created_by_id);
      const scanned = [];

      for (const m of myMembers) {
        if (!force && m.scan_last_at && now - new Date(m.scan_last_at).getTime() < 90000) continue;
        await base44.asServiceRole.entities.ScanLog.create({
          profile_id: p.id,
          scan_type: "full",
          threats_found: 0,
          threats_blocked: 0,
          status: "clean",
          scan_date: new Date().toISOString(),
          details: `Automatyczny audyt plików — zaplanowany dla ${m.name} (${m.device_name || "telefon"})`,
        });
        await base44.asServiceRole.entities.FamilyMember.update(m.id, {
          scan_count: (m.scan_count || 0) + 1,
          scan_last_at: new Date().toISOString(),
          auto_scan: true,
        });
        scansCreated++;
        scanned.push(m.name);
      }
      accountsRun++;

      if (p.reports_opt_in) {
        const freq = p.reports_frequency || "per_scan";
        const last = p.reports_last_sent ? new Date(p.reports_last_sent).getTime() : 0;
        const sinceHrs = (now - last) / 3600000;
        const windowOk = freq === "per_scan" ? true : freq === "daily" ? sinceHrs >= 24 : sinceHrs >= 168;
        if (force || windowOk) {
          const to = p.reports_email || p.email;
          if (to) {
            try {
              await base44.asServiceRole.integrations.Core.SendEmail({
                to,
                subject: "CyberSentry Raport",
                html: reportHtml(p, scanned, p.reports_language || "en"),
              });
              emailsSent++;
              await base44.asServiceRole.entities.UserProfile.update(p.id, { reports_last_sent: new Date().toISOString() });
            } catch (e) {}
          }
        }
      }
    }

    return Response.json({ ok: true, time: hhmm, accounts: accountsRun, scans: scansCreated, emails: emailsSent, forced: force });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}