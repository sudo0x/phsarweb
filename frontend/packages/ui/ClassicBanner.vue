<script setup lang="ts">
import type { Content } from "@phsarweb/types";
defineProps<{ c: Content }>();
</script>
<template>
  <div class="banner">
    <div>
      <slot />
      <img
        v-if="c.logo"
        class="store-logo"
        data-field="logo"
        :src="c.logo"
        alt="Logo"
      />
      <h1 data-field="name">{{ c.name }}</h1>
      <p data-field="description">{{ c.description }}</p>
      <div class="mt-5" data-field="hours">{{ c.hours }}</div>
      <a
        v-if="c.location"
        class="underline"
        data-field="location"
        :href="
          'https://www.google.com/maps/search/?api=1&query=' +
          encodeURIComponent(c.location)
        "
        target="_blank"
        rel="noopener"
        >{{ c.location }} ↗</a
      >
      <div v-if="c.telegram" class="mt-5">
        <a :href="'https://t.me/' + c.telegram" class="btn"
          >{{
            c.layout?.find((b) => b.kind === "HERO")?.appearance?.buttonLabel ||
            "Telegram"
          }}
          ↗</a
        >
      </div>
    </div>
    <img data-field="cover" :src="c.cover" :alt="c.name" />
  </div>
</template>
<style scoped>
.banner {
  display: grid;
  grid-template-columns: 1fr 1fr;
  align-items: center;
  background: #f4f1e9;
}
.banner > div {
  padding: 9%;
}
.banner h1 {
  font:
    normal clamp(42px, 6vw, 92px)/1.3 Georgia,
    "Kantumruy Pro Variable",
    serif;
  letter-spacing: 0;
}
.banner p {
  color: inherit;
  font-size: 20px;
  white-space: pre-line;
}
.banner img {
  width: 100%;
  height: 55vh;
  object-fit: cover;
}
@media (max-width: 700px) {
  .banner {
    grid-template-columns: 1fr;
  }
  .banner img {
    height: 36vh;
  }
}
.banner img.store-logo {
  width: 76px;
  height: 76px;
  object-fit: contain;
  border-radius: 14px;
  background: white;
  margin: 0 0 18px;
}
</style>
