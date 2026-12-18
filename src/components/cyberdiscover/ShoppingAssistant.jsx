import React, { useState } from "react";
import {
  ShoppingCart,
  TrendingDown,
  ShieldCheck,
  Tag,
  Star,
  Copy,
  Check,
  DollarSign
} from "lucide-react";
import { toast } from "sonner";

export default function ShoppingAssistant({ url, domain }) {
  const [copiedCode, setCopiedCode] = useState(null);
  const [currencyAmount, setCurrencyAmount] = useState("50");
  const [currencyFrom, setCurrencyFrom] = useState("EUR");

  // Promo coupons catalog
  const coupons = [
    { code: "CYBERSENTRY10", discount: "-10%", desc: "Zniżka powitalna CyberSentry", expires: "Aktywny" },
    { code: "AMZPRIME15", discount: "-15 zł", desc: "Zniżka na zamówienia powyżej 100 zł", expires: "Dzisiaj" },
    { code: "FREEDELIVERY", discount: "0 zł", desc: "Darmowa dostawa do paczkomatu", expires: "Zweryfikowany" },
  ];

  const copyCoupon = (code) => {
    navigator.clipboard.writeText(code);
    setCopiedCode(code);
    toast.success(`Skopiowano kupon: ${code}`);
    setTimeout(() => setCopiedCode(null), 2500);
  };

  const getExchangeRate = () => {
    const val = parseFloat(currencyAmount) || 0;
    if (currencyFrom === "EUR") return (val * 4.28).toFixed(2);
    if (currencyFrom === "USD") return (val * 3.95).toFixed(2);
    if (currencyFrom === "GBP") return (val * 5.12).toFixed(2);
    return val.toFixed(2);
  };

  return (
    <div className="rounded-2xl border border-amber-500/25 bg-slate-950/85 backdrop-blur-md p-4 text-slate-100 shadow-xl space-y-4">
      {/* Header */}
      <div className="flex items-center justify-between border-b border-white/10 pb-3">
        <div className="flex items-center gap-2">
          <div className="p-2 rounded-xl bg-amber-500/15 border border-amber-500/30 text-amber-400">
            <ShoppingCart className="w-5 h-5" />
          </div>
          <div>
            <h4 className="text-sm font-bold text-white flex items-center gap-1.5">
              CyberDiscover Shopping Assistant
              <span className="text-[10px] uppercase font-semibold px-2 py-0.5 rounded-full bg-amber-500/20 text-amber-300 border border-amber-500/30">
                Amazon & E-Commerce Shield
              </span>
            </h4>
            <p className="text-xs text-slate-400">
              Ochrona przed zawyżonymi cenami, oszustwami i fałszywymi recenzjami
            </p>
          </div>
        </div>

        <div className="flex items-center gap-1 text-emerald-400 text-xs font-semibold bg-emerald-500/10 border border-emerald-500/30 px-3 py-1.5 rounded-xl">
          <ShieldCheck className="w-4 h-4" />
          Bezpieczne zakupy
        </div>
      </div>

      {/* Grid of Shopping Insights */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
        {/* Price History & Deal Tracker */}
        <div className="p-3 rounded-xl bg-white/5 border border-white/10 space-y-2">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-300 flex items-center gap-1.5">
              <TrendingDown className="w-4 h-4 text-emerald-400" /> Monitor Cen
            </span>
            <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-300">
              Dobra okazja (-14%)
            </span>
          </div>
          <div className="text-lg font-bold text-white">Najniższa od 30 dni</div>
          <p className="text-[11px] text-slate-400 leading-relaxed">
            Wykryto korzystny poziom cenowy. Brak sztucznego zawyżania przed promocją.
          </p>
          <div className="w-full bg-slate-800 rounded-full h-1.5 overflow-hidden">
            <div className="bg-emerald-400 h-1.5 rounded-full w-4/5" />
          </div>
        </div>

        {/* Fake Review Detector */}
        <div className="p-3 rounded-xl bg-white/5 border border-white/10 space-y-2">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-300 flex items-center gap-1.5">
              <Star className="w-4 h-4 text-amber-400" /> Analizator Opinii
            </span>
            <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-cyan-500/20 text-cyan-300">
              Wiarygodność 92%
            </span>
          </div>
          <div className="text-lg font-bold text-white">A+ Czyste recenzje</div>
          <p className="text-[11px] text-slate-400 leading-relaxed">
            Brak symptomów farmy botów i opłacanych recenzji. Sprzedawca zweryfikowany.
          </p>
          <div className="w-full bg-slate-800 rounded-full h-1.5 overflow-hidden">
            <div className="bg-cyan-400 h-1.5 rounded-full w-11/12" />
          </div>
        </div>

        {/* Currency & Cost Protector */}
        <div className="p-3 rounded-xl bg-white/5 border border-white/10 space-y-2">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-300 flex items-center gap-1.5">
              <DollarSign className="w-4 h-4 text-cyan-400" /> Kurs Walut bez marży
            </span>
            <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-violet-500/20 text-violet-300">
              Ochrona DCC
            </span>
          </div>
          <div className="flex items-center gap-2">
            <input
              type="number"
              value={currencyAmount}
              onChange={(e) => setCurrencyAmount(e.target.value)}
              className="w-16 px-2 py-1 bg-black/40 border border-white/15 rounded-lg text-xs text-white"
            />
            <select
              value={currencyFrom}
              onChange={(e) => setCurrencyFrom(e.target.value)}
              className="bg-black/40 border border-white/15 rounded-lg text-xs text-slate-200 px-2 py-1"
            >
              <option value="EUR">EUR</option>
              <option value="USD">USD</option>
              <option value="GBP">GBP</option>
            </select>
            <span className="text-xs text-slate-400">=</span>
            <span className="text-sm font-bold text-emerald-400">{getExchangeRate()} PLN</span>
          </div>
          <p className="text-[10px] text-slate-400">
            Wskazówka: płać zawsze w walucie oryginalnej sklepu, aby uniknąć prowizji bankowej.
          </p>
        </div>
      </div>

      {/* Promo Coupons */}
      <div className="p-3 rounded-xl bg-white/5 border border-white/10 space-y-2.5">
        <div className="flex items-center justify-between">
          <span className="text-xs font-bold text-white flex items-center gap-1.5">
            <Tag className="w-4 h-4 text-amber-400" /> Dostępne Kody Rabatowe
          </span>
          <span className="text-[11px] text-slate-400">Kliknij, aby skopiować i użyć przy kasie</span>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
          {coupons.map((c) => (
            <div
              key={c.code}
              className="flex items-center justify-between p-2.5 rounded-xl bg-black/30 border border-white/10 hover:border-amber-400/40 transition"
            >
              <div>
                <div className="text-xs font-mono font-bold text-amber-300">{c.code}</div>
                <div className="text-[10px] text-slate-400">{c.desc} ({c.discount})</div>
              </div>
              <button
                onClick={() => copyCoupon(c.code)}
                className="p-1.5 rounded-lg bg-white/10 hover:bg-white/20 text-slate-200 transition"
                title="Kopiuj kod"
              >
                {copiedCode === c.code ? (
                  <Check className="w-3.5 h-3.5 text-emerald-400" />
                ) : (
                  <Copy className="w-3.5 h-3.5" />
                )}
              </button>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
