import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';
import { secrets } from "base44:runtime";

// Daily security/activity digest. Aggregates the last 24h of scans, SOS alerts,
// protected unlocks, alarm events and new accounts, then emails a summary to
// the admin and records an AdminAction entry. Triggered by the DailyReportDigest
// scheduled workflow (no end-user token), so it runs as the service role and
// hardcodes the recipient to the admin email — it cannot be used to mail anyone else.
// Hardcoded admin recipient — the digest cannot be redirected by a caller.
const ADMIN_EMAIL = "skolawa8@gmail.com";

export default async function(req: Request): Promise<Response> {
  try {
    const base44 = createClientFromRequest(req);

    // Authorize: internal scheduled-workflow token, or an authenticated admin.
    // Anonymous callers must never reach the asServiceRole mass-read / mass-email
    // path (it would leak aggregate user-activity metrics and enable admin-email spam).
    let body: any = {};
    try { body = await req.json(); } catch (_) {}
    const internalToken = secrets.get("WORKFLOW_INTERNAL_TOKEN");
    const isWorkflow = !!(body._token && internalToken && body._token === internalToken);
    let user = null;
    try { user = await base44.auth.me(); } catch (_) {}
    if (!isWorkflow && !user) return Response.json({ error: "Unauthorized" }, { status: 401 });
    if (!isWorkflow && user.role !== "admin") return Response.json({ error: "Forbidden" }, { status: 403 });

    const since = new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString();

    const [scans, sos, unlocks, alarms, profiles] = await Promise.all([
      base44.asServiceRole.entities.ScanLog.filter({ scan_date: { $gte: since } }, "-scan_date", 500),
      base44.asServiceRole.entities.SosAlert.filter({ triggered_at: { $gte: since } }, "-triggered_at", 200),
      base44.asServiceRole.entities.UnlockLog.filter({ unlocked_at: { $gte: since } }, "-unlocked_at", 200),
      base44.asServiceRole.entities.AlarmEvent.filter({ triggered_at: { $gte: since } }, "-triggered_at", 200),
      base44.asServiceRole.entities.UserProfile.filter({ created_date: { $gte: since } }, "-created_date", 200),
    ]);

    const threatScans = (scans || []).filter((s) => (s.threats_found || 0) > 0);
    const protectedUnlocks = (unlocks || []).filter((u) => u.protected_lock_active);
    const activeSos = (sos || []).filter((s) => s.status === "active");
    const photoLines = (sos || []).filter((s) => s.photo_url).map((s) => s.photo_url);

    const summary =
      `CyberSentry — dzienny raport aktywności (${new Date().toLocaleString()})\n\n` +
      `Skany (24h): ${scans?.length || 0}\n` +
      `Skany z zagrożeniami: ${threatScans.length}\n` +
      `Wykryte zagrożenia: ${(scans || []).reduce((a, s) => a + (s.threats_found || 0), 0)}\n` +
      `Zablokowane zagrożenia: ${(scans || []).reduce((a, s) => a + (s.threats_blocked || 0), 0)}\n\n` +
      `Alerty SOS: ${sos?.length || 0} (aktywne: ${activeSos.length})\n` +
      `Odblokowania chronioną blokadą: ${protectedUnlocks.length}\n` +
      `Zdarzenia alarmowe: ${alarms?.length || 0}\n` +
      `Nowe konta: ${profiles?.length || 0}\n\n` +
      (photoLines.length ? `Zdjęcia z SOS (${photoLines.length}):\n${photoLines.slice(0, 10).join("\n")}\n\n` : "") +
      `— raport wygenerowany automatycznie przez workflow DailyReportDigest.`;

    let emailOk = false;
    try {
      await base44.asServiceRole.integrations.Core.SendEmail({ to: ADMIN_EMAIL, subject: "CyberSentry · Dzienny raport aktywności", body: summary });
      emailOk = true;
    } catch (e) {}

    try {
      await base44.asServiceRole.entities.AdminAction.create({
        admin_email: ADMIN_EMAIL,
        action_type: "daily_digest",
        target_profile_id: "",
        details: `Dzienny digest — skany: ${scans?.length || 0}, SOS: ${sos?.length || 0}, odblokowania: ${unlocks?.length || 0}, alarmy: ${alarms?.length || 0}, nowe konta: ${profiles?.length || 0}. Email: ${emailOk ? "wysłany" : "nieudany"}.`,
        action_date: new Date().toISOString(),
      });
    } catch (_) {}

    return Response.json({
      ok: true,
      scans: scans?.length || 0,
      sos: sos?.length || 0,
      unlocks: unlocks?.length || 0,
      alarms: alarms?.length || 0,
      new_accounts: profiles?.length || 0,
      email_sent: emailOk,
    });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}