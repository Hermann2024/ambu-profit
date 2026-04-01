"use client";

import { useEffect, useState } from "react";
import { motion } from "framer-motion";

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

export function CpamDashboard() {
  const [tenantId, setTenantId] = useState("tenant-demo");
  const [userId, setUserId] = useState("admin-01");
  const [token, setToken] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [darkMode, setDarkMode] = useState(true);
  const [data, setData] = useState<DashboardData>({
    predictions: null,
    benchmark: null,
    auditLogs: [],
    notifications: []
  });

  const login = async () => {
    setLoading(true);
    try {
      const response = await fetch("http://localhost:8089/api/cpam/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: `userId=${userId}&tenantId=${tenantId}`
      });
      const result = await response.json();
      setToken(result.token);
      localStorage.setItem("cpamToken", result.token);
    } catch (error) {
      console.error("Login failed:", error);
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
          fetch(`http://localhost:8089/api/cpam/advanced/predictions/${tenantId}/latest`, { headers }),
          fetch(`http://localhost:8089/api/cpam/advanced/benchmarks/${tenantId}/compare`, { headers }),
          fetch(`http://localhost:8089/api/cpam/advanced/audit-logs/${tenantId}`, { headers }),
          fetch(`http://localhost:8089/api/cpam/advanced/notifications/pending`, { headers })
        ]);

        const predictions = predictionsRes.ok ? await predictionsRes.json() : null;
        const benchmark = benchmarkRes.ok ? await benchmarkRes.json() : null;
        const auditLogs = auditRes.ok ? await auditRes.json() : [];
        const notifications = notificationsRes.ok ? await notificationsRes.json() : [];

        setData({ predictions, benchmark, auditLogs, notifications });
      } catch (error) {
        console.error("Failed to fetch dashboard data:", error);
      }
    };

    fetchDashboardData();
    const interval = setInterval(fetchDashboardData, 30000);
    return () => clearInterval(interval);
  }, [token, tenantId]);

  if (!token) {
    return (
      <div className={`min-h-screen flex items-center justify-center ${darkMode ? 'bg-slate-950' : 'bg-slate-50'} transition-colors duration-500`}>
        <style jsx>{`
          @import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap');
          
          * {
            font-family: 'Inter', sans-serif;
          }

          .glow-card {
            background: ${darkMode ? 'rgba(15, 23, 42, 0.8)' : 'rgba(255, 255, 255, 0.9)'};
            backdrop-filter: blur(20px);
            border: 1px solid ${darkMode ? 'rgba(148, 163, 184, 0.1)' : 'rgba(148, 163, 184, 0.2)'};
            box-shadow: 0 8px 32px ${darkMode ? 'rgba(0, 0, 0, 0.3)' : 'rgba(0, 0, 0, 0.1)'};
            border-radius: 16px;
          }

          .gradient-text {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
          }

          .input-glow {
            background: ${darkMode ? 'rgba(30, 41, 59, 0.5)' : 'rgba(255, 255, 255, 0.5)'};
            border: 1px solid ${darkMode ? 'rgba(148, 163, 184, 0.2)' : 'rgba(148, 163, 184, 0.3)'};
            color: ${darkMode ? '#e2e8f0' : '#1e293b'};
            backdrop-filter: blur(10px);
            transition: all 0.3s ease;
          }

          .input-glow:focus {
            border-color: #667eea;
            box-shadow: 0 0 20px rgba(102, 126, 234, 0.3);
            background: ${darkMode ? 'rgba(30, 41, 59, 0.8)' : 'rgba(255, 255, 255, 0.8)'};
          }

          .btn-glow {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
            transition: all 0.3s ease;
          }

          .btn-glow:hover {
            transform: translateY(-2px);
            box-shadow: 0 12px 32px rgba(102, 126, 234, 0.6);
          }

          .btn-glow:active {
            transform: translateY(0);
          }
        `}</style>

        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6 }}
          className="w-full max-w-md px-6"
        >
          <div className="glow-card p-8 space-y-6">
            {/* Logo/Title */}
            <motion.div
              initial={{ scale: 0.95 }}
              animate={{ scale: 1 }}
              transition={{ delay: 0.1 }}
              className="text-center space-y-2"
            >
              <div className="text-5xl font-bold gradient-text">🏥</div>
              <h1 className="text-3xl font-bold text-white">ProfitAmbu</h1>
              <p className={`text-sm ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>
                CPAM Dashboard Pro 2026
              </p>
            </motion.div>

            {/* Inputs */}
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              transition={{ delay: 0.2 }}
              className="space-y-4"
            >
              <div>
                <label className={`block text-xs font-semibold mb-2 ${darkMode ? 'text-slate-300' : 'text-slate-700'}`}>
                  User ID
                </label>
                <input
                  type="text"
                  placeholder="admin-01"
                  value={userId}
                  onChange={(e) => setUserId(e.target.value)}
                  className="input-glow w-full px-4 py-3 rounded-lg focus:outline-none"
                />
              </div>

              <div>
                <label className={`block text-xs font-semibold mb-2 ${darkMode ? 'text-slate-300' : 'text-slate-700'}`}>
                  Tenant ID
                </label>
                <input
                  type="text"
                  placeholder="tenant-demo"
                  value={tenantId}
                  onChange={(e) => setTenantId(e.target.value)}
                  className="input-glow w-full px-4 py-3 rounded-lg focus:outline-none"
                />
              </div>
            </motion.div>

            {/* Login Button */}
            <motion.button
              whileHover={{ scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
              onClick={login}
              disabled={loading}
              className="btn-glow w-full py-3 rounded-lg text-white font-semibold disabled:opacity-50"
            >
              {loading ? "Connexion..." : "Se Connecter"}
            </motion.button>

            {/* Dark Mode Toggle */}
            <motion.button
              onClick={() => setDarkMode(!darkMode)}
              className="w-full py-2 text-sm rounded-lg border border-slate-500 hover:border-slate-400 transition"
            >
              {darkMode ? "☀️ Light Mode" : "🌙 Dark Mode"}
            </motion.button>
          </div>
        </motion.div>
      </div>
    );
  }

  return (
    <div className={`min-h-screen transition-colors duration-500 ${darkMode ? 'bg-gradient-to-br from-slate-950 via-purple-950 to-slate-950' : 'bg-gradient-to-br from-slate-50 via-purple-50 to-slate-50'}`}>
      <style jsx>{`
        @keyframes glow {
          0%, 100% { box-shadow: 0 0 20px rgba(102, 126, 234, 0.3); }
          50% { box-shadow: 0 0 40px rgba(102, 126, 234, 0.6); }
        }

        @keyframes float {
          0%, 100% { transform: translateY(0px); }
          50% { transform: translateY(-10px); }
        }

        .stat-card {
          background: ${darkMode ? 'rgba(15, 23, 42, 0.6)' : 'rgba(255, 255, 255, 0.7)'};
          backdrop-filter: blur(20px);
          border: 1px solid ${darkMode ? 'rgba(148, 163, 184, 0.1)' : 'rgba(148, 163, 184, 0.2)'};
          border-radius: 16px;
          animation: float 3s ease-in-out infinite;
        }

        .stat-value {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
          background-clip: text;
          font-weight: 700;
          font-size: 2rem;
        }

        .trend-up {
          color: #22c55e;
        }

        .trend-down {
          color: #ef4444;
        }

        .benchmark-rank {
          background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(240, 147, 251, 0.2));
          border-radius: 12px;
          padding: 1rem;
        }
      `}</style>

      {/* Header */}
      <motion.header
        initial={{ opacity: 0, y: -20 }}
        animate={{ opacity: 1, y: 0 }}
        className={`sticky top-0 z-50 backdrop-blur-xl border-b ${darkMode ? 'border-slate-800 bg-slate-950/50' : 'border-slate-200 bg-white/30'}`}
      >
        <div className="max-w-7xl mx-auto px-6 py-4 flex justify-between items-center">
          <div>
            <h1 className="text-2xl font-bold gradient-text">📊 Dashboard Pro</h1>
            <p className={`text-xs ${darkMode ? 'text-slate-500' : 'text-slate-600'}`}>
              {userId} @ {tenantId}
            </p>
          </div>
          <div className="flex gap-4 items-center">
            <motion.button
              whileHover={{ scale: 1.05 }}
              onClick={() => setDarkMode(!darkMode)}
              className={`px-4 py-2 rounded-lg transition ${darkMode ? 'bg-slate-800 text-yellow-400' : 'bg-slate-200 text-blue-600'}`}
            >
              {darkMode ? "☀️" : "🌙"}
            </motion.button>
            <motion.button
              whileHover={{ scale: 1.05 }}
              onClick={() => {
                setToken(null);
                localStorage.removeItem("cpamToken");
              }}
              className="px-4 py-2 rounded-lg bg-red-500/20 text-red-400 hover:bg-red-500/30 transition"
            >
              Déconnexion
            </motion.button>
          </div>
        </div>
      </motion.header>

      {/* Main Content */}
      <div className="max-w-7xl mx-auto px-6 py-8 space-y-8">
        {/* KPI Cards */}
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ staggerChildren: 0.1, delayChildren: 0.2 }}
          className="grid grid-cols-1 md:grid-cols-4 gap-6"
        >
          {/* Profit Live */}
          <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }} className="stat-card p-6 space-y-2">
            <p className={`text-xs font-semibold ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>💰 PROFIT LIVE</p>
            <div className="stat-value">2.340€</div>
            <div className="flex items-center gap-2 text-green-400 text-sm font-semibold">
              <span className="trend-up">↑ +8.4%</span>
            </div>
          </motion.div>

          {/* Active Trips */}
          <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }} className="stat-card p-6 space-y-2" style={{ animationDelay: '0.1s' }}>
            <p className={`text-xs font-semibold ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>🚗 COURSES ACTIVES</p>
            <div className="stat-value">12</div>
            <div className="text-blue-400 text-sm font-semibold">Moyenne: 15/jour</div>
          </motion.div>

          {/* Margin Rate */}
          <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }} className="stat-card p-6 space-y-2" style={{ animationDelay: '0.2s' }}>
            <p className={`text-xs font-semibold ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>📈 TAUX MARGE</p>
            <div className="stat-value">23.4%</div>
            <div className="text-purple-400 text-sm font-semibold">vs 20% (moyenne)</div>
          </motion.div>

          {/* Unpaid Invoices */}
          <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }} className="stat-card p-6 space-y-2" style={{ animationDelay: '0.3s' }}>
            <p className={`text-xs font-semibold ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>📋 IMPAYÉS</p>
            <div className="stat-value">3</div>
            <div className="text-yellow-400 text-sm font-semibold">7.200€ total</div>
          </motion.div>
        </motion.div>

        {/* Main Grid */}
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 0.4 }}
          className="grid grid-cols-1 lg:grid-cols-3 gap-6"
        >
          {/* Predictions Card */}
          <motion.div
            whileHover={{ y: -5 }}
            className="stat-card p-6 space-y-4 lg:col-span-2"
          >
            <div className="flex items-center justify-between">
              <h2 className="text-xl font-bold text-white">🔮 Prédictions IA</h2>
              <span className="text-xs bg-purple-500/20 text-purple-300 px-3 py-1 rounded-full">Next 30j</span>
            </div>
            {data.predictions ? (
              <div className="space-y-4">
                <div className="benchmark-rank">
                  <p className={`text-xs font-semibold mb-1 ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>Marge Prévue</p>
                  <div className="stat-value text-3xl">{data.predictions.predictedMargin}€</div>
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <div className="benchmark-rank">
                    <p className={`text-xs font-semibold mb-1 ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>Tendance</p>
                    <p className="text-lg font-bold text-green-400">{data.predictions.trend} 📈</p>
                  </div>
                  <div className="benchmark-rank">
                    <p className={`text-xs font-semibold mb-1 ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>Confiance</p>
                    <p className="text-lg font-bold text-blue-400">{(data.predictions.confidenceScore * 100).toFixed(0)}%</p>
                  </div>
                </div>
                <p className="text-sm italic text-slate-400 p-3 rounded-lg bg-slate-800/30">
                  {data.predictions.recommendation}
                </p>
              </div>
            ) : (
              <div className="h-32 flex items-center justify-center text-slate-500">
                <motion.div animate={{ rotate: 360 }} transition={{ duration: 2, repeat: Infinity }}>
                  ⏳
                </motion.div>
              </div>
            )}
          </motion.div>

          {/* Benchmark Card */}
          <motion.div
            whileHover={{ y: -5 }}
            className="stat-card p-6 space-y-4"
          >
            <h2 className="text-lg font-bold text-white">🏆 Benchmark</h2>
            {data.benchmark ? (
              <div className="space-y-3">
                <div className="benchmark-rank">
                  <p className={`text-xs font-semibold mb-1 ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>Ranking</p>
                  <p className="text-2xl font-bold text-purple-400">{data.benchmark.performanceRank}</p>
                </div>
                <div className="benchmark-rank">
                  <p className={`text-xs font-semibold mb-1 ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>Marge</p>
                  <p className="text-lg font-bold text-green-400">{data.benchmark.marginRate}%</p>
                </div>
                <div className="benchmark-rank">
                  <p className={`text-xs font-semibold mb-1 ${darkMode ? 'text-slate-400' : 'text-slate-600'}`}>Utilisation</p>
                  <p className="text-lg font-bold text-blue-400">{data.benchmark.utilizationRate}%</p>
                </div>
              </div>
            ) : (
              <div className="text-center text-slate-500">Chargement...</div>
            )}
          </motion.div>
        </motion.div>

        {/* Bottom Grid */}
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 0.5 }}
          className="grid grid-cols-1 lg:grid-cols-2 gap-6"
        >
          {/* Notifications */}
          <motion.div whileHover={{ y: -5 }} className="stat-card p-6 space-y-4">
            <h2 className="text-lg font-bold text-white">🔔 Notifications</h2>
            {data.notifications && data.notifications.length > 0 ? (
              <div className="space-y-2 max-h-64 overflow-y-auto">
                {data.notifications.slice(0, 5).map((notif: any, idx: number) => (
                  <motion.div
                    key={notif.id}
                    initial={{ opacity: 0, x: -10 }}
                    animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: idx * 0.05 }}
                    className="p-3 rounded-lg bg-slate-800/30 border-l-4 border-purple-500"
                  >
                    <p className="text-xs font-bold text-purple-300">{notif.type}</p>
                    <p className="text-sm text-slate-300">{notif.subject}</p>
                  </motion.div>
                ))}
              </div>
            ) : (
              <p className="text-slate-500 text-center py-8">✨ Aucune notification</p>
            )}
          </motion.div>

          {/* Audit Trail */}
          <motion.div whileHover={{ y: -5 }} className="stat-card p-6 space-y-4">
            <h2 className="text-lg font-bold text-white">📝 Audit Trail</h2>
            {data.auditLogs && data.auditLogs.length > 0 ? (
              <div className="space-y-2 max-h-64 overflow-y-auto">
                {data.auditLogs.slice(0, 5).map((log: any, idx: number) => (
                  <motion.div
                    key={log.id}
                    initial={{ opacity: 0, x: -10 }}
                    animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: idx * 0.05 }}
                    className="p-3 rounded-lg bg-slate-800/30 border-l-4 border-blue-500"
                  >
                    <p className="text-xs font-bold text-blue-300">{log.action} - {log.entityType}</p>
                    <p className="text-xs text-slate-400">par {log.userId}</p>
                  </motion.div>
                ))}
              </div>
            ) : (
              <p className="text-slate-500 text-center py-8">📋 Aucune action</p>
            )}
          </motion.div>
        </motion.div>
      </div>

      {/* Footer */}
      <motion.footer className="text-center py-8 text-xs text-slate-500 border-t border-slate-800">
        <p>ProfitAmbu © 2026 | GDPR Compliant | Real-time Data</p>
      </motion.footer>
    </div>
  );
}
