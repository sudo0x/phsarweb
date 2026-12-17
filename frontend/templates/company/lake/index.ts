import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "LAKE",
  name: "Lake",
  category: "company",
  layout: "premium",
  features: { editor: "services", orders: false },
  ending: () => import("./Ending.vue"),
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
