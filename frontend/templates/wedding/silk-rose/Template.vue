<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="SILK" :compact="compact" :c="c">
    <div class="portrait">
      <img data-field="cover" :src="c.cover" :alt="c.name" loading="lazy" />
    </div>
    <div class="vow">
      <span class="micro">{{
        t("សិរីមង្គលអាពាហ៍ពិពាហ៍", "Together in marriage")
      }}</span>
      <h1 data-field="name">{{ c.name }}</h1>
      <div class="knot">❦</div>
      <p data-field="description">{{ c.description }}</p>
      <b data-field="hours">{{ c.hours }}</b><span data-field="location">{{
        c.location
      }}</span>
      <StageAction
        v-if="c.sections.length"
        target="stories"
        :compact="compact"
        >{{ t("កម្មវិធី", "The celebration") }}</StageAction
      >
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
