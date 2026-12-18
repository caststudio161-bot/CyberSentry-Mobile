import React from "react";
import { useNavigate } from "react-router-dom";
import { ChevronLeft } from "lucide-react";

export default function BackButton({ label = "Back", fallback = "/dashboard" }) {
  const navigate = useNavigate();
  const handleBack = () => {
    if (window.history.state && window.history.state.idx > 0) {
      navigate(-1);
    } else {
      navigate(fallback);
    }
  };
  return (
    <button
      type="button"
      onClick={handleBack}
      aria-label={label}
      className="inline-flex items-center gap-1.5 min-h-[44px] px-2.5 rounded-lg text-slate-300 hover:text-white hover:bg-slate-800/60 text-sm focus:outline-none focus-visible:ring-2 focus-visible:ring-cyan-400"
    >
      <ChevronLeft className="w-5 h-5" />
      <span>{label}</span>
    </button>
  );
}