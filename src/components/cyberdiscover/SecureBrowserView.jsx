import React, { useState, useEffect, useRef } from "react";
import {
  RotateCw,
  Home,
  Shield,
  ShieldCheck,
  Lock,
  LockOpen,
  Copy,
  Star,
  BookOpen,
  Maximize2,
  Minimize2,
  ExternalLink,
  Film,
  ShoppingCart,
  Sparkles,
  Smartphone,
  Monitor,
  Puzzle,
  Moon,
  X,
  Play,
  Search
} from "lucide-react";
import { toast } from "sonner";
import {
  analyzeUrlSecurity,
  isVideoSite,
  isShoppingSite,
  getYouTubeEmbedUrl,
  getYouTubeVideoId,
  getDomainFromUrl
} from "@/lib/cyberScamShield";
import { getDeviceKind } from "@/lib/deviceType";
import { getInstalledExtensions, isExtensionEnabled } from "@/lib/cyberExtensions";
import VideoAssistant from "./VideoAssistant";
import ShoppingAssistant from "./ShoppingAssistant";
import FraudWarningModal from "./FraudWarningModal";
import ReadingMode from "./ReadingMode";
import CyberExtensionsModal from "./CyberExtensionsModal";
import YouTubeAppView from "./YouTubeAppView";
import AmazonAppView from "./AmazonAppView";
import { useLanguage } from "@/lib/LanguageContext";

