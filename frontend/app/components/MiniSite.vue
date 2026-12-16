<script setup lang="ts">
import { premium } from "~/designs";
import type { Design, Content } from "~/types";
defineProps<{ design: Design; sample?: Content }>();
</script>
<template>
  <div class="mini" :class="design">
    <div class="browser">
      <i /><i /><i /><span /><UIcon name="i-lucide-rotate-cw" />
    </div>
    <DesignStage
      v-if="premium(design) && sample"
      :design="design"
      :c="sample"
      compact
    />
    <template v-if="design === 'CAFE'"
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
    <div v-if="design === 'WEDDING'" class="invitation">
      <span>THE WEDDING OF</span>
      <h3>Dara &amp; Sopheak</h3>
      <em>18 · 12 · 2027</em><img src="/images/wedding.jpg" />
    </div>
    <DesignStage
      v-if="premium(design) && sample"
      :design="design"
      :c="sample"
      compact
    />
    <template v-if="design === 'SHOP'"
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
  </div>
</template>
