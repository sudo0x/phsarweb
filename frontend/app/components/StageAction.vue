<script setup lang="ts">
const props = defineProps<{ target?: string; compact?: boolean }>();
function follow(event: MouseEvent) {
  const store = (event.currentTarget as HTMLElement).closest(".store");
  const destination =
    store?.querySelector("#" + (props.target || "catalog")) ||
    store?.querySelector("#visit");
  destination?.scrollIntoView({ behavior: "smooth" });
}
</script>
<template>
  <component
    :is="compact ? 'span' : 'button'"
    type="button"
    class="jump"
    @click="follow"
    ><slot /> <span aria-hidden="true">↘</span></component
  >
</template>
