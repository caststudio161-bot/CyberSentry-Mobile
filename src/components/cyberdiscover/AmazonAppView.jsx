import React, { useState } from "react";
import { ShoppingCart, Search, ShieldCheck, Star, Tag, Truck, Check, ExternalLink, Heart, Plus, Minus, ArrowRight } from "lucide-react";
import { toast } from "sonner";

const SAMPLE_PRODUCTS = [
  { id: "amz1", title: "CyberSentry Pro Hardware Security Dongle (2026 Edition)", price: "249.00 PLN", rating: 4.9, reviews: 1420, category: "Security", image: "https://images.unsplash.com/photo-1563770660941-20978e870e26?auto=format&fit=crop&w=400&q=80", badge: "Amazon's Choice" },
  { id: "amz2", title: "Smart Wi-Fi Router 6E Enterprise Edition with VPN Firewall", price: "599.00 PLN", rating: 4.8, reviews: 890, category: "Electronics", image: "https://images.unsplash.com/photo-1544197150-b99a580bb7a8?auto=format&fit=crop&w=400&q=80", badge: "Best Seller" },
  { id: "amz3", title: "Encrypted Secure Privacy Webcam Cover & Mic Blocker Set", price: "29.99 PLN", rating: 4.7, reviews: 3100, category: "Accessories", image: "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=400&q=80", badge: "Prime" },
  { id: "amz4", title: "Quantum Shield RFID Blocking Travel Wallet & Card Holder", price: "89.00 PLN", rating: 4.9, reviews: 650, category: "Accessories", image: "https://images.unsplash.com/photo-1627123424574-724758594e93?auto=format&fit=crop&w=400&q=80", badge: "Limited Deal" },
  { id: "amz5", title: "Ultra HD 4K Home Security IP Camera with Night Vision", price: "329.00 PLN", rating: 4.6, reviews: 540, category: "Security", image: "https://images.unsplash.com/photo-1557324232-b8917d7c3dcb?auto=format&fit=crop&w=400&q=80", badge: "Prime" },
  { id: "amz6", title: "CyberSentry Enterprise Guide: Advanced Network Defense", price: "119.00 PLN", rating: 5.0, reviews: 120, category: "Books", image: "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=400&q=80", badge: "New Release" }
];

