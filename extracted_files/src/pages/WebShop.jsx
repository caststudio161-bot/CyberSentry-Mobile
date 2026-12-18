import React, { useState, useEffect, useCallback } from "react";
import { Link } from "react-router-dom";
import { ShoppingBag, Loader2, Search, Globe, Wifi, Phone, Smartphone, Megaphone, ShoppingCart } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { rpGet, rpPost } from "@/lib/resellportal";
import { toast } from "@/components/ui/use-toast";
import ProductCard from "@/components/webshop/ProductCard";
import CartDrawer from "@/components/webshop/CartDrawer";

const TABS = [
  { id: "esim", label: "eSIM Data", icon: Smartphone, path: "/esim-packages" },
  { id: "vpn", label: "VPN Servers", icon: Wifi, path: "/vpn/servers" },
  { id: "phone", label: "Phone Lines", icon: Phone, path: "/business-phone/search?country=PL&type=local" },
  { id: "smm", label: "SMM", icon: Megaphone, path: "/smm-services" },
  { id: "domain", label: "Domains", icon: Globe, path: null },
];

export default function WebShop() {
  const [tab, setTab] = useState("esim");
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const [cart, setCart] = useState([]);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [placing, setPlacing] = useState(false);
  const [placedNote, setPlacedNote] = useState("");
  const [domainQuery, setDomainQuery] = useState("");
  const [me, setMe] = useState(null);
  const [profile, setProfile] = useState(null);

  const loadProfile = async () => {
    try {
      const m = await base44.auth.me();
      setMe(m);
      const ps = await base44.entities.UserProfile.filter({ email: m.email });
      if (ps.length) setProfile(ps[0]);
    } catch (e) {}
  };
  useEffect(() => { loadProfile(); }, []);

  const load = useCallback(async () => {
    const t = TABS.find((x) => x.id === tab);
    if (!t?.path) { setItems([]); return; }
    setLoading(true); setItems([]);
    const r = await rpGet(t.path);
    if (!r.ok) { setLoading(false); toast({ title: "Catalog error", description: r.error || `HTTP ${r.status}`, variant: "destructive" }); return; }
    setItems(normalize(tab, r.data));
    setLoading(false);
  }, [tab]);

  useEffect(() => { load(); }, [load]);

  const searchDomains = async () => {
    if (!domainQuery.trim()) return;
    setLoading(true); setItems([]);
    const r = await rpGet(`/domain-search?query=${encodeURIComponent(domainQuery.trim())}`);
    if (!r.ok) { setLoading(false); toast({ title: "Domain search error", description: r.error, variant: "destructive" }); return; }
    setItems(normalize("domain", r.data));
    setLoading(false);
  };

  const addToCart = (it) => {
    setCart((prev) => (prev.some((p) => p.key === it.key) ? prev : [...prev, it]));
    setPlacedNote("");
    toast({ title: "Added to cart", description: it.name });
  };
  const removeFromCart = (key) => setCart((prev) => prev.filter((p) => p.key !== key));

  const placeOrder = async () => {
    if (!cart.length || placing) return;
    if (!me) { toast({ title: "Sign in required", variant: "destructive" }); return; }
    setPlacing(true); setPlacedNote("");
    const orderPayload = {
      items: cart.map((c) => ({ type: c.type, code: c.code, name: c.name, price: c.price, quantity: c.quantity })),
      customer_email: me.email,
      customer_name: profile ? `${profile.first_name} ${profile.last_name}` : me.email,
      tax_id: profile?.tax_id || "",
    };
    const r = await rpPost("/orders", orderPayload);
    if (!r.ok) {
      setPlacing(false);
      toast({ title: "Order failed", description: r.data?.message || r.error || `HTTP ${r.status}`, variant: "destructive" });
      return;
    }
    // Create an invoice record in the user profile + email it
    const total = cart.reduce((s, i) => s + (i.price || 0) * (i.quantity || 1), 0);
    const invNo = `RP-${Date.now().toString().slice(-8)}`;
    try {
      await base44.entities.Invoice.create({
        profile_id: profile?.id || "",
        invoice_number: invNo,
        customer_name: orderPayload.customer_name,
        customer_email: me.email,
        amount: total,
        currency: "EUR",
        payment_method: "resellportal",
        payment_date: new Date().toISOString(),
        package_tier: "webshop",
        billing_address: profile?.billing_address || "",
      });
      await base44.integrations.Core.SendEmail({
        to: me.email,
        subject: `SyncPower WebShop — Invoice ${invNo}`,
        html: invoiceHTML(invNo, orderPayload.customer_name, me.email, cart, total, profile?.tax_id),
      });
    } catch (e) { console.error("invoice/email error", e); }
    setCart([]);
    setDrawerOpen(false);
    setPlacing(false);
    setPlacedNote(`Order placed — invoice ${invNo} emailed to you.`);
    toast({ title: "Order placed", description: `Invoice ${invNo} emailed to ${me.email}` });
  };

  return (
    <div className="p-6 max-w-6xl mx-auto space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2"><ShoppingBag className="w-6 h-6 text-cyan-400" /> WebShop</h1>
          <p className="text-slate-400 text-sm">Wholesale catalog powered by ResellPortal API.</p>
        </div>
        <button onClick={() => setDrawerOpen(true)} className="relative min-h-[44px] px-4 rounded-xl bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-2">
          <ShoppingCart className="w-4 h-4" /> Cart
          {cart.length > 0 && <span className="absolute -top-1.5 -right-1.5 bg-red-500 text-white text-[10px] rounded-full w-5 h-5 flex items-center justify-center">{cart.length}</span>}
        </button>
      </div>

      <div className="flex flex-wrap gap-2">
        {TABS.map((t) => {
          const Icon = t.icon;
          return (
            <button key={t.id} onClick={() => setTab(t.id)} className={`flex items-center gap-2 px-3.5 py-2 min-h-[44px] rounded-xl text-xs font-bold transition ${tab === t.id ? "bg-gradient-to-r from-cyan-500 to-blue-600 text-slate-950" : "bg-slate-950 text-slate-300 border border-slate-800 hover:border-slate-700"}`}>
              <Icon className="w-3.5 h-3.5" /> {t.label}
            </button>
          );
        })}
      </div>

      {tab === "domain" && (
        <div className="flex gap-2">
          <input value={domainQuery} onChange={(e) => setDomainQuery(e.target.value)} placeholder="e.g. mybrand" className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none" />
          <button onClick={searchDomains} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-2"><Search className="w-4 h-4" /> Search</button>
        </div>
      )}

      {loading ? (
        <div className="flex justify-center py-16"><Loader2 className="w-8 h-8 text-cyan-400 animate-spin" /></div>
      ) : items.length === 0 ? (
        <p className="text-center text-slate-500 py-16 text-sm">No items available for this catalog.</p>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
          {items.map((it) => (
            <ProductCard key={it.key} title={it.name} subtitle={it.subtitle} priceLabel={it.priceLabel} badge={it.badge} onAdd={() => addToCart(it)} />
          ))}
        </div>
      )}

      <p className="text-xs text-slate-600 leading-relaxed">
        <Link to="/orders" className="text-cyan-400 hover:underline">View active services & billing →</Link> · Purchases are governed by the unified SyncPower purchase, privacy, personal-data, complaint and refund policy. Premium packages are independent of external-operator add-on licenses and are not bundled.
      </p>

      <CartDrawer open={drawerOpen} items={cart} onClose={() => setDrawerOpen(false)} onRemove={removeFromCart} onCheckout={placeOrder} placing={placing} placedNote={placedNote} />
    </div>
  );
}

