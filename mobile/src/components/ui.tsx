import { LinearGradient } from "expo-linear-gradient";
import { type ReactNode } from "react";
import { Pressable, StyleSheet, Text, View } from "react-native";

export function AppHero({
  title,
  subtitle,
  children
}: {
  title: string;
  subtitle: string;
  children?: ReactNode;
}) {
  return (
    <LinearGradient colors={["#0c2f84", "#081842"]} style={styles.heroCard}>
      <Text style={styles.eyebrow}>Application mobile iOS et Android</Text>
      <Text style={styles.heroTitle}>{title}</Text>
      <Text style={styles.heroSubtitle}>{subtitle}</Text>
      {children}
    </LinearGradient>
  );
}

export function SectionCard({ title, children }: { title: string; children: ReactNode }) {
  return (
    <View style={styles.sectionCard}>
      <Text style={styles.sectionTitle}>{title}</Text>
      {children}
    </View>
  );
}

export function MetricCard({ label, value, tone }: { label: string; value: string; tone: "green" | "blue" | "amber" }) {
  return (
    <View style={[styles.metricCard, tone === "green" ? styles.metricGreen : tone === "blue" ? styles.metricBlue : styles.metricAmber]}>
      <Text style={styles.metricLabel}>{label}</Text>
      <Text style={styles.metricValue}>{value}</Text>
    </View>
  );
}

export function InfoLine({ label, value }: { label: string; value: string }) {
  return (
    <View style={styles.infoLine}>
      <Text style={styles.infoLabel}>{label}</Text>
      <Text style={styles.infoValue}>{value}</Text>
    </View>
  );
}

export function MobileTabs<T extends string>({
  value,
  items,
  onChange
}: {
  value: T;
  items: ReadonlyArray<{ key: T; label: string }>;
  onChange: (nextValue: T) => void;
}) {
  return (
    <View style={styles.tabsRow}>
      {items.map((item) => (
        <Pressable
          key={item.key}
          onPress={() => onChange(item.key)}
          style={[styles.tab, item.key === value ? styles.tabActive : null]}
        >
          <Text style={[styles.tabText, item.key === value ? styles.tabTextActive : null]}>{item.label}</Text>
        </Pressable>
      ))}
    </View>
  );
}

export function TopNav<T extends string>({
  value,
  items,
  onChange
}: {
  value: T;
  items: ReadonlyArray<{ key: T; label: string }>;
  onChange: (nextValue: T) => void;
}) {
  return (
    <View style={styles.topNav}>
      {items.map((item) => (
        <Pressable
          key={item.key}
          onPress={() => onChange(item.key)}
          style={[styles.topNavItem, item.key === value ? styles.topNavItemActive : null]}
        >
          <Text style={[styles.topNavText, item.key === value ? styles.topNavTextActive : null]}>{item.label}</Text>
        </Pressable>
      ))}
    </View>
  );
}

export const uiStyles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: "#061127"
  },
  screen: {
    flex: 1,
    backgroundColor: "#061127"
  },
  content: {
    padding: 18,
    paddingBottom: 40,
    gap: 16
  },
  statusBanner: {
    paddingHorizontal: 14,
    paddingVertical: 12,
    borderRadius: 18,
    backgroundColor: "rgba(36, 182, 255, 0.12)",
    borderWidth: 1,
    borderColor: "rgba(36, 182, 255, 0.18)"
  },
  statusText: {
    color: "#bfeaff",
    fontSize: 13
  },
  rowCard: {
    padding: 14,
    borderRadius: 18,
    backgroundColor: "rgba(255,255,255,0.04)",
    gap: 4
  },
  rowTitle: {
    color: "#ffffff",
    fontSize: 15,
    fontWeight: "700"
  },
  rowValue: {
    color: "#bdeaff",
    fontSize: 14,
    fontWeight: "600"
  },
  rowMeta: {
    color: "#8da6c8",
    fontSize: 12
  },
  loadingBlock: {
    alignItems: "center",
    gap: 10,
    paddingVertical: 8
  },
  loadingText: {
    color: "#8ca7ca"
  }
});

const styles = StyleSheet.create({
  heroCard: {
    borderRadius: 28,
    padding: 20,
    gap: 12
  },
  eyebrow: {
    color: "#9fcbff",
    fontSize: 12,
    fontWeight: "700",
    textTransform: "uppercase",
    letterSpacing: 0.8
  },
  heroTitle: {
    color: "#ffffff",
    fontSize: 28,
    fontWeight: "800"
  },
  heroSubtitle: {
    color: "#d9e7ff",
    fontSize: 14,
    lineHeight: 20
  },
  sectionCard: {
    borderRadius: 24,
    padding: 18,
    backgroundColor: "#0a1731",
    borderWidth: 1,
    borderColor: "rgba(149, 178, 218, 0.16)",
    gap: 14
  },
  sectionTitle: {
    color: "#ffffff",
    fontSize: 18,
    fontWeight: "800"
  },
  metricCard: {
    borderRadius: 22,
    padding: 18,
    borderWidth: 1
  },
  metricGreen: {
    backgroundColor: "rgba(125, 255, 148, 0.12)",
    borderColor: "rgba(125, 255, 148, 0.2)"
  },
  metricBlue: {
    backgroundColor: "rgba(36, 182, 255, 0.12)",
    borderColor: "rgba(36, 182, 255, 0.2)"
  },
  metricAmber: {
    backgroundColor: "rgba(255, 183, 94, 0.12)",
    borderColor: "rgba(255, 183, 94, 0.2)"
  },
  metricLabel: {
    color: "#9fb8dc",
    fontSize: 13
  },
  metricValue: {
    color: "#ffffff",
    fontSize: 24,
    fontWeight: "800",
    marginTop: 8
  },
  infoLine: {
    gap: 4
  },
  infoLabel: {
    color: "#8ca7ca",
    fontSize: 12,
    textTransform: "uppercase",
    letterSpacing: 0.8
  },
  infoValue: {
    color: "#e7f1ff",
    fontSize: 14,
    lineHeight: 20
  },
  tabsRow: {
    flexDirection: "row",
    gap: 8,
    flexWrap: "wrap"
  },
  tab: {
    paddingHorizontal: 12,
    paddingVertical: 10,
    borderRadius: 999,
    backgroundColor: "rgba(255,255,255,0.06)"
  },
  tabActive: {
    backgroundColor: "#1cb2ff"
  },
  tabText: {
    color: "#c9dbf7",
    fontSize: 12,
    fontWeight: "700"
  },
  tabTextActive: {
    color: "#03203d"
  },
  topNav: {
    flexDirection: "row",
    gap: 8,
    flexWrap: "wrap"
  },
  topNavItem: {
    paddingHorizontal: 12,
    paddingVertical: 10,
    borderRadius: 16,
    backgroundColor: "rgba(255,255,255,0.06)"
  },
  topNavItemActive: {
    backgroundColor: "rgba(125, 255, 148, 0.18)",
    borderWidth: 1,
    borderColor: "rgba(125, 255, 148, 0.24)"
  },
  topNavText: {
    color: "#c9dbf7",
    fontSize: 12,
    fontWeight: "700"
  },
  topNavTextActive: {
    color: "#7dff94"
  }
});
