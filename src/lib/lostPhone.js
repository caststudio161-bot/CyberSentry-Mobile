import { base44 } from "@/api/base44Client";
import { captureStealthPhoto, uploadPhoto } from "@/lib/protectedLock";
import { startAlertSiren } from "@/lib/appSounds";

// Lost-phone helpers. A web app cannot wipe the OS or override the system
// ringer, so "wipe" is app-level (clear local app data + lock + flag) and
// "ring" plays a loud in-app siren while the app is open.

export function getLiveLocation() {
  return new Promise((resolve) => {
    if (!navigator.geolocation) return resolve(null);
    navigator.geolocation.getCurrentPosition(
      (pos) => resolve({ lat: pos.coords.latitude, lng: pos.coords.longitude, accuracy: pos.coords.accuracy }),
      () => resolve(null),
      { enableHighAccuracy: true, timeout: 8000, maximumAge: 0 }
    );
  });
}

// Live-locate the selected device: read GPS, persist coordinates + timestamp
// on the Device, and log a LocationPing so the owner can review the trail.
export async function locateDevice(device, profile) {
  const loc = await getLiveLocation();
  if (!loc) return null;
  try {
    await base44.entities.Device.update(device.id, {
      location_lat: loc.lat,
      location_lng: loc.lng,
      last_located_at: new Date().toISOString(),
    });
  } catch { /* ignore */ }
  try {
    await base44.entities.LocationPing.create({
      member_id: device.id,
      lat: loc.lat,
      lng: loc.lng,
      accuracy: loc.accuracy,
      battery: device.battery_level || 0,
    });
  } catch { /* ignore */ }
  return loc;
}

// Loud in-app siren so the owner can find a nearby misplaced phone. Returns
// a { stop } handle. Works only while the app is open (web cannot ring the
// system ringer, especially when muted).
export function ringDevice() {
  return startAlertSiren();
}

// Remote lock: flag the device + the profile so the lock/alarm screen shows
// on the next launch.
export async function lockDevice(device, profile) {
  try { await base44.entities.Device.update(device.id, { is_locked: true, lost_mode: true }); } catch { /* ignore */ }
  if (profile) {
    try { await base44.entities.UserProfile.update(profile.id, { device_locked: true }); } catch { /* ignore */ }
  }
}

// Binding between this browser and the Device record it represents. Browser
// storage is local, so a wipe can only be executed by the browser that is
// bound to the targeted Device record.
const LOCAL_DEVICE_KEY = "cs_local_device_id";

export function bindLocalDevice(deviceId) {
  try { if (deviceId) localStorage.setItem(LOCAL_DEVICE_KEY, deviceId); } catch { /* ignore */ }
}

export function getLocalDeviceId() {
  try { return localStorage.getItem(LOCAL_DEVICE_KEY) || ""; } catch { return ""; }
}

// Erase everything this browser holds for the app (all local/session storage,
// caches) and revoke the locally retained session token.
async function eraseLocalAppData() {
  try { await base44.auth.logout(); } catch { /* ignore */ }
  try { localStorage.clear(); } catch { /* ignore */ }
  try { sessionStorage.clear(); } catch { /* ignore */ }
  try {
    if (typeof caches !== "undefined") {
      const keys = await caches.keys();
      await Promise.all(keys.map((k) => caches.delete(k)));
    }
  } catch { /* ignore */ }
}

// Executes a pending wipe on the device that is bound to this browser. Must be
// called by the target device (next launch / live update). Returns true when
// local data was erased and the session revoked.
export async function applyPendingWipe(profile, deviceRecord) {
  const localId = getLocalDeviceId();
  if (!localId || !profile) return false;
  let d = deviceRecord && deviceRecord.id === localId ? deviceRecord : null;
  try { if (!d) d = await base44.entities.Device.get(localId); } catch { return false; }
  if (!d || d.profile_id !== profile.id || !d.wipe_requested) return false;
  // Acknowledge while the session is still valid, then erase.
  try { await base44.entities.Device.update(d.id, { wipe_requested: false, lost_mode: true, is_locked: true }); } catch { /* ignore */ }
  await eraseLocalAppData();
  return true;
}

// App-level wipe: flag the selected device so that it erases its own local
// app data and session on next launch (or immediately if it is open), then
// lock. Local data is erased here only when the selected device is the one
// bound to this browser. The OS itself is not wiped (web cannot do that).
// Returns { executedLocally } so callers can report accurately.
export async function wipeDevice(device, profile) {
  try { await base44.entities.Device.update(device.id, { wipe_requested: true, lost_mode: true, is_locked: true }); } catch { /* ignore */ }
  if (profile) {
    try { await base44.entities.UserProfile.update(profile.id, { device_locked: true }); } catch { /* ignore */ }
  }
  if (device.id && device.id === getLocalDeviceId()) {
    const executedLocally = await applyPendingWipe(profile, { ...device, wipe_requested: true });
    return { executedLocally };
  }
  return { executedLocally: false };
}

// One-time monitoring capture: front-camera photo + short audio snippet,
// uploaded to public storage so the owner can see/hear the phone's
// surroundings. Requires camera/microphone permission and the app open.
export async function captureOnce() {
  let photo_url = "";
  let audio_url = "";
  try {
    const cap = await captureStealthPhoto();
    if (cap?.dataUrl) photo_url = await uploadPhoto(cap.dataUrl);
  } catch { /* ignore */ }
  try {
    if (navigator.mediaDevices?.getUserMedia) {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const mr = new MediaRecorder(stream);
      const chunks = [];
      mr.ondataavailable = (e) => { if (e.data.size) chunks.push(e.data); };
      audio_url = await new Promise((resolve) => {
        mr.onstop = async () => {
          stream.getTracks().forEach((t) => t.stop());
          try {
            const blob = new Blob(chunks, { type: mr.mimeType || "audio/webm" });
            const file = new File([blob], `lost-audio-${Date.now()}.webm`, { type: blob.type });
            const r = await base44.integrations.Core.UploadPublicFile({ file });
            resolve(r?.file_url || "");
          } catch { resolve(""); }
        };
        mr.start();
        setTimeout(() => { try { mr.stop(); } catch { /* ignore */ } }, 3000);
      });
    }
  } catch { /* ignore */ }
  return { photo_url, audio_url };
}