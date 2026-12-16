// One registry for discovery, pricing controls and the owner editor.
export const designs = {
  CAFE: ["Moka Café", "cafe"],
  DRIP: ["Batch 07", "cafe"],
  CLOUD: ["Sugarcloud", "cafe"],
  LOTUS: ["Lotus", "restaurant"],
  KROCH: ["Kroch!", "restaurant"],
  GARDEN: ["Banyan", "restaurant"],
  SHOP: ["Forma Studio", "fashion"],
  NOIR: ["Élan", "fashion"],
  DROP: ["Offbeat", "fashion"],
  WEDDING: ["Amour", "wedding"],
  SILK: ["Silk & Rose", "wedding"],
  STONE: ["Atelier 38", "company"],
  PULSE: ["Relay", "company"],
  LENS: ["Soriya", "portfolio"],
  INK: ["Vann Studio", "portfolio"],
} as const;
export type Design = keyof typeof designs;
export type Category = (typeof designs)[Design][1];
export const designKeys = Object.keys(designs) as Design[];
export const family = (design: Design) => designs[design][1];
export const ordersEnabled = (design: Design) =>
  ["restaurant", "fashion"].includes(family(design));
export const hasMenu = (design: Design) =>
  ordersEnabled(design) || family(design) === "cafe";
export const premium = (d: Design) => !["CAFE", "WEDDING", "SHOP"].includes(d);
