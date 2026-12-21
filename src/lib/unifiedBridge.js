// Unified Web <-> Android Connection Bridge for SyncPower CyberSentry
// Shares plan normalization, URLs, account comparison, and payout config schema with Android's WebBridgeSyncEngine.kt

export const WEB_SHARED_URL = "https://cybersentry.ai.studio";
export const WEB_DEV_URL = "https://ais-dev-eifado5ojf6k7kvdw3r3ek-70835068607.europe-west2.run.app";
export const ANDROID_PACKAGE_ID = "com.aistudio.cybersentry.kxvqpm";
export const ANDROID_FIREBASE_PROJECT = "gen-lang-client-0362450563";
export const WEB_FIREBASE_PROJECT = "gen-lang-client-0362450563";
export const UNIFIED_ADMIN_EMAIL = "skolawa8@gmail.com";
export const SUPPORT_EMAIL = "skolawa8@gmail.com";
export const SCHEMA_VERSION = "unified-v1";
const PAYOUT_STORAGE_KEY = "cs_unified_admin_payout_config_v1";

export function normalizeTier(raw) {
  const value = String(raw || "").trim().toUpperCase();
  if (value === "PRO" || value === "PREMIUM") return "PRO";
  if (value === "ULTIMATE" || value === "PRO ULTIMATE") return "ULTIMATE";
  if (value === "BUSINESS" || value === "ENTERPRISE") return "BUSINESS";
  return "FREE";
}

export function isUnifiedAdminEmail(email) {
  return String(email || "").trim().toLowerCase() === UNIFIED_ADMIN_EMAIL.toLowerCase();
}

export function loadUnifiedPayoutConfig() {
  try {
    const raw = localStorage.getItem(PAYOUT_STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      return {
        paypalPayoutEmail: parsed.paypalPayoutEmail || SUPPORT_EMAIL,
        paypalSynced: Boolean(parsed.paypalSynced ?? true),
        googlePayMerchantId: parsed.googlePayMerchantId || "",
        googlePaySynced: Boolean(parsed.googlePaySynced ?? false),
        bankAccountHolder: parsed.bankAccountHolder || "",
        bankName: parsed.bankName || "",
        bankAccountMasked: parsed.bankAccountMasked || "",
        payoutCardLabel: parsed.payoutCardLabel || "",
        autoRouteAllSubscriptionsToPayPal: Boolean(parsed.autoRouteAllSubscriptionsToPayPal ?? true),
        updatedAt: parsed.updatedAt || "",
      };
    }
  } catch (_) {}
  return {
    paypalPayoutEmail: SUPPORT_EMAIL,
    paypalSynced: true,
    googlePayMerchantId: "",
    googlePaySynced: false,
    bankAccountHolder: "",
    bankName: "",
    bankAccountMasked: "",
    payoutCardLabel: "",
    autoRouteAllSubscriptionsToPayPal: true,
    updatedAt: "",
  };
}

export function saveUnifiedPayoutConfig(config) {
  const safe = {
    paypalPayoutEmail: String(config.paypalPayoutEmail || SUPPORT_EMAIL).trim().slice(0, 160),
    paypalSynced: Boolean(config.paypalSynced),
    googlePayMerchantId: String(config.googlePayMerchantId || "").trim().slice(0, 120),
    googlePaySynced: Boolean(config.googlePaySynced),
    bankAccountHolder: String(config.bankAccountHolder || "").trim().slice(0, 120),
    bankName: String(config.bankName || "").trim().slice(0, 100),
    bankAccountMasked: String(config.bankAccountMasked || "").trim().slice(0, 40),
    payoutCardLabel: String(config.payoutCardLabel || "").trim().slice(0, 60),
    autoRouteAllSubscriptionsToPayPal: Boolean(config.autoRouteAllSubscriptionsToPayPal),
    updatedAt: new Date().toISOString(),
  };
  try {
    localStorage.setItem(PAYOUT_STORAGE_KEY, JSON.stringify(safe));
  } catch (_) {}
  return safe;
}

export async function computeAccountSyncCodeAsync(uid, email) {
  const cleanUid = String(uid || "").trim();
  const cleanEmail = String(email || "").trim().toLowerCase();
  if (!cleanUid && !cleanEmail) return "";
  const input = new TextEncoder().encode(`${SCHEMA_VERSION}:${cleanUid}:${cleanEmail}`);
  if (typeof crypto !== "undefined" && crypto.subtle) {
    const hashBuf = await crypto.subtle.digest("SHA-256", input);
    const bytes = new Uint8Array(hashBuf);
    let hex = "";
    for (let i = 0; i < 6; i++) {
      hex += bytes[i].toString(16).padStart(2, "0").toUpperCase();
    }
    return `CS-${hex.slice(0, 4)}-${hex.slice(4, 8)}-${hex.slice(8, 12)}`;
  }
  return "";
}

