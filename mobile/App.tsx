import { StatusBar } from "expo-status-bar";
import { useEffect, useState } from "react";
import { ActivityIndicator, Linking, SafeAreaView, Text, View } from "react-native";
import { AuthScreen } from "./src/components/auth-screen";
import { MobileDashboard } from "./src/components/mobile-dashboard";
import { uiStyles } from "./src/components/ui";
import {
  AuthSession,
  clearStoredSession,
  defaultSnapshot,
  getApiBaseUrl,
  loadDashboardSnapshot,
  loadStoredSession,
  login,
  requestCheckout,
  saveStoredSession
} from "./src/services/api";
import { DashboardSnapshot, Period, Plan } from "./src/types";

export default function App() {
  const [snapshot, setSnapshot] = useState<DashboardSnapshot>(defaultSnapshot);
  const [session, setSession] = useState<AuthSession | null>(null);
  const [period, setPeriod] = useState<Period>("day");
  const [refreshing, setRefreshing] = useState(false);
  const [loading, setLoading] = useState(false);
  const [checkoutPlan, setCheckoutPlan] = useState<string | null>(null);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loginLoading, setLoginLoading] = useState(false);
  const [sessionBootstrapped, setSessionBootstrapped] = useState(false);

  useEffect(() => {
    const restoreSession = async () => {
      const storedSession = await loadStoredSession();
      if (storedSession) {
        setSession(storedSession);
        setStatusMessage(`Session restauree pour ${storedSession.tenantId} via ${getApiBaseUrl()}`);
      }
      setSessionBootstrapped(true);
    };

    void restoreSession();
  }, []);

  useEffect(() => {
    if (!sessionBootstrapped) {
      return;
    }

    if (!session) {
      setSnapshot(defaultSnapshot);
      setLoading(false);
      return;
    }

    void refresh(session);

    const refreshInterval = setInterval(() => {
      void refresh(session, { silent: true });
    }, 30000);

    const profitInterval = setInterval(() => {
      setSnapshot((current) => ({
        ...current,
        overview: {
          ...current.overview,
          liveProfit: Number((current.overview.liveProfit + (Math.random() * 10 - 3)).toFixed(2))
        }
      }));
    }, 2500);

    return () => {
      clearInterval(refreshInterval);
      clearInterval(profitInterval);
    };
  }, [session, sessionBootstrapped]);

  async function refresh(activeSession: AuthSession, options?: { silent?: boolean }) {
    if (!options?.silent) {
      setLoading(true);
      setRefreshing(true);
    }

    try {
      const nextSnapshot = await loadDashboardSnapshot(activeSession);
      setSnapshot(nextSnapshot);
      setStatusMessage(`Connecte au tenant ${activeSession.tenantId} via ${getApiBaseUrl()}`);
    } catch {
      setStatusMessage("Certaines donnees n'ont pas pu etre chargees. Verifie l'API et les droits du compte.");
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }

  async function submitLogin() {
    if (!email.trim() || !password.trim()) {
      setStatusMessage("Saisis un email et un mot de passe.");
      return;
    }

    setLoginLoading(true);
    setStatusMessage(null);
    try {
      const nextSession = await login(email.trim(), password);
      await saveStoredSession(nextSession);
      setSession(nextSession);
      setPassword("");
    } catch {
      setStatusMessage("Connexion refusee. Verifie les credentials configures dans auth-service.");
    } finally {
      setLoginLoading(false);
    }
  }

  async function openCheckout(plan: Plan) {
    if (!session) {
      setStatusMessage("Connecte-toi avant d'ouvrir le checkout.");
      return;
    }

    setCheckoutPlan(plan.code);
    try {
      const result = await requestCheckout(plan.code, session.accessToken);
      await Linking.openURL(result.stripeCheckoutUrl);
    } catch {
      setStatusMessage("Checkout non disponible. Verifie la gateway et le service paiement.");
    } finally {
      setCheckoutPlan(null);
    }
  }

  async function logout() {
    await clearStoredSession();
    setSession(null);
    setStatusMessage("Session fermee.");
    setLoading(false);
    setRefreshing(false);
  }

  if (!sessionBootstrapped) {
    return (
      <SafeAreaView style={uiStyles.safeArea}>
        <StatusBar style="light" />
        <View style={styles.bootstrapScreen}>
          <ActivityIndicator color="#24b6ff" />
          <Text style={uiStyles.loadingText}>Initialisation de la session mobile...</Text>
        </View>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={uiStyles.safeArea}>
      <StatusBar style="light" />
      {!session ? (
        <AuthScreen
          email={email}
          password={password}
          statusMessage={statusMessage}
          loginLoading={loginLoading}
          onEmailChange={setEmail}
          onPasswordChange={setPassword}
          onSubmit={() => void submitLogin()}
        />
      ) : (
        <MobileDashboard
          snapshot={snapshot}
          session={session}
          period={period}
          loading={loading}
          refreshing={refreshing}
          statusMessage={statusMessage}
          checkoutPlan={checkoutPlan}
          onPeriodChange={setPeriod}
          onRefresh={() => void refresh(session)}
          onCheckout={(plan) => void openCheckout(plan)}
          onLogout={() => void logout()}
        />
      )}
    </SafeAreaView>
  );
}

const styles = {
  bootstrapScreen: {
    flex: 1,
    alignItems: "center" as const,
    justifyContent: "center" as const,
    gap: 12
  }
};
