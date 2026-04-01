import Image from "next/image";

export function BrandLogo() {
  return (
    <div className="brand-lockup" aria-label="ProfitAmbu">
      <div className="brand-mark">
        <Image
          src="/brand/profitambu-mobile-logo.png"
          alt="Logo ProfitAmbu"
          width={58}
          height={58}
          priority
        />
      </div>
      <div>
        <strong>ProfitAmbu</strong>
        <small>Ambulancier</small>
      </div>
    </div>
  );
}
