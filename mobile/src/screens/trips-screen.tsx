import { DashboardSnapshot } from "../types";
import { TripsSections } from "../components/dashboard-shared";

export function TripsScreen({ snapshot }: { snapshot: DashboardSnapshot }) {
  return <TripsSections snapshot={snapshot} />;
}
