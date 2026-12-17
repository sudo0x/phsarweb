<script setup lang="ts">
import type { CanvasHit, InspectorTab } from "~/utils/canvas";
const props = defineProps<{
  hit: CanvasHit;
  label: string;
  writing: boolean;
  position: number;
  count: number;
  scale: number;
}>();
const emit = defineEmits<{
  finish: [cancel: boolean];
  inspect: [tab: InspectorTab];
  shift: [to: number];
  clear: [];
}>();
const { t } = useMarket();
const entry = computed(
  () => props.hit.node.closest<HTMLElement>("[data-entry]") ?? undefined,
);
const bar = ref<HTMLElement>();
const place = ref({});
const view = props.hit.node.ownerDocument.defaultView!;
function locate() {
  const box = bar.value;
  if (!box) return;
  const rect = props.hit.node.getBoundingClientRect();
  // Counteract preview scaling so the handles keep a usable touch target.
  const zoom = Math.min(1 / props.scale, view.innerWidth / 354);
  const w = view.innerWidth / zoom,
    h = view.innerHeight / zoom;
  const x = Math.max(
    6,
    Math.min(
      (rect.left + rect.width / 2) / zoom - box.offsetWidth / 2,
      w - box.offsetWidth - 6,
    ),
  );
  const above = rect.top / zoom - box.offsetHeight - 14;
  const below = rect.bottom / zoom + 14;
  const y =
    above >= 8
      ? above
      : below + box.offsetHeight < h - 8
        ? below
        : h - box.offsetHeight - 10;
  place.value = {
    zoom,
    left: x + "px",
    top: Math.min(h - box.offsetHeight - 8, Math.max(8, y)) + "px",
  };
}
let resize: ResizeObserver;
watch(() => props.scale, locate, { flush: "post" });
onMounted(() => {
  resize = new ResizeObserver(locate);
  resize.observe(bar.value!);
  resize.observe(props.hit.node);
  locate();
  view.addEventListener("scroll", locate);
  view.addEventListener("resize", locate);
});
onBeforeUnmount(() => {
  resize.disconnect();
  view.removeEventListener("scroll", locate);
  view.removeEventListener("resize", locate);
});
</script>
<template>
  <div
    class="context-tools"
    role="group"
    :aria-label="label"
    ref="bar"
    :style="place"
    @mousedown.prevent
  >
    <template v-if="writing">
      <strong>{{ label }}</strong>
      <button @click="emit('finish', true)">{{ t("បោះបង់", "Cancel") }}</button>
      <button class="accept" @click="emit('finish', false)">
        ✓ {{ t("រួចរាល់", "Done") }}
      </button>
    </template>
    <template v-else>
      <PageGrip
        v-if="entry && count > 1"
        :entry="entry"
        :label="label"
        @move="emit('shift', $event)"
        @keydown.up.prevent="emit('shift', position - 1)"
        @keydown.down.prevent="emit('shift', position + 1)"
      />
      <button
        :aria-label="t('ផ្លាស់ទៅមុន', 'Move earlier')"
        :disabled="position <= 0"
        @click="emit('shift', position - 1)"
      >
        ←
      </button>
      <button
        :aria-label="t('ផ្លាស់ទៅក្រោយ', 'Move later')"
        :disabled="position >= count - 1"
        @click="emit('shift', position + 1)"
      >
        →
      </button>
      <button @click="emit('inspect', 'content')">{{ t("កែ", "Edit") }}</button>
      <button @click="emit('inspect', 'style')">
        {{ t("រចនាប័ទ្ម", "Style") }}
      </button>
      <button @click="emit('inspect', 'layout')">
        {{ t("ប្លង់", "Layout") }}
      </button>
      <button :aria-label="t('បិទ', 'Close')" @click="emit('clear')">×</button>
    </template>
  </div>
</template>
<style scoped>
.context-tools {
  position: fixed;
  z-index: 10000;
  width: max-content;
  display: flex;
  align-items: center;
  max-width: 96%;
  flex-wrap: wrap;
  justify-content: center;
  white-space: nowrap;
  background: #242139;
  color: white;
  box-shadow: 0 6px 28px #1510293d;
  border-radius: 15px;
  padding: 5px;
  gap: 2px;
  font-size: 15px;
}
.context-tools button:disabled {
  opacity: 0.45;
}
.context-tools button:focus-visible {
  outline: 2px solid white;
}
.context-tools strong {
  color: #f4f2ff;
  padding: 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
}
.context-tools button {
  min-height: 42px;
  min-width: 36px;
  border-radius: 10px;
  font-weight: 650;
  padding: 5px 10px;
}
.context-tools button:hover {
  background: #ffffff20;
}
.context-tools .accept {
  background: #6544dd;
}
@media (max-width: 480px) {
  .context-tools button {
    padding: 4px 7px;
    font-size: 14px;
  }
}
</style>
