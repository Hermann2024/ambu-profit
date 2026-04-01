export function formatCurrency(value: number | string) {
  const amount = Number(value);
  return new Intl.NumberFormat("fr-FR", {
    style: "currency",
    currency: "EUR",
    maximumFractionDigits: amount % 1 === 0 ? 0 : 1
  }).format(amount);
}

export function formatSignedPercent(value: string | number) {
  const amount = Number(value);
  if (Number.isNaN(amount)) {
    return String(value);
  }
  return `${amount > 0 ? "+" : ""}${amount.toLocaleString("fr-FR")} %`;
}

export function formatSignedCurrency(value: number) {
  const formatted = formatCurrency(Math.abs(value));
  return value < 0 ? `-${formatted}` : `+${formatted}`;
}
