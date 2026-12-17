<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="STONE" :compact="compact" :c="c">
    <div class="mast">
      <b class="arch">◧</b
      ><span class="micro" data-field="location">{{ c.location }}</span
      ><StageAction target="visit" :compact="compact">{{
        t("ទំនាក់ទំនង", "Contact")
      }}</StageAction>
    </div>
    <div class="facade">
      <img data-field="cover" :src="c.cover" :alt="c.name" loading="lazy" />
      <div>
        <h1 data-field="name">{{ c.name }}</h1>
        <p data-field="description">{{ c.description }}</p>
      </div>
    </div>
    <StageAction class="square" :compact="compact" target="stories">{{
      t("មើលស្នាដៃ", "Selected work")
    }}</StageAction>
  </StageFrame>
</template>
<style src="./theme.css"></style>
