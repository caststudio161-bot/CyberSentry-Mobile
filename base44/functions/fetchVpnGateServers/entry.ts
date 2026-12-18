import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';

// Fetch the live list of free OpenVPN servers from the VPN Gate project
// (https://api.vpngate.net/) server-side. The browser cannot reach this
// endpoint directly (CORS), so the backend proxies and parses the CSV into
// a compact JSON array: country, IP/hostname, speed (Mbps), ping, and the
// base64-encoded .ovpn config ready for download.

function parseCsvLine(line) {
  const out = [];
  let cur = '';
  let inQ = false;
  for (let i = 0; i < line.length; i++) {
    const c = line[i];
    if (inQ) {
      if (c === '"') inQ = false;
      else cur += c;
    } else {
      if (c === '"') inQ = true;
      else if (c === ',') { out.push(cur); cur = ''; }
      else cur += c;
    }
  }
  out.push(cur);
  return out;
}

async function fetchCsv(url, timeoutMs) {
  const ctrl = new AbortController();
  const to = setTimeout(() => ctrl.abort(), timeoutMs);
  try {
    const res = await fetch(url, { signal: ctrl.signal, headers: { 'User-Agent': 'CyberSentry/1.0' } });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return await res.text();
  } finally {
    clearTimeout(to);
  }
}

export default async function(req: Request): Promise<Response> {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });

    let csv = '';
    try {
      csv = await fetchCsv('http://www.vpngate.net/api/iphone/', 12000);
    } catch (e) {
      csv = await fetchCsv('https://api.vpngate.net/', 12000);
    }

    const lines = csv.split(/\r?\n/);
    let headerIdx = -1;
    for (let i = 0; i < lines.length; i++) {
      if (lines[i].includes('HostName') && lines[i].includes('OpenVPN_ConfigData_Base64')) {
        headerIdx = i;
        break;
      }
    }
    if (headerIdx === -1) return Response.json({ error: 'Could not parse VPN Gate list' }, { status: 502 });

    // VPN Gate prefixes the first column with '#' ('#HostName'); strip it so
    // we can look fields up by clean name.
    const header = parseCsvLine(lines[headerIdx]).map((h) => h.replace(/^#/, '').trim());
    const idx = (name) => header.indexOf(name);
    const iHost = idx('HostName');
    const iIp = idx('IP');
    const iSpeed = idx('Speed');
    const iPing = idx('Ping');
    const iCountry = idx('CountryLong');
    const iShort = idx('CountryShort');
    const iConfig = idx('OpenVPN_ConfigData_Base64');
    if (iConfig === -1 || iIp === -1) return Response.json({ error: 'Unexpected VPN Gate format' }, { status: 502 });

    const servers = [];
    for (let i = headerIdx + 1; i < lines.length; i++) {
      const line = lines[i];
      if (!line || line.startsWith('*')) continue;
      const cols = parseCsvLine(line);
      if (cols.length < iConfig + 1) continue;
      const cfg = cols[iConfig];
      if (!cfg || cfg.length < 50) continue;
      const speed = Number(cols[iSpeed]) || 0;
      servers.push({
        hostname: cols[iHost] || '',
        ip: cols[iIp] || '',
        country: cols[iCountry] || '',
        country_short: cols[iShort] || '',
        speed_mbps: Math.round((speed / 1024 / 1024) * 100) / 100,
        ping: Number(cols[iPing]) || 0,
        config_base64: cfg,
        protocol: 'OpenVPN',
      });
    }

    servers.sort((a, b) => b.speed_mbps - a.speed_mbps);
    const top = servers.slice(0, 40);
    return Response.json({ servers: top, total: servers.length, at: new Date().toISOString() });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}