import {
  AmbulanceLive,
  ComparisonView,
  DashboardSnapshot,
  DispatchEvaluation,
  LiveTrip,
  NotificationItem,
  Period,
  Plan,
  Prescriber,
  ProfitAlert,
  ProfitSimulation,
  SalesOpportunity
} from "../types";
import { apiJson } from "./api-client";
import { AuthSession } from "./auth-service";
import { loadPlans } from "./payment-service";
import { evaluateDispatch, simulateProfit } from "./trip-service";

type RemoteComparison = {
  metric: string;
  today: string | number;
  vsWeekAvg?: string | number;
  vsMonthAvg?: string | number;
  vsYearAvg?: string | number;
};

type TimeSeriesPayload = {
  labels: string[];
  profit: number[];
  revenue: number[];
};

const defaultSeries = {
  day: [
    { label: "08h", profit: 120, revenue: 300 },
    { label: "10h", profit: 280, revenue: 710 },
    { label: "12h", profit: 410, revenue: 980 },
    { label: "14h", profit: 520, revenue: 1240 },
    { label: "16h", profit: 680, revenue: 1490 },
    { label: "18h", profit: 740, revenue: 1680 },
    { label: "20h", profit: 610, revenue: 1450 }
  ],
  week: [
    { label: "Lun", profit: 1220, revenue: 3100 },
    { label: "Mar", profit: 1340, revenue: 3360 },
    { label: "Mer", profit: 1190, revenue: 2980 },
    { label: "Jeu", profit: 1420, revenue: 3510 },
    { label: "Ven", profit: 1560, revenue: 3890 },
    { label: "Sam", profit: 1110, revenue: 2840 },
    { label: "Dim", profit: 980, revenue: 2500 }
  ],
  month: [
    { label: "S1", profit: 8200, revenue: 21400 },
    { label: "S2", profit: 9100, revenue: 22850 },
    { label: "S3", profit: 8750, revenue: 22110 },
    { label: "S4", profit: 9630, revenue: 24020 }
  ],
  year: [
    { label: "Jan", profit: 23100, revenue: 62100 },
    { label: "Fev", profit: 22800, revenue: 61500 },
    { label: "Mar", profit: 24400, revenue: 64900 },
    { label: "Avr", profit: 25200, revenue: 66300 },
    { label: "Mai", profit: 26100, revenue: 67900 },
    { label: "Juin", profit: 27400, revenue: 70100 },
    { label: "Juil", profit: 26800, revenue: 69300 },
    { label: "Aou", profit: 27900, revenue: 71200 },
    { label: "Sep", profit: 28600, revenue: 72900 },
    { label: "Oct", profit: 29500, revenue: 74800 },
    { label: "Nov", profit: 30100, revenue: 75600 },
    { label: "Dec", profit: 31800, revenue: 78100 }
  ]
} satisfies DashboardSnapshot["series"];

export const defaultSnapshot: DashboardSnapshot = {
  overview: {
    liveRevenue: 4280,
    liveProfit: 1612.4,
    activeTrips: 12,
    idleAmbulances: 3,
    bestZone: "Lyon Centre",
    salesModeMessage: "Augmenter la couverture entre 17h et 19h sur Lyon 3 pour capter +12% de marge."
  },
  comparisons: [
    { metric: "Profit", today: "1 612 EUR", week: "+12%", month: "+18.4%", year: "+21.9%" },
    { metric: "CA", today: "4 280 EUR", week: "+9.2%", month: "+11.3%", year: "+15.8%" },
    { metric: "Trajets non rentables", today: "6%", week: "-2.1 pts", month: "-3.2 pts", year: "-4.4 pts" }
  ],
  pricing: [
    { code: "BASIC", price: 99, trialDays: 14 },
    { code: "STANDARD", price: 199, trialDays: 14, recommended: true },
    { code: "PREMIUM", price: 300, trialDays: 14 }
  ],
  dispatch: {
    isProfitable: true,
    recommendedAmbulance: {
      ambulanceId: "ambu-03",
      label: "Ambulance 03",
      zone: "Villeurbanne",
      pickupDistanceKm: 2.1,
      tripDistanceKm: 8.4,
      totalDistanceKm: 10.5,
      etaMinutes: 15.2,
      estimatedFuelCost: 4.1,
      estimatedLaborCost: 11.8,
      estimatedProfit: 56.4,
      dispatchScore: 88
    },
    candidates: []
  },
  simulation: {
    decision: "ACCEPTER",
    marginRate: 22.4,
    profit: 56.4
  },
  brief: {
    headline: "Journee positive mais marge a proteger sur les trajets a vide.",
    topAction: "Pre-positionner une ambulance supplementaire sur Lyon Est entre 17h et 19h.",
    risk: "3 courses en dessous du seuil de marge de securite.",
    salesOpportunity: "La Clinique Saint-Jean peut generer +3200 EUR mensuels avec un contrat de nuit."
  },
  prescribers: [
    { id: "cli-01", name: "Clinique Saint-Jean", monthlyRevenue: 18400, monthlyProfit: 6920, missions: 148, trend: "+14%" },
    { id: "hop-02", name: "Hopital Lyon Est", monthlyRevenue: 12600, monthlyProfit: 4010, missions: 103, trend: "+8%" }
  ],
  opportunities: [
    { account: "Clinique Saint-Jean", action: "Proposer un contrat prioritaire de nuit", impact: "+3200 EUR / mois" }
  ],
  benchmarks: [
    { agency: "Lyon Centre", revenue: 78100, profit: 31800, marginRate: 40.7, utilization: 87 },
    { agency: "Villeurbanne", revenue: 62900, profit: 24100, marginRate: 38.3, utilization: 81 }
  ],
  profitAlerts: [
    { tripId: "trip-188", severity: "HIGH", profit: -6.8, reason: "Temps d'attente eleve + trajet a vide" }
  ],
  ambulances: [
    { id: "ambu-01", label: "Ambulance 01", latitude: 45.76, longitude: 4.84, status: "BUSY", zone: "Lyon 3" },
    { id: "ambu-03", label: "Ambulance 03", latitude: 45.77, longitude: 4.88, status: "IDLE", zone: "Villeurbanne" }
  ],
  liveTrips: [
    { tripId: "trip-101", status: "IN_PROGRESS", profit: 48.2, zone: "Lyon 3" },
    { tripId: "trip-102", status: "ASSIGNED", profit: 19.5, zone: "Villeurbanne" }
  ],
  notifications: [
    { severity: "HIGH", title: "Course peu rentable", message: "La course trip-102 est sous le seuil de marge." }
  ],
  series: defaultSeries
};

