import React from "react";
import { FileText } from "lucide-react";
import { ISSUER_NAME, ISSUER_ADDRESS, ISSUER_REGISTRATION, APP_VERSION } from "@/lib/packages";

export default function Terms() {
  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6">
      <div className="flex items-center gap-3">
        <FileText className="w-7 h-7 text-cyan-400" />
        <div>
          <h1 className="text-2xl font-bold">Terms of Service</h1>
          <p className="text-slate-400 text-sm">SyncPower CyberSentry Mobile Security & VPN</p>
        </div>
      </div>

      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 space-y-5 text-sm text-slate-300 leading-relaxed">
        <Section title="1. Acceptance of Terms">
          By downloading, installing, or using SyncPower CyberSentry Mobile Security & VPN ("the App"), you agree to be bound by these Terms of Service. If you do not agree, do not use the App.
        </Section>

        <Section title="2. License & Usage">
          SyncPower Dev&IT Solutions grants you a personal, non-exclusive, non-transferable license to use the App in accordance with your selected package (Free, Pro, Ultimate, or Business). The license key issued upon registration confirms your right to use the features included in your package.
        </Section>

        <Section title="3. Packages & Billing">
          <ul className="list-disc pl-5 space-y-1">
            <li><strong>Free:</strong> Up to 2 devices, basic protection features.</li>
            <li><strong>Pro (£9.99/mo):</strong> Up to 5 devices, advanced protection, auto-scan, certificates.</li>
            <li><strong>Ultimate (£19.99/mo):</strong> Up to 10 devices, dedicated IP, remote access, insurance protection.</li>
            <li><strong>Business (£49.99/mo):</strong> Up to 50 company devices, IT account, fleet management.</li>
          </ul>
          Subscriptions are billed monthly via PayPal or Google Pay. We do not store your card details.
        </Section>

        <Section title="4. Data Protection">
          Your personal data is processed in accordance with GDPR and our Privacy Policy. We use encryption (AES-256) to protect your data in transit and at rest. Your data is never sold to third parties.
        </Section>

        <Section title="5. Insurance Protection">
          Pro and Ultimate packages include insurance protection coverage. Details of coverage, limits, and claim procedures are available within the app under your account documents.
        </Section>

        <Section title="6. Acceptable Use">
          You agree not to use the App for any illegal activities, to attempt to reverse-engineer or hack the App, or to use it to harm other users' devices or data. Any violation may result in immediate account suspension.
        </Section>

        <Section title="7. Security Incidents">
          The App monitors for hacking attempts and security violations. Unauthorized access attempts will result in automatic app lockout. Account recovery requires the 16-character unlock key provided to you upon registration.
        </Section>

        <Section title="8. Updates">
          The App receives automatic security updates weekly. Major version updates may require user confirmation. Your continued use of the App after updates constitutes acceptance of the updated terms.
        </Section>

        <Section title="9. Limitation of Liability">
          SyncPower Dev&IT Solutions is not liable for any indirect, incidental, or consequential damages arising from the use of the App. Our total liability is limited to the amount paid for your subscription in the preceding 12 months.
        </Section>

        <Section title="10. Contact">
          For questions regarding these Terms, contact us through the in-app Contact section.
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