// Security & utility helpers for SyncPower CyberSentry
import { CERTIFICATE_ISSUER, ISSUER_NAME, ISSUER_ADDRESS, ISSUER_REGISTRATION, APP_VERSION } from "./packages";

// Generate a license key: SPC-XXXX-XXXX-XXXX-XXXX
export function generateLicenseKey() {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  const block = (n) => Array.from({ length: n }, () => chars[Math.floor(Math.random() * chars.length)]).join("");
  return `SPC-${block(4)}-${block(4)}-${block(4)}-${block(4)}`;
}

// Generate a 16-character unlock key
export function generateUnlockKey() {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  return Array.from({ length: 16 }, () => chars[Math.floor(Math.random() * chars.length)]).join("");
}

// Generate certificate ID: CSMS-YYYY-XXXXXX
export function generateCertificateId() {
  const year = new Date().getFullYear();
  const num = Math.floor(100000 + Math.random() * 900000);
  return `CSMS-${year}-${num}`;
}

// Generate invoice number: INV-YYYY-XXXXXX
export function generateInvoiceNumber() {
  const year = new Date().getFullYear();
  const num = Math.floor(100000 + Math.random() * 900000);
  return `INV-${year}-${num}`;
}

// Generate device ID
export function generateDeviceId() {
  return "DEV-" + Date.now().toString(36).toUpperCase() + Math.random().toString(36).substring(2, 6).toUpperCase();
}

// Format currency
export function formatCurrency(amount, currency = "GBP") {
  const symbols = { GBP: "£", EUR: "€", USD: "$", PLN: "zł" };
  return `${symbols[currency] || ""}${amount.toFixed(2)}`;
}

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  })[c]);
}

