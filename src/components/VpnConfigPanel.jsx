import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { Settings2, Save, Check, Smartphone, Copy, Network, Server, Zap, ShieldCheck } from "lucide-react";
import { toast } from "@/components/ui/use-toast";

const PROTOCOLS = [
  { id: "wireguard", label: "WireGuard" },
  { id: "openvpn", label: "OpenVPN" },
  { id: "ikev2", label: "IKEv2" },
];

// Recommended free, privacy-respecting DNS providers (public, no account).
const DNS_PROVIDERS = [
  { name: "Cloudflare", primary: "1.1.1.1", secondary: "1.0.0.1", privateHost: "dns.cloudflare.com" },
  { name: "Quad9", primary: "9.9.9.9", secondary: "149.112.112.112", privateHost: "dns.quad9.net" },
  { name: "AdGuard DNS", primary: "94.140.14.14", secondary: "94.140.15.15", privateHost: "dns.adguard-dns.com" },
];

function buildVpnConfig({ protocol, name, ip, dns, server }) {
  const addr = ip || "10.8.0.2";
  const dnsVal = dns || "1.1.1.1";
  const endpoint = server || "vpn.cybersentry.app";
  if (protocol === "wireguard") {
    return [
      "[Interface]",
      `Name = ${name}`,
      `Address = ${addr}/32`,
      `DNS = ${dnsVal}`,
      "PrivateKey = <insert-your-private-key>",
      "",
      "[Peer]",
      `Endpoint = ${endpoint}:51820`,
      "AllowedIPs = 0.0.0.0/0",
      "PersistentKeepalive = 25",
    ].join("\n");
  }
  if (protocol === "openvpn") {
    return [
      "client",
      `dev tun`,
      `proto udp`,
      `remote ${endpoint} 1194`,
      "resolv-retry infinite",
      "nobind",
      "persist-key",
      "persist-tun",
      `dhcp-option DNS ${dnsVal}`,
      "cipher AES-256-GCM",
      "auth SHA256",
      "<ca>",
      "<insert-server-certificate>",
      "</ca>",
      "<cert>...</cert>",
      "<key>...</key>",
    ].join("\n");
  }
  // IKEv2
  return [
    "IKEv2 profile (manual entry in phone network settings):",
    `Server / Remote ID: ${endpoint}`,
    `Remote ID: ${endpoint}`,
    "Local ID: (auto)",
    "Authentication: EAP or Certificate",
    `DNS: ${dnsVal}`,
    `Assigned address: ${addr}`,
  ].join("\n");
}

