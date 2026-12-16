import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "DRIP",
  name: "Batch 07",
  category: "cafe",
  layout: "premium",
  features: { editor: "menu", orders: false },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
