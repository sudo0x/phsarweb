<script setup lang="ts">
import type { Site } from "~/types";
const props = defineProps<{
  site: Site;
  desktop: boolean;
  editing: boolean;
  selected: string;
}>();
const emit = defineEmits<{
  select: [id: string];
  move: [from: number, to: number];
  add: [];
}>();
const { t } = useMarket();

const viewport = ref<HTMLElement>();
const space = ref(0);
const width = computed(() => (props.desktop ? 1280 : 390));
const scale = computed(() =>
  Math.min(1, (space.value || width.value) / width.value),
);
let resize: ResizeObserver;
onMounted(() => {
  resize = new ResizeObserver(([box]) => {
    if (box) space.value = box.contentRect.width;
  });
  resize.observe(viewport.value!);
});
const target = shallowRef<HTMLElement>();
const frame = ref<HTMLIFrameElement>();
let observer: MutationObserver | undefined;
function connect() {
  const doc = frame.value?.contentDocument;
  if (!doc) return;
  // Template CSS can arrive after the async hero component mounts.
  const copied = new WeakSet<Element>();
  function styles() {
    document.head
      .querySelectorAll('style,link[rel="stylesheet"]')
      .forEach((node) => {
        if (!copied.has(node)) {
          doc!.head.append(node.cloneNode(true));
          copied.add(node);
        }
      });
  }
  styles();
  observer?.disconnect();
  observer = new MutationObserver(styles);
  observer.observe(document.head, { childList: true });
  doc.documentElement.lang = document.documentElement.lang;
  target.value = doc.body;
}
function reveal(id: string) {
  nextTick(() =>
    target.value
      ?.querySelector('[data-block="' + CSS.escape(id) + '"]')
      ?.scrollIntoView({ behavior: "instant", block: "start" }),
  );
}
defineExpose({ reveal });
onBeforeUnmount(() => {
  observer?.disconnect();
  resize.disconnect();
});
</script>
<template>
  <div class="preview-frame">
    <div ref="viewport" class="device">
      <iframe
        ref="frame"
        srcdoc="<!doctype html><html><head></head><body></body></html>"
        :title="t('មើលជាមុន', 'Website preview')"
        :style="{
          width: width + 'px',
          height: 100 / scale + '%',
          transform: 'translateX(-50%) scale(' + scale + ')',
        }"
        @load="connect"
      />
    </div>
    <Teleport v-if="target" :to="target">
      <Storefront
        :site="site"
        demo
        :editing="editing"
        :selected="selected"
        @select="emit('select', $event)"
        @move="(from, to) => emit('move', from, to)"
        @add="emit('add')"
      />
    </Teleport>
  </div>
</template>
<style scoped>
.preview-frame {
  background: #eeeef5;
  padding: 0;
  height: 100%;
  max-height: none;
  min-width: 0;
  border: 0;
  border-radius: 0;
}
.device {
  position: relative;
  height: 100%;
  overflow: hidden;
}
iframe {
  position: absolute;
  left: 50%;
  top: 0;
  transform-origin: top center;
  max-width: none;
  background: white;
  border: 0;
}
</style>