export default function SecureBrowserView({
  url,
  title,
  onNavigate,
  onBackHome,
  onToggleFav,
  isFav,
  profile
}) {
  const { t, lang } = useLanguage();
  const [currentUrl, setCurrentUrl] = useState(url);
  const [reloadKey, setReloadKey] = useState(0);
  const [fullscreen, setFullscreen] = useState(false);
  const [theaterMode, setTheaterMode] = useState(false);
  const [activeTabTool, setActiveTabTool] = useState(() => {
    if (isVideoSite(url)) return "video";
    if (isShoppingSite(url)) return "shopping";
    return null;
  });
  const [showSecurityAudit, setShowSecurityAudit] = useState(false);
  const [showIframeNotice, setShowIframeNotice] = useState(true);
  const [readingMode, setReadingMode] = useState(false);
  const [bypassedScam, setBypassedScam] = useState(false);
  const [extensionsOpen, setExtensionsOpen] = useState(false);
  const [installedExts, setInstalledExts] = useState(() => getInstalledExtensions());

  // Device detection & responsive mode
  const detectedKind = getDeviceKind(); // "phone" | "computer"
  const [deviceMode, setDeviceMode] = useState("auto"); // "auto" | "phone" | "computer"

  const effectiveDevice = deviceMode === "auto" ? detectedKind : deviceMode;

  const iframeRef = useRef(null);

  // Security analysis
  const security = analyzeUrlSecurity(currentUrl);
  const isVideo = isVideoSite(currentUrl);
  const isShopping = isShoppingSite(currentUrl);
  const domain = getDomainFromUrl(currentUrl);

  // Extension status
  const darkMatrixActive = isExtensionEnabled("dark_matrix_inverter");
  const ghostGuardActive = isExtensionEnabled("notrack_ghost_guard");
  const activeExtCount = installedExts.filter((e) => e.enabled).length;

  // YouTube Full-Site and Embed Handling ("Otwieraj całą stronę YouTube")
  const isYouTubeSite =
    domain === "youtube.com" || domain === "youtu.be" || domain.endsWith(".youtube.com");
  const specificVideoEmbedUrl = getYouTubeEmbedUrl(currentUrl);
  const ytVideoId = getYouTubeVideoId(currentUrl);
  const hasSpecificVideo = Boolean(ytVideoId && specificVideoEmbedUrl);
  // Default to full site ("full_site") so user always gets the whole YouTube page!
  const [youtubeMode, setYoutubeMode] = useState("full_site");
  const [ytSearchQuery, setYtSearchQuery] = useState("");

  useEffect(() => {
    setCurrentUrl(url);
    setBypassedScam(false);
    // When navigating to YouTube, always default to full site
    setYoutubeMode("full_site");
    if (isVideoSite(url)) setActiveTabTool("video");
    else if (isShoppingSite(url)) setActiveTabTool("shopping");
    else setActiveTabTool(null);
  }, [url]);

  useEffect(() => {
    const handleExtChange = (e) => {
      setInstalledExts(e.detail || getInstalledExtensions());
    };
    window.addEventListener("cyber_extensions_changed", handleExtChange);
    return () => window.removeEventListener("cyber_extensions_changed", handleExtChange);
  }, []);

  const handleReload = () => {
    setReloadKey((k) => k + 1);
    toast.info(lang === "pl" ? "Odświeżono bezpieczny podgląd strony" : lang === "es" ? "Vista previa segura actualizada" : "Secure preview reloaded");
  };

  const copyUrl = () => {
    navigator.clipboard.writeText(currentUrl);
    toast.success(lang === "pl" ? "Skopiowano zabezpieczony adres URL" : lang === "es" ? "URL segura copiada" : "Secure URL copied");
  };

  const openInSecureWindow = () => {
    const ALLOWED_HOSTS = []; // ACTION REQUIRED: Add your allowed hosts before merging
    const isSafeExternalUrl = (u, allowedHosts) => {
      if (!u) return false;
      try {
        const parsed = new URL(String(u).replace(/[\t\n\r]/g, ""));
        if (parsed.protocol !== "http:" && parsed.protocol !== "https:") return false;
        return allowedHosts.some((h) => parsed.hostname === h || parsed.hostname.endsWith("." + h));
      } catch (e) { return false; }
    };
    if (!isSafeExternalUrl(currentUrl, ALLOWED_HOSTS)) {
      return;
    }
    window.open(currentUrl, "_blank", "noopener,noreferrer");
    toast.success(lang === "pl" ? "Otwarto w izolowanym oknie przeglądarki" : lang === "es" ? "Abierto en ventana aislada" : "Opened in isolated browser window");
  };

  const toggleDeviceMode = () => {
    if (deviceMode === "auto") {
      setDeviceMode("computer");
      toast.info(lang === "pl" ? "Dopasowano do wersji: Komputer / Laptop (Pełna szerokość PC)" : lang === "es" ? "Adaptado para PC / Portátil" : "Viewport adapted: Computer / Laptop (Full PC width)");
    } else if (deviceMode === "computer") {
      setDeviceMode("phone");
      toast.info(lang === "pl" ? "Dopasowano do wersji: Telefon (Kompaktowy widok mobilny)" : lang === "es" ? "Adaptado para Teléfono" : "Viewport adapted: Phone (Compact mobile view)");
    } else {
      setDeviceMode("auto");
      toast.info(lang === "pl" ? `Automatyczne dopasowanie do urządzenia (Wykryto: ${detectedKind === "phone" ? "Telefon" : "Komputer PC"})` : lang === "es" ? `Adaptación automática (Detectado: ${detectedKind === "phone" ? "Teléfono" : "PC"})` : `Automatic device adaptation (Detected: ${detectedKind === "phone" ? "Phone" : "PC"})`);
    }
  };

  return (
    <div
      className={`w-full flex flex-col bg-slate-950/95 border border-white/15 shadow-2xl overflow-hidden transition-all duration-300 ${
        fullscreen
          ? "fixed inset-0 z-50 rounded-none h-screen"
          : effectiveDevice === "phone" && deviceMode === "phone"
          ? "max-w-[440px] mx-auto min-h-[calc(100dvh-130px)] h-[calc(100dvh-130px)] rounded-3xl border-2 border-slate-700 my-2"
          : "w-full max-w-none min-h-[calc(100dvh-130px)] h-[calc(100dvh-130px)] rounded-2xl my-1"
      }`}
    >
      {/* 1. TOP RESPONSIVE BROWSER TOOLBAR */}
      <div className="flex flex-wrap items-center justify-between gap-2 px-3 py-2 bg-slate-900/95 border-b border-white/10 shrink-0 select-none">
        {/* Navigation & Home buttons */}
        <div className="flex items-center gap-1">
          <button
            onClick={onBackHome}
            className="p-2 rounded-xl text-slate-300 hover:text-white hover:bg-white/10 transition"
            title={t("browserHomeTitle")}
          >
            <Home className="w-4 h-4 text-cyan-400" />
          </button>
          <button
            onClick={handleReload}
            className="p-2 rounded-xl text-slate-300 hover:text-white hover:bg-white/10 transition"
            title={t("refreshPageTitle")}
          >
            <RotateCw className="w-4 h-4" />
          </button>
        </div>

        {/* Security badge + Address Bar */}
        <div className="flex-1 min-w-[200px] sm:min-w-[280px] flex items-center gap-2 px-3 py-1.5 rounded-xl bg-black/60 border border-white/15 text-xs">
          <span className="flex-1 font-mono text-slate-200 truncate select-all text-xs">
            {domain}
          </span>
        </div>
      </div>

      {/* 4. MAIN FULL-PAGE VIEWPORT */}
      <div className={`flex-1 relative bg-black flex flex-col overflow-hidden`}>
          <>
            {/* If Scam / Fraud detected and not bypassed: Show CyberSentry Interstitial */}
            {!security.safe && !bypassedScam ? (
              <div className="flex-1 flex items-center justify-center p-4 overflow-y-auto">
                <FraudWarningModal
                  securityInfo={security}
                  onGoBack={onBackHome}
                  onOpenReader={() => setReadingMode(true)}
                  onProceedAnyway={() => {
                    setBypassedScam(true);
                    toast.warning("Kontynuujesz przeglądanie w trybie izolacji");
                  }}
                />
              </div>
            ) : isYouTubeSite || domain.includes("youtube") ? (
              <YouTubeAppView initialUrl={currentUrl} onNavigate={onNavigate} />
            ) : domain.includes("amazon") || (isShopping && domain.includes("amazon")) ? (
              <AmazonAppView />
            ) : readingMode ? (
              /* Safe Reader Mode View */
              <div className="flex-1 p-3 overflow-y-auto">
                <ReadingMode url={currentUrl} />
              </div>
            ) : (
              /* Standard Web Page View with Sandboxed Frame */
              <div className="flex-1 relative w-full h-full bg-white transition-all overflow-auto">
                <iframe
                  ref={iframeRef}
                  key={`frame-${reloadKey}`}
                  src={currentUrl}
                  title={title || "CyberDiscovery Secure Browser"}
                  sandbox="allow-scripts allow-same-origin allow-forms allow-popups allow-presentation"
                  className="w-full h-full border-0 bg-white"
                  referrerPolicy="no-referrer"
                  allow="accelerometer; autoplay; camera; encrypted-media; geolocation; gyroscope; microphone; midi; payment; picture-in-picture; usb"
                />
              </div>
            )}
          </>
      </div>

      {/* 5. BOTTOM STATUS BAR */}
      <div className="flex flex-wrap items-center justify-between px-3 py-1.5 bg-slate-950 border-t border-white/10 text-[11px] text-slate-400 shrink-0 select-none">
        <div className="flex items-center gap-2">
          <span className="flex items-center gap-1 text-emerald-400 font-medium">
            <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
            CyberSentry Real-time Protection
          </span>
          <span className="text-slate-600 hidden sm:inline">•</span>
          <span className="text-slate-400 hidden sm:inline">
            Mode: {effectiveDevice === "phone" ? "Mobile (Phone)" : "Desktop (PC / Laptop)"}
          </span>
        </div>

        <div className="flex items-center gap-3">
          {darkMatrixActive && (
            <span className="text-violet-400 flex items-center gap-1">
              <Moon className="w-3 h-3" /> Dark Matrix active
            </span>
          )}
          {isVideo && (
            <span className="text-red-400 flex items-center gap-1">
              <Film className="w-3 h-3" /> YouTube Turbo Enhancer
            </span>
          )}
          {isShopping && (
            <span className="text-amber-400 flex items-center gap-1">
              <ShoppingCart className="w-3 h-3" /> Amazon Radar
            </span>
          )}
          <span className="text-cyan-400 font-mono">CyberDiscovery Browse</span>
        </div>
      </div>

      {/* CyberDiscovery Web Extensions Modal */}
      <CyberExtensionsModal
        open={extensionsOpen}
        onClose={() => setExtensionsOpen(false)}
      />
    </div>
  );
}
