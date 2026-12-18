import React, { useState, useEffect, useMemo } from "react";
import { useNavigate } from "react-router-dom";
import { PhoneCall, Phone, MessageSquare, Smartphone, Wallet, Zap, Cpu, Share2, Sliders, Globe, Server } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { audioSynth } from "@/lib/audioSynth";
import { useRefresh } from "@/lib/refreshContext";
import { useLanguage } from "@/lib/LanguageContext";
import DialerTab from "@/components/mobile/DialerTab";
import SmsTab from "@/components/mobile/SmsTab";
import NumbersTab from "@/components/mobile/NumbersTab";
import RegistryModal from "@/components/mobile/RegistryModal";
import IncomingCallOverlay from "@/components/mobile/IncomingCallOverlay";
import VirtualEsimSlotCard from "@/components/mobile/VirtualEsimSlotCard";
import HomeMeshTunnelCard from "@/components/mobile/HomeMeshTunnelCard";
import PermissionsRadarChart from "@/components/mobile/PermissionsRadarChart";
import MobileContractModal from "@/components/mobile/MobileContractModal";
import EsimAccessPanel from "@/components/mobile/EsimAccessPanel";
import ResellPortalHub from "@/components/mobile/ResellPortalHub";
import {
  generateRegistrationContract,
  archiveContract,
  getArchivedContracts,
  cancelArchivedContract,
} from "@/lib/syncpowerMobile";
import { toast } from "@/components/ui/use-toast";

const PLAN_MAX = { free: 1, pro: 5, ultimate: 15, business: 15 };
const INITIAL_NUMBERS = [
  {
    phone_number: "+48 732 998 102",
    label: "Main eSIM (Private)",
    type: "standard",
    esim_slot: "eSIM 1",
    is_active: true,
    carrier: "SyncPower Mobile LTE/5G",
    iccid: "894801239821049210F",
    verified_apps: "WhatsApp, Signal, Telegram",
  },
  {
    phone_number: "+48 700 000 000",
    label: "VIP Business Suffix 000",
    type: "premium",
    esim_slot: "eSIM 2",
    is_active: false,
    carrier: "SyncPower Business Direct",
    iccid: "894801239821049990F",
    verified_apps: "WhatsApp Business, Viber",
  },
];

