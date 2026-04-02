import { DispatchEvaluation, ProfitSimulation } from "../types";
import { apiJson } from "./api-client";
import { AuthSession } from "./auth-service";

const defaultDispatchPayload = {
  pickupLatitude: 45.7605,
  pickupLongitude: 4.861,
  dropoffLatitude: 45.7485,
  dropoffLongitude: 4.8467,
  expectedRevenue: 72,
  fuelCostPerKm: 0.39,
  hourlyLaborCost: 28,
  variableCost: 6
};

const defaultSimulationPayload = {
  expectedRevenue: 72,
  estimatedDistanceKm: 10.5,
  estimatedDurationMinutes: 15.2,
  fuelCostPerKm: 0.39,
  hourlyLaborCost: 28,
  variableCost: 6
};

export async function evaluateDispatch(session: AuthSession) {
  return apiJson<DispatchEvaluation>("/trips/dispatch/evaluate", {
    method: "POST",
    accessToken: session.accessToken,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      tenantId: session.tenantId,
      ...defaultDispatchPayload
    })
  });
}

export async function simulateProfit(session: AuthSession) {
  return apiJson<ProfitSimulation>("/trips/simulate/profit", {
    method: "POST",
    accessToken: session.accessToken,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(defaultSimulationPayload)
  });
}
