<script setup lang="ts">
import { library } from "~/composables/usePageBlocks";
import type { BlockKind } from "~/types";
defineProps<{ disabled: boolean; cover: string }>();
defineEmits<{ add: [kind: BlockKind] }>();
const { label } = usePageBlocks();
const { t } = useMarket();
</script>
<template>
  <div class="library">
    <button
      v-for="kind in library"
      :key="kind"
      type="button"
      :disabled="disabled"
      @click="$emit('add', kind)"
    >
      <span class="miniature" :class="kind" aria-hidden="true">
        <template v-if="kind === 'GALLERY'">
          <img v-for="i in 3" :key="i" :src="cover" alt="" />
        </template>
        <template v-else>
          <UIcon v-if="kind === 'MAP'" name="i-lucide-map-pin" />
          <UIcon v-if="kind === 'REVIEW'" name="i-lucide-quote" />
          <UIcon v-if="kind === 'CONTACT'" name="i-lucide-mail" />
          <i></i><i></i><i v-if="kind === 'ABOUT'"></i>
        </template>
      </span>
      <span>{{ label(kind) }}</span>
    </button>
    <small v-if="disabled">{{
      t("អាចបន្ថែមបានរហូតដល់ ២៤ ផ្នែក។", "A page can contain up to 24 sections.")
    }}</small>
  </div>
</template>
<style scoped>
.library {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
  margin-block: 12px;
}
.library button {
  display: grid;
  align-content: start;
  gap: 6px;
  min-width: 0;
  border: 1px solid #e4e2ee;
  border-radius: 10px;
  padding: 6px;
  font-size: 13px;
  font-weight: 650;
  overflow-wrap: anywhere;
  background: #fff;
}
.library button:is(:hover, :focus-visible) {
  border-color: #6248d6;
  background: #f6f4ff;
}
.miniature {
  height: 55px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  background: #f1effb;
  color: #5d48bc;
  overflow: hidden;
}
.miniature i {
  height: 4px;
  border-radius: 5px;
  width: 68%;
  background: currentColor;
  opacity: 0.5;
}
.miniature i:first-of-type {
  width: 42%;
  height: 6px;
  opacity: 1;
}
.ABOUT {
  align-items: start;
  padding-left: 12%;
}
.ABOUT i:last-child {
  width: 58%;
}
.GALLERY {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 3px;
}
.GALLERY img {
  width: 100%;
  height: 55px;
  object-fit: cover;
}
.GALLERY img:first-child {
  object-position: left;
}
.GALLERY img:last-child {
  object-position: right;
}
.CONTACT {
  background: #e5f4ec;
  color: #236854;
}
.MAP {
  background: repeating-linear-gradient(40deg, #f0f1ef 0 10px, #fff 10px 13px);
  color: #3b5272;
}
.FOOTER {
  background: #25243e;
  color: #fff;
}
.library small {
  grid-column: 1/-1;
}
</style>
