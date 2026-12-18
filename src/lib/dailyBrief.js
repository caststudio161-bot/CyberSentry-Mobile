import { base44 } from "@/api/base44Client";

// Zbiera dzisiejszą aktywność użytkownika ze wszystkich istotnych encji
// i zwraca tekstowy kontekst dla NetSentry AI.
export async function gatherBriefData() {
  const me = await base44.auth.me();
  const profiles = await base44.entities.UserProfile.filter({ email: me.email });
  const p = profiles[0] || {};
  const start = new Date(); start.setHours(0, 0, 0, 0);
  const startISO = start.toISOString();

  const [scans, unlocks, audits, diag, sos, devices] = await Promise.all([
    base44.entities.ScanLog.filter({ profile_id: p.id }, "-scan_date", 50).catch(() => []),
    base44.entities.UnlockLog.filter({ profile_id: p.id }, "-unlocked_at", 20).catch(() => []),
    base44.entities.AuditReport.filter({ profile_id: p.id }, "-generated_at", 10).catch(() => []),
    base44.entities.NetworkDiagnostic.filter({ profile_id: p.id }, "-created_date", 5).catch(() => []),
    base44.entities.SosAlert.filter({ profile_id: p.id }, "-triggered_at", 10).catch(() => []),
    base44.entities.Device.filter({ profile_id: p.id }, "-created_date", 20).catch(() => []),
  ]);

  const today = (arr, field) => arr.filter((x) => (x[field] || x.created_date || "") >= startISO);

  const todayScans = today(scans, "scan_date");
  const todayUnlocks = today(unlocks, "unlocked_at");
  const todayAudits = today(audits, "generated_at");
  const todaySos = today(sos, "triggered_at");
  const todayDiag = today(diag, "created_date");

  const lines = [];
  lines.push(`# Dzisiejszy brief — ${new Date().toLocaleDateString("en-GB")}`);
  lines.push(`Konto: ${p.email || ""} | Pakiet: ${p.package_tier || "free"} | Rola: ${p.account_role || "home_user"}`);
  lines.push(`Urządzenia zarejestrowane: ${devices.length} (chronione: ${devices.filter((d) => d.is_protected).length})`);
  lines.push(`\n## Skany (${todayScans.length} dziś)`);
  todayScans.forEach((s) => lines.push(`- ${s.scan_type} · ${s.status} · ${s.threats_found || 0} zagrożeń · ${s.scan_date?.slice(11, 16) || ""}`));
  if (!todayScans.length) lines.push("- Brak skanów dziś.");
  lines.push(`\n## Odblokowania (${todayUnlocks.length} dziś)`);
  todayUnlocks.forEach((u) => lines.push(`- ${u.method} · ${u.unlocked_at?.slice(11, 16) || ""} ${u.protected_lock_active ? "· blokada chroniona" : ""}`));
  if (!todayUnlocks.length) lines.push("- Brak odblokowań dziś.");
  lines.push(`\n## Audyty (${todayAudits.length} dziś)`);
  todayAudits.forEach((a) => lines.push(`- ${a.report_number} · ${a.status} · ${a.device_count || 0} urządzeń · ${a.threats_found || 0} zagrożeń`));
  if (!todayAudits.length) lines.push("- Brak audytów dziś.");
  lines.push(`\n## Diagnostyka sieci (${todayDiag.length} dziś)`);
  todayDiag.forEach((d) => lines.push(`- online: ${d.online} · RTT ${d.rtt_ms || 0}ms · ${d.downlink_mbps || 0}Mbps · VPN ${d.vpn_on ? "tak" : "nie"}`));
  lines.push(`\n## SOS (${todaySos.length} dziś)`);
  todaySos.forEach((s) => lines.push(`- ${s.status} · ${s.triggered_at?.slice(11, 16) || ""}`));
  if (!todaySos.length) lines.push("- Brak alertów SOS dziś.");
  lines.push(`\n## Ochrona`);
  lines.push(`- VPN: ${p.vpn_connected ? "połączony" : "rozłączony"} · Antywirus skanów łącznie: ${scans.length}`);
  return lines.join("\n");
}

// Buduje prompt i zwraca odpowiedź NetSentry AI — codzienny brief z rekomendacjami.
export async function generateDailyBrief() {
  const context = await gatherBriefData();
  const res = await base44.integrations.Core.InvokeLLM({
    prompt:
      `Jesteś NetSentry AI w aplikacji SyncPower CyberSentry. Na podstawie dzisiejszej statystyki urządzenia przygotuj KRÓTKI brief dla użytkownika po polsku.\n\nDane:\n${context}\n\n` +
      `Struktura odpowiedzi (zwięzła, max 12 linii):\n` +
      `1. CO ZROBIONO DZIŚ — podsumowanie aktywności (skany, odblokowania, audyty).\n` +
      `2. CO NALEŻY ZROBIĆ — konkretne kolejne kroki (np. uruchom pełny skan, sprawdź urządzenie, wygeneruj audyt).\n` +
      `3. CO POPRAWIĆ — słabe punkty ochrony (np. VPN wyłączony, brak skanów, słaby PIN).\n` +
      `4. NA CO ZWRÓCIĆ UWAGĘ — ryzyka i anomalie (nieznane odblokowania, SOS, nowe urządzenia).\n` +
      `Nie modyfikuj ustawień — tylko doradzaj. Bądź konkretny i praktyczny.`,
  });
  return typeof res === "string" ? res : res?.response || JSON.stringify(res);
}