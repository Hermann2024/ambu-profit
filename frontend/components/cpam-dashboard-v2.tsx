"use client";

import { useEffect, useState } from "react";
import { motion, AnimatePresence } from "framer-motion";
import { Button, Card, Input, Badge, Stat } from "@/components/ui";
import { DataTable } from "@/components/ui/data-table";
import { useToast, ToastContainer } from "@/lib/toast";
import { Icons } from "@/lib/icons";
import { useWebSocket } from "@/lib/websocket";

type DashboardData = {
  predictions: {
    predictedMargin: number;
    trend: string;
    confidenceScore: number;
    recommendation: string;
  } | null;
  benchmark: {
    performanceRank: string;
    marginRate: number;
    utilizationRate: number;
  } | null;
  auditLogs: Array<Record<string, unknown>>;
  notifications: Array<Record<string, unknown>>;
};

export function CpamDashboardV2() {
  const [tenantId, setTenantId] = useState("tenant-demo");
  const [userId, setUserId] = useState("admin-01");
  const [password, setPassword] = useState("");
  const [token, setToken] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [darkMode, setDarkMode] = useState(true);
  const toast = useToast();

  const [data, setData] = useState<DashboardData>({
    predictions: null,
    benchmark: null,
    auditLogs: [],
    notifications: [],
  });

  const cpamApiUrl = process.env.NEXT_PUBLIC_CPAM_API_URL ?? "http://localhost:8080/api/cpam";
  const liveData = useWebSocket(`${cpamApiUrl}/live`);

  useEffect(() => {
    const storedToken = window.localStorage.getItem("cpamToken");
    if (storedToken) {
      setToken(storedToken);
    }
  }, []);

  const login = async () => {
    if (!userId.trim() || !tenantId.trim() || !password.trim()) {
      toast.error("Please fill all fields");
      return;
    }

    setLoading(true);
    try {
      const response = await fetch(`${cpamApiUrl}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: `userId=${encodeURIComponent(userId)}&tenantId=${encodeURIComponent(tenantId)}&password=${encodeURIComponent(password)}`,
      });

      if (!response.ok) {
        toast.error("Login failed. Check credentials.");
        setLoading(false);
        return;
      }

      const result = await response.json();
      setToken(result.token);
      localStorage.setItem("cpamToken", result.token);
      toast.success("Logged in successfully.");
    } catch {
      toast.error("Connection error. Is the backend running?");
    }
    setLoading(false);
  };

  useEffect(() => {
    if (!token) {
      return;
    }

    const fetchDashboardData = async () => {
      try {
        const headers = { Authorization: `Bearer ${token}` };

        const [predictionsRes, benchmarkRes, auditRes, notificationsRes] = await Promise.all([
          fetch(`${cpamApiUrl}/advanced/predictions/${tenantId}/latest`, { headers }),
          fetch(`${cpamApiUrl}/advanced/benchmarks/${tenantId}/compare`, { headers }),
          fetch(`${cpamApiUrl}/advanced/audit-logs/${tenantId}`, { headers }),
          fetch(`${cpamApiUrl}/advanced/notifications/pending`, { headers }),
        ]);

        const predictions = predictionsRes.ok ? await predictionsRes.json() : null;
        const benchmark = benchmarkRes.ok ? await benchmarkRes.json() : null;
        const auditLogs = auditRes.ok ? await auditRes.json() : [];
        const notifications = notificationsRes.ok ? await notificationsRes.json() : [];

        setData({ predictions, benchmark, auditLogs, notifications });
      } catch {
        toast.warning("Failed to fetch some data");
      }
    };

    fetchDashboardData();
    const interval = setInterval(fetchDashboardData, 30000);
    return () => clearInterval(interval);
  }, [cpamApiUrl, token, tenantId, toast]);

  if (!token) {
    return (
      <>
        <ToastContainer />
        <div className={`min-h-screen flex items-center justify-center transition-colors ${darkMode ? "bg-gradient-to-br from-slate-950 via-purple-950 to-slate-950" : "bg-gradient-to-br from-slate-50 via-purple-50 to-slate-50"}`}>
          <motion.div
            initial={{ opacity: 0, scale: 0.9 }}
            animate={{ opacity: 1, scale: 1 }}
            transition={{ duration: 0.5 }}
            className="w-full max-w-md px-6"
          >
            <Card>
              <motion.div
                initial={{ scale: 0 }}
                animate={{ scale: 1 }}
                transition={{ delay: 0.1, type: "spring" }}
                className="text-center mb-8"
              >
                <p className="text-6xl mb-2">+</p>
                <h1 className="text-3xl font-bold bg-gradient-to-r from-purple-400 to-pink-400 bg-clip-text text-transparent">
                  ProfitAmbu
                </h1>
                <p className="text-slate-400 text-sm mt-2">Dashboard Pro v2.0</p>
              </motion.div>

              <motion.div
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                transition={{ delay: 0.2 }}
                className="space-y-4"
              >
                <Input label="User ID" placeholder="admin-01" value={userId} onChange={(e) => setUserId(e.target.value)} icon={Icons.settings} />
                <Input label="Tenant ID" placeholder="tenant-demo" value={tenantId} onChange={(e) => setTenantId(e.target.value)} icon={Icons.filter} />
                <Input label="Password" type="password" placeholder="CPAM password" value={password} onChange={(e) => setPassword(e.target.value)} icon={Icons.lock} />

                <div className="flex gap-3 pt-4">
                  <Button variant="primary" loading={loading} onClick={login} className="flex-1">
                    {Icons.check} Login
                  </Button>
                  <Button variant="outline" onClick={() => setDarkMode(!darkMode)} className="flex-1">
                    {darkMode ? Icons.sun : Icons.moon}
                  </Button>
                </div>
              </motion.div>
            </Card>
          </motion.div>
        </div>
      </>
    );
  }

  return (
    <>
      <ToastContainer />
      <div className={`min-h-screen transition-colors ${darkMode ? "bg-gradient-to-br from-slate-950 via-purple-950 to-slate-950" : "bg-gradient-to-br from-slate-50 via-purple-50 to-slate-50"}`}>
        <motion.header initial={{ opacity: 0, y: -20 }} animate={{ opacity: 1, y: 0 }} className="sticky top-0 z-50 backdrop-blur-xl border-b border-slate-800 bg-slate-950/50">
          <div className="max-w-7xl mx-auto px-6 py-4 flex justify-between items-center">
            <div>
              <h1 className="text-2xl font-bold bg-gradient-to-r from-purple-400 to-pink-400 bg-clip-text text-transparent">
                {Icons.chart} Dashboard Pro
              </h1>
              <p className="text-xs text-slate-500">{userId} @ {tenantId}</p>
            </div>
            <div className="flex gap-4 items-center">
              {liveData.connected && <motion.div animate={{ scale: [1, 1.2, 1] }} transition={{ duration: 2, repeat: Infinity }} className="w-2 h-2 bg-green-500 rounded-full" />}
              <Button variant="outline" onClick={() => setDarkMode(!darkMode)} size="sm">{darkMode ? Icons.sun : Icons.moon}</Button>
              <Button variant="danger" onClick={() => { setToken(null); window.localStorage.removeItem("cpamToken"); toast.success("Logged out"); }} size="sm">{Icons.logout}</Button>
            </div>
          </div>
        </motion.header>

        <div className="max-w-7xl mx-auto px-6 py-8 space-y-8">
          <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} transition={{ staggerChildren: 0.1 }} className="grid grid-cols-1 md:grid-cols-4 gap-6">
            <Stat label="Profit Live" value={`${liveData.data?.profit || 2340} EUR`} icon={Icons.dollar} trend="up" trendValue="+8.4%" />
            <Stat label="Courses Actives" value={liveData.data?.trips || 12} icon={Icons.chart} trend="up" trendValue="vs 10 hier" />
            <Stat label="Taux Marge" value={`${liveData.data?.margin || 23.4}%`} icon={Icons.trend_up} trend="up" trendValue="vs 20%" />
            <Stat label="Impayes" value="3" icon={Icons.warning} trend="down" trendValue="7.200 EUR" />
          </motion.div>

          <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} transition={{ delay: 0.3 }} className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <Card className="lg:col-span-2">
              <div className="flex items-center justify-between mb-4">
                <h2 className="text-xl font-bold text-white">{Icons.ai} Predictions IA</h2>
                <Badge variant="info">Next 30j</Badge>
              </div>

              {data.predictions ? (
                <div className="space-y-4">
                  <div className="grid grid-cols-3 gap-4">
                    <div className="p-4 rounded-lg bg-slate-800/30 border border-slate-700/50">
                      <p className="text-xs text-slate-400 mb-1">Marge prevue</p>
                      <p className="text-2xl font-bold text-green-400">{data.predictions.predictedMargin} EUR</p>
                    </div>
                    <div className="p-4 rounded-lg bg-slate-800/30 border border-slate-700/50">
                      <p className="text-xs text-slate-400 mb-1">Tendance</p>
                      <p className="text-2xl font-bold text-purple-400">{data.predictions.trend} {Icons.trend_up}</p>
                    </div>
                    <div className="p-4 rounded-lg bg-slate-800/30 border border-slate-700/50">
                      <p className="text-xs text-slate-400 mb-1">Confiance</p>
                      <p className="text-2xl font-bold text-blue-400">{(data.predictions.confidenceScore * 100).toFixed(0)}%</p>
                    </div>
                  </div>
                  <p className="text-sm italic text-slate-400 p-3 rounded-lg bg-slate-800/30 border border-slate-700/50">&quot;{data.predictions.recommendation}&quot;</p>
                </div>
              ) : (
                <p className="text-slate-500 text-center py-8">{Icons.pending} Chargement...</p>
              )}
            </Card>

            <Card>
              <h2 className="text-lg font-bold text-white mb-4">{Icons.benchmark} Benchmark</h2>
              {data.benchmark ? (
                <div className="space-y-3">
                  <div className="p-3 rounded-lg bg-slate-800/30 border border-slate-700/50">
                    <p className="text-xs text-slate-400">Ranking</p>
                    <Badge variant="success">{data.benchmark.performanceRank}</Badge>
                  </div>
                  <div className="p-3 rounded-lg bg-slate-800/30 border border-slate-700/50">
                    <p className="text-xs text-slate-400">Marge</p>
                    <p className="text-lg font-bold text-green-400">{data.benchmark.marginRate}%</p>
                  </div>
                  <div className="p-3 rounded-lg bg-slate-800/30 border border-slate-700/50">
                    <p className="text-xs text-slate-400">Utilisation</p>
                    <p className="text-lg font-bold text-blue-400">{data.benchmark.utilizationRate}%</p>
                  </div>
                </div>
              ) : (
                <p className="text-slate-500 text-center py-8">{Icons.pending}</p>
              )}
            </Card>
          </motion.div>

          <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} transition={{ delay: 0.4 }} className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <Card>
              <h2 className="text-lg font-bold text-white mb-4">{Icons.edit} Audit Trail</h2>
              <DataTable columns={[{ key: "action", label: "Action" }, { key: "userId", label: "User" }, { key: "entityType", label: "Entity" }]} data={data.auditLogs.slice(0, 5)} />
            </Card>

            <Card>
              <h2 className="text-lg font-bold text-white mb-4">{Icons.alert} Notifications</h2>
              <div className="space-y-2 max-h-72 overflow-y-auto">
                <AnimatePresence>
                  {data.notifications.slice(0, 5).map((notif: any, idx: number) => (
                    <motion.div key={notif.id} initial={{ opacity: 0, x: -10 }} animate={{ opacity: 1, x: 0 }} transition={{ delay: idx * 0.05 }} className="p-3 rounded-lg bg-slate-800/30 border-l-4 border-purple-500">
                      <p className="text-xs font-bold text-purple-300">{notif.type}</p>
                      <p className="text-sm text-slate-300">{notif.subject}</p>
                    </motion.div>
                  ))}
                </AnimatePresence>
              </div>
            </Card>
          </motion.div>
        </div>

        <footer className="text-center py-8 text-xs text-slate-500 border-t border-slate-800">
          ProfitAmbu {Icons.check} v2.0 | GDPR Compliant | Real-time Analytics
        </footer>
      </div>
    </>
  );
}
