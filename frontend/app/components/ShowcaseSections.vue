<script setup lang="ts">
import { editor } from "~/designs";
import type { Design, Section } from "~/types";
const props = defineProps<{ design: Design; sections: Section[] }>();
const { t } = useMarket();
const heading = computed(() =>
  props.design === "LAKE"
    ? t("បន្ទប់ និងសកម្មភាព", "Rooms & experiences")
    : editor(props.design) === "schedule"
      ? t("កម្មវិធី", "The celebration")
      : editor(props.design) === "services"
        ? t("សេវាកម្ម", "Our services")
        : t("ស្នាដៃ", "Selected work"),
);
const modal = ref<HTMLDialogElement>();
const index = ref(0);
const current = computed(() => props.sections[index.value]);
function show(i: number) {
  index.value = i;
  modal.value?.showModal();
}
function step(d: number) {
  const length = props.sections.length;
  index.value = (index.value + d + length) % length;
}
</script>
<template>
  <section id="stories" class="stories">
    <h2>{{ heading }}</h2>
    <div class="story-grid">
      <button
        type="button"
        v-for="(entry, i) in sections"
        :key="i"
        :data-entry="i"
        :class="{ featured: entry.featured }"
        @click="show(i)"
      >
        <span class="issue">{{ String(i + 1).padStart(2, "0") }}</span>
        <img
          data-field="image"
          :src="entry.image"
          loading="lazy"
          :alt="entry.title"
        /><span class="copy"
          ><b data-field="storyTitle">{{ entry.title }}</b
          ><span data-field="storyText">{{ entry.text }}</span></span
        ><span class="expand" aria-hidden="true">↗</span>
      </button>
    </div>
    <dialog
      class="viewer"
      ref="modal"
      @keydown.left="step(-1)"
      @keydown.right="step(1)"
      @click.self="modal?.close()"
    >
      <div v-if="current">
        <div class="line">
          <b>{{ index + 1 }} / {{ sections.length }}</b
          ><button type="button" aria-label="Close" @click="modal?.close()">
            ×
          </button>
        </div>
        <img :src="current.image" :alt="current.title" />
        <div class="line">
          <button type="button" aria-label="Previous" @click="step(-1)">
            ←
          </button>
          <div>
            <b>{{ current.title }}</b>
            <p>{{ current.text }}</p>
          </div>
          <button type="button" aria-label="Next" @click="step(1)">→</button>
        </div>
      </div>
    </dialog>
  </section>
</template>
