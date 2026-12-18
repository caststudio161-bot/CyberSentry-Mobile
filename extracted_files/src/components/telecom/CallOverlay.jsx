import React from 'react';
import { PhoneOff, Pause, Play } from 'lucide-react';

export default function CallOverlay({ call, onAction }) {
  if (!call || call.status === 'idle') return null;

  return (
    <div className="fixed top-0 left-0 right-0 z-[100] bg-slate-900 border-b border-slate-700 p-3 shadow-2xl flex items-center justify-between">
      <div>
        <p className="text-[10px] font-bold text-cyan-400 uppercase tracking-wider">Trwa połączenie</p>
        <p className="text-sm font-semibold text-slate-100">{call.contactName || call.phoneNumber}</p>
        <p className="text-[10px] text-slate-400 font-mono">{call.duration || '00:00'}</p>
      </div>
      <div className="flex gap-2">
        {call.status === 'on_hold' ? (
          <button onClick={() => onAction('resume')} className="p-2.5 bg-emerald-600 rounded-full text-white shadow-lg"><Play className="w-4 h-4"/></button>
        ) : (
          <button onClick={() => onAction('hold')} className="p-2.5 bg-amber-600 rounded-full text-white shadow-lg"><Pause className="w-4 h-4"/></button>
        )}
        <button onClick={() => onAction('end')} className="p-2.5 bg-red-600 rounded-full text-white shadow-lg"><PhoneOff className="w-4 h-4"/></button>
      </div>
    </div>
  );
}