function normalize(tab, data) {
  if (!data) return [];
  if (tab === "esim") return (data.packages || []).slice(0, 60).map((p) => ({
    key: `esim-${p.package_code}`, type: "esim", code: p.package_code, name: p.name,
    subtitle: `${p.location || ""} · ${p.data_volume || ""} · ${p.duration || ""} · ${p.speed || ""}`,
    price: p.price, priceLabel: `€${Number(p.price).toFixed(2)}`, badge: "5G",
  }));
  if (tab === "vpn") return (data.servers || []).slice(0, 60).map((s) => ({
    key: `vpn-${s.id}`, type: "vpn", code: String(s.id), name: s.name,
    subtitle: `${s.city || ""} · ${s.country_code || ""} · WireGuard 1 Gbps`,
    price: 0, priceLabel: "Config", badge: s.country_code,
  }));
  if (tab === "phone") return (data.numbers || []).map((n, i) => ({
    key: `phone-${n.number || n.did || i}`, type: "phone", code: n.number || n.did || "", name: n.number || n.did || "DID Line",
    subtitle: `${data.country || ""} · ${n.type || "local"}`, price: 0, priceLabel: n.price ? `€${n.price}` : "Quote", badge: "DID",
  }));
  if (tab === "smm") return (data.services || []).slice(0, 60).map((s) => ({
    key: `smm-${s.service_id}`, type: "smm", code: String(s.service_id), name: s.name,
    subtitle: `${s.category || s.platform || ""} · ${s.service_type || ""}`,
    price: Number(s.rate_per_1000 || 0) / 1000, priceLabel: `€${(Number(s.rate_per_1000 || 0) / 1000).toFixed(3)}/u`, badge: s.quality_tier,
  }));
  if (tab === "domain") return (data.results || data.domains || []).map((d, i) => ({
    key: `dom-${d.domain || d.name || i}`, type: "domain", code: d.domain || d.name || "", name: d.domain || d.name || "",
    subtitle: d.available ? "Available" : "Taken", price: Number(d.price || 0), priceLabel: d.price ? `€${d.price}` : "—", badge: "TLD",
  }));
  return [];
}

