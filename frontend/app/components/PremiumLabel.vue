<script setup lang="ts">
import { premium, type Design } from "~/designs";
defineProps<{ design: Design }>();
const { t } = useMarket();
</script>
<template>
  <span v-if="premium(design)" class="premium-label"
    ><span aria-hidden="true">✦</span> {{ t("ព្រីមៀម", "Premium") }}</span
  >
</template>
<style scoped>
.premium-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 3px 10px;
  border: 1px solid #dfc189;
  background: #fff5db;
  color: #704309;
  font-size: 13px;
  line-height: 1.6;
  font-weight: 750;
  border-radius: 50px;
  margin: 0 0 8px;
}
</style>
