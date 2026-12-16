export default defineNuxtConfig({
  compatibilityDate: "2026-01-01",
  devtools: { enabled: false },
  modules: ["@nuxt/ui", "@pinia/nuxt"],
  ui: { fonts: false, colorMode: false },
  css: ["~/assets/main.css"],
  runtimeConfig: { apiBase: "http://127.0.0.1:18761" },
  app: {
    head: {
      title: "SphaWeb · Cambodia",
      meta: [{ name: "referrer", content: "no-referrer" }],
    },
  },
  typescript: { strict: true },
});