function invoiceHTML(invNo, name, email, cart, total, taxId) {
  const rows = cart.map((c) => `<tr><td style="padding:6px 10px;border-bottom:1px solid #1e293b">${c.name}</td><td style="padding:6px 10px;border-bottom:1px solid #1e293b;text-transform:uppercase">${c.type}</td><td style="padding:6px 10px;border-bottom:1px solid #1e293b;text-align:right">€${(c.price || 0).toFixed(2)}</td></tr>`).join("");
  return `<div style="font-family:Inter,Arial,sans-serif;background:#080c14;color:#e2e8f0;padding:24px;max-width:600px;margin:auto">
    <h2 style="color:#22d3ee">SyncPower WebShop — Invoice ${invNo}</h2>
    <p style="color:#94a3b8;font-size:13px">Issued: ${new Date().toLocaleString()}</p>
    <p style="font-size:13px"><b>Customer:</b> ${name}<br><b>Email:</b> ${email}<br><b>Tax ID / PESEL / NIP:</b> ${taxId || "—"}</p>
    <table style="width:100%;border-collapse:collapse;margin:14px 0;font-size:13px"><thead><tr style="color:#94a3b8;text-align:left"><th style="padding:6px 10px;border-bottom:1px solid #334155">Item</th><th style="padding:6px 10px;border-bottom:1px solid #334155">Type</th><th style="padding:6px 10px;border-bottom:1px solid #334155;text-align:right">Price</th></tr></thead><tbody>${rows}</tbody></table>
    <p style="font-size:15px"><b>Total:</b> <span style="color:#22d3ee">€${total.toFixed(2)}</span></p>
    <hr style="border-color:#1e293b;margin:18px 0">
    <p style="font-size:12px;color:#64748b">Issuer: SyncPower Dev&IT Solutions · Registered Service 001/26/17UK-WLS. Billing is consolidated monthly and synced with the SyncPower Portal. Premium packages are independent of external-operator add-on licenses and are not bundled with them. This purchase is governed by the unified purchase, privacy, personal-data, complaint and refund policy for CyberSentry & SyncPower Portal. For returns and complaints, contact support.</p>
    <p style="font-size:12px;color:#64748b;margin-top:10px">CyberSentry — unified mobile security & telecom. One account across cybersentry-app.base44.app and syncpower.appserviceportal.com.</p>
  </div>`;
}