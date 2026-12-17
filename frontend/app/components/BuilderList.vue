<script setup lang="ts" generic="T extends Product | Section">
import type { Product, Section } from "~/types";
const props = defineProps<{
  items: T[];
  limit: number;
  copy: (entry: T) => T;
  locked: boolean;
}>();
const { t } = useMarket();
const compact = ref(false);
watch(
  () => props.items.length,
  () => (compact.value = false),
);
const list = ref<HTMLElement>();
const keys = new WeakMap<object, number>();
let sequence = 0;
function key(entry: T) {
  if (!keys.has(entry)) keys.set(entry, ++sequence);
  return keys.get(entry)!;
}
const announcement = ref("");
function move(from: number, to: number) {
  if (props.locked || from === to || to < 0 || to >= props.items.length) return;
  const entry = props.items.splice(from, 1)[0]!;
  props.items.splice(to, 0, entry);
  announcement.value =
    t("ទីតាំង", "Position") + " " + (to + 1) + " / " + props.items.length;
  nextTick(() =>
    list.value?.children[to]?.scrollIntoView({
      block: "nearest",
      behavior: "instant",
    }),
  );
}
</script>
<template>
  <p role="status" class="sr-only">{{ announcement }}</p>
  <button
    v-if="items.length > 1"
    type="button"
    class="btn secondary"
    :aria-pressed="compact"
    @click="compact = !compact"
  >
    {{ compact ? t("កែព័ត៌មាន", "Edit details") : t("រៀបលំដាប់", "Arrange cards") }}
  </button>
  <div ref="list" data-blocks class="grid gap-4">
    <div
      v-for="(entry, i) in items"
      :key="key(entry)"
      class="block-card grid gap-3 rounded-xl p-3"
      data-block
    >
      <div class="flex items-center gap-1">
        <PageGrip
          class="grip"
          :label="'title' in entry ? entry.title : entry.name"
          :disabled="locked || items.length < 2"
          @move="move(i, $event)"
          @keydown.up.prevent="move(i, i - 1)"
          @keydown.down.prevent="move(i, i + 1)"
        />
        <img class="size-9 rounded-lg object-cover" :src="entry.image" alt="" />
        <b class="flex-1 truncate"
          >{{ i + 1 }} · {{ "title" in entry ? entry.title : entry.name }}</b
        >
        <button
          type="button"
          :disabled="locked || !i"
          :aria-label="t('ឡើងលើ', 'Move up')"
          @click="move(i, i - 1)"
        >
          ↑
        </button>
        <button
          type="button"
          :disabled="locked || i === items.length - 1"
          :aria-label="t('ចុះក្រោម', 'Move down')"
          @click="move(i, i + 1)"
        >
          ↓
        </button>
      </div>
      <div v-show="!compact" class="flex flex-wrap gap-1">
        <button
          type="button"
          :disabled="locked || items.length >= limit"
          @click="items.splice(i + 1, 0, copy(entry))"
        >
          {{ t("ចម្លង", "Duplicate") }}
        </button>
        <button type="button" @click="entry.hidden = !entry.hidden">
          {{ entry.hidden ? t("បង្ហាញ", "Show") : t("លាក់", "Hide") }}
        </button>
        <button
          type="button"
          :aria-pressed="!!entry.featured"
          @click="entry.featured = !entry.featured"
        >
          {{ t("រំលេច", "Highlight") }}
        </button>
        <button
          type="button"
          class="error"
          :disabled="locked"
          @click="items.splice(i, 1)"
        >
          {{ t("ដកចេញ", "Remove") }}
        </button>
      </div>
      <small v-if="entry.hidden">{{
        t("លាក់ពីអ្នកទស្សនា", "Hidden from visitors")
      }}</small>
      <div
        v-show="!compact"
        class="grid gap-3"
        @invalid.capture="compact = false"
      >
        <slot :entry="entry" />
      </div>
    </div>
  </div>
</template>
<style scoped>
.block-card {
  background: #f6f6fb;
  min-width: 0;
  border: 2px solid transparent;
}
.drop-here {
  border-color: #6754ce;
}
.block-card button {
  min-height: 44px;
  min-width: 44px;
  background: white;
  border-radius: 9px;
  padding: 0 9px;
  font-size: 14px;
}
button:disabled {
  opacity: 0.4;
}
button[aria-pressed="true"] {
  background: #45329d;
  color: white;
}
.grip {
  touch-action: none;
  cursor: grab;
  user-select: none;
  font-size: 24px;
}
</style>
