import React from "react";
import { Activity, ShieldAlert, Cpu, Network } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";

export default function DeviceMethods() {
  const methods = [
    { title: "Active Scan", icon: Activity, desc: "Run a deep system analysis" },
    { title: "Network Audit", icon: Network, desc: "Scan for vulnerabilities in your network" },
    { title: "System Health", icon: Cpu, desc: "Monitor hardware performance" },
    { title: "Threat Check", icon: ShieldAlert, desc: "Identify potential threats" },
  ];

  return (
    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mt-6">
      {methods.map((m) => (
        <Card key={m.title} className="bg-slate-900 border-slate-800 hover:border-cyan-500 cursor-pointer">
          <CardHeader className="flex flex-row items-center gap-3 space-y-0 pb-2">
            <m.icon className="h-5 w-5 text-cyan-400" />
            <CardTitle className="text-sm font-semibold">{m.title}</CardTitle>
          </CardHeader>
          <CardContent>
            <p className="text-xs text-slate-500">{m.desc}</p>
          </CardContent>
        </Card>
      ))}
    </div>
  );
}
