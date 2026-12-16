<script setup lang="ts">
const { t, title } = useMarket();
const route = useRoute();
const { data } = await useCatalog();
const o = data.value?.find((x) => x.design === route.params.design);
if (!o) throw createError({ statusCode: 404 });
const width = ref(0);
const name = ref(String(route.query.name || "").slice(0, 90));
const color = ref(o.sample.color);
const previewUrl = computed(
  () =>
    "/sites/sample?" +
    new URLSearchParams({
      design: o.design,
      name: name.value,
      color: color.value,
    }).toString(),
);
const devices = computed(() => [
  { size: 0, label: t("កុំព្យូទ័រ", "Desktop"), icon: "i-lucide-monitor" },
  { size: 768, label: t("ថេប្លេត", "Tablet"), icon: "i-lucide-tablet" },
  { size: 390, label: t("ទូរស័ព្ទ", "Mobile"), icon: "i-lucide-smartphone" },
]);
</script>
<template>
  <main v-if="o">
    <div class="wrap line py-5">
      <NuxtLink :to="'/templates/' + o.design"
        ><h3>{{ title(o.design) }} ↗</h3></NuxtLink
      >
      <label
        ><input
          :aria-label="t('ឈ្មោះ', 'Your name')"
          v-model.trim="name"
          :placeholder="o.sample.name"
          maxlength="90"
      /></label>
      <label><input type="color" aria-label="Color" v-model="color" /></label>
      <div class="filters hidden md:flex">
        <button
          v-for="d in devices"
          :key="d.size"
          :aria-label="d.label"
          :title="d.label"
          :class="{ active: width === d.size }"
          @click="width = d.size"
        >
          <UIcon :name="d.icon" />
        </button>
      </div>
      <NuxtLink :to="{ path: '/buy/' + o.design, query: { name } }" class="btn"
        >{{ t("ជ្រើសរើស", "Choose") }} · ${{ o.setup }}</NuxtLink
      >
    </div>
    <div v-if="width" class="bg-gray-100 py-6">
      <iframe
        :src="previewUrl"
        :style="{ width: width + 'px' }"
        class="mx-auto max-w-full h-[740px] border rounded-3xl bg-white"
        title="Device preview"
      />
    </div>
    <Storefront
      v-else
      :site="{
        slug: '',
        design: o.design,
        content: { ...o.sample, name: name || o.sample.name, color },
        version: 0,
      }"
      demo
    />
  </main>
</template>
