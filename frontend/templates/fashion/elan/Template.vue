<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="NOIR" :compact="compact" :c="c">
    <div class="atelier">
      <h1 data-field="name">{{ c.name }}</h1>
      <span class="micro" data-field="location">{{ c.location }}</span>
    </div>
    <div class="lookbook">
      <img data-field="cover" :src="c.cover" :alt="c.name" loading="lazy" />
      <div>
        <img
          v-if="c.products[1]"
          :src="c.products[1].image"
          :alt="c.products[1].name"
          loading="lazy"
        />
        <p data-field="description">{{ c.description }}</p>
        <StageAction :compact="compact">{{
          t("មើលទំនិញ", "Shop collection")
        }}</StageAction>
      </div>
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
