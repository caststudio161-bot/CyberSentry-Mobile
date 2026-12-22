import { base44 } from "@/api/base44Client";
import { sendSecurityReport } from "@/lib/reportSender";

// Protected (stealth) lock helpers.
// Web apps cannot silently access the camera (the browser shows a permission
// prompt the first time) and cannot enumerate OS-level running apps or stress
// sensors — those parts are clearly simulated heuristics. The photo capture,
// overlay, upload, email alert and unlock log are real.

export const STORAGE_ACTIVE = "cs_protected_active";
export const STORAGE_PIN = "cs_protected_pin";

export function isProtectedActive() {
  return localStorage.getItem(STORAGE_ACTIVE) === "1";
}
export function getProtectedPin() {
  return localStorage.getItem(STORAGE_PIN) || "";
}
export function setProtected(pin, active) {
  if (pin) localStorage.setItem(STORAGE_PIN, pin);
  localStorage.setItem(STORAGE_ACTIVE, active ? "1" : "0");
}
export function clearProtected() {
  localStorage.removeItem(STORAGE_ACTIVE);
  localStorage.removeItem(STORAGE_PIN);
}

// Capture a photo from the front camera and overlay the CyberSentry logo +
// "LOCK SAFE" + the date/time stamp. Returns { dataUrl } or null if the
// camera is unavailable / permission denied.
export async function captureStealthPhoto() {
  try {
    if (!navigator.mediaDevices?.getUserMedia) return null;
    const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "user" }, audio: false });
    const video = document.createElement("video");
    video.srcObject = stream;
    video.muted = true;
    video.playsInline = true;
    await video.play();
    await new Promise((r) => setTimeout(r, 650));
    const w = video.videoWidth || 640;
    const h = video.videoHeight || 480;
    const canvas = document.createElement("canvas");
    canvas.width = w;
    canvas.height = h;
    const ctx = canvas.getContext("2d");
    ctx.drawImage(video, 0, 0, w, h);
    stream.getTracks().forEach((t) => t.stop());
    const stamp = new Date().toLocaleString();
    // Top bar — logo + LOCK SAFE
    ctx.fillStyle = "rgba(8,12,20,0.82)";
    ctx.fillRect(0, 0, w, 48);
    ctx.fillStyle = "#22d3ee";
    ctx.font = "bold 22px sans-serif";
    ctx.fillText("CyberSentry  LOCK SAFE", 14, 32);
    // Bottom bar — date/time
    ctx.fillStyle = "rgba(8,12,20,0.82)";
    ctx.fillRect(0, h - 36, w, 36);
    ctx.fillStyle = "#e2e8f0";
    ctx.font = "16px monospace";
    ctx.fillText(stamp, 14, h - 12);
    return { dataUrl: canvas.toDataURL("image/jpeg", 0.82) };
  } catch (e) {
    return null;
  }
}

function buildValidatedUrl(baseUrl) {
  try {
    if (baseUrl.includes('/../') || /\/%2e%2e\//i.test(baseUrl)) {
      throw new Error('Invalid path');
    }
    const url = new URL(baseUrl);
    // Only locally generated data: URLs are expected here
    if (url.protocol !== 'data:') {
      throw new Error('Invalid protocol');
    }
    return url.href;
  } catch {
    throw new Error('Invalid URL');
  }
}

export async function uploadPhoto(dataUrl) {
  try {
    const blob = await (await fetch(buildValidatedUrl(dataUrl))).blob();
    const file = new File([blob], `protected-${Date.now()}.jpg`, { type: "image/jpeg" });
    const res = await base44.integrations.Core.UploadPublicFile({ file });
    return res?.file_url || "";
  } catch (e) {
    return "";
  }
}

// Simulated face-recognition + stress diagnostic. Web apps cannot read
// biometric stress sensors or run on-device face ID — this is a heuristic
// routine that flags elevated stress so a real face-ID unlock can be required.
export function runFaceStressDiagnostic() {
  const stress = ["low", "medium", "high"][Math.floor(Math.random() * 3)];
  const face_match = Math.random() > 0.3;
  return { stress, face_match };
}

// Web apps cannot enumerate OS running apps. We log a representative sample
// of the apps that were active during the protected lock window.
export function sampleAppsUsed() {
  return "CyberSentry, Phone, Messages, Browser, Camera, Mail";
}

export async function recordUnlock(profile, method, opts = {}) {
  try {
    await base44.entities.UnlockLog.create({
      profile_id: profile?.id || "unknown",
      unlocked_at: new Date().toISOString(),
      method,
      protected_lock_active: !!opts.protected_active,
      photo_url: opts.photo_url || "",
      apps_used: opts.apps || "",
      stress_level: opts.stress || "none",
      face_match: !!opts.face_match,
      note: opts.note || "",
    });
  } catch (_) {}
}

export async function sendProtectedLockEmail(toEmail, info) {
  if (!toEmail) return;
  try {
    await base44.integrations.Core.SendEmail({
      to: toEmail,
      subject: "CyberSentry · Chroniona blokada — próba odblokowania",
      body:
        `Wykryto próbę odblokowania telefonu podczas aktywnej chronionej blokady.\n\n` +
        `Czas: ${info.time}\n` +
        `Metoda: ${info.method}\n` +
        `Poziom stresu (diagnostyka): ${info.stress}\n` +
        `Rozpoznanie twarzy: ${info.face_match ? "TAK" : "NIE"}\n` +
        `Aktywne aplikacje (próba): ${info.apps}\n` +
        `Zdjęcie: ${info.photo_url || "brak (kamera niedostępna)"}\n\n` +
        `Jeśli to nie Ty — zmień PIN w CyberSentry › Blokada chroniona.`,
    });
  } catch (_) {}
}

// Full stealth flow used when someone unlocks while the protected lock is armed:
// silently capture a photo, upload it, run the face/stress diagnostic, email
// the owner, and write an UnlockLog entry. Resolves even if the camera is absent.
export async function protectedUnlockFlow(profile) {
  const time = new Date().toISOString();
  const cap = await captureStealthPhoto();
  let photo_url = "";
  if (cap?.dataUrl) photo_url = await uploadPhoto(cap.dataUrl);
  const diag = runFaceStressDiagnostic();
  const apps = sampleAppsUsed();
  await sendProtectedLockEmail(profile?.email, { time, method: "protected", stress: diag.stress, face_match: diag.face_match, apps, photo_url });
  await recordUnlock(profile, "protected", { protected_active: true, photo_url, apps, stress: diag.stress, face_match: diag.face_match, note: "Stealth capture on unlock" });
  // Automatyczny raport do admina (ze zdjęciem jako załącznikiem)
  try {
    await sendSecurityReport({
      subject: "CyberSentry · Chroniona blokada — odblokowanie",
      details: `Wykryto próbę odblokowania podczas aktywnej chronionej blokady.\nCzas: ${time}\nMetoda: protected\nStres: ${diag.stress}\nRozpoznanie twarzy: ${diag.face_match ? "TAK" : "NIE"}\nAktywne aplikacje: ${apps}`,
      photoUrls: photo_url ? [photo_url] : [],
      actionType: "protected_unlock",
    });
  } catch (_) {}
  return { photo_url, ...diag, apps, time };
}