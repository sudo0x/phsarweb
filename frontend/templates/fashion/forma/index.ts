import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "SHOP",
  name: "Forma Studio",
  category: "fashion",
  layout: "classic",
  features: { editor: "menu", orders: true },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
