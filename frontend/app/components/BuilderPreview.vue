<script setup lang="ts">
import {
  type CanvasHit,
  type InspectorTab,
  type Selection,
  entryIndex,
  textBinding,
} from "~/utils/canvas";
import type { Site } from "~/types";
const props = defineProps<{
  site: Site;
  width: number;
  zoom: number;
  locked: boolean;
  editing: boolean;
  selected: string;
}>();
const emit = defineEmits<{
  select: [id: string];
  move: [from: number, to: number];
  add: [];
  focus: [selection: Selection, tab: InspectorTab, open: boolean];
}>();
const { t } = useMarket();

const viewport = ref<HTMLElement>();
const space = ref(0);
const width = computed(() => props.width);
const scale = computed(() =>
  props.zoom
    ? props.zoom / 100
    : Math.min(1, (space.value || width.value) / width.value),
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
const { blocks } = usePageBlocks();
const layout = computed(() => blocks(props.site));
const hit = shallowRef<CanvasHit>();
const inline = ref<{ finish: (cancel?: boolean) => void }>();
const binding = shallowRef<ReturnType<typeof textBinding>>();
const block = computed(() => layout.value.find((b) => b.id === hit.value?.id));
const fieldLabel = computed(
  () =>
    ({
      name: t("ឈ្មោះ", "Name"),
      description: t("ការពិពណ៌នា", "Description"),
      hours: t("ម៉ោង", "Hours"),
      location: t("ទីតាំង", "Location"),
      title: t("ចំណងជើង", "Heading"),
      text: t("អត្ថបទ", "Section text"),
      product: t("ឈ្មោះផលិតផល", "Item name"),
      category: t("ប្រភេទ", "Category"),
      storyTitle: t("ចំណងជើង", "Title"),
      storyText: t("ព័ត៌មានលម្អិត", "Details"),
      cover: t("រូបគម្រប", "Cover"),
      logo: t("ឡូហ្គោ", "Logo"),
      price: t("តម្លៃ", "Price"),
      photo: t("រូបភាព", "Photo"),
      image: t("រូបភាព", "Image"),
    })[hit.value?.field ?? "name"],
);
function clear() {
  inline.value?.finish();
  hit.value?.node.removeAttribute("data-picked");
  hit.value = undefined;
  binding.value = undefined;
}
function inspect(tab: InspectorTab, open = true) {
  const h = hit.value;
  if (!h) return;
  emit("focus", { id: h.id, field: h.field, entry: h.entry }, tab, open);
}
function pick(h: CanvasHit) {
  if (props.locked) return;
  clear();
  const b = layout.value.find((b) => b.id === h.id);
  if (!b) return;
  hit.value = h;
  h.node.setAttribute("data-picked", "");
  binding.value = textBinding(props.site, b, h, layout.value);
  inspect("content", false);
  if (!binding.value) restore();
}
function restore() {
  const node = hit.value?.node;
  if (!node?.isConnected) return;
  if (!node.hasAttribute("tabindex")) node.tabIndex = -1;
  node.focus({ preventScroll: true });
}
const rows = computed(() => {
  const c = props.site.content;
  if (hit.value?.entry === undefined) return layout.value;
  if (block.value?.kind === "GALLERY") return block.value.photos ?? [];
  return block.value?.kind === "MENU"
    ? c.products.filter((p) => !p.hidden)
    : c.sections.filter((s) => !s.hidden);
});
const position = computed(() => {
  const h = hit.value,
    b = block.value;
  if (!h || !b) return -1;
  if (h.entry === undefined) return layout.value.indexOf(b);
  return rows.value.findIndex(
    (_, i) => entryIndex(props.site, b, i) === h.entry,
  );
});
function shift(to: number) {
  const h = hit.value,
    b = block.value;
  if (
    props.locked ||
    !h ||
    !b ||
    to < 0 ||
    to >= rows.value.length ||
    to === position.value
  )
    return;
  if (h.entry === undefined) {
    emit("move", position.value, to);
    return;
  }
  const c = props.site.content;
  const list =
    b.kind === "GALLERY"
      ? b.photos
      : b.kind === "MENU"
        ? c.products
        : c.sections;
  if (!list) return;
  const destination = entryIndex(props.site, b, to);
  if (destination < 0 || h.entry < 0 || position.value < 0) return;
  function reorder<T>(items: T[], from: number) {
    const moved = items.splice(from, 1)[0]!;
    items.splice(destination, 0, moved);
  }
  reorder<string | import("~/types").Product | import("~/types").Section>(
    list,
    h.entry,
  );
  const field = h.field;
  clear();
  nextTick(() => {
    const row = target.value?.querySelector<HTMLElement>(
      '[data-block="' + CSS.escape(b.id) + '"] [data-entry="' + to + '"]',
    );
    const node =
      row?.querySelector<HTMLElement>('[data-field="' + field + '"]') ?? row;
    if (node) {
      hit.value = { ...h, node, entry: destination };
      node.setAttribute("data-picked", "");
      node.scrollIntoView({ block: "nearest", behavior: "instant" });
      inspect("content", false);
      restore();
    }
  });
}
watch(
  () => [props.editing, props.width, props.site.content] as const,
  ([on, width, c], [, w, old]) => {
    if (!on || width !== w || c !== old) clear();
  },
);
watch(
  () => props.selected,
  (id) => {
    if (hit.value?.id !== id) clear();
  },
);
watch(
  () => props.site.content,
  () => {
    const h = hit.value;
    if (!h || binding.value) return;
    const i = h.node.closest<HTMLElement>("[data-entry]")?.dataset.entry;
    if (
      !h.node.isConnected ||
      (i !== undefined && Number(i) !== position.value)
    )
      clear();
  },
  { deep: true, flush: "post" },
);
defineExpose({ reveal, clear });

onBeforeUnmount(() => {
  observer?.disconnect();
  resize.disconnect();
});
</script>
<template>
  <div class="preview-frame">
    <div ref="viewport" class="device">
      <div class="screen" :style="{ width: width * scale + 'px' }">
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
    </div>
    <Teleport v-if="target" :to="target">
      <Storefront
        :site="site"
        :style="{ '--control-zoom': Math.min(1 / scale, width / 354) }"
        demo
        :editing="editing"
        :selected="selected"
        @select="
          clear();
          emit('select', $event);
        "
        @hit="pick"
        @move="(from, to) => emit('move', from, to)"
        @add="emit('add')"
      />
      <InlineText
        v-if="hit && binding"
        :key="hit.id + hit.field + hit.entry"
        ref="inline"
        :hit="hit"
        :binding="binding"
        :label="fieldLabel"
        @finish="binding = undefined"
      />
      <CanvasTools
        v-if="hit && editing && !locked"
        :key="hit.id + hit.field + hit.entry"
        :hit="hit"
        :writing="!!binding"
        :scale="scale"
        :label="fieldLabel"
        :position="position"
        :count="rows.length"
        @finish="
          inline?.finish($event);
          restore();
        "
        @clear="clear"
        @shift="shift"
        @inspect="inspect"
      />
    </Teleport>
  </div>
</template>
<style scoped>
.preview-frame {
  background:
    radial-gradient(#d8d7e6 1px, transparent 1px) 0 0/14px 14px,
    #f4f4fa;
  padding: 0;
  height: 100%;
  max-height: none;
  min-width: 0;
  border: 0;
  border-radius: 0;
}
.device {
  height: 100%;
  overflow: auto hidden;
}
.screen {
  position: relative;
  height: 100%;
  max-width: none;
  margin-inline: auto;
  overflow: clip;
  background: white;
  box-shadow: 0 3px 28px #27204921;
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
