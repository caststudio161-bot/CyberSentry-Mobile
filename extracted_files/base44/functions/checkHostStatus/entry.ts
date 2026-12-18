import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';

// Probe a deployment host URL and record its online/version status.
// Caller must own the HostDeployment record (or be admin). The host is polled
// server-side (the browser cannot reach arbitrary hosts reliably); we read an
// optional `x-app-version` header or a JSON `version` field from the response.
// SSRF guard: only http(s) targets, no localhost / private / loopback / cloud
// metadata hosts, and redirects are followed manually with each hop re-validated.
function validateHostUrl(raw) {
  let u;
  try { u = new URL(raw); } catch (_) { return { ok: false, reason: "invalid URL" }; }
  if (u.protocol !== "http:" && u.protocol !== "https:") return { ok: false, reason: "only http(s) schemes allowed" };
  const host = u.hostname.toLowerCase();
  if (host === "localhost" || host.endsWith(".localhost")) return { ok: false, reason: "localhost blocked" };
  if (host === "metadata.google.internal" || host === "metadata.aws.internal") return { ok: false, reason: "metadata endpoint blocked" };
  const ip = host.replace(/^\[|\]$/g, "");
  // IPv4-mapped IPv6 resolves to the embedded IPv4. The URL parser rewrites
  // [::ffff:169.254.169.254] to the hex form [::ffff:a9fe:a9fe], so accept both the
  // dotted-quad and the two-16-bit-hex-group forms, decode to IPv4, and run the
  // private-range checks so SSRF cannot bypass via this representation.
  let ipv4: string | null = null;
  const dotted = ip.match(/::ffff:([0-9]{1,3}\.){3}[0-9]{1,3}/i);
  if (dotted) {
    ipv4 = dotted[0].slice(7);
  } else {
    const hex = ip.match(/^::ffff:([0-9a-f]{1,4}):([0-9a-f]{1,4})$/i);
    if (hex) {
      const hi = parseInt(hex[1], 16), lo = parseInt(hex[2], 16);
      ipv4 = `${(hi >> 8) & 0xff}.${hi & 0xff}.${(lo >> 8) & 0xff}.${lo & 0xff}`;
    } else if (/^[0-9]{1,3}(\.[0-9]{1,3}){3}$/.test(ip)) {
      ipv4 = ip;
    }
  }
  if (ipv4) {
    const parts = ipv4.split(".").map((n) => parseInt(n, 10));
    if (parts.length === 4 && parts.every((n) => n >= 0 && n <= 255)) {
      const [a, b] = parts;
      const isPrivate = a === 0 || a === 127 || a === 10 || (a === 192 && b === 168) || (a === 169 && b === 254) || (a === 172 && b >= 16 && b <= 31) || (a === 100 && b >= 64 && b <= 127);
      if (isPrivate) return { ok: false, reason: "private/loopback/metadata IP blocked" };
    }
  }
  if (ip === "::1" || ip === "::" || ip.startsWith("fe80") || ip.startsWith("fc") || ip.startsWith("fd")) return { ok: false, reason: "private IPv6 blocked" };
  // Any other IPv4-mapped IPv6 we could not decode is treated as private (safe default).
  if (ip.startsWith("::ffff:") && !ipv4) return { ok: false, reason: "private IPv6 blocked" };
  return { ok: true, url: u.toString() };
}

export default async function(req: Request): Promise<Response> {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: 'Unauthorized' }, { status: 401 });

    let body: any = {};
    try { body = await req.json(); } catch (_) {}
    const id = body?.id;
    if (!id) return Response.json({ error: 'Missing id' }, { status: 400 });

    const host = await base44.entities.HostDeployment.get(id);
    if (!host) return Response.json({ error: 'Host not found' }, { status: 404 });

    const rawUrl = host.url || `http://${host.host_ip}`;
    const v = validateHostUrl(rawUrl);
    let online = false;
    let statusCode = 0;
    let version = '';
    let note = '';
    if (!v.ok) {
      note = `blocked: ${v.reason}`;
      await base44.entities.HostDeployment.update(id, { online, last_status_code: 0, last_check_at: new Date().toISOString(), status_note: note });
      return Response.json({ id, online, version: '', status_code: 0, note });
    }
    try {
      let fetchUrl = v.url;
      let res;
      for (let hop = 0; hop < 4; hop++) {
        const ctrl = new AbortController();
        const to = setTimeout(() => ctrl.abort(), 8000);
        res = await fetch(fetchUrl, { method: 'GET', signal: ctrl.signal, redirect: 'manual' });
        clearTimeout(to);
        if (res.status >= 300 && res.status < 400) {
          const loc = res.headers.get('location');
          if (!loc) break;
          const nv = validateHostUrl(new URL(loc, fetchUrl).toString());
          if (!nv.ok) { note = `blocked redirect: ${nv.reason}`; break; }
          fetchUrl = nv.url;
          continue;
        }
        break;
      }
      statusCode = res.status;
      online = res.ok;
      version = res.headers.get('x-app-version') || res.headers.get('x-version') || '';
      if (!version) {
        try {
          const txt = await res.text();
          const m = txt.match(/"version"\s*:\s*"([^"]+)"/) || txt.match(/version[:\s]+([0-9A-Za-z.\-]+)/i);
          if (m) version = m[1];
        } catch (_) {}
      }
      note = online ? (version ? `online · ${version}` : 'online') : `HTTP ${statusCode}`;
    } catch (e) {
      online = false;
      note = `unreachable: ${e?.message || e}`;
    }

    const updated = await base44.entities.HostDeployment.update(id, {
      online,
      last_version: version || host.last_version || '',
      last_status_code: statusCode,
      last_check_at: new Date().toISOString(),
      status_note: note,
    });

    return Response.json({ id, online, version: version || '', status_code: statusCode, note, last_check_at: updated.last_check_at });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}