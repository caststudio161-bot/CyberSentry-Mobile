import React, { useState, useEffect } from "react";
import { Smartphone, Wifi, QrCode, MessageCircle, Zap, FileText, Loader2 } from "lucide-react";
import { useNavigate } from "react-router-dom";
import { base44 } from "@/api/base44Client";
import { rpGet } from "@/lib/resellportal";
import { audioSynth } from "@/lib/audioSynth";
import EsimReader from "@/components/telecom/EsimReader";
import { toast } from "@/components/ui/use-toast";

const APN = { name: "syncpower.net", roaming: "Enabled", ip: "IPv4/IPv6" };

export default function TelecomEsims({ profile }) {
  const navigate = useNavigate();
  const [services, setServices] = useState([]);
  const [invoices, setInvoices] = useState([]);
  const [waNumber, setWaNumber] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      const r = await rpGet("/services");
      if (r.ok) setServices(r.data?.services || []);
      if (profile) {
        const inv = await base44.entities.Invoice.filter({ profile_id: profile.id }, "-created_date", 20);
        setInvoices(inv);
      }
      setLoading(false);
    })();
  }, [profile]);

  const esims = services.filter((s) => (s.type || "").toLowerCase().includes("esim") || s.iccid);
  const copy = (t, l) => { try { navigator.clipboard?.writeText(t); audioSynth.playTone(850, "sine", 0.08); toast({ title: `${l} copied` }); } catch (e) {} };

  const linkWhatsApp = async () => {
    if (!waNumber.trim() || !profile) return;
    const otp = Math.floor(100000 + Math.random() * 900000).toString();
    await base44.entities.SmsMessage.create({
      profile_id: profile.id, sender: "WhatsApp", sender_type: "company",
      message_text: `WhatsApp verification code for ${waNumber}: ${otp}. Enter it in WhatsApp to link this number.`,
      otp_code: otp, target_number: waNumber, is_read: false,
    });
    audioSynth.playTone(950, "sine", 0.15);
    toast({ title: "WhatsApp OTP sent", description: `Code ${otp} delivered to SMS inbox` });
    setWaNumber("");
  };

  return (
    <div className="space-y-4">
      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <h4 className="font-semibold mb-3 flex items-center gap-2 text-sm"><Smartphone className="w-4 h-4 text-cyan-400" /> Active eSIM cards</h4>
        {loading ? <Loader2 className="w-5 h-5 animate-spin mx-auto" /> : esims.length === 0 ? (
          <p className="text-sm text-slate-500 py-3">No active eSIM. Order a data bundle in WebShop to provision one.</p>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {esims.map((s) => {
              const iccid = s.iccid || s.code || "—";
              const lpa = `LPA:1$smdp.resellportal.com$${iccid}`;
              const used = Number(s.data_used || 0), total = Number(s.data_total || 10), pct = Math.min(100, (used / total) * 100);
              return (
                <div key={s.id || s.code} className="rounded-xl bg-slate-950 border border-slate-800 p-3">
                  <div className="flex items-center justify-between"><span className="font-mono text-sm text-cyan-400">{s.name || s.number || "eSIM"}</span><span className="text-xs text-emerald-400 flex items-center gap-1"><Wifi className="w-3.5 h-3.5" /> Active</span></div>
                  <p className="text-xs text-slate-500 mt-1">ICCID: <span className="font-mono text-slate-300">{iccid}</span></p>
                  <div className="mt-2"><div className="flex justify-between text-xs text-slate-500"><span>Data</span><span>{used.toFixed(1)}/{total.toFixed(1)} GB</span></div><div className="h-1.5 rounded-full bg-slate-800 mt-1 overflow-hidden"><div className="h-full bg-cyan-500" style={{ width: `${pct}%` }} /></div></div>
                  <div className="flex items-center gap-2 mt-2"><span className="text-xs text-slate-500">APN <span className="font-mono text-slate-300">{APN.name}</span></span><button onClick={() => copy(lpa, "LPA")} className="ml-auto min-h-[44px] px-2.5 rounded-lg border border-slate-700 text-xs text-slate-300 hover:bg-slate-800 flex items-center gap-1.5"><QrCode className="w-3.5 h-3.5" /> LPA</button></div>
                </div>
              );
            })}
          </div>
        )}
      </div>

      <EsimReader profile={profile} />

      <div className="rounded-xl bg-emerald-500/5 border border-emerald-500/20 p-4">
        <h4 className="font-semibold mb-2 flex items-center gap-2 text-sm"><MessageCircle className="w-4 h-4 text-emerald-400" /> Link a number to WhatsApp</h4>
        <p className="text-xs text-slate-500 mb-2">Add a client number — the WhatsApp verification OTP is delivered to your in-app SMS inbox.</p>
        <div className="flex flex-col sm:flex-row gap-2">
          <input value={waNumber} onChange={(e) => setWaNumber(e.target.value)} placeholder="Client phone number" className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono focus:border-emerald-500 focus:outline-none" />
          <button onClick={linkWhatsApp} disabled={!waNumber.trim()} className="min-h-[44px] px-4 rounded-lg bg-emerald-500 text-slate-950 text-sm font-bold disabled:opacity-50 flex items-center gap-1.5"><MessageCircle className="w-4 h-4" /> Link to WhatsApp</button>
        </div>
      </div>

      <div className="flex items-center justify-between rounded-xl bg-gradient-to-r from-emerald-500/10 to-cyan-500/10 border border-emerald-500/30 px-4 py-3">
        <div><p className="text-sm font-semibold">Top-up / order data</p><p className="text-xs text-slate-500">Powered by ResellPortal API</p></div>
        <button onClick={() => navigate("/webshop")} className="min-h-[44px] px-4 rounded-xl bg-emerald-500 text-slate-950 text-sm font-bold flex items-center gap-1.5"><Zap className="w-3.5 h-3.5" /> WebShop</button>
      </div>

      <div className="rounded-xl bg-slate-900/40 border border-slate-800 p-4">
        <h4 className="font-semibold mb-3 flex items-center gap-2 text-sm"><FileText className="w-4 h-4 text-cyan-400" /> eSIM order history</h4>
        {invoices.length === 0 ? <p className="text-sm text-slate-500 py-3">No orders yet.</p> : (
          <div className="space-y-2 max-h-60 overflow-y-auto">
            {invoices.map((inv) => (
              <div key={inv.id} className="flex items-center gap-3 p-2.5 rounded-lg bg-slate-950">
                <FileText className="w-4 h-4 text-cyan-400" />
                <div className="flex-1"><p className="text-sm font-mono">{inv.invoice_number}</p><p className="text-xs text-slate-500">{inv.payment_date ? new Date(inv.payment_date).toLocaleDateString() : ""} · {inv.package_tier}</p></div>
                <span className="text-sm font-mono text-cyan-400">€{Number(inv.amount || 0).toFixed(2)}</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}