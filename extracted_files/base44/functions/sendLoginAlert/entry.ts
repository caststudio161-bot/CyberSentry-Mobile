import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';

// Prosty hash (FNV-1a) do odcisku urządzenia — bez krypto.
function fnv(str) {
  let h = 0x811c9dc5;
  for (let i = 0; i < str.length; i++) {
    h ^= str.charCodeAt(i);
    h = Math.imul(h, 0x01000193);
  }
  return (h >>> 0).toString(16);
}

export default async function (req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ ok: false, error: 'Unauthorized' }, { status: 401 });

    const body = await req.json().catch(() => ({}));
    const event_type = String(body.event_type || 'login'); // login | logout
    const device = {
      platform: String(body.platform || navigator?.platform || 'unknown'),
      userAgent: String(body.userAgent || ''),
      language: String(body.language || ''),
      screen: String(body.screen || ''),
      tz: String(body.tz || ''),
    };

    // Znajdź profil po emailu użytkownika.
    const profiles = await base44.entities.UserProfile.filter({ email: user.email });
    if (!profiles.length) return Response.json({ ok: false, error: 'No profile' }, { status: 404 });
    const p = profiles[0];

    // Odczyt app_settings (JSON w polu tekstowym).
    let prefs = {};
    try { prefs = JSON.parse(p.app_settings || '{}'); } catch (_) {}
    const enabled = prefs.loginSmsAlerts !== false; // domyślnie WŁ.
    if (!enabled) return Response.json({ ok: true, sent: false, reason: 'disabled' });

    // Detekcja nowego urządzenia — odcisk z UA + platformy + języka.
    const fp = fnv([device.userAgent, device.platform, device.language].join('|'));
    const lastHash = prefs.last_device_hash || '';
    const newDevice = !!lastHash && lastHash !== fp;

    // Zapisz nowy odcisk w app_settings.
    prefs.last_device_hash = fp;
    try {
      await base44.entities.UserProfile.update(p.id, { app_settings: JSON.stringify(prefs) });
    } catch (_) {}

    const when = new Date().toLocaleString('en-GB', { timeZone: 'Europe/London' });
    const browser = (() => {
      const ua = device.userAgent;
      if (/iPhone|iPad|iPod/.test(ua)) return 'iOS / Safari';
      if (/Android/.test(ua)) return 'Android / Chrome';
      if (/Edg/.test(ua)) return 'Edge';
      if (/Chrome/.test(ua)) return 'Chrome';
      if (/Firefox/.test(ua)) return 'Firefox';
      if (/Safari/.test(ua)) return 'Safari';
      return 'Web browser';
    })();
    const newTag = newDevice ? 'NOWE URZĄDZENIE — ' : '';

    const smsBody =
      event_type === 'logout'
        ? `CyberSentry: Wylogowano z konta ${user.email}. ${newTag}${browser} · ${when}. Jeśli to nie Ty — zmień PIN i hasło.`
        : `CyberSentry: ${newTag}Logowanie do konta ${user.email}. ${browser} · ${when}. Jeśli to nie Ty — zabezpiecz konto.`;

    // 1) SMS w aplikacji (SmsMessage) na numer z profilu.
    if (p.phone) {
      try {
        await base44.entities.SmsMessage.create({
          profile_id: p.id,
          sender: 'CyberSentry',
          sender_type: 'company',
          message_text: smsBody,
          target_number: p.phone,
          is_outgoing: true,
          is_read: false,
        });
      } catch (_) {}
    }

    // 2) Email na adres z profilu (dodatkowy kanał).
    try {
      await base44.integrations.Core.SendEmail({
        to: p.email || user.email,
        subject: `CyberSentry — ${event_type === 'logout' ? 'Wylogowanie' : 'Logowanie'} do konta${newDevice ? ' (NOWE URZĄDZENIE)' : ''}`,
        body: `${smsBody}\n\nUrządzenie: ${device.platform}\nPrzeglądarka: ${browser}\nJęzyk: ${device.language}\nStrefa: ${device.tz}\n\n— NetSentry AI · SyncPower CyberSentry`,
      });
    } catch (_) {}

    return Response.json({ ok: true, sent: true, newDevice, event_type });
  } catch (error) {
    console.error('sendLoginAlert error', error);
    return Response.json({ ok: false, error: error.message }, { status: 500 });
  }
}