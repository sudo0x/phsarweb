<script setup lang="ts">
import type { Offer, Site } from "~/types";
const route = useRoute();
const slug = String(route.params.slug);
const demo = slug === "sample" && !!route.query.design;
// Data and cart state belong to a storefront, even when the same design is reused.
const siteKey = demo
  ? JSON.stringify([
      "demo",
      route.query.design,
      route.query.name,
      route.query.color,
    ])
  : "site:" + slug;
const { data } = await useAsyncData(siteKey, async () => {
  if (demo) {
    const o = (await $fetch<Offer[]>("/api/public/catalog")).find(
      (x) => x.design === route.query.design,
    );
    return o
      ? {
          slug: "",
          design: o.design,
          content: {
            ...o.sample,
            name: String(route.query.name || o.sample.name).slice(0, 90),
            color: /^#[0-9a-f]{6}$/i.test(String(route.query.color))
              ? String(route.query.color)
              : o.sample.color,
          },
          version: 0,
        }
      : null;
  }
  return $fetch<Site>("/api/public/sites/" + encodeURIComponent(slug));
});
if (!data.value)
  throw createError({ statusCode: 404, statusMessage: "Website unavailable" });
useHead({ title: data.value.content.name });
</script>
<template>
  <Storefront v-if="data" :key="siteKey" :site="data" :demo="demo" />
</template>
