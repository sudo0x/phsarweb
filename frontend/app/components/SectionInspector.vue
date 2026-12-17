<script setup lang="ts">
import type { Appearance, PageBlock } from "~/types";
const props = defineProps<{
  block: PageBlock;
  width: number;
  tab: "style" | "layout";
}>();
const emit = defineEmits<{
  change: [value: Appearance | null];
  preview: [width: number];
}>();
const { t } = useMarket();
const appearance = computed(() => props.block.appearance ?? {});
function patch(change: Partial<Appearance>) {
  emit("change", { ...appearance.value, ...change });
}
defineSlots<{ default(): unknown }>();
</script>
<template>
  <div class="inspector">
    <template v-if="tab === 'style'">
      <label
        >{{ t("ពុម្ពអក្សរ", "Typeface") }}
        <select
          :value="appearance.face ?? ''"
          @change="
            patch({
              face: (($event.target as HTMLSelectElement).value ||
                null) as Appearance['face'],
            })
          "
        >
          <option value="">{{ t("តាមរូបរាងគេហទំព័រ", "Site default") }}</option>
          <option value="SANS">{{ t("ទំនើប", "Sans serif") }}</option>
          <option value="SERIF">{{ t("បុរាណ", "Serif") }}</option>
        </select></label
      >
      <label
        >{{ t("ទំហំអក្សរ", "Text size") }}
        <select
          :value="appearance.size ?? ''"
          @change="
            patch({
              size: (($event.target as HTMLSelectElement).value ||
                null) as Appearance['size'],
            })
          "
        >
          <option value="">{{ t("តាមគំរូ", "Template default") }}</option>
          <option value="SMALL">{{ t("តូច", "Small") }}</option>
          <option value="LARGE">{{ t("ធំ", "Large") }}</option>
        </select></label
      >
      <label
        >{{ t("ពណ៌អក្សរ", "Text color")
        }}<input
          type="color"
          :value="appearance.ink || '#202030'"
          @change="patch({ ink: ($event.target as HTMLInputElement).value })"
      /></label>
      <button
        v-if="appearance.ink"
        type="button"
        class="btn secondary small"
        @click="patch({ ink: null })"
      >
        {{ t("ប្រើពណ៌ដើម", "Use default text color") }}
      </button>
      <label
        ><input
          type="checkbox"
          :checked="!!appearance.border"
          @change="patch({ border: !appearance.border })"
        />
        {{ t("ស៊ុមផ្នែក", "Section border") }}</label
      >
    </template>
    <template v-else>
      <slot />
      <DeviceSettings
        :key="block.id"
        :block="block"
        :width="width"
        @patch="patch"
        @preview="emit('preview', $event)"
      />
      <b>{{ t("លំនាំដើមគ្រប់អេក្រង់", "All screen defaults") }}</b>
      <label
        >{{ t("ការតម្រឹមអក្សរ", "Alignment") }}
        <select
          :value="appearance.alignment ?? ''"
          @change="
            patch({
              alignment: (($event.target as HTMLSelectElement).value ||
                null) as Appearance['alignment'],
            })
          "
        >
          <option value="">{{ t("តាមគំរូ", "Template default") }}</option>
          <option value="LEFT">{{ t("ឆ្វេង", "Left") }}</option>
          <option value="CENTER">{{ t("កណ្ដាល", "Center") }}</option>
          <option value="RIGHT">{{ t("ស្ដាំ", "Right") }}</option>
        </select></label
      >
      <label
        >{{ t("គម្លាត", "Section spacing") }}
        <select
          :value="appearance.spacing ?? ''"
          @change="
            patch({
              spacing: (($event.target as HTMLSelectElement).value ||
                null) as Appearance['spacing'],
            })
          "
        >
          <option value="">{{ t("តាមគំរូ", "Template default") }}</option>
          <option value="COMPACT">{{ t("ចង្អៀត", "Compact") }}</option>
          <option value="RELAXED">{{ t("ទូលាយ", "Relaxed") }}</option>
        </select></label
      >
      <label v-if="['MENU', 'STORIES', 'GALLERY'].includes(block.kind)"
        >{{ t("ចំនួនជួរឈរ", "Desktop columns") }}
        <select
          :value="appearance.columns ?? ''"
          @change="
            patch({
              columns: (Number(($event.target as HTMLSelectElement).value) ||
                null) as Appearance['columns'],
            })
          "
        >
          <option value="">{{ t("តាមគំរូ", "Template default") }}</option>
          <option v-for="n in 3" :key="n" :value="n">{{ n }}</option>
        </select></label
      >
    </template>
    <button
      type="button"
      class="btn secondary small"
      :disabled="!block.appearance"
      @click="emit('change', null)"
    >
      {{ t("កំណត់រចនាប័ទ្មឡើងវិញ", "Reset section design") }}
    </button>
  </div>
</template>
<style scoped>
.inspector {
  display: grid;
  gap: 18px;
}
.inspector input[type="color"] {
  height: 44px;
  padding: 4px;
}
</style>
