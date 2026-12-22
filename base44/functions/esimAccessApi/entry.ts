import { createClientFromRequest } from 'npm:@base44/sdk@0.8.44';
import { secrets } from 'base44:runtime';

// Server-side proxy for the shared eSIMAccess reseller account.
// The reseller credentials live only in backend secrets. Only authenticated
// administrators (the reseller account operators) may use the account, and
// only the allowlisted actions and catalog products below can be requested.
const ENDPOINT = 'https://api.esimaccess.com/api/v1';
const ACTIONS = ['balance', 'order'];
const CATALOG = {
  res_vpn_unlimited: { name: 'SyncPower Secure VPN Enterprise Node', price: 4.99 },
  res_crm_cloud: { name: 'SyncPower Cloud CRM & Fleet Management', price: 19.99 },
  res_esim_global: { name: 'Global eSIM 10GB Data Package', price: 14.5 },
  res_virtual_number: { name: 'Virtual Second Phone Line (SMS & Voice)', price: 3.5 },
};

export default async function (req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });
    if (user.role !== 'admin') return Response.json({ error: 'Forbidden — admin only' }, { status: 403 });

    const key = secrets.get('ESIMACCESS_API_KEY');
    const sec = secrets.get('ESIMACCESS_API_SECRET');
    if (!key || !sec) return Response.json({ error: 'eSIMAccess API not configured' }, { status: 501 });

    const body = await req.json().catch(() => ({}));
    const action = String(body.action || '');
    if (!ACTIONS.includes(action)) {
      return Response.json({ error: 'Action not permitted' }, { status: 403 });
    }

    let payload = {};
    if (action === 'order') {
      const product = CATALOG[String(body.payload?.productId || '')];
      if (!product) return Response.json({ error: 'Unknown product' }, { status: 400 });
      payload = { productId: body.payload.productId, name: product.name, price: product.price };
    }

    const r = await fetch(`${ENDPOINT}/${action}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-API-Key': key,
        'X-API-Secret': sec,
      },
      body: JSON.stringify(payload),
    });
    const text = await r.text();
    let data;
    try { data = JSON.parse(text); } catch (_) { data = { raw: text }; }
    return Response.json(data, { status: r.ok ? 200 : 502 });
  } catch (error) {
    console.error('esimAccessApi error', error);
    return Response.json({ error: 'Internal error' }, { status: 500 });
  }
}
