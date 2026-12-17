<script setup lang="ts">
import type { Content, PageBlock } from "~/types";
defineProps<{ block: PageBlock; c: Content }>();
const { t } = useMarket();
</script>
<template>
  <section class="extra" :class="block.kind">
    <h2 data-field="title">{{ block.title }}</h2>
    <p data-field="text" v-if="block.text">{{ block.text }}</p>
    <div v-if="block.kind === 'GALLERY'" class="photos">
      <img
        v-for="(url, i) in block.photos"
        :key="i"
        :data-entry="i"
        data-field="photo"
        :src="url"
        :alt="(block.title || '') + ' ' + (i + 1)"
        loading="lazy"
      />
    </div>
    <template v-if="block.kind === 'CONTACT'">
      <p data-field="hours">{{ c.hours }}</p>
      <a
        v-if="c.telegram"
        :href="'https://t.me/' + c.telegram"
        rel="noopener"
        target="_blank"
        >Telegram ↗</a
      >
    </template>
    <a
      data-field="location"
      v-if="(block.kind === 'MAP' || block.kind === 'CONTACT') && c.location"
      :href="
        'https://www.google.com/maps/search/?api=1&query=' +
        encodeURIComponent(c.location)
      "
      target="_blank"
      rel="noopener"
      >{{ c.location }} · {{ t("មើលផែនទី", "View map") }} ↗</a
    >
  </section>
</template>
<style scoped>
.extra {
  color: #242329;
}
.extra:not(.wrap) {
  padding: clamp(32px, 6vw, 88px) 6%;
}
.extra h2 {
  color: var(--brand);
}
.extra:not(.wrap) h2 {
  font-size: clamp(26px, 3.2vw, 52px);
  line-height: 1.3;
}
.extra p {
  white-space: pre-line;
  font-size: clamp(17px, 1.6vw, 23px);
  max-width: 65ch;
  margin-top: 1rem;
}
.extra a {
  display: inline-block;
  text-decoration: underline;
  margin: 1rem 1rem 0 0;
}
.REVIEW,
.MAP {
  background: color-mix(in srgb, var(--brand) 7%, white);
  text-align: center;
}
.REVIEW p {
  font:
    italic 1.65rem/1.55 Georgia,
    "Kantumruy Pro Variable",
    serif;
  margin-inline: auto;
}
.photos {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(220px, 100%), 1fr));
  gap: 12px;
  margin-top: 24px;
}
.photos img {
  width: 100%;
  height: clamp(200px, 28vw, 380px);
  object-fit: cover;
  border-radius: 10px;
}
</style>
