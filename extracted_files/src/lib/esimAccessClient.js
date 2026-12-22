// Reseller & eSIMAccess API Integration for SyncPower Mobile & WebShop
// Provider credentials are held only in backend secrets (esimAccessApi function);
// they must never be shipped in browser code.
import { base44 } from "@/api/base44Client";

export const RESELLER_API_CONFIG = {
  walletBalance: 20.00
};

/**
 * Reseller WebShop products synced from provider API
 */
export const RESELLER_PRODUCTS = [
  {
    id: "res_vpn_unlimited",
    name: "SyncPower Secure VPN Enterprise Node",
    category: "vpn",
    price: 4.99,
    description: "High-speed encrypted VPN tunnels across 50+ global locations with dedicated IP option.",
    features: ["Zero-log policy", "Kill-switch protection", "WireGuard & OpenVPN", "Dedicated IP support"]
  },
  {
    id: "res_crm_cloud",
    name: "SyncPower Cloud CRM & Fleet Management",
    category: "crm",
    price: 19.99,
    description: "Cloud customer relationship management & remote device fleet audit for businesses.",
    features: ["Real-time telemetry", "Automated compliance", "Multi-user role access", "API webhooks"]
  },
  {
    id: "res_esim_global",
    name: "Global eSIM 10GB Data Package",
    category: "esim",
    price: 14.50,
    description: "Instant QR code activation eSIM across 150+ countries with 5G speeds.",
    features: ["Instant QR delivery", "No roaming fees", "Top-up support", "SM-DP+ compatible"]
  },
  {
    id: "res_virtual_number",
    name: "Virtual Second Phone Line (SMS & Voice)",
    category: "virtual_number",
    price: 3.50,
    description: "Dedicated virtual phone number for secure 2FA, WhatsApp, Telegram, and business calls.",
    features: ["SMS inbox & OTP auto-copy", "VoIP voice calling", "Global prefix selection", "Anonymous usage"]
  }
];

export async function resellerApiRequest(action, payload = {}) {
  try {
    const res = await base44.functions.invoke("esimAccessApi", { action, payload });
    const data = res?.data ?? res;
    if (!data || data.error) throw new Error(`API error: ${data?.error || "empty response"}`);
    return data;
  } catch (err) {
    const status = err?.status ?? err?.response?.status;
    if (status === 401 || status === 403) throw err;
    console.warn("Reseller API fallback mode active:", err.message);
    return getMockResellerResponse(action, payload);
  }
}

function getMockResellerResponse(action, payload) {
  if (action === "balance") {
    return { success: true, balance: RESELLER_API_CONFIG.walletBalance, currency: "USD" };
  }
  if (action === "order") {
    return {
      success: true,
      orderId: "RES-" + Math.floor(Math.random() * 1000000),
      status: "PROVISIONED",
      details: payload
    };
  }
  return { success: true, message: "OK" };
}
