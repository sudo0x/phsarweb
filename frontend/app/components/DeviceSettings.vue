<script setup lang="ts">
import type { Appearance, Breakpoint, PageBlock } from "~/types";
const props = defineProps<{ block: PageBlock; width: number }>();
const emit = defineEmits<{
  patch: [change: Partial<Appearance>];
  preview: [width: number];
}>();
const { t } = useMarket();
const { screens } = usePageBlocks();
const device = computed(() => {
  const key = screens.value.find((screen) => screen.width === props.width)?.key;
  return key && key !== "desktop" ? key : null;
});
const settings = computed(
  () => device.value && props.block.appearance?.[device.value],
);
const grid = computed(
  () =>
    (props.block.kind === "GALLERY" &&
      props.block.appearance?.variant !== "CAROUSEL") ||
    (device.value === "tablet" &&
      ["MENU", "STORIES"].includes(props.block.kind)),
);
function change(key: keyof Breakpoint, event: Event) {
  if (!device.value) return;
  const value = (event.target as HTMLSelectElement).value;
  const next = {
    ...settings.value,
    [key]: value ? (key === "columns" ? Number(value) : value) : null,
  };
  emit("patch", {
    [device.value]: Object.values(next).some(Boolean) ? next : null,
  });
}
function reset() {
  if (device.value) emit("patch", { [device.value]: null });
}
</script>
<template>
  <div class="responsive">
    <b>{{ t("កែតាមទំហំអេក្រង់", "Screen overrides") }}</b>
    <div class="choices">
      <button
        v-for="screen in screens"
        :key="screen.key"
        type="button"
        :aria-pressed="width === screen.width"
        @click="emit('preview', screen.width)"
      >
        {{ screen.label }}
        <span
          v-if="screen.key !== 'desktop' && block.appearance?.[screen.key]"
          class="indicator"
          :title="t('បានកែតាមអេក្រង់', 'Custom settings')"
        ></span>
      </button>
    </div>
    <small v-if="!device">{{
      t(
        "ជ្រើសថេប្លេត ឬទូរសព្ទដើម្បីកែប្លង់ដាច់ដោយឡែក។",
        "Choose tablet or mobile to override the defaults below.",
      )
    }}</small>
    <template v-else>
      <small>{{
        device === "mobile"
          ? t("ត្រឹម ៦២០ ភីកសែល", "Up to 620 px")
          : t("៦២១–៩០០ ភីកសែល", "621–900 px")
      }}</small>
      <label
        >{{ t("ការតម្រឹមតាមអេក្រង់", "Screen alignment") }}
        <select
          :value="settings?.alignment || ''"
          @change="change('alignment', $event)"
        >
          <option value="">{{ t("តាមលំនាំដើម", "Inherit") }}</option>
          <option value="LEFT">{{ t("ឆ្វេង", "Left") }}</option>
          <option value="CENTER">{{ t("កណ្ដាល", "Center") }}</option>
          <option value="RIGHT">{{ t("ស្ដាំ", "Right") }}</option>
        </select>
      </label>
      <label
        >{{ t("ទំហំអក្សរតាមអេក្រង់", "Screen text size") }}
        <select :value="settings?.size || ''" @change="change('size', $event)">
          <option value="">{{ t("តាមលំនាំដើម", "Inherit") }}</option>
          <option value="SMALL">{{ t("តូច", "Small") }}</option>
          <option value="LARGE">{{ t("ធំ", "Large") }}</option>
        </select>
      </label>
      <label
        >{{ t("គម្លាតតាមអេក្រង់", "Screen spacing") }}
        <select
          :value="settings?.spacing || ''"
          @change="change('spacing', $event)"
        >
          <option value="">{{ t("តាមលំនាំដើម", "Inherit") }}</option>
          <option value="COMPACT">{{ t("ចង្អៀត", "Compact") }}</option>
          <option value="RELAXED">{{ t("ទូលាយ", "Relaxed") }}</option>
        </select>
      </label>
      <label v-if="grid"
        >{{ t("ជួរឈរតាមអេក្រង់", "Screen columns") }}
        <select
          :value="settings?.columns || ''"
          @change="change('columns', $event)"
        >
          <option value="">{{ t("តាមលំនាំដើម", "Inherit") }}</option>
          <option value="1">1</option>
          <option value="2">2</option>
        </select>
      </label>
      <button type="button" :disabled="!settings" @click="reset">
        {{ t("កំណត់អេក្រង់នេះឡើងវិញ", "Reset this screen") }}
      </button>
    </template>
  </div>
</template>
<style scoped>
.responsive {
  display: grid;
  gap: 10px;
  min-width: 0;
  padding: 12px;
  background: #f6f5fc;
  border-radius: 14px;
}
.choices {
  display: flex;
  gap: 3px;
}
.choices button {
  flex: 1;
  min-width: 0;
  overflow-wrap: anywhere;
  font-size: 13px;
  padding: 6px 1px;
}
.responsive button {
  border-radius: 8px;
  min-height: 40px;
  font-weight: 650;
}
.choices [aria-pressed="true"] {
  background: #5940dc;
  color: white;
}
.responsive small {
  color: #554e70;
  line-height: 1.6;
}
.responsive select {
  background-color: white;
}
.choices button {
  position: relative;
}
.indicator {
  position: absolute;
  top: 4px;
  right: 5px;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: currentColor;
}
.responsive button:disabled {
  cursor: default;
}
</style>
