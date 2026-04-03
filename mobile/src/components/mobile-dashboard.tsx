import { RefreshControl, ScrollView, Text, View } from "react-native";
import { uiStyles } from "./ui";
import { AuthSession } from "../services/auth-service";
import { DashboardSnapshot, Period, Plan } from "../types";
import { HeroHeader } from "./dashboard-shared";
import { TopNav } from "./ui";
import { HomeScreen } from "../screens/home-screen";
import { TripsScreen } from "../screens/trips-screen";
import { FleetScreen } from "../screens/fleet-screen";
import { PaymentsScreen } from "../screens/payments-screen";

type MobileScreen = "home" | "trips" | "fleet" | "payments";

const screens: Array<{ key: MobileScreen; label: string }> = [
  { key: "home", label: "Accueil" },
  { key: "trips", label: "Missions" },
  { key: "fleet", label: "Flotte" },
  { key: "payments", label: "Paiement" }
];

export function MobileDashboard({
  snapshot,
  session,
  period,
  loading,
  refreshing,
  statusMessage,
  checkoutPlan,
  onPeriodChange,
  onRefresh,
  onCheckout,
  onLogout
}: {
  snapshot: DashboardSnapshot;
  session: AuthSession;
  period: Period;
  loading: boolean;
  refreshing: boolean;
  statusMessage: string | null;
  checkoutPlan: string | null;
  onPeriodChange: (nextPeriod: Period) => void;
  onRefresh: () => void;
  onCheckout: (plan: Plan) => void;
  onLogout: () => void;
}) {
  const [screen, setScreen] = React.useState<MobileScreen>("home");
  const sharedHeader = (
    <>
      <HeroHeader snapshot={snapshot} session={session} onLogout={onLogout} />
      {statusMessage ? (
        <View style={uiStyles.statusBanner}>
          <Text style={uiStyles.statusText}>{statusMessage}</Text>
        </View>
      ) : null}
    </>
  );

  return (
    <ScreenScroll refreshing={refreshing} onRefresh={onRefresh}>
      {sharedHeader}
      <TopNav value={screen} items={screens} onChange={setScreen} />
      {screen === "home" ? <HomeScreen snapshot={snapshot} period={period} onPeriodChange={onPeriodChange} /> : null}
      {screen === "trips" ? <TripsScreen snapshot={snapshot} /> : null}
      {screen === "fleet" ? <FleetScreen snapshot={snapshot} /> : null}
      {screen === "payments" ? <PaymentsScreen snapshot={snapshot} checkoutPlan={checkoutPlan} onCheckout={onCheckout} /> : null}
      {loading ? (
        <View style={uiStyles.loadingBlock}>
          <Text style={uiStyles.loadingText}>Chargement de la vue mobile...</Text>
        </View>
      ) : null}
    </ScreenScroll>
  );
}

function ScreenScroll({
  refreshing,
  onRefresh,
  children
}: {
  refreshing: boolean;
  onRefresh: () => void;
  children: React.ReactNode;
}) {
  return (
    <ScrollView
      style={uiStyles.screen}
      contentContainerStyle={uiStyles.content}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor="#ffffff" />}
    >
      {children}
    </ScrollView>
  );
}

import * as React from "react";
