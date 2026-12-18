import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useLanguage } from "@/lib/LanguageContext";
import { LANGUAGES } from "@/lib/translations";
import { Shield, Wifi, Bug, Globe, ChevronRight, Check } from "lucide-react";
import { APP_VERSION, ISSUER_NAME } from "@/lib/packages";
import { base44 } from "@/api/base44Client";

const introSlides = [
  {
    icon: Shield,
    titleKey: "intro1Title",
    descKey: "intro1Desc",
    gradient: "from-cyan-400 to-blue-600",
  },
  {
    icon: Wifi,
    titleKey: "intro2Title",
    descKey: "intro2Desc",
    gradient: "from-violet-500 to-fuchsia-600",
  },
  {
    icon: Bug,
    titleKey: "intro3Title",
    descKey: "intro3Desc",
    gradient: "from-emerald-400 to-teal-600",
  },
];

export default function Welcome() {
  const { t, lang, setLang } = useLanguage();
  const navigate = useNavigate();
  const [step, setStep] = useState("language"); // language -> intro -> done
  const [introIndex, setIntroIndex] = useState(0);
  const [checkingAuth, setCheckingAuth] = useState(true);

  // Returning (authenticated) users skip the welcome flow and land on the dashboard.
  useEffect(() => {
    base44.auth.isAuthenticated().then((ok) => {
      if (ok) navigate("/dashboard", { replace: true });
      else setCheckingAuth(false);
    });
  }, []);

  // While the auth check is in flight, show a neutral loader instead of flashing the welcome screen.
  if (checkingAuth) {
    return (
      <div className="fixed inset-0 flex items-center justify-center bg-[#080c14]">
        <div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" />
      </div>
    );
  }

  const handleLanguageSelect = (code) => {
    setLang(code);
  };

  const handleLanguageContinue = () => {
    setStep("intro");
    setIntroIndex(0);
  };

  const handleIntroNext = () => {
    if (introIndex < introSlides.length - 1) {
      setIntroIndex(introIndex + 1);
    } else {
      navigate("/register");
    }
  };

  const handleIntroSkip = () => {
    navigate("/register");
  };

  // Language selection screen
  if (step === "language") {
    return (
      <div className="min-h-screen bg-[#080c14] text-slate-100 flex flex-col items-center justify-center p-6 relative overflow-hidden">
        {/* Background glow */}
        <div className="absolute top-0 left-1/2 -translate-x-1/2 w-[600px] h-[600px] bg-cyan-500/10 rounded-full blur-[120px] pointer-events-none" />
        <div className="absolute bottom-0 right-0 w-[400px] h-[400px] bg-violet-500/10 rounded-full blur-[100px] pointer-events-none" />

        <div className="relative z-10 max-w-md w-full">
          {/* Logo */}
          <div className="text-center mb-10">
            <div className="inline-flex items-center justify-center w-20 h-20 rounded-2xl bg-gradient-to-br from-cyan-400 to-blue-600 shadow-lg shadow-cyan-500/30 mb-4">
              <Shield className="w-11 h-11 text-white" />
            </div>
            <h1 className="text-3xl font-bold tracking-tight">SyncPower CyberSentry</h1>
            <p className="text-cyan-400 text-sm mt-1">Mobile Security & VPN</p>
            <p className="text-slate-500 text-xs mt-2">{ISSUER_NAME}</p>
          </div>

          {/* Language selection */}
          <div className="bg-slate-900/50 backdrop-blur border border-slate-800 rounded-2xl p-6">
            <div className="flex items-center gap-2 mb-4">
              <Globe className="w-5 h-5 text-cyan-400" />
              <h2 className="font-semibold">{t("chooseLanguage")}</h2>
            </div>
            <div className="grid grid-cols-2 gap-2 max-h-[340px] overflow-y-auto pr-1">
              {LANGUAGES.map((l) => (
                <button
                  key={l.code}
                  onClick={() => handleLanguageSelect(l.code)}
                  className={`flex items-center gap-2 px-3 py-2.5 rounded-lg text-sm transition-all border ${
                    lang === l.code
                      ? "bg-cyan-500/15 border-cyan-500/40 text-cyan-300"
                      : "bg-slate-800/40 border-slate-800 text-slate-300 hover:border-slate-700"
                  }`}
                >
                  <span className="text-lg">{l.flag}</span>
                  <span className="flex-1 text-left">{l.name}</span>
                  {lang === l.code && <Check className="w-4 h-4" />}
                </button>
              ))}
            </div>
            <button
              onClick={handleLanguageContinue}
              className="w-full mt-5 py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium hover:opacity-90 transition-opacity flex items-center justify-center gap-2"
            >
              {t("getStarted")}
              <ChevronRight className="w-5 h-5" />
            </button>
            <button
              onClick={() => navigate("/guest")}
              className="w-full mt-2.5 py-2.5 rounded-xl border border-slate-700 text-slate-400 text-sm hover:bg-slate-800/40 transition-colors"
            >
              {t("continueAsGuest")}
            </button>
          </div>

          <p className="text-center text-xs text-slate-600 mt-6">
            {t("appVersion")}: <span className="font-mono text-slate-500">{APP_VERSION}</span>
          </p>
        </div>
      </div>
    );
  }

  // Intro slides
  const slide = introSlides[introIndex];
  const SlideIcon = slide.icon;

  return (
    <div className="min-h-screen bg-[#080c14] text-slate-100 flex flex-col items-center justify-center p-6 relative overflow-hidden">
      <div className={`absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[500px] h-[500px] bg-gradient-to-br ${slide.gradient} opacity-10 rounded-full blur-[120px] pointer-events-none transition-all duration-500`} />

      <button onClick={handleIntroSkip} className="absolute top-6 right-6 text-sm text-slate-500 hover:text-slate-300 transition-colors z-10">
        {t("skip")}
      </button>

      <div className="relative z-10 max-w-md w-full text-center">
        <div className={`inline-flex items-center justify-center w-28 h-28 rounded-3xl bg-gradient-to-br ${slide.gradient} shadow-2xl mb-8 transition-all duration-500`}>
          <SlideIcon className="w-14 h-14 text-white" />
        </div>

        <h2 className="text-2xl font-bold mb-3">{t(slide.titleKey)}</h2>
        <p className="text-slate-400 leading-relaxed mb-10">{t(slide.descKey)}</p>

        {/* Dots */}
        <div className="flex items-center justify-center gap-2 mb-8">
          {introSlides.map((_, i) => (
            <div
              key={i}
              className={`h-2 rounded-full transition-all duration-300 ${
                i === introIndex ? "w-8 bg-cyan-400" : "w-2 bg-slate-700"
              }`}
            />
          ))}
        </div>

        <div className="space-y-2">
          <button
            onClick={handleIntroNext}
            className="w-full max-w-xs mx-auto py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium hover:opacity-90 transition-opacity flex items-center justify-center gap-2"
          >
            {introIndex < introSlides.length - 1 ? t("next") : t("getStarted")}
            <ChevronRight className="w-5 h-5" />
          </button>
          <button
            onClick={() => navigate("/guest")}
            className="max-w-xs mx-auto py-2 rounded-xl border border-slate-700 text-slate-400 text-sm hover:bg-slate-800/40 transition-colors block w-full"
          >
            {t("continueAsGuest")}
          </button>
        </div>
      </div>
    </div>
  );
}