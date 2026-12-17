<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="PULSE" :compact="compact" :c="c">
    <div class="signal">
      <span class="signal-icon">✳</span
      ><span class="micro" data-field="location">{{ c.location }}</span>
    </div>
    <div class="pitch">
      <div>
        <h1 data-field="name">{{ c.name }}</h1>
        <p data-field="description">{{ c.description }}</p>
        <StageAction :compact="compact" target="stories">{{
          t("សេវាកម្ម", "Our services")
        }}</StageAction>
      </div>
      <div class="mosaic">
        <img
          data-field="cover"
          :src="c.cover"
          :alt="c.name"
          loading="lazy"
        /><span>↗</span>
        <div></div>
        <img
          v-if="c.sections[0]"
          :src="c.sections[0].image"
          :alt="c.sections[0].title"
          loading="lazy"
        />
        <div v-else></div>
      </div>
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
