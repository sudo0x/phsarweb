import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "PULSE",
  name: "Relay",
  category: "company",
  layout: "premium",
  features: { editor: "services", orders: false },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
