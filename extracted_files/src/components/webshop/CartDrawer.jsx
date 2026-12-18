import React from "react";
import { X, Trash2, ShoppingCart, Loader2, ShieldCheck } from "lucide-react";

export default function CartDrawer({ open, items, onClose, onRemove, onCheckout, placing, placedNote }) {
  const total = items.reduce((s, i) => s + (i.price || 0) * (i.quantity || 1), 0);
  return (
    <>
      {open && <div className="fixed inset-0 bg-black/60 z-[70] lg:hidden" onClick={onClose} />}
      <aside
        className={`fixed top-0 right-0 z-[71] h-full w-[88vw] max-w-sm bg-[#0a0f1c] border-l border-slate-800 transform transition-transform duration-300 flex flex-col ${
          open ? "translate-x-0" : "translate-x-full"
        }`}
      >
        <div className="flex items-center justify-between p-4 border-b border-slate-800">
          <h3 className="font-bold flex items-center gap-2"><ShoppingCart className="w-5 h-5 text-cyan-400" /> Cart</h3>
          <button onClick={onClose} aria-label="Close cart" className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-400 hover:text-white hover:bg-slate-800">
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="flex-1 overflow-y-auto p-4 space-y-3">
          {items.length === 0 ? (
            <p className="text-sm text-slate-500 text-center py-10">Your cart is empty.</p>
          ) : (
            items.map((it) => (
              <div key={it.key} className="flex items-start gap-3 p-3 rounded-xl bg-slate-900/40 border border-slate-800">
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium truncate">{it.name}</p>
                  <p className="text-xs text-slate-500 capitalize">{it.type}</p>
                  <p className="text-sm text-cyan-400 font-mono mt-0.5">{it.priceLabel}</p>
                </div>
                <button onClick={() => onRemove(it.key)} aria-label="Remove" className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-red-400 hover:bg-red-500/10">
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            ))
          )}
        </div>

        <div className="p-4 border-t border-slate-800 space-y-3">
          <div className="flex items-center justify-between text-sm">
            <span className="text-slate-400">Total</span>
            <span className="font-bold text-cyan-400 font-mono">€{total.toFixed(2)}</span>
          </div>
          {placedNote && (
            <p className="text-xs text-emerald-400 flex items-center gap-1.5"><ShieldCheck className="w-3.5 h-3.5" />{placedNote}</p>
          )}
          <button
            onClick={onCheckout}
            disabled={!items.length || placing}
            className="w-full min-h-[44px] py-2.5 rounded-xl bg-cyan-500 text-slate-950 text-sm font-bold hover:bg-cyan-400 disabled:opacity-50 flex items-center justify-center gap-2"
          >
            {placing ? <Loader2 className="w-4 h-4 animate-spin" /> : <ShoppingCart className="w-4 h-4" />}
            Place order
          </button>
          <p className="text-[11px] text-slate-600 leading-snug">
            Invoices are created in your profile and emailed to you. Premium packages are independent of external-operator add-on licenses and are not bundled.
          </p>
        </div>
      </aside>
    </>
  );
}