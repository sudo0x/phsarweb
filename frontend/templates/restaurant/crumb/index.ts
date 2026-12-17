import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "CRUMB",
  name: "Crumb",
  category: "restaurant",
  layout: "premium",
  features: { editor: "menu", orders: true },
  basketShortcut: true,
  ending: () => import("./Ending.vue"),
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
