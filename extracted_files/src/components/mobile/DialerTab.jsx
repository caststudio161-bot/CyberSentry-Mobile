import React from "react";
import { Phone, PhoneIncoming, PhoneOutgoing, PhoneMissed, PhoneOff, Trash2, Volume2, VolumeX } from "lucide-react";
import { audioSynth } from "@/lib/audioSynth";
import { useLanguage } from "@/lib/LanguageContext";

export default function DialerTab({
  activeNumber,
  dialpadInput,
  setDialpadInput,
  callHistory,
  onDial,
  onSimulateIncoming,
  callState,
  activeCallInfo,
  callDuration,
  isMuted,
  isSpeaker,
  onToggleMute,
  onToggleSpeaker,
  onHangup,
}) {
  const { t, lang } = useLanguage();
  const keys = ["1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#"];

  const isEsim = activeNumber?.esim_slot?.toLowerCase().includes("esim 1") || activeNumber?.type === "esim";
  const costMinutes = Math.max(1, Math.ceil(callDuration / 60));
  const estimatedCostPence = isEsim ? 0 : costMinutes * 4;
  const estimatedCostGbp = (estimatedCostPence / 100).toFixed(2);

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 mt-6">
      <div className="lg:col-span-6 p-5 rounded-3xl bg-slate-950/80 border border-slate-800 space-y-4">
        {/* Active Line & Tariff Bar */}
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-2 pb-3 border-b border-slate-800/80">
          <div>
            <span className="text-xs font-bold text-slate-400 uppercase font-mono block">
              {t("outgoingLine")}: <b className="text-cyan-400">{activeNumber?.phone_number}</b>
            </span>
            <span className="text-[11px] font-mono text-emerald-400">
              {isEsim ? t("tariffEsimNoLimit") : t("tariffVirtualPence")}
            </span>
          </div>
          <button
            onClick={onSimulateIncoming}
            className="px-2.5 py-1.5 rounded-xl bg-indigo-500/20 hover:bg-indigo-500/30 text-indigo-300 border border-indigo-500/30 text-[11px] font-semibold transition"
          >
            {t("simulateIncoming")}
          </button>
        </div>

        {/* Input */}
        <div className="p-4 rounded-2xl bg-slate-900 border border-slate-800 flex items-center justify-between">
          <input
            type="text"
            value={dialpadInput}
            onChange={(e) => setDialpadInput(e.target.value)}
            placeholder={t("enterPhoneNumberPlaceholder")}
            className="bg-transparent text-xl font-mono text-white tracking-wider w-full focus:outline-none"
          />
          {dialpadInput && (
            <button
              onClick={() => setDialpadInput((p) => p.slice(0, -1))}
              aria-label={t("clearDigit")}
              className="min-w-[40px] min-h-[40px] flex items-center justify-center text-slate-400 hover:text-white"
            >
              <Trash2 className="w-4 h-4" />
            </button>
          )}
        </div>

        {/* Keypad */}
        <div className="grid grid-cols-3 gap-2.5">
          {keys.map((key) => (
            <button
              key={key}
              onClick={() => {
                audioSynth.playDtmf(key);
                setDialpadInput((p) => p + key);
              }}
              className="py-3.5 rounded-2xl bg-slate-900/90 hover:bg-slate-800 border border-slate-800 text-lg font-bold font-mono text-white transition active:scale-95 shadow-sm"
            >
              {key}
            </button>
          ))}
        </div>

        {/* Dial Button */}
        <button
          onClick={onDial}
          className="w-full py-3.5 rounded-2xl bg-gradient-to-r from-emerald-500 to-teal-600 hover:from-emerald-400 text-slate-950 font-black text-sm flex items-center justify-center gap-2 shadow-lg shadow-emerald-500/20 transition"
        >
          <Phone className="w-4 h-4" />
          <span>
            {t("callNowBtn")} ({isEsim ? "eSIM" : "4p / min"})
          </span>
        </button>
      </div>

      {/* History */}
      <div className="lg:col-span-6 p-5 rounded-3xl bg-slate-950/80 border border-slate-800 flex flex-col justify-between">
        <div>
          <div className="flex items-center justify-between pb-3 border-b border-slate-800">
            <h3 className="text-xs font-bold text-white uppercase tracking-wider">{t("callHistoryTitle")}</h3>
            <span className="text-[11px] text-slate-400 font-mono">{callHistory.length} {t("entriesCount")}</span>
          </div>
          <div className="space-y-2 mt-3 max-h-72 overflow-y-auto pr-1">
            {callHistory.length === 0 && (
              <p className="text-xs text-slate-500 text-center py-6">{t("noCallsYet")}</p>
            )}
            {callHistory.map((call) => (
              <div
                key={call.id}
                onClick={() => setDialpadInput(call.phone_number)}
                className="p-3 rounded-2xl bg-slate-900 border border-slate-800/80 hover:border-slate-700 cursor-pointer flex items-center justify-between text-xs transition"
              >
                <div className="flex items-center gap-2.5">
                  {call.call_type === "incoming" ? (
                    <PhoneIncoming className="w-4 h-4 text-emerald-400" />
                  ) : call.call_type === "outgoing" ? (
                    <PhoneOutgoing className="w-4 h-4 text-cyan-400" />
                  ) : (
                    <PhoneMissed className="w-4 h-4 text-red-400" />
                  )}
                  <div>
                    <div className="font-bold text-white">{call.contact_name || call.phone_number}</div>
                    <div className="text-[11px] font-mono text-slate-400">{call.phone_number}</div>
                  </div>
                </div>
                <div className="text-right font-mono text-[11px]">
                  <span className="text-slate-400 block">{call.call_time}</span>
                  <span className="text-emerald-400">{call.duration}</span>
                </div>
              </div>
            ))}
          </div>
        </div>
        <div className="pt-3 border-t border-slate-800 text-[11px] text-slate-400 flex items-center justify-between">
          <span>{t("callsProtectedEncryption")}</span>
        </div>
      </div>

      {/* Active Call Modal */}
      {(callState === "calling" || callState === "in_call") && activeCallInfo && (
        <div
          className="fixed inset-0 z-50 bg-slate-950/90 backdrop-blur-md flex items-center justify-center p-4"
          style={{
            paddingTop: "max(env(safe-area-inset-top), 1rem)",
            paddingBottom: "max(env(safe-area-inset-bottom), 1rem)"
          }}
        >
          <div className="bg-slate-900 border border-slate-700 rounded-3xl p-6 max-w-sm w-full text-center space-y-5 shadow-2xl">
            <div className="w-20 h-20 mx-auto rounded-full bg-cyan-500/20 border-2 border-cyan-400 flex items-center justify-center text-cyan-400">
              <Phone className={`w-10 h-10 ${callState === "calling" ? "animate-pulse" : ""}`} />
            </div>
            <div>
              <span className="text-xs uppercase font-mono text-cyan-400 font-bold tracking-widest block mb-1">
                {callState === "calling" ? t("dialingCall") : t("voiceCallActive")}
              </span>
              <h3 className="text-2xl font-bold text-white">{activeCallInfo.name}</h3>
              <p className="text-sm font-mono text-slate-300 mt-1">{activeCallInfo.number}</p>

              {/* Live Duration and Live Cost */}
              <div className="text-xl font-mono font-black text-emerald-400 mt-3">
                {callState === "calling"
                  ? "--:--"
                  : `${Math.floor(callDuration / 60)}:${String(callDuration % 60).padStart(2, "0")}`}
              </div>

              <div className="mt-2 text-xs font-mono text-slate-400">
                {isEsim ? (
                  <span className="text-cyan-300">{t("esimNoFeeCall")}</span>
                ) : (
                  <span>
                    {t("billingSummary")}: <b className="text-emerald-400">{estimatedCostPence}p (£{estimatedCostGbp})</b> (4p/min)
                  </span>
                )}
              </div>
            </div>

            <div className="flex justify-center gap-3">
              <button
                onClick={onToggleMute}
                className={`p-3.5 rounded-2xl border transition ${
                  isMuted ? "bg-amber-500/20 text-amber-300 border-amber-500" : "bg-slate-800 text-slate-300 border-slate-700"
                }`}
                title={t("muteBtn")}
              >
                <VolumeX className="w-5 h-5" />
              </button>
              <button
                onClick={onToggleSpeaker}
                className={`p-3.5 rounded-2xl border transition ${
                  isSpeaker ? "bg-cyan-500/20 text-cyan-300 border-cyan-500" : "bg-slate-800 text-slate-300 border-slate-700"
                }`}
                title={t("speakerBtn")}
              >
                <Volume2 className="w-5 h-5" />
              </button>
            </div>

            <button
              onClick={onHangup}
              className="w-full py-3.5 rounded-2xl bg-red-600 hover:bg-red-500 text-white font-bold flex items-center justify-center gap-2 shadow-lg shadow-red-600/30 transition"
            >
              <PhoneOff className="w-5 h-5" />
              <span>{t("endCallBtn")}</span>
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
