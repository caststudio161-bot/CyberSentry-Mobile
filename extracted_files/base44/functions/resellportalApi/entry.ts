import { createClientFromRequest } from 'npm:@base44/sdk@0.8.44';
import { secrets } from 'base44:runtime';

// Narrow allowlist of ResellPortal endpoints the app actually uses.
// The proxy rejects any path or method not listed here, so callers —
// authenticated or not — cannot reach arbitrary ResellPortal operations
// with the app's secret credentials.
const ALLOW = [
  { methods: ['GET'], path: '/services' },
  { methods: ['GET'], path: '/esim-packages' },
  { methods: ['GET'], path: '/vpn/servers' },
  { methods: ['GET'], path: '/business-phone/search' },
  { methods: ['GET'], path: '/smm-services' },
  { methods: ['GET'], path: '/domain-search' },
  { methods: ['POST'], path: '/orders' },
];

export default async function (req) {
  try {
    // Authentication: the app is public, but every ResellPortal operation
    // exposed here is used only from authenticated pages, so require a user.
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) {
      return Response.json({ ok: false, status: 401, error: 'Unauthorized' }, { status: 401 });
    }

    const base = secrets.get('RESELLPORTAL_BASE_URL');
    const key = secrets.get('RESELLPORTAL_PUBLIC_KEY');
    const sec = secrets.get('RESELLPORTAL_SECRET_KEY');
    if (!base || !key || !sec) {
      return Response.json({ ok: false, status: 501, error: 'ResellPortal API not configured' });
    }

    const body = await req.json().catch(() => ({}));
    const path = String(body.path || '');
    const method = String(body.method || 'GET').toUpperCase();
    const pathOnly = path.split('?')[0];

    const allowed = ALLOW.find((a) => a.path === pathOnly && a.methods.includes(method));
    if (!allowed) {
      return Response.json({ ok: false, status: 403, error: 'Endpoint not permitted' }, { status: 403 });
    }

    const url = base + path;
    const headers = {
      'X-API-Key': key,
      'X-API-Secret': sec,
      'X-Carrier': 'SyncPower Mobile',
      'Content-Type': 'application/json',
    };
    const opts = { method, headers };
    if (method !== 'GET' && body.body !== undefined) opts.body = JSON.stringify(body.body);

    const r = await fetch(url, opts);
    const text = await r.text();
    let data;
    try { data = JSON.parse(text); } catch (e) { data = { raw: text }; }
    return Response.json({ ok: r.ok, status: r.status, data });
  } catch (error) {
    console.error('resellportalApi error', error);
    return Response.json({ ok: false, status: 500, error: error.message });
  }
}