import React, { useState } from "react";
import { base44 } from "@/api/base44Client";
import { toast } from "@/components/ui/use-toast";
import { FileText, Phone, Loader2, CheckCircle, Clock, AlertTriangle } from "lucide-react";

export default function VirtualNumberManager({ profile }) {
  const [loading, setLoading] = useState(false);
  const [reserved, setReserved] = useState(null);
  const [status, setStatus] = useState("inactive"); // active, inactive, suspended

  const reserveNumber = async () => {
    if (!profile) return;
    
    // Validate billing info
    const hasBillingInfo = profile.country && profile.phone;
    if (!hasBillingInfo) {
      toast({ 
        title: "Incomplete Profile", 
        description: "Please complete your billing info (country/phone) in your profile before reserving a number.",
        variant: "destructive" 
      });
      return;
    }

    setLoading(true);
    try {
      // 1. Reserve
      const res = await base44.functions.invoke("reserveVirtualNumber", { profileId: profile.id });
      // 2. Register Globally/Regulatory
      const reg = await base44.functions.invoke("registerNumberRegulatory", { number: res.number });
      
      if (res.success && reg.success) {
        setReserved({ ...res, regId: reg.registrationId });
        setStatus("active");
        toast({ title: "Number Reserved & Registered", description: `Assigned: ${res.number} (Reg: ${reg.registrationId})` });
      }
    } catch (e) {
      toast({ title: "Reservation/Registration Failed", variant: "destructive" });
    }
    setLoading(false);
  };

  const getStatusDisplay = () => {
    switch(status) {
      case "active": return <span className="flex items-center gap-1 text-emerald-400"><CheckCircle className="w-3 h-3"/> Active (Verified)</span>;
      case "suspended": return <span className="flex items-center gap-1 text-red-400"><AlertTriangle className="w-3 h-3"/> Suspended</span>;
      default: return <span className="flex items-center gap-1 text-slate-400"><Clock className="w-3 h-3"/> Inactive</span>;
    }
  };

  // Encode a value for safe insertion into an HTML text context.
  const escapeHtml = (value) =>
    String(value ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");

  const generateContractPdf = () => {
    if (!reserved) return;
    const safeContractId = escapeHtml(reserved.contractId);
    const safeRegId = escapeHtml(reserved.regId);
    const safeNumber = escapeHtml(reserved.number);
    const safeClient = `${escapeHtml(profile?.first_name)} ${escapeHtml(profile?.last_name)}`;
    const pdfWindow = window.open("", "_blank");
    if (!pdfWindow) return;
    pdfWindow.document.write(`
      <html>
        <head>
          <title>Contract ${safeContractId}</title>
          <style>
            body { font-family: serif; padding: 50px; color: #333; }
            .header { border-bottom: 2px solid #c00; padding-bottom: 20px; margin-bottom: 30px; }
            .seal { color: #c00; border: 2px solid #c00; padding: 10px; display: inline-block; transform: rotate(-10deg); }
          </style>
        </head>
        <body>
          <div class="header">
            <h1 style="color: #c00; margin:0;">SyncPower Mobile Contract</h1>
            <p>SyncPower Dev&IT Solutions | CyberSentry Security Network</p>
          </div>
          <p><strong>Contract ID:</strong> ${safeContractId}</p>
          <p><strong>Regulatory Reg ID:</strong> ${safeRegId}</p>
          <p><strong>Client:</strong> ${safeClient}</p>
          <p><strong>Virtual Number:</strong> ${safeNumber}</p>
          <p><strong>Date:</strong> ${new Date().toLocaleDateString()}</p>
          <hr/>
          <p>This number is registered in International/National Telecom Databases and complies with all relevant regulations.</p>
          <div style="margin-top: 100px; display: flex; justify-content: space-between;">
            <div style="text-align:center;">________________<br>Operator (S. Kolawa)<br><div class="seal">SyncPower Mobile Seal</div></div>
            <div style="text-align:center;">________________<br>User Signature</div>
          </div>
        </body>
      </html>
    `);
    pdfWindow.document.close();
    pdfWindow.print();
  };

  return (
    <div className="p-4 bg-slate-900/50 border border-slate-700 rounded-lg space-y-3">
      <div className="flex justify-between items-center">
        <h3 className="font-bold text-sm">SyncPower Virtual Telecom</h3>
        {getStatusDisplay()}
      </div>
      
      {!reserved ? (
        <button onClick={reserveNumber} disabled={loading} className="w-full px-4 py-2 bg-cyan-600 rounded text-sm font-bold flex items-center justify-center gap-2 hover:bg-cyan-500">
          {loading ? <Loader2 className="animate-spin w-4 h-4" /> : <Phone className="w-4 h-4" />} Reserve Number
        </button>
      ) : (
        <div className="space-y-3">
          <div className="p-2 bg-slate-950 rounded border border-slate-800 font-mono text-center text-emerald-400 text-lg">
            {reserved.number}
          </div>
          <div className="grid grid-cols-2 gap-2">
            <button onClick={generateContractPdf} className="px-3 py-2 bg-slate-800 rounded text-xs flex items-center justify-center gap-2 hover:bg-slate-700">
              <FileText className="w-3 h-3" /> Contract PDF
            </button>
            <button onClick={() => setStatus("suspended")} className="px-3 py-2 bg-red-900/20 text-red-400 rounded text-xs flex items-center justify-center gap-2 hover:bg-red-900/40">
              <AlertTriangle className="w-3 h-3" /> Suspend
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
