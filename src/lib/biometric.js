// Biometric (fingerprint) app unlock via the WebAuthn platform authenticator.
// This unlocks the app locally using the device biometric — it does not
// authenticate against the Base44 server (server login stays email/password).
const KEY = "cs_biometric_enabled";

export function biometricEnabled() {
  try { return localStorage.getItem(KEY) === "1"; } catch { return false; }
}
export function setBiometricEnabled(v) {
  try { localStorage.setItem(KEY, v ? "1" : "0"); } catch { /* ignore */ }
}

export async function isBiometricAvailable() {
  try {
    if (!window.PublicKeyCredential || !window.PublicKeyCredential.isUserVerifyingPlatformAuthenticatorAvailable) return false;
    return await window.PublicKeyCredential.isUserVerifyingPlatformAuthenticatorAvailable();
  } catch { return false; }
}

// Prompt the platform biometric. Resolves true on successful verification.
export async function biometricUnlock() {
  try {
    if (!window.PublicKeyCredential || !navigator.credentials?.get) return false;
    const challenge = new Uint8Array(32);
    crypto.getRandomValues(challenge);
    const cred = await navigator.credentials.get({
      publicKey: {
        challenge,
        timeout: 60000,
        userVerification: "required",
      },
    });
    return !!cred;
  } catch { return false; }
}