export default function Mobile() {
  const { t, lang } = useLanguage();
  const [profile, setProfile] = useState(null);
  const [phoneNumbers, setPhoneNumbers] = useState([]);
  const [activeNumberId, setActiveNumberId] = useState(null);
  const [smsInbox, setSmsInbox] = useState([]);
  const [callHistory, setCallHistory] = useState([]);
  const [subTab, setSubTab] = useState("calls");
  const [loading, setLoading] = useState(true);
  const [balance, setBalance] = useState(0);
  const navigate = useNavigate();
  const { setRefreshHandler } = useRefresh();

  // Dialer / call state
  const [dialpadInput, setDialpadInput] = useState("");
  const [callState, setCallState] = useState("idle");
  const [activeCallInfo, setActiveCallInfo] = useState(null);
  const [callDuration, setCallDuration] = useState(0);
  const [isMuted, setIsMuted] = useState(false);
  const [isSpeaker, setIsSpeaker] = useState(false);

  // SMS compose
  const [newSmsNumber, setNewSmsNumber] = useState("");
  const [newSmsText, setNewSmsText] = useState("");

  // Registry audit
  const [registryOpen, setRegistryOpen] = useState(false);
  const [auditing, setAuditing] = useState(false);
  const [auditStep, setAuditStep] = useState(0);
  const [auditedData, setAuditedData] = useState(null);

  // Contract viewer modal
  const [contractModalOpen, setContractModalOpen] = useState(false);
  const [selectedContract, setSelectedContract] = useState(null);

  const loadAll = async () => {
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      const p = profiles[0] || { id: me.id, package_tier: "free" };
      setProfile(p);
      setBalance(p.mobile_credits || 0);
      const nums = await base44.entities.PhoneNumber.filter({ profile_id: p.id });
      if (nums.length === 0) {
        const max = PLAN_MAX[p.package_tier || "free"] ?? 1;
        const toSeed = INITIAL_NUMBERS.slice(0, Math.max(1, Math.min(INITIAL_NUMBERS.length, max)));
        const seeded = await Promise.all(
          toSeed.map((n) => base44.entities.PhoneNumber.create({ ...n, profile_id: p.id }))
        );
        setPhoneNumbers(seeded);
        setActiveNumberId(seeded[0].id);

        // Auto-archive initial contracts in the current language
        seeded.forEach((num) => {
          const c = generateRegistrationContract({
            user: p,
            number: num,
            type: num.esim_slot?.includes("1") ? "esim" : "virtual",
            lang,
          });
          archiveContract(c);
        });
      } else {
        setPhoneNumbers(nums);
        const active = nums.find((n) => n.is_active) || nums[0];
        setActiveNumberId(active.id);
      }
      const sms = await base44.entities.SmsMessage.filter({ profile_id: p.id }, "-created_date", 50);
      setSmsInbox(sms);
      const calls = await base44.entities.CallLog.filter({ profile_id: p.id }, "-created_date", 50);
      setCallHistory(calls);
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, [lang]);

  useEffect(() => {
    setRefreshHandler(loadAll);
    return () => setRefreshHandler(null);
  }, [setRefreshHandler]);

  useEffect(() => {
    let timer = null;
    if (callState === "in_call") {
      timer = setInterval(() => setCallDuration((d) => d + 1), 1000);
    } else {
      setCallDuration(0);
    }
    return () => clearInterval(timer);
  }, [callState]);

  useEffect(() => {
    if (callState === "incoming") audioSynth.startRingtone();
    else audioSynth.stopRingtone();
    return () => audioSynth.stopRingtone();
  }, [callState]);

  const activeNumber = useMemo(
    () => phoneNumbers.find((n) => n.id === activeNumberId) || phoneNumbers[0],
    [phoneNumbers, activeNumberId]
  );

  const plan = profile?.package_tier || "free";
  const maxNumbers = PLAN_MAX[plan] ?? 1;

  const isEsimActive = useMemo(() => {
    return (
      activeNumber?.esim_slot?.toLowerCase().includes("esim 1") ||
      activeNumber?.type === "esim"
    );
  }, [activeNumber]);

  const deductCredits = async (n) => {
    if (!profile) return;
    const newBalance = Math.max(0, (profile.mobile_credits || 0) - n);
    try {
      await base44.entities.UserProfile.update(profile.id, { mobile_credits: newBalance });
      setProfile({ ...profile, mobile_credits: newBalance });
      setBalance(newBalance);
    } catch (e) {
      console.error("deductCredits failed", e);
    }
  };

  const handleDial = (num) => {
    const number = typeof num === "string" ? num : dialpadInput;
    if (!number?.trim() || !activeNumber) return;

    // For virtual numbers, require at least 1 credit (4p)
    if (!isEsimActive && (profile?.mobile_credits || 0) <= 0) {
      audioSynth.playTone(250, "sawtooth", 0.2);
      toast({
        title: t("noBalanceAlert"),
        description: t("noBalanceDesc"),
        variant: "destructive",
      });
      return;
    }

    audioSynth.playTone(600, "sine", 0.2);
    const callName = lang === "pl" ? "Połączenie Głosowe" : lang === "es" ? "Llamada de Voz" : "Voice Call";
    setActiveCallInfo({ number, name: callName, isOutgoing: true });
    setCallState("calling");
    setTimeout(() => {
      setCallState("in_call");
      audioSynth.playTone(750, "sine", 0.1);
    }, 2000);
  };

  const handleSimulateIncoming = () => {
    const socName = lang === "pl" ? "Centrum Bezpieczeństwa" : lang === "es" ? "Centro de Seguridad" : "Security Operations Center";
    setActiveCallInfo({ number: "+48 601 992 100", name: socName, isOutgoing: false });
    setCallState("incoming");
  };

  const handleAnswer = () => {
    audioSynth.stopRingtone();
    audioSynth.playTone(880, "sine", 0.15);
    setCallState("in_call");
  };

  const handleHangup = async () => {
    audioSynth.stopRingtone();
    audioSynth.playTone(350, "sawtooth", 0.2);
    const tempId = `call-${Date.now()}`;
    if (activeCallInfo && profile) {
      const optimistic = {
        id: tempId,
        profile_id: profile.id,
        phone_number: activeCallInfo.number,
        contact_name: activeCallInfo.name,
        call_type: activeCallInfo.isOutgoing ? "outgoing" : "incoming",
        call_time: new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }),
        duration: `${Math.floor(callDuration / 60)}:${String(callDuration % 60).padStart(2, "0")}`,
      };
      setCallHistory((prev) => [optimistic, ...prev]);
      try {
        await base44.entities.CallLog.create({
          profile_id: profile.id,
          phone_number: optimistic.phone_number,
          contact_name: optimistic.contact_name,
          call_type: optimistic.call_type,
          call_time: optimistic.call_time,
          duration: optimistic.duration,
        });
        const calls = await base44.entities.CallLog.filter({ profile_id: profile.id }, "-created_date", 50);
        setCallHistory(calls);
      } catch (e) {
        setCallHistory((prev) => prev.filter((c) => c.id !== tempId));
        toast({ title: "Call log failed to save", description: e.message || "Please try again.", variant: "destructive" });
      }

      // Billing: Virtual numbers charge 4 pence per minute. eSIM uses operator package.
      if (activeCallInfo?.isOutgoing) {
        if (!isEsimActive) {
          const usedMin = Math.max(1, Math.ceil(callDuration / 60));
          await deductCredits(usedMin);
          toast({
            title: lang === "pl" ? "Połączenie z Wirtualnego Numeru Rozliczone" : lang === "es" ? "Llamada de Número Virtual Facturada" : "Virtual Number Call Billed",
            description: lang === "pl"
              ? `Czas: ${usedMin} min • Taryfa 4p/min: pobrano ${usedMin * 4} pensów (£${(usedMin * 0.04).toFixed(2)}).`
              : lang === "es"
              ? `Duración: ${usedMin} min • Tarifa 4p/min: cobrados ${usedMin * 4} peniques (£${(usedMin * 0.04).toFixed(2)}).`
              : `Duration: ${usedMin} min • Rate 4p/min: charged ${usedMin * 4} pence (£${(usedMin * 0.04).toFixed(2)}).`,
          });
        } else {
          toast({
            title: lang === "pl" ? "Połączenie eSIM (Operator)" : lang === "es" ? "Llamada eSIM (Operador)" : "eSIM Call (Carrier)",
            description: lang === "pl"
              ? "Połączenie zrealizowane w ramach nielimitowanego pakietu operatora eSIM (0 pensów dodatkowo)."
              : lang === "es"
              ? "Llamada realizada dentro del paquete ilimitado del operador eSIM (sin coste adicional)."
              : "Call completed under the unlimited eSIM carrier plan (0 pence additional fee).",
          });
        }
      }
    }
    setCallState("idle");
    setActiveCallInfo(null);
  };

  const handleSimulateWhatsApp = async () => {
    if (!activeNumber || !profile) return;
    const raw = Math.floor(100000 + Math.random() * 900000).toString();
    const otp = `${raw.slice(0, 3)}-${raw.slice(3)}`;
    const msgText = lang === "pl"
      ? `Twój kod weryfikacyjny WhatsApp dla ${activeNumber.phone_number}: ${otp}. Wpisz go w aplikacji, aby aktywować profil bez fizycznej karty SIM.`
      : lang === "es"
      ? `Tu código de verificación de WhatsApp para ${activeNumber.phone_number}: ${otp}. Introdúcelo en la app para activar el perfil sin SIM física.`
      : `Your WhatsApp verification code for ${activeNumber.phone_number}: ${otp}. Enter it in the app to activate your profile without a physical SIM.`;

    const created = await base44.entities.SmsMessage.create({
      profile_id: profile.id,
      sender: "WhatsApp",
      sender_type: "company",
      message_text: msgText,
      otp_code: otp,
      target_number: activeNumber.phone_number,
      is_read: false,
    });
    setSmsInbox((prev) => [created, ...prev]);
    audioSynth.playTone(950, "sine", 0.15);
  };

  const handleSimulateShortCode = async () => {
    if (!activeNumber || !profile) return;
    const otp = Math.floor(1000 + Math.random() * 9000).toString();
    const msgText = lang === "pl"
      ? `SyncPower OTP [73337]: Kod zatwierdzenia profilu eSIM i połączeń głosowych: ${otp}. Nie udostępniaj kodu.`
      : lang === "es"
      ? `SyncPower OTP [73337]: Código de confirmación de perfil eSIM y llamadas de voz: ${otp}. No compartas este código.`
      : `SyncPower OTP [73337]: Confirmation code for eSIM profile and voice calls: ${otp}. Do not share this code.`;

    const created = await base44.entities.SmsMessage.create({
      profile_id: profile.id,
      sender: "73337",
      sender_type: "shortcode",
      message_text: msgText,
      otp_code: otp,
      target_number: activeNumber.phone_number,
      is_read: false,
    });
    setSmsInbox((prev) => [created, ...prev]);
    audioSynth.playTone(850, "sine", 0.12);
  };

  const handleSendCustomSms = async () => {
    if (!newSmsNumber.trim() || !newSmsText.trim() || !activeNumber || !profile) return;
    if (!isEsimActive && (profile.mobile_credits || 0) <= 0) {
      audioSynth.playTone(250, "sawtooth", 0.2);
      toast({
        title: t("noBalanceAlert"),
        description: t("noBalanceDesc"),
        variant: "destructive"
      });
      return;
    }
    const tempId = `sms-${Date.now()}`;
    const myTag = lang === "pl" ? "JA" : lang === "es" ? "YO" : "ME";
    const toTag = lang === "pl" ? "Do" : lang === "es" ? "Para" : "To";
    const optimistic = {
      id: tempId,
      profile_id: profile.id,
      sender: `${myTag} (${activeNumber.phone_number})`,
      sender_type: "user",
      message_text: `${toTag} ${newSmsNumber}: ${newSmsText}`,
      target_number: newSmsNumber,
      is_outgoing: true,
      is_read: true,
    };
    setSmsInbox((prev) => [optimistic, ...prev]);
    setNewSmsText("");
    audioSynth.playTone(700, "sine", 0.1);
    try {
      const created = await base44.entities.SmsMessage.create({
        profile_id: profile.id,
        sender: optimistic.sender,
        sender_type: "user",
        message_text: optimistic.message_text,
        target_number: optimistic.target_number,
        is_outgoing: true,
        is_read: true,
      });
      setSmsInbox((prev) => prev.map((m) => (m.id === tempId ? created : m)));
      if (!isEsimActive) deductCredits(1);
    } catch (e) {
      setSmsInbox((prev) => prev.filter((m) => m.id !== tempId));
      toast({ title: "SMS failed to send", description: e.message || "Please try again.", variant: "destructive" });
    }
  };

  const handleCopyOtp = (code) => {
    try {
      const tA = document.createElement("textarea");
      tA.value = code;
      document.body.appendChild(tA);
      tA.select();
      document.execCommand("copy");
      document.body.removeChild(tA);
      audioSynth.playTone(850, "sine", 0.08);
      toast({ title: t("copiedOtpToast"), description: code });
    } catch (e) {}
  };

  // Add number and generate official contract
  const handleAddNumber = async (isPremium = false) => {
    if (!profile || phoneNumbers.length >= maxNumbers) {
      audioSynth.playTone(250, "sawtooth", 0.2);
      toast({ title: t("limitReached"), description: t("upgradeToPlanToAddNumbers"), variant: "destructive" });
      return;
    }
    let generated, label;
    if (isPremium) {
      const seq = String(phoneNumbers.filter((n) => n.type === "premium").length + 1).padStart(3, "0");
      generated = `+48 700 000 ${seq}`;
      label = lang === "pl" ? `Firma Premium (Końcówka ${seq})` : lang === "es" ? `VIP Negocios (Sufijo ${seq})` : `VIP Business (Suffix ${seq})`;
    } else {
      const rnd = Math.floor(100000 + Math.random() * 900000);
      generated = `+48 732 ${rnd.toString().slice(0, 3)} ${rnd.toString().slice(3)}`;
      label = lang === "pl" ? `Wirtualny 2. Numer #${phoneNumbers.length + 1}` : lang === "es" ? `2º Número Virtual #${phoneNumbers.length + 1}` : `Virtual 2nd Number #${phoneNumbers.length + 1}`;
    }

    const created = await base44.entities.PhoneNumber.create({
      profile_id: profile.id,
      phone_number: generated,
      label,
      type: isPremium ? "premium" : "standard",
      esim_slot: `v-eUICC Slot ${phoneNumbers.length + 1}`,
      is_active: false,
      carrier: isPremium ? "SyncPower Business Direct" : "SyncPower Mobile CyberSentry Network",
      iccid: `894801239821${Math.floor(1000000 + Math.random() * 9000000)}F`,
      verified_apps: "WhatsApp, Signal, Telegram, Viber",
    });

    setPhoneNumbers((prev) => [...prev, created]);

    // Generate and archive official registration contract
    const contract = generateRegistrationContract({
      user: profile,
      number: created,
      type: "virtual",
      lang,
    });
    archiveContract(contract);
    setSelectedContract(contract);
    setContractModalOpen(true);

    audioSynth.playTone(900, "sine", 0.15);
    toast({
      title: t("numberRegisteredToast"),
      description: lang === "pl"
        ? `Przydzielono numer ${generated}. Sporządzono oficjalny kontrakt rejestracyjny.`
        : lang === "es"
        ? `Número asignado: ${generated}. Contrato oficial de registro generado.`
        : `Assigned number ${generated}. Official registration contract drafted.`,
    });
  };

  const handleSetActive = async (id) => {
    setActiveNumberId(id);
    audioSynth.playTone(800, "sine", 0.1);
    for (const n of phoneNumbers) {
      if (n.is_active !== (n.id === id)) {
        try {
          await base44.entities.PhoneNumber.update(n.id, { is_active: n.id === id });
        } catch (e) {}
      }
    }
    setPhoneNumbers((prev) => prev.map((n) => ({ ...n, is_active: n.id === id })));
  };

  // View contract for number
  const handleViewContract = (num) => {
    const list = getArchivedContracts();
    const existing = list.find((c) => c.number?.phone_number === num.phone_number);
    if (existing) {
      setSelectedContract(existing);
    } else {
      const generated = generateRegistrationContract({
        user: profile,
        number: num,
        type: num.esim_slot?.includes("1") ? "esim" : "virtual",
        lang,
      });
      archiveContract(generated);
      setSelectedContract(generated);
    }
    setContractModalOpen(true);
  };

  // Cancel contract & delete number
  const handleCancelContract = async (numOrContract) => {
    const phone = numOrContract.phone_number || numOrContract.number?.phone_number;
    const targetNum = phoneNumbers.find((n) => n.phone_number === phone);

    if (targetNum) {
      await base44.entities.PhoneNumber.delete(targetNum.id);
      const remaining = phoneNumbers.filter((n) => n.id !== targetNum.id);
      setPhoneNumbers(remaining);
      if (activeNumberId === targetNum.id && remaining[0]) {
        setActiveNumberId(remaining[0].id);
      }
    }

    if (numOrContract.contract_id) {
      cancelArchivedContract(numOrContract.contract_id);
    }

    setContractModalOpen(false);
    audioSynth.playTone(350, "sine", 0.15);
    toast({
      title: t("contractCancelledToast"),
      description: lang === "pl"
        ? `Numer ${phone} został usunięty z Twojego konta i zwrócony do wolnej puli telekomunikacyjnej.`
        : lang === "es"
        ? `El número ${phone} ha sido eliminado de tu cuenta y devuelto a la reserva de telecomunicaciones.`
        : `Number ${phone} has been removed from your account and returned to the telecom pool.`,
    });
  };

  const handleStartRegistry = () => {
    setRegistryOpen(true);
    setAuditing(true);
    setAuditStep(1);
    setAuditedData(null);
    audioSynth.playTone(600, "sine", 0.1);
    const candidate = "+48 732 401 889";
    setTimeout(() => { setAuditStep(2); audioSynth.playTone(700, "sine", 0.08); }, 700);
    setTimeout(() => { setAuditStep(3); audioSynth.playTone(800, "sine", 0.08); }, 1500);
    setTimeout(() => { setAuditStep(4); audioSynth.playTone(900, "sine", 0.08); }, 2300);
    setTimeout(() => {
      setAuditing(false);
      setAuditStep(5);
      setAuditedData({
        phone_number: candidate,
        uke_status: lang === "pl" ? "Pula Wolna (Zasób SyncPower MVNO)" : lang === "es" ? "Rango Libre (SyncPower MVNO)" : "Unassigned Pool (SyncPower MVNO)",
        hlr_status: lang === "pl" ? "Brak abonenta (IMSI: Czysty)" : lang === "es" ? "Sin abonado (IMSI: Limpio)" : "No subscriber (IMSI: Clean/Unassigned)",
        whatsapp_status: lang === "pl" ? "Niezarejestrowany (100% czysty)" : lang === "es" ? "No registrado (100% limpio)" : "Unregistered (100% clean)",
        spam_score: "0% (Clean / No telemarketing history)",
        iccid: "894801239821889410F",
        esim_slot: "v-eUICC Slot 2",
      });
      audioSynth.playTone(1000, "triangle", 0.25);
    }, 3100);
  };

  const handleClaimAudited = async () => {
    if (!auditedData || !profile) return;
    if (phoneNumbers.some((n) => n.phone_number === auditedData.phone_number)) {
      setRegistryOpen(false);
      return;
    }
    if (phoneNumbers.length >= maxNumbers) {
      audioSynth.playTone(250, "sawtooth", 0.2);
      toast({ title: t("limitReached"), variant: "destructive" });
      return;
    }
    const defaultLabel = lang === "pl" ? "SyncPower Wirtualny Numer 2 (Czysty Rejestr)" : lang === "es" ? "SyncPower Número Virtual 2 (Registro Limpio)" : "SyncPower Virtual Number 2 (Clean Registry)";
    const created = await base44.entities.PhoneNumber.create({
      profile_id: profile.id,
      phone_number: auditedData.phone_number,
      label: defaultLabel,
      type: "standard",
      esim_slot: auditedData.esim_slot,
      is_active: true,
      carrier: "SyncPower Mobile LTE/5G (Certified Registry)",
      iccid: auditedData.iccid,
      verified_apps: "WhatsApp, Signal, Telegram, Viber",
    });
    setPhoneNumbers((prev) => [...prev, created]);
    await handleSetActive(created.id);
    setRegistryOpen(false);

    // Official contract
    const contract = generateRegistrationContract({
      user: profile,
      number: created,
      type: "virtual",
      lang,
    });
    archiveContract(contract);
    setSelectedContract(contract);
    setContractModalOpen(true);

    audioSynth.playTone(950, "sine", 0.2);
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full min-h-[60vh]">
        <div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" />
      </div>
    );
  }

  const subTabs = [
    { id: "calls", label: t("subTabCalls"), icon: Phone },
    { id: "sms", label: `${t("subTabSms")} (${smsInbox.filter((m) => !m.is_read).length})`, icon: MessageSquare },
    { id: "numbers", label: `${t("subTabNumbers")} (${phoneNumbers.length}/${maxNumbers})`, icon: Smartphone },
    { id: "esim_slot", label: t("subTabEsim"), icon: Cpu },
    { id: "esim_access", label: "eSIMAccess MCP", icon: Globe },
    { id: "resell_portal", label: "ResellPortal Hub", icon: Server },
    { id: "hotspot_tunnel", label: t("subTabHotspotTunnel"), icon: Share2 },
    { id: "permissions", label: t("subTabPermissions"), icon: Sliders },
  ];

  const gbpBalance = ((balance * 0.04)).toFixed(2);

  return (
    <div className="p-4 sm:p-6 max-w-5xl mx-auto space-y-6">
      {/* Top Credit & Tariff Balance Bar */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 rounded-3xl bg-gradient-to-r from-emerald-500/10 via-cyan-500/10 to-slate-900 border border-emerald-500/30 px-5 py-4 shadow-lg">
        <div className="flex items-center gap-3">
          <div className="w-11 h-11 rounded-2xl bg-emerald-500/20 border border-emerald-500/40 flex items-center justify-center text-emerald-400">
            <Wallet className="w-6 h-6" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <p className="text-[11px] text-slate-400 uppercase tracking-wider font-mono">
                {t("mobileWallet")}
              </p>
              <span className="text-[10px] font-mono px-2 py-0.5 rounded bg-emerald-500/20 text-emerald-300 font-bold">
                {t("tariffRateBadge")}
              </span>
            </div>
            <div className="flex items-baseline gap-2 mt-0.5">
              <p className="text-xl font-black text-emerald-400 font-mono leading-none">
                £{gbpBalance} <span className="text-xs text-slate-300 font-medium">({balance} {t("virtualMinutes")})</span>
              </p>
              <span className="text-xs text-cyan-400 font-mono">• {t("esimNoLimitCarrier")}</span>
            </div>
          </div>
        </div>

        <button
          onClick={() => navigate("/pricing")}
          className="flex items-center gap-1.5 px-4 py-2.5 rounded-xl bg-emerald-500 hover:bg-emerald-400 text-slate-950 text-xs font-bold transition shadow-md shadow-emerald-500/20"
        >
          <Zap className="w-3.5 h-3.5" />
          <span>{t("topUpBalance")}</span>
        </button>
      </div>

      {/* Main Container */}
      <div className="rounded-3xl bg-slate-900/40 border border-slate-800 p-5 sm:p-6 space-y-5">
        {/* Title Header */}
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 pb-5 border-b border-slate-800">
          <div className="flex items-center gap-3">
            <div className="w-12 h-12 rounded-2xl bg-emerald-500/10 border border-emerald-500/30 flex items-center justify-center text-emerald-400">
              <PhoneCall className="w-6 h-6" />
            </div>
            <div>
              <div className="flex items-center gap-2 flex-wrap">
                <h2 className="text-xl font-bold text-white">{t("mobileCentral")}</h2>
                <span className="px-2 py-0.5 rounded text-[10px] font-mono bg-emerald-500/20 text-emerald-400 border border-emerald-500/30">
                  {t("secondNumberAndEsim")}
                </span>
              </div>
              <p className="text-xs text-slate-400 mt-1">
                {t("mobileSubtitle")}
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <span className="text-xs text-slate-400">{t("activeLineLabel")}:</span>
            <span className="text-sm font-mono font-bold text-emerald-400 bg-emerald-500/10 px-3 py-1 rounded-xl border border-emerald-500/30">
              {activeNumber?.phone_number}
            </span>
          </div>
        </div>

        {/* SubTabs Navigation */}
        <div className="flex flex-wrap gap-2 pb-2 border-b border-slate-800/80">
          {subTabs.map((sub) => {
            const Icon = sub.icon;
            return (
              <button
                key={sub.id}
                onClick={() => {
                  setSubTab(sub.id);
                  audioSynth.playTone(650, "sine", 0.05);
                }}
                className={`flex items-center gap-2 px-3.5 py-2 rounded-xl text-xs font-bold transition ${
                  subTab === sub.id
                    ? "bg-gradient-to-r from-emerald-500 to-teal-600 text-slate-950 shadow-md shadow-emerald-500/20"
                    : "bg-slate-950 text-slate-300 border border-slate-800 hover:border-slate-700"
                }`}
              >
                <Icon className="w-3.5 h-3.5" />
                <span>{sub.label}</span>
              </button>
            );
          })}
        </div>

        {/* Tab 1: Calls */}
        {subTab === "calls" && (
          <DialerTab
            activeNumber={activeNumber}
            dialpadInput={dialpadInput}
            setDialpadInput={setDialpadInput}
            callHistory={callHistory}
            onDial={handleDial}
            onSimulateIncoming={handleSimulateIncoming}
            callState={callState}
            activeCallInfo={activeCallInfo}
            callDuration={callDuration}
            isMuted={isMuted}
            isSpeaker={isSpeaker}
            onToggleMute={() => {
              setIsMuted((m) => !m);
              audioSynth.playTone(500, "sine", 0.05);
            }}
            onToggleSpeaker={() => {
              setIsSpeaker((s) => !s);
              audioSynth.playTone(600, "sine", 0.05);
            }}
            onHangup={handleHangup}
          />
        )}

        {/* Tab 2: SMS & MMS */}
        {subTab === "sms" && (
          <SmsTab
            smsInbox={smsInbox}
            activeNumber={activeNumber}
            newSmsNumber={newSmsNumber}
            setNewSmsNumber={setNewSmsNumber}
            newSmsText={newSmsText}
            setNewSmsText={setNewSmsText}
            onSimulateWhatsApp={handleSimulateWhatsApp}
            onSimulateShortCode={handleSimulateShortCode}
            onSendCustomSms={handleSendCustomSms}
            onCopyOtp={handleCopyOtp}
          />
        )}

        {/* Tab 3: Numbers & Contracts */}
        {subTab === "numbers" && (
          <NumbersTab
            phoneNumbers={phoneNumbers}
            maxNumbersAllowed={maxNumbers}
            plan={plan}
            activeNumberId={activeNumberId}
            onSetActive={handleSetActive}
            onDelete={handleCancelContract}
            onAddStandard={() => handleAddNumber(false)}
            onAddPremium={() => handleAddNumber(true)}
            onStartRegistry={handleStartRegistry}
            onViewContract={handleViewContract}
            onCancelContract={handleCancelContract}
          />
        )}

        {/* Tab 4: Virtual eSIM Slot & IMEI Emulation */}
        {subTab === "esim_slot" && (
          <VirtualEsimSlotCard
            activeNumber={activeNumber}
            onTestCall={() => setSubTab("calls")}
            onTestSms={() => setSubTab("sms")}
          />
        )}

        {/* Tab: eSIMAccess MCP Operator */}
        {subTab === "esim_access" && <EsimAccessPanel profile={profile} />}

        {/* Tab: ResellPortal Hub */}
        {subTab === "resell_portal" && <ResellPortalHub />}

        {/* Tab 5: Hotspot & Remote Home Router Mesh Tunnel */}
        {subTab === "hotspot_tunnel" && <HomeMeshTunnelCard />}

        {/* Tab 6: System Permissions Radar & Interference Limit */}
        {subTab === "permissions" && <PermissionsRadarChart />}
      </div>

      {/* Modals & Overlays */}
      <IncomingCallOverlay
        activeCallInfo={callState === "incoming" ? activeCallInfo : null}
        activeNumber={activeNumber}
        onAnswer={handleAnswer}
        onReject={handleHangup}
      />

      <RegistryModal
        open={registryOpen}
        auditing={auditing}
        auditStep={auditStep}
        auditedData={auditedData}
        onClose={() => setRegistryOpen(false)}
        onClaim={handleClaimAudited}
        onReroll={handleStartRegistry}
      />

      <MobileContractModal
        contract={selectedContract}
        open={contractModalOpen}
        onClose={() => setContractModalOpen(false)}
        onCancelContract={handleCancelContract}
      />
    </div>
  );
}
