export type Period = "day" | "week" | "month" | "year";

export type Overview = {
  liveRevenue: number;
  liveProfit: number;
  activeTrips: number;
  idleAmbulances: number;
  bestZone: string;
  salesModeMessage: string;
};

export type ComparisonView = {
  metric: string;
  today: string | number;
  week: string;
  month: string;
  year: string;
};

export type Plan = {
  code: string;
  price: number;
  trialDays: number;
  recommended?: boolean;
};

export type DispatchCandidate = {
  ambulanceId: string;
  label: string;
  zone: string;
  pickupDistanceKm: number;
  tripDistanceKm: number;
  totalDistanceKm: number;
  etaMinutes: number;
  estimatedFuelCost: number | string;
  estimatedLaborCost: number | string;
  estimatedProfit: number | string;
  dispatchScore: number;
  routeProvider?: string;
  routePath?: number[][];
};

export type DispatchEvaluation = {
  recommendedAmbulance: DispatchCandidate | null;
  candidates: DispatchCandidate[];
  isProfitable: boolean;
};

export type ProfitSimulation = {
  decision: string;
  marginRate: number | string;
  profit: number | string;
};

export type Brief = {
  headline: string;
  topAction: string;
  risk: string;
  salesOpportunity: string;
};

export type Prescriber = {
  id: string;
  name: string;
  type?: string;
  zone?: string;
  contactName?: string;
  contactEmail?: string;
  contactPhone?: string;
  ownerName?: string;
  status?: string;
  nextAction?: string;
  nextActionDueAt?: string;
  monthlyRevenue: number;
  monthlyProfit: number;
  missions: number;
  trend: string;
  notes?: string;
};

export type SalesOpportunity = {
  id?: string;
  accountId?: string;
  account: string;
  action: string;
  impact: string;
  stage?: string;
  probability?: number;
  ownerName?: string;
  nextStep?: string;
  closeTargetDate?: string;
  zone?: string;
};

export type Benchmark = {
  agency: string;
  revenue: number;
  profit: number;
  marginRate: number;
  utilization: number;
};

export type ProfitAlert = {
  tripId: string;
  severity: string;
  profit: number;
  reason: string;
};

export type AmbulanceLive = {
  id: string;
  label: string;
  latitude: number;
  longitude: number;
  status: string;
  zone: string;
};

export type LiveTrip = {
  tripId: string;
  status: string;
  profit: number;
  zone: string;
};

export type NotificationItem = {
  severity: string;
  title: string;
  message: string;
};

export type TimeSeriesPoint = {
  label: string;
  profit: number;
  revenue: number;
};

export type DashboardSnapshot = {
  overview: Overview;
  comparisons: ComparisonView[];
  pricing: Plan[];
  dispatch: DispatchEvaluation;
  simulation: ProfitSimulation;
  brief: Brief;
  prescribers: Prescriber[];
  opportunities: SalesOpportunity[];
  benchmarks: Benchmark[];
  profitAlerts: ProfitAlert[];
  ambulances: AmbulanceLive[];
  liveTrips: LiveTrip[];
  notifications: NotificationItem[];
  series: Record<Period, TimeSeriesPoint[]>;
};
