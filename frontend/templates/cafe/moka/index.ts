import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "CAFE",
  name: "Moka Café",
  category: "cafe",
  layout: "classic",
  features: { editor: "menu", orders: false },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
