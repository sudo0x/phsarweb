<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { StageFrame, StageAction } from "@phsarweb/ui";
import { ref, computed } from "vue";
const props = defineProps<TemplateProps>();
const focus = ref(0);
const selected = computed(() => props.c.sections[focus.value - 1]);
const image = computed(() => selected.value?.image || props.c.cover);
function slide(delta: number) {
  const n = props.c.sections.length + 1;
  focus.value = (focus.value + delta + n) % n;
}
</script>
<template>
  <StageFrame design="LENS" :compact="compact" :c="c">
    <img
      :src="image"
      class="backdrop"
      :alt="selected?.title || c.name"
      loading="lazy"
    />
    <div class="viewfinder">
      <h1 data-field="name">{{ c.name }}</h1>
      <StageAction :compact="compact" target="stories">{{
        t("មើលស្នាដៃ", "Selected work")
      }}</StageAction>
    </div>
    <div class="caption">
      <div aria-live="polite">
        <span class="micro" data-field="location">{{
          selected?.title || c.location
        }}</span>
        <p data-field="description">{{ selected?.text || c.description }}</p>
      </div>
      <div v-if="!compact && c.sections.length" class="slides">
        <button type="button" aria-label="Previous photo" @click="slide(-1)">
          ←</button
        >{{ focus + 1 }} / {{ c.sections.length + 1
        }}<button type="button" aria-label="Next photo" @click="slide(1)">
          →
        </button>
      </div>
    </div>
  </StageFrame>
</template>
<style src="./theme.css"></style>
