export function cn(...values: Array<unknown>): string {
  return values
    .flatMap((v) => (Array.isArray(v) ? v : [v]))
    .filter(Boolean)
    .map(String)
    .join(" ");
}

