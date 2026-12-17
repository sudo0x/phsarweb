<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="LOTUS" :compact="compact" :c="c">
    <img
      class="backdrop"
      data-field="cover"
      :src="c.cover"
      :alt="c.name"
      :loading="compact ? 'lazy' : 'eager'"
    />
    <div class="gilt"></div>
    <div class="center">
      <svg
        viewBox="0 0 80 50"
        fill="none"
        stroke="currentColor"
        stroke-width="1.6"
        aria-hidden="true"
      >
        <path
          d="M40 46Q17 25 40 3Q63 25 40 46ZM40 46Q12 48 11 13Q34 17 40 46ZM40 46Q68 48 69 13Q46 17 40 46ZM39 46Q15 50 3 29L14 30M41 46Q65 50 77 29L66 30"
        />
      </svg>
      <span class="micro" data-field="location">{{ c.location }}</span>
      <h1 data-field="name">{{ c.name }}</h1>
      <p data-field="description">{{ c.description }}</p>
      <StageAction :compact="compact">{{
        t("មើលម៉ឺនុយ", "See menu")
      }}</StageAction>
    </div>
    <div class="ribbon" data-field="hours">{{ c.hours }}</div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
