<script setup lang="ts">
defineProps<{ page: number; hasNext: boolean; busy: boolean }>();
const emit = defineEmits<{ change: [page: number] }>();
const { t } = useMarket();
</script>
<template>
  <nav
    v-if="page || hasNext"
    class="my-4 flex flex-wrap items-center justify-between gap-2"
    :aria-label="t('ទំព័រលទ្ធផល', 'Result pages')"
  >
    <button
      type="button"
      class="btn small secondary"
      :disabled="busy || !page"
      @click="emit('change', page - 1)"
    >
      {{ t("មុន", "Previous") }}
    </button>
    <span aria-live="polite">{{ t("ទំព័រ", "Page") }} {{ page + 1 }}</span>
    <button
      type="button"
      class="btn small secondary"
      :disabled="busy || !hasNext"
      @click="emit('change', page + 1)"
    >
      {{ t("បន្ទាប់", "Next") }}
    </button>
  </nav>
</template>
