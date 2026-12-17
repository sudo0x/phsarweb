<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="CLOUD" :compact="compact" :c="c">
    <div class="confection">
      <div class="sweet">
        <span class="micro" data-field="location">{{ c.location }}</span>
        <h1 data-field="name">{{ c.name }}</h1>
        <p data-field="description">{{ c.description }}</p>
        <StageAction :compact="compact">{{
          t("មើលម៉ឺនុយ", "See menu")
        }}</StageAction>
      </div>
      <img data-field="cover" :src="c.cover" :alt="c.name" loading="lazy" /><i
        aria-hidden="true"
        >✿</i
      ><b aria-hidden="true">✧</b>
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
