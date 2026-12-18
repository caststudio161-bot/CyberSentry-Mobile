import React, { useState, useRef } from "react";
import { base44 } from "@/api/base44Client";
import { toast } from "@/components/ui/use-toast";
import { UploadCloud, Plus, Loader2, KeyRound, ShieldCheck, Send } from "lucide-react";

const UPDATE_TYPES = [
  { id: "os", label: "Aktualizacja systemu (OS)" },
  { id: "firmware", label: "Firmware" },
  { id: "app", label: "Aplikacja / konfiguracja" },
];

export default function BusinessUpdateCreator({ profile, devices, onCreated }) {
  const [form, setForm] = useState({
    device_id: "", update_type: "os", update_label: "", version: "",
    ota_code: "", activation_code: "", require_charger: true,
  });
  const [file, setFile] = useState(null);
  const [busy, setBusy] = useState(false);
  const [uploading, setUploading] = useState(false);
  const fileInput = useRef(null);

  // Tylko urządzenia firmowe przypisane do tego konta
  const companyDevices = devices.filter(
    (d) => d.is_company_device || (profile?.business_id && d.company_name) || true
  );

  const create = async () => {
    if (!form.version.trim()) return toast({ title: "Wersja jest wymagana", variant: "destructive" });
    if (!form.activation_code.trim())
      return toast({ title: "Kod aktywacyjny jest wymagany", description: "Komunikowany poza aplikacją (spotkanie/SMS).", variant: "destructive" });
    setBusy(true);
    let file_url = "";
    let file_name = "";
    if (file) {
      setUploading(true);
      try {
        const up = await base44.integrations.Core.UploadPublicFile({ file });
        file_url = up.file_url;
        file_name = file.name;
      } catch (e) {
        toast({ title: "Wgrywanie pliku nie powiodło się", variant: "destructive" });
        setUploading(false); setBusy(false); return;
      }
      setUploading(false);
    }
    try {
      await base44.entities.UpdateTask.create({
        business_id: profile.business_id || profile.id || "business",
        target: form.device_id ? "single" : "all",
        device_id: form.device_id || "",
        update_type: form.update_type,
        update_label: form.update_label || "",
        version: form.version,
        ota_code: form.ota_code || "",
        activation_code: form.activation_code,
        file_url,
        file_name,
        status: "pending",
        notify_sent: false,
        require_charger: form.require_charger,
      });
      toast({ title: "Zadanie aktualizacji utworzone", description: "Zatwierdź i wyślij w sekcji poniżej." });
      setForm({ ...form, update_label: "", version: "", ota_code: "", activation_code: "" });
      setFile(null);
      if (fileInput.current) fileInput.current.value = "";
      onCreated?.();
    } catch (e) {
      toast({ title: "Utworzenie nie powiodło się", variant: "destructive" });
    }
    setBusy(false);
  };

  return (
    <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
      <h3 className="font-semibold text-sm mb-3 flex items-center gap-2">
        <Plus className="w-4 h-4 text-cyan-400" /> Utwórz aktualizację (firma)
      </h3>
      <p className="text-xs text-slate-500 mb-4">
        Wgraj pakiet aktualizacji i wybierz urządzenia firmowe do zaktualizowania. Aktualizacja dotyczy urządzeń lub aplikacji firmowych — <span className="text-amber-400">nie aplikacji CyberSentry</span>.
      </p>
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <label className="text-xs text-slate-500">Urządzenie docelowe
          <select value={form.device_id} onChange={(e) => setForm({ ...form, device_id: e.target.value })} className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm text-slate-200">
            <option value="">Wszystkie urządzenia firmy</option>
            {companyDevices.map((d) => (
              <option key={d.id} value={d.id}>{d.device_name || d.model} · {d.device_uid || "—"}</option>
            ))}
          </select>
        </label>
        <label className="text-xs text-slate-500">Typ aktualizacji
          <select value={form.update_type} onChange={(e) => setForm({ ...form, update_type: e.target.value })} className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm text-slate-200">
            {UPDATE_TYPES.map((u) => <option key={u.id} value={u.id}>{u.label}</option>)}
          </select>
        </label>
        <label className="text-xs text-slate-500">Etykieta aktualizacji
          <input value={form.update_label} onChange={(e) => setForm({ ...form, update_label: e.target.value })} placeholder="np. Łatka bezpieczeństwa wrzesień 2026" className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm text-slate-200" />
        </label>
        <label className="text-xs text-slate-500">Wersja
          <input value={form.version} onChange={(e) => setForm({ ...form, version: e.target.value })} placeholder="np. 2.4.1" className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm text-slate-200" />
        </label>
        <label className="text-xs text-slate-500">Kod OTA (opcjonalnie)
          <input value={form.ota_code} onChange={(e) => setForm({ ...form, ota_code: e.target.value })} placeholder="Kod OTA" className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm text-slate-200" />
        </label>
        <label className="text-xs text-slate-500 flex items-center gap-1.5"><KeyRound className="w-3.5 h-3.5 text-cyan-400" /> Kod aktywacyjny (PIN)
          <input value={form.activation_code} onChange={(e) => setForm({ ...form, activation_code: e.target.value.replace(/\D/g, "").slice(0, 8) })} inputMode="numeric" placeholder="np. 482913" className="mt-1 w-full min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm font-mono text-slate-200" />
        </label>
        <label className="text-xs text-slate-500 sm:col-span-2">Plik pakietu aktualizacji (opcjonalnie)
          <div className="mt-1 flex items-center gap-2">
            <button type="button" onClick={() => fileInput.current?.click()} className="min-h-[44px] px-3 rounded-lg border border-slate-700 text-sm text-slate-300 flex items-center gap-1.5"><UploadCloud className="w-4 h-4" /> Wybierz plik</button>
            <span className="text-xs text-slate-400 truncate flex-1">{file ? file.name : "Nie wybrano pliku"}</span>
            <input type="file" ref={fileInput} className="hidden" onChange={(e) => setFile((e.target.files || [])[0] || null)} />
          </div>
        </label>
        <label className="text-xs text-slate-500 flex items-center gap-2 sm:col-span-2 mt-1">
          <input type="checkbox" checked={form.require_charger} onChange={(e) => setForm({ ...form, require_charger: e.target.checked })} className="w-4 h-4 accent-cyan-500" />
          Wymagaj podłączonej ładowarki
        </label>
      </div>
      <p className="text-[11px] text-amber-400/80 mt-2 flex items-center gap-1.5">
        <ShieldCheck className="w-3.5 h-3.5" /> Kod aktywacyjny komunikuj poza aplikacją (spotkanie/SMS). Odbiorca kontaktuje się z administratorem IT.
      </p>
      <button onClick={create} disabled={busy || uploading} className="mt-3 min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-1.5 disabled:opacity-50">
        {uploading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
        {uploading ? "Wgrywanie…" : "Utwórz zadanie aktualizacji"}
      </button>
    </div>
  );
}