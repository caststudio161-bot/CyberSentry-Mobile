import { createClientFromRequest } from 'npm:@base44/sdk@0.8.44';
import { secrets } from 'base44:runtime';

const PACKAGES = {
  starter: { amount: 5, credits: 50, label: 'Starter — £5 / 50 credits' },
  popular: { amount: 10, credits: 120, label: 'Popular — £10 / 120 credits' },
  best: { amount: 20, credits: 300, label: 'Best Value — £20 / 300 credits' },
};

export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });

    const body = await req.json();
    const pkg = PACKAGES[body.package_id];
    if (!pkg) return Response.json({ error: 'Invalid package' }, { status: 400 });
    const profileId = body.profile_id;
    if (!profileId) return Response.json({ error: 'profile_id required' }, { status: 400 });

    const STRIPE_SECRET_KEY = secrets.get('STRIPE_SECRET_KEY');
    // Only trust the Origin header if it matches a known app origin, to prevent
    // open-redirect abuse of the Stripe success/cancel URLs via a spoofed header.
    const ALLOWED_ORIGINS = ['https://cybersentry-app.base44.app'];
    const rawOrigin = req.headers.get('origin');
    const origin = rawOrigin && ALLOWED_ORIGINS.includes(rawOrigin)
      ? rawOrigin
      : 'https://cybersentry-app.base44.app';
    const successUrl = `${origin}/pricing?topup=success`;
    const cancelUrl = `${origin}/pricing?topup=cancel`;

    // Create a pending top-up record (user-scoped so created_by_id = user, RLS-readable)
    const topUp = await base44.entities.MobileTopUp.create({
      profile_id: profileId,
      amount: pkg.amount,
      currency: 'GBP',
      credits: pkg.credits,
      package_label: pkg.label,
      status: 'pending',
      payment_method: 'stripe',
    });

    const params = new URLSearchParams();
    params.append('payment_method_types[]', 'card');
    params.append('mode', 'payment');
    params.append('line_items[0][quantity]', '1');
    params.append('line_items[0][price_data][currency]', 'gbp');
    params.append('line_items[0][price_data][unit_amount]', String(Math.round(pkg.amount * 100)));
    params.append('line_items[0][price_data][product_data][name]', `SyncPower Mobile — ${pkg.label}`);
    params.append('success_url', successUrl);
    params.append('cancel_url', cancelUrl);
    params.append('metadata[base44_app_id]', secrets.get('BASE44_APP_ID') || '');
    params.append('metadata[top_up_id]', topUp.id);
    params.append('metadata[profile_id]', profileId);
    params.append('metadata[credits]', String(pkg.credits));

    const resp = await fetch('https://api.stripe.com/v1/checkout/sessions', {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${STRIPE_SECRET_KEY}`,
        'Content-Type': 'application/x-www-form-urlencoded',
        'Stripe-Version': '2025-10-29.clover',
        'Idempotency-Key': crypto.randomUUID(),
      },
      body: params,
    });
    const session = await resp.json();
    if (!resp.ok) {
      await base44.entities.MobileTopUp.update(topUp.id, { status: 'failed' });
      console.error('Stripe checkout error', session);
      return Response.json({ error: session.error?.message || 'Stripe error' }, { status: 502 });
    }

    await base44.entities.MobileTopUp.update(topUp.id, { stripe_session_id: session.id });
    return Response.json({ url: session.url, top_up_id: topUp.id });
  } catch (error) {
    console.error('createTopUpCheckout error', error);
    return Response.json({ error: error.message }, { status: 500 });
  }
}