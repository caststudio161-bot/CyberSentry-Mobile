import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { Users, Plus, ShieldCheck, Smartphone, ScanLine, Unlink, KeyRound, Siren, MapPin, Eye } from "lucide-react";
import { base44 } from "@/api/base44Client";
import { useRefresh } from "@/lib/refreshContext";
import { toast } from "@/components/ui/use-toast";
import FamilyMemberCard from "@/components/family/FamilyMemberCard";
import AddChildModal from "@/components/family/AddChildModal";
import PushOverlayModal from "@/components/family/PushOverlayModal";
import { useConsent } from "@/lib/useConsent";

export default function Family() {
  const navigate = useNavigate();
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAdd, setShowAdd] = useState(false);
  const [pushFor, setPushFor] = useState(null);
  const [pairInput, setPairInput] = useState("");
  const [sosAlerts, setSosAlerts] = useState([]);
  const [parentAlertOn, setParentAlertOn] = useState(localStorage.getItem("cs_parent_alert_on") !== "0");
  const [profile, setProfile] = useState(null);
  const { guard, modal } = useConsent(profile);
  const { setRefreshHandler } = useRefresh();

  const isChildDevice = localStorage.getItem("cs_this_device_is_child") === "1";
  const childMemberId = localStorage.getItem("cs_child_member_id");
  const childMember = members.find((m) => m.id === childMemberId) || null;

  const load = async () => {
    try {
      const list = await base44.entities.FamilyMember.list("-created_date", 50);
      setMembers(list);
      const sos = await base44.entities.SosAlert.filter({ status: "active" }, "-triggered_at", 10);
      setSosAlerts(sos);
      try {
        const me = await base44.auth.me();
        const ps = await base44.entities.UserProfile.filter({ email: me.email });
        if (ps.length) setProfile(ps[0]);
      } catch (_) {}
    } catch (e) { console.error(e); }
    setLoading(false);
  };

  useEffect(() => { load(); }, []);
  useEffect(() => { setRefreshHandler(load); return () => setRefreshHandler(null); }, [setRefreshHandler]);

  const handleAdd = async (data) => {
    const created = await base44.entities.FamilyMember.create(data);
    setMembers((p) => [created, ...p]);
    setShowAdd(false);
    toast({ title: "Dodano członka rodziny", description: `${data.name} jest teraz chroniony.` });
  };

  const handleToggleLock = (m) => guard(!m.is_locked ? "Zablokuj urządzenie dziecka" : "Odblokuj urządzenie dziecka", `Dziecko: ${m.name}`, async (via) => {
    const updated = await base44.entities.FamilyMember.update(m.id, { is_locked: !m.is_locked });
    setMembers((p) => p.map((x) => (x.id === m.id ? updated : x)));
    toast({ title: !m.is_locked ? "Urządzenie zablokowane" : "Urządzenie odblokowane", description: `${m.name} · ${via}` });
  });

  const handleSync = async (m) => {
    const used = Math.min(m.daily_limit_min + 30, Math.floor(m.screen_time_today_min + Math.random() * 30));
    const updated = await base44.entities.FamilyMember.update(m.id, { screen_time_today_min: used });
    setMembers((p) => p.map((x) => (x.id === m.id ? updated : x)));
  };

  const handlePush = async (member, message, type) => {
    await base44.entities.PushOverlay.create({ member_id: member.id, message, type, status: "sent" });
    setPushFor(null);
    toast({ title: "Komunikat wysłany", description: `${member.name}: ${message}` });
  };

  const handleDelete = async (m) => {
    await base44.entities.FamilyMember.delete(m.id);
    setMembers((p) => p.filter((x) => x.id !== m.id));
    if (m.id === childMemberId) {
      localStorage.removeItem("cs_this_device_is_child");
      localStorage.removeItem("cs_child_member_id");
      sessionStorage.removeItem("cs_parental_unlocked");
    }
  };

  const handleToggleAutoScan = async (m) => {
    const updated = await base44.entities.FamilyMember.update(m.id, { auto_scan: !m.auto_scan });
    setMembers((p) => p.map((x) => (x.id === m.id ? updated : x)));
    toast({ title: `Auto-skan ${!m.auto_scan ? "włączony" : "wyłączony"} dla ${m.name}` });
  };

  const handleSetParentalPin = async (m) => {
    const pin = window.prompt(m.parental_pin ? "Zmień PIN rodzicielski (4 cyfry):" : "Ustaw PIN rodzicielski (4 cyfry) — zablokuje aplikację na telefonie dziecka:");
    if (pin == null) return;
    const clean = pin.replace(/\D/g, "").slice(0, 4);
    if (clean.length !== 4) { toast({ title: "PIN musi mieć 4 cyfry", variant: "destructive" }); return; }
    const updated = await base44.entities.FamilyMember.update(m.id, { parental_pin: clean });
    setMembers((p) => p.map((x) => (x.id === m.id ? updated : x)));
    toast({ title: "PIN rodzicielski ustawiony", description: `${m.name} — aplikacja zablokowana na telefonie dziecka.` });
  };

  const handleAckSos = async (s) => {
    try { await base44.entities.SosAlert.update(s.id, { status: "ack" }); toast({ title: "SOS potwierdzone" }); load(); } catch (_) {}
  };
  const handleLockChild = (s) => {
    if (!s.member_id) return;
    guard("Zablokuj urządzenie dziecka", "Zdalna blokada telefonu dziecka (SOS)", async (via) => {
      try { await base44.entities.FamilyMember.update(s.member_id, { is_locked: true }); toast({ title: "Urządzenie dziecka zablokowane zdalnie", description: `via ${via}` }); } catch (_) {}
    });
  };
  const toggleParentAlert = () => {
    const next = !parentAlertOn;
    localStorage.setItem("cs_parent_alert_on", next ? "1" : "0");
    setParentAlertOn(next);
    toast({ title: `Alerty rodzicielskie ${next ? "włączone" : "wyłączone"}` });
  };

  const handlePair = async () => {
    const m = members.find((x) => !x.paired && x.pairing_pin && x.pairing_pin === pairInput.trim());
    if (!m) { toast({ title: "Nieprawidłowy PIN parowania", variant: "destructive" }); return; }
    await base44.entities.FamilyMember.update(m.id, { paired: true });
    localStorage.setItem("cs_this_device_is_child", "1");
    localStorage.setItem("cs_child_member_id", m.id);
    sessionStorage.setItem("cs_parental_unlocked", "1"); // pair action is a parental gesture
    setPairInput("");
    toast({ title: "Urządzenie sparowane", description: `Nadzór nad ${m.name} aktywny na tym telefonie.` });
    load();
  };

  const handleUnpair = () => {
    localStorage.removeItem("cs_this_device_is_child");
    localStorage.removeItem("cs_child_member_id");
    sessionStorage.removeItem("cs_parental_unlocked");
    toast({ title: "To urządzenie odpięte od nadzoru dziecka" });
    load();
  };

  if (loading) {
    return <div className="flex items-center justify-center h-full min-h-[60vh]"><div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" /></div>;
  }

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2"><Users className="w-6 h-6 text-cyan-400" />Family Safe</h1>
          <p className="text-slate-400 text-sm">Centralny panel nadzoru rodzicielskiego — 2 urządzenia, czas ekranu, reguły, blokada zdalna.</p>
        </div>
        <div className="flex items-center gap-2">
          <button onClick={() => navigate("/parent")} className="flex items-center gap-2 px-4 py-2.5 rounded-xl border border-cyan-500/30 text-cyan-400 hover:bg-cyan-500/10 text-sm font-bold">
            <Eye className="w-4 h-4" /> Pulpit rodzica
          </button>
          <button onClick={() => setShowAdd(true)} className="flex items-center gap-2 px-4 py-2.5 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 text-sm font-bold">
            <Plus className="w-4 h-4" /> Dodaj dziecko
          </button>
        </div>
      </div>

      {/* Two-device pairing — same account on the child's phone */}
      {isChildDevice && childMember ? (
        <div className="rounded-2xl bg-emerald-500/5 border border-emerald-500/20 p-5">
          <h3 className="font-semibold flex items-center gap-2 text-sm"><Smartphone className="w-5 h-5 text-emerald-400" /> To urządzenie = telefon dziecka</h3>
          <p className="text-xs max-lg:text-sm text-slate-400 mt-1">Nadzór aktywny dla: <b className="text-emerald-400">{childMember.name}</b>. Auto-skan antywirus: <b className={childMember.auto_scan ? "text-emerald-400" : "text-slate-400"}>{childMember.auto_scan ? "włączony" : "wyłączony"}</b>.</p>
          <div className="flex flex-wrap gap-2 mt-3">
            <button onClick={() => navigate("/antivirus")} className="min-h-[44px] px-4 rounded-xl bg-cyan-500 text-slate-950 text-sm font-bold flex items-center gap-1.5"><ScanLine className="w-4 h-4" /> Skanuj telefon teraz</button>
            <button onClick={handleUnpair} className="min-h-[44px] px-4 rounded-xl border border-slate-700 text-slate-300 text-sm font-bold flex items-center gap-1.5"><Unlink className="w-4 h-4" /> Odepnij to urządzenie</button>
          </div>
        </div>
      ) : (
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-5">
          <h3 className="font-semibold flex items-center gap-2 text-sm"><KeyRound className="w-5 h-5 text-cyan-400" /> Sparuj to urządzenie jako telefon dziecka</h3>
          <p className="text-xs max-lg:text-sm text-slate-400 mt-1 mb-3">Zaloguj się tym samym kontem na telefonie dziecka i wpisz PIN parowania widoczny na karcie dziecka, aby włączyć nadzór na 2. urządzeniu.</p>
          <div className="flex flex-col sm:flex-row gap-2">
            <input value={pairInput} onChange={(e) => setPairInput(e.target.value.replace(/\D/g, "").slice(0, 4))} inputMode="numeric" placeholder="PIN parowania" className="flex-1 min-h-[44px] bg-slate-950 border border-slate-700 rounded-lg px-3 text-sm font-mono tracking-widest text-slate-200 focus:border-cyan-500 focus:outline-none" />
            <button onClick={handlePair} disabled={pairInput.length !== 4} className="min-h-[44px] px-4 rounded-lg bg-cyan-500 text-slate-950 text-sm font-bold disabled:opacity-50">Paruj urządzenie</button>
          </div>
        </div>
      )}

      {/* Parent alert toggle */}
      <div className="flex items-center justify-between rounded-2xl bg-slate-900/40 border border-slate-800 p-4">
        <div className="flex items-center gap-2"><Siren className="w-5 h-5 text-red-400" /><div><p className="text-sm font-semibold">Alerty rodzicielskie (SOS)</p><p className="text-xs text-slate-500">Powiadom e-mailem, gdy dziecko uruchomi SOS.</p></div></div>
        <button onClick={toggleParentAlert} aria-label="Toggle parent alerts" className={`w-12 h-6 rounded-full p-0.5 transition ${parentAlertOn ? "bg-cyan-500" : "bg-slate-700"}`}><div className={`w-5 h-5 rounded-full bg-white transition-transform ${parentAlertOn ? "translate-x-6" : ""}`} /></button>
      </div>

      {/* Active SOS alerts — child in danger */}
      {sosAlerts.length > 0 && (
        <div className="space-y-3">
          {sosAlerts.map((s) => (
            <div key={s.id} className="rounded-2xl bg-red-500/10 border border-red-500/40 p-4">
              <div className="flex items-center gap-2 mb-2"><Siren className="w-5 h-5 text-red-400" /><h3 className="font-bold text-red-400">SOS — dziecko w zagrożeniu</h3><span className="text-xs text-slate-400 ml-auto">{new Date(s.triggered_at).toLocaleString()}</span></div>
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                {s.photo_url ? <img src={s.photo_url} alt="SOS" className="rounded-lg border border-red-500/30 w-full max-h-40 object-cover" /> : <div className="rounded-lg bg-slate-950 border border-slate-800 p-3 text-xs text-slate-500 flex items-center">Brak zdjęcia (kamera niedostępna)</div>}
                <div className="rounded-lg bg-slate-950 border border-slate-800 p-3 text-xs">
                  <p className="text-slate-400 flex items-center gap-1 mb-1"><MapPin className="w-3.5 h-3.5" /> Lokalizacja</p>
                  {s.lat || s.lng ? <a href={`https://www.openstreetmap.org/?mlat=${s.lat}&mlon=${s.lng}#map=17/${s.lat}/${s.lng}`} target="_blank" rel="noreferrer" className="text-cyan-400 font-mono break-all">{s.lat.toFixed(5)}, {s.lng.toFixed(5)}</a> : <span className="text-slate-500">niedostępna</span>}
                </div>
                <div className="rounded-lg bg-slate-950 border border-slate-800 p-3 text-xs">
                  <p className="text-slate-400 mb-1">Audio</p>
                  {s.audio_url ? <audio controls src={s.audio_url} className="w-full h-8" /> : <span className="text-slate-500">brak</span>}
                </div>
              </div>
              <div className="flex flex-wrap gap-2 mt-3">
                <button onClick={() => handleLockChild(s)} disabled={!s.member_id} className="min-h-[44px] px-4 rounded-xl bg-red-500 text-white text-sm font-bold disabled:opacity-50">Zablokuj urządzenie dziecka</button>
                <button onClick={() => handleAckSos(s)} className="min-h-[44px] px-4 rounded-xl border border-slate-700 text-slate-200 text-sm font-bold">Potwierdź</button>
              </div>
            </div>
          ))}
        </div>
      )}

      {members.length === 0 ? (
        <div className="rounded-2xl bg-slate-900/40 border border-slate-800 p-10 text-center">
          <ShieldCheck className="w-12 h-12 text-slate-600 mx-auto mb-3" />
          <p className="text-slate-400">Brak członków rodziny. Dodaj pierwsze dziecko, aby rozpocząć nadzór.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {members.map((m) => (
            <FamilyMemberCard key={m.id} member={m} onToggleLock={handleToggleLock} onSync={handleSync} onPush={setPushFor} onDelete={handleDelete} onToggleAutoScan={handleToggleAutoScan} onSetParentalPin={handleSetParentalPin} />
          ))}
        </div>
      )}

      <AddChildModal open={showAdd} onClose={() => setShowAdd(false)} onAdd={handleAdd} />
      <PushOverlayModal open={!!pushFor} member={pushFor} onClose={() => setPushFor(null)} onSend={handlePush} />
      {modal}
    </div>
  );
}