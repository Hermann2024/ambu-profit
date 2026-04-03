import { LinearGradient } from "expo-linear-gradient";
import { ActivityIndicator, Pressable, StyleSheet, Text, View } from "react-native";
import { formatCurrency, formatSignedCurrency, formatSignedPercent } from "../lib/format";
import { AuthSession } from "../services/auth-service";
import { DashboardSnapshot, Period, Plan } from "../types";
import { AppHero, InfoLine, MetricCard, MobileTabs, SectionCard, uiStyles } from "./ui";

const periods: Array<{ key: Period; label: string }> = [
  { key: "day", label: "Jour" },
  { key: "week", label: "Semaine" },
  { key: "month", label: "Mois" },
  { key: "year", label: "Annee" }
];

export function HeroHeader({
  snapshot,
  session,
  onLogout
}: {
  snapshot: DashboardSnapshot;
  session: AuthSession;
  onLogout: () => void;
}) {
  return (
    <AppHero
      title="ProfitAmbu Mobile"
      subtitle="Dispatch, rentabilite et pilotage terrain dans une interface mobile structuree par parcours."
    >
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
        <Pressable onPress={onLogout} style={styles.logoutButton}>
          <Text style={styles.logoutButtonText}>Deconnexion</Text>
        </Pressable>
      </View>
    </AppHero>
  );
}

export function HomeSections({
  snapshot,
  period,
  onPeriodChange
}: {
  snapshot: DashboardSnapshot;
  period: Period;
  onPeriodChange: (nextPeriod: Period) => void;
}) {
  const chartSeries = snapshot.series[period];
  const maxProfit = Math.max(...chartSeries.map((item) => item.profit), 1);

  return (
    <>
      <View style={styles.metricsGrid}>
        <MetricCard label="CA live" value={formatCurrency(snapshot.overview.liveRevenue)} tone="green" />
        <MetricCard label="Zone la plus rentable" value={snapshot.overview.bestZone} tone="blue" />
        <MetricCard label="Ambulances disponibles" value={String(snapshot.overview.idleAmbulances)} tone="amber" />
      </View>

      <SectionCard title="Evolution du profit">
        <MobileTabs value={period} items={periods} onChange={onPeriodChange} />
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
          <View key={comparison.metric} style={uiStyles.rowCard}>
            <Text style={uiStyles.rowTitle}>{comparison.metric}</Text>
            <Text style={uiStyles.rowValue}>{String(comparison.today)}</Text>
            <Text style={uiStyles.rowMeta}>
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
    </>
  );
}

export function TripsSections({ snapshot }: { snapshot: DashboardSnapshot }) {
  return (
    <>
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
          <View key={trip.tripId} style={uiStyles.rowCard}>
            <Text style={uiStyles.rowTitle}>{trip.tripId}</Text>
            <Text style={uiStyles.rowValue}>{trip.zone}</Text>
            <Text style={uiStyles.rowMeta}>
              {trip.status} | {formatSignedCurrency(trip.profit)}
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
    </>
  );
}

export function FleetSections({ snapshot }: { snapshot: DashboardSnapshot }) {
  return (
    <>
      <SectionCard title="Flotte terrain">
        {snapshot.ambulances.map((ambulance) => (
          <View key={ambulance.id} style={uiStyles.rowCard}>
            <Text style={uiStyles.rowTitle}>{ambulance.label}</Text>
            <Text style={uiStyles.rowValue}>{ambulance.zone}</Text>
            <Text style={uiStyles.rowMeta}>{ambulance.status}</Text>
          </View>
        ))}
      </SectionCard>

      <SectionCard title="Prescripteurs a suivre">
        {snapshot.prescribers.map((prescriber) => (
          <View key={prescriber.id} style={uiStyles.rowCard}>
            <Text style={uiStyles.rowTitle}>{prescriber.name}</Text>
            <Text style={uiStyles.rowValue}>{formatCurrency(prescriber.monthlyProfit)}</Text>
            <Text style={uiStyles.rowMeta}>
              {prescriber.status ?? "ACTIF"} | {prescriber.contactName ?? "Contact a qualifier"}
            </Text>
            <Text style={uiStyles.rowMeta}>
              {prescriber.missions} missions | {prescriber.nextAction ?? `Tendance ${prescriber.trend}`}
            </Text>
          </View>
        ))}
      </SectionCard>
    </>
  );
}

export function PaymentsSections({
  snapshot,
  checkoutPlan,
  onCheckout
}: {
  snapshot: DashboardSnapshot;
  checkoutPlan: string | null;
  onCheckout: (plan: Plan) => void;
}) {
  return (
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
            onPress={() => onCheckout(plan)}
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
  );
}

const styles = StyleSheet.create({
  metricsGrid: {
    gap: 12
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
  briefHeadline: {
    color: "#ffffff",
    fontSize: 16,
    lineHeight: 24,
    fontWeight: "700"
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
  }
});
