import { createClientFromRequest } from 'npm:@base44/sdk@0.8.44';

export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });

    const body = await req.json();
    const { profile_id } = body;
    if (!profile_id) return Response.json({ error: 'profile_id required' }, { status: 400 });

    // Idempotent: only one welcome bonus per account
    const already = await base44.entities.WalletTransaction.filter({ profile_id, type: 'welcome_bonus' });
    if (already.length > 0) {
      const prof = await base44.entities.UserProfile.get(profile_id).catch(() => null);
      return Response.json({ granted: false, balance: prof?.mobile_credits ?? 0 });
    }

    // mobile_credits is write-protected for end users; update via service role after verifying ownership
    const prof = await base44.asServiceRole.entities.UserProfile.get(profile_id);
    if (!prof || (prof.email !== user.email && prof.created_by_id !== user.id && user.role !== 'admin')) {
      return Response.json({ error: 'Forbidden' }, { status: 403 });
    }
    const newBalance = (prof.mobile_credits || 0) + 10;
    await base44.asServiceRole.entities.UserProfile.update(profile_id, { mobile_credits: newBalance });
    await base44.entities.WalletTransaction.create({
      profile_id,
      type: 'welcome_bonus',
      amount: 10,
      balance_after: newBalance,
      description: 'WELCOME_BONUS_10_GBP',
      reference: 'WELCOME_BONUS_10_GBP',
    });

    return Response.json({ granted: true, balance: newBalance });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}