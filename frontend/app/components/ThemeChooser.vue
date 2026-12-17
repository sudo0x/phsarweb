<script setup lang="ts">
import { siteThemes, themeStyle } from "~/utils/siteThemes";
import type { SiteTheme } from "~/types";

defineProps<{ premium: boolean }>();
const theme = defineModel<SiteTheme | null>();
const { t } = useMarket();
const names = computed(() => ({
  FOREST: t("ព្រៃបៃតង", "Forest"),
  CLAY: t("ដីឥដ្ឋ", "Clay"),
  INDIGO: t("ពណ៌ខៀវជ្រៅ", "Indigo"),
}));
</script>
<template>
  <div class="theme-options">
    <p>
      {{
        t(
          "ជ្រើសរើសពណ៌ និងពុម្ពអក្សរសម្រាប់គេហទំព័រទាំងមូល។ រចនាប័ទ្មផ្ទាល់ខ្លួនរបស់ផ្នែកនីមួយៗត្រូវបានរក្សាទុក។",
          "Apply a palette and typeface across this site. Individual section settings take priority.",
        )
      }}
    </p>
    <button type="button" :aria-pressed="!theme" @click="theme = null">
      {{ t("រចនាប័ទ្មដើម", "Original template") }}
    </button>
    <button
      v-for="(preset, key) in siteThemes"
      :key="key"
      type="button"
      :aria-pressed="theme === key"
      :style="themeStyle(key)"
      @click="theme = key"
    >
      <span
        class="sample"
        :class="{ serif: preset.face === 'SERIF' }"
        aria-hidden="true"
      >
        {{ t("កខ", "Aa") }}
        <i></i><i></i><i></i>
      </span>
      <span>{{ names[key] }}</span>
      <span aria-hidden="true" v-if="theme === key">✓</span>
    </button>
    <p v-if="premium">
      {{
        t(
          "ផ្ទាំងមុខពិសេសរក្សាពណ៌ម៉ាកដើម។",
          "Premium banners keep their original brand colors.",
        )
      }}
    </p>
  </div>
</template>
<style scoped>
.theme-options {
  display: grid;
  gap: 12px;
}
.theme-options p {
  font-size: 14px;
  color: #5a596c;
  line-height: 1.65;
}
.theme-options button {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 10px;
  border: 1px solid var(--line);
  border-radius: 14px;
  min-height: 48px;
  font-weight: 650;
}
.theme-options button[aria-pressed="true"] {
  border-color: #5940dc;
  box-shadow: 0 0 0 1px #5940dc;
  background: #f7f6ff;
}
.sample {
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--theme-paper);
  color: var(--theme-accent);
  padding: 13px 10px;
  border-radius: var(--theme-radius);
  font-size: 23px;
  line-height: 1.3;
}
.serif {
  font-family: Georgia, "Kantumruy Pro Variable", serif;
}
.sample i {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 1px solid #0002;
  background: var(--theme-paper);
  margin-left: 10px;
}
.sample i + i {
  margin-left: -4px;
  background: var(--theme-tint);
}
.sample i + i + i {
  background: var(--theme-accent);
}
</style>
