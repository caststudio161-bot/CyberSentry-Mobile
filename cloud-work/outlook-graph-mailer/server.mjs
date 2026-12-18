import http from "node:http";
import crypto from "node:crypto";
import nodemailer from "nodemailer";

/**
 * CyberSentry Devices Protection (Security&Network) — SyncPower Dev&IT Solutions
 * Cloud Work Microsoft Graph API & Outlook SMTP STARTTLS Mailer Service (cybersentry-it@outlook.com)
 *
 * Required Server Environment Variables (set in Cloud Run / Cloud Functions / Secrets):
 *   OUTLOOK_SENDER_EMAIL=cybersentry-it@outlook.com
 *   OUTLOOK_TENANT_ID=<Microsoft Entra Tenant ID>
 *   OUTLOOK_CLIENT_ID=<Microsoft Entra App Registration Client ID (Mail.Send Application Permission)>
 *   OUTLOOK_CLIENT_SECRET=<Microsoft Entra Client Secret>
 *   OUTLOOK_CLOUD_RELAY_TOKEN=<Shared Bearer secret matching Android BuildConfig.OUTLOOK_CLOUD_RELAY_TOKEN>
 * Optional SMTP STARTTLS Fallback (port 587):
 *   OUTLOOK_SMTP_HOST=smtp-mail.outlook.com
 *   OUTLOOK_SMTP_PORT=587
 *   OUTLOOK_SMTP_USER=cybersentry-it@outlook.com
 *   OUTLOOK_SMTP_PASS=<Outlook App Password>
 */

const PORT = Number(process.env.PORT || 8080);
const SENDER_EMAIL = (process.env.OUTLOOK_SENDER_EMAIL || "cybersentry-it@outlook.com").trim();
const TENANT_ID = (process.env.OUTLOOK_TENANT_ID || "").trim();
const CLIENT_ID = (process.env.OUTLOOK_CLIENT_ID || "").trim();
const CLIENT_SECRET = (process.env.OUTLOOK_CLIENT_SECRET || "").trim();
const RELAY_TOKEN = (process.env.OUTLOOK_CLOUD_RELAY_TOKEN || "").trim();

const SMTP_HOST = (process.env.OUTLOOK_SMTP_HOST || "smtp-mail.outlook.com").trim();
const SMTP_PORT = Number(process.env.OUTLOOK_SMTP_PORT || 587);
const SMTP_USER = (process.env.OUTLOOK_SMTP_USER || SENDER_EMAIL).trim();
const SMTP_PASS = (process.env.OUTLOOK_SMTP_PASS || "").trim();

let cachedToken = { accessToken: "", expiresAtMs: 0 };

function isGraphConfigured() {
  return Boolean(TENANT_ID && CLIENT_ID && CLIENT_SECRET);
}

function isSmtpConfigured() {
  return Boolean(SMTP_HOST && SMTP_PORT > 0 && SMTP_USER && SMTP_PASS);
}

function timingSafeBearerMatch(authHeader) {
  if (!RELAY_TOKEN) return false;
  const expected = `Bearer ${RELAY_TOKEN}`;
  const actual = String(authHeader || "");
  const a = Buffer.from(actual);
  const b = Buffer.from(expected);
  if (a.length !== b.length) return false;
  return crypto.timingSafeEqual(a, b);
}

async function getGraphAccessToken() {
  const now = Date.now();
  if (cachedToken.accessToken && now < cachedToken.expiresAtMs - 60_000) {
    return cachedToken.accessToken;
  }
  if (!isGraphConfigured()) {
    throw new Error("Missing OUTLOOK_TENANT_ID, OUTLOOK_CLIENT_ID, or OUTLOOK_CLIENT_SECRET");
  }
  const tokenUrl = `https://login.microsoftonline.com/${encodeURIComponent(TENANT_ID)}/oauth2/v2.0/token`;
  const params = new URLSearchParams({
    client_id: CLIENT_ID,
    client_secret: CLIENT_SECRET,
    scope: "https://graph.microsoft.com/.default",
    grant_type: "client_credentials",
  });

  const resp = await fetch(tokenUrl, {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: params.toString(),
  });
  const data = await resp.json();
  if (!resp.ok || !data.access_token) {
    throw new Error(`Microsoft Entra OAuth2 error (${resp.status}): ${data.error_description || data.error || "unknown"}`);
  }
  cachedToken = {
    accessToken: data.access_token,
    expiresAtMs: now + Number(data.expires_in || 3500) * 1000,
  };
  return cachedToken.accessToken;
}

