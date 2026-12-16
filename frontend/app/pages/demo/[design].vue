<script setup lang="ts">
const { t, title, features } = useMarket();
const route = useRoute();
const { data } = await useCatalog();
const o = data.value?.find((x) => x.design === route.params.design);
if (!o) throw createError({ statusCode: 404 });
const mobile = ref(false);
</script>
<template>
  <main v-if="o">
    <div class="wrap flex flex-wrap gap-4 items-center justify-between py-5">
      <div>
        <h3>{{ title(o.design) }}</h3>
        <p>{{ features(o.design) }}</p>
      </div>
      <button
        class="btn secondary small hidden! md:flex!"
        @click="mobile = !mobile"
      >
        {{ mobile ? t("កុំព្យូទ័រ", "Desktop") : t("ទូរស័ព្ទ", "Mobile preview") }}
      </button>
      <NuxtLink :to="'/buy/' + o.design" class="btn"
        >{{ t("ជ្រើសរើស", "Choose") }} · ${{ o.setup }}</NuxtLink
      >
    </div>
    <iframe
      v-if="mobile"
      :src="'/sites/sample?design=' + o.design"
      class="mx-auto w-[390px] h-[720px] border rounded-3xl"
      title="Mobile demo"
    />
    <Storefront
      v-else
      :site="{ slug: '', design: o.design, content: o.sample, version: 0 }"
      demo
    />
  </main>
</template>
