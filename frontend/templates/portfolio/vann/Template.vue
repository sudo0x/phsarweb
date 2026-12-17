<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="INK" :compact="compact" :c="c">
    <div class="index">
      <span class="micro" data-field="location">{{ c.location }}</span><span
        >✱</span
      ><span class="micro" data-field="hours">{{ c.hours }}</span>
    </div>
    <h1 data-field="name">{{ c.name }}</h1>
    <div class="collage">
      <div>
        <p data-field="description">{{ c.description }}</p>
        <StageAction target="stories" :compact="compact">{{
          t("មើលស្នាដៃ", "Selected work")
        }}</StageAction>
      </div>
      <div class="prints">
        <img
          data-field="cover"
          :src="c.cover"
          :alt="c.name"
          loading="lazy"
        /><img
          v-if="c.sections[1]"
          :src="c.sections[1].image"
          :alt="c.sections[1].title"
          loading="lazy"
        />
      </div>
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
