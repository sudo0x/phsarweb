<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <StageFrame design="KROCH" :compact="compact" :c="c">
    <div class="strip">
      ✹ <span>{{ c.location }}</span> ✹ <span>{{ c.hours }}</span> ✹
    </div>
    <div class="noodle">
      <div>
        <h1>{{ c.name }}</h1>
        <p>{{ c.description }}</p>
        <StageAction :compact="compact">{{
          t("មើលម៉ឺនុយ", "See menu")
        }}</StageAction>
      </div>
      <div class="dish">
        <img :src="c.cover" :alt="c.name" loading="lazy" /><b>✹</b>
      </div>
    </div>
    <div class="checker"></div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
