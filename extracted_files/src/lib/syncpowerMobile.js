/**
 * SyncPower Mobile Services & Telecom Engine
 * Handles Virtual Second Numbers, eSIM Operators, Billing (4p/min),
 * Contracts, Virtual eUICC / IMEI Emulation, and Home Mesh Tunnel.
 * Supports multi-language contracts (EN default, PL, ES).
 */

export const SYNPOWER_PROVIDER_INFO = {
  company_name: "SyncPower Mobile CyberSentry Network",
  division: "SyncPower Dev&IT Solutions",
  address: "10 Danybanc SA154NS United Kingdom UK [only post]",
  email: "app@cybersentry.syncpowerhost.com",
  telecom_license: "UK-OFCOM / MVNO-SP-88210",
  service_region: "United Kingdom & European Union & Global Roaming",
  logo_url: "https://media.base44.com/images/public/6aad0a20b112fb71e96e9965/fb15a9769_LogoCyberSentryTapetanapulpit_20260926_043006_0000.png"
};

// Tariffs with multi-language descriptions
export function getVirtualNumberTariff(lang = "en") {
  const desc = {
    en: "Virtual number tariff (Second Phone Number): 4 pence / 1 min outgoing call",
    pl: "Taryfa wirtualnego numeru (Second Phone Number): 4 pensy / 1 min połączenia wychodzącego",
    es: "Tarifa de número virtual (Second Phone Number): 4 peniques / 1 min de llamada saliente",
    de: "Virtuelle Nummerntarif (Second Phone Number): 4 Pence / 1 Min ausgehender Anruf",
    fr: "Tarif numéro virtuel (Second Phone Number): 4 pence / 1 min d'appel sortant",
  }[lang] || "Virtual number tariff (Second Phone Number): 4 pence / 1 min outgoing call";

  return {
    rate_per_min_pence: 4,
    rate_per_min_gbp: 0.04,
    currency: "GBP",
    currency_symbol: "£",
    sms_pence: 2,
    mms_pence: 6,
    description: desc
  };
}

export function getEsimOperatorTariff(lang = "en") {
  if (lang === "pl") {
    return {
      plan_name: "SyncPower eSIM Unlimited Carrier Plan",
      calls: "No-Limit minuty w taryfie operatora eSIM (nie zużywa salda 4p/min)",
      sms: "No-Limit SMS/MMS w cenie pakietu operatora",
      data_pool: "50 GB 5G UltraSpeed",
      roaming: "EU & UK Roaming włączony",
      billing_note: "Rozliczane bezpośrednio przez operatora eSIM (niezależne od wirtualnego numeru)"
    };
  }
  if (lang === "es") {
    return {
      plan_name: "SyncPower eSIM Unlimited Carrier Plan",
      calls: "Minutos ilimitados en tarifa de operador eSIM (no gasta saldo de 4p/min)",
      sms: "SMS/MMS ilimitados incluidos en el operador",
      data_pool: "50 GB 5G UltraSpeed",
      roaming: "Roaming UE y Reino Unido activado",
      billing_note: "Facturado directamente por el operador eSIM (independiente del número virtual)"
    };
  }
  return {
    plan_name: "SyncPower eSIM Unlimited Carrier Plan",
    calls: "Unlimited voice minutes in eSIM carrier plan (does not deduct 4p/min credits)",
    sms: "Unlimited SMS/MMS included in carrier package",
    data_pool: "50 GB 5G UltraSpeed",
    roaming: "EU & UK Roaming enabled",
    billing_note: "Billed directly by the eSIM carrier (independent of virtual number credit)"
  };
}

export const VIRTUAL_NUMBER_TARIFF = getVirtualNumberTariff("en");
export const ESIM_OPERATOR_TARIFF = getEsimOperatorTariff("en");

/**
 * Deterministic Device IMEI generator for devices lacking hardware eSIM chip (eUICC)
 */
export function getOrGenerateDeviceVirtualImei() {
  const STORAGE_KEY = "syncpower_virtual_imei_v2";
  const stored = localStorage.getItem(STORAGE_KEY);
  if (stored && stored.length === 15) return stored;

  const tac = "86320104";
  let snr = "";
  for (let i = 0; i < 6; i++) {
    snr += Math.floor(Math.random() * 10).toString();
  }
  const body = tac + snr;

  let sum = 0;
  for (let i = 0; i < body.length; i++) {
    let digit = parseInt(body.charAt(i), 10);
    if (i % 2 === 1) {
      digit *= 2;
      if (digit > 9) digit -= 9;
    }
    sum += digit;
  }
  const checkDigit = (10 - (sum % 10)) % 10;
  const imei = body + checkDigit;
  localStorage.setItem(STORAGE_KEY, imei);
  return imei;
}

/**
 * Deterministic Device EID generator for Virtual eUICC slot
 */
export function getOrGenerateDeviceEid() {
  const STORAGE_KEY = "syncpower_virtual_eid_v2";
  const stored = localStorage.getItem(STORAGE_KEY);
  if (stored && stored.length === 32) return stored;

  const prefix = "89049032";
  let rest = "";
  for (let i = 0; i < 24; i++) {
    rest += Math.floor(Math.random() * 10).toString();
  }
  const eid = prefix + rest;
  localStorage.setItem(STORAGE_KEY, eid);
  return eid;
}

/**
 * Generates an official contract for phone number registration in the active language
 */
