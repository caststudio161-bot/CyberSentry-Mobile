import React from "react";
import { Key, Copy, Send, CheckCircle } from "lucide-react";
import { useLanguage } from "@/lib/LanguageContext";

export default function SmsTab({
  smsInbox,
  activeNumber,
  newSmsNumber,
  setNewSmsNumber,
  newSmsText,
  setNewSmsText,
  onSimulateWhatsApp,
  onSimulateShortCode,
  onSendCustomSms,
  onCopyOtp,
}) {
  const { t, lang } = useLanguage();

  return (
    <div className="space-y-6 mt-6">
      <div className="p-4 rounded-2xl bg-slate-950/90 border border-slate-800 flex flex-wrap items-center justify-between gap-3">
        <div>
          <span className="text-xs max-lg:text-sm font-bold text-white block">{t("simulateOtpTitle")}</span>
          <span className="text-[11px] max-lg:text-sm text-slate-400">{t("simulateOtpDesc")}</span>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <button
            onClick={onSimulateWhatsApp}
            className="px-3 py-2 rounded-xl bg-emerald-500/20 hover:bg-emerald-500/30 text-emerald-300 border border-emerald-500/40 text-xs max-lg:text-sm font-bold flex items-center gap-1.5 transition max-lg:min-h-[44px]"
          >
            <CheckCircle className="w-3.5 h-3.5 text-emerald-400" />
            <span>{t("sendWhatsappCode")}</span>
          </button>
          <button
            onClick={onSimulateShortCode}
            className="px-3 py-2 rounded-xl bg-cyan-500/20 hover:bg-cyan-500/30 text-cyan-300 border border-cyan-500/40 text-xs max-lg:text-sm font-bold flex items-center gap-1.5 transition max-lg:min-h-[44px]"
          >
            <Key className="w-3.5 h-3.5 text-cyan-400" />
            <span>{t("sendShortCodeSms")}</span>
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <div className="lg:col-span-7 space-y-3">
          <h3 className="text-xs max-lg:text-sm font-bold text-slate-300 uppercase tracking-wider">{t("inboxMessages2FA")}</h3>
          {smsInbox.length === 0 && (
            <p className="text-xs max-lg:text-sm text-slate-500 text-center py-6">{t("noMessagesYet")}</p>
          )}
          {smsInbox.map((msg) => (
            <div
              key={msg.id}
              className={`p-4 rounded-2xl border transition ${
                msg.sender === "WhatsApp"
                  ? "bg-emerald-950/30 border-emerald-500/40"
                  : msg.sender === "73337"
                  ? "bg-cyan-950/30 border-cyan-500/40"
                  : "bg-slate-950/80 border-slate-800"
              }`}
            >
              <div className="flex items-center justify-between pb-2 border-b border-slate-800/80">
                <div className="flex items-center gap-2">
                  <span
                    className={`px-2 py-0.5 rounded text-[10px] max-lg:text-sm font-mono font-bold ${
                      msg.sender_type === "company"
                        ? "bg-emerald-500/20 text-emerald-300 border border-emerald-500/30"
                        : msg.sender_type === "shortcode"
                        ? "bg-cyan-500/20 text-cyan-300 border border-cyan-500/30"
                        : "bg-slate-800 text-slate-300"
                    }`}
                  >
                    {msg.sender}
                  </span>
                  <span className="text-[11px] max-lg:text-sm text-slate-500">{msg.target_number}</span>
                </div>
              </div>
              <p className="text-xs max-lg:text-sm text-slate-200 mt-2.5 leading-relaxed">{msg.message_text}</p>
              {msg.otp_code && (
                <div className="mt-3 p-2.5 rounded-xl bg-slate-900 border border-slate-800 flex items-center justify-between">
                  <div className="flex items-center gap-2">
                    <span className="text-[10px] max-lg:text-sm text-slate-400 font-mono">OTP:</span>
                    <span className="text-sm font-mono font-black text-cyan-300 tracking-wider">{msg.otp_code}</span>
                  </div>
                  <button
                    onClick={() => onCopyOtp(msg.otp_code)}
                    aria-label="Copy code"
                    className="min-h-[44px] px-3 py-1.5 rounded bg-slate-800 hover:bg-slate-700 text-sm font-bold text-emerald-400 flex items-center gap-1 focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400"
                  >
                    <Copy className="w-3 h-3" />
                    <span>{lang === "pl" ? "Kopiuj" : lang === "es" ? "Copiar" : "Copy"}</span>
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>

        <div className="lg:col-span-5 p-5 rounded-2xl bg-slate-950/80 border border-slate-800 space-y-4">
          <h3 className="text-xs max-lg:text-sm font-bold text-white uppercase tracking-wider">{t("sendSmsTitle")}</h3>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              onSendCustomSms();
            }}
            className="space-y-3"
          >
            <div>
              <label className="text-[11px] max-lg:text-sm text-slate-400 block mb-1">{t("recipientNumber")}</label>
              <input
                type="text"
                value={newSmsNumber}
                onChange={(e) => setNewSmsNumber(e.target.value)}
                placeholder={t("recipientPlaceholder")}
                className="w-full px-3 py-2 rounded-xl bg-slate-900 border border-slate-700 text-xs max-lg:text-sm text-white focus:outline-none focus:border-cyan-400 font-mono"
              />
            </div>
            <div>
              <label className="text-[11px] max-lg:text-sm text-slate-400 block mb-1">{t("messageContent")}</label>
              <textarea
                rows={4}
                value={newSmsText}
                onChange={(e) => setNewSmsText(e.target.value)}
                placeholder={t("typeMessagePlaceholder")}
                className="w-full p-3 rounded-xl bg-slate-900 border border-slate-700 text-xs max-lg:text-sm text-white focus:outline-none focus:border-cyan-400 resize-none"
              />
            </div>
            <button
              type="submit"
              className="w-full py-2.5 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold text-xs max-lg:text-sm flex items-center justify-center gap-2 transition"
            >
              <Send className="w-3.5 h-3.5" />
              <span>{t("sendSmsBtn")}</span>
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
