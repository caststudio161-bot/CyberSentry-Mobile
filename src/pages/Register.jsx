import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useLanguage } from "@/lib/LanguageContext";
import { Shield, Check, ChevronRight, ChevronLeft, Mail, Phone, User, Globe, Calendar, MapPin, Building2, Loader2, Lock, KeyRound } from "lucide-react";
import { PACKAGES, PACKAGE_LIST, ISSUER_NAME } from "@/lib/packages";
import { base44 } from "@/api/base44Client";
import { generateLicenseKey, generateCertificateId, generateInvoiceNumber, generateUnlockKey, buildRegistrationEmail } from "@/lib/security";
import CountrySelect from "@/components/CountrySelect";

const COUNTRIES = [
  "United Kingdom", "Poland", "Germany", "France", "Spain", "Italy", "Netherlands",
  "United States", "Canada", "Australia", "Japan", "Singapore", "Switzerland",
  "Ukraine", "Turkey", "Saudi Arabia", "Brazil", "Mexico", "India", "Other",
];

export default function Register() {
  const { t, lang } = useLanguage();
  const navigate = useNavigate();
  const [step, setStep] = useState(1); // 1: form, 2: package, 3: billing, 4: otp, 5: done
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [otp, setOtp] = useState("");
  const [formData, setFormData] = useState({
    first_name: "",
    last_name: "",
    email: "",
    password: "",
    confirm_password: "",
    phone: "",
    birth_date: "",
    country: "",
    is_company: false,
    company_name: "",
    package_tier: "free",
    billing_address: "",
    billing_city: "",
    billing_zip: "",
    billing_country: "",
    accepted_terms: false,
  });

  const handleChange = (field, value) => {
    setFormData((prev) => ({ ...prev, [field]: value }));
  };

  const handleStep1Submit = (e) => {
    e.preventDefault();
    if (!formData.first_name || !formData.last_name || !formData.email || !formData.phone || !formData.birth_date || !formData.country) {
      setError("Please fill in all required fields");
      return;
    }
    if (!formData.password || formData.password.length < 8) {
      setError("Password must be at least 8 characters");
      return;
    }
    if (formData.password !== formData.confirm_password) {
      setError("Passwords do not match");
      return;
    }
    setError("");
    setStep(2);
  };

  const handlePackageSelect = (pkgId) => {
    handleChange("package_tier", pkgId);
    if (pkgId === "free") {
      handleFreeRegister();
    } else {
      setStep(3);
    }
  };

  const handleBillingSubmit = async (e) => {
    e?.preventDefault();
    if (!formData.billing_address || !formData.billing_city || !formData.billing_zip) {
      setError("Please fill in billing address");
      return;
    }
    setError("");
    await startRegistration();
  };

  // Step: register the user account via SDK (sends OTP)
  const startRegistration = async () => {
    setLoading(true);
    setError("");
    try {
      await base44.auth.register({ email: formData.email, password: formData.password });
      setStep(4); // OTP step
    } catch (err) {
      setError(err.message || "Registration failed. This email may already be registered.");
    } finally {
      setLoading(false);
    }
  };

  // For free package, go straight to register (no billing)
  const handleFreeRegister = async () => {
    setLoading(true);
    setError("");
    try {
      await base44.auth.register({ email: formData.email, password: formData.password });
      setStep(4); // OTP step
    } catch (err) {
      setError(err.message || "Registration failed. This email may already be registered.");
    } finally {
      setLoading(false);
    }
  };

  const handleOtpVerify = async () => {
    setLoading(true);
    setError("");
    try {
      const result = await base44.auth.verifyOtp({ email: formData.email, otpCode: otp });
      if (result.access_token) {
        await base44.auth.setToken(result.access_token);
      }
      await completeRegistration();
    } catch (err) {
      setError(err.message || "Invalid OTP code. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const completeRegistration = async () => {
    setError("");
    try {
      const licenseKey = generateLicenseKey();
      const certId = generateCertificateId();
      const unlockKey = generateUnlockKey();
      const pkg = PACKAGES[formData.package_tier];

      // Create UserProfile
      const profile = await base44.entities.UserProfile.create({
        first_name: formData.first_name,
        last_name: formData.last_name,
        email: formData.email,
        phone: formData.phone,
        birth_date: formData.birth_date,
        country: formData.country,
        language: lang,
        package_tier: formData.package_tier,
        billing_address: formData.billing_address,
        billing_city: formData.billing_city,
        billing_zip: formData.billing_zip,
        billing_country: formData.billing_country || formData.country,
        license_key: licenseKey,
        is_company: formData.is_company,
        company_name: formData.company_name,
        max_devices: pkg.maxDevices,
        accepted_terms: true,
        certificate_id: certId,
        unlock_key_16: unlockKey,
        account_status: "active",
        alarm_pin: "12345",
        alarm_pin_is_factory: true,
        alarm_mode: "lock_screen",
      });

      // Create Certificate
      await base44.entities.Certificate.create({
        profile_id: profile.id,
        certificate_type: "security_mobile",
        certificate_id: certId,
        holder_name: `${formData.first_name} ${formData.last_name}`,
        package_tier: formData.package_tier,
        issue_date: new Date().toISOString(),
        valid_until: new Date(Date.now() + 365 * 24 * 60 * 60 * 1000).toISOString().split("T")[0],
        issuer: "CyberSentry Mobile Security Services by SyncPower Dev&IT Solutions",
        language: lang,
      });

      // Create Invoice for paid packages
      if (formData.package_tier !== "free") {
        const invNum = generateInvoiceNumber();
        await base44.entities.Invoice.create({
          profile_id: profile.id,
          invoice_number: invNum,
          customer_name: `${formData.first_name} ${formData.last_name}`,
          customer_email: formData.email,
          billing_address: `${formData.billing_address}, ${formData.billing_city}, ${formData.billing_zip}`,
          package_tier: formData.package_tier,
          amount: pkg.price,
          currency: pkg.currency,
          payment_method: "paypal",
          payment_date: new Date().toISOString(),
          language: lang,
        });

        await base44.entities.Subscription.create({
          profile_id: profile.id,
          package_tier: formData.package_tier,
          payment_method: "paypal",
          amount: pkg.price,
          currency: pkg.currency,
          status: "active",
          start_date: new Date().toISOString(),
          end_date: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString().split("T")[0],
          billing_cycle: "monthly",
          invoice_id: invNum,
          license_key: licenseKey,
        });
      }

      // Send registration email
      try {
        const emailHtml = buildRegistrationEmail(formData, licenseKey, formData.package_tier, lang);
        await base44.integrations.Core.SendEmail({
          to: formData.email,
          subject: "《SyncPower》CyberSentry - Mobile Security [Account Details]",
          html: emailHtml,
        });
      } catch (emailErr) {
        console.error("Email send failed:", emailErr);
      }

      setStep(5);
    } catch (err) {
      console.error(err);
      setError(err.message || "Registration failed. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#080c14] text-slate-100 flex flex-col">
      {/* Header */}
      <div className="border-b border-slate-800/60 bg-[#0a0f1c]/80 backdrop-blur sticky top-0 z-30">
        <div className="max-w-2xl mx-auto px-6 py-4 flex items-center gap-3">
          <div className="w-9 h-9 rounded-lg bg-gradient-to-br from-cyan-400 to-blue-600 flex items-center justify-center">
            <Shield className="w-5 h-5 text-white" />
          </div>
          <div>
            <h1 className="font-bold text-sm">SyncPower CyberSentry</h1>
            <p className="text-xs text-slate-500">{ISSUER_NAME}</p>
          </div>
          <div className="ml-auto flex items-center gap-2">
            {[1, 2, 3, 4, 5].map((s) => (
              <div
                key={s}
                className={`h-1.5 rounded-full transition-all ${
                  step >= s ? "w-8 bg-cyan-400" : "w-4 bg-slate-700"
                }`}
              />
            ))}
          </div>
        </div>
      </div>

      <div className="flex-1 flex items-center justify-center p-6">
        <div className="max-w-2xl w-full">
          {/* Step 1: Registration form */}
          {step === 1 && (
            <div>
              <h2 className="text-2xl font-bold mb-1">{t("register")}</h2>
              <p className="text-slate-400 text-sm mb-6">{t("registerSub")}</p>

              <form onSubmit={handleStep1Submit} className="space-y-4">
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <FormField icon={User} label={t("firstName")} value={formData.first_name} onChange={(v) => handleChange("first_name", v)} />
                  <FormField icon={User} label={t("lastName")} value={formData.last_name} onChange={(v) => handleChange("last_name", v)} />
                </div>
                <FormField icon={Mail} label={t("email")} type="email" value={formData.email} onChange={(v) => handleChange("email", v)} />
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <FormField icon={Lock} label="Password" type="password" value={formData.password} onChange={(v) => handleChange("password", v)} />
                  <FormField icon={KeyRound} label="Confirm Password" type="password" value={formData.confirm_password} onChange={(v) => handleChange("confirm_password", v)} />
                </div>
                <FormField icon={Phone} label={t("phone")} type="tel" value={formData.phone} onChange={(v) => handleChange("phone", v)} />
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <FormField icon={Calendar} label={t("birthDate")} type="date" value={formData.birth_date} onChange={(v) => handleChange("birth_date", v)} />
                  <div>
                    <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Globe className="w-3.5 h-3.5" />{t("country")}</label>
                    <CountrySelect value={formData.country} onChange={(v) => handleChange("country", v)} options={COUNTRIES} />
                  </div>
                </div>

                {/* Company toggle */}
                <label className="flex items-center gap-3 p-3 rounded-lg bg-slate-900/50 border border-slate-800 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={formData.is_company}
                    onChange={(e) => handleChange("is_company", e.target.checked)}
                    className="w-4 h-4 accent-cyan-500"
                  />
                  <Building2 className="w-4 h-4 text-slate-400" />
                  <span className="text-sm">{t("registerCompany")}</span>
                </label>

                {formData.is_company && (
                  <FormField icon={Building2} label="Company Name" value={formData.company_name} onChange={(v) => handleChange("company_name", v)} />
                )}

                <label className="flex items-start gap-3 p-3 rounded-lg bg-slate-900/50 border border-slate-800 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={formData.accepted_terms}
                    onChange={(e) => handleChange("accepted_terms", e.target.checked)}
                    className="w-4 h-4 mt-0.5 accent-cyan-500"
                  />
                  <span className="text-xs text-slate-400 leading-relaxed">{t("acceptTerms")}</span>
                </label>

                {error && <p className="text-red-400 text-sm">{error}</p>}

                <button
                  type="submit"
                  disabled={!formData.accepted_terms}
                  className="w-full py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium hover:opacity-90 transition-opacity disabled:opacity-40 disabled:cursor-not-allowed flex items-center justify-center gap-2"
                >
                  {t("next")}
                  <ChevronRight className="w-5 h-5" />
                </button>
              </form>

              <p className="text-center text-sm text-slate-500 mt-4">
                Already have an account?{" "}
                <button onClick={() => navigate("/login")} className="text-cyan-400 hover:underline">
                  {t("login")}
                </button>
              </p>
            </div>
          )}

          {/* Step 2: Package selection */}
          {step === 2 && (
            <div>
              <button onClick={() => setStep(1)} className="flex items-center gap-1 text-sm text-slate-400 hover:text-slate-200 mb-4">
                <ChevronLeft className="w-4 h-4" /> Back
              </button>
              <h2 className="text-2xl font-bold mb-1">{t("selectPackage")}</h2>
              <p className="text-slate-400 text-sm mb-6">Choose the protection level that fits your needs</p>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {PACKAGE_LIST.map((pkg) => (
                  <button
                    key={pkg.id}
                    onClick={() => handlePackageSelect(pkg.id)}
                    className={`text-left rounded-2xl p-5 border transition-all relative overflow-hidden ${
                      pkg.popular ? "border-cyan-500/50 bg-cyan-500/5" : "border-slate-800 bg-slate-900/40 hover:border-slate-700"
                    }`}
                  >
                    {pkg.popular && (
                      <span className="absolute top-3 right-3 text-xs bg-cyan-500 text-white px-2 py-0.5 rounded-full">{t("mostPopular")}</span>
                    )}
                    <div className={`inline-flex w-10 h-10 rounded-lg bg-gradient-to-br ${pkg.color} mb-3`} />
                    <h3 className="font-bold text-lg">{pkg.name}</h3>
                    <p className="text-2xl font-bold mt-1">
                      {pkg.price === 0 ? t("free") : `£${pkg.price.toFixed(2)}`}
                      {pkg.price > 0 && <span className="text-sm font-normal text-slate-500">{t("perMonth")}</span>}
                    </p>
                    <p className="text-xs text-slate-500 mt-1">Up to {pkg.max_devices} devices</p>
                    <ul className="mt-3 space-y-1.5">
                      {pkg.features.slice(0, 5).map((f, i) => (
                        <li key={i} className="flex items-start gap-2 text-xs text-slate-300">
                          <Check className="w-3.5 h-3.5 text-cyan-400 mt-0.5 shrink-0" />
                          <span>{f}</span>
                        </li>
                      ))}
                    </ul>
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Step 3: Billing */}
          {step === 3 && (
            <div>
              <button onClick={() => setStep(2)} className="flex items-center gap-1 text-sm text-slate-400 hover:text-slate-200 mb-4">
                <ChevronLeft className="w-4 h-4" /> Back
              </button>
              <h2 className="text-2xl font-bold mb-1">{t("billingInfo")}</h2>
              <p className="text-slate-400 text-sm mb-6">Required for {PACKAGES[formData.package_tier].name} package</p>

              <form onSubmit={handleBillingSubmit} className="space-y-4">
                <FormField icon={MapPin} label={t("billingAddress")} value={formData.billing_address} onChange={(v) => handleChange("billing_address", v)} />
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <FormField label={t("city")} value={formData.billing_city} onChange={(v) => handleChange("billing_city", v)} />
                  <FormField label={t("zipCode")} value={formData.billing_zip} onChange={(v) => handleChange("billing_zip", v)} />
                </div>
                <div>
                  <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Globe className="w-3.5 h-3.5" />{t("country")}</label>
                  <CountrySelect value={formData.billing_country} onChange={(v) => handleChange("billing_country", v)} options={COUNTRIES} />
                </div>

                {/* Payment method */}
                <div className="p-4 rounded-lg bg-slate-900/50 border border-slate-800">
                  <p className="text-sm font-medium mb-3">Payment Method</p>
                  <div className="flex gap-3">
                    <div className="flex-1 p-3 rounded-lg border border-cyan-500/40 bg-cyan-500/5 text-center text-sm">PayPal</div>
                    <div className="flex-1 p-3 rounded-lg border border-slate-700 text-center text-sm text-slate-400">Google Pay</div>
                  </div>
                  <p className="text-xs text-slate-500 mt-2">🔒 We do not store your card details</p>
                </div>

                {error && <p className="text-red-400 text-sm">{error}</p>}

                <button
                  type="submit"
                  disabled={loading}
                  className="w-full py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium hover:opacity-90 transition-opacity disabled:opacity-50 flex items-center justify-center gap-2"
                >
                  {loading ? <Loader2 className="w-5 h-5 animate-spin" /> : <>{t("createAccount")} <ChevronRight className="w-5 h-5" /></>}
                </button>
              </form>
            </div>
          )}

          {/* Step 4: OTP verification */}
          {step === 4 && (
            <div className="text-center py-8">
              <div className="inline-flex items-center justify-center w-20 h-20 rounded-full bg-cyan-500/10 border border-cyan-500/30 mb-6">
                <KeyRound className="w-10 h-10 text-cyan-400" />
              </div>
              <h2 className="text-2xl font-bold mb-2">Verify Your Email</h2>
              <p className="text-slate-400 text-sm mb-6 max-w-sm mx-auto">
                We've sent a verification code to <span className="text-cyan-400">{formData.email}</span>. Enter it below.
              </p>
              <input
                type="text"
                value={otp}
                onChange={(e) => setOtp(e.target.value)}
                placeholder="Enter OTP code"
                className="w-full max-w-xs mx-auto bg-slate-900 border border-slate-700 rounded-lg px-4 py-3 text-center text-lg font-mono tracking-widest focus:border-cyan-500 focus:outline-none"
                maxLength={6}
              />
              {error && <p className="text-red-400 text-sm mt-3">{error}</p>}
              <button
                onClick={handleOtpVerify}
                disabled={loading || otp.length < 4}
                className="mt-5 px-8 py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium hover:opacity-90 disabled:opacity-50 flex items-center justify-center gap-2 mx-auto"
              >
                {loading ? <Loader2 className="w-5 h-5 animate-spin" /> : <>{t("createAccount")} <ChevronRight className="w-5 h-5" /></>}
              </button>
            </div>
          )}

          {/* Step 5: Success */}
          {step === 5 && (
            <div className="text-center py-8">
              <div className="inline-flex items-center justify-center w-20 h-20 rounded-full bg-emerald-500/10 border border-emerald-500/30 mb-6">
                <Check className="w-10 h-10 text-emerald-400" />
              </div>
              <h2 className="text-2xl font-bold mb-2">{t("registrationSuccess")}</h2>
              <p className="text-slate-400 text-sm mb-6 max-w-sm mx-auto">{t("checkEmail")}</p>
              <div className="bg-slate-900/50 border border-slate-800 rounded-xl p-5 max-w-sm mx-auto mb-6 text-left">
                <p className="text-xs text-slate-500 mb-1">{t("licenseKey")}</p>
                <p className="font-mono text-cyan-400 text-sm">SPC-••••-••••-••••-••••</p>
              </div>
              <div className="bg-amber-500/5 border border-amber-500/30 rounded-xl p-5 max-w-sm mx-auto mb-6 text-left">
                <div className="flex items-center gap-2 text-amber-400 text-sm font-semibold mb-1.5"><KeyRound className="w-4 h-4" /> Hidden Access Code</div>
                <p className="text-xs text-slate-400">To unlock the Account Admin Panel, enter this hidden code in <span className="text-slate-200">Hidden Codes</span> from the app menu:</p>
                <p className="font-mono text-2xl text-amber-300 mt-2 tracking-wider">{formData.is_company ? "*#9944#" : "*#0044#"}</p>
                <p className="text-[10px] text-slate-500 mt-1.5">{formData.is_company ? "Business account code" : "Personal account code"}</p>
              </div>
              <button
                onClick={() => navigate("/login")}
                className="px-8 py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium hover:opacity-90"
              >
                {t("login")}
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

function FormField({ icon: Icon, label, value, onChange, type = "text" }) {
  return (
    <div>
      <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5">
        {Icon && <Icon className="w-3.5 h-3.5" />}
        {label}
      </label>
      <input
        type={type}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none"
      />
    </div>
  );
}