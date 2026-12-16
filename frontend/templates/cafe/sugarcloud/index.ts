import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "CLOUD",
  name: "Sugarcloud",
  category: "cafe",
  layout: "premium",
  features: { editor: "menu", orders: false },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
