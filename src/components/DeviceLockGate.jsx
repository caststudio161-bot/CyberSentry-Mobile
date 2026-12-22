import { useEffect, useState } from 'react';
import { Navigate, Outlet } from 'react-router-dom';
import { base44 } from '@/api/base44Client';

// Enforces the device-lock gate for protected routes rendered outside AppLayout.
// Mirrors the AppLayout rule: a profile with device_locked and a security_pin
// must unlock via /lock before reaching the nested routes. Fails closed: the
// nested route is rendered only after the profile has been checked.
export default function DeviceLockGate() {
  const [status, setStatus] = useState('checking'); // checking | allowed | locked | error

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const me = await base44.auth.me();
        const profiles = await base44.entities.UserProfile.filter({ email: me.email });
        const p = profiles && profiles[0];
        if (cancelled) return;
        setStatus(p && p.device_locked && p.security_pin ? 'locked' : 'allowed');
      } catch (_) {
        if (!cancelled) setStatus('error');
      }
    })();
    return () => { cancelled = true; };
  }, []);

  if (status === 'checking') {
    return (
      <div className="fixed inset-0 flex items-center justify-center bg-[#080c14]">
        <div className="w-8 h-8 border-4 border-slate-700 border-t-cyan-400 rounded-full animate-spin" />
      </div>
    );
  }
  if (status === 'locked') return <Navigate to="/lock" replace />;
  if (status === 'error') return <Navigate to="/dashboard" replace />;
  return <Outlet />;
}
