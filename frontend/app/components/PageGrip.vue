<script setup lang="ts">
const props = defineProps<{ label: string; entry?: HTMLElement }>();
const emit = defineEmits<{ move: [index: number] }>();
const { t } = useMarket();
let cancel: (() => void) | undefined;
onBeforeUnmount(() => cancel?.());
function start(e: PointerEvent) {
  if (e.button !== 0 || !e.isPrimary || cancel) return;
  const handle = e.currentTarget as HTMLElement;
  const group =
    props.entry?.parentElement ?? handle.closest<HTMLElement>("[data-blocks]")!;
  const rows = Array.from(
    group.querySelectorAll<HTMLElement>(
      props.entry ? ":scope > [data-entry]" : "[data-block]",
    ),
  );
  const scroll = group.closest<HTMLElement>("[data-outline],.properties");
  const view = handle.ownerDocument.defaultView!;
  let x = e.clientX,
    y = e.clientY,
    frame = 0,
    over: HTMLElement | undefined;
  handle.setPointerCapture(e.pointerId);
  function track() {
    if (Math.hypot(x - e.clientX, y - e.clientY) < 5 && !over) return;
    const bounds = scroll?.getBoundingClientRect();
    const dy =
      y < (bounds?.top ?? 0) + 48
        ? -10
        : y > (bounds?.bottom ?? view.innerHeight) - 48
          ? 10
          : 0;
    if (dy) (scroll ?? view).scrollBy({ top: dy, behavior: "instant" });
    const next = props.entry
      ? rows.find((row) => {
          const box = row.getBoundingClientRect();
          return (
            box.left <= x && x <= box.right && box.top <= y && y <= box.bottom
          );
        })
      : (rows.find((row) => row.getBoundingClientRect().bottom > y) ??
        rows.at(-1));
    if (next !== over) {
      over?.classList.remove("drop-here");
      over = next;
      over?.classList.add("drop-here");
    }
  }
  function tick() {
    track();
    frame = view.requestAnimationFrame(tick);
  }
  function move(ev: PointerEvent) {
    if (ev.pointerId === e.pointerId) {
      x = ev.clientX;
      y = ev.clientY;
    }
  }
  function end(ev: PointerEvent) {
    if (ev.pointerId !== e.pointerId) return;
    move(ev);
    track();
    cancel?.();
    if (over) emit("move", rows.indexOf(over));
  }
  cancel = () => {
    view.cancelAnimationFrame(frame);
    over?.classList.remove("drop-here");
    handle.removeEventListener("pointermove", move);
    handle.removeEventListener("pointerup", end);
    handle.removeEventListener("lostpointercapture", cancel!);
    cancel = undefined;
  };
  handle.addEventListener("pointermove", move);
  handle.addEventListener("pointerup", end);
  handle.addEventListener("lostpointercapture", cancel);
  tick();
}
</script>
<template>
  <!-- Only the grip owns the touch gesture. A native fling can swallow the next tap. -->
  <button
    type="button"
    class="section-grip"
    :aria-label="t('អូស', 'Drag') + ' ' + label"
    @touchstart.prevent
    @pointerdown.stop="start"
    @click.stop
  >
    ⠿
  </button>
</template>
<style scoped>
.section-grip {
  touch-action: none;
  cursor: grab;
  user-select: none;
  font-size: 22px;
  line-height: 1;
  min-width: 34px;
  height: 42px;
  border-radius: 8px;
}
.section-grip:hover {
  background: #ffffff40;
}
</style>
