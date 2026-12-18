import React from "react";
import { Select, SelectTrigger, SelectValue, SelectContent, SelectItem } from "@/components/ui/select";

export default function CountrySelect({ value, onChange, options, placeholder = "-- Select --" }) {
  return (
    <Select value={value || undefined} onValueChange={(v) => onChange(v)}>
      <SelectTrigger className="w-full h-11 bg-slate-900 border-slate-700 text-sm rounded-lg focus:ring-cyan-500">
        <SelectValue placeholder={placeholder} />
      </SelectTrigger>
      <SelectContent className="bg-slate-900 border-slate-700 text-slate-200 max-h-[60vh]">
        <SelectItem value="__none__" disabled>
          {placeholder}
        </SelectItem>
        {options.map((c) => (
          <SelectItem key={c} value={c}>
            {c}
          </SelectItem>
        ))}
      </SelectContent>
    </Select>
  );
}