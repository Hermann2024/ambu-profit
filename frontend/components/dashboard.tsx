"use client";

import type { ReactNode } from "react";
import { useEffect, useState } from "react";
import { BrandLogo } from "./brand-logo";
import { MobileAppCta } from "./mobile-app-cta";
import { OperationsMap } from "./operations-map";
import {
  Area,
  AreaChart,
  Bar,
  BarChart,
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis
} from "recharts";

type Period = "day" | "week" | "month" | "year";

type Overview = {
  liveRevenue: number;
  liveProfit: number;
  activeTrips: number;
  idleAmbulances: number;
  bestZone: string;
  salesModeMessage: string;
};

type ComparisonView = {
  metric: string;
  today: string | number;
  week: string;
  month: string;
  year: string;
};

type Plan = {
  code: string;
  price: number;
  trialDays: number;
  recommended?: boolean;
};

type CheckoutResponse = {
  planCode: string;
  sessionId: string;
  stripeCheckoutUrl: string;
  upsellSuggestion: string;
  initialPaymentMethod: string;
};

type CheckoutSessionStatus = {
  sessionId: string;
  checkoutStatus: string;
  paymentStatus: string;
  customerId: string | null;
  subscriptionId: string | null;
  planCode: string | null;
  sepaMandateStatus: "card_required" | "pending_first_card_payment" | "active";
  nextStepMessage: string;
};

type SepaSetupResponse = {
  sessionId: string;
  stripeCheckoutUrl: string;
  currentMandateStatus: string;
  message: string;
};

type SepaActivationResponse = {
  customerId: string;
  subscriptionId: string;
  sepaMandateStatus: "card_required" | "pending_first_card_payment" | "active";
  switchedNow: boolean;
  message: string;
};

type TripCreateResponse = {
  tripId: string;
  status: string;
  profit: number | string;
};

type ManualTripForm = {
  pickupAddress: string;
  dropoffAddress: string;
  departureAt: string;
  expectedRevenue: string;
  fuelPricePerLiter: string;
  crewHourlyCost: string;
  variableCost: string;
  licensePlate: string;
  employeeId: string;
};

type CityOption = {
  name: string;
  latitude: number;
  longitude: number;
};

type AddressSuggestion = {
  label: string;
  latitude: number;
  longitude: number;
};

type TripEstimate = {
  pickupLatitude: number;
  pickupLongitude: number;
  dropoffLatitude: number;
  dropoffLongitude: number;
  ambulanceId: string;
  estimatedDistanceKm: number;
  baseDurationMinutes: number;
  estimatedDurationMinutes: number;
  fuelCostPerKm: number;
  estimatedFuelCost: number;
  consumptionPer100Km: number;
  trafficLevel: string;
  trafficMultiplier: number;
  crewSize: number;
  provider: string;
};

