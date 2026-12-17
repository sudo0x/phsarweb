<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <nav v-if="!compact" class="lake-nav">
    <a v-if="c.sections.length" href="#stories">{{
      t("កម្រងរូបភាព", "Gallery")
    }}</a>
    <a v-if="c.description.trim().includes('\n')" href="#amenities">{{
      t("បរិក្ខារ", "Amenities")
    }}</a>
    <a href="#stay">{{ t("សាកសួរបន្ទប់", "Inquire") }} ↗</a>
  </nav>
  <StageFrame design="LAKE" :compact="compact" :c="c">
    <img
      class="backdrop"
      data-field="cover"
      :src="c.cover"
      :alt="c.name"
      :loading="compact ? 'lazy' : 'eager'"
    />
    <div class="waterline">
      <svg
        viewBox="0 0 80 48"
        fill="none"
        stroke="currentColor"
        stroke-width="2"
        aria-hidden="true"
      >
        <path d="M20 26a20 20 0 0 1 40 0M1 26h78M12 33h56M23 40h34M34 47h12" />
      </svg>
      {{ c.location }}
    </div>
    <div class="landing">
      <h1 data-field="name">{{ c.name }}</h1>
      <p data-field="description">{{ c.description.trim().split("\n")[0] }}</p>
      <StageAction :compact="compact" target="stories">{{
        c.sections.length
          ? t("ស្វែងយល់ពីការស្នាក់នៅ", "Explore your stay")
          : t("ទាក់ទងយើង", "Contact us")
      }}</StageAction>
    </div>
    <span v-if="c.hours" class="arrival" data-field="hours">{{ c.hours }}</span>
  </StageFrame>
</template>
<style src="./theme.css"></style>
