import { createClientFromRequest } from 'npm:@base44/sdk@0.8.44';

const CC = '44';
const FEE_PER_NUMBER = 5; // credits per provisioned number (matches UI REGISTRATION_FEE)
const buildPhone = (base, suffix) => `+${CC} ${base} ${suffix}`;

export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });

    const body = await req.json();
    const { profile_id, business_id, prefix, count, type, mode } = body;
    if (!profile_id || !prefix) return Response.json({ error: 'profile_id and prefix required' }, { status: 400 });

    const base = String(prefix).replace(/[^0-9 ]/g, '').trim();
    if (!base) return Response.json({ error: 'Invalid prefix' }, { status: 400 });
    const numType = type === 'premium' ? 'premium' : 'standard';
    const numCount = Math.min(Math.max(parseInt(count) || 1, 1), 10);

    // Real-time availability: scan existing numbers (operator scope) to avoid duplicates
    const existing = await base44.asServiceRole.entities.PhoneNumber.list('-created_date', 500);
    const taken = new Set(existing.map((n) => n.phone_number));

    if (mode === 'check') {
      const sample = buildPhone(base, '001');
      const alternatives = [];
      let s = 2;
      while (alternatives.length < 3 && s < 30) {
        const cand = buildPhone(base, String(s).padStart(3, '0'));
        if (!taken.has(cand)) alternatives.push(cand);
        s++;
      }
      return Response.json({ available: !taken.has(sample), sample, alternatives });
    }

    // Reserve mode: authorise and charge BEFORE any persistent provisioning work.
    // The profile is loaded with service role so the check does not depend on entity RLS,
    // and ownership is verified against the authenticated session (never the supplied id).
    const profile = await base44.asServiceRole.entities.UserProfile.get(profile_id).catch(() => null);
    if (!profile) return Response.json({ error: 'Profile not found' }, { status: 404 });
    const ownsProfile = profile.email === user.email || profile.created_by_id === user.id;
    if (!ownsProfile && user.role !== 'admin') {
      return Response.json({ error: 'Forbidden' }, { status: 403 });
    }

    const totalCost = numCount * FEE_PER_NUMBER;
    const startBalance = Number(profile.mobile_credits) || 0;
    if (startBalance < totalCost) {
      return Response.json({ error: 'Insufficient credits', required: totalCost, balance: startBalance }, { status: 402 });
    }

    // Debit up front; any unprovisioned remainder is refunded below.
    const debitedBalance = startBalance - totalCost;
    await base44.asServiceRole.entities.UserProfile.update(profile.id, { mobile_credits: debitedBalance });
    await base44.asServiceRole.entities.WalletTransaction.create({
      profile_id: profile.id,
      type: 'number_reservation',
      amount: -totalCost,
      balance_after: debitedBalance,
      description: `SyncPower number reservation x${numCount}`,
      reference: 'SYNCPOWER_RESERVE',
    });

    const refund = async (units) => {
      if (units <= 0) return debitedBalance;
      const amount = units * FEE_PER_NUMBER;
      const restored = debitedBalance + amount;
      await base44.asServiceRole.entities.UserProfile.update(profile.id, { mobile_credits: restored });
      await base44.asServiceRole.entities.WalletTransaction.create({
        profile_id: profile.id,
        type: 'refund',
        amount,
        balance_after: restored,
        description: `SyncPower number reservation refund x${units}`,
        reference: 'SYNCPOWER_RESERVE_REFUND',
      });
      return restored;
    };

    let reservation;
    try {
      reservation = await base44.entities.NumberReservation.create({
        business_id: business_id || profile_id,
      base_number: base,
      count: numCount,
      type: numType,
        status: 'reserved',
      });
    } catch (e) {
      await refund(numCount);
      throw e;
    }

    const created = [];
    let seq = 1;
    let ext = 101;
    let attempts = 0;
    while (created.length < numCount && attempts < numCount + 100) {
      attempts++;
      const suffix = String(seq).padStart(3, '0');
      const phone = buildPhone(base, suffix);
      const extension = String(ext);
      seq++;
      ext++;
      if (taken.has(phone)) continue;
      const iccid = `894801239821${Math.floor(1000000 + Math.random() * 9000000)}F`;
      try {
        const num = await base44.entities.PhoneNumber.create({
          profile_id,
          phone_number: phone,
          label: `SyncPower ${numType === 'premium' ? 'Premium' : 'eSIM'} ${suffix}`,
          type: numType,
          esim_slot: `eSIM ${created.length + 1}`,
          is_active: created.length === 0,
          carrier: numType === 'premium' ? 'SyncPower Business Direct' : 'SyncPower Mobile LTE/5G',
          iccid,
          verified_apps: 'WhatsApp, Signal, Telegram, Viber',
          extension,
          pool_id: reservation.id,
        });
        created.push(num);
      } catch (e) {
        // skip a failed single create and continue
      }
    }

    // Refund any units that could not be provisioned
    const balance = await refund(numCount - created.length);

    if (created.length === 0) {
      await base44.entities.NumberReservation.update(reservation.id, { status: 'failed' });
      return Response.json({ error: 'Brak wolnych końcówek dla podanego prefiksu', reservation }, { status: 409 });
    }

    return Response.json({ reservation, numbers: created, balance });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}