export function buildWebSnapshot(profile, devicesCount = 0, payoutConfig = null, accountSyncCode = "") {
  const email = String(profile?.email || "").trim().toLowerCase();
  const isAdmin = isUnifiedAdminEmail(email);
  const tier = normalizeTier(profile?.package_tier);
  const maxDevicesMap = { FREE: 2, PRO: 5, ULTIMATE: 10, BUSINESS: 50 };
  const fullName = [profile?.first_name, profile?.last_name].filter(Boolean).join(" ").trim();
  const snapshot = {
    schemaVersion: SCHEMA_VERSION,
    platform: "WEB",
    androidPackageId: ANDROID_PACKAGE_ID,
    webSharedUrl: WEB_SHARED_URL,
    webDevUrl: WEB_DEV_URL,
    email,
    uid: String(profile?.id || ""),
    accountSyncCode: String(accountSyncCode || ""),
    planTier: tier,
    currency: "GBP",
    maxDevices: maxDevicesMap[tier] || 2,
    devicesCount: Number(devicesCount || 0),
    billingFullName: fullName,
    billingCountry: profile?.country || "United Kingdom",
    paymentProvider: String(profile?.preferred_payment || "PAYPAL").toUpperCase(),
    isAdmin,
    exportedAtIso: new Date().toISOString(),
  };
  if (isAdmin) {
    const payout = payoutConfig || loadUnifiedPayoutConfig();
    snapshot.adminEmail = UNIFIED_ADMIN_EMAIL;
    snapshot.payoutConfig = {
      paypalPayoutEmail: payout.paypalPayoutEmail,
      googlePayMerchantId: payout.googlePayMerchantId,
      bankAccountMasked: payout.bankAccountMasked,
      autoRouteAllSubscriptionsToPayPal: payout.autoRouteAllSubscriptionsToPayPal,
    };
  }
  return snapshot;
}

export function parseUnifiedSnapshot(rawJson) {
  const trimmed = String(rawJson || "").trim();
  if (!trimmed.startsWith("{")) {
    throw new Error("Invalid JSON snapshot format");
  }
  const obj = JSON.parse(trimmed);
  const payout = obj.payoutConfig || {};
  const tier = normalizeTier(obj.planTier || obj.package_tier || "FREE");
  const email = String(obj.email || "").trim().toLowerCase();
  const verifiedAdmin = isUnifiedAdminEmail(email);
  return {
    platform: String(obj.platform || "ANDROID").toUpperCase(),
    email,
    uid: String(obj.uid || "").trim(),
    accountSyncCode: String(obj.accountSyncCode || "").trim(),
    planTier: tier,
    maxDevices: Number(obj.maxDevices || 2),
    devicesCount: Number(obj.devicesCount || 0),
    billingFullName: String(obj.billingFullName || ""),
    billingCountry: String(obj.billingCountry || "United Kingdom"),
    payoutPayPalEmail: verifiedAdmin ? String(payout.paypalPayoutEmail || obj.payoutPayPalEmail || "") : "",
    autoRouteToPayPal: verifiedAdmin ? Boolean(payout.autoRouteAllSubscriptionsToPayPal ?? obj.autoRouteToPayPal ?? true) : false,
    isAdmin: verifiedAdmin,
  };
}

export function compareAccountSnapshots(webSnap, androidSnap) {
  const emailMatch = Boolean(webSnap.email) && webSnap.email.toLowerCase() === androidSnap.email.toLowerCase();
  const uidMatch = !webSnap.uid || !androidSnap.uid || webSnap.uid.trim() === androidSnap.uid.trim();
  const isSameAccount = emailMatch && uidMatch;
  const codeMatch = Boolean(webSnap.accountSyncCode) && webSnap.accountSyncCode === androidSnap.accountSyncCode;
  const webTier = normalizeTier(webSnap.planTier);
  const androidTier = normalizeTier(androidSnap.planTier);
  const tierMatch = webTier === androidTier;
  const devicesMatch = Number(webSnap.devicesCount) === Number(androidSnap.devicesCount);
  const billingMatch =
    String(webSnap.billingCountry || "United Kingdom").toLowerCase() ===
      String(androidSnap.billingCountry || "United Kingdom").toLowerCase() &&
    ((!webSnap.billingFullName && !androidSnap.billingFullName) ||
      String(webSnap.billingFullName || "").toLowerCase() === String(androidSnap.billingFullName || "").toLowerCase());
  const adminMatch = Boolean(webSnap.isAdmin) === Boolean(androidSnap.isAdmin);

  const rows = [
    { field: "Account Email", web: webSnap.email || "—", android: androidSnap.email || "—", matched: emailMatch },
    { field: "Individual Account Code", web: webSnap.accountSyncCode || "—", android: androidSnap.accountSyncCode || "—", matched: codeMatch },
    { field: "Unified Plan Tier", web: `${webTier} (${webSnap.maxDevices} dev)`, android: `${androidTier} (${androidSnap.maxDevices} dev)`, matched: tierMatch },
    { field: "Protected Devices", web: String(webSnap.devicesCount), android: String(androidSnap.devicesCount), matched: devicesMatch },
    { field: "Billing Profile", web: `${webSnap.billingFullName || "—"} (${webSnap.billingCountry})`, android: `${androidSnap.billingFullName || "—"} (${androidSnap.billingCountry})`, matched: billingMatch },
    { field: "Account Role", web: webSnap.isAdmin ? "ADMIN" : "USER", android: androidSnap.isAdmin ? "ADMIN" : "USER", matched: adminMatch },
  ];
  if (webSnap.isAdmin && androidSnap.isAdmin) {
    const webPay = webSnap.payoutConfig?.paypalPayoutEmail || "";
    const webRoute = Boolean(webSnap.payoutConfig?.autoRouteAllSubscriptionsToPayPal ?? true);
    const payoutMatch =
      webPay.toLowerCase() === String(androidSnap.payoutPayPalEmail || "").toLowerCase() &&
      webRoute === Boolean(androidSnap.autoRouteToPayPal);
    rows.push({
      field: "Admin Payout Route",
      web: `${webPay || "—"} (${webRoute ? "ON" : "OFF"})`,
      android: `${androidSnap.payoutPayPalEmail || "—"} (${androidSnap.autoRouteToPayPal ? "ON" : "OFF"})`,
      matched: payoutMatch,
    });
  }
  const matchedCount = rows.filter((r) => r.matched).length;
  return {
    rows,
    matchedCount,
    totalCount: rows.length,
    isSameAccount,
    isFullySynced: isSameAccount && matchedCount === rows.length,
  };
}
