<script setup lang="ts">
import { computed } from "vue";
import type { TemplateProps } from "@phsarweb/template-core";
const props = defineProps<TemplateProps & { preview: boolean }>();
const story = computed(() =>
  props.c.description.trim().split("\n").slice(1).join("\n").trim(),
);
</script>
<template>
  <section v-if="story" id="baker">
    <svg
      viewBox="0 0 360 240"
      aria-hidden="true"
      fill="none"
      stroke="currentColor"
      stroke-width="3.5"
      stroke-linecap="round"
      stroke-linejoin="round"
    >
      <path
        d="M32 205H330M45 205V133a97 97 0 0 1 194 0v72M62 205V133a80 80 0 0 1 160 0v72"
      />
      <path
        d="M45 133h17m-5-45 15 8m20-46 9 15m41-29v17m50-3-9 15m44 23-15 8m10 37h17"
      />
      <path fill="currentColor" d="M80 186v-52a62 62 0 1 1 124 0v52Z" />
      <g stroke="#ffdda1">
        <path
          d="M91 177q3-44 51-44t51 44Zm30-39-8 15m32-20-10 17m33-12-8 14M119 118q-10-8 0-18m22 17q-10-10 0-22m22 25q-10-8 0-18"
        />
      </g>
      <g transform="rotate(18 262 170)" fill="#ffd88d">
        <path d="M238 208Q226 64 259 58t19 150Z" />
        <path d="m246 85 23 13m-26 10 28 14m-30 12 30 15m-30 9 30 15" />
      </g>
      <path
        d="M290 202q-1-47 30-94m-12 22q-8-24 6-32l-6 32q27-13 25-21zm-10 22q-12-19-5-31l5 31q29-10 26-21zm-6 24q-15-17-11-29l11 29q26-3 26-18Z"
      />
    </svg>
    <div>
      <h2>{{ t("រឿងរ៉ាវពីឡនំ", "From our oven") }}</h2>
      <p>{{ story }}</p>
    </div>
  </section>
</template>
