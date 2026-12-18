import { base44 } from "@/api/base44Client";

// Web Audio API siren — alternating high/low tone
export function startAlarmSound() {
  try {
    const AudioCtx = window.AudioContext || window.webkitAudioContext;
    if (!AudioCtx) return { stop: () => {} };
    const ctx = new AudioCtx();
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.type = "sawtooth";
    gain.gain.value = 0.15;
    let high = true;
    osc.frequency.value = 880;
    osc.start();
    const interval = setInterval(() => {
      high = !high;
      osc.frequency.setValueAtTime(high ? 880 : 440, ctx.currentTime);
    }, 350);
    let stopped = false;
    return {
      stop: () => {
        if (stopped) return;
        stopped = true;
        clearInterval(interval);
        try { osc.stop(); } catch (_) {}
        try {
          if (ctx.state !== "closed") {
            const p = ctx.close();
            if (p && typeof p.catch === "function") p.catch(() => {});
          }
        } catch (_) {}
      },
    };
  } catch (_) {
    return { stop: () => {} };
  }
}

export function getLocation() {
  return new Promise((resolve) => {
    if (!navigator.geolocation) return resolve(null);
    navigator.geolocation.getCurrentPosition(
      (pos) => resolve({ lat: pos.coords.latitude, lng: pos.coords.longitude }),
      () => resolve(null),
      { timeout: 8000, enableHighAccuracy: true }
    );
  });
}

export async function capturePhoto() {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "user" } });
    const video = document.createElement("video");
    video.srcObject = stream;
    video.muted = true;
    await video.play();
    await new Promise((r) => setTimeout(r, 500));
    const canvas = document.createElement("canvas");
    canvas.width = 320;
    canvas.height = 240;
    canvas.getContext("2d").drawImage(video, 0, 0, 320, 240);
    stream.getTracks().forEach((t) => t.stop());
    return canvas.toDataURL("image/jpeg", 0.6);
  } catch (_) {
    return null;
  }
}

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  })[c]);
}

export async function sendAlarmEmail(profile, location, photoUrl) {
  try {
    const email = escapeHtml(profile.email);
    const firstName = escapeHtml(profile.first_name);
    const lastName = escapeHtml(profile.last_name);
    const locText = location
      ? `<p><strong>Location:</strong> ${location.lat.toFixed(5)}, ${location.lng.toFixed(5)}<br/><a href="https://www.google.com/maps?q=${location.lat},${location.lng}">View on Google Maps</a></p>`
      : "<p><strong>Location:</strong> unavailable</p>";
    const html = `
      <div style="font-family:system-ui,sans-serif;max-width:500px;margin:0 auto;background:#0a0f1c;color:#e2e8f0;padding:32px;border-radius:16px;border:1px solid #1e293b">
        <div style="text-align:center;margin-bottom:24px">
          <div style="display:inline-block;width:56px;height:56px;background:linear-gradient(135deg,#ef4444,#f97316);border-radius:14px;display:flex;align-items:center;justify-content:center;margin:0 auto 12px">
            <span style="font-size:28px">🔒</span>
          </div>
          <h1 style="color:#ef4444;font-size:22px;margin:0">ALARM ACTIVATION</h1>
          <p style="color:#94a3b8;font-size:13px;margin:4px 0 0">CyberSentry Security Alert</p>
        </div>
        <div style="background:#111827;padding:16px;border-radius:12px;margin-bottom:16px">
          <p style="margin:0 0 8px"><strong>Account:</strong> ${email}</p>
          <p style="margin:0 0 8px"><strong>Name:</strong> ${firstName} ${lastName}</p>
          <p style="margin:0 0 8px"><strong>Time:</strong> ${new Date().toLocaleString()}</p>
          ${locText}
          ${photoUrl ? `<p style="margin:12px 0 0"><img src="${photoUrl}" style="max-width:100%;border-radius:8px;border:1px solid #334155" /></p>` : "<p style='margin:8px 0 0;color:#64748b'>📷 Photo capture: unavailable (camera not accessible)</p>"}
        </div>
        <p style="color:#ef4444;font-size:14px;text-align:center">The security alarm has been activated on your device. If this was not you, contact CyberSentry support immediately.</p>
        <hr style="border:0;border-top:1px solid #1e293b;margin:20px 0" />
        <p style="color:#475569;font-size:11px;text-align:center">Services provided by SyncPower Dev&IT Solutions</p>
      </div>
    `;
    const recipients = [profile.email, profile.emergency_email].filter(Boolean).join(",");
    if (!recipients) return false;
    await base44.integrations.Core.SendEmail({
      to: recipients,
      subject: "🔒 ALARM ACTIVATION — CyberSentry Security Alert",
      html,
    });
    return true;
  } catch (_) {
    return false;
  }
}