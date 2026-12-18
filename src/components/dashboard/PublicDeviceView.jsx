import React from "react";
import { Smartphone, CheckCircle2, AlertTriangle, XCircle } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";

const data = {
  total: 128,
  online: 98,
  alerts: 18,
  offline: 12,
};

export default function PublicDeviceView() {
  return (
    <div className="space-y-6 p-6 bg-slate-950 text-slate-100 min-h-screen">
      <h2 className="text-2xl font-bold">Public device view</h2>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <StatCard title="Urządzenia" value={data.total} sub="Razem" icon={Smartphone} />
        <StatCard title="Online" value={data.online} sub="76% dostępnych" icon={CheckCircle2} color="text-emerald-400" />
        <StatCard title="Ostrzeżenia" value={data.alerts} sub="Wymaga uwagi" icon={AlertTriangle} color="text-amber-400" />
        <StatCard title="Offline" value={data.offline} sub="9% niedostępnych" icon={XCircle} color="text-red-400" />
      </div>
      
      {/* Additional UI elements would go here based on the image */}
      <div className="p-4 border border-slate-800 rounded-lg bg-slate-900/50">
        <p className="text-sm text-slate-400">Dashboard content (trends, devices, events) to be implemented.</p>
      </div>
    </div>
  );
}

function StatCard({ title, value, sub, icon: Icon, color = "text-cyan-400" }) {
  return (
    <Card className="bg-slate-900 border-slate-800">
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className={`h-4 w-4 ${color}`} />
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{value}</div>
        <p className="text-xs text-slate-500">{sub}</p>
      </CardContent>
    </Card>
  );
}
