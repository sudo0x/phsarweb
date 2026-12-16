export type Locale = "km" | "en";
export type Translate = (km: string, en: string) => string;

export function translator(locale: () => Locale): Translate {
  return (km, en) => (locale() === "km" ? km : en);
}
