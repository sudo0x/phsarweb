<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { ClassicBanner } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <template v-if="compact"
    ><div class="mini-nav">
      <b>FORMA</b><span>New in　 Shop　 Lookbook　　 ♡　 Bag</span>
    </div>
    <div class="collection">
      <div>
        <span>NEW SEASON</span>
        <h3>Everyday<br />essentials.</h3>
        <small>Shop now　→</small>
      </div>
      <img src="/images/model.jpg" /></div
  ></template>
  <ClassicBanner v-else :c="c" />
</template>
<style src="./theme.css"></style>
