<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <nav v-if="!compact" class="bakery-nav">
    <a v-if="c.products.length" href="#catalog">{{ t("ម៉ឺនុយ", "Menu") }}</a>
    <a v-if="c.description.trim().includes('\n')" href="#baker">{{
      t("រឿងរ៉ាវយើង", "Our story")
    }}</a>
    <a
      v-if="!c.layout || c.layout.some((b) => b.kind === 'FOOTER' && !b.hidden)"
      href="#visit"
      >{{ t("មកហាង", "Visit us") }} ↘</a
    >
  </nav>
  <StageFrame design="CRUMB" :compact="compact" :c="c">
    <div class="bread-card">
      <svg
        viewBox="0 0 100 56"
        fill="none"
        stroke="currentColor"
        stroke-width="3"
        aria-hidden="true"
      >
        <path d="M7 43Q4 25 26 17Q50 7 74 17Q96 25 93 43Q50 53 7 43Z" />
        <path
          d="M29 17q-9 8-7 15m24-19q-10 9-9 17m25-16q-10 7-9 16m24-12q-9 6-8 14"
        />
      </svg>
      <span data-field="location">{{ c.location }}</span>
      <h1 data-field="name">{{ c.name }}</h1>
      <p data-field="description">{{ c.description.trim().split("\n")[0] }}</p>
      <StageAction :compact="compact">{{
        c.products.length
          ? t("ជ្រើសរើសនំ", "Choose pastries")
          : t("ទាក់ទងយើង", "Contact us")
      }}</StageAction>
    </div>
    <div class="oven">
      <img
        data-field="cover"
        :src="c.cover"
        :alt="c.name"
        :loading="compact ? 'lazy' : 'eager'"
      />
      <span v-if="c.hours" data-field="hours">{{ c.hours }}</span>
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
