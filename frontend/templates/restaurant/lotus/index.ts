import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "LOTUS",
  name: "Lotus",
  category: "restaurant",
  layout: "premium",
  features: { editor: "menu", orders: true },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
