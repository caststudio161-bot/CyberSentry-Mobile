import { useState, useCallback } from "react";
import React from "react";
import ConsentModal from "@/components/homenet/ConsentModal";

// Reusable biometric/PIN consent gate. Wrap any sensitive action with guard().
//   const { guard, modal } = useConsent(profile);
//   guard("Tytuł", "Podtytuł", async (via) => { ...sensitive action... });
// Render {modal} once anywhere in the component. `via` is "pin" | "biometric".
// Uses React.createElement (no JSX) so it can live in a .js module.
export function useConsent(profile) {
  const [state, setState] = useState(null);

  const guard = useCallback((title, subtitle, fn) => {
    setState({ title, subtitle, fn });
  }, []);

  const handleConfirm = async (via) => {
    const fn = state?.fn;
    setState(null);
    if (fn) {
      try { await fn(via); } catch (e) { /* swallow; callers handle their own toasts */ }
    }
  };

  const modal = React.createElement(ConsentModal, {
    open: !!state,
    profile,
    title: state?.title || "",
    subtitle: state?.subtitle || "",
    onConfirm: handleConfirm,
    onClose: () => setState(null),
  });

  return { guard, modal };
}