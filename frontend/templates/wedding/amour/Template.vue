<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { ClassicBanner } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <div v-if="compact" class="invitation">
    <span>THE WEDDING OF</span>
    <h3>Dara &amp; Sopheak</h3>
    <em>18 · 12 · 2027</em><img src="/images/wedding.jpg" />
  </div>
  <ClassicBanner v-else :c="c"><span>THE WEDDING OF</span></ClassicBanner>
</template>
<style src="./theme.css"></style>
