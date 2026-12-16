import { defineConfig } from "@playwright/test";
export default defineConfig({
  testDir: "tests",
  timeout: 60000,
  use: {
    baseURL: process.env.SPHA_BASE_URL,
    channel: "chrome",
    locale: "en-US",
  },
});
