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
const drag = ref<{
  from: number;
  to: number;
  id: number;
  y: number;
  start: number;
}>();
let frame = 0;
function cancel() {
  cancelAnimationFrame(frame);
  drag.value = undefined;
}
onBeforeUnmount(cancel);
function track() {
  const d = drag.value;
  if (!d || !list.value) return;
  if (Math.abs(d.y - d.start) < 5 && d.to === d.from) {
    frame = requestAnimationFrame(track);
    return;
  }
  if (d.y < 80) window.scrollBy({ top: -12, behavior: "instant" });
  else if (d.y > innerHeight - 80)
    window.scrollBy({ top: 12, behavior: "instant" });
  const rows = Array.from(list.value.children);
  const index = rows.findIndex(
    (row) => row.getBoundingClientRect().bottom > d.y,
  );
  d.to = index < 0 ? rows.length - 1 : index;
  frame = requestAnimationFrame(track);
}
function begin(e: PointerEvent, from: number) {
  if (e.button !== 0 || !e.isPrimary || drag.value) return;
  (e.currentTarget as HTMLElement).setPointerCapture(e.pointerId);
  drag.value = {
    from,
    to: from,
    id: e.pointerId,
    y: e.clientY,
    start: e.clientY,
  };
  track();
}
function drop(e: PointerEvent) {
  const d = drag.value;
  if (d?.id !== e.pointerId) return;
  d.y = e.clientY;
  cancelAnimationFrame(frame);
  track();
  cancel();
  move(d.from, d.to);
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
  <div ref="list" class="grid gap-4">
    <div
      v-for="(entry, i) in items"
      :key="key(entry)"
      class="block-card grid gap-3 rounded-xl p-3"
      :class="{ source: drag?.from === i, target: drag?.to === i }"
    >
      <div class="flex items-center gap-1">
        <button
          type="button"
          class="grip"
          :disabled="locked || items.length < 2"
          :aria-label="t('អូសដើម្បីរៀបលំដាប់', 'Drag to reorder')"
          @pointerdown="begin($event, i)"
          @pointermove="
            drag && drag.id === $event.pointerId && (drag.y = $event.clientY)
          "
          @pointerup="drop"
          @lostpointercapture="cancel"
          @pointercancel="cancel"
          @keydown.up.prevent="move(i, i - 1)"
          @keydown.down.prevent="move(i, i + 1)"
        >
          ⠿
        </button>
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
.source {
  opacity: 0.6;
}
.target {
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
