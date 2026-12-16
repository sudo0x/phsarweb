<script setup lang="ts">
import type { Site } from "~/types";
const route = useRoute();
const demo = route.params.slug === "sample" && !!route.query.design;
const { data } = await useAsyncData(async () => {
  if (demo) {
    const o = (
      await $fetch<import("~/types").Offer[]>("/api/public/catalog")
    ).find((x) => x.design === route.query.design);
    return o
      ? { slug: "", design: o.design, content: o.sample, version: 0 }
      : null;
  }
  return $fetch<Site>(
    "/api/public/sites/" + encodeURIComponent(String(route.params.slug)),
  );
});
if (!data.value)
  throw createError({ statusCode: 404, statusMessage: "Website unavailable" });
useHead({ title: data.value.content.name });
</script>
<template><Storefront v-if="data" :site="data" :demo="demo" /></template>
