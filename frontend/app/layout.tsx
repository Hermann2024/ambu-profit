import "./globals.css";
import type { Metadata } from "next";

export const metadata: Metadata = {
  title: "ProfitAmbu",
  description: "SaaS ambulance en temps reel, oriente profit et pilotage de flotte"
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="fr">
      <body>{children}</body>
    </html>
  );
}
