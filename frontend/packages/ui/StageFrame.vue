<script setup lang="ts">
import type { Content } from "@phsarweb/types";
defineProps<{ design: string; c: Content; compact?: boolean }>();
</script>
<template>
  <div
    class="stage"
    :class="{ full: !compact }"
    :inert="compact || undefined"
    :style="{ '--tone': c.color }"
  >
    <div class="scene" :class="design">
      <img
        v-if="c.logo"
        class="stage-logo"
        data-field="logo"
        :src="c.logo"
        alt="Logo"
      />
      <slot />
    </div>
  </div>
</template>
<style src="./stage.css"></style>
