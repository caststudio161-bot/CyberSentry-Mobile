// Unique identifier generation + auto-assignment for the device-protection
// verification scheme. Membership number verifies the user on a device;
// device UID is a unique per-device code shown on the widget, parental
// control and certificate (different for every device, even on the same
// company account).

export function genMembershipNumber() {
  const n = Math.floor(100000 + Math.random() * 900000);
  return `CS-${n}`;
}

export function genDeviceUid() {
  const h = () => Math.random().toString(16).slice(2, 6).toUpperCase();
  return `DEV-${h()}-${h()}`;
}

// Auto-assign a membership number to the profile and a device UID to every
// registered device that does not yet have one. Returns the updated objects so
// the caller can reflect them in state without a reload. Safe to call every
// load — only writes when a value is missing.
export async function ensureIdentifiers(base44, profile, devices) {
  let p = profile;
  let profChanged = false;
  if (profile && !profile.membership_number) {
    const membership_number = genMembershipNumber();
    try {
      await base44.entities.UserProfile.update(profile.id, { membership_number });
      p = { ...profile, membership_number };
      profChanged = true;
    } catch (_) {}
  }

  let devs = Array.isArray(devices) ? devices : [];
  let devsChanged = false;
  if (devs.length) {
    const updates = [];
    devs = devs.map((d) => {
      if (!d.device_uid) {
        const device_uid = genDeviceUid();
        updates.push(base44.entities.Device.update(d.id, { device_uid }).catch(() => {}));
        devsChanged = true;
        return { ...d, device_uid };
      }
      return d;
    });
    if (updates.length) await Promise.all(updates);
  }

  return { profile: p, devices: devs, changed: profChanged || devsChanged };
}