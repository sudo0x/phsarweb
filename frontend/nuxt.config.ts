export default defineNuxtConfig({
  compatibilityDate: "2026-01-01",
  devtools: { enabled: false },
  modules: ["@nuxt/ui", "@pinia/nuxt"],
  ui: { fonts: false, colorMode: false },
  // Staff tabs use dynamic icon names. The gateway routes /api/* to Spring.
  icon: {
    clientBundle: {
      scan: true,
      icons: [
        "lucide:layout-dashboard",
        "lucide:users",
        "lucide:panels-top-left",
        "lucide:receipt-text",
        "lucide:calendar-days",
        "lucide:globe",
        "lucide:blocks",
        "lucide:inbox",
        "lucide:history",
        "lucide:refresh-cw",
      ],
    },
  },
  css: ["~/assets/main.css","~/assets/workspace.css","~/assets/market.css"],
  runtimeConfig: { apiBase: "http://api:8080" },
  app: {
    head: {
      title: "PhsarWeb · Cambodia",
      meta: [{ name: "referrer", content: "no-referrer" }],
    },
  },
  typescript: { strict: true },
});
