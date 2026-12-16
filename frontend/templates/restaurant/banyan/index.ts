import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "GARDEN",
  name: "Banyan",
  category: "restaurant",
  layout: "premium",
  features: { editor: "menu", orders: true },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
