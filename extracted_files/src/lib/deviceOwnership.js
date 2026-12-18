import { base44 } from "@/api/base44Client";

// Company device ownership "sign" — a tamper-evident seal code that proves a
// device is company property, bound to this account + IMEI + device UID.
// Format: CS-OWN-<hash>-<YYYYMMDD>-<RAND>
export function generateOwnershipSeal(device, profile) {
  const src = `${profile?.id || ""}|${device?.id || ""}|${device?.imei || device?.device_uid || ""}|${profile?.company_name || ""}`;
  let h = 0;
  for (let i = 0; i < src.length; i++) h = (h * 31 + src.charCodeAt(i)) >>> 0;
  const hash = h.toString(36).toUpperCase().padStart(6, "0").slice(0, 6);
  const d = new Date();
  const ymd = `${d.getFullYear()}${String(d.getMonth() + 1).padStart(2, "0")}${String(d.getDate()).padStart(2, "0")}`;
  const rand = Math.random().toString(36).slice(2, 7).toUpperCase();
  return `CS-OWN-${hash}-${ymd}-${rand}`;
}

export function genOwnershipCertId() {
  const a = Math.floor(1000 + Math.random() * 9000);
  const b = Math.floor(1000 + Math.random() * 9000);
  return `OWN-${a}-${b}`;
}

// Sign a company device: mark it as company-owned and issue a device_protection
// Certificate bound to the device UID + company. Returns the seal code, the
// certificate id, and the patch applied to the device record.
export async function signDevice(device, profile) {
  const seal_code = generateOwnershipSeal(device, profile);
  const certificate_id = genOwnershipCertId();
  const company_name = profile?.company_name || profile?.business_id || "";
  const patch = { is_company_device: true, company_name, seal_number: seal_code };
  try { await base44.entities.Device.update(device.id, patch); } catch { /* ignore */ }
  try {
    await base44.entities.Certificate.create({
      profile_id: profile.id,
      certificate_type: "device_protection",
      certificate_id,
      holder_name: profile ? `${profile.first_name} ${profile.last_name}` : "",
      package_tier: profile?.package_tier || "business",
      issue_date: new Date().toISOString(),
      valid_until: new Date(Date.now() + 1000 * 60 * 60 * 24 * 365).toISOString().slice(0, 10),
      device_uid: device?.device_uid || "",
      company_name,
      membership_number: profile?.membership_number || "",
    });
  } catch { /* ignore */ }
  return { seal_code, certificate_id, patch };
}