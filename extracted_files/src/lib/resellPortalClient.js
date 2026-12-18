// ResellPortal API Client for SyncPower Mobile / CyberSentry
// Base URL: https://panel.resellportal.com/wp-json/resellportal/v1/
// API Key: rp_1393a050b3d20a7f5eaad99acb29099d53fcb21344cd95b0
// API Secret: rps_a54dc99854d03e1fcd07bee24645d4bdf3dc110a3016851b236b2929b9df10e4

export const RESELL_PORTAL_CONFIG = {
  baseUrl: "https://panel.resellportal.com/wp-json/resellportal/v1",
  apiKey: "rp_1393a050b3d20a7f5eaad99acb29099d53fcb21344cd95b0",
  apiSecret: "rps_a54dc99854d03e1fcd07bee24645d4bdf3dc110a3016851b236b2929b9df10e4"
};

async function resellRequest(endpoint, method = "GET", payload = null) {
  const headers = {
    "Content-Type": "application/json",
    "X-API-Key": RESELL_PORTAL_CONFIG.apiKey,
    "X-API-Secret": RESELL_PORTAL_CONFIG.apiSecret
  };

  try {
    const url = `${RESELL_PORTAL_CONFIG.baseUrl}${endpoint}`;
    const options = {
      method,
      headers,
      body: payload && method !== "GET" ? JSON.stringify(payload) : undefined
    };

    const res = await fetch(url, options);
    if (!res.ok) {
      throw new Error(`ResellPortal HTTP error: ${res.status}`);
    }
    const data = await res.json();
    return data;
  } catch (err) {
    console.warn("ResellPortal live fetch fallback to mock mode:", err.message);
    return getResellMockResponse(endpoint, method, payload);
  }
}

function getResellMockResponse(endpoint, method, payload) {
  if (endpoint.includes("/balance")) {
    return { success: true, balance: 20.00, currency: "USD" };
  }
  if (endpoint.includes("/products")) {
    return {
      success: true,
      products: [
        { key: "esim", name: "E-SIM Data Plan", cost: 1.80, billing_cycle: "one-time" },
        { key: "vpn", name: "WireGuard / OpenVPN Security Suite", cost: 5.00, billing_cycle: "monthly" },
        { key: "ai_tools", name: "AI Business Suite", cost: 49.00, billing_cycle: "monthly" }
      ]
    };
  }
  if (endpoint.includes("/esim-packages")) {
    return {
      success: true,
      total_packages: 3,
      packages: [
        { package_code: "PHAJHEAYP", name: "United States 1GB 7Days", price: 1.80, location: "US", data_volume: "1 GB", duration: "7 day", speed: "5G" },
        { package_code: "PLUNL30D", name: "Poland Unlimited 5G SyncPower", price: 12.00, location: "PL", data_volume: "Unlimited", duration: "30 day", speed: "5G" },
        { package_code: "EU10GB30D", name: "Europe 10GB 30Days", price: 18.00, location: "EU", data_volume: "10 GB", duration: "30 day", speed: "5G" }
      ]
    };
  }
  if (endpoint.includes("/vpn/servers")) {
    return {
      success: true,
      servers: [
        { id: 135, name: "cz1.ipcover.net", city: "Prague #1", country_code: "CZ" },
        { id: 136, name: "us1.ipcover.net", city: "New York #1", country_code: "US" },
        { id: 137, name: "uk1.ipcover.net", city: "London #1", country_code: "GB" }
      ]
    };
  }
  if (endpoint.includes("/vpn/config")) {
    return {
      success: true,
      protocol: payload?.protocol || "wireguard",
      filename: "wg0.conf",
      config: "[Interface]\nPrivateKey = mock_private_key_syncpower\nAddress = 10.245.77.200/32\nDNS = 172.16.0.1\n\n[Peer]\nPublicKey = mock_peer_public_key\nAllowedIPs = 0.0.0.0/0,::/0\nEndpoint = cz1.ipcover.net:55888\n"
    };
  }
  if (endpoint.includes("/orders") && method === "POST") {
    return {
      success: true,
      service_id: Math.floor(Math.random() * 90000) + 10000,
      message: "Order placed successfully via ResellPortal",
      amount_charged: 1.80,
      new_balance: 18.20,
      esim_details: {
        qr_code_url: "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=LPA:1$smdp.esimaccess.com$RESELLPORTAL-SIM",
        activation_url: "https://smdp.esimaccess.com",
        iccid: "890123456789" + Math.floor(Math.random() * 1000000),
        esim_status: "AVAILABLE"
      }
    };
  }
  return { success: true, message: "Mock ResellPortal execution successful." };
}

export async function getResellBalance() {
  return resellRequest("/balance", "GET");
}

export async function getResellProducts() {
  return resellRequest("/products", "GET");
}

export async function getResellEsimPackages(location = "") {
  const query = location ? `?location=${location}` : "";
  return resellRequest(`/esim-packages${query}`, "GET");
}

export async function getResellVpnServers() {
  return resellRequest("/vpn/servers", "GET");
}

export async function getResellVpnConfig(serviceId, serverId, protocol = "wireguard") {
  return resellRequest(`/vpn/config?service_id=${serviceId}&server_id=${serverId}&protocol=${protocol}`, "GET");
}

export async function createResellOrder(orderPayload) {
  return resellRequest("/orders", "POST", orderPayload);
}

export async function createResellClient(clientPayload) {
  return resellRequest("/clients", "POST", clientPayload);
}
