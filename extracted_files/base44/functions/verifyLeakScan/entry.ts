import { createClientFromRequest } from 'npm:@base44/sdk@0.8.49';
import crypto from 'node:crypto';

const SALT = "cs-leakscan-otp-2026";

async function sha256(s) {
  const data = new TextEncoder().encode(s);
  const buf = await crypto.subtle.digest("SHA-256", data);
  return Array.from(new Uint8Array(buf)).map((b) => b.toString(16).padStart(2, "0")).join("");
}

const TYPE_LABELS = {
  email: "email address",
  phone: "phone number",
  address: "postal address",
  app: "app or username",
};

// Verifies the OTP for a pending LeakScan request, then runs an internet-wide
// exposure search (LLM with web context) for the target identifier and stores
// the results. Returns the exposures, related services, summary and risk.
export default async function(req) {
  try {
    const base44 = createClientFromRequest(req);
    const user = await base44.auth.me();
    if (!user) return Response.json({ error: "Unauthorized" }, { status: 401 });

    const body = await req.json();
    const id = body?.id;
    const code = (body?.code || "").trim();
    if (!id || !code) return Response.json({ error: "Missing code" }, { status: 400 });

    const rec = await base44.entities.LeakScan.get(id);
    if (!rec) return Response.json({ error: "Scan request not found" }, { status: 404 });
    if (rec.created_by_id !== user.id && user.role !== "admin") return Response.json({ error: "Forbidden" }, { status: 403 });
    if (rec.status === "completed") return Response.json({ error: "This request was already used — start a new scan" }, { status: 400 });
    if (new Date(rec.expires_at) < new Date()) return Response.json({ error: "Code expired — request a new one" }, { status: 400 });

    const hash = await sha256(SALT + code);
    const actual = crypto.createHash('sha256').update(hash || '').digest();
    const expected = crypto.createHash('sha256').update(rec.code_hash || '').digest();
    if (!crypto.timingSafeEqual(actual, expected)) return Response.json({ error: "Invalid authorization code" }, { status: 400 });

    const label = TYPE_LABELS[rec.target_type] || "identifier";
    const prompt = `You are a data-leak analyst. Search the public internet for exposures of the following ${label}: "${rec.target_value}". Identify every public portal, service, breach database, paste site, people-search database or indexed page where this value appears or was leaked. For each, give the source name, the URL if known, the type of exposure (e.g. data breach, paste, public profile, indexed page, people-search site), and a risk level (low, medium or high). Also list the names of services and portals where this value is known to be registered or shared. Be factual and concise; if nothing is found, return empty arrays and say so in the summary. Return JSON only.`;

    let parsed = null;
    let rawError = "";
    try {
      const res = await base44.asServiceRole.integrations.Core.InvokeLLM({
        prompt,
        add_context_from_internet: true,
        model: "gemini_3_flash",
        response_json_schema: {
          type: "object",
          properties: {
            exposures: { type: "array", items: { type: "object", properties: { source: { type: "string" }, url: { type: "string" }, type: { type: "string" }, risk: { type: "string" } } } },
            services: { type: "array", items: { type: "string" } },
            summary: { type: "string" },
            risk_level: { type: "string" }
          }
        }
      });
      if (typeof res === "string") { try { parsed = JSON.parse(res); } catch (_) { parsed = null; } }
      else parsed = res;
    } catch (e) {
      rawError = e.message;
    }

    const exposures = parsed?.exposures || [];
    const services = parsed?.services || [];
    const summary = parsed?.summary || (rawError ? "Search temporarily unavailable: " + rawError : "No public exposures found for this identifier.");
    let riskLevel = (parsed?.risk_level || "low").toLowerCase();
    if (!["none", "low", "medium", "high"].includes(riskLevel)) riskLevel = "low";

    await base44.entities.LeakScan.update(id, {
      status: "completed",
      results: JSON.stringify(exposures),
      services: JSON.stringify(services),
      summary,
      risk_level: riskLevel,
      sources_count: exposures.length,
      scanned_at: new Date().toISOString(),
    });

    return Response.json({ exposures, services, summary, risk_level: riskLevel, sources_count: exposures.length });
  } catch (error) {
    return Response.json({ error: error.message }, { status: 500 });
  }
}