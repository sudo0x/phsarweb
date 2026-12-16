import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "WEDDING",
  name: "Amour",
  category: "wedding",
  layout: "classic",
  features: { editor: "managed", orders: false },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