export async function loadDashboardSnapshot(session: AuthSession) {
  const [
    overview,
    comparisons,
    pricing,
    daySeries,
    weekSeries,
    monthSeries,
    yearSeries,
    dispatch,
    simulation,
    brief,
    prescribers,
    opportunities,
    benchmarks,
    profitAlerts,
    ambulances,
    liveTrips,
    notifications
  ] = await Promise.all([
    resolveOrDefault(apiJson<DashboardSnapshot["overview"]>("/analytics/overview", { accessToken: session.accessToken }), defaultSnapshot.overview),
    resolveOrDefault(apiJson<RemoteComparison[]>("/analytics/comparisons", { accessToken: session.accessToken }), [
      { metric: "Profit", today: "1 612 EUR", vsWeekAvg: "+12%", vsMonthAvg: "+18.4%", vsYearAvg: "+21.9%" },
      { metric: "CA", today: "4 280 EUR", vsWeekAvg: "+9.2%", vsMonthAvg: "+11.3%", vsYearAvg: "+15.8%" },
      { metric: "Trajets non rentables", today: "6%", vsWeekAvg: "-2.1 pts", vsMonthAvg: "-3.2 pts", vsYearAvg: "-4.4 pts" }
    ]),
    resolveOrDefault(loadPlans(session.accessToken), defaultSnapshot.pricing),
    resolveOrDefault(loadTimeseries("day", session.accessToken), buildDefaultTimeseries("day")),
    resolveOrDefault(loadTimeseries("week", session.accessToken), buildDefaultTimeseries("week")),
    resolveOrDefault(loadTimeseries("month", session.accessToken), buildDefaultTimeseries("month")),
    resolveOrDefault(loadTimeseries("year", session.accessToken), buildDefaultTimeseries("year")),
    resolveOrDefault(evaluateDispatch(session), defaultSnapshot.dispatch),
    resolveOrDefault(simulateProfit(session), defaultSnapshot.simulation),
    resolveOrDefault(apiJson<DashboardSnapshot["brief"]>("/analytics/daily-brief", { accessToken: session.accessToken }), defaultSnapshot.brief),
    resolveOrDefault(apiJson<Prescriber[]>("/users/prescribers", { accessToken: session.accessToken }), defaultSnapshot.prescribers),
    resolveOrDefault(apiJson<SalesOpportunity[]>("/users/sales-opportunities", { accessToken: session.accessToken }), defaultSnapshot.opportunities),
    resolveOrDefault(apiJson<DashboardSnapshot["benchmarks"]>("/analytics/benchmarks", { accessToken: session.accessToken }), defaultSnapshot.benchmarks),
    resolveOrDefault(apiJson<ProfitAlert[]>("/notifications/profit-alerts", { accessToken: session.accessToken }), defaultSnapshot.profitAlerts),
    resolveOrDefault(apiJson<AmbulanceLive[]>("/ambulances", { accessToken: session.accessToken }), defaultSnapshot.ambulances),
    resolveOrDefault(apiJson<LiveTrip[]>("/trips/live", { accessToken: session.accessToken }), defaultSnapshot.liveTrips),
    resolveOrDefault(apiJson<NotificationItem[]>("/notifications", { accessToken: session.accessToken }), defaultSnapshot.notifications)
  ]);

  return {
    overview,
    comparisons: comparisons.map((item): ComparisonView => ({
      metric: item.metric,
      today: item.today,
      week: String(item.vsWeekAvg ?? ""),
      month: String(item.vsMonthAvg ?? ""),
      year: String(item.vsYearAvg ?? "")
    })),
    pricing,
    dispatch,
    simulation,
    brief,
    prescribers,
    opportunities,
    benchmarks,
    profitAlerts,
    ambulances,
    liveTrips,
    notifications,
    series: {
      day: toChartData(daySeries),
      week: toChartData(weekSeries),
      month: toChartData(monthSeries),
      year: toChartData(yearSeries)
    } satisfies Record<Period, DashboardSnapshot["series"][Period]>
  } satisfies DashboardSnapshot;
}

async function loadTimeseries(period: Period, accessToken: string) {
  return apiJson<TimeSeriesPayload>(`/analytics/timeseries?period=${period}`, { accessToken });
}

function buildDefaultTimeseries(period: Period) {
  return {
    labels: defaultSeries[period].map((item) => item.label),
    profit: defaultSeries[period].map((item) => item.profit),
    revenue: defaultSeries[period].map((item) => item.revenue)
  };
}

function toChartData(payload: TimeSeriesPayload) {
  return payload.labels.map((label, index) => ({
    label,
    profit: payload.profit[index],
    revenue: payload.revenue[index]
  }));
}

async function resolveOrDefault<T>(promise: Promise<T>, fallback: T): Promise<T> {
  try {
    return await promise;
  } catch {
    return fallback;
  }
}
