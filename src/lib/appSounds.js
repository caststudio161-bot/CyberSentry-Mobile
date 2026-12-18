// Pleasant in-app sounds for CyberSentry — pure WebAudio synth, no files.
// connect: warm two-tone chime (VPN / call connected)
// sms: soft double pulse
// notification: bright triad chime
// alert: urgent alarm siren loop (returns a { stop } handle)
// Security features work offline — these sounds need no network.

const KEY = "cs_sounds_enabled";

export function soundsEnabled() {
  try { return localStorage.getItem(KEY) !== "0"; } catch { return true; }
}
export function setSoundsEnabled(v) {
  try { localStorage.setItem(KEY, v ? "1" : "0"); } catch { /* ignore */ }
}

let ctx = null;
function ac() {
  if (!ctx) {
    const A = window.AudioContext || window.webkitAudioContext;
    if (A) ctx = new A();
  }
  if (ctx && ctx.state === "suspended") ctx.resume();
  return ctx;
}

function tone(freq, type, dur, gain, t0 = 0) {
  const c = ac();
  if (!c) return;
  const osc = c.createOscillator();
  const g = c.createGain();
  osc.type = type;
  osc.frequency.setValueAtTime(freq, c.currentTime + t0);
  g.gain.setValueAtTime(0.0001, c.currentTime + t0);
  g.gain.exponentialRampToValueAtTime(gain, c.currentTime + t0 + 0.02);
  g.gain.exponentialRampToValueAtTime(0.0001, c.currentTime + t0 + dur);
  osc.connect(g);
  g.connect(c.destination);
  osc.start(c.currentTime + t0);
  osc.stop(c.currentTime + t0 + dur + 0.03);
}

export function playAppSound(type) {
  if (!soundsEnabled()) return null;
  try {
    if (type === "connect") {
      tone(660, "sine", 0.18, 0.12, 0);
      tone(990, "sine", 0.24, 0.12, 0.12);
    } else if (type === "sms") {
      tone(880, "sine", 0.1, 0.1, 0);
      tone(880, "sine", 0.1, 0.1, 0.18);
    } else if (type === "notification") {
      tone(784, "sine", 0.14, 0.1, 0);
      tone(1047, "sine", 0.14, 0.1, 0.1);
      tone(1319, "sine", 0.22, 0.1, 0.2);
    } else if (type === "alert") {
      return startAlertSiren();
    }
  } catch { /* audio unavailable */ }
  return null;
}

// Urgent alternating siren for the alarm lock screen. Returns { stop }.
export function startAlertSiren() {
  if (!soundsEnabled()) return { stop() {} };
  const c = ac();
  if (!c) return { stop() {} };
  let high = true;
  let stopped = false;
  const osc = c.createOscillator();
  const g = c.createGain();
  osc.type = "sawtooth";
  osc.frequency.value = 880;
  g.gain.value = 0.18;
  osc.connect(g);
  g.connect(c.destination);
  osc.start();
  const iv = setInterval(() => {
    high = !high;
    try { osc.frequency.setValueAtTime(high ? 880 : 440, c.currentTime); } catch { /* ignore */ }
  }, 350);
  return {
    stop() {
      if (stopped) return;
      stopped = true;
      clearInterval(iv);
      try { osc.stop(); } catch { /* ignore */ }
    },
  };
}