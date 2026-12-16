import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "SILK",
  name: "Silk & Rose",
  category: "wedding",
  layout: "premium",
  features: { editor: "schedule", orders: false },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
