import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Mail, Lock, Loader2, ChevronRight } from "lucide-react";
import { useLanguage } from "@/lib/LanguageContext";
import { ISSUER_NAME, APP_VERSION } from "@/lib/packages";
import { base44 } from "@/api/base44Client";

export default function Login() {
  const { t } = useLanguage();
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    const normalizedEmail = email.trim();
    if (!normalizedEmail || !password) {
      setError("Enter your email address and password.");
      return;
    }
    setLoading(true);
    setError("");
    try {
      await base44.auth.loginViaEmailPassword(normalizedEmail, password);
      window.location.href = "/dashboard";
    } catch (err) {
      setError(err?.status === 401
        ? "Invalid email or password."
        : (err?.message || "Login could not be completed. Please try again."));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#050A14] text-slate-100 flex flex-col items-center justify-center p-6 relative overflow-hidden">
      <div className="absolute top-0 left-1/2 -translate-x-1/2 w-[520px] h-[520px] bg-cyan-500/8 rounded-full blur-[130px] pointer-events-none" />

      <div className="relative z-10 max-w-sm w-full">
        <div className="text-center mb-8">
          <img
            src="/assets/cybersentry_login_logo_dark.jpg"
            alt="CyberSentry Real-Time Digital Protection & Threat Defense"
            className="w-full max-w-[340px] mx-auto h-auto object-contain mb-3"
          />
          <p className="text-cyan-400 text-xs">{ISSUER_NAME}</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Mail className="w-3.5 h-3.5" />{t("email")}</label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none"
              required
            />
          </div>
          <div>
            <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Lock className="w-3.5 h-3.5" />Password</label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none"
              required
            />
          </div>

          {error && <p className="text-red-400 text-sm">{error}</p>}

          <button
            type="submit"
            disabled={loading}
            className="w-full py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium hover:opacity-90 transition-opacity disabled:opacity-50 flex items-center justify-center gap-2"
          >
            {loading ? <Loader2 className="w-5 h-5 animate-spin" /> : <>{t("login")} <ChevronRight className="w-5 h-5" /></>}
          </button>
        </form>

        <p className="text-center text-sm text-slate-500 mt-4">
          Don't have an account?{" "}
          <button onClick={() => navigate("/register")} className="text-cyan-400 hover:underline">
            {t("register")}
          </button>
        </p>
        <p className="text-center text-xs text-slate-600 mt-6">{APP_VERSION}</p>
      </div>
    </div>
  );
}