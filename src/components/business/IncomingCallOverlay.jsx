import React, { useEffect, useState } from "react";
import { Phone, PhoneOff, Clock, MessageSquare } from "lucide-react";

// eSIM / VoIP incoming call overlay. Calls are internet-based (VoIP). When the
// user is busy, the caller gets a "person is busy, try calling later" message.
// Blue notification theme. This is a UI demo — a real VoIP stack needs a native agent.
export default function IncomingCallOverlay({ call, onClose }) {
  const [state, setState] = useState("ringing"); // ringing | in-call | busy-sent
  const [callerBusy, setCallerBusy] = useState(false);

  useEffect(() => { if (call) { setState("ringing"); setCallerBusy(false); } }, [call]);
  if (!call) return null;

  const answer = () => setState("in-call");
  const reject = () => { setCallerBusy(true); setState("busy-sent"); setTimeout(onClose, 2500); };
  const callback = () => { setState("busy-sent"); setCallerBusy(true); setTimeout(onClose, 2500); };

  return (
    <div className="fixed inset-0 bg-blue-950/80 backdrop-blur-md flex items-center justify-center z-[60] p-6">
      <div className="w-full max-w-sm bg-[#0a1428] border border-blue-500/40 rounded-3xl p-6 text-center">
        <div className="h-1 bg-blue-500 rounded-full mb-5" />
        <div className="w-20 h-20 mx-auto rounded-full bg-blue-500/20 border-2 border-blue-400 flex items-center justify-center mb-4">
          <Phone className="w-9 h-9 text-blue-300" />
        </div>
        {state === "ringing" && (
          <>
            <div className="text-lg font-bold text-white">{call.number || "Unknown"}</div>
            <div className="text-xs text-blue-300 mt-1">Incoming VoIP call · SyncPower Mobile eSIM</div>
            <div className="flex items-center justify-center gap-4 mt-6">
              <button onClick={reject} className="flex flex-col items-center gap-1.5">
                <div className="w-14 h-14 rounded-full bg-red-500 flex items-center justify-center"><PhoneOff className="w-6 h-6 text-white" /></div>
                <span className="text-[10px] text-slate-300">Reject</span>
              </button>
              <button onClick={callback} className="flex flex-col items-center gap-1.5">
                <div className="w-14 h-14 rounded-full bg-amber-500 flex items-center justify-center"><Clock className="w-6 h-6 text-white" /></div>
                <span className="text-[10px] text-slate-300">Call back later</span>
              </button>
              <button onClick={answer} className="flex flex-col items-center gap-1.5">
                <div className="w-14 h-14 rounded-full bg-emerald-500 flex items-center justify-center animate-pulse"><Phone className="w-6 h-6 text-white" /></div>
                <span className="text-[10px] text-slate-300">Answer</span>
              </button>
            </div>
          </>
        )}
        {state === "in-call" && (
          <>
            <div className="text-lg font-bold text-white">{call.number || "Unknown"}</div>
            <div className="text-xs text-emerald-300 mt-1">Connected · VoIP</div>
            <div className="text-2xl font-mono text-blue-200 mt-4">00:0{Math.floor(Date.now() / 1000) % 6}</div>
            <button onClick={onClose} className="mt-6 w-14 h-14 mx-auto rounded-full bg-red-500 flex items-center justify-center"><PhoneOff className="w-6 h-6 text-white" /></button>
          </>
        )}
        {state === "busy-sent" && callerBusy && (
          <>
            <div className="text-lg font-bold text-white">Busy</div>
            <div className="text-xs text-blue-300 mt-2 flex items-center justify-center gap-1.5"><MessageSquare className="w-3.5 h-3.5" /> The caller was notified: "Person is busy, try calling later."</div>
          </>
        )}
      </div>
    </div>
  );
}