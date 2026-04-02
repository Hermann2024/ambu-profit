import { DashboardSnapshot, Plan } from "../types";
import { PaymentsSections } from "../components/dashboard-shared";

export function PaymentsScreen({
  snapshot,
  checkoutPlan,
  onCheckout
}: {
  snapshot: DashboardSnapshot;
  checkoutPlan: string | null;
  onCheckout: (plan: Plan) => void;
}) {
  return <PaymentsSections snapshot={snapshot} checkoutPlan={checkoutPlan} onCheckout={onCheckout} />;
}
