<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="DRIP" :compact="compact" :c="c">
    <div class="label-bar">
      <span>● ● ●</span><span>{{ c.location }}</span
      ><span>{{ c.hours }}</span>
    </div>
    <h1>{{ c.name }}</h1>
    <div class="press">
      <img :src="c.cover" :alt="c.name" loading="lazy" />
      <div>
        <div class="barcode"></div>
        <p>{{ c.description }}</p>
        <StageAction :compact="compact">{{
          t("មើលម៉ឺនុយ", "See menu")
        }}</StageAction>
      </div>
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
