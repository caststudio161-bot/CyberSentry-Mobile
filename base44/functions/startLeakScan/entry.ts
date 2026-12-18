import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';

const SALT = "cs-leakscan-otp-2026";

async function sha256(s) {
  const data = new TextEncoder().encode(s);
  const buf = await crypto.subtle.digest("SHA-256", data);
  return Array.from(new Uint8Array(buf)).map((b) => b.toString(16).padStart(2, "0")).join("");
}

// Starts a data-leak scan request: generates a 6-digit authorization code,
// stores its hash on a pending LeakScan record, and emails the code to the
// address being checked (or the account email for non-email identifiers).
// The results stay locked until the user enters the code in verifyLeakScan.
export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: "Unauthorized" }, { status: 401 });

    const body = await req.json();
    const targetType = body?.target_type;
    const targetValue = (body?.target_value || "").trim();
    if (!targetType || !targetValue) return Response.json({ error: "Missing target" }, { status: 400 });
    if (!["email", "phone", "address", "app"].includes(targetType)) return Response.json({ error: "Invalid type" }, { status: 400 });

    // The code is sent to the email being checked; for other identifiers use the account email.
    let authEmail = targetType === "email" ? targetValue : (body?.auth_email || user.email || "");
    if (!authEmail) return Response.json({ error: "No email available to send the authorization code" }, { status: 400 });

    let profileId = "";
    try {
      const profiles = await base44.entities.UserProfile.filter({ email: user.email });
      profileId = profiles[0]?.id || "";
    } catch (_) {}

    const code = String(Math.floor(100000 + Math.random() * 900000));
    const codeHash = await sha256(SALT + code);
    const expiresAt = new Date(Date.now() + 10 * 60 * 1000).toISOString();

    const rec = await base44.entities.LeakScan.create({
      profile_id: profileId,
      target_type: targetType,
      target_value: targetValue,
      auth_email: authEmail,
      code_hash: codeHash,
      status: "pending_otp",
      expires_at: expiresAt,
    });

    try {
      await base44.asServiceRole.integrations.Core.SendEmail({
        to: authEmail,
        subject: "CyberSentry — Data Leak Scan authorization code",
        body: `Your authorization code to run the CyberSentry data leak scan is: ${code}\n\nEnter it in the app to unlock the search results. The code is valid for 10 minutes.\n\nSyncPower CyberSentry — SyncPower Dev & IT Solutions`,
      });
    } catch (e) {
      return Response.json({ error: "Could not send the authorization email. If the address is not a registered app user, a custom domain on a paid plan is required for delivery.", detail: e.message }, { status: 500 });
    }

    return Response.json({ id: rec.id, auth_email: authEmail });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}