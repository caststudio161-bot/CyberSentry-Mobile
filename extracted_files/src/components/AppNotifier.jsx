import { useEffect } from "react";
import { base44 } from "@/api/base44Client";
import { showNotification, requestNotifyPermission, notifyPermission } from "@/lib/notify";
import { toast } from "@/components/ui/use-toast";
import { playAppSound } from "@/lib/appSounds";

// Listens for incoming SMS, calls and remote alarm/lock events and surfaces
// OS-level notifications (so the user sees them on the phone screen). Falls
// back to an in-app toast when notification permission is not granted.
export default function AppNotifier() {
  useEffect(() => {
    let unsubs = [];
    let pid = null;
    (async () => {
      await requestNotifyPermission();
      try {
        const me = await base44.auth.me();
        const profiles = await base44.entities.UserProfile.filter({ email: me.email });
        pid = profiles[0]?.id;
      } catch (e) { /* ignore */ }

      const emit = (title, body, sound = "notification") => {
        playAppSound(sound);
        if (notifyPermission() === "granted") showNotification(title, { body });
        else toast({ title, description: body });
      };

      try {
        unsubs.push(base44.entities.SmsMessage.subscribe((ev) => {
          if (ev.type !== "create") return;
          const d = ev.data || {};
          if (d.is_outgoing) return;
          if (pid && d.profile_id && d.profile_id !== pid) return;
          emit("New SMS · " + (d.sender || "Unknown"), (d.message_text || "").slice(0, 140));
        }));
      } catch (e) {}
      try {
        unsubs.push(base44.entities.CallLog.subscribe((ev) => {
          if (ev.type !== "create") return;
          const d = ev.data || {};
          if (pid && d.profile_id && d.profile_id !== pid) return;
          if (d.call_type === "incoming") emit("Incoming call", d.contact_name || d.phone_number || "Unknown number");
          else if (d.call_type === "missed") emit("Missed call", d.contact_name || d.phone_number || "Unknown number");
        }));
      } catch (e) {}
      try {
        unsubs.push(base44.entities.UserProfile.subscribe((ev) => {
          if (ev.type !== "update") return;
          const d = ev.data || {};
          if (pid && d.id && d.id !== pid) return;
          if (d.alarm_active) emit("CyberSentry · Security Alert", "Security alarm triggered on your device.", "alert");
          else if (d.device_locked) emit("CyberSentry · Device Locked", "Your device was remotely locked.");
        }));
      } catch (e) {}
    })();
    return () => unsubs.forEach((u) => { try { u && u(); } catch (e) {} });
  }, []);
  return null;
}