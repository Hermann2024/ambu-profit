import { LinearGradient } from "expo-linear-gradient";
import { StatusBar } from "expo-status-bar";
import { type ReactNode, useEffect, useState } from "react";
import {
  ActivityIndicator,
  Image,
  KeyboardAvoidingView,
  Linking,
  Platform,
  Pressable,
  RefreshControl,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View
} from "react-native";
import { formatCurrency, formatSignedCurrency, formatSignedPercent } from "./src/lib/format";
import { AuthSession, defaultSnapshot, loadDashboardSnapshot, login, requestCheckout } from "./src/services/api";
import { DashboardSnapshot, Period, Plan } from "./src/types";

const periods: Period[] = ["day", "week", "month", "year"];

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

  useEffect(() => {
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
  }, [session]);

  async function refresh(activeSession: AuthSession, options?: { silent?: boolean }) {
    if (!options?.silent) {
      setLoading(true);
      setRefreshing(true);
    }

    try {
      const nextSnapshot = await loadDashboardSnapshot(activeSession);
      setSnapshot(nextSnapshot);
      setStatusMessage(`Connecte au tenant ${activeSession.tenantId} via ${process.env.EXPO_PUBLIC_API_URL ?? "http://localhost:8080/api"}`);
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

  function logout() {
    setSession(null);
    setStatusMessage("Session fermee.");
    setLoading(false);
    setRefreshing(false);
  }

  const chartSeries = snapshot.series[period];
  const maxProfit = Math.max(...chartSeries.map((item) => item.profit), 1);

  if (!session) {
    return (
      <SafeAreaView style={styles.safeArea}>
        <StatusBar style="light" />
        <KeyboardAvoidingView behavior={Platform.OS === "ios" ? "padding" : undefined} style={styles.screen}>
          <View style={styles.authShell}>
            <LinearGradient colors={["#0c2f84", "#081842"]} style={styles.heroCard}>
              <View style={styles.heroHeader}>
                <Image source={require("./assets/profitambu-logo.png")} style={styles.heroLogo} resizeMode="contain" />
                <View style={styles.heroCopy}>
                  <Text style={styles.eyebrow}>Application mobile iOS et Android</Text>
                  <Text style={styles.heroTitle}>ProfitAmbu Mobile</Text>
                  <Text style={styles.heroSubtitle}>
                    Connecte-toi pour charger les routes protegees du dashboard, du dispatch et du checkout.
                  </Text>
                </View>
              </View>
            </LinearGradient>

            <View style={styles.authCard}>
              <Text style={styles.sectionTitle}>Connexion securisee</Text>
              <TextInput
                autoCapitalize="none"
                autoCorrect={false}
                keyboardType="email-address"
                onChangeText={setEmail}
                placeholder="owner@profitambu.fr"
                placeholderTextColor="#6883ab"
                style={styles.input}
                value={email}
              />
              <TextInput
                autoCapitalize="none"
                autoCorrect={false}
                onChangeText={setPassword}
                placeholder="Mot de passe"
                placeholderTextColor="#6883ab"
                secureTextEntry
                style={styles.input}
                value={password}
              />
              <Pressable disabled={loginLoading} onPress={() => void submitLogin()} style={styles.loginButton}>
                {loginLoading ? <ActivityIndicator color="#04182f" /> : <Text style={styles.loginButtonText}>Se connecter</Text>}
              </Pressable>
              <Text style={styles.authHint}>API: {process.env.EXPO_PUBLIC_API_URL ?? "http://localhost:8080/api"}</Text>
              {statusMessage ? (
                <View style={styles.statusBanner}>
                  <Text style={styles.statusText}>{statusMessage}</Text>
                </View>
              ) : null}
            </View>
          </View>
        </KeyboardAvoidingView>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={styles.safeArea}>
      <StatusBar style="light" />
      <ScrollView
        style={styles.screen}
        contentContainerStyle={styles.content}
        refreshControl={<RefreshControl refreshing={refreshing} onRefresh={() => void refresh(session)} tintColor="#ffffff" />}
      >
        <LinearGradient colors={["#0c2f84", "#081842"]} style={styles.heroCard}>
          <View style={styles.heroHeader}>
            <Image source={require("./assets/profitambu-logo.png")} style={styles.heroLogo} resizeMode="contain" />
            <View style={styles.heroCopy}>
              <Text style={styles.eyebrow}>Application mobile iOS et Android</Text>
              <Text style={styles.heroTitle}>ProfitAmbu Mobile</Text>
              <Text style={styles.heroSubtitle}>
                Dispatch, rentabilite et pilotage terrain dans une interface mobile native.
              </Text>
            </View>
          </View>

          <View style={styles.liveProfitRow}>
            <View>
              <Text style={styles.liveProfitLabel}>Profit en direct</Text>
              <Text style={styles.liveProfitValue}>{formatCurrency(snapshot.overview.liveProfit)}</Text>
            </View>
            <View style={styles.livePill}>
              <Text style={styles.livePillText}>{snapshot.overview.activeTrips} courses actives</Text>
            </View>
          </View>

          <Text style={styles.heroNote}>{snapshot.overview.salesModeMessage}</Text>

          <View style={styles.sessionRow}>
            <Text style={styles.sessionText}>{session.tenantId} | {session.planCode}</Text>
            <Pressable onPress={logout} style={styles.logoutButton}>
              <Text style={styles.logoutButtonText}>Deconnexion</Text>
            </Pressable>
          </View>
        </LinearGradient>

        {statusMessage ? (
          <View style={styles.statusBanner}>
            <Text style={styles.statusText}>{statusMessage}</Text>
          </View>
        ) : null}

        <View style={styles.metricsGrid}>
          <MetricCard label="CA live" value={formatCurrency(snapshot.overview.liveRevenue)} tone="green" />
          <MetricCard label="Zone la plus rentable" value={snapshot.overview.bestZone} tone="blue" />
          <MetricCard label="Ambulances disponibles" value={String(snapshot.overview.idleAmbulances)} tone="amber" />
        </View>

        <SectionCard title="Evolution du profit">
          <View style={styles.tabsRow}>
            {periods.map((item) => (
              <Pressable
                key={item}
                onPress={() => setPeriod(item)}
                style={[styles.tab, item === period ? styles.tabActive : null]}
              >
                <Text style={[styles.tabText, item === period ? styles.tabTextActive : null]}>{labelForPeriod(item)}</Text>
              </Pressable>
            ))}
          </View>

          <View style={styles.chart}>
            {chartSeries.map((item) => (
              <View key={`${period}-${item.label}`} style={styles.chartColumn}>
                <View style={styles.chartTrack}>
                  <LinearGradient
                    colors={["#7dff94", "#24b6ff"]}
                    style={[styles.chartBar, { height: `${Math.max(12, (item.profit / maxProfit) * 100)}%` }]}
                  />
                </View>
                <Text style={styles.chartLabel}>{item.label}</Text>
              </View>
            ))}
          </View>
        </SectionCard>

        <SectionCard title="Comparatif">
          {snapshot.comparisons.map((comparison) => (
            <View key={comparison.metric} style={styles.rowCard}>
              <Text style={styles.rowTitle}>{comparison.metric}</Text>
              <Text style={styles.rowValue}>{String(comparison.today)}</Text>
              <Text style={styles.rowMeta}>
                Semaine {formatSignedPercent(comparison.week)} | Mois {formatSignedPercent(comparison.month)}
              </Text>
            </View>
          ))}
        </SectionCard>

        <SectionCard title="Brief de la journee">
          <Text style={styles.briefHeadline}>{snapshot.brief.headline}</Text>
          <InfoLine label="Action prioritaire" value={snapshot.brief.topAction} />
          <InfoLine label="Risque" value={snapshot.brief.risk} />
          <InfoLine label="Opportunite" value={snapshot.brief.salesOpportunity} />
        </SectionCard>

        <SectionCard title="Dispatch recommande">
          <Text style={styles.dispatchTitle}>
            {snapshot.dispatch.recommendedAmbulance?.label ?? "Aucune ambulance recommandee"}
          </Text>
          <InfoLine label="Zone" value={snapshot.dispatch.recommendedAmbulance?.zone ?? "Indisponible"} />
          <InfoLine
            label="Profit estime"
            value={formatCurrency(Number(snapshot.dispatch.recommendedAmbulance?.estimatedProfit ?? 0))}
          />
          <InfoLine
            label="Simulation"
            value={`${snapshot.simulation.decision} | Marge ${snapshot.simulation.marginRate}%`}
          />
        </SectionCard>

        <SectionCard title="Courses en direct">
          {snapshot.liveTrips.map((trip) => (
            <View key={trip.tripId} style={styles.rowCard}>
              <Text style={styles.rowTitle}>{trip.tripId}</Text>
              <Text style={styles.rowValue}>{trip.zone}</Text>
              <Text style={styles.rowMeta}>
                {trip.status} | {formatSignedCurrency(trip.profit)}
              </Text>
            </View>
          ))}
        </SectionCard>

        <SectionCard title="Flotte terrain">
          {snapshot.ambulances.map((ambulance) => (
            <View key={ambulance.id} style={styles.rowCard}>
              <Text style={styles.rowTitle}>{ambulance.label}</Text>
              <Text style={styles.rowValue}>{ambulance.zone}</Text>
              <Text style={styles.rowMeta}>{ambulance.status}</Text>
            </View>
          ))}
        </SectionCard>

        <SectionCard title="Prescripteurs a suivre">
          {snapshot.prescribers.map((prescriber) => (
            <View key={prescriber.id} style={styles.rowCard}>
              <Text style={styles.rowTitle}>{prescriber.name}</Text>
              <Text style={styles.rowValue}>{formatCurrency(prescriber.monthlyProfit)}</Text>
              <Text style={styles.rowMeta}>
                {prescriber.missions} missions | Tendance {prescriber.trend}
              </Text>
            </View>
          ))}
        </SectionCard>

        <SectionCard title="Alertes profit">
          {snapshot.profitAlerts.map((alert) => (
            <View key={alert.tripId} style={styles.alertCard}>
              <Text style={styles.alertTitle}>
                {alert.tripId} | {alert.severity}
              </Text>
              <Text style={styles.alertValue}>{formatSignedCurrency(alert.profit)}</Text>
              <Text style={styles.alertReason}>{alert.reason}</Text>
            </View>
          ))}
        </SectionCard>

        <SectionCard title="Abonnements">
          {snapshot.pricing.map((plan) => (
            <View key={plan.code} style={[styles.planCard, plan.recommended ? styles.planCardFeatured : null]}>
              <View style={styles.planTopRow}>
                <Text style={styles.planCode}>{plan.code}</Text>
                {plan.recommended ? <Text style={styles.planBadge}>Recommande</Text> : null}
              </View>
              <Text style={styles.planPrice}>{formatCurrency(plan.price)}/mois</Text>
              <Text style={styles.planMeta}>{plan.trialDays} jours d'essai</Text>
              <Pressable
                onPress={() => void openCheckout(plan)}
                style={styles.planButton}
                disabled={checkoutPlan === plan.code}
              >
                {checkoutPlan === plan.code ? (
                  <ActivityIndicator color="#06203e" />
                ) : (
                  <Text style={styles.planButtonText}>Ouvrir Stripe Checkout</Text>
                )}
              </Pressable>
            </View>
          ))}
        </SectionCard>

        {loading ? (
          <View style={styles.loadingBlock}>
            <ActivityIndicator color="#24b6ff" />
            <Text style={styles.loadingText}>Chargement de la vue mobile...</Text>
          </View>
        ) : null}
      </ScrollView>
    </SafeAreaView>
  );
}

function MetricCard({ label, value, tone }: { label: string; value: string; tone: "green" | "blue" | "amber" }) {
  return (
    <View style={[styles.metricCard, tone === "green" ? styles.metricGreen : tone === "blue" ? styles.metricBlue : styles.metricAmber]}>
      <Text style={styles.metricLabel}>{label}</Text>
      <Text style={styles.metricValue}>{value}</Text>
    </View>
  );
}

function SectionCard({ title, children }: { title: string; children: ReactNode }) {
  return (
    <View style={styles.sectionCard}>
      <Text style={styles.sectionTitle}>{title}</Text>
      {children}
    </View>
  );
}

function InfoLine({ label, value }: { label: string; value: string }) {
  return (
    <View style={styles.infoLine}>
      <Text style={styles.infoLabel}>{label}</Text>
      <Text style={styles.infoValue}>{value}</Text>
    </View>
  );
}

function labelForPeriod(period: Period) {
  switch (period) {
    case "day":
      return "Jour";
    case "week":
      return "Semaine";
    case "month":
      return "Mois";
    case "year":
      return "Annee";
  }
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: "#061127"
  },
  screen: {
    flex: 1,
    backgroundColor: "#061127"
  },
  authShell: {
    flex: 1,
    justifyContent: "center",
    padding: 18,
    gap: 16
  },
  authCard: {
    borderRadius: 24,
    padding: 18,
    backgroundColor: "#0a1731",
    borderWidth: 1,
    borderColor: "rgba(149, 178, 218, 0.16)",
    gap: 14
  },
  input: {
    borderRadius: 16,
    paddingHorizontal: 14,
    paddingVertical: 14,
    backgroundColor: "rgba(255,255,255,0.05)",
    borderWidth: 1,
    borderColor: "rgba(149, 178, 218, 0.16)",
    color: "#ffffff"
  },
  loginButton: {
    borderRadius: 16,
    paddingVertical: 15,
    alignItems: "center",
    backgroundColor: "#7dff94"
  },
  loginButtonText: {
    color: "#03203d",
    fontWeight: "800"
  },
  authHint: {
    color: "#8ca7ca",
    fontSize: 12
  },
  content: {
    padding: 18,
    paddingBottom: 40,
    gap: 16
  },
  heroCard: {
    borderRadius: 28,
    padding: 20,
    gap: 18
  },
  heroHeader: {
    flexDirection: "row",
    gap: 14,
    alignItems: "center"
  },
  heroLogo: {
    width: 88,
    height: 88,
    borderRadius: 22
  },
  heroCopy: {
    flex: 1,
    gap: 6
  },
  eyebrow: {
    color: "#9fcbff",
    fontSize: 12,
    fontWeight: "700",
    textTransform: "uppercase",
    letterSpacing: 0.8
  },
  heroTitle: {
    color: "#ffffff",
    fontSize: 28,
    fontWeight: "800"
  },
  heroSubtitle: {
    color: "#d9e7ff",
    fontSize: 14,
    lineHeight: 20
  },
  liveProfitRow: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    gap: 12
  },
  liveProfitLabel: {
    color: "#a8c9ff",
    fontSize: 13
  },
  liveProfitValue: {
    color: "#ffffff",
    fontSize: 32,
    fontWeight: "800"
  },
  livePill: {
    paddingHorizontal: 12,
    paddingVertical: 10,
    borderRadius: 999,
    backgroundColor: "rgba(255,255,255,0.14)"
  },
  livePillText: {
    color: "#ffffff",
    fontWeight: "700",
    fontSize: 12
  },
  heroNote: {
    color: "#e8f3ff",
    fontSize: 14,
    lineHeight: 21
  },
  sessionRow: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    gap: 12
  },
  sessionText: {
    color: "#d9e7ff",
    fontSize: 12,
    fontWeight: "700"
  },
  logoutButton: {
    borderRadius: 999,
    paddingHorizontal: 12,
    paddingVertical: 8,
    backgroundColor: "rgba(255,255,255,0.14)"
  },
  logoutButtonText: {
    color: "#ffffff",
    fontWeight: "700",
    fontSize: 12
  },
  statusBanner: {
    paddingHorizontal: 14,
    paddingVertical: 12,
    borderRadius: 18,
    backgroundColor: "rgba(36, 182, 255, 0.12)",
    borderWidth: 1,
    borderColor: "rgba(36, 182, 255, 0.18)"
  },
  statusText: {
    color: "#bfeaff",
    fontSize: 13
  },
  metricsGrid: {
    gap: 12
  },
  metricCard: {
    borderRadius: 22,
    padding: 18,
    borderWidth: 1
  },
  metricGreen: {
    backgroundColor: "rgba(125, 255, 148, 0.12)",
    borderColor: "rgba(125, 255, 148, 0.2)"
  },
  metricBlue: {
    backgroundColor: "rgba(36, 182, 255, 0.12)",
    borderColor: "rgba(36, 182, 255, 0.2)"
  },
  metricAmber: {
    backgroundColor: "rgba(255, 183, 94, 0.12)",
    borderColor: "rgba(255, 183, 94, 0.2)"
  },
  metricLabel: {
    color: "#9fb8dc",
    fontSize: 13
  },
  metricValue: {
    color: "#ffffff",
    fontSize: 24,
    fontWeight: "800",
    marginTop: 8
  },
  sectionCard: {
    borderRadius: 24,
    padding: 18,
    backgroundColor: "#0a1731",
    borderWidth: 1,
    borderColor: "rgba(149, 178, 218, 0.16)",
    gap: 14
  },
  sectionTitle: {
    color: "#ffffff",
    fontSize: 18,
    fontWeight: "800"
  },
  tabsRow: {
    flexDirection: "row",
    gap: 8,
    flexWrap: "wrap"
  },
  tab: {
    paddingHorizontal: 12,
    paddingVertical: 10,
    borderRadius: 999,
    backgroundColor: "rgba(255,255,255,0.06)"
  },
  tabActive: {
    backgroundColor: "#1cb2ff"
  },
  tabText: {
    color: "#c9dbf7",
    fontSize: 12,
    fontWeight: "700"
  },
  tabTextActive: {
    color: "#03203d"
  },
  chart: {
    flexDirection: "row",
    alignItems: "flex-end",
    justifyContent: "space-between",
    gap: 10,
    minHeight: 170
  },
  chartColumn: {
    flex: 1,
    alignItems: "center",
    gap: 8
  },
  chartTrack: {
    width: "100%",
    height: 140,
    borderRadius: 20,
    justifyContent: "flex-end",
    backgroundColor: "rgba(255,255,255,0.05)",
    overflow: "hidden"
  },
  chartBar: {
    width: "100%",
    borderRadius: 20
  },
  chartLabel: {
    color: "#90a9cb",
    fontSize: 11
  },
  rowCard: {
    padding: 14,
    borderRadius: 18,
    backgroundColor: "rgba(255,255,255,0.04)",
    gap: 4
  },
  rowTitle: {
    color: "#ffffff",
    fontSize: 15,
    fontWeight: "700"
  },
  rowValue: {
    color: "#bdeaff",
    fontSize: 14,
    fontWeight: "600"
  },
  rowMeta: {
    color: "#8da6c8",
    fontSize: 12
  },
  briefHeadline: {
    color: "#ffffff",
    fontSize: 16,
    lineHeight: 24,
    fontWeight: "700"
  },
  infoLine: {
    gap: 4
  },
  infoLabel: {
    color: "#8ca7ca",
    fontSize: 12,
    textTransform: "uppercase",
    letterSpacing: 0.8
  },
  infoValue: {
    color: "#e7f1ff",
    fontSize: 14,
    lineHeight: 20
  },
  dispatchTitle: {
    color: "#7dff94",
    fontSize: 20,
    fontWeight: "800"
  },
  alertCard: {
    padding: 14,
    borderRadius: 18,
    backgroundColor: "rgba(255, 94, 94, 0.08)",
    borderWidth: 1,
    borderColor: "rgba(255, 94, 94, 0.14)",
    gap: 4
  },
  alertTitle: {
    color: "#ffe0e0",
    fontWeight: "700"
  },
  alertValue: {
    color: "#ffb7b7",
    fontSize: 18,
    fontWeight: "800"
  },
  alertReason: {
    color: "#ffcaca",
    fontSize: 13
  },
  planCard: {
    padding: 16,
    borderRadius: 18,
    backgroundColor: "rgba(255,255,255,0.04)",
    gap: 8
  },
  planCardFeatured: {
    borderWidth: 1,
    borderColor: "rgba(125, 255, 148, 0.24)"
  },
  planTopRow: {
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center"
  },
  planCode: {
    color: "#ffffff",
    fontWeight: "800",
    fontSize: 15
  },
  planBadge: {
    backgroundColor: "rgba(125, 255, 148, 0.14)",
    color: "#7dff94",
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 999,
    fontSize: 11,
    fontWeight: "700"
  },
  planPrice: {
    color: "#ffffff",
    fontSize: 24,
    fontWeight: "800"
  },
  planMeta: {
    color: "#8ca7ca",
    fontSize: 12
  },
  planButton: {
    marginTop: 6,
    borderRadius: 14,
    paddingVertical: 14,
    alignItems: "center",
    backgroundColor: "#7dff94"
  },
  planButtonText: {
    color: "#03203d",
    fontWeight: "800"
  },
  loadingBlock: {
    alignItems: "center",
    gap: 10,
    paddingVertical: 8
  },
  loadingText: {
    color: "#8ca7ca"
  }
});
