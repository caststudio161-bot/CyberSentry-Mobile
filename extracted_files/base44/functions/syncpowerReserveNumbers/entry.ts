import { createClientFromRequest } from 'npm:@base44/sdk@0.8.44';

const CC = '44';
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

    // Reserve mode: create a pool reservation + consecutive eSIM numbers (PBX block)
    const reservation = await base44.entities.NumberReservation.create({
      business_id: business_id || profile_id,
      base_number: base,
      count: numCount,
      type: numType,
      status: 'reserved',
    });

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

    if (created.length === 0) {
      await base44.entities.NumberReservation.update(reservation.id, { status: 'failed' });
      return Response.json({ error: 'Brak wolnych końcówek dla podanego prefiksu', reservation }, { status: 409 });
    }

    return Response.json({ reservation, numbers: created });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}