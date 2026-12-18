import React, { createContext, useContext, useState, useEffect } from "react";
import { tr as translate, LANGUAGES } from "@/lib/translations";

const LanguageContext = createContext(null);

export function LanguageProvider({ children }) {
  const [lang, setLangState] = useState(() => {
    try {
      // User request: set default English for content, menu, info, feature components, reports
      const vSet = localStorage.getItem("cybersentry_default_lang_v4");
      if (!vSet) {
        localStorage.setItem("cybersentry_default_lang_v4", "1");
        localStorage.setItem("cybersentry_lang", "en");
        localStorage.setItem("cs_browser_lang", "en");
        return "en";
      }
      const saved = localStorage.getItem("cybersentry_lang");
      if (saved && LANGUAGES.some((l) => l.code === saved)) {
        return saved;
      }
    } catch (_) {}
    return "en"; // Default language is English
  });

  const setLang = (newLang) => {
    try {
      localStorage.setItem("cybersentry_lang", newLang);
      localStorage.setItem("cs_browser_lang", newLang);
      window.dispatchEvent(new CustomEvent("cybersentry_lang_changed", { detail: newLang }));
      window.dispatchEvent(new CustomEvent("cs_browser_lang_changed", { detail: newLang }));
    } catch (_) {}
    setLangState(newLang);
  };

  useEffect(() => {
    const handleLangChange = (e) => {
      const nextLang = e.detail || (e.key === "cybersentry_lang" ? e.newValue : null);
      if (nextLang && LANGUAGES.some((l) => l.code === nextLang) && nextLang !== lang) {
        setLangState(nextLang);
      }
    };
    window.addEventListener("cybersentry_lang_changed", handleLangChange);
    window.addEventListener("cs_browser_lang_changed", handleLangChange);
    window.addEventListener("storage", handleLangChange);
    return () => {
      window.removeEventListener("cybersentry_lang_changed", handleLangChange);
      window.removeEventListener("cs_browser_lang_changed", handleLangChange);
      window.removeEventListener("storage", handleLangChange);
    };
  }, [lang]);

  useEffect(() => {
    try {
      localStorage.setItem("cybersentry_lang", lang);
      document.documentElement.lang = lang;
      if (lang === "ar") {
        document.documentElement.dir = "rtl";
      } else {
        document.documentElement.dir = "ltr";
      }
    } catch (_) {}
  }, [lang]);

  const t = (key, fallback) => translate(lang, key, fallback);

  return (
    <LanguageContext.Provider value={{ lang, setLang, t, isRtl: lang === "ar" }}>
      {children}
    </LanguageContext.Provider>
  );
}

export function useLanguage() {
  const ctx = useContext(LanguageContext);
  if (!ctx) {
    return {
      lang: "en",
      setLang: () => {},
      t: (key, fallback) => translate("en", key, fallback),
      isRtl: false,
    };
  }
  return ctx;
}
