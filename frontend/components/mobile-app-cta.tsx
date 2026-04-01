"use client";

import type { ReactNode } from "react";
import Image from "next/image";

const appStoreUrl = process.env.NEXT_PUBLIC_APP_STORE_URL;
const playStoreUrl = process.env.NEXT_PUBLIC_PLAY_STORE_URL;

export function MobileAppCta() {
  return (
    <div className="mobile-app-cta">
      <div className="mobile-app-copy">
        <span className="eyebrow">Application mobile</span>
        <h2>Disponible sur iPhone et Android</h2>
        <p>
          ProfitAmbu existe maintenant en version mobile native pour piloter la flotte, les alertes
          marge et le dispatch depuis le terrain.
        </p>
        <div className="store-badges">
          <StoreBadge
            label="App Store"
            hint="Telecharger sur"
            href={appStoreUrl}
            icon={<AppleIcon />}
          />
          <StoreBadge
            label="Google Play"
            hint="Disponible sur"
            href={playStoreUrl}
            icon={<PlayIcon />}
          />
        </div>
        {!appStoreUrl || !playStoreUrl ? (
          <small className="store-note">
            Configure `NEXT_PUBLIC_APP_STORE_URL` et `NEXT_PUBLIC_PLAY_STORE_URL` apres publication.
          </small>
        ) : null}
      </div>
      <div className="mobile-app-visual">
        <Image
          src="/brand/profitambu-mobile-logo.png"
          alt="Logo ProfitAmbu Mobile"
          width={320}
          height={320}
          priority
        />
      </div>
    </div>
  );
}

function StoreBadge({
  href,
  hint,
  label,
  icon
}: {
  href?: string;
  hint: string;
  label: string;
  icon: ReactNode;
}) {
  const content = (
    <>
      <span className="store-icon">{icon}</span>
      <span>
        <small>{hint}</small>
        <strong>{label}</strong>
      </span>
    </>
  );

  if (!href) {
    return (
      <span className="store-badge disabled" aria-disabled="true">
        {content}
      </span>
    );
  }

  return (
    <a className="store-badge" href={href} target="_blank" rel="noreferrer">
      {content}
    </a>
  );
}

function AppleIcon() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      <path
        fill="currentColor"
        d="M15.04 12.9c.02 2.03 1.78 2.71 1.8 2.72-.01.05-.28.97-.93 1.92-.56.82-1.14 1.64-2.06 1.66-.9.02-1.19-.53-2.22-.53s-1.35.51-2.19.55c-.89.03-1.57-.89-2.13-1.71-1.15-1.66-2.03-4.68-.85-6.74.59-1.02 1.64-1.66 2.78-1.68.87-.02 1.69.58 2.22.58s1.53-.72 2.58-.61c.44.02 1.68.18 2.48 1.34-.06.04-1.48.86-1.47 2.5Zm-1.53-5.21c.47-.57.78-1.36.69-2.15-.68.03-1.5.45-1.98 1.02-.43.49-.81 1.29-.71 2.06.76.06 1.53-.39 2-.93Z"
      />
    </svg>
  );
}

function PlayIcon() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      <path fill="#34A853" d="M4.8 4.4 14.7 14 4.9 19.6c-.5-.3-.9-.8-.9-1.5V5.9c0-.6.3-1.2.8-1.5Z" />
      <path fill="#4285F4" d="m17.3 11.4 2.4 1.4c.9.5.9 1.8 0 2.3l-2.8 1.6-2.9-2.8 3.3-2.5Z" />
      <path fill="#FBBC04" d="m4.9 4.4 9.8 9.5 3.3-2.5-12-6.9c-.4-.2-.8-.2-1.1-.1Z" />
      <path fill="#EA4335" d="m14.7 14 2.9 2.8-11.7 6.8c-.4.2-.8.2-1.1 0l9.9-9.6Z" />
    </svg>
  );
}
