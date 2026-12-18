import React from "react";
import { Link } from "react-router-dom";
import { PhoneCall, ShoppingBag, ChevronRight } from "lucide-react";

// Non-blocking mini promo widgets for the dashboard — SyncPower Mobile + WebShop.
export default function DashboardPromoWidgets() {
  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
      <Link
        to="/telecom"
        className="group rounded-2xl bg-gradient-to-br from-cyan-500/10 to-blue-600/10 border border-cyan-500/20 p-4 flex items-center gap-3 hover:border-cyan-500/40 transition"
      >
        <div className="w-10 h-10 rounded-xl bg-cyan-500/15 border border-cyan-500/30 flex items-center justify-center text-cyan-400 shrink-0">
          <PhoneCall className="w-5 h-5" />
        </div>
        <div className="flex-1 min-w-0">
          <p className="text-sm font-semibold">SyncPower Mobile</p>
          <p className="text-xs text-slate-400 truncate">eSIM, SIP/VoIP dialer & SMS — telecom center</p>
        </div>
        <ChevronRight className="w-4 h-4 text-slate-500 group-hover:text-cyan-400" />
      </Link>

      <Link
        to="/webshop"
        className="group rounded-2xl bg-gradient-to-br from-emerald-500/10 to-teal-600/10 border border-emerald-500/20 p-4 flex items-center gap-3 hover:border-emerald-500/40 transition"
      >
        <div className="w-10 h-10 rounded-xl bg-emerald-500/15 border border-emerald-500/30 flex items-center justify-center text-emerald-400 shrink-0">
          <ShoppingBag className="w-5 h-5" />
        </div>
        <div className="flex-1 min-w-0">
          <p className="text-sm font-semibold">WebShop</p>
          <p className="text-xs text-slate-400 truncate">eSIM data, VPN, DID, SMM & domains — wholesale catalog</p>
        </div>
        <ChevronRight className="w-4 h-4 text-slate-500 group-hover:text-emerald-400" />
      </Link>
    </div>
  );
}