type DispatchCandidate = {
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

type DispatchEvaluation = {
  recommendedAmbulance: DispatchCandidate | null;
  candidates: DispatchCandidate[];
  isProfitable: boolean;
};

type ProfitSimulation = {
  decision: string;
  marginRate: number | string;
  profit: number | string;
};

type Brief = {
  headline: string;
  topAction: string;
  risk: string;
  salesOpportunity: string;
};

type Prescriber = {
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

type SalesOpportunity = {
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

type Benchmark = {
  agency: string;
  revenue: number;
  profit: number;
  marginRate: number;
  utilization: number;
};

type ProfitAlert = {
  tripId: string;
  severity: string;
  profit: number;
  reason: string;
};

type AmbulanceLive = {
  id: string;
  label: string;
  latitude: number;
  longitude: number;
  status: string;
  zone: string;
};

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

const series = {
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
} satisfies Record<Period, { label: string; profit: number; revenue: number }[]>;

const defaultComparisons: ComparisonView[] = [
  { metric: "Profit", today: "1 612 EUR", week: "+12%", month: "+18.4%", year: "+21.9%" },
  { metric: "CA", today: "4 280 EUR", week: "+9.2%", month: "+11.3%", year: "+15.8%" },
  { metric: "Trajets non rentables", today: "6%", week: "-2.1 pts", month: "-3.2 pts", year: "-4.4 pts" }
];

const planFeatures: Record<string, string[]> = {
  BASIC: ["Gestion des courses", "Suivi GPS", "Dashboard simple"],
  STANDARD: ["Profit temps reel", "Statistiques avancees", "Optimisation des trajets", "Notifications intelligentes"],
  PREMIUM: ["IA predictive", "Automatisation des tournees", "API externe", "Reporting financier", "Multi-agences"]
};

const defaultOverview: Overview = {
  liveRevenue: 4280,
  liveProfit: 1612.4,
  activeTrips: 12,
  idleAmbulances: 3,
  bestZone: "Lyon Centre",
  salesModeMessage: "Augmenter la couverture entre 17h et 19h sur Lyon 3 pour capter +12% de marge."
};

const defaultPlans: Plan[] = [
  { code: "BASIC", price: 99, trialDays: 14 },
  { code: "STANDARD", price: 199, trialDays: 14, recommended: true },
  { code: "PREMIUM", price: 300, trialDays: 14 }
];

const defaultDispatch: DispatchEvaluation = {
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
};

const defaultSimulation: ProfitSimulation = {
  decision: "ACCEPTER",
  marginRate: 22.4,
  profit: 56.4
};

const defaultBrief: Brief = {
  headline: "Journee positive mais marge a proteger sur les trajets a vide.",
  topAction: "Pre-positionner une ambulance supplementaire sur Lyon Est entre 17h et 19h.",
  risk: "3 courses en dessous du seuil de marge de securite.",
  salesOpportunity: "La Clinique Saint-Jean peut generer +3200 EUR mensuels avec un contrat de nuit."
};

const defaultTripForm: ManualTripForm = {
  pickupAddress: "Gare de Lille Flandres, Lille",
  dropoffAddress: "Centre Hospitalier de Lens, Lens",
  departureAt: "2026-04-01T18:00",
  expectedRevenue: "72",
  fuelPricePerLiter: "1.92",
  crewHourlyCost: "58",
  variableCost: "6",
  licensePlate: "AB-123-CD",
  employeeId: "emp-lyon-01"
};

const cityCatalog: CityOption[] = [
  { name: "Lille", latitude: 50.62925, longitude: 3.057256 },
  { name: "Roubaix", latitude: 50.69421, longitude: 3.17456 },
  { name: "Tourcoing", latitude: 50.72391, longitude: 3.16117 },
  { name: "Lens", latitude: 50.43194, longitude: 2.83333 },
  { name: "Dunkerque", latitude: 51.03437, longitude: 2.37681 },
  { name: "Arras", latitude: 50.291, longitude: 2.77754 },
  { name: "Valenciennes", latitude: 50.35717, longitude: 3.52301 },
  { name: "Douai", latitude: 50.36757, longitude: 3.08056 },
  { name: "Lyon", latitude: 45.76404, longitude: 4.83566 },
  { name: "Villeurbanne", latitude: 45.77194, longitude: 4.89017 },
  { name: "Bron", latitude: 45.73375, longitude: 4.91303 }
];

const ambulanceFleet: Record<string, { ambulanceId: string; model: string; fuel: string; consumptionPer100Km: number; crewSize: number }> = {
  "AB-123-CD": { ambulanceId: "ambu-01", model: "Renault Master L2H2", fuel: "Diesel", consumptionPer100Km: 10.8, crewSize: 2 },
  "EF-456-GH": { ambulanceId: "ambu-02", model: "Peugeot Boxer", fuel: "Diesel", consumptionPer100Km: 11.4, crewSize: 2 },
  "IJ-789-KL": { ambulanceId: "ambu-03", model: "Mercedes Sprinter", fuel: "Diesel", consumptionPer100Km: 10.9, crewSize: 2 },
  "MN-321-OP": { ambulanceId: "ambu-04", model: "Fiat Ducato", fuel: "Diesel", consumptionPer100Km: 12.1, crewSize: 2 }
};

function toChartData(payload: TimeSeriesPayload) {
  return payload.labels.map((label, index) => ({
    label,
    profit: payload.profit[index],
    revenue: payload.revenue[index]
  }));
}

async function readJson<T>(input: Promise<Response>, fallback: T): Promise<T> {
  try {
    const response = await input;
    if (!response.ok) {
      return fallback;
    }
    return (await response.json()) as T;
  } catch {
    return fallback;
  }
}

function asArray<T>(value: unknown, fallback: T[]): T[] {
  return Array.isArray(value) ? (value as T[]) : fallback;
}

function asSeriesPayload(value: unknown, fallback: TimeSeriesPayload): TimeSeriesPayload {
  if (!value || typeof value !== "object") {
    return fallback;
  }

  const payload = value as Partial<TimeSeriesPayload>;
  if (!Array.isArray(payload.labels) || !Array.isArray(payload.profit) || !Array.isArray(payload.revenue)) {
    return fallback;
  }

  return {
    labels: payload.labels.map((item) => String(item)),
    profit: payload.profit.map((item) => Number(item) || 0),
    revenue: payload.revenue.map((item) => Number(item) || 0)
  };
}

function ChartTooltip({
  active,
  payload,
  label
}: {
  active?: boolean;
  payload?: Array<{ color?: string; name?: string; value?: string | number }>;
  label?: string;
}) {
  if (!active || !payload?.length) {
    return null;
  }

  return (
    <div className="chart-tooltip">
      <strong>{label}</strong>
      {payload.map((item) => (
        <div key={`${item.name}-${item.value}`} className="chart-tooltip-row">
          <span className="chart-tooltip-key">
            <i style={{ backgroundColor: item.color ?? "#38bdf8" }} />
            {item.name}
          </span>
          <b>{item.value}</b>
        </div>
      ))}
    </div>
  );
}

function ChartFrame({ children }: { children: ReactNode }) {
  return <div className="chart-frame">{children}</div>;
}

function SectionLead({ step, title, description }: { step: string; title: string; description: string }) {
  return (
    <div className="panel-head" style={{ gridColumn: "1 / -1" }}>
      <div>
        <small>{step}</small>
        <h2>{title}</h2>
        <p>{description}</p>
      </div>
    </div>
  );
}

function findCity(name: string) {
  return cityCatalog.find((city) => city.name.toLowerCase() === name.trim().toLowerCase()) ?? null;
}

function haversineKm(from: CityOption, to: CityOption) {
  const toRadians = (value: number) => (value * Math.PI) / 180;
  const earthRadiusKm = 6371;
  const dLat = toRadians(to.latitude - from.latitude);
  const dLon = toRadians(to.longitude - from.longitude);
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRadians(from.latitude)) * Math.cos(toRadians(to.latitude)) * Math.sin(dLon / 2) ** 2;
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return earthRadiusKm * c;
}

function inferCityFromAddress(address: string) {
  return cityCatalog.find((city) => address.toLowerCase().includes(city.name.toLowerCase())) ?? null;
}

function estimateTripFallback(form: ManualTripForm): TripEstimate | null {
  const pickupCity = inferCityFromAddress(form.pickupAddress);
  const dropoffCity = inferCityFromAddress(form.dropoffAddress);
  const vehicle = ambulanceFleet[form.licensePlate.toUpperCase()];
  if (!pickupCity || !dropoffCity || !vehicle) {
    return null;
  }

  const directDistance = haversineKm(pickupCity, dropoffCity);
  const roadFactor = pickupCity.name === dropoffCity.name ? 1.08 : 1.24;
  const estimatedDistanceKm = Number(Math.max(3, directDistance * roadFactor).toFixed(1));
  const averageUrbanSpeedKmH = 54;
  const baseDurationMinutes = Number(((estimatedDistanceKm / averageUrbanSpeedKmH) * 60 + 8).toFixed(1));
  const departureHour = Number(form.departureAt.slice(11, 13));
  const trafficMultiplier =
    departureHour >= 7 && departureHour < 9 ? 1.34 :
    departureHour >= 12 && departureHour < 14 ? 1.12 :
    departureHour >= 17 && departureHour < 20 ? 1.42 :
    departureHour >= 20 || departureHour < 6 ? 0.92 :
    1.0;
  const trafficLevel =
    trafficMultiplier >= 1.35 ? "Fort" :
    trafficMultiplier >= 1.1 ? "Modere" :
    trafficMultiplier < 1 ? "Fluide" :
    "Normal";
  const estimatedDurationMinutes = Number((baseDurationMinutes * trafficMultiplier).toFixed(1));
  const consumptionPer100Km = vehicle.consumptionPer100Km;
  const fuelPricePerLiter = Number(form.fuelPricePerLiter || "0");
  const estimatedFuelCost = Number(((estimatedDistanceKm * consumptionPer100Km) / 100 * fuelPricePerLiter).toFixed(2));
  const fuelCostPerKm = Number((estimatedFuelCost / Math.max(estimatedDistanceKm, 1)).toFixed(4));

  return {
    pickupLatitude: pickupCity.latitude,
    pickupLongitude: pickupCity.longitude,
    dropoffLatitude: dropoffCity.latitude,
    dropoffLongitude: dropoffCity.longitude,
    ambulanceId: vehicle.ambulanceId,
    estimatedDistanceKm,
    baseDurationMinutes,
    estimatedDurationMinutes,
    fuelCostPerKm,
    estimatedFuelCost,
    consumptionPer100Km,
    trafficLevel,
    trafficMultiplier,
    crewSize: vehicle.crewSize,
    provider: "fallback"
  };
}

export function Dashboard() {
  const [period, setPeriod] = useState<Period>("day");
  const [liveProfit, setLiveProfit] = useState(1612.4);
  const [overview, setOverview] = useState<Overview>(defaultOverview);
  const [remoteSeries, setRemoteSeries] = useState(series);
  const [remoteComparisons, setRemoteComparisons] = useState<ComparisonView[]>(defaultComparisons);
  const [pricing, setPricing] = useState<Plan[]>(defaultPlans);
  const [dispatch, setDispatch] = useState<DispatchEvaluation>(defaultDispatch);
  const [simulation, setSimulation] = useState<ProfitSimulation>(defaultSimulation);
  const [brief, setBrief] = useState<Brief>(defaultBrief);
  const [prescribers, setPrescribers] = useState<Prescriber[]>([]);
  const [opportunities, setOpportunities] = useState<SalesOpportunity[]>([]);
  const [benchmarks, setBenchmarks] = useState<Benchmark[]>([]);
  const [profitAlerts, setProfitAlerts] = useState<ProfitAlert[]>([]);
  const [ambulances, setAmbulances] = useState<AmbulanceLive[]>([]);
  const [checkoutPlan, setCheckoutPlan] = useState<string | null>(null);
  const [checkoutError, setCheckoutError] = useState<string | null>(null);
  const [checkoutSession, setCheckoutSession] = useState<CheckoutSessionStatus | null>(null);
  const [sepaAction, setSepaAction] = useState<"setup" | "activate" | null>(null);
  const [sepaMessage, setSepaMessage] = useState<string | null>(null);
  const [tripForm, setTripForm] = useState<ManualTripForm>(defaultTripForm);
  const [tripFormError, setTripFormError] = useState<string | null>(null);
  const [tripCreateResult, setTripCreateResult] = useState<TripCreateResponse | null>(null);
  const [tripAction, setTripAction] = useState<"analyze" | "create" | null>(null);
  const [tripEstimate, setTripEstimate] = useState<TripEstimate | null>(estimateTripFallback(defaultTripForm));
  const [tripEstimateStatus, setTripEstimateStatus] = useState<"idle" | "loading" | "ready" | "fallback" | "error">("idle");
  const [pickupSuggestions, setPickupSuggestions] = useState<AddressSuggestion[]>([]);
  const [dropoffSuggestions, setDropoffSuggestions] = useState<AddressSuggestion[]>([]);
  const { pickupAddress, dropoffAddress, departureAt, fuelPricePerLiter, licensePlate } = tripForm;

  useEffect(() => {
    const interval = window.setInterval(() => {
      setLiveProfit((value) => Number((value + (Math.random() * 14 - 4)).toFixed(2)));
    }, 2500);
    return () => window.clearInterval(interval);
  }, []);

  useEffect(() => {
    const vehicle = ambulanceFleet[licensePlate.toUpperCase()];
    const token = process.env.NEXT_PUBLIC_MAPBOX_TOKEN;
    const fallbackEstimate = estimateTripFallback(tripForm);

    if (!vehicle) {
      setTripEstimate(null);
      setTripEstimateStatus("error");
      return;
    }

    if (!pickupAddress.trim() || !dropoffAddress.trim()) {
      setTripEstimate(fallbackEstimate);
      setTripEstimateStatus(fallbackEstimate ? "fallback" : "idle");
      return;
    }

    if (!token) {
      setTripEstimate(fallbackEstimate);
      setTripEstimateStatus(fallbackEstimate ? "fallback" : "error");
      return;
    }

    const controller = new AbortController();

    const loadEstimate = async () => {
      setTripEstimateStatus("loading");

      const geocode = async (query: string) => {
        const url = new URL("https://api.mapbox.com/search/geocode/v6/forward");
        url.searchParams.set("q", query);
        url.searchParams.set("limit", "1");
        url.searchParams.set("language", "fr");
        url.searchParams.set("country", "FR");
        url.searchParams.set("access_token", token);

        const response = await fetch(url.toString(), { signal: controller.signal });
        if (!response.ok) {
          throw new Error("Geocodage indisponible.");
        }

        const payload = await response.json() as {
          features?: Array<{ geometry?: { coordinates?: [number, number] } }>;
        };
        const coordinates = payload.features?.[0]?.geometry?.coordinates;
        if (!coordinates) {
          throw new Error("Adresse non trouvee.");
        }
        return { longitude: coordinates[0], latitude: coordinates[1] };
      };

      try {
        const [pickup, dropoff] = await Promise.all([
          geocode(pickupAddress),
          geocode(dropoffAddress)
        ]);

        const routeUrl = new URL(
          `https://api.mapbox.com/directions/v5/mapbox/driving-traffic/${pickup.longitude},${pickup.latitude};${dropoff.longitude},${dropoff.latitude}`
        );
        routeUrl.searchParams.set("alternatives", "false");
        routeUrl.searchParams.set("geometries", "geojson");
        routeUrl.searchParams.set("overview", "full");
        routeUrl.searchParams.set("steps", "false");
        routeUrl.searchParams.set("depart_at", departureAt);
        routeUrl.searchParams.set("access_token", token);

        const routeResponse = await fetch(routeUrl.toString(), { signal: controller.signal });
        if (!routeResponse.ok) {
          throw new Error("Calcul d'itineraire indisponible.");
        }

        const routePayload = await routeResponse.json() as {
          routes?: Array<{ distance?: number; duration?: number; duration_typical?: number }>;
        };
        const route = routePayload.routes?.[0];
        if (!route?.distance || !route?.duration) {
          throw new Error("Itineraire introuvable.");
        }

        const estimatedDistanceKm = Number((route.distance / 1000).toFixed(1));
        const estimatedDurationMinutes = Number((route.duration / 60).toFixed(1));
        const typicalDurationMinutes = Number((((route.duration_typical ?? route.duration) as number) / 60).toFixed(1));
        const trafficMultiplier = Number((estimatedDurationMinutes / Math.max(typicalDurationMinutes, 1)).toFixed(2));
        const trafficLevel =
          trafficMultiplier >= 1.3 ? "Fort" :
          trafficMultiplier >= 1.1 ? "Modere" :
          trafficMultiplier < 0.95 ? "Fluide" :
          "Normal";
        const fuelPricePerLiterValue = Number(fuelPricePerLiter || "0");
        const estimatedFuelCost = Number((((estimatedDistanceKm * vehicle.consumptionPer100Km) / 100) * fuelPricePerLiterValue).toFixed(2));
        const fuelCostPerKm = Number((estimatedFuelCost / Math.max(estimatedDistanceKm, 1)).toFixed(4));

        setTripEstimate({
          pickupLatitude: pickup.latitude,
          pickupLongitude: pickup.longitude,
          dropoffLatitude: dropoff.latitude,
          dropoffLongitude: dropoff.longitude,
          ambulanceId: vehicle.ambulanceId,
          estimatedDistanceKm,
          baseDurationMinutes: typicalDurationMinutes,
          estimatedDurationMinutes,
          fuelCostPerKm,
          estimatedFuelCost,
          consumptionPer100Km: vehicle.consumptionPer100Km,
          trafficLevel,
          trafficMultiplier,
          crewSize: vehicle.crewSize,
          provider: "mapbox"
        });
        setTripEstimateStatus("ready");
      } catch {
        setTripEstimate(fallbackEstimate);
        setTripEstimateStatus(fallbackEstimate ? "fallback" : "error");
      }
    };

    void loadEstimate();

    return () => controller.abort();
  }, [departureAt, dropoffAddress, fuelPricePerLiter, licensePlate, pickupAddress, tripForm]);

  useEffect(() => {
    const token = process.env.NEXT_PUBLIC_MAPBOX_TOKEN;
    if (!token) {
      setPickupSuggestions([]);
      setDropoffSuggestions([]);
      return;
    }

    const controller = new AbortController();

    const loadSuggestions = async (
      query: string,
      setter: (value: AddressSuggestion[]) => void
    ) => {
      if (query.trim().length < 4) {
        setter([]);
        return;
      }

      const url = new URL("https://api.mapbox.com/search/geocode/v6/forward");
      url.searchParams.set("q", query);
      url.searchParams.set("autocomplete", "true");
      url.searchParams.set("limit", "5");
      url.searchParams.set("language", "fr");
      url.searchParams.set("country", "FR");
      url.searchParams.set("access_token", token);

      try {
        const response = await fetch(url.toString(), { signal: controller.signal });
        if (!response.ok) {
          setter([]);
          return;
        }

        const payload = await response.json() as {
          features?: Array<{
            properties?: { full_address?: string; name?: string };
            geometry?: { coordinates?: [number, number] };
          }>;
        };

        setter(
          (payload.features ?? []).map((feature) => ({
            label: feature.properties?.full_address ?? feature.properties?.name ?? "",
            longitude: feature.geometry?.coordinates?.[0] ?? 0,
            latitude: feature.geometry?.coordinates?.[1] ?? 0
          })).filter((item) => item.label)
        );
      } catch {
        setter([]);
      }
    };

    void loadSuggestions(pickupAddress, setPickupSuggestions);
    void loadSuggestions(dropoffAddress, setDropoffSuggestions);

    return () => controller.abort();
  }, [dropoffAddress, pickupAddress]);

  useEffect(() => {
    const baseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";

    const load = async () => {
      const emptySeries = { labels: [], profit: [], revenue: [] };

      const [
        overviewRes,
        comparisonsRes,
        plansRes,
        dayRes,
        weekRes,
        monthRes,
        yearRes,
        dispatchRes,
        simulationRes,
        briefRes,
        prescriberRes,
        opportunitiesRes,
        benchmarksRes,
        alertsRes
      ] = await Promise.all([
        readJson(fetch(`${baseUrl}/analytics/overview`), defaultOverview),
        readJson(fetch(`${baseUrl}/analytics/comparisons`), [] as RemoteComparison[]),
        readJson(fetch(`${baseUrl}/payments/plans`), defaultPlans),
        readJson(fetch(`${baseUrl}/analytics/timeseries?period=day`), emptySeries),
        readJson(fetch(`${baseUrl}/analytics/timeseries?period=week`), emptySeries),
        readJson(fetch(`${baseUrl}/analytics/timeseries?period=month`), emptySeries),
        readJson(fetch(`${baseUrl}/analytics/timeseries?period=year`), emptySeries),
        readJson(
          fetch(`${baseUrl}/trips/dispatch/evaluate`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              tenantId: "tenant-demo",
              pickupLatitude: 45.7605,
              pickupLongitude: 4.861,
              dropoffLatitude: 45.7485,
              dropoffLongitude: 4.8467,
              expectedRevenue: 72,
              fuelCostPerKm: 0.39,
              hourlyLaborCost: 58,
              variableCost: 6
            })
          }),
          defaultDispatch
        ),
        readJson(
          fetch(`${baseUrl}/trips/simulate/profit`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              expectedRevenue: 72,
              estimatedDistanceKm: 10.5,
              estimatedDurationMinutes: 15.2,
              fuelCostPerKm: 0.39,
              hourlyLaborCost: 58,
              variableCost: 6
            })
          }),
          defaultSimulation
        ),
        readJson(fetch(`${baseUrl}/analytics/daily-brief`), defaultBrief),
        readJson(fetch(`${baseUrl}/users/prescribers`), [] as Prescriber[]),
        readJson(fetch(`${baseUrl}/users/sales-opportunities`), [] as SalesOpportunity[]),
        readJson(fetch(`${baseUrl}/analytics/benchmarks`), [] as Benchmark[]),
        readJson(fetch(`${baseUrl}/notifications/profit-alerts`), [] as ProfitAlert[])
      ]);

      const safeOverview = overviewRes ?? defaultOverview;
      const safeComparisons = asArray<RemoteComparison>(comparisonsRes, []);

      setOverview(safeOverview);
      setLiveProfit(Number(safeOverview.liveProfit ?? defaultOverview.liveProfit));
      setRemoteComparisons(
        safeComparisons.length
          ? safeComparisons.map((item) => ({
              metric: String(item.metric ?? ""),
              today: item.today ?? "",
              week: String(item.vsWeekAvg ?? ""),
              month: String(item.vsMonthAvg ?? ""),
              year: String(item.vsYearAvg ?? "")
            }))
          : defaultComparisons
      );
      setPricing(asArray<Plan>(plansRes, defaultPlans));
      setRemoteSeries({
        day: toChartData(asSeriesPayload(dayRes, emptySeries)),
        week: toChartData(asSeriesPayload(weekRes, emptySeries)),
        month: toChartData(asSeriesPayload(monthRes, emptySeries)),
        year: toChartData(asSeriesPayload(yearRes, emptySeries))
      });
      setDispatch(dispatchRes ?? defaultDispatch);
      setSimulation(simulationRes ?? defaultSimulation);
      setBrief(briefRes ?? defaultBrief);
      setPrescribers(asArray<Prescriber>(prescriberRes, []));
      setOpportunities(asArray<SalesOpportunity>(opportunitiesRes, []));
      setBenchmarks(asArray<Benchmark>(benchmarksRes, []));
      setProfitAlerts(asArray<ProfitAlert>(alertsRes, []));
    };

    void load();
  }, []);

  useEffect(() => {
    const baseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";
    const params = new URLSearchParams(window.location.search);
    const sessionId = params.get("session_id");
    const checkoutStatus = params.get("checkout");
    const sepaStatus = params.get("sepa_setup");

    const loadCheckoutStatus = async () => {
      if (!sessionId) {
        return;
      }

      if (checkoutStatus === "success") {
        try {
          const response = await fetch(`${baseUrl}/payments/checkout/session?sessionId=${encodeURIComponent(sessionId)}`);
          if (!response.ok) {
            throw new Error("Le statut Stripe du checkout est indisponible.");
          }
          const payload = (await response.json()) as CheckoutSessionStatus;
          setCheckoutSession(payload);
          setSepaMessage(payload.nextStepMessage);
        } catch (error) {
          setCheckoutError(error instanceof Error ? error.message : "Le statut Stripe du checkout est indisponible.");
        }
      }

      if (sepaStatus === "success") {
        setSepaAction("activate");
        try {
          const response = await fetch(`${baseUrl}/payments/sepa/activate`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ sessionId })
          });
          if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "L'activation du mandat SEPA a echoue.");
          }
          const payload = (await response.json()) as SepaActivationResponse;
          setSepaMessage(payload.message);
          setCheckoutSession((current) => current ? {
            ...current,
            customerId: payload.customerId,
            subscriptionId: payload.subscriptionId,
            sepaMandateStatus: payload.sepaMandateStatus
          } : current);
        } catch (error) {
          setCheckoutError(error instanceof Error ? error.message : "L'activation du mandat SEPA a echoue.");
        } finally {
          setSepaAction(null);
        }
      }

      if (checkoutStatus === "canceled") {
        setCheckoutError("Le checkout Stripe a ete annule.");
      }

      if (sepaStatus === "canceled") {
        setCheckoutError("La configuration IBAN/SEPA a ete annulee.");
      }
    };

    void loadCheckoutStatus();
  }, []);

  useEffect(() => {
    const baseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";
    const stream = new EventSource(`${baseUrl}/ambulances/stream?tenantId=tenant-demo`);

    stream.addEventListener("fleet-snapshot", (event) => {
      const data = JSON.parse((event as MessageEvent).data) as AmbulanceLive[];
      setAmbulances(data);
    });

    stream.addEventListener("ambulance-location", (event) => {
      const data = JSON.parse((event as MessageEvent).data) as AmbulanceLive;
      setAmbulances((current) => {
        const next = current.filter((item) => item.id !== data.id);
        return [...next, data];
      });
    });

    stream.onerror = () => {
      stream.close();
    };

    return () => stream.close();
  }, []);

  const handleCheckout = async (planCode: string) => {
    const baseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";
    setCheckoutPlan(planCode);
    setCheckoutError(null);
    setSepaMessage(null);

    try {
      const response = await fetch(`${baseUrl}/payments/checkout`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          planCode,
          tenantId: "tenant-demo"
        })
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || "Le checkout Stripe a echoue.");
      }

      const payload = (await response.json()) as CheckoutResponse;
      if (!payload.stripeCheckoutUrl) {
        throw new Error("URL Stripe absente dans la reponse.");
      }

      window.location.href = payload.stripeCheckoutUrl;
    } catch (error) {
      const message = error instanceof Error ? error.message : "Le checkout Stripe a echoue.";
      setCheckoutError(message);
      setCheckoutPlan(null);
    }
  };

  const handleSepaSetup = async () => {
    const baseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";
    if (!checkoutSession?.customerId || !checkoutSession.subscriptionId) {
      setCheckoutError("Les identifiants Stripe du client sont manquants pour configurer l'IBAN/SEPA.");
      return;
    }

    setCheckoutError(null);
    setSepaMessage(null);
    setSepaAction("setup");

    try {
      const response = await fetch(`${baseUrl}/payments/sepa/setup`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          customerId: checkoutSession.customerId,
          subscriptionId: checkoutSession.subscriptionId
        })
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || "La preparation du mandat SEPA a echoue.");
      }

      const payload = (await response.json()) as SepaSetupResponse;
      if (!payload.stripeCheckoutUrl) {
        throw new Error("URL Stripe absente pour la configuration IBAN/SEPA.");
      }

      window.location.href = payload.stripeCheckoutUrl;
    } catch (error) {
      setCheckoutError(error instanceof Error ? error.message : "La preparation du mandat SEPA a echoue.");
      setSepaAction(null);
    }
  };

  const handleTripFieldChange = (field: keyof ManualTripForm, value: string) => {
    setTripForm((current) => ({ ...current, [field]: value }));
  };

  const buildDispatchPayload = () => ({
    tenantId: "tenant-demo",
    pickupLatitude: tripEstimate?.pickupLatitude,
    pickupLongitude: tripEstimate?.pickupLongitude,
    dropoffLatitude: tripEstimate?.dropoffLatitude,
    dropoffLongitude: tripEstimate?.dropoffLongitude,
    expectedRevenue: Number(tripForm.expectedRevenue),
    fuelCostPerKm: tripEstimate?.fuelCostPerKm,
    hourlyLaborCost: Number(tripForm.crewHourlyCost),
    variableCost: Number(tripForm.variableCost)
  });

  const buildSimulationPayload = () => ({
    expectedRevenue: Number(tripForm.expectedRevenue),
    estimatedDistanceKm: tripEstimate?.estimatedDistanceKm,
    estimatedDurationMinutes: tripEstimate?.estimatedDurationMinutes,
    fuelCostPerKm: tripEstimate?.fuelCostPerKm,
    hourlyLaborCost: Number(tripForm.crewHourlyCost),
    variableCost: Number(tripForm.variableCost)
  });

  const handleAnalyzeTrip = async () => {
    const baseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";
    setTripAction("analyze");
    setTripFormError(null);

    try {
      if (!tripEstimate) {
        throw new Error("Renseigne un point de depart et un point d'arrivee connus.");
      }

      const [dispatchResponse, simulationResponse] = await Promise.all([
        fetch(`${baseUrl}/trips/dispatch/evaluate`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(buildDispatchPayload())
        }),
        fetch(`${baseUrl}/trips/simulate/profit`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(buildSimulationPayload())
        })
      ]);

      if (!dispatchResponse.ok || !simulationResponse.ok) {
        throw new Error("L'analyse de course a echoue.");
      }

      setDispatch((await dispatchResponse.json()) as DispatchEvaluation);
      setSimulation((await simulationResponse.json()) as ProfitSimulation);
      setTripCreateResult(null);
    } catch (error) {
      setTripFormError(error instanceof Error ? error.message : "L'analyse de course a echoue.");
    } finally {
      setTripAction(null);
    }
  };

  const handleCreateTrip = async () => {
    const baseUrl = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";
    setTripAction("create");
    setTripFormError(null);

    try {
      if (!tripEstimate) {
        throw new Error("Renseigne un point de depart et un point d'arrivee connus.");
      }

      const response = await fetch(`${baseUrl}/trips`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          tenantId: "tenant-demo",
          ambulanceId: tripEstimate.ambulanceId,
          employeeId: tripForm.employeeId,
          revenue: Number(tripForm.expectedRevenue),
          distanceKm: tripEstimate.estimatedDistanceKm,
          durationMinutes: tripEstimate.estimatedDurationMinutes,
          fuelCostPerKm: tripEstimate.fuelCostPerKm,
          hourlyLaborCost: Number(tripForm.crewHourlyCost),
          variableCost: Number(tripForm.variableCost)
        })
      });

      if (!response.ok) {
        throw new Error("La creation de course a echoue.");
      }

      setTripCreateResult((await response.json()) as TripCreateResponse);
    } catch (error) {
      setTripFormError(error instanceof Error ? error.message : "La creation de course a echoue.");
    } finally {
      setTripAction(null);
    }
  };

  return (
    <main className="shell">
      <section className="topbar">
        <BrandLogo />
      </section>
      <section className="hero">
        <div>
          <span className="eyebrow">Essai, abonnement, operations, croissance</span>
          <h1>Transformer chaque course en marge, puis chaque marge en croissance multi-agences.</h1>
          <p>
            ProfitAmbu aligne le meme parcours du debut a la fin: activer l&apos;abonnement, qualifier une mission,
            la dispatcher, suivre sa rentabilite et convertir les bons resultats en croissance commerciale.
          </p>
          <div className="hero-actions">
            <button className="primary">Activer l&apos;essai et le paiement</button>
            <button className="secondary">Voir le parcours de marge</button>
          </div>
          <MobileAppCta />
        </div>
        <div className="hero-card">
          <p>Marge pilotee en direct</p>
          <strong>{liveProfit.toLocaleString("fr-FR")} EUR</strong>
          <span>De l&apos;abonnement jusqu&apos;a l&apos;execution terrain</span>
        </div>
      </section>

      <section className="stats-grid">
        <article className="stat-card">
          <span>CA live</span>
          <strong>{overview.liveRevenue.toLocaleString("fr-FR")} EUR</strong>
          <small>{overview.activeTrips} courses actives</small>
        </article>
        <article className="stat-card">
          <span>Profit par vehicule</span>
          <strong>134 EUR</strong>
          <small>ambu-01 mene la journee</small>
        </article>
        <article className="stat-card">
          <span>Zone la plus rentable</span>
          <strong>{overview.bestZone}</strong>
          <small>heatmap +22%</small>
        </article>
        <article className="stat-card alert">
          <span>Relais commercial prioritaire</span>
          <strong>Clinique Saint-Jean</strong>
          <small>{overview.salesModeMessage}</small>
        </article>
      </section>

      <section className="pricing">
        <div className="pricing-head">
          <small>Etape 1</small>
          <h2>Activer l'abonnement</h2>
          <p>L&apos;entree se fait par carte bancaire, puis les renouvellements sont prepares en IBAN/SEPA pour le B2B.</p>
          {checkoutError ? <small className="payment-error">{checkoutError}</small> : null}
          {sepaMessage ? <small>{sepaMessage}</small> : null}
        </div>
        {checkoutSession ? (
          <article className="comparison-card">
            <h2>Paiement recurrent B2B</h2>
            <p>
              Le premier engagement valide l&apos;abonnement par carte. Juste apres, le client enregistre son IBAN pour
              basculer les echeances suivantes en SEPA.
            </p>
            <div className="comparison-table">
              <div className="comparison-row">
                <span>Plan</span>
                <strong>{checkoutSession.planCode ?? "-"}</strong>
                <em>Checkout</em>
                <em>{checkoutSession.checkoutStatus || "-"}</em>
                <em>{checkoutSession.paymentStatus || "-"}</em>
              </div>
              <div className="comparison-row">
                <span>Mandat IBAN/SEPA</span>
                <strong>
                  {checkoutSession.sepaMandateStatus === "active"
                    ? "Actif"
                    : checkoutSession.sepaMandateStatus === "pending_first_card_payment"
                      ? "En attente apres 1er paiement carte"
                      : "A configurer"}
                </strong>
                <em>Mode</em>
                <em>Carte puis SEPA</em>
                <em>Client Stripe pret</em>
              </div>
            </div>
            {checkoutSession.sepaMandateStatus !== "active" ? (
              <button onClick={() => void handleSepaSetup()} disabled={sepaAction !== null}>
                {sepaAction === "setup"
                  ? "Redirection SEPA..."
                  : sepaAction === "activate"
                    ? "Activation du mandat..."
                    : "Configurer l'IBAN pour les renouvellements"}
              </button>
            ) : null}
          </article>
        ) : null}
        <div className="pricing-grid">
          {pricing.map((plan) => (
            <article key={plan.code} className={plan.recommended ? "price-card featured" : "price-card"}>
              <div className="price-top">
                <span>{plan.code}</span>
                {plan.recommended ? <b>Recommande</b> : null}
              </div>
              <strong>{plan.price} EUR/mois</strong>
              {(planFeatures[plan.code] ?? []).map((feature) => (
                <p key={feature}>{feature}</p>
              ))}
              <button onClick={() => void handleCheckout(plan.code)} disabled={checkoutPlan === plan.code}>
                {checkoutPlan === plan.code
                  ? "Redirection Stripe..."
                  : plan.code === "PREMIUM"
                    ? "Activer Premium"
                    : "Activer ce plan"}
              </button>
            </article>
          ))}
        </div>
      </section>

      <section className="panel two-columns">
        <SectionLead
          step="Etape 2"
          title="Qualifier une mission avant affectation"
          description="Saisir la course, calculer la marge, puis decider si elle doit partir et avec quelle ambulance."
        />
        <article className="comparison-card trip-form-card">
          <h2>Saisir la mission a qualifier</h2>
          <p>Le patron ou le dispatcher renseigne la mission pour estimer la marge avant toute affectation.</p>
          <div className="trip-form-grid">
            <label>
              <span>Point de depart</span>
              <input list="pickup-address-options" value={tripForm.pickupAddress} onChange={(event) => handleTripFieldChange("pickupAddress", event.target.value)} placeholder="Ex: 12 rue Nationale, Lille" />
            </label>
            <label>
              <span>Point d&apos;arrivee</span>
              <input list="dropoff-address-options" value={tripForm.dropoffAddress} onChange={(event) => handleTripFieldChange("dropoffAddress", event.target.value)} placeholder="Ex: Centre hospitalier, Lens" />
            </label>
            <label>
              <span>Depart prevu</span>
              <input type="datetime-local" value={tripForm.departureAt} onChange={(event) => handleTripFieldChange("departureAt", event.target.value)} />
            </label>
            <label>
              <span>Revenu attendu EUR</span>
              <input value={tripForm.expectedRevenue} onChange={(event) => handleTripFieldChange("expectedRevenue", event.target.value)} />
            </label>
            <label>
              <span>Prix carburant au litre</span>
              <input value={tripForm.fuelPricePerLiter} onChange={(event) => handleTripFieldChange("fuelPricePerLiter", event.target.value)} />
            </label>
            <label>
              <span>Cout horaire equipage x2</span>
              <input value={tripForm.crewHourlyCost} onChange={(event) => handleTripFieldChange("crewHourlyCost", event.target.value)} />
            </label>
            <label>
              <span>Cout variable</span>
              <input value={tripForm.variableCost} onChange={(event) => handleTripFieldChange("variableCost", event.target.value)} />
            </label>
            <label>
              <span>Plaque ambulance</span>
              <input list="fleet-options" value={tripForm.licensePlate} onChange={(event) => handleTripFieldChange("licensePlate", event.target.value.toUpperCase())} placeholder="Ex: AB-123-CD" />
            </label>
            <label>
              <span>Employe</span>
              <input value={tripForm.employeeId} onChange={(event) => handleTripFieldChange("employeeId", event.target.value)} />
            </label>
          </div>
          <datalist id="pickup-address-options">
            {pickupSuggestions.map((suggestion) => (
              <option key={suggestion.label} value={suggestion.label} />
            ))}
          </datalist>
          <datalist id="dropoff-address-options">
            {dropoffSuggestions.map((suggestion) => (
              <option key={suggestion.label} value={suggestion.label} />
            ))}
          </datalist>
          <datalist id="fleet-options">
            {Object.entries(ambulanceFleet).map(([plate, vehicle]) => (
              <option key={plate} value={plate}>{`${plate} - ${vehicle.model}`}</option>
            ))}
          </datalist>
          <div className="trip-estimate-strip">
            <div>
              <span>Distance type Michelin</span>
              <strong>{tripEstimate ? `${tripEstimate.estimatedDistanceKm} km` : "-"}</strong>
            </div>
            <div>
              <span>Duree estimee</span>
              <strong>{tripEstimate ? `${tripEstimate.estimatedDurationMinutes} min` : "-"}</strong>
            </div>
            <div>
              <span>Conso ambulance</span>
              <strong>{tripEstimate ? `${tripEstimate.consumptionPer100Km} L/100` : "-"}</strong>
            </div>
            <div>
              <span>Cout carburant auto</span>
              <strong>{tripEstimate ? `${tripEstimate.estimatedFuelCost} EUR` : "-"}</strong>
            </div>
            <div>
              <span>Trafic prevu</span>
              <strong>{tripEstimate ? `${tripEstimate.trafficLevel} x${tripEstimate.trafficMultiplier}` : "-"}</strong>
            </div>
            <div>
              <span>Equipage retenu</span>
              <strong>{tripEstimate ? `${tripEstimate.crewSize} personnes` : "-"}</strong>
            </div>
            <div>
              <span>Vehicule</span>
              <strong>{tripEstimate ? ambulanceFleet[tripForm.licensePlate.toUpperCase()]?.model ?? "-" : "-"}</strong>
            </div>
            <div>
              <span>Duree hors trafic</span>
              <strong>{tripEstimate ? `${tripEstimate.baseDurationMinutes} min` : "-"}</strong>
            </div>
            <div>
              <span>Source estimation</span>
              <strong>
                {tripEstimateStatus === "loading"
                  ? "Calcul..."
                  : tripEstimate
                    ? tripEstimate.provider === "mapbox"
                      ? "Mapbox trafic"
                      : "Estimation locale"
                    : "-"}
              </strong>
            </div>
          </div>
          <div className="trip-form-actions">
            <button className="secondary" onClick={() => void handleAnalyzeTrip()} disabled={tripAction !== null}>
              {tripAction === "analyze" ? "Qualification..." : "Qualifier la mission"}
            </button>
            <button className="primary" onClick={() => void handleCreateTrip()} disabled={tripAction !== null}>
              {tripAction === "create" ? "Creation..." : "Valider et creer la mission"}
            </button>
          </div>
          {tripFormError ? <small className="payment-error">{tripFormError}</small> : null}
        </article>
        <article className="comparison-card">
          <h2>Decision pre-dispatch</h2>
          <div className="comparison-table">
            <div className="comparison-row">
              <span>Ambulance proposee</span>
              <strong>{dispatch.recommendedAmbulance?.label ?? "Aucune"}</strong>
              <em>{dispatch.recommendedAmbulance?.zone ?? "-"}</em>
              <em>{dispatch.recommendedAmbulance?.etaMinutes ?? "-"} min</em>
              <em>{dispatch.recommendedAmbulance?.estimatedProfit ?? "-"} EUR</em>
            </div>
            <div className="comparison-row">
              <span>Decision</span>
              <strong>{simulation.decision}</strong>
              <em>Marge</em>
              <em>{simulation.marginRate}%</em>
              <em>{simulation.profit} EUR</em>
            </div>
            <div className="comparison-row">
              <span>Creation backend</span>
              <strong>{tripCreateResult?.tripId ?? "Pas encore creee"}</strong>
              <em>{tripCreateResult?.status ?? "-"}</em>
              <em>Profit</em>
              <em>{tripCreateResult?.profit ?? "-"}</em>
            </div>
          </div>
          <p>La mission passe de la qualification a la creation seulement si la marge et l&apos;affectation restent coherentes.</p>
        </article>
      </section>

      <section className="panel">
        <div className="panel-head">
          <div>
            <small>Etape 3</small>
            <h2>Lire la performance apres execution</h2>
            <p>Basculer entre jour, semaine, mois et annee pour relier les courses executees aux tendances de marge.</p>
          </div>
          <div className="tabs">
            {(["day", "week", "month", "year"] as Period[]).map((value) => (
              <button
                key={value}
                className={period === value ? "tab active" : "tab"}
                onClick={() => setPeriod(value)}
              >
                {value === "day" ? "Jour" : value === "week" ? "Semaine" : value === "month" ? "Mois" : "Annee"}
              </button>
            ))}
          </div>
        </div>
        <div className="chart-grid">
          <article className="chart-card">
            <h3>Evolution de la marge</h3>
            <ChartFrame>
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={remoteSeries[period]} margin={{ top: 16, right: 16, bottom: 8, left: 0 }}>
                  <defs>
                    <linearGradient id="profitFill" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#16a34a" stopOpacity={0.55} />
                      <stop offset="95%" stopColor="#16a34a" stopOpacity={0.05} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="#2a3348" />
                  <XAxis dataKey="label" stroke="#94a3b8" tickLine={false} axisLine={false} />
                  <YAxis stroke="#94a3b8" tickLine={false} axisLine={false} />
                  <Tooltip content={<ChartTooltip />} cursor={{ stroke: "#38bdf8", strokeOpacity: 0.25 }} />
                  <Area
                    type="monotone"
                    dataKey="profit"
                    stroke="#22c55e"
                    strokeWidth={3}
                    fill="url(#profitFill)"
                    activeDot={{ r: 5, fill: "#22c55e", stroke: "#e5eefc", strokeWidth: 2 }}
                  />
                </AreaChart>
              </ResponsiveContainer>
            </ChartFrame>
          </article>
          <article className="chart-card">
            <h3>CA compare a la marge</h3>
            <ChartFrame>
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={remoteSeries[period]} margin={{ top: 16, right: 16, bottom: 8, left: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#2a3348" />
                  <XAxis dataKey="label" stroke="#94a3b8" tickLine={false} axisLine={false} />
                  <YAxis stroke="#94a3b8" tickLine={false} axisLine={false} />
                  <Tooltip content={<ChartTooltip />} cursor={{ stroke: "#38bdf8", strokeOpacity: 0.25 }} />
                  <Line
                    type="monotone"
                    dataKey="revenue"
                    stroke="#f97316"
                    strokeWidth={3}
                    dot={{ r: 3, fill: "#f97316" }}
                    activeDot={{ r: 5, fill: "#f97316", stroke: "#e5eefc", strokeWidth: 2 }}
                  />
                  <Line
                    type="monotone"
                    dataKey="profit"
                    stroke="#38bdf8"
                    strokeWidth={3}
                    dot={{ r: 3, fill: "#38bdf8" }}
                    activeDot={{ r: 5, fill: "#38bdf8", stroke: "#e5eefc", strokeWidth: 2 }}
                  />
                </LineChart>
              </ResponsiveContainer>
            </ChartFrame>
          </article>
        </div>
      </section>

      <section className="panel two-columns">
        <SectionLead
          step="Etape 3 bis"
          title="Comparer ce qui a ete execute"
          description="Lire les ecarts jour, semaine, mois et annee pour confirmer que les decisions prises tiennent dans le temps."
        />
        <article className="chart-card">
          <h2>Comparatifs de performance</h2>
          <ChartFrame>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart
                data={remoteComparisons.map((item) => ({
                  name: item.metric,
                  score: Number.parseFloat(String(item.week ?? "").replace("%", "").replace("+", "").replace(" pts", "")) || 0
                }))}
                margin={{ top: 16, right: 16, bottom: 8, left: 0 }}
              >
                <CartesianGrid strokeDasharray="3 3" stroke="#2a3348" />
                <XAxis dataKey="name" stroke="#94a3b8" tickLine={false} axisLine={false} />
                <YAxis stroke="#94a3b8" tickLine={false} axisLine={false} />
                <Tooltip content={<ChartTooltip />} cursor={{ fill: "rgba(56, 189, 248, 0.08)" }} />
                <Bar dataKey="score" fill="#38bdf8" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </ChartFrame>
        </article>
        <article className="comparison-card">
          <h2>Lecture des ecarts temporels</h2>
          <div className="comparison-table">
            {remoteComparisons.map((item) => (
              <div key={item.metric} className="comparison-row">
                <span>{item.metric}</span>
                <strong>{item.today}</strong>
                <em>{item.week}</em>
                <em>{item.month}</em>
                <em>{item.year}</em>
              </div>
            ))}
          </div>
        </article>
      </section>

      <section className="panel two-columns">
        <SectionLead
          step="Etape 4"
          title="Piloter le terrain en direct"
          description="Observer la flotte, confirmer la recommandation pre-dispatch et traiter les risques terrain."
        />
        <article className="map-card">
          <h2>Vue flotte et missions en direct</h2>
          <OperationsMap ambulances={ambulances} dispatchCandidate={dispatch.recommendedAmbulance} />
        </article>
        <article className="insights-card">
          <h2>Recommendation terrain avant depart</h2>
          {dispatch.recommendedAmbulance ? (
            <div className="dispatch-card">
              <strong>{dispatch.recommendedAmbulance.label}</strong>
              <p>Zone: {dispatch.recommendedAmbulance.zone}</p>
              <p>ETA estimee: {dispatch.recommendedAmbulance.etaMinutes} min</p>
              <p>Distance totale: {dispatch.recommendedAmbulance.totalDistanceKm} km</p>
              <p>Profit estime: {dispatch.recommendedAmbulance.estimatedProfit} EUR</p>
              <p>Score dispatch: {dispatch.recommendedAmbulance.dispatchScore}/100</p>
              <p>Routing provider: {dispatch.recommendedAmbulance.routeProvider}</p>
              <p>{dispatch.isProfitable ? "Mission defendable avant envoi terrain." : "Mission a risque avant envoi terrain."}</p>
            </div>
          ) : null}
          <ul>
            <li>Si une mission passe sous 15% de marge, une reaffectation est proposee.</li>
            <li>Si une ambulance reste inactive trop longtemps, le dispatcher est relance.</li>
            <li>Si le trafic grimpe entre 17h et 19h, un repositionnement est recommande.</li>
            <li>Si la demande sature, l&apos;upsell vers l&apos;offre superieure est declenche.</li>
          </ul>
        </article>
      </section>

      <section className="panel two-columns">
        <SectionLead
          step="Etape 5"
          title="Arbitrer la rentabilite"
          description="Transformer les signaux operationnels en decisions de marge, puis remonter les alertes a traiter."
        />
        <article className="comparison-card">
          <h2>Decision de marge finale</h2>
          <div className="comparison-table">
            <div className="comparison-row">
              <span>Decision</span>
              <strong>{simulation.decision}</strong>
              <em>Marge</em>
              <em>{simulation.marginRate}%</em>
              <em>{simulation.profit} EUR</em>
            </div>
          </div>
          <p>{brief.headline}</p>
          <p>{brief.topAction}</p>
        </article>
        <article className="comparison-card">
          <h2>Alertes marge et correction</h2>
          <div className="comparison-table">
            {profitAlerts.map((alert) => (
              <div key={alert.tripId} className="comparison-row">
                <span>{alert.tripId}</span>
                <strong>{alert.profit} EUR</strong>
                <em>{alert.severity}</em>
                <em>{alert.reason}</em>
                <em>Action</em>
              </div>
            ))}
          </div>
        </article>
      </section>

      <section className="panel two-columns">
        <SectionLead
          step="Etape 6"
          title="Convertir la performance en croissance"
          description="Suivre les prescripteurs, les opportunites et le benchmark pour relier l'operationnel au commercial."
        />
        <article className="comparison-card">
          <h2>Prescripteurs qui alimentent le pipeline</h2>
          <div className="comparison-table">
            {prescribers.map((item) => (
              <div key={item.id} className="comparison-row">
                <span>{item.name}</span>
                <strong>{item.monthlyProfit} EUR</strong>
                <em>{item.monthlyRevenue} EUR</em>
                <em>{item.missions} missions</em>
                <em>{item.status ?? item.trend}</em>
                <em>{item.contactName ?? item.trend}</em>
                <em>{item.nextAction ?? item.trend}</em>
              </div>
            ))}
          </div>
        </article>
        <article className="comparison-card">
          <h2>Opportunites a convertir</h2>
          <div className="comparison-table">
            {opportunities.map((item) => (
              <div key={item.id ?? item.account} className="comparison-row">
                <span>{item.account}</span>
                <strong>{item.impact}</strong>
                <em>{item.action}</em>
                <em>{item.nextStep ?? brief.salesOpportunity}</em>
                <em>{item.stage ?? "Priorite haute"}</em>
              </div>
            ))}
          </div>
        </article>
      </section>

      <section className="panel">
        <div className="panel-head">
          <div>
            <small>Etape 7</small>
            <h2>Consolider au niveau multi-agences</h2>
            <p>{brief.risk}</p>
          </div>
        </div>
        <div className="comparison-table">
          {benchmarks.map((item) => (
            <div key={item.agency} className="comparison-row">
              <span>{item.agency}</span>
              <strong>{item.profit} EUR</strong>
              <em>{item.revenue} EUR</em>
              <em>{item.marginRate}% marge</em>
              <em>{item.utilization}% utilisation</em>
            </div>
          ))}
        </div>
      </section>

    </main>
  );
}