async function sendViaMicrosoftGraph({ recipientEmail, subject, htmlBody, templateType }) {
  const accessToken = await getGraphAccessToken();
  const requestId = `cs-cw-${crypto.randomUUID().slice(0, 12)}`;
  const url = `https://graph.microsoft.com/v1.0/users/${encodeURIComponent(SENDER_EMAIL)}/sendMail`;

  const resp = await fetch(url, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${accessToken}`,
      "Content-Type": "application/json",
      "client-request-id": requestId,
    },
    body: JSON.stringify({
      message: {
        subject,
        body: { contentType: "HTML", content: htmlBody },
        toRecipients: [{ emailAddress: { address: recipientEmail } }],
        internetMessageHeaders: [
          { name: "x-cybersentry-template", value: String(templateType || "general") },
        ],
      },
      saveToSentItems: true,
    }),
  });

  if (!resp.ok) {
    const errText = await resp.text();
    throw new Error(`Microsoft Graph HTTP ${resp.status}: ${errText.slice(0, 200)}`);
  }
  return {
    transport: "MICROSOFT_GRAPH",
    messageId: resp.headers.get("request-id") || requestId,
  };
}

async function sendViaOutlookSmtp({ recipientEmail, subject, htmlBody, plainTextBody, templateType }) {
  if (!isSmtpConfigured()) {
    throw new Error("SMTP fallback is not configured (missing OUTLOOK_SMTP_PASS)");
  }
  const transporter = nodemailer.createTransport({
    host: SMTP_HOST,
    port: SMTP_PORT,
    secure: SMTP_PORT === 465,
    requireTLS: SMTP_PORT === 587,
    auth: {
      user: SMTP_USER,
      pass: SMTP_PASS,
    },
  });
  const info = await transporter.sendMail({
    from: `"CyberSentry Devices Protection" <${SENDER_EMAIL}>`,
    to: recipientEmail,
    subject,
    text: plainTextBody || undefined,
    html: htmlBody,
    headers: {
      "X-CyberSentry-Template": String(templateType || "general"),
    },
  });
  return {
    transport: "OUTLOOK_SMTP_STARTTLS",
    messageId: info.messageId || `cs-smtp-${crypto.randomUUID().slice(0, 12)}`,
  };
}

async function sendWithRetry(payload, maxAttempts = 3) {
  let graphError = null;
  if (isGraphConfigured()) {
    let attempt = 0;
    while (attempt < maxAttempts) {
      attempt++;
      try {
        return await sendViaMicrosoftGraph(payload);
      } catch (err) {
        graphError = err;
        const msg = String(err?.message || "");
        const transient = /429|500|502|503|504|fetch failed|ETIMEDOUT/i.test(msg);
        if (!transient || attempt >= maxAttempts) break;
        await new Promise((r) => setTimeout(r, attempt * 1000));
      }
    }
  }

  if (isSmtpConfigured()) {
    return await sendViaOutlookSmtp(payload);
  }

  throw graphError || new Error("No Outlook Graph API or SMTP credentials configured on server");
}

function sendJson(res, statusCode, body) {
  res.writeHead(statusCode, { "Content-Type": "application/json; charset=utf-8" });
  res.end(JSON.stringify(body));
}

const server = http.createServer(async (req, res) => {
  if (req.method === "GET" && req.url === "/health") {
    const graphConfigured = isGraphConfigured();
    const smtpConfigured = isSmtpConfigured();
    return sendJson(res, 200, {
      ok: graphConfigured || smtpConfigured,
      service: "CyberSentry Outlook Graph & SMTP Cloud Work",
      sender: SENDER_EMAIL,
      graphConfigured,
      smtpConfigured,
      timestamp: new Date().toISOString(),
    });
  }

  if (req.method === "POST" && req.url === "/api/email/send") {
    if (!timingSafeBearerMatch(req.headers.authorization)) {
      return sendJson(res, 401, { error: "Unauthorized Cloud Work request" });
    }

    let raw = "";
    for await (const chunk of req) {
      raw += chunk;
      if (raw.length > 512_000) {
        return sendJson(res, 413, { error: "Payload too large" });
      }
    }

    let payload;
    try {
      payload = JSON.parse(raw);
    } catch {
      return sendJson(res, 400, { error: "Invalid JSON payload" });
    }

    const recipientEmail = String(payload.recipientEmail || "").trim();
    const subject = String(payload.subject || "").trim();
    const htmlBody = String(payload.htmlBody || "").trim();
    const plainTextBody = String(payload.plainTextBody || "").trim();
    const templateType = String(payload.templateType || "general").trim();

    if (!recipientEmail.includes("@") || !subject || !htmlBody) {
      return sendJson(res, 400, { error: "recipientEmail, subject, and htmlBody are required" });
    }

    try {
      const outcome = await sendWithRetry({ recipientEmail, subject, htmlBody, plainTextBody, templateType });
      // Security: log only metadata, never email body or temporary credentials
      console.log(`[CyberSentry Mailer] Sent template=${templateType} via=${outcome.transport} id=${outcome.messageId}`);
      return sendJson(res, 200, {
        ok: true,
        sender: SENDER_EMAIL,
        recipient: recipientEmail,
        templateType,
        ...outcome,
      });
    } catch (err) {
      console.error(`[CyberSentry Mailer] Delivery failed template=${templateType}: ${String(err?.message || "unknown")}`);
      return sendJson(res, 502, {
        ok: false,
        error: String(err?.message || "Microsoft Graph / SMTP delivery failed"),
      });
    }
  }

  return sendJson(res, 404, { error: "Not found" });
});

server.listen(PORT, () => {
  console.log(`CyberSentry Outlook Mailer listening on :${PORT} (sender: ${SENDER_EMAIL})`);
});
