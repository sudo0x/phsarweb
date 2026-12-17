<script setup lang="ts">
import type { Site } from "~/types";
defineProps<{ site: Site }>();
const { t } = useMarket();
const desktop = ref(false);
const viewport = ref<HTMLElement>();
const space = ref(0);
const width = computed(() => (desktop.value ? 1280 : 390));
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
onBeforeUnmount(() => {
  observer?.disconnect();
  resize.disconnect();
});
</script>
<template>
  <div class="preview-frame">
    <div class="filters justify-center">
      <button
        type="button"
        :aria-pressed="!desktop"
        :class="{ active: !desktop }"
        @click="desktop = false"
      >
        {{ t("ទូរសព្ទ", "Mobile") }}
      </button>
      <button
        type="button"
        :aria-pressed="desktop"
        :class="{ active: desktop }"
        @click="desktop = true"
      >
        {{ t("កុំព្យូទ័រ", "Desktop") }}
      </button>
    </div>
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
      <Storefront :site="site" demo />
    </Teleport>
  </div>
</template>
<style scoped>
.preview-frame {
  background: #eeeef5;
  padding: 6px;
  position: sticky;
  top: 0;
  z-index: 4;
}
.device {
  position: relative;
  height: min(40dvh, 500px);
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
.filters {
  margin: 0 0 6px;
}
</style>
