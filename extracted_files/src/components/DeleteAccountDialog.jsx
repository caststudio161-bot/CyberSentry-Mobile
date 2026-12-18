import React, { useState } from "react";
import { AlertTriangle, Loader2, X } from "lucide-react";
import { base44 } from "@/api/base44Client";

export default function DeleteAccountDialog({ open, onClose }) {
  const [confirmText, setConfirmText] = useState("");
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState("");
  if (!open) return null;

  const canDelete = confirmText === "DELETE";

  const handleDelete = async () => {
    if (!canDelete || deleting) return;
    setDeleting(true);
    setError("");
    try {
      const me = await base44.auth.me();
      const profiles = await base44.entities.UserProfile.filter({ email: me.email });
      const pid = profiles[0]?.id;
      const failed = [];
      const tryDel = async (entity, query, label) => {
        try {
          await base44.entities[entity].deleteMany(query);
        } catch (e) {
          failed.push(`${label}: ${e.message || e}`);
        }
      };
      if (pid) {
        await tryDel("PhoneNumber", { profile_id: pid }, "Phone numbers");
        await tryDel("SmsMessage", { profile_id: pid }, "Messages");
        await tryDel("CallLog", { profile_id: pid }, "Call logs");
        await tryDel("Device", { profile_id: pid }, "Devices");
        await tryDel("ScanLog", { profile_id: pid }, "Scan logs");
        await tryDel("Certificate", { profile_id: pid }, "Certificates");
        await tryDel("Subscription", { profile_id: pid }, "Subscriptions");
        await tryDel("SupportTicket", { profile_id: pid }, "Tickets");
        await tryDel("AlarmEvent", { profile_id: pid }, "Alarm events");
      }
      await tryDel("Invoice", { customer_email: me.email }, "Invoices");
      await tryDel("UserProfile", { email: me.email }, "Profile");

      if (failed.length) {
        setError("Some data could not be removed: " + failed.join("; "));
        setDeleting(false);
        return;
      }
      // Permanently remove the login account itself (server-side, service role).
      const delRes = await base44.functions.invoke("deleteMyAccount", {});
      if (!delRes?.data?.deleted) {
        setError(delRes?.data?.error || "Nie udało się usunąć konta logowania.");
        setDeleting(false);
        return;
      }
      await base44.auth.logout();
      window.location.href = "/login";
    } catch (e) {
      setError(e.message || "Account deletion failed. Please try again.");
      setDeleting(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-[80] bg-black/80 flex items-center justify-center p-4"
      style={{ paddingTop: "env(safe-area-inset-top)", paddingBottom: "env(safe-area-inset-bottom)" }}
      role="dialog"
      aria-modal="true"
      aria-labelledby="del-title"
    >
      <div className="bg-[#0a0f1c] border border-red-500/40 rounded-2xl p-6 max-w-md w-full max-h-[90vh] overflow-y-auto">
        <div className="flex items-start gap-3 mb-4">
          <div className="w-11 h-11 rounded-xl bg-red-500/15 border border-red-500/30 flex items-center justify-center shrink-0">
            <AlertTriangle className="w-6 h-6 text-red-400" />
          </div>
          <div className="flex-1">
            <h2 id="del-title" className="text-lg font-bold text-white">Delete account</h2>
            <p className="text-sm text-slate-400 mt-0.5">This permanently removes your login account and all data. It cannot be undone.</p>
          </div>
          <button
            onClick={onClose}
            aria-label="Close"
            disabled={deleting}
            className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400"
          >
            <X className="w-5 h-5" />
          </button>
        </div>
        <ul className="text-sm text-slate-300 space-y-1.5 mb-4 list-disc pl-5">
          <li>Your login account will be permanently removed — you will not be able to sign in with this email again.</li>
          <li>Your profile and personal data will be permanently removed.</li>
          <li>All phone numbers and eSIM profiles will be deleted.</li>
          <li>SMS messages and call logs will be erased.</li>
          <li>Certificates, invoices and subscriptions will be removed.</li>
          <li>You will be signed out and returned to the login screen.</li>
        </ul>
        <label className="text-sm text-slate-300 block mb-1.5">
          Type <span className="font-mono font-bold text-red-400">DELETE</span> to confirm
        </label>
        <input
          value={confirmText}
          onChange={(e) => setConfirmText(e.target.value)}
          disabled={deleting}
          className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2.5 text-sm font-mono focus:border-red-500 focus:outline-none focus-visible:ring-2 focus-visible:ring-red-400"
          placeholder="DELETE"
        />
        {error && <p className="text-red-400 text-sm mt-3">{error}</p>}
        <div className="flex gap-3 mt-5">
          <button
            onClick={onClose}
            disabled={deleting}
            className="flex-1 min-h-[44px] py-2.5 rounded-lg border border-slate-700 text-slate-300 text-sm hover:bg-slate-800 focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400"
          >
            Cancel
          </button>
          <button
            onClick={handleDelete}
            disabled={!canDelete || deleting}
            className="flex-1 min-h-[44px] py-2.5 rounded-lg bg-red-600 text-white text-sm font-bold hover:bg-red-500 disabled:opacity-40 flex items-center justify-center gap-2"
          >
            {deleting ? (
              <>
                <Loader2 className="w-4 h-4 animate-spin" /> Deleting…
              </>
            ) : (
              "Delete account"
            )}
          </button>
        </div>
      </div>
    </div>
  );
}