export default function AmazonAppView() {
  const [searchQuery, setSearchQuery] = useState("");
  const [category, setCategory] = useState("All");
  const [cart, setCart] = useState([]);
  const [cartOpen, setCartOpen] = useState(false);

  const filteredProducts = SAMPLE_PRODUCTS.filter(p =>
    category === "All" || p.category === category
  ).filter(p =>
    !searchQuery || p.title.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const addToCart = (prod) => {
    setCart(prev => {
      const existing = prev.find(item => item.id === prod.id);
      if (existing) {
        return prev.map(item => item.id === prod.id ? { ...item, qty: item.qty + 1 } : item);
      }
      return [...prev, { ...prod, qty: 1 }];
    });
    toast.success(`Dodano do koszyka: ${prod.title}`);
  };

  const removeFromCart = (id) => {
    setCart(prev => prev.filter(item => item.id !== id));
    toast.info("Usunięto produkt z koszyka");
  };

  const totalPrice = cart.reduce((sum, item) => {
    const num = parseFloat(item.price.replace(" PLN", "").replace(",", "")) || 0;
    return sum + num * item.qty;
  }, 0);

  return (
    <div className="w-full min-h-[calc(100dvh-150px)] bg-slate-950 text-slate-100 flex flex-col p-4 sm:p-6 overflow-y-auto">
      {/* Amazon Hub Top Header */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-white/10">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-2xl bg-amber-500 flex items-center justify-center shadow-lg shadow-amber-500/30 text-slate-950 font-black text-xl">
            a
          </div>
          <div>
            <h2 className="text-lg font-bold text-white flex items-center gap-2">
              CyberDiscover Amazon Secure Hub
              <span className="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-amber-500/20 text-amber-300 border border-amber-500/30">Verified Safe Store</span>
            </h2>
            <p className="text-xs text-slate-400">Bezpieczne zakupy online z weryfikacją cen, ochroną przed oszustwami i darmową dostawą Prime</p>
          </div>
        </div>

        {/* Search Bar + Cart */}
        <div className="flex items-center gap-3 flex-1 max-w-lg">
          <div className="flex-1 flex items-center gap-2 px-3 py-2 rounded-2xl bg-white/5 border border-white/15 focus-within:border-amber-400">
            <Search className="w-4 h-4 text-amber-400 shrink-0" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Szukaj produktów, elektroniki, gadżetów…"
              className="w-full bg-transparent text-xs text-white placeholder-slate-400 focus:outline-none"
            />
          </div>
          <button
            onClick={() => setCartOpen(true)}
            className="relative px-4 py-2 rounded-2xl bg-amber-500 hover:bg-amber-400 text-slate-950 text-xs font-bold transition flex items-center gap-2 shadow"
          >
            <ShoppingCart className="w-4 h-4" />
            <span className="hidden sm:inline">Koszyk</span>
            {cart.length > 0 && (
              <span className="absolute -top-1.5 -right-1.5 w-5 h-5 rounded-full bg-red-600 text-white text-[10px] font-bold flex items-center justify-center">
                {cart.reduce((a, b) => a + b.qty, 0)}
              </span>
            )}
          </button>
        </div>
      </div>

      {/* Trust banner */}
      <div className="my-4 p-3 rounded-2xl bg-amber-500/10 border border-amber-500/25 flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-2.5">
          <ShieldCheck className="w-5 h-5 text-amber-400 shrink-0" />
          <span className="text-xs text-amber-200">Wszystkie oferty są monitorowane przez CyberSentry Scam Shield · Gwarancja autentyczności i bezpiecznej płatności</span>
        </div>
        <div className="flex items-center gap-2 text-xs font-semibold text-amber-300">
          <Truck className="w-4 h-4" /> Darmowa dostawa Prime od 40 PLN
        </div>
      </div>

      {/* Category filters */}
      <div className="flex items-center gap-2 overflow-x-auto pb-2 mb-4">
        {["All", "Security", "Electronics", "Accessories", "Books"].map((cat) => (
          <button
            key={cat}
            onClick={() => setCategory(cat)}
            className={`px-4 py-1.5 rounded-xl text-xs font-semibold transition shrink-0 ${
              category === cat
                ? "bg-amber-500 text-slate-950 shadow-lg shadow-amber-500/30"
                : "bg-white/10 text-slate-300 hover:bg-white/15"
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* Product Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4">
        {filteredProducts.map((prod) => (
          <div
            key={prod.id}
            className="group rounded-3xl bg-white/5 border border-white/10 hover:border-amber-500/40 p-4 transition flex flex-col justify-between"
          >
            <div>
              <div className="relative aspect-square rounded-2xl overflow-hidden bg-slate-900 mb-3 flex items-center justify-center">
                <img src={prod.image} alt={prod.title} className="w-full h-full object-cover group-hover:scale-105 transition duration-300" />
                <span className="absolute top-2 left-2 px-2.5 py-1 rounded-xl bg-amber-500/90 text-slate-950 font-bold text-[10px]">
                  {prod.badge}
                </span>
              </div>
              <h4 className="text-xs font-bold text-white line-clamp-2 group-hover:text-amber-400 transition">{prod.title}</h4>
              <div className="flex items-center gap-1.5 mt-2">
                <div className="flex items-center text-amber-400">
                  <Star className="w-3.5 h-3.5 fill-amber-400" />
                  <span className="text-xs font-bold ml-1 text-white">{prod.rating}</span>
                </div>
                <span className="text-[10px] text-slate-400">({prod.reviews} opinii)</span>
              </div>
            </div>

            <div className="mt-4 pt-3 border-t border-white/10 flex items-center justify-between">
              <div>
                <div className="text-[10px] text-slate-400">Cena promocyjna</div>
                <div className="text-sm font-extrabold text-amber-300 font-mono">{prod.price}</div>
              </div>
              <button
                onClick={() => addToCart(prod)}
                className="px-3 py-2 rounded-xl bg-amber-500 hover:bg-amber-400 text-slate-950 text-xs font-bold transition flex items-center gap-1.5 shadow"
              >
                <Plus className="w-3.5 h-3.5" /> Do koszyka
              </button>
            </div>
          </div>
        ))}
      </div>

      {/* Cart Drawer Modal */}
      {cartOpen && (
        <div className="fixed inset-0 z-50 flex justify-end">
          <div className="fixed inset-0 bg-black/70 backdrop-blur-sm" onClick={() => setCartOpen(false)} />
          <div className="relative w-full max-w-md bg-[#0a0f1c] border-l border-slate-800 flex flex-col h-full shadow-2xl z-10 p-6">
            <div className="flex items-center justify-between pb-4 border-b border-slate-800">
              <h3 className="font-bold text-base text-white flex items-center gap-2">
                <ShoppingCart className="w-5 h-5 text-amber-400" /> Twój Koszyk Amazon ({cart.reduce((a, b) => a + b.qty, 0)})
              </h3>
              <button onClick={() => setCartOpen(false)} className="p-1.5 rounded-lg text-slate-400 hover:text-white">✕</button>
            </div>

            <div className="flex-1 overflow-y-auto py-4 space-y-3">
              {cart.length === 0 ? (
                <div className="text-center py-20 text-slate-500 text-xs">Koszyk jest pusty. Dodaj produkty z katalogu.</div>
              ) : (
                cart.map((item) => (
                  <div key={item.id} className="flex items-center gap-3 p-3 rounded-2xl bg-white/5 border border-white/10">
                    <img src={item.image} alt={item.title} className="w-16 h-16 rounded-xl object-cover shrink-0" />
                    <div className="flex-1 min-w-0">
                      <h5 className="text-xs font-semibold text-white truncate">{item.title}</h5>
                      <p className="text-xs text-amber-400 font-mono font-bold mt-1">{item.price} x {item.qty}</p>
                    </div>
                    <button onClick={() => removeFromCart(item.id)} className="p-2 rounded-xl bg-red-500/20 text-red-400 hover:bg-red-500/30">
                      ✕
                    </button>
                  </div>
                ))
              )}
            </div>

            {cart.length > 0 && (
              <div className="pt-4 border-t border-slate-800 space-y-3">
                <div className="flex items-center justify-between text-sm">
                  <span className="text-slate-400">Suma całkowita:</span>
                  <span className="font-extrabold text-amber-300 font-mono text-base">{totalPrice.toFixed(2)} PLN</span>
                </div>
                <button
                  onClick={() => {
                    toast.success("Zamówienie złożone pomyślnie! Dostawa w 24h z CyberSentry Prime.");
                    setCart([]);
                    setCartOpen(false);
                  }}
                  className="w-full py-3 rounded-2xl bg-amber-500 hover:bg-amber-400 text-slate-950 font-bold text-sm transition shadow-lg flex items-center justify-center gap-2"
                >
                  Przejdź do bezpiecznej kasacji <ArrowRight className="w-4 h-4" />
                </button>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
