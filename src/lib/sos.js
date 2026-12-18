import { base44 } from "@/api/base44Client";
import { showNotification } from "@/lib/notify";
import { captureStealthPhoto, uploadPhoto } from "@/lib/protectedLock";
import { sendSecurityReport } from "@/lib/reportSender";

// Parent-alert gate (parent can disable SOS email notifications).
export function parentAlertEnabled() {
  return localStorage.getItem("cs_parent_alert_on") !== "0";
}

export function getChildMemberId() {
  return localStorage.getItem("cs_child_member_id") || "";
}

function getLocation() {
  return new Promise((resolve) => {
    if (!navigator.geolocation) return resolve(null);
    navigator.geolocation.getCurrentPosition(
      (pos) => resolve({ lat: pos.coords.latitude, lng: pos.coords.longitude, accuracy: pos.coords.accuracy }),
      () => resolve(null),
      { enableHighAccuracy: true, timeout: 8000, maximumAge: 0 }
    );
  });
}

// Short audio snippet (3s) from the microphone, uploaded to public storage.
async function captureAudio() {
  try {
    if (!navigator.mediaDevices?.getUserMedia) return "";
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
    const mr = new MediaRecorder(stream);
    const chunks = [];
    mr.ondataavailable = (e) => { if (e.data.size) chunks.push(e.data); };
    return await new Promise((resolve) => {
      mr.onstop = async () => {
        stream.getTracks().forEach((t) => t.stop());
        try {
          const blob = new Blob(chunks, { type: mr.mimeType || "audio/webm" });
          const file = new File([blob], `sos-audio-${Date.now()}.webm`, { type: blob.type });
          const r = await base44.integrations.Core.UploadPublicFile({ file });
          resolve(r?.file_url || "");
        } catch (_) { resolve(""); }
      };
      mr.start();
      setTimeout(() => { try { mr.stop(); } catch (_) {} }, 3000);
    });
  } catch (_) { return ""; }
}

// Triggered by the child's SOS button: captures location + front-camera photo +
// short audio, creates a SosAlert, emails the parent and shows a notification.
export async function triggerSos(profile, member) {
  const loc = await getLocation();
  let photo_url = "";
  try {
    const cap = await captureStealthPhoto();
    if (cap?.dataUrl) photo_url = await uploadPhoto(cap.dataUrl);
  } catch (_) {}
  const audio_url = await captureAudio();
  let alert = null;
  try {
    alert = await base44.entities.SosAlert.create({
      profile_id: profile?.id || "unknown",
      member_id: member?.id || getChildMemberId() || "",
      triggered_at: new Date().toISOString(),
      lat: loc?.lat || 0,
      lng: loc?.lng || 0,
      accuracy: loc?.accuracy || 0,
      photo_url,
      audio_url,
      status: "active",
      note: member ? `SOS od dziecka: ${member.name}` : "SOS — dziecko w zagrożeniu",
    });
  } catch (_) {}
  try {
    if (parentAlertEnabled() && profile?.email) {
      await base44.integrations.Core.SendEmail({
        to: profile.email,
        subject: "CyberSentry · SOS — dziecko w zagrożeniu",
        body:
          `Dziecko uruchomiło alarm SOS.\n\n` +
          `Czas: ${new Date().toLocaleString()}\n` +
          `Lokalizacja: ${loc ? `${loc.lat}, ${loc.lng} (±${Math.round(loc.accuracy)}m)` : "niedostępna"}\n` +
          `Mapa: ${loc ? `https://www.openstreetmap.org/?mlat=${loc.lat}&mlon=${loc.lng}#map=17/${loc.lat}/${loc.lng}` : "—"}\n` +
          `Zdjęcie: ${photo_url || "brak (kamera niedostępna)"}\n` +
          `Audio: ${audio_url || "brak (mikrofon niedostępny)"}\n\n` +
          `Otwórz CyberSentry › Family Safe, aby reagować.`,
      });
    }
  } catch (_) {}
  try { showNotification("CyberSentry · SOS dziecka", { body: "Dziecko uruchomiło alarm SOS — sprawdź lokalizację, kamerę i mikrofon." }); } catch (_) {}
  // Automatyczny raport do admina (ze zdjęciem jako załącznikiem)
  try {
    await sendSecurityReport({
      subject: "CyberSentry · SOS — alarm dziecka",
      details: `SOS od dziecka.\nCzas: ${new Date().toLocaleString()}\nLokalizacja: ${loc ? `${loc.lat}, ${loc.lng} (±${Math.round(loc.accuracy)}m)` : "niedostępna"}\nAudio: ${audio_url || "brak"}\nAlert ID: ${alert?.id || "—"}`,
      photoUrls: photo_url ? [photo_url] : [],
      actionType: "sos_alert",
    });
  } catch (_) {}
  return alert;
}