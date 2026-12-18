import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';

// 24/7 live scan alert — emails the admin(s) when the scheduled cloud scan
// finds threats. Called by the CloudLiveScan workflow after scanCloudFiles.
// Admin only. Body: the scan result payload (threats_found, high_severity,
// medium_severity, low_severity, scanned_at, threats JSON, etc.).

export default async function (req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });
    if (user.role !== 'admin') return Response.json({ error: 'Forbidden — admin only' }, { status: 403 });

    const body = await req.json().catch(() => ({}));
    const threatsFound = Number(body.threats_found || 0);
    if (threatsFound === 0) return Response.json({ sent: false, reason: 'no threats' });

    let threats = [];
    try { threats = JSON.parse(body.threats || '[]'); } catch (_) {}

    // Admin recipients — app users with the admin role.
    let recipients = [];
    try {
      const users = await base44.asServiceRole.entities.User.list();
      recipients = (users || []).filter((u) => u.role === 'admin').map((u) => u.email).filter(Boolean);
    } catch (_) {}
    if (recipients.length === 0) return Response.json({ sent: false, reason: 'no admin recipients' });

    const sevLabel = (n) => (n === 1 ? 'wysokie' : 'średnie');
    const escapeHtml = (s) => String(s == null ? '' : s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
    const lines = threats.slice(0, 20).map((t) => {
      const prov = t.provider === 'one_drive' ? 'OneDrive' : 'Google Drive';
      return `• <b>${escapeHtml(t.name)}</b> (${prov}) — ${escapeHtml(t.severity)}: ${escapeHtml(t.reason)}`;
    });

    const html = `
      <div style="font-family: sans-serif; max-width: 560px; margin: auto; background: #0a0f1c; color: #e2e8f0; padding: 24px; border-radius: 12px; border: 1px solid #1e293b;">
        <h2 style="color: #f87171; margin-top: 0;">⚠️ CyberSentry — wykryto zagrożenia w chmurze</h2>
        <p style="color: #94a3b8;">Skanowanie Cloud Protection (24/7 live scan) wykryło <b style="color: #f87171;">${threatsFound} zagrożeń</b> na Twoim OneDrive / Google Drive.</p>
        <table style="width: 100%; border-collapse: collapse; margin: 16px 0;">
          <tr><td style="color: #94a3b8; padding: 4px 0;">Przeskanowane pliki</td><td style="text-align: right;">${body.files_scanned || 0}</td></tr>
          <tr><td style="color: #94a3b8; padding: 4px 0;">Wysokie ryzyko</td><td style="text-align: right; color: #f87171;">${body.high_severity || 0}</td></tr>
          <tr><td style="color: #94a3b8; padding: 4px 0;">Średnie ryzyko</td><td style="text-align: right; color: #fbbf24;">${body.medium_severity || 0}</td></tr>
          <tr><td style="color: #94a3b8; padding: 4px 0;">Niskie ryzyko</td><td style="text-align: right; color: #cbd5e1;">${body.low_severity || 0}</td></tr>
        </table>
        <p style="color: #94a3b8; margin-top: 16px;">Wykryte pliki:</p>
        <ul style="color: #e2e8f0; padding-left: 20px;">${lines.join('')}</ul>
        <p style="color: #64748b; font-size: 12px; margin-top: 24px;">Skan: ${body.scanned_at || new Date().toISOString()}<br/>Otwórz Cloud Protection w aplikacji, aby usunąć zagrożenia jednym kliknięciem.</p>
      </div>`;

    const text = `CyberSentry — wykryto ${threatsFound} zagrożeń w chmurze (24/7 live scan). Wysokie: ${body.high_severity || 0}, średnie: ${body.medium_severity || 0}. Otwórz Cloud Protection w aplikacji, aby je usunąć.`;

    let sent = 0;
    for (const to of recipients) {
      try {
        await base44.integrations.Core.SendEmail({
          to,
          subject: `⚠️ CyberSentry — ${threatsFound} zagrożeń w chmurze (Cloud Protection 24/7)`,
          html,
          text,
          from_name: 'CyberSentry Cloud Protection',
        });
        sent++;
      } catch (_) {}
    }

    return Response.json({ sent: true, recipients: sent, threats_found: threatsFound });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}