// Web Audio synthesizer for SyncPower Mobile — DTMF tones, ringtones, UI beeps.
// No external audio files; oscillators generated on demand after first user interaction.

class AudioBeepGenerator {
  constructor() {
    this.ctx = null;
    this.sirenInterval = null;
    this.ringInterval = null;
    this.ringbackInterval = null;
    this.hapticInterval = null;
  }

  init() {
    if (!this.ctx) {
      const AudioContextClass = window.AudioContext || window.webkitAudioContext;
      if (AudioContextClass) this.ctx = new AudioContextClass();
    }
    if (this.ctx && this.ctx.state === "suspended") this.ctx.resume();
  }

  playTone(freq, type = "sine", duration = 0.15, gainVal = 0.08) {
    try {
      this.init();
      if (!this.ctx) return;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = type;
      osc.frequency.setValueAtTime(freq, this.ctx.currentTime);
      gain.gain.setValueAtTime(gainVal, this.ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.0001, this.ctx.currentTime + duration);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start();
      osc.stop(this.ctx.currentTime + duration);
    } catch (e) {
      /* audio unavailable */
    }
  }

  playDtmf(key) {
    const freqs = {
      "1": [697, 1209], "2": [697, 1336], "3": [697, 1477],
      "4": [770, 1209], "5": [770, 1336], "6": [770, 1477],
      "7": [852, 1209], "8": [852, 1336], "9": [852, 1477],
      "*": [941, 1209], "0": [941, 1336], "#": [941, 1477],
    };
    const pair = freqs[key] || [800, 1200];
    this.playTone(pair[0], "sine", 0.12, 0.05);
    this.playTone(pair[1], "sine", 0.12, 0.05);
  }

  startRingtone() {
    this.stopRingtone();
    this.init();
    if (!this.ctx) return;
    this.ringInterval = window.setInterval(() => {
      this.playTone(440, "sine", 0.4, 0.15);
      setTimeout(() => this.playTone(480, "sine", 0.4, 0.15), 100);
    }, 2000);
  }

  stopRingtone() {
    if (this.ringInterval) {
      clearInterval(this.ringInterval);
      this.ringInterval = null;
    }
  }

  startSiren() {
    this.stopSiren();
    this.init();
    if (!this.ctx) return;
    let high = false;
    this.sirenInterval = window.setInterval(() => {
      high = !high;
      this.playTone(high ? 950 : 600, "sawtooth", 0.28, 0.25);
    }, 300);
  }

  stopSiren() {
    if (this.sirenInterval) {
      clearInterval(this.sirenInterval);
      this.sirenInterval = null;
    }
  }

  // Ringback tone (SIP 180 Ringing) heard by the caller while an outgoing
  // session is being set up. US-style 440/480 dual-tone burst, 2s on / 4s off.
  startRingback() {
    this.stopRingback();
    this.init();
    if (!this.ctx) return;
    const burst = () => {
      this.playTone(440, "sine", 1.8, 0.12);
      this.playTone(480, "sine", 1.8, 0.12);
    };
    burst();
    this.ringbackInterval = window.setInterval(burst, 6000);
  }

  stopRingback() {
    if (this.ringbackInterval) {
      clearInterval(this.ringbackInterval);
      this.ringbackInterval = null;
    }
  }

  // Modern notification chime for incoming SMS on the second line.
  notificationChime() {
    this.playTone(880, "sine", 0.12, 0.08);
    setTimeout(() => this.playTone(1320, "sine", 0.18, 0.08), 120);
  }

  // Distinct in-app ringtone for incoming calls on the second line
  // (higher pitch, faster cadence than the main SIM ringtone).
  startRingtoneSecondLine() {
    this.stopRingtone();
    this.init();
    if (!this.ctx) return;
    this.ringInterval = window.setInterval(() => {
      this.playTone(660, "sine", 0.3, 0.14);
      setTimeout(() => this.playTone(990, "sine", 0.3, 0.14), 250);
    }, 1500);
  }

  // Haptics (Vibration API — no-op on unsupported devices)
  vibrate(pattern) {
    try {
      if (navigator.vibrate) navigator.vibrate(pattern);
    } catch (e) { /* unsupported */ }
  }

  // Short double pulse for SMS / push notifications.
  hapticSms() {
    this.vibrate([0, 40, 60, 40]);
  }

  // Continuous pulsing vibration for incoming calls.
  hapticIncomingCall() {
    this.stopHapticCall();
    this.vibrate([0, 400, 200, 400]);
    this.hapticInterval = window.setInterval(() => this.vibrate([0, 400, 200, 400]), 1200);
  }

  stopHapticCall() {
    if (this.hapticInterval) {
      clearInterval(this.hapticInterval);
      this.hapticInterval = null;
    }
    try { if (navigator.vibrate) navigator.vibrate(0); } catch (e) {}
  }
}

export const audioSynth = new AudioBeepGenerator();