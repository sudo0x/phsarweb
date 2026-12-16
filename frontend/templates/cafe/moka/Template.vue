<script setup lang="ts">
import type { TemplateProps } from "@phsarweb/template-core";
import { ClassicBanner } from "@phsarweb/ui";
defineProps<TemplateProps>();
</script>
<template>
  <template v-if="compact"
    ><div class="photo">
      <div class="mini-nav">
        <b>☕ Moka</b><span>Our menu　 About　 Visit us</span>
      </div>
      <h3>Good coffee,<br />slow mornings.</h3>
      <small>View menu　↗</small>
    </div>
    <div class="mini-bottom">
      Our favorites
      <div>
        <img src="/images/latte.jpg" /><img src="/images/cake.jpg" /><img
          src="/images/coffee.jpg"
        />
      </div></div
  ></template>
  <ClassicBanner v-else :c="c" />
</template>
<style src="./theme.css"></style>