export function generateRegistrationContract({ user, number, type = "virtual", lang = "en" }) {
  const contractId = `SP-MOB-${Date.now().toString(36).toUpperCase()}-${Math.floor(100 + Math.random() * 900)}`;

  const locale = lang === "pl" ? "pl-PL" : lang === "es" ? "es-ES" : lang === "de" ? "de-DE" : "en-GB";
  const dateStr = new Date().toLocaleDateString(locale, {
    year: "numeric",
    month: "long",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit"
  });

  const isEsim = type === "esim" || number?.type === "esim";
  const tariffDetails = isEsim
    ? getEsimOperatorTariff(lang)
    : getVirtualNumberTariff(lang);

  const subscriberLabel = {
    en: "SyncPower Mobile Subscriber",
    pl: "Abonent SyncPower Mobile",
    es: "Abonado SyncPower Mobile",
    de: "SyncPower Mobile Teilnehmer",
  }[lang] || "SyncPower Mobile Subscriber";

  const numTypeLabel = isEsim
    ? (lang === "pl" ? "eSIM (Profil Operatora)" : lang === "es" ? "eSIM (Perfil de Operador)" : "eSIM (Carrier Profile)")
    : (lang === "pl" ? "Wirtualny Numer (Second Phone Number)" : lang === "es" ? "Número Virtual (Second Phone Number)" : "Virtual Number (Second Phone Number)");

  let terms = [
    "1. Agreement executed between the Subscriber and SyncPower Mobile CyberSentry Network (SyncPower Dev&IT Solutions).",
    "2. Virtual phone number (Second Phone Number) is billed at 4 pence (£0.04) per 1 minute of outgoing call.",
    "3. eSIM profile uses independent carrier tariff and does not deduct virtual number credits.",
    "4. Subscriber has the legal right to cancel the contract and release the phone number at any time under GDPR protocol.",
    "5. Allocated phone numbers originate from certified regulatory telecom pools verified with OFCOM/HLR.",
    "6. Telecom jurisdiction: SyncPower Dev&IT Solutions, 10 Danybanc SA154NS United Kingdom UK [only post] app@cybersentry.syncpowerhost.com."
  ];

  if (lang === "pl") {
    terms = [
      "1. Umowa zostaje zawarta pomiędzy Abonentem a operatorem SyncPower Mobile CyberSentry Network (SyncPower Dev&IT Solutions).",
      "2. Wirtualny numer telefoniczny (Second Phone Number) rozliczany jest według stawki 4 pensy (£0.04) za 1 minutę połączenia wychodzącego.",
      "3. Profil eSIM korzysta z odrębnej taryfy operatora eSIM i nie uszczupla salda minutowego wirtualnego numeru.",
      "4. Abonent ma prawo do natychmiastowego bezpłatnego anulowania kontraktu i zwolnienia numeru z zachowaniem protokołu RODO.",
      "5. Przydzielony zasób numeracyjny pochodzi z certyfikowanych wolnych pul telekomunikacyjnych, weryfikowanych w rejestrach HLR i UKE.",
      "6. Usługa podlega jurysdykcji telekomunikacyjnej SyncPower Dev&IT Solutions 10 Danybanc SA154NS United Kingdom."
    ];
  } else if (lang === "es") {
    terms = [
      "1. Contrato celebrado entre el Abonado y el operador SyncPower Mobile CyberSentry Network (SyncPower Dev&IT Solutions).",
      "2. El número virtual (Second Phone Number) se factura a 4 peniques (£0.04) por minuto de llamada saliente.",
      "3. El perfil eSIM utiliza la tarifa del operador eSIM sin deducir el saldo del número virtual.",
      "4. El abonado puede cancelar el contrato y liberar el número inmediatamente según el RGPD.",
      "5. Los números provienen de rangos de telecomunicaciones certificados y libres.",
      "6. Jurisdicción del servicio: SyncPower Dev&IT Solutions 10 Danybanc SA154NS United Kingdom."
    ];
  }

  return {
    contract_id: contractId,
    created_at: dateStr,
    status: "ACTIVE",
    provider: SYNPOWER_PROVIDER_INFO,
    user: {
      name: user?.display_name || user?.name || subscriberLabel,
      email: user?.email || "subscriber@cybersentry.syncpowerhost.com",
      client_id: user?.id ? `CLI-${user.id.slice(0, 8).toUpperCase()}` : "CLI-DEFAULT"
    },
    number: {
      phone_number: number?.phone_number || "+48 732 000 000",
      label: number?.label || (isEsim ? "Main eSIM" : "Virtual 2nd Line"),
      type: numTypeLabel,
      slot: number?.esim_slot || "Slot 1 (v-eUICC)",
      iccid: number?.iccid || `894801239821${Math.floor(1000000 + Math.random() * 9000000)}F`,
      imei: getOrGenerateDeviceVirtualImei(),
      eid: getOrGenerateDeviceEid()
    },
    tariff: tariffDetails,
    terms
  };
}

export function archiveContract(contract) {
  try {
    const list = JSON.parse(localStorage.getItem("syncpower_mobile_contracts") || "[]");
    list.unshift(contract);
    localStorage.setItem("syncpower_mobile_contracts", JSON.stringify(list.slice(0, 30)));
  } catch (_) {}
}

export function getArchivedContracts() {
  try {
    return JSON.parse(localStorage.getItem("syncpower_mobile_contracts") || "[]");
  } catch (_) {
    return [];
  }
}

export function cancelArchivedContract(contractId, reason = "On subscriber request") {
  try {
    const list = getArchivedContracts().map((c) => {
      if (c.contract_id === contractId) {
        return {
          ...c,
          status: "CANCELLED",
          cancelled_at: new Date().toISOString(),
          cancellation_reason: reason
        };
      }
      return c;
    });
    localStorage.setItem("syncpower_mobile_contracts", JSON.stringify(list));
  } catch (_) {}
}
