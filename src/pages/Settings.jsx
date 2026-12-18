import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { LANGUAGES } from "@/lib/translations";
import { base44 } from "@/api/base44Client";
import { Globe, Shield, Bell, Fingerprint, Key, Check, Search, Server, Info, Siren, KeyRound, Lock, Save, Trash2, AlertTriangle, Smartphone } from "lucide-react";
import { Sheet, SheetContent, SheetTrigger, SheetTitle, SheetDescription } from "@/components/ui/sheet";
import { APP_VERSION, VERSION_CHECK_CODE, SERVER_IP, SERVER_DOMAIN, FACTORY_ALARM_PINS } from "@/lib/packages";
import DeleteAccountDialog from "@/components/DeleteAccountDialog";
import AutoScanReports from "@/components/settings/AutoScanReports";
import DataCleanup from "@/components/settings/DataCleanup";
import { useRefresh } from "@/lib/refreshContext";
import { useConsent } from "@/lib/useConsent";

export default function Settings() {
  const { t, lang, setLang } = useLanguage();
  const { setRefreshHandler } = useRefresh();
  const [settings, setSettings] = useState({
    autoScan: true,
    scanInterval: "24h",
    notifications: true,
    hackAlerts: true,
    spamAlerts: true,
    loginSmsAlerts: true,
    biometricLock: false,
    pinLock: true,
    photoOnWrongPin: true,
    wrongPinThreshold: 3,
    emergencyContact: "",
    stealthMode: false,
  });
  const [versionCode, setVersionCode] = useState("");
  const [versionResult, setVersionResult] = useState(null);
  const [profile, setProfile] = useState(null);
  const [alarmPin, setAlarmPin] = useState("");
  const [alarmPinConfirm, setAlarmPinConfirm] = useState("");
  const [emergencyPhone, setEmergencyPhone] = useState("");
  const [emergencyEmail, setEmergencyEmail] = useState("");
  const [alarmEnabled, setAlarmEnabled] = useState(false);
  const [alarmMode, setAlarmMode] = useState("system");
  const [alarmPin5, setAlarmPin5] = useState("");
  const [alarmPin5Confirm, setAlarmPin5Confirm] = useState("");
  const [phonePin, setPhonePin] = useState("");
  const [savingAlarm, setSavingAlarm] = useState(false);
  const [alarmSaved, setAlarmSaved] = useState(false);
  const [alarmPinIsFactory, setAlarmPinIsFactory] = useState(false);
  const [showDelete, setShowDelete] = useState(false);
  const [savingAll, setSavingAll] = useState(false);
  const [allSaved, setAllSaved] = useState(false);
  const { guard, modal } = useConsent(profile);

  const handleSettingChange = (key, value) => {
    setSettings((prev) => ({ ...prev, [key]: value }));
  };

  // Apply language app-wide and persist it to the user profile so the choice
  // is remembered across devices and future logins.
  const changeLang = async (code) => {
    setLang(code);
    if (profile) {
      try { await base44.entities.UserProfile.update(profile.id, { language: code }); } catch (_) {}
    }
  };

  const loadSettings = async () => {
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      if (profiles.length > 0) {
        const p = profiles[0];
        setProfile(p);
        setEmergencyPhone(p.emergency_phone || "");
        setEmergencyEmail(p.emergency_email || "");
        setAlarmEnabled(p.alarm_enabled || false);
        setAlarmMode(p.alarm_mode || "system");
        setPhonePin(p.phone_pin || "");
        setAlarmPinIsFactory(p.alarm_pin_is_factory || false);
        if (p.app_settings) {
          try { setSettings((prev) => ({ ...prev, ...JSON.parse(p.app_settings) })); } catch {}
        }
      }
    } catch (_) {}
  };

  useEffect(() => {
    loadSettings();
  }, []);

  useEffect(() => {
    setRefreshHandler(loadSettings);
    return () => setRefreshHandler(null);
  }, [setRefreshHandler]);

  const saveAllSettings = async () => {
    if (!profile) return;
    if (alarmPin && alarmPin !== alarmPinConfirm) return;
    if (alarmPin5 && alarmPin5 !== alarmPin5Confirm) return;
    setSavingAll(true);
    try {
      const updates = {
        emergency_phone: emergencyPhone,
        emergency_email: emergencyEmail,
        alarm_enabled: alarmEnabled,
        alarm_mode: alarmMode,
        phone_pin: phonePin || "",
        app_settings: JSON.stringify(settings),
      };
      if (alarmPin) updates.security_pin = alarmPin;
      if (alarmPin5 && alarmPin5 === alarmPin5Confirm) {
        updates.alarm_pin = alarmPin5;
        if (!FACTORY_ALARM_PINS.includes(alarmPin5)) updates.alarm_pin_is_factory = false;
      }
      const updated = await base44.entities.UserProfile.update(profile.id, updates);
      setProfile(updated);
      setAlarmPin("");
      setAlarmPinConfirm("");
      setAlarmPin5("");
      setAlarmPin5Confirm("");
      setAllSaved(true);
      setTimeout(() => setAllSaved(false), 3000);
    } catch (_) {}
    setSavingAll(false);
  };

  const lockNow = () => guard(t("remoteLockPhone", "Remote phone lock"), t("verifyBeforeLockDevice", "Verification required before locking device"), async () => {
    if (!profile) return;
    try { await base44.entities.UserProfile.update(profile.id, { device_locked: true }); } catch (_) {}
    window.location.href = "/lock";
  });

  const checkVersion = () => {
    if (versionCode.trim() === VERSION_CHECK_CODE) {
      setVersionResult({ valid: true, message: "✓ Official CyberSentry app verified" });
    } else {
      setVersionResult({ valid: false, message: "✗ Unofficial or modified app detected" });
    }
  };

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6">
      <div className="flex items-center justify-between flex-wrap gap-3">
        <div>
          <h1 className="text-2xl font-bold">{t("settings")}</h1>
          <p className="text-slate-400 text-sm">Security, language & app preferences</p>
        </div>
        <div className="flex gap-2">
          <Sheet>
            <SheetTrigger asChild>
              <button className="min-h-[44px] px-4 rounded-lg bg-slate-800 text-slate-300 text-sm font-bold flex items-center gap-2">
                <Smartphone className="w-4 h-4" /> Mobile View
              </button>
            </SheetTrigger>
            <SheetContent side="right" className="bg-[#080c14] border-slate-800 w-full sm:max-w-md">
              <SheetTitle className="text-slate-100">Mobile Settings</SheetTitle>
              <SheetDescription className="text-slate-500 text-sm">Compact settings view</SheetDescription>
              <div className="mt-6 space-y-4">
                <p className="text-sm text-slate-400">Settings here would be rendered in a compact layout.</p>
              </div>
            </SheetContent>
          </Sheet>
          <button onClick={saveAllSettings} disabled={savingAll || (alarmPin && alarmPin !== alarmPinConfirm) || (alarmPin5 && alarmPin5 !== alarmPin5Confirm)} className="min-h-[44px] px-5 rounded-lg bg-cyan-500 text-white text-sm font-bold flex items-center gap-2 disabled:opacity-50">
            {savingAll ? <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" /> : <Save className="w-4 h-4" />} {savingAll ? t("savingSettings") : t("saveAllSettings")}
          </button>
        </div>
      </div>
      {allSaved && <div className="p-3 rounded-lg bg-emerald-500/10 text-emerald-400 text-sm flex items-center gap-2 border border-emerald-500/20"><Check className="w-4 h-4" /> {t("allSettingsSaved")}</div>}

      {/* Language */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Globe className="w-5 h-5 text-cyan-400" />{t("chooseLanguage")}</h3>
        <div className="grid grid-cols-2 sm:grid-cols-5 gap-2">
          {LANGUAGES.map((l) => (
            <button
              key={l.code}
              onClick={() => changeLang(l.code)}
              className={`flex items-center gap-2 px-3 py-2.5 rounded-lg text-sm transition-all border ${
                lang === l.code ? "bg-cyan-500/15 border-cyan-500/40 text-cyan-300" : "bg-slate-800/40 border-slate-800 text-slate-300 hover:border-slate-700"
              }`}
            >
              <span>{l.flag}</span>
              <span className="truncate">{l.name}</span>
            </button>
          ))}
        </div>
      </div>

      {/* Security settings */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Shield className="w-5 h-5 text-cyan-400" />{t("protection")}</h3>
        <div className="space-y-3">
          <ToggleRow label="Auto-scan enabled" value={settings.autoScan} onChange={(v) => handleSettingChange("autoScan", v)} />
          <div>
            <p className="text-sm text-slate-300 mb-2">{t("scanInterval")}</p>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
              {[
                { id: "2h", label: t("every2h") },
                { id: "6h", label: t("every6h") },
                { id: "12h", label: t("every12h") },
                { id: "24h", label: t("every24h") },
              ].map((opt) => (
                <button
                  key={opt.id}
                  onClick={() => handleSettingChange("scanInterval", opt.id)}
                  className={`p-2.5 rounded-lg border text-xs transition-all ${settings.scanInterval === opt.id ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}
                >
                  {opt.label}
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* Automatyczne skanowanie wszystkich telefonów + raporty e-mail */}
      <AutoScanReports profile={profile} onProfileChange={setProfile} />

      {/* Czyszczenie starych danych statystycznych + kopia zapasowa ZIP */}
      <DataCleanup profile={profile} />

      {/* Alerts */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Bell className="w-5 h-5 text-cyan-400" />Alerts</h3>
        {!settings.notifications && (
          <div className="p-3 rounded-lg bg-amber-500/10 border border-amber-500/30 text-amber-300 text-xs flex items-start gap-2 mb-3">
            <AlertTriangle className="w-4 h-4 mt-0.5 shrink-0" />
            <span>Powiadomienia aplikacji wyłączone — <b>aplikacja nie będzie mogła wysyłać alertów o zagrożeniach</b>. Włącz powiadomienia, aby otrzymywać alerty bezpieczeństwa.</span>
          </div>
        )}
        <div className="space-y-3">
          <ToggleRow label="Security notifications" value={settings.notifications} onChange={(v) => handleSettingChange("notifications", v)} />
          <ToggleRow label="Hacking attempt alerts" value={settings.hackAlerts} onChange={(v) => handleSettingChange("hackAlerts", v)} />
          <ToggleRow label="Spam & malicious site alerts" value={settings.spamAlerts} onChange={(v) => handleSettingChange("spamAlerts", v)} />
          <ToggleRow label="SMS alert on login / logout (new device)" value={settings.loginSmsAlerts} onChange={(v) => handleSettingChange("loginSmsAlerts", v)} />
        </div>
      </div>

      {/* Lock & biometric */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Fingerprint className="w-5 h-5 text-cyan-400" />App Lock</h3>
        <div className="space-y-3">
          <ToggleRow label="PIN lock" value={settings.pinLock} onChange={(v) => handleSettingChange("pinLock", v)} />
          <ToggleRow label="Tryb ukrycia — podwójne stuknięcie chowa aplikację (PIN przywraca)" value={settings.stealthMode} onChange={(v) => handleSettingChange("stealthMode", v)} />
          <ToggleRow label="Biometric lock (fingerprint/face)" value={settings.biometricLock} onChange={(v) => handleSettingChange("biometricLock", v)} />
          <ToggleRow label="Take photo on wrong PIN" value={settings.photoOnWrongPin} onChange={(v) => handleSettingChange("photoOnWrongPin", v)} />
          <div>
            <label className="text-sm text-slate-300 mb-2 block">Wrong PIN threshold (photos taken)</label>
            <div className="flex gap-2">
              {[1, 2, 3].map((n) => (
                <button
                  key={n}
                  onClick={() => handleSettingChange("wrongPinThreshold", n)}
                  className={`px-4 py-2 rounded-lg border text-sm transition-all ${settings.wrongPinThreshold === n ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}
                >
                  {n} attempt{n > 1 ? "s" : ""}
                </button>
              ))}
            </div>
          </div>
          <div>
            <label className="text-xs max-lg:text-sm text-slate-400 mb-1.5 flex items-center gap-1.5"><Key className="w-3.5 h-3.5" />{t("emergencyContact")}</label>
            <input
              value={settings.emergencyContact}
              onChange={(e) => handleSettingChange("emergencyContact", e.target.value)}
              placeholder="Phone or email"
              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm focus:border-cyan-500 focus:outline-none"
            />
          </div>
        </div>
      </div>

      {/* Security Alarm & Remote Lock */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Siren className="w-5 h-5 text-red-400" />{t("securityAlarm")}</h3>
        {alarmPinIsFactory && (
          <div className="p-3 rounded-lg bg-amber-500/10 border border-amber-500/30 text-amber-300 text-xs flex items-start gap-2">
            <Siren className="w-4 h-4 mt-0.5 shrink-0" />
            <span>Używasz fabrycznego PIN-u alarmu (<span className="font-mono">{profile?.alarm_pin || "12345"}</span>). Zmień go na własny 5-cyfrowy PIN poniżej, aby fabryczne kody (00000/12345/22222) przestały działać.</span>
          </div>
        )}
        <div className="space-y-4">
          <ToggleRow label={t("alarmEnabled")} value={alarmEnabled} onChange={setAlarmEnabled} />

          {/* Alarm screen mode: popular system screen vs covered CyberSentry lock screen */}
          <div>
            <label className="text-xs max-lg:text-sm text-slate-400 mb-1.5 flex items-center gap-1.5"><Siren className="w-3.5 h-3.5 text-red-400" />Tryb ekranu alarmu</label>
            <div className="grid grid-cols-2 gap-2">
              <button onClick={() => setAlarmMode("system")} className={`p-2.5 rounded-lg border text-xs transition-all ${alarmMode === "system" ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>Systemowy (czerwony/niebieski, 4 PIN)</button>
              <button onClick={() => setAlarmMode("lock_screen")} className={`p-2.5 rounded-lg border text-xs transition-all ${alarmMode === "lock_screen" ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"}`}>Blokada CyberSentry (czerwony/biały, 5 PIN, biometria, reset)</button>
            </div>
          </div>

          {/* Separate 5-digit alarm PIN for the covered lock screen */}
          <div>
            <label className="text-xs max-lg:text-sm text-slate-400 mb-1.5 flex items-center gap-1.5"><KeyRound className="w-3.5 h-3.5" />Osobny PIN alarmu (5 cyfr) — ekran blokady</label>
            <input
              type="password"
              maxLength={5}
              value={alarmPin5}
              onChange={(e) => setAlarmPin5(e.target.value.replace(/\D/g, "").slice(0, 5))}
              placeholder="•••••"
              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono tracking-widest focus:border-cyan-500 focus:outline-none"
            />
          </div>
          {alarmPin5 && (
            <div>
              <label className="text-xs max-lg:text-sm text-slate-400 mb-1.5 block">Potwierdź PIN alarmu</label>
              <input
                type="password"
                maxLength={5}
                value={alarmPin5Confirm}
                onChange={(e) => setAlarmPin5Confirm(e.target.value.replace(/\D/g, "").slice(0, 5))}
                placeholder="•••••"
                className={`w-full bg-slate-900 border rounded-lg px-3 py-2.5 text-sm font-mono tracking-widest focus:outline-none ${alarmPin5Confirm && alarmPin5 !== alarmPin5Confirm ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`}
              />
              {alarmPin5Confirm && alarmPin5 !== alarmPin5Confirm && <p className="text-red-400 text-xs mt-1">{t("pinMismatch")}</p>}
            </div>
          )}

          {/* Shared phone PIN — alternative unlock when alarm is active */}
          <div>
            <label className="text-xs max-lg:text-sm text-slate-400 mb-1.5 flex items-center gap-1.5"><KeyRound className="w-3.5 h-3.5" />PIN telefonu (wspólny — odblokowanie alarmu)</label>
            <input
              type="password"
              maxLength={8}
              value={phonePin}
              onChange={(e) => setPhonePin(e.target.value.replace(/\D/g, "").slice(0, 8))}
              placeholder="PIN blokady telefonu"
              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono tracking-widest focus:border-cyan-500 focus:outline-none"
            />
          </div>
          <div>
            <label className="text-xs max-lg:text-sm text-slate-400 mb-1.5 flex items-center gap-1.5"><KeyRound className="w-3.5 h-3.5" />{t("setSecurityPin")} (4 digits)</label>
            <input
              type="password"
              maxLength={4}
              value={alarmPin}
              onChange={(e) => setAlarmPin(e.target.value.replace(/\D/g, ""))}
              placeholder="••••"
              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono tracking-widest focus:border-cyan-500 focus:outline-none"
            />
          </div>
          {alarmPin && (
            <div>
              <label className="text-xs max-lg:text-sm text-slate-400 mb-1.5 block">{t("confirmPin")}</label>
              <input
                type="password"
                maxLength={4}
                value={alarmPinConfirm}
                onChange={(e) => setAlarmPinConfirm(e.target.value.replace(/\D/g, ""))}
                placeholder="••••"
                className={`w-full bg-slate-900 border rounded-lg px-3 py-2.5 text-sm font-mono tracking-widest focus:outline-none ${alarmPinConfirm && alarmPin !== alarmPinConfirm ? "border-red-500" : "border-slate-700 focus:border-cyan-500"}`}
              />
              {alarmPinConfirm && alarmPin !== alarmPinConfirm && <p className="text-red-400 text-xs mt-1">{t("pinMismatch")}</p>}
            </div>
          )}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="text-xs max-lg:text-sm text-slate-400 mb-1.5 block">{t("emergencyPhone")}</label>
              <input value={emergencyPhone} onChange={(e) => setEmergencyPhone(e.target.value)} placeholder="+48 123 456 789" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none" />
            </div>
            <div>
              <label className="text-xs max-lg:text-sm text-slate-400 mb-1.5 block">{t("emergencyEmail")}</label>
              <input type="email" value={emergencyEmail} onChange={(e) => setEmergencyEmail(e.target.value)} placeholder="emergency@example.com" className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none" />
            </div>
          </div>
          <div className="flex gap-3 pt-2">
            <button onClick={lockNow} disabled={!profile?.security_pin} className="flex-1 py-2.5 rounded-lg bg-red-500/15 border border-red-500/30 text-red-400 text-sm font-medium hover:bg-red-500/25 disabled:opacity-50 flex items-center justify-center gap-2">
              <Lock className="w-4 h-4" /> {t("lockPhone")}
            </button>
          </div>
          <div className="p-3 rounded-lg bg-red-500/5 border border-red-500/15 text-xs text-slate-400">
            <p className="flex items-start gap-2"><Siren className="w-3.5 h-3.5 text-red-400 mt-0.5 shrink-0" /> After 4 wrong PIN attempts: alarm activates, screen flashes red/blue, siren sounds, email sent with location.</p>
          </div>
        </div>
      </div>

      {/* Version check */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Search className="w-5 h-5 text-cyan-400" />{t("verifyApp")}</h3>
        <p className="text-sm text-slate-400 mb-3">Enter your version code to verify this is an official CyberSentry app.</p>
        <div className="flex gap-2">
          <input
            value={versionCode}
            onChange={(e) => setVersionCode(e.target.value)}
            placeholder={t("enterCode")}
            className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono focus:border-cyan-500 focus:outline-none"
          />
          <button onClick={checkVersion} className="px-5 py-2.5 rounded-lg bg-cyan-500 text-white text-sm font-medium hover:bg-cyan-400">
            {t("versionCheck")}
          </button>
        </div>
        {versionResult && (
          <div className={`mt-3 p-3 rounded-lg text-sm flex items-center gap-2 ${versionResult.valid ? "bg-emerald-500/10 text-emerald-400 border border-emerald-500/20" : "bg-red-500/10 text-red-400 border border-red-500/20"}`}>
            {versionResult.valid ? <Check className="w-4 h-4" /> : <Info className="w-4 h-4" />}
            {versionResult.message}
          </div>
        )}
        <div className="mt-3 p-3 rounded-lg bg-slate-800/30 text-xs text-slate-400">
          <p className="flex items-center gap-2"><Info className="w-3.5 h-3.5" /> Example code: <span className="font-mono text-cyan-400">{VERSION_CHECK_CODE}</span></p>
        </div>
      </div>

      {/* Server info */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2"><Server className="w-5 h-5 text-cyan-400" />Server & App Info</h3>
        <div className="space-y-2 text-sm">
          <div className="flex justify-between p-2 rounded-lg bg-slate-800/30"><span className="text-slate-500">App Version</span><span className="font-mono text-cyan-400">{APP_VERSION}</span></div>
          <div className="flex justify-between p-2 rounded-lg bg-slate-800/30"><span className="text-slate-500">Server IP</span><span className="font-mono text-slate-300">{SERVER_IP}</span></div>
          <div className="flex justify-between p-2 rounded-lg bg-slate-800/30"><span className="text-slate-500">Domain</span><span className="font-mono text-slate-300">{SERVER_DOMAIN}</span></div>
        </div>
      </div>

      {/* Delete account */}
      <div className="rounded-2xl bg-red-500/5 border border-red-500/20 p-6">
        <h3 className="font-semibold mb-3 flex items-center gap-2 text-red-400"><Trash2 className="w-5 h-5" />Delete account</h3>
        <p className="text-sm text-slate-400 mb-4">
          Permanently remove your profile, phone numbers, SMS and call logs, certificates, invoices and subscriptions. This cannot be undone.
        </p>
        <button
          onClick={() => setShowDelete(true)}
          className="min-h-[44px] px-5 py-2.5 rounded-lg bg-red-600 text-white text-sm font-medium hover:bg-red-500 flex items-center gap-2 focus:outline-none focus-visible:ring-2 focus-visible:ring-red-400"
        >
          <Trash2 className="w-4 h-4" />Delete account
        </button>
      </div>

      <DeleteAccountDialog open={showDelete} onClose={() => setShowDelete(false)} />
      {modal}
    </div>
  );
}

function ToggleRow({ label, value, onChange }) {
  return (
    <div className="flex items-center justify-between p-2">
      <span className="text-sm text-slate-300">{label}</span>
      <button
        onClick={() => onChange(!value)}
        aria-pressed={value}
        className="w-11 h-11 flex items-center justify-center rounded-full focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400"
      >
        <span className={`w-11 h-6 rounded-full p-0.5 transition-colors ${value ? "bg-cyan-500" : "bg-slate-700"}`}>
          <span className={`block w-5 h-5 rounded-full bg-white transition-transform ${value ? "translate-x-5" : ""}`} />
        </span>
      </button>
    </div>
  );
}