<script setup lang="ts">
import type { Design, Content } from "~/types";
defineProps<{ design: Design; sample: Content }>();
</script>
<template>
  <div class="mini" :class="design">
    <div class="browser">
      <i /><i /><i /><span /><UIcon name="i-lucide-rotate-cw" />
    </div>
    <DesignStage :design="design" :c="sample" compact />
  </div>
</template>
