<script setup lang="ts">
import { fields, type CanvasHit } from "~/utils/canvas";
import { inlineHistoryKey } from "~/composables/useBuilder";
const props = defineProps<{
  hit: CanvasHit;
  binding: { value: string; write: (value: string) => void };
  label: string;
}>();
const emit = defineEmits<{ finish: [cancel: boolean] }>();
const history = inject(inlineHistoryKey)!;
const input = ref<HTMLTextAreaElement>();
const multiline = ["text", "description", "storyText"].includes(
  props.hit.field,
);
const node = props.hit.node;
const view = node.ownerDocument.defaultView!;
let last = props.binding.value;
let composing = false,
  finished = false;
let resize: ResizeObserver | undefined;
function place() {
  const box = input.value;
  if (!box || !node.isConnected) return;
  const rect = node.getBoundingClientRect();
  const style = view.getComputedStyle(node);
  const width = Math.min(Math.max(rect.width, 112), view.innerWidth - 16);
  const left = Math.min(Math.max(rect.left, 8), view.innerWidth - width - 8);
  Object.assign(box.style, {
    fontFamily: style.fontFamily,
    fontWeight: style.fontWeight,
    fontSize: style.fontSize,
    fontStyle: style.fontStyle,
    letterSpacing: style.letterSpacing,
    textAlign: style.textAlign,
    lineHeight: style.lineHeight,
    width: width + "px",
    left: left + "px",
    height: "0px",
  });
  const height = Math.min(
    view.innerHeight * 0.55,
    Math.max(32, rect.height, box.scrollHeight + 2),
  );
  box.style.height = height + "px";
  box.style.top =
    Math.max(6, Math.min(rect.top, view.innerHeight - height - 6)) + "px";
}
function update() {
  if (composing || finished || !input.value) return;
  const value = input.value.value;
  const next = multiline ? value : value.replace(/[\r\n]+/g, " ");
  if (next !== last) {
    props.binding.write(next);
    last = next;
  }
  nextTick(place);
}
function finish(cancel = false) {
  if (finished) return;
  const el = input.value;
  if (!cancel && el) {
    composing = false;
    update();
  }
  finished = true;
  history.finish(cancel);
  emit("finish", cancel);
}
function key(e: KeyboardEvent) {
  if (composing || e.isComposing || e.keyCode === 229) return;
  if (
    e.key === "Escape" ||
    (e.key === "Enter" && (!multiline || e.metaKey || e.ctrlKey))
  ) {
    e.preventDefault();
    e.stopPropagation();
    finish(e.key === "Escape");
    if (node.isConnected) {
      if (!node.hasAttribute("tabindex")) node.tabIndex = -1;
      node.focus({ preventScroll: true });
    }
  }
}
onMounted(() => {
  const box = input.value!;
  history.begin();
  box.value = props.binding.value;
  place();
  box.focus({ preventScroll: true });
  const offset = Math.min(props.hit.offset, box.value.length);
  box.setSelectionRange(offset, offset);
  resize = new ResizeObserver(place);
  resize.observe(node);
  view.addEventListener("resize", place);
  view.addEventListener("scroll", place, true);
});
onBeforeUnmount(() => {
  if (!finished) history.finish(false);
  resize?.disconnect();
  view.removeEventListener("resize", place);
  view.removeEventListener("scroll", place, true);
});
defineExpose({ finish });
</script>
<template>
  <textarea
    ref="input"
    class="inline-text"
    :aria-label="label"
    :maxlength="fields[hit.field]"
    rows="1"
    @compositionstart="composing = true"
    @compositionend="
      composing = false;
      update();
    "
    @input="update"
    @keydown="key"
    @blur="finish()"
  />
</template>
<style scoped>
textarea.inline-text {
  position: fixed;
  z-index: 2147483647;
  display: block;
  resize: none;
  box-sizing: border-box;
  margin: 0;
  padding: 0;
  border: 0;
  border-radius: 3px;
  outline: 3px solid #6544e8;
  background: #fff;
  color: #19182b;
  caret-color: #5232c9;
  box-shadow: 0 5px 16px #22184b24;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  min-width: 0;
  min-height: 0;
}
</style>
