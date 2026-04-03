import { Plan } from "../types";
import { apiJson } from "./api-client";

export type CheckoutResult = {
  stripeCheckoutUrl: string;
  sessionId?: string;
  planCode?: string;
};

export async function loadPlans(accessToken: string) {
  return apiJson<Plan[]>("/payments/plans", { accessToken });
}

export async function requestCheckout(planCode: string, accessToken: string) {
  return apiJson<CheckoutResult>("/payments/checkout", {
    method: "POST",
    accessToken,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ planCode })
  });
}
