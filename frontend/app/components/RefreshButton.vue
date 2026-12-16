<script setup lang="ts">
defineProps<{ busy: boolean }>();
const { t } = useMarket();
const label = computed(() => t("ផ្ទុកឡើងវិញ", "Refresh"));
</script>
<template>
  <button
    type="button"
    class="refresh"
    :aria-label="label"
    :title="label"
    :aria-busy="busy"
    :disabled="busy"
  >
    <UIcon name="i-lucide-refresh-cw" :class="{ 'animate-spin': busy }" />
  </button>
</template>
