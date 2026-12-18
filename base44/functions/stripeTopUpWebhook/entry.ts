import { createClientFromRequest } from 'npm:@base44/sdk@0.8.44';
import { secrets } from 'base44:runtime';

async function verifyStripeSignature(body, signatureHeader, secret) {
  if (!signatureHeader || !secret) return null;
  const parts = Object.fromEntries(
    signatureHeader.split(',').map((p) => p.split('='))
  );
  const timestamp = parts.t;
  const signature = parts.v1;
  if (!timestamp || !signature) return null;

  const signedPayload = `${timestamp}.${body}`;
  const enc = new TextEncoder();
  const key = await crypto.subtle.importKey(
    'raw',
    enc.encode(secret),
    { name: 'HMAC', hash: 'SHA-256' },
    false,
    ['sign']
  );
  const sigBuf = await crypto.subtle.sign('HMAC', key, enc.encode(signedPayload));
  const expected = Array.from(new Uint8Array(sigBuf))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');

  if (expected.length !== signature.length) return null;
  let diff = 0;
  for (let i = 0; i < expected.length; i++) {
    diff |= expected.charCodeAt(i) ^ signature.charCodeAt(i);
  }
  return diff === 0 ? timestamp : null;
}

export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);
    const signature = req.headers.get('stripe-signature') || '';
    const rawBody = await req.text();
    const secret = secrets.get('STRIPE_WEBHOOK_SECRET');
    const verified = await verifyStripeSignature(rawBody, signature, secret);
    if (!verified) return Response.json({ error: 'Invalid signature' }, { status: 400 });

    const event = JSON.parse(rawBody);

    if (event.type === 'checkout.session.completed') {
      const session = event.data.object;
      const topUpId = session.metadata?.top_up_id;
      const profileId = session.metadata?.profile_id;
      const credits = Number(session.metadata?.credits || 0);

      if (topUpId) {
        await base44.asServiceRole.entities.MobileTopUp.update(topUpId, { status: 'paid' });
      }

      if (profileId && credits > 0 && session.payment_status === 'paid') {
        const profiles = await base44.asServiceRole.entities.UserProfile.filter({ id: profileId });
        if (profiles.length > 0) {
          const p = profiles[0];
          const newBalance = (p.mobile_credits || 0) + credits;
          await base44.asServiceRole.entities.UserProfile.update(profileId, {
            mobile_credits: newBalance,
          });
        }
      }
    }

    return Response.json({ received: true });
  } catch (error) {
    console.error('stripeTopUpWebhook error', error);
    return Response.json({ error: error.message }, { status: 400 });
  }
}