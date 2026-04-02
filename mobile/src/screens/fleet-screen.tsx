import { DashboardSnapshot } from "../types";
import { FleetSections } from "../components/dashboard-shared";

export function FleetScreen({ snapshot }: { snapshot: DashboardSnapshot }) {
  return <FleetSections snapshot={snapshot} />;
}
