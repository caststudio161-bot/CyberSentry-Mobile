import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';

// Returns the live connection + granted-permission state for the cloud
// protection providers (OneDrive, Google Drive). Admin only.
// Used by the Cloud Protection page to show the actual configuration,
// independent of the last scan result.

const PROVIDERS = [
  { key: 'one_drive', label: 'OneDrive' },
  { key: 'googledrive', label: 'Google Drive' },
];

export default async function (req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });
    if (user.role !== 'admin') return Response.json({ error: 'Forbidden — admin only' }, { status: 403 });

    const out = [];
    for (const p of PROVIDERS) {
      const entry = { key: p.key, label: p.label, connected: false, scopes: [], note: '' };
      try {
        const conn = await base44.asServiceRole.connectors.getConnection(p.key);
        // connectionConfig often holds the granted scopes; accessToken presence
        // confirms the connector is authorised.
        entry.connected = !!(conn && (conn.accessToken || conn.connectionConfig));
        const cfg = conn?.connectionConfig || {};
        const rawScopes = cfg.scope || cfg.scopes || conn?.scope || '';
        entry.scopes = Array.isArray(rawScopes)
          ? rawScopes
          : String(rawScopes || '').split(/[ ,]+/).filter(Boolean);
      } catch (e) {
        entry.note = String(e.message || '');
      }
      out.push(entry);
    }

    return Response.json({ providers: out, checked_at: new Date().toISOString() });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}