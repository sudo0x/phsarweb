<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="GARDEN" :compact="compact" :c="c">
    <div class="botanical">
      <span class="micro">{{ c.hours }}</span><img
        :src="c.cover"
        :alt="c.name"
        loading="lazy"
      /><i>❧</i>
    </div>
    <div class="leaf">
      <span class="micro">{{ c.location }}</span>
      <h1>{{ c.name }}</h1>
      <p>{{ c.description }}</p>
      <StageAction :compact="compact">{{
        t("មើលម៉ឺនុយ", "See menu")
      }}</StageAction>
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