// Build registration email HTML
export function buildRegistrationEmail(profile, licenseKey, packageTier, lang = "en") {
  const fullName = `${escapeHtml(profile.first_name)} ${escapeHtml(profile.last_name)}`;
  const email = escapeHtml(profile.email);
  const phone = escapeHtml(profile.phone);
  const birthDate = escapeHtml(profile.birth_date);
  const country = escapeHtml(profile.country);
  const today = new Date().toLocaleDateString();
  const validUntil = new Date();
  validUntil.setFullYear(validUntil.getFullYear() + 1);

  return `
<div style="font-family: 'Segoe UI', Arial, sans-serif; max-width: 640px; margin: 0 auto; background: #0a0e1a; color: #e2e8f0; border-radius: 16px; overflow: hidden; border: 1px solid #1e293b;">
  <div style="background: linear-gradient(135deg, #06b6d4, #0ea5e9); padding: 32px; text-align: center;">
    <h1 style="margin: 0; color: #fff; font-size: 28px;">《SyncPower》CyberSentry</h1>
    <p style="margin: 8px 0 0; color: #cffafe; font-size: 16px;">Mobile Security [Account Details]</p>
  </div>
  <div style="padding: 32px;">
    <h2 style="color: #22d3ee; margin-top: 0;">Thank you for registering, ${fullName}!</h2>
    <p style="line-height: 1.7; color: #cbd5e1;">Welcome to SyncPower CyberSentry Mobile Security & VPN. Your account has been successfully created. Below you will find your account details, package information, and important documents.</p>

    <div style="background: #0f172a; border-radius: 12px; padding: 24px; margin: 24px 0; border: 1px solid #1e293b;">
      <h3 style="color: #22d3ee; margin-top: 0;">📋 Account Details</h3>
      <table style="width: 100%; color: #cbd5e1; line-height: 2;">
        <tr><td style="color: #64748b;">Name:</td><td>${fullName}</td></tr>
        <tr><td style="color: #64748b;">Email:</td><td>${email}</td></tr>
        <tr><td style="color: #64748b;">Phone:</td><td>${phone}</td></tr>
        <tr><td style="color: #64748b;">Date of Birth:</td><td>${birthDate}</td></tr>
        <tr><td style="color: #64748b;">Country:</td><td>${country}</td></tr>
        <tr><td style="color: #64748b;">Package:</td><td style="text-transform: uppercase; color: #22d3ee; font-weight: bold;">${packageTier}</td></tr>
        <tr><td style="color: #64748b;">License Key:</td><td style="font-family: monospace; color: #fbbf24;">${licenseKey}</td></tr>
        <tr><td style="color: #64748b;">Registration Date:</td><td>${today}</td></tr>
      </table>
    </div>

    <div style="background: #0f172a; border-radius: 12px; padding: 24px; margin: 24px 0; border: 1px solid #1e293b;">
      <h3 style="color: #22d3ee; margin-top: 0;">📱 About the App</h3>
      <p style="line-height: 1.7; color: #cbd5e1;">SyncPower CyberSentry provides advanced mobile security including real-time antivirus protection, encrypted VPN with global servers, DNS protection, WiFi security scanning, anti-spy detection, data leak monitoring, and remote device management. Your device is protected 24/7 with automatic security updates.</p>
      <p style="line-height: 1.7; color: #cbd5e1;"><strong>App Version:</strong> ${APP_VERSION}<br><strong>Developer:</strong> ${ISSUER_NAME}</p>
    </div>

    <div style="background: #0f172a; border-radius: 12px; padding: 24px; margin: 24px 0; border: 1px solid #1e293b;">
      <h3 style="color: #22d3ee; margin-top: 0;">📄 Important Documents</h3>
      <ul style="color: #cbd5e1; line-height: 2; padding-left: 20px;">
        <li><strong>Terms of Service</strong> — Available in-app under Terms section</li>
        <li><strong>Privacy Policy</strong> — Available in-app under Privacy section</li>
        <li><strong>Data Protection Agreement</strong> — GDPR compliant data handling</li>
        <li><strong>Insurance Protection</strong> — Included with Pro and Ultimate packages</li>
      </ul>
    </div>

    <div style="background: #0f172a; border-radius: 12px; padding: 24px; margin: 24px 0; border: 1px solid #1e293b;">
      <h3 style="color: #22d3ee; margin-top: 0;">🛡️ Security Certificate</h3>
      <p style="color: #cbd5e1; line-height: 1.7;">Your Security Mobile Certificate has been issued by:</p>
      <p style="color: #fbbf24; font-weight: bold;">${CERTIFICATE_ISSUER}</p>
      <p style="color: #64748b;">Valid until: ${validUntil.toLocaleDateString()}</p>
    </div>

    <div style="text-align: center; margin-top: 32px; padding-top: 24px; border-top: 1px solid #1e293b;">
      <p style="color: #64748b; font-size: 13px;">${ISSUER_NAME} | ${ISSUER_ADDRESS}<br>${ISSUER_REGISTRATION}</p>
      <p style="color: #475569; font-size: 12px; margin-top: 12px;">This is an automated email. Please do not reply.</p>
    </div>
  </div>
</div>
  `.trim();
}

