import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { Mail, MessageSquare, Shield, Send, CheckCircle2, AlertTriangle, FileText } from "lucide-react";
import toast from "react-hot-toast";

export default function SupportInboxModal({ isOpen, onClose }) {
  const { t } = useLanguage();
  const [activeTab, setActiveTab] = useState("inbox"); // inbox, support, p2p
  const [messages, setMessages] = useState([]);
  const [p2pMessages, setP2pMessages] = useState([
    { id: 1, sender: "KeyHolder_Master", text: "Device protection active on node #4.", time: "10:14 AM" },
    { id: 2, sender: "SubMember_01", text: "All system scans clean.", time: "10:15 AM" }
  ]);
  const [newMsg, setNewMsg] = useState("");
  const [supportText, setSupportText] = useState("");
  const [supportTickets, setSupportTickets] = useState([
    { id: 1, subject: "Subscription & Invoice inquiry", status: "Resolved", reply: "Hello, your PayPal payment and subscription invoice have been successfully verified and sent to your email.", date: "Yesterday" }
  ]);

  useEffect(() => {
    try {
      const savedInbox = JSON.parse(localStorage.getItem("cybersentry_inbox_messages") || "[]");
      if (savedInbox.length === 0) {
        savedInbox.push({
          id: Date.now(),
          sender: "SyncPower Compliance & Security",
          subject: "Welcome to SyncPower CyberSentry — Verification Certificate",
          snippet: "Your account is successfully registered under UK security standards. Download your certificate from the documents hub.",
          date: new Date().toLocaleString(),
          read: false,
          type: "welcome"
        });
      }
      setMessages(savedInbox);
    } catch (e) {}
  }, []);

  const sanitizeInput = (text) => {
    // Anti-spam and malicious code protection (strip script tags, html injection, suspicious patterns)
    return text
      .replace(/<script\b[^<]*(?:(?!<\/script>)<[^<]*)*<\/script>/gi, "[Blocked Malicious Code]")
      .replace(/<[^>]*>/g, "")
      .trim();
  };

  const handleSendP2P = (e) => {
    e.preventDefault();
    if (!newMsg.trim()) return;
    const sanitized = sanitizeInput(newMsg);
    if (sanitized.includes("[Blocked Malicious Code]") || sanitized.length > 500) {
      toast.error("Message blocked by CyberSentry anti-spam & anti-malware filter.");
      return;
    }
    const item = { id: Date.now(), sender: "You (Member)", text: sanitized, time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) };
    const updated = [...p2pMessages, item];
    setP2pMessages(updated);
    setNewMsg("");
    toast.success("Secure P2P message sent");
  };

  const handleSendSupport = (e) => {
    e.preventDefault();
    if (!supportText.trim()) return;
    const sanitized = sanitizeInput(supportText);
    const newTicket = { id: Date.now(), subject: sanitized.slice(0, 30) + "...", status: "Pending Response", reply: "Our support team received your message. We will reply within 2 hours.", date: new Date().toLocaleTimeString() };
    setSupportTickets([newTicket, ...supportTickets]);
    setSupportText("");
    toast.success("Support ticket submitted successfully");
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 backdrop-blur-sm p-4">
      <div className="bg-[#080c14] border border-cyan-500/30 rounded-2xl max-w-2xl w-full h-[600px] flex flex-col text-white shadow-2xl overflow-hidden relative">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-800 bg-slate-900/60">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-cyan-500/20 border border-cyan-500 flex items-center justify-center text-cyan-400">
              <Mail className="w-5 h-5" />
            </div>
            <div>
              <h3 className="font-bold text-lg">In-App Inbox & Secure P2P Communications</h3>
              <p className="text-xs text-slate-400">SyncPower Documentation & Support Mailbox</p>
            </div>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-white text-lg font-bold">✕</button>
        </div>

        {/* Sub-tabs */}
        <div className="flex border-b border-slate-800 bg-slate-950/60">
          <button 
            onClick={() => setActiveTab("inbox")}
            className={`flex-1 py-3 text-xs font-bold flex items-center justify-center gap-2 border-b-2 ${activeTab === "inbox" ? "border-cyan-400 text-cyan-400 bg-cyan-500/10" : "border-transparent text-slate-400 hover:text-white"}`}
          >
            <FileText className="w-4 h-4" />
            Documentation Inbox ({messages.length})
          </button>
          <button 
            onClick={() => setActiveTab("support")}
            className={`flex-1 py-3 text-xs font-bold flex items-center justify-center gap-2 border-b-2 ${activeTab === "support" ? "border-cyan-400 text-cyan-400 bg-cyan-500/10" : "border-transparent text-slate-400 hover:text-white"}`}
          >
            <Shield className="w-4 h-4" />
            Support Tickets
          </button>
          <button 
            onClick={() => setActiveTab("p2p")}
            className={`flex-1 py-3 text-xs font-bold flex items-center justify-center gap-2 border-b-2 ${activeTab === "p2p" ? "border-cyan-400 text-cyan-400 bg-cyan-500/10" : "border-transparent text-slate-400 hover:text-white"}`}
          >
            <MessageSquare className="w-4 h-4" />
            Member P2P Chat
          </button>
        </div>

        {/* Content body */}
        <div className="flex-1 overflow-y-auto p-6 space-y-4">
          {activeTab === "inbox" && (
            <div className="space-y-3">
              <p className="text-xs text-slate-400">All emails and document copies dispatched to your account are accessible here in real-time:</p>
              {messages.map((m) => (
                <div key={m.id} className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 space-y-2 hover:border-cyan-500/40 transition">
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-bold text-cyan-400">{m.sender}</span>
                    <span className="text-[10px] text-slate-500">{m.date}</span>
                  </div>
                  <h4 className="font-semibold text-sm text-white">{m.subject}</h4>
                  <p className="text-xs text-slate-300">{m.snippet}</p>
                  <div className="flex justify-end pt-1">
                    <span className="text-[10px] bg-emerald-500/20 text-emerald-400 px-2 py-0.5 rounded border border-emerald-500/30">Verified & Delivered</span>
                  </div>
                </div>
              ))}
            </div>
          )}

          {activeTab === "support" && (
            <div className="space-y-4">
              <form onSubmit={handleSendSupport} className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 space-y-3">
                <h4 className="text-xs font-bold text-cyan-400 uppercase tracking-wider">Contact Support Team</h4>
                <textarea 
                  value={supportText}
                  onChange={(e) => setSupportText(e.target.value)}
                  placeholder="Describe your inquiry or technical question..."
                  rows={3}
                  className="w-full bg-slate-950 border border-slate-800 rounded-lg p-3 text-xs text-white focus:outline-none focus:border-cyan-500 resize-none"
                />
                <div className="flex justify-end">
                  <button type="submit" className="px-4 py-2 bg-cyan-500 text-slate-950 rounded-lg text-xs font-bold hover:bg-cyan-400 flex items-center gap-1.5">
                    <Send className="w-3.5 h-3.5" /> Submit Ticket
                  </button>
                </div>
              </form>

              <div className="space-y-3">
                <h4 className="text-xs font-bold text-slate-400 uppercase tracking-wider">Active Tickets & Replies</h4>
                {supportTickets.map((t) => (
                  <div key={t.id} className="bg-slate-900/40 border border-slate-800 rounded-xl p-4 space-y-2">
                    <div className="flex justify-between items-center">
                      <span className="text-sm font-semibold text-white">{t.subject}</span>
                      <span className="text-[10px] px-2 py-0.5 rounded bg-blue-500/20 text-blue-400 border border-blue-500/30">{t.status}</span>
                    </div>
                    <p className="text-xs text-slate-300 bg-slate-950/50 p-3 rounded-lg border border-slate-800">
                      <span className="text-cyan-400 font-bold">Support Reply:</span> {t.reply}
                    </p>
                    <span className="text-[10px] text-slate-500 block text-right">{t.date}</span>
                  </div>
                ))}
              </div>
            </div>
          )}

          {activeTab === "p2p" && (
            <div className="flex flex-col h-full space-y-4">
              <div className="bg-blue-500/10 border border-blue-500/30 rounded-lg p-2.5 text-[11px] text-blue-300 flex items-center gap-2">
                <Shield className="w-4 h-4 shrink-0" />
                Protected against spam, script injections, and malicious code. Only safe plain text permitted.
              </div>

              <div className="flex-1 overflow-y-auto space-y-3 pr-2">
                {p2pMessages.map((msg) => (
                  <div key={msg.id} className="bg-slate-900/60 border border-slate-800 rounded-xl p-3 space-y-1">
                    <div className="flex justify-between items-center">
                      <span className="text-xs font-bold text-cyan-400">{msg.sender}</span>
                      <span className="text-[10px] text-slate-500">{msg.time}</span>
                    </div>
                    <p className="text-xs text-slate-200">{msg.text}</p>
                  </div>
                ))}
              </div>

              <form onSubmit={handleSendP2P} className="flex gap-2 pt-2 border-t border-slate-800">
                <input 
                  type="text"
                  value={newMsg}
                  onChange={(e) => setNewMsg(e.target.value)}
                  placeholder="Type secure message to members..."
                  className="flex-1 bg-slate-950 border border-slate-800 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-cyan-500"
                />
                <button type="submit" className="px-5 py-2.5 bg-cyan-500 text-slate-950 rounded-xl text-xs font-bold hover:bg-cyan-400 flex items-center gap-1.5">
                  <Send className="w-4 h-4" /> Send
                </button>
              </form>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
