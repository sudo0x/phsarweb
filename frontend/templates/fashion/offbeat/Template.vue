<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="DROP" :compact="compact" :c="c">
    <div class="track">
      <span>◢ ◢ ◢</span>
      <span class="micro" data-field="hours">{{ c.hours }}</span>
    </div>
    <div class="poster">
      <img data-field="cover" :src="c.cover" :alt="c.name" loading="lazy" />
      <h1 data-field="name">{{ c.name }}</h1>
    </div>
    <div class="launch">
      <p data-field="description">{{ c.description }}</p>
      <StageAction :compact="compact">{{
        t("មើលទំនិញ", "Shop collection")
      }}</StageAction>
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
