export default defineEventHandler((event) =>
  proxyRequest(event, useRuntimeConfig().apiBase + event.path),
);
