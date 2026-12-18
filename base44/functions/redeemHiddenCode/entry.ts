import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';

// Validates a hidden code entered on the phone dialer keypad and records the
// redemption. The HiddenCode entity is admin-only (never listed publicly), so
// the lookup happens through the service role — the user only learns whether
// the code is valid and, if so, what it unlocked.
export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);

    let user = null;
    try { user = await base44.auth.me(); } catch (_) {}
    if (!user) return Response.json({ ok: false, message: "Wymagane logowanie" }, { status: 401 });

    let body = {};
    try { body = await req.json(); } catch (_) {}
    const code = String(body.code || "").trim();
    const deviceInfo = body.device_info || {};
    if (!code) return Response.json({ ok: false, message: "Podaj kod" });

    // Admin-only entity — read through the service role.
    const found = await base44.asServiceRole.entities.HiddenCode.filter({ code, active: true });
    const hc = found[0];
    if (!hc) return Response.json({ ok: false, message: "Nieznany kod" });

    // Platform enforcement — only when the client actually reports android/ios.
    const platform = String(deviceInfo.platform || "").toLowerCase();
    if (hc.platform && hc.platform !== "both" && (platform === "android" || platform === "ios") && platform !== hc.platform) {
      return Response.json({ ok: false, message: `Kod tylko dla ${hc.platform}` });
    }

    // One-time enforcement — check previous redemptions for this user + code.
    if (hc.one_time) {
      const existing = await base44.asServiceRole.entities.RedeemedCode.filter({ profile_id: user.id, code });
      if (existing.length > 0) {
        return Response.json({ ok: false, message: "Kod już wykorzystany" });
      }
    }

    // Account Admin Panel unlock codes — business *#9944#, personal *#0044#.
    // Validate the account type matches the code before recording the redemption.
    let isAdminUnlock = false;
    if (code === "*#9944#" || code === "*#0044#") {
      try {
        const profiles = await base44.entities.UserProfile.filter({ email: user.email });
        const p = profiles[0];
        const isBusiness = !!(p && (p.is_company || p.account_role === "business_admin"));
        if (code === "*#9944#" && !isBusiness) return Response.json({ ok: false, message: "This code is for business accounts only" });
        if (code === "*#0044#" && isBusiness) return Response.json({ ok: false, message: "This code is for personal accounts only" });
        isAdminUnlock = true;
      } catch (_) {}
    }

    // Build the reward payload returned to the user.
    const reward = {
      type: hc.reward_type,
      value: hc.reward_value || "",
      title: hc.title || "",
      description: hc.description || "",
    };

    if (hc.reward_type === "device_data") {
      // Reveal hidden data about the device the app is running on — combine
      // server-visible request headers with the client-reported fingerprint.
      const h = req.headers || {};
      reward.device_data = {
        user_agent: h.get ? h.get("user-agent") : (h["user-agent"] || ""),
        accept_language: h.get ? h.get("accept-language") : (h["accept-language"] || ""),
        sec_ch_ua_platform: h.get ? h.get("sec-ch-ua-platform") : (h["sec-ch-ua-platform"] || ""),
        client_fingerprint: deviceInfo,
        server_time: new Date().toISOString(),
      };
      reward.value = "Odblokowano dane urządzenia";
    }

    // Record the redemption + bump the admin metric.
    await base44.asServiceRole.entities.RedeemedCode.create({
      profile_id: user.id,
      code,
      hidden_code_id: hc.id,
      reward_type: hc.reward_type,
      reward_value: hc.reward_value || "",
      reward_title: hc.title || "",
      redeemed_at: new Date().toISOString(),
      device_summary: JSON.stringify(deviceInfo).slice(0, 500),
    });
    try {
      await base44.asServiceRole.entities.HiddenCode.update(hc.id, { times_redeemed: (hc.times_redeemed || 0) + 1 });
    } catch (_) {}

    // Set the admin panel unlocked flag on the owner's profile (account-scoped only).
    if (isAdminUnlock) {
      try {
        const profiles = await base44.entities.UserProfile.filter({ email: user.email });
        if (profiles[0]) await base44.entities.UserProfile.update(profiles[0].id, { admin_panel_unlocked: true });
      } catch (_) {}
    }

    return Response.json({ ok: true, reward });
  } catch (error) {
    return Response.json({ ok: false, message: error.message }, { status: 500 });
  }
}