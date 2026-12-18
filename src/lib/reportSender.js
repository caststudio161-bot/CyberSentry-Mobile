import { base44 } from "@/api/base44Client";
import { ADMIN_LOGIN_EMAIL } from "@/lib/packages";

// Best-effort security report: writes an AdminAction audit entry and emails the
// admin (a registered app user, so no custom domain needed) with any captured
// photos attached. Photos must be public file URLs from UploadPublicFile (this
// app's own storage). Never throws — reporting must not break the caller flow.
export async function sendSecurityReport({ subject, details, photoUrls = [], isError = false, actionType = "security_report" }) {
  const photos = (Array.isArray(photoUrls) ? photoUrls : [photoUrls]).filter(Boolean);
  try {
    await base44.entities.AdminAction.create({
      admin_email: ADMIN_LOGIN_EMAIL,
      action_type: isError ? `${actionType}_error` : actionType,
      target_profile_id: "",
      details: `${subject} — ${details}${photos.length ? ` | photos: ${photos.join(", ")}` : ""}`,
      action_date: new Date().toISOString(),
    });
  } catch (_) {}
  try {
    const attachments = photos.slice(0, 5).map((url, i) => {
      const ext = (url.match(/\.(png|jpe?g|webp|gif)$/i)?.[1] || "jpg").toLowerCase().replace("jpeg", "jpg");
      return { filename: `report-${Date.now()}-${i}.${ext}`, file_url: url };
    });
    await base44.integrations.Core.SendEmail({
      to: ADMIN_LOGIN_EMAIL,
      subject,
      body: details + (photos.length ? `\n\nPhotos:\n${photos.join("\n")}` : ""),
      ...(attachments.length ? { attachments } : {}),
    });
  } catch (_) {}
}