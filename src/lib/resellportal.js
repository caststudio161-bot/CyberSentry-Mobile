import { base44 } from "@/api/base44Client";

// Thin wrapper over the resellportalApi backend proxy.
// Returns { ok, status, data } where data is the ResellPortal payload.
export async function rpRequest(method, path, body) {
  try {
    const res = await base44.functions.invoke("resellportalApi", { method, path, body });
    return res?.data || { ok: false, status: 0, error: "No response from proxy" };
  } catch (e) {
    return { ok: false, status: 0, error: e.message || String(e) };
  }
}

export const rpGet = (path) => rpRequest("GET", path);
export const rpPost = (path, body) => rpRequest("POST", path, body);

// Pull purchased eSIM services from ResellPortal and upsert them as local
// PhoneNumber records — matches by ICCID, updates carrier/APN label, and
// saves any newly purchased number not yet stored.
export async function syncEsimsFromPortal(profile) {
  if (!profile) return { ok: false, error: "Brak profilu" };
  const r = await rpGet("/services");
  if (!r.ok) return { ok: false, error: r.error || "ResellPortal niedostępny" };
  const services = (r.data?.services || []).filter((s) => (s.type || "").toLowerCase().includes("esim") || s.iccid || s.number);
  let synced = 0;
  for (const s of services) {
    const iccid = s.iccid || s.code || "";
    let existing = [];
    try { if (iccid) existing = await base44.entities.PhoneNumber.filter({ profile_id: profile.id, iccid }); } catch (e) { /* ignore */ }
    if (existing.length) {
      await base44.entities.PhoneNumber.update(existing[0].id, {
        carrier: "SyncPower Mobile (ResellPortal)",
        phone_number: s.number || existing[0].phone_number,
        label: s.name || existing[0].label,
      });
    } else if (s.number) {
      await base44.entities.PhoneNumber.create({
        profile_id: profile.id,
        phone_number: s.number,
        label: s.name || "ResellPortal eSIM",
        type: "standard",
        esim_slot: "eSIM",
        is_active: false,
        carrier: "SyncPower Mobile (ResellPortal)",
        iccid,
      });
    }
    synced++;
  }
  return { ok: true, synced, services };
}