export default function VpnConfigPanel() {
  const { t } = useLanguage();
  const [profile, setProfile] = useState(null);
  const [cfg, setCfg] = useState({
    vpn_profile_name: "CyberSentry",
    vpn_protocol: "wireguard",
    vpn_custom_ip: "",
    vpn_custom_dns: "",
    vpn_kill_switch: false,
    vpn_auto_connect: false,
  });
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  // Network profile + automatic creation
  const [autoProfile, setAutoProfile] = useState(false);
  const [vpnServer, setVpnServer] = useState("");
  const [generatedConfig, setGeneratedConfig] = useState("");
  // Secure DNS
  const [dnsMode, setDnsMode] = useState("private"); // private | static
  const [chosenDns, setChosenDns] = useState(DNS_PROVIDERS[0]);

  useEffect(() => {
    (async () => {
      try {
        const me = await base44.auth.me();
        const ps = await base44.entities.UserProfile.filter({ email: me.email });
        if (ps.length) {
          const p = ps[0];
          setProfile(p);
          setCfg({
            vpn_profile_name: p.vpn_profile_name || "CyberSentry",
            vpn_protocol: p.vpn_protocol || "wireguard",
            vpn_custom_ip: p.vpn_custom_ip || "",
            vpn_custom_dns: p.vpn_custom_dns || "",
            vpn_kill_switch: !!p.vpn_kill_switch,
            vpn_auto_connect: !!p.vpn_auto_connect,
          });
        }
      } catch (e) {}
    })();
  }, []);

  const save = async () => {
    if (!profile) return;
    setSaving(true);
    try {
      const updated = await base44.entities.UserProfile.update(profile.id, {
        vpn_profile_name: cfg.vpn_profile_name || "CyberSentry",
        vpn_protocol: cfg.vpn_protocol,
        vpn_custom_ip: cfg.vpn_custom_ip,
        vpn_custom_dns: cfg.vpn_custom_dns,
        vpn_kill_switch: cfg.vpn_kill_switch,
        vpn_auto_connect: cfg.vpn_auto_connect,
      });
      setProfile(updated);
      setSaved(true);
      setTimeout(() => setSaved(false), 3000);
    } catch (e) {}
    setSaving(false);
  };

  const generateProfile = () => {
    setGeneratedConfig(buildVpnConfig({
      protocol: cfg.vpn_protocol,
      name: cfg.vpn_profile_name,
      ip: cfg.vpn_custom_ip,
      dns: cfg.vpn_custom_dns,
      server: vpnServer,
    }));
    toast({ title: "Profil VPN wygenerowany", description: "Skopiuj konfigurację do ustawień sieci telefonu." });
  };

  const copy = (text, label) => {
    navigator.clipboard?.writeText(text);
    toast({ title: "Skopiowano", description: label });
  };

  return (
    <div className="space-y-5">
      {/* Existing VPN configuration */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-1 flex items-center gap-2"><Settings2 className="w-5 h-5 text-cyan-400" />{t("vpnConfig")}</h3>
        <p className="text-xs text-slate-500 mb-4">{t("vpnConfigDesc")}</p>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <div>
            <label className="text-xs text-slate-400 block mb-1.5">{t("vpnProfileName")}</label>
            <input value={cfg.vpn_profile_name} onChange={(e) => setCfg({ ...cfg, vpn_profile_name: e.target.value })} className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none" />
          </div>
          <div>
            <label className="text-xs text-slate-400 block mb-1.5">{t("vpnProtocol")}</label>
            <div className="grid grid-cols-3 gap-2">
              {PROTOCOLS.map((p) => (
                <button key={p.id} onClick={() => setCfg({ ...cfg, vpn_protocol: p.id })} className={`py-2 rounded-lg border text-xs transition-all ${cfg.vpn_protocol === p.id ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>{p.label}</button>
              ))}
            </div>
          </div>
          <div>
            <label className="text-xs text-slate-400 block mb-1.5">{t("vpnCustomIp")}</label>
            <input value={cfg.vpn_custom_ip} onChange={(e) => setCfg({ ...cfg, vpn_custom_ip: e.target.value })} placeholder="10.8.0.2" className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
          </div>
          <div>
            <label className="text-xs text-slate-400 block mb-1.5">{t("vpnCustomDns")}</label>
            <input value={cfg.vpn_custom_dns} onChange={(e) => setCfg({ ...cfg, vpn_custom_dns: e.target.value })} placeholder="1.1.1.1" className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
          </div>
        </div>

        <div className="mt-4 space-y-2">
          <ToggleRow label={t("vpnKillSwitch")} value={cfg.vpn_kill_switch} onChange={(v) => setCfg({ ...cfg, vpn_kill_switch: v })} />
          <ToggleRow label={t("vpnAutoConnect")} value={cfg.vpn_auto_connect} onChange={(v) => setCfg({ ...cfg, vpn_auto_connect: v })} />
        </div>

        <div className="flex items-center gap-3 mt-4">
          <button onClick={save} disabled={saving || !profile} className="min-h-[44px] px-4 py-2.5 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-2 disabled:opacity-50">
            {saving ? <div className="w-4 h-4 border-2 border-slate-900/30 border-t-slate-900 rounded-full animate-spin" /> : <Save className="w-4 h-4" />} {t("save")}
          </button>
          {saved && <span className="text-xs text-emerald-400 flex items-center gap-1"><Check className="w-4 h-4" /> {t("vpnConfigSaved")}</span>}
        </div>
      </div>

      {/* Phone network profile — linked with the app so IP changes apply phone-wide */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-1 flex items-center gap-2"><Smartphone className="w-5 h-5 text-cyan-400" /> Profil sieciowy w telefonie</h3>
        <p className="text-xs text-slate-500 mb-4">Profil VPN powiązany z aplikacją — zmiana adresu IP zachodzi w całym telefonie, nie tylko w przeglądarce CyberDiscover.</p>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 mb-3">
          <div>
            <label className="text-xs text-slate-400 block mb-1.5">Serwer / endpoint VPN</label>
            <input value={vpnServer} onChange={(e) => setVpnServer(e.target.value)} placeholder="vpn.cybersentry.app" className="w-full bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono focus:border-cyan-500 focus:outline-none" />
          </div>
          <div className="flex items-end">
            <ToggleRow label="Automatyczne tworzenie profilu (precyzja)" value={autoProfile} onChange={setAutoProfile} />
          </div>
        </div>

        <button onClick={generateProfile} className="min-h-[44px] px-4 py-2.5 rounded-lg bg-cyan-500/10 border border-cyan-500/30 text-cyan-400 text-sm font-bold flex items-center gap-2">
          <Zap className="w-4 h-4" /> Generuj profil VPN
        </button>

        {generatedConfig && (
          <div className="mt-3">
            <pre className="text-[11px] font-mono text-slate-200 bg-slate-950 border border-slate-800 rounded-lg p-3 overflow-x-auto max-h-56 whitespace-pre-wrap">{generatedConfig}</pre>
            <div className="flex gap-2 mt-2">
              <button onClick={() => copy(generatedConfig, "Konfiguracja VPN")} className="min-h-[36px] px-3 rounded-lg border border-slate-700 text-slate-300 text-xs flex items-center gap-1 hover:bg-slate-800"><Copy className="w-3.5 h-3.5" /> Kopiuj konfigurację</button>
            </div>
          </div>
        )}

        {autoProfile && (
          <div className="mt-3 rounded-lg bg-cyan-500/8 border border-cyan-500/20 p-3">
            <p className="text-xs font-bold text-cyan-300 mb-2 flex items-center gap-1"><ShieldCheck className="w-3.5 h-3.5" /> Automatyczne utworzenie profilu w telefonie</p>
            <ol className="text-xs text-slate-300 space-y-1 list-decimal list-inside">
              <li>Otwórz Ustawienia → Sieć i internet → VPN w telefonie.</li>
              <li>Wybierz „Dodaj profil VPN" i wklej wygenerowaną konfigurację.</li>
              <li>Ustaw ten profil jako domyślny — aplikacja CyberSentry przełącza go automatycznie.</li>
              <li>Włącz opcję „Zawsze włączone VPN" aby zmiana IP dotyczyła całego telefonu.</li>
            </ol>
          </div>
        )}
      </div>

      {/* Secure DNS generator */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-1 flex items-center gap-2"><Server className="w-5 h-5 text-cyan-400" /> Bezpieczny DNS</h3>
        <p className="text-xs text-slate-500 mb-4">Wolny, bezpieczny serwer DNS do ustawienia prywatnego lub stałego DNS w telefonie.</p>

        <div className="flex gap-2 mb-3">
          <button onClick={() => setDnsMode("private")} className={`flex-1 min-h-[40px] rounded-lg border text-xs ${dnsMode === "private" ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>Prywatny DNS (hostname)</button>
          <button onClick={() => setDnsMode("static")} className={`flex-1 min-h-[40px] rounded-lg border text-xs ${dnsMode === "static" ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>Statyczny DNS (IP)</button>
        </div>

        <div className="grid grid-cols-3 gap-2 mb-3">
          {DNS_PROVIDERS.map((p) => (
            <button key={p.name} onClick={() => setChosenDns(p)} className={`min-h-[40px] py-2 rounded-lg border text-xs ${chosenDns.name === p.name ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>{p.name}</button>
          ))}
        </div>

        <div className="rounded-lg bg-slate-950 border border-slate-800 p-3 space-y-2">
          {dnsMode === "private" ? (
            <div className="flex items-center justify-between gap-2">
              <div>
                <p className="text-xs text-slate-500">Hostname (Ustawienia → Prywatny DNS)</p>
                <p className="text-sm font-mono text-cyan-300">{chosenDns.privateHost}</p>
              </div>
              <button onClick={() => copy(chosenDns.privateHost, "Prywatny DNS")} className="min-h-[36px] px-3 rounded-lg border border-slate-700 text-slate-300 text-xs flex items-center gap-1 hover:bg-slate-800"><Copy className="w-3.5 h-3.5" /> Kopiuj</button>
            </div>
          ) : (
            <div className="flex items-center justify-between gap-2">
              <div>
                <p className="text-xs text-slate-500">Statyczne adresy DNS</p>
                <p className="text-sm font-mono text-cyan-300">{chosenDns.primary} · {chosenDns.secondary}</p>
              </div>
              <button onClick={() => copy(`${chosenDns.primary}, ${chosenDns.secondary}`, "Statyczny DNS")} className="min-h-[36px] px-3 rounded-lg border border-slate-700 text-slate-300 text-xs flex items-center gap-1 hover:bg-slate-800"><Copy className="w-3.5 h-3.5" /> Kopiuj</button>
            </div>
          )}
        </div>
        <p className="text-[11px] text-slate-500 mt-2 flex items-center gap-1"><Network className="w-3 h-3" /> Wklej do: Ustawienia sieci → DNS. Prywatny DNS szyfruje zapytania na poziomie systemu.</p>
      </div>
    </div>
  );
}

function ToggleRow({ label, value, onChange }) {
  return (
    <div className="flex items-center justify-between p-2">
      <span className="text-sm text-slate-300">{label}</span>
      <button onClick={() => onChange(!value)} aria-pressed={value} className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-full focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400">
        <span className={`w-11 h-6 rounded-full p-0.5 transition-colors ${value ? "bg-cyan-500" : "bg-slate-700"}`}>
          <span className={`block w-5 h-5 rounded-full bg-white transition-transform ${value ? "translate-x-5" : ""}`} />
        </span>
      </button>
    </div>
  );
}