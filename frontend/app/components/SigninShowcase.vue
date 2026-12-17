<script setup lang="ts">
const { t } = useMarket();
const { data } = useCatalog();
const desktop = computed(
  () => data.value?.find((o) => o.design === "CAFE") ?? data.value?.[0],
);
const phone = computed(
  () => data.value?.find((o) => o.design === "WEDDING") ?? desktop.value,
);
</script>

<template>
  <aside class="signin-showcase">
    <p class="signin-intro">
      {{ t("គ្រប់គ្រងគេហទំព័ររបស់អ្នក", "Manage your website") }}
      <strong>{{ t("នៅកន្លែងតែមួយ", "in one place.") }}</strong>
    </p>
    <ul>
      <li>
        <UIcon name="i-lucide-palette" aria-hidden="true" />{{
          t("កែរចនាប័ទ្ម", "Customize your site")
        }}
      </li>
      <li>
        <UIcon name="i-lucide-shopping-bag" aria-hidden="true" />{{
          t("គ្រប់គ្រងការបញ្ជាទិញ", "Manage orders")
        }}
      </li>
      <li>
        <UIcon name="i-lucide-chart-no-axes-column" aria-hidden="true" />{{
          t("មើលចំនួនទស្សនា", "Track views")
        }}
      </li>
    </ul>
    <div v-if="desktop && phone" class="showcase" aria-hidden="true" inert>
      <div class="halo" />
      <div class="desktop">
        <MiniSite :design="desktop.design" :sample="desktop.sample" />
      </div>
      <div class="phone">
        <div class="speaker" />
        <MiniSite :design="phone.design" :sample="phone.sample" />
      </div>
    </div>
  </aside>
</template>
<style scoped>
.signin-showcase {
  min-width: 0;
  text-align: center;
}
.signin-intro {
  font-size: clamp(32px, 3.1vw, 44px);
  font-weight: 800;
  line-height: 1.2;
  letter-spacing: -0.04em;
}
.signin-intro:lang(km) {
  line-height: 1.55;
  letter-spacing: normal;
  font-size: clamp(30px, 2.7vw, 38px);
}
.signin-intro strong {
  display: block;
  color: var(--accent);
}
ul,
li {
  display: flex;
  align-items: center;
  justify-content: center;
}
ul {
  flex-wrap: wrap;
  gap: 8px 18px;
  margin: 18px 0 38px;
  color: #474563;
  font-weight: 600;
  font-size: 14px;
}
li {
  gap: 6px;
}
li span {
  color: var(--accent);
  font-size: 18px;
}
.showcase {
  width: min(94%, 500px);
  margin: auto;
}
</style>
