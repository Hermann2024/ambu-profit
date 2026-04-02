import { DashboardSnapshot, Period } from "../types";
import { HomeSections } from "../components/dashboard-shared";

export function HomeScreen({
  snapshot,
  period,
  onPeriodChange
}: {
  snapshot: DashboardSnapshot;
  period: Period;
  onPeriodChange: (nextPeriod: Period) => void;
}) {
  return <HomeSections snapshot={snapshot} period={period} onPeriodChange={onPeriodChange} />;
}
