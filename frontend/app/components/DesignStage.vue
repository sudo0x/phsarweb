<script lang="ts">
import { defineAsyncComponent, type Component } from "vue";
import { designs, type Design } from "~/designs";

const components = new Map<Design, Component>();
function renderer(id: Design) {
  let component = components.get(id);
  if (!component) {
    component = defineAsyncComponent(designs[id].load);
    components.set(id, component);
  }
  return component;
}
</script>
<script setup lang="ts">
import type { Content } from "~/types";
defineProps<{ design: Design; c: Content; compact?: boolean }>();
const { t } = useMarket();
</script>
<template>
  <component :is="renderer(design)" :c="c" :compact="compact" :t="t" />
</template>
<style src="../assets/designs/commerce.css"></style>
