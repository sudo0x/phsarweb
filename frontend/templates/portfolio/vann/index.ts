import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "INK",
  name: "Vann Studio",
  category: "portfolio",
  layout: "premium",
  features: { editor: "projects", orders: false },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
