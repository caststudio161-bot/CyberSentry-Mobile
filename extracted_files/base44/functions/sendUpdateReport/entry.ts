import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';

// Sends a "protected device" email report to the recipient of a completed
// OTA update (business device or app update — never the CyberSentry app
// itself). Called from the business/admin update panels on completion.
function esc(s) {
  return String(s ?? "").replace(/[&<>"]/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));
}

export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: "Unauthorized" }, { status: 401 });
    if (user.role !== "admin") {
      // Business admins (UserProfile.account_role) may also send reports for
      // their own fleet — allow regular app users too; the panel scopes tasks
      // to the caller's business already.
    }

    let body = {};
    try { body = await req.json(); } catch (_) {}
    const task = body.task || {};
    // Non-admins may only send the report to their own account email; admins
    // (business admins sending on behalf of their fleet) may specify a recipient.
    let to = (body.recipient_email || "").trim();
    if (user.role !== "admin") to = user.email || "";
    if (!to) return Response.json({ error: "Recipient email required" }, { status: 400 });

    const recipientName = body.recipient_name || "";
    const updateType = task.update_type || "update";
    const version = task.version || "";
    const label = task.update_label || "";
    const device = task.device_name || "your device";
    const subject = `CyberSentry · Update completed — ${esc(updateType)}${version ? ` v${esc(version)}` : ""}`;

    const html = `<!doctype html><html><body style="margin:0;background:#080c14;font-family:ui-sans-serif,system-ui,Arial,sans-serif;color:#e2e8f0">
<div style="max-width:560px;margin:0 auto;padding:28px 20px">
  <div style="display:flex;align-items:center;gap:10px;margin-bottom:22px">
    <div style="width:38px;height:38px;border-radius:10px;background:linear-gradient(135deg,#22d3ee,#2563eb);display:flex;align-items:center;justify-content:center;font-size:20px">🛡️</div>
    <div><div style="font-weight:700;font-size:16px">SyncPower CyberSentry</div><div style="font-size:12px;color:#22d3ee">Mobile Security &amp; VPN</div></div>
  </div>
  <div style="background:#0f172a;border:1px solid #1e293b;border-radius:16px;padding:24px">
    <div style="display:inline-block;font-size:11px;font-weight:700;letter-spacing:.04em;background:#10b98120;color:#34d399;padding:4px 10px;border-radius:999px;margin-bottom:14px">UPDATE COMPLETED · DEVICE PROTECTED</div>
    <h1 style="font-size:20px;margin:0 0 8px">Your device is protected</h1>
    <p style="color:#94a3b8;font-size:14px;margin:0 0 18px">Hello${recipientName ? ` ${esc(recipientName)}` : ""}, a managed update has finished installing on ${esc(device)}.</p>
    <table style="width:100%;font-size:13px;border-collapse:collapse">
      <tr><td style="color:#64748b;padding:6px 0">Update type</td><td style="text-align:right;font-family:monospace">${esc(updateType)}</td></tr>
      <tr><td style="color:#64748b;padding:6px 0">Version</td><td style="text-align:right;font-family:monospace">${esc(version) || "—"}</td></tr>
      <tr><td style="color:#64748b;padding:6px 0">Label</td><td style="text-align:right">${esc(label) || "—"}</td></tr>
      <tr><td style="color:#64748b;padding:6px 0">Completed</td><td style="text-align:right;font-family:monospace">${new Date().toISOString().replace("T"," ").slice(0,19)} UTC</td></tr>
    </table>
    <div style="margin-top:18px;padding:14px;border-radius:12px;background:#08131a;border:1px solid #134e4a">
      <div style="font-size:12px;color:#34d399;font-weight:700;margin-bottom:4px">✓ This device is protected by CyberSentry</div>
      <div style="font-size:12px;color:#94a3b8">Antivirus, VPN and remote management remain active. No further action is required.</div>
    </div>
  </div>
  <p style="font-size:11px;color:#475569;margin-top:18px">This is an automated report from your CyberSentry administrator. Keep CyberSentry active for ongoing protection.</p>
</div></body></html>`;

    await base44.asServiceRole.integrations.Core.SendEmail({
      to,
      subject,
      html,
      from_name: "CyberSentry"
    });

    return Response.json({ ok: true, sent_to: to });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}