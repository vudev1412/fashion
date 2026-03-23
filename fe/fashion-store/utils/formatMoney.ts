import type { Money } from "@/types/product";

export function formatMoney(money: Money): string {
  try {
    return new Intl.NumberFormat(undefined, {
      style: "currency",
      currency: money.currency,
      maximumFractionDigits: 0,
    }).format(money.amount);
  } catch {
    return `${money.currency} ${money.amount}`;
  }
}

