import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { base44 } from "@/api/base44Client";
import { Mail, Send, Loader2, Bug, HelpCircle, Lightbulb, ShieldAlert, CreditCard } from "lucide-react";

export default function Contact() {
  const { t } = useLanguage();
  const [profile, setProfile] = useState(null);
  const [subject, setSubject] = useState("");
  const [message, setMessage] = useState("");
  const [category, setCategory] = useState("question");
  const [sending, setSending] = useState(false);
  const [sent, setSent] = useState(false);

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      if (profiles.length > 0) setProfile(profiles[0]);
    } catch (e) {}
  };

  const categories = [
    { id: "bug", label: "Bug Report", icon: Bug },
    { id: "question", label: "Question", icon: HelpCircle },
    { id: "feature_request", label: "Feature Request", icon: Lightbulb },
    { id: "security_incident", label: "Security Incident", icon: ShieldAlert },
    { id: "billing", label: "Billing", icon: CreditCard },
  ];

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSending(true);
    try {
      await base44.entities.SupportTicket.create({
        profile_id: profile?.id || "unknown",
        subject,
        message,
        category,
        status: "open",
        priority: category === "security_incident" ? "critical" : "medium",
        created_date: new Date().toISOString(),
      });
      setSent(true);
      setSubject("");
      setMessage("");
    } catch (e) {}
    setSending(false);
  };

  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold">{t("contact")}</h1>
        <p className="text-slate-400 text-sm">Get help, report issues, or request features</p>
      </div>

      {sent ? (
        <div className="rounded-2xl bg-emerald-500/10 border border-emerald-500/30 p-8 text-center">
          <div className="inline-flex w-16 h-16 rounded-full bg-emerald-500/20 items-center justify-center mb-4">
            <Send className="w-8 h-8 text-emerald-400" />
          </div>
          <h2 className="font-bold text-lg text-emerald-400">Message sent!</h2>
          <p className="text-sm text-slate-400 mt-1">Our team will get back to you shortly.</p>
          <button onClick={() => setSent(false)} className="mt-4 px-6 py-2 rounded-lg border border-slate-700 text-sm hover:bg-slate-800">
            Send another
          </button>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 space-y-4">
          {/* Category */}
          <div>
            <label className="text-xs text-slate-400 mb-2 block">Category</label>
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
              {categories.map((c) => {
                const Icon = c.icon;
                return (
                  <button
                    key={c.id}
                    type="button"
                    onClick={() => setCategory(c.id)}
                    className={`flex items-center gap-2 p-3 rounded-lg border text-sm transition-all ${
                      category === c.id ? "bg-cyan-500/10 border-cyan-500/30 text-cyan-400" : "bg-slate-800/30 border-slate-800 text-slate-400"
                    }`}
                  >
                    <Icon className="w-4 h-4" />
                    <span className="truncate">{c.label}</span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Subject */}
          <div>
            <label className="text-xs text-slate-400 mb-1.5 flex items-center gap-1.5"><Mail className="w-3.5 h-3.5" />{t("subject")}</label>
            <input
              value={subject}
              onChange={(e) => setSubject(e.target.value)}
              required
              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none"
            />
          </div>

          {/* Message */}
          <div>
            <label className="text-xs text-slate-400 mb-1.5">{t("message")}</label>
            <textarea
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              required
              rows={5}
              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm focus:border-cyan-500 focus:outline-none resize-none"
            />
          </div>

          <button
            type="submit"
            disabled={sending}
            className="w-full py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium hover:opacity-90 disabled:opacity-50 flex items-center justify-center gap-2"
          >
            {sending ? <Loader2 className="w-5 h-5 animate-spin" /> : <><Send className="w-5 h-5" /> {t("send")}</>}
          </button>
        </form>
      )}

      {/* Company info */}
      <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-6 text-center">
        <h3 className="font-semibold mb-2">SyncPower Dev&IT Solutions</h3>
        <p className="text-sm text-slate-400">10 Danybanc, SA154NS, United Kingdom</p>
        <p className="text-xs text-slate-500 mt-1">Registered Service 001/26/17UK-WLS</p>
      </div>
    </div>
  );
}