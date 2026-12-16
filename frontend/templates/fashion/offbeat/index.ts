import type { Manifest } from "@phsarweb/template-core";
export default {
  id: "DROP",
  name: "Offbeat",
  category: "fashion",
  layout: "premium",
  features: { editor: "menu", orders: true },
  load: () => import("./Template.vue"),
} as const satisfies Manifest;
