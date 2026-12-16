import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "STONE",
  name: "Atelier 38",
  category: "company",
  layout: "premium",
  features: { editor: "projects", orders: false },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
