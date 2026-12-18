import React from "react";
import { Shield } from "lucide-react";
import { ISSUER_NAME, ISSUER_ADDRESS, ISSUER_REGISTRATION, APP_VERSION } from "@/lib/packages";

export default function Privacy() {
  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6">
      <div className="flex items-center gap-3">
        <Shield className="w-7 h-7 text-cyan-400" />
        <div>
          <h1 className="text-2xl font-bold">Privacy Policy</h1>
          <p className="text-slate-400 text-sm">How we protect and handle your data</p>
        </div>
      </div>

      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 space-y-5 text-sm text-slate-300 leading-relaxed">
        <Section title="1. Data We Collect">
          We collect the following information during registration: first name, last name, email address, phone number, date of birth, country, and billing address (for paid packages). We also collect device information including model, OS version, IMEI, and security status for protection purposes.
        </Section>

        <Section title="2. How We Use Your Data">
          Your data is used to: provide security protection services, generate certificates and invoices, send account-related emails, monitor for security threats, and improve our services. We do not use your data for advertising or sell it to third parties.
        </Section>

        <Section title="3. Data Storage & Encryption">
          All data is stored on our secure server (IP: 212.227.208.188) under the domain cybersentry.syncpowerhost.com. Data is encrypted using AES-256 encryption in transit and at rest. Access is restricted to authorized personnel only.
        </Section>

        <Section title="4. GDPR Compliance">
          You have the right to: access your personal data, rectify inaccurate data, erase your data ("right to be forgotten"), restrict processing, data portability, and object to processing. To exercise these rights, contact us through the in-app Contact section.
        </Section>

        <Section title="5. Data Retention">
          We retain your data for the duration of your account. Upon account deletion, your personal data is permanently removed within 30 days, except where retention is required by law.
        </Section>

        <Section title="6. Data Protection Agreement">
          We implement appropriate technical and organizational measures to ensure the security of your personal data, including: encryption, access controls, regular security audits, and incident response procedures.
        </Section>

        <Section title="7. Insurance Protection">
          Pro and Ultimate package subscribers are covered by our insurance protection policy. This includes coverage for data breach incidents and device theft. Full policy details are available in your account documents.
        </Section>

        <Section title="8. Cookies & Local Storage">
          The App uses local storage to save your language preference and app settings. We do not use tracking cookies. Cache and cookies can be cleared from the app settings.
        </Section>

        <Section title="9. Third-Party Services">
          We use PayPal and Google Pay for payment processing. These services have their own privacy policies. We do not share your personal data with these services beyond what is necessary for payment processing.
        </Section>

        <Section title="10. Children's Privacy">
          The App is not intended for users under 16 years of age. We do not knowingly collect data from minors. If you believe a minor has registered, please contact us.
        </Section>

        <div className="pt-4 border-t border-slate-800 text-xs text-slate-500">
          <p>{ISSUER_NAME}</p>
          <p>{ISSUER_ADDRESS}</p>
          <p>{ISSUER_REGISTRATION}</p>
          <p className="mt-2">App Version: {APP_VERSION}</p>
          <p>Last updated: September 2026</p>
        </div>
      </div>
    </div>
  );
}

function Section({ title, children }) {
  return (
    <div>
      <h3 className="font-semibold text-cyan-400 mb-2">{title}</h3>
      <div className="text-slate-300">{children}</div>
    </div>
  );
}