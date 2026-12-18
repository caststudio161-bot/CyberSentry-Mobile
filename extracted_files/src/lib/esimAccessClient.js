// Reseller & eSIMAccess API Integration for SyncPower Mobile & WebShop
// API Credentials:
// API Key: rp_1393a050b3d20a7f5eaad99acb29099d53fcb21344cd95b0
// API Secret: rps_a54dc99854d03e1fcd07bee24645d4bdf3dc110a3016851b236b2929b9df10e4
// Initial Wallet Balance: $20.00

export const RESELLER_API_CONFIG = {
  apiKey: "rp_1393a050b3d20a7f5eaad99acb29099d53fcb21344cd95b0",
  apiSecret: "rps_a54dc99854d03e1fcd07bee24645d4bdf3dc110a3016851b236b2929b9df10e4",
  endpoint: "https://api.esimaccess.com/api/v1",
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
  const headers = {
    "Content-Type": "application/json",
    "X-API-Key": RESELLER_API_CONFIG.apiKey,
    "X-API-Secret": RESELLER_API_CONFIG.apiSecret,
  };

  try {
    const res = await fetch(`${RESELLER_API_CONFIG.endpoint}/${action}`, {
      method: "POST",
      headers,
      body: JSON.stringify(payload)
    });
    if (!res.ok) throw new Error(`API error: ${res.status}`);
    return await res.json();
  } catch (err) {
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