// Build invoice HTML
export function buildInvoiceHTML(invoice) {
  return `
<div style="font-family: 'Segoe UI', Arial, sans-serif; max-width: 640px; margin: 0 auto; color: #1e293b;">
  <div style="display: flex; justify-content: space-between; border-bottom: 3px solid #06b6d4; padding-bottom: 20px; margin-bottom: 24px;">
    <div>
      <h1 style="margin: 0; color: #06b6d4; font-size: 24px;">INVOICE</h1>
      <p style="margin: 4px 0; color: #64748b;">${invoice.invoice_number}</p>
    </div>
    <div style="text-align: right;">
      <h2 style="margin: 0; font-size: 18px;">${ISSUER_NAME}</h2>
      <p style="margin: 4px 0; font-size: 13px; color: #64748b;">${ISSUER_ADDRESS}</p>
      <p style="margin: 4px 0; font-size: 13px; color: #64748b;">${ISSUER_REGISTRATION}</p>
    </div>
  </div>
  <div style="display: flex; justify-content: space-between; margin-bottom: 24px;">
    <div>
      <p style="color: #64748b; font-size: 12px; margin: 0;">BILLED TO</p>
      <p style="margin: 4px 0; font-weight: bold;">${invoice.customer_name}</p>
      <p style="margin: 2px 0; font-size: 13px;">${invoice.customer_email}</p>
      <p style="margin: 2px 0; font-size: 13px;">${invoice.billing_address || ""}</p>
    </div>
    <div style="text-align: right;">
      <p style="color: #64748b; font-size: 12px; margin: 0;">DATE</p>
      <p style="margin: 4px 0;">${new Date(invoice.payment_date).toLocaleDateString()}</p>
      <p style="color: #64748b; font-size: 12px; margin: 8px 0 0;">PAYMENT METHOD</p>
      <p style="margin: 4px 0; text-transform: capitalize;">${invoice.payment_method}</p>
    </div>
  </div>
  <table style="width: 100%; border-collapse: collapse; margin-bottom: 24px;">
    <thead>
      <tr style="background: #f1f5f9;">
        <th style="text-align: left; padding: 12px; font-size: 13px;">Description</th>
        <th style="text-align: right; padding: 12px; font-size: 13px;">Amount</th>
      </tr>
    </thead>
    <tbody>
      <tr style="border-bottom: 1px solid #e2e8f0;">
        <td style="padding: 12px;">SyncPower CyberSentry — ${invoice.package_tier.toUpperCase()} Package (Monthly Subscription)</td>
        <td style="text-align: right; padding: 12px;">${formatCurrency(invoice.amount, invoice.currency)}</td>
      </tr>
    </tbody>
    <tfoot>
      <tr style="font-weight: bold; font-size: 16px;">
        <td style="padding: 16px 12px; text-align: right;">Total:</td>
        <td style="padding: 16px 12px; text-align: right; color: #06b6d4;">${formatCurrency(invoice.amount, invoice.currency)}</td>
      </tr>
    </tfoot>
  </table>
  <div style="border-top: 1px solid #e2e8f0; padding-top: 16px; font-size: 12px; color: #64748b;">
    <p>Thank you for choosing SyncPower CyberSentry. Your subscription is now active.</p>
    <p>${ISSUER_NAME} | ${ISSUER_ADDRESS} | ${ISSUER_REGISTRATION}</p>
  </div>
</div>
  `.trim();
}

// Build certificate HTML
export function buildCertificateHTML(cert) {
  const today = new Date(cert.issue_date).toLocaleDateString();
  const validUntil = new Date(cert.valid_until).toLocaleDateString();
  return `
<div style="font-family: Georgia, serif; max-width: 640px; margin: 0 auto; border: 4px double #06b6d4; padding: 40px; background: linear-gradient(135deg, #f0fdfa, #ffffff); position: relative;">
  <div style="text-align: center; margin-bottom: 24px;">
    <div style="font-size: 48px;">🛡️</div>
    <h1 style="color: #0e7490; font-size: 26px; margin: 8px 0; letter-spacing: 2px;">SECURITY MOBILE CERTIFICATE</h1>
    <p style="color: #64748b; font-size: 14px;">CyberSentry Mobile Security Services</p>
  </div>
  <div style="text-align: center; margin: 32px 0;">
    <p style="font-size: 14px; color: #64748b;">This certificate is proudly presented to</p>
    <h2 style="color: #0c4a6e; font-size: 28px; margin: 8px 0;">${cert.holder_name}</h2>
    <p style="font-size: 14px; color: #64748b;">in recognition of active mobile security protection under the <strong style="color: #0e7490; text-transform: uppercase;">${cert.package_tier}</strong> package</p>
  </div>
  <div style="display: flex; justify-content: space-between; margin-top: 40px; padding-top: 24px; border-top: 1px solid #cbd5e1;">
    <div>
      <p style="font-size: 12px; color: #94a3b8;">Certificate ID</p>
      <p style="font-weight: bold; color: #0c4a6e;">${cert.certificate_id}</p>
    </div>
    <div style="text-align: center;">
      <p style="font-size: 12px; color: #94a3b8;">Issued</p>
      <p style="font-weight: bold; color: #0c4a6e;">${today}</p>
    </div>
    <div style="text-align: right;">
      <p style="font-size: 12px; color: #94a3b8;">Valid Until</p>
      <p style="font-weight: bold; color: #0c4a6e;">${validUntil}</p>
    </div>
  </div>
  <div style="text-align: center; margin-top: 32px; font-size: 13px; color: #475569;">
    <p style="font-weight: bold;">${CERTIFICATE_ISSUER}</p>
    <p>${ISSUER_ADDRESS} | ${ISSUER_REGISTRATION}</p>
  </div>
</div>
  `.trim();
}