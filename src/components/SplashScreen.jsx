import React, { useEffect, useState } from "react";

// Splash / opener for CyberSentry — shows the new brand logo on app launch,
// fades out after ~2.6s, and shows only once per browser session.
const LOGO_URL =
  "https://media.base44.com/images/public/6aad0a20b112fb71e96e9965/815de2ba7_LogoCyberSentryTapetanapulpit_20260925_133900_0000.png";

export default function SplashScreen() {
  const [show, setShow] = useState(() => !sessionStorage.getItem("cs_splash_seen"));
  const [fading, setFading] = useState(false);

  useEffect(() => {
    if (!show) return;
    const t1 = setTimeout(() => setFading(true), 2100);
    const t2 = setTimeout(() => {
      setShow(false);
      try { sessionStorage.setItem("cs_splash_seen", "1"); } catch (_) {}
    }, 2620);
    return () => { clearTimeout(t1); clearTimeout(t2); };
  }, [show]);

  if (!show) return null;

  return (
    <div
      className={`fixed inset-0 z-[9999] bg-black flex flex-col items-center justify-center transition-opacity duration-500 ${fading ? "opacity-0" : "opacity-100"}`}
      role="img"
      aria-label="CyberSentry — Mobile & Desktop Security Network"
    >
      <img
        src={LOGO_URL}
        alt="CyberSentry"
        className="w-64 max-w-[80vw] object-contain"
        style={{ filter: "drop-shadow(0 0 24px rgba(64,196,255,0.45))" }}
      />
      <p className="mt-6 text-[11px] tracking-[0.3em] text-blue-400/80 font-semibold uppercase">
        Mobile &amp; Desktop Security Network
      </p>
      <p className="absolute bottom-5 right-5 text-[9px] tracking-widest text-white/55 uppercase">
        Integrated Sync-Power Services
      </p>
    </div>
  );
}