import React, { useState, useEffect } from "react";
import { useLanguage } from "@/lib/LanguageContext";
import { Users, UserPlus, Shield, Key, Lock, CheckCircle2, Trash2, Smartphone } from "lucide-react";
import toast from "react-hot-toast";

export default function SubAccountsPanel({ profile }) {
  const { t } = useLanguage();
  const [subAccounts, setSubAccounts] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("cybersentry_sub_accounts") || "[]");
    } catch (e) {
      return [
        { id: 1, name: "Family Device 1 (Child)", email: "member1@cybersentry.local", pin: "1234", status: "Protected", device: "Samsung Galaxy A54" },
        { id: 2, name: "Backup Work Laptop", email: "member2@cybersentry.local", pin: "5678", status: "Protected", device: "Windows Workstation" }
      ];
    }
  });

  const [showAddModal, setShowAddModal] = useState(false);
  const [newName, setNewName] = useState("");
  const [newEmail, setNewEmail] = useState("");
  const [newPin, setNewPin] = useState("4321");
  const [newDevice, setNewDevice] = useState("Android Mobile");

  useEffect(() => {
    try {
      localStorage.setItem("cybersentry_sub_accounts", JSON.stringify(subAccounts));
    } catch (e) {}
  }, [subAccounts]);

  const handleCreateSubAccount = (e) => {
    e.preventDefault();
    if (!newName.trim() || !newEmail.trim()) {
      toast.error("Please fill in sub-account name and email.");
      return;
    }
    const newItem = {
      id: Date.now(),
      name: newName,
      email: newEmail,
      pin: newPin,
      status: "Protected",
      device: newDevice
    };
    setSubAccounts([...subAccounts, newItem]);
    setNewName("");
    setNewEmail("");
    setShowAddModal(false);
    toast.success(`Sub-account "${newName}" created successfully under Key Holder membership.`);
  };

  const handleDelete = (id) => {
    setSubAccounts(subAccounts.filter(s => s.id !== id));
    toast.success("Sub-account revoked.");
  };

  return (
    <div className="bg-slate-900/60 border border-slate-800 rounded-2xl p-6 space-y-6 text-white">
      <div className="flex items-center justify-between border-b border-slate-800 pb-4">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-cyan-500/20 border border-cyan-500 flex items-center justify-center text-cyan-400">
            <Users className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-lg">Key Holder & Member Sub-Accounts</h3>
            <p className="text-xs text-slate-400">Master account management with limited device protection dashboards for members</p>
          </div>
        </div>
        <button 
          onClick={() => setShowAddModal(true)}
          className="px-4 py-2 bg-cyan-500 text-slate-950 rounded-xl text-xs font-bold hover:bg-cyan-400 flex items-center gap-1.5 shadow-lg shadow-cyan-500/20"
        >
          <UserPlus className="w-4 h-4" /> Add Member Sub-Account
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div className="bg-slate-950/60 border border-slate-800 rounded-xl p-4 space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-emerald-400 bg-emerald-500/10 px-2.5 py-1 rounded-full border border-emerald-500/30">Key Holder (Master)</span>
            <Shield className="w-4 h-4 text-emerald-400" />
          </div>
          <h4 className="font-bold text-base">{profile?.first_name || "Primary Admin"} {profile?.last_name || ""}</h4>
          <p className="text-xs text-slate-400">{profile?.email || "admin@cybersentry.ai.studio"}</p>
          <div className="text-[11px] text-slate-300 pt-2 border-t border-slate-800 flex justify-between">
            <span>Configuration Rights:</span>
            <span className="text-cyan-400 font-bold">Full Access (All Modules)</span>
          </div>
        </div>

        {subAccounts.map((sub) => (
          <div key={sub.id} className="bg-slate-950/60 border border-slate-800 rounded-xl p-4 space-y-3 relative group">
            <div className="flex items-center justify-between">
              <span className="text-xs font-bold text-blue-400 bg-blue-500/10 px-2.5 py-1 rounded-full border border-blue-500/30">Member Sub-Account</span>
              <button onClick={() => handleDelete(sub.id)} className="text-slate-500 hover:text-red-400">
                <Trash2 className="w-4 h-4" />
              </button>
            </div>
            <div>
              <h4 className="font-bold text-base">{sub.name}</h4>
              <p className="text-xs text-slate-400">{sub.email} • PIN: {sub.pin}</p>
            </div>
            <div className="flex items-center justify-between text-[11px] text-slate-300 pt-2 border-t border-slate-800">
              <span className="flex items-center gap-1.5 text-slate-400">
                <Smartphone className="w-3.5 h-3.5 text-cyan-400" /> {sub.device}
              </span>
              <span className="text-emerald-400 font-bold flex items-center gap-1">
                <CheckCircle2 className="w-3.5 h-3.5" /> {sub.status}
              </span>
            </div>
          </div>
        ))}
      </div>

      {showAddModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 backdrop-blur-sm p-4">
          <div className="bg-[#0b132b] border border-cyan-500/30 rounded-2xl max-w-md w-full p-6 text-white space-y-5 shadow-2xl">
            <h3 className="text-lg font-bold">Create Member Sub-Account</h3>
            <p className="text-xs text-slate-400">Sub-accounts receive login credentials and a restricted device protection dashboard under your membership.</p>
            
            <form onSubmit={handleCreateSubAccount} className="space-y-4">
              <div>
                <label className="text-xs text-slate-300 block mb-1">Member Name / Description</label>
                <input 
                  type="text" 
                  value={newName} 
                  onChange={(e) => setNewName(e.target.value)} 
                  placeholder="e.g. Family Tablet or Child Device" 
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-cyan-500"
                />
              </div>
              <div>
                <label className="text-xs text-slate-300 block mb-1">Sub-Account Email</label>
                <input 
                  type="email" 
                  value={newEmail} 
                  onChange={(e) => setNewEmail(e.target.value)} 
                  placeholder="member@cybersentry.local" 
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-cyan-500"
                />
              </div>
              <div>
                <label className="text-xs text-slate-300 block mb-1">Access PIN</label>
                <input 
                  type="text" 
                  value={newPin} 
                  onChange={(e) => setNewPin(e.target.value)} 
                  placeholder="4-digit PIN" 
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-cyan-500"
                />
              </div>
              <div>
                <label className="text-xs text-slate-300 block mb-1">Assigned Device</label>
                <input 
                  type="text" 
                  value={newDevice} 
                  onChange={(e) => setNewDevice(e.target.value)} 
                  placeholder="Android / PC Workstation" 
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-cyan-500"
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button 
                  type="button" 
                  onClick={() => setShowAddModal(false)}
                  className="px-4 py-2 bg-slate-800 text-slate-300 rounded-xl text-xs font-bold hover:bg-slate-700"
                >
                  Cancel
                </button>
                <button 
                  type="submit"
                  className="px-5 py-2 bg-cyan-500 text-slate-950 rounded-xl text-xs font-bold hover:bg-cyan-400"
                >
                  Create Sub-Account
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
