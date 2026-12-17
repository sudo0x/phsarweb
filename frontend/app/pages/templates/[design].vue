<script setup lang="ts">
const { t, title, category, features } = useMarket();
const route = useRoute();
const { data } = await useCatalog();
const offer = data.value?.find((o) => o.design === route.params.design);
if (!offer) throw createError({ statusCode: 404 });
const name = ref("");
useHead({ title: title(offer.design) + " · PhsarWeb" });
</script>
<template>
  <main v-if="offer" class="wrap section">
    <NuxtLink to="/#templates">← {{ t("ត្រឡប់ទៅគំរូ", "All templates") }}</NuxtLink>
    <section class="product-page">
      <div class="art" :class="offer.design">
        <MiniSite :sample="offer.sample" :design="offer.design" />
      </div>
      <div>
        <span class="eyebrow">{{ category(offer.design) }}</span>
        <PremiumLabel :design="offer.design" />
        <h1>{{ title(offer.design) }}</h1>
        <h3>${{ offer.setup }} · {{ t("ថ្លៃរៀបចំ", "Setup") }}</h3>
        <p>
          {{
            offer.monthly
              ? "$" +
                offer.monthly +
                t(" ក្នុងមួយខែចាប់ពីខែទីពីរ", " per month from month two")
              : t("រួមបញ្ចូលការបង្ហោះ ១ ឆ្នាំ", "One year of hosting included")
          }}
        </p>
        <ul class="my-5">
          <li
            v-for="feature in features(offer.design).split(' · ')"
            :key="feature"
          >
            ✓ {{ feature }}
          </li>
          <li>✓ {{ t("មើលមុនបើកដំណើរការ", "Private review before launch") }}</li>
        </ul>
        <label
          >{{ t("សាកល្បងឈ្មោះរបស់អ្នក", "Try your own name")
          }}<input
            v-model.trim="name"
            :placeholder="offer.sample.name"
            maxlength="90"
        /></label>
        <div class="flex gap-3 flex-wrap mt-5">
          <NuxtLink
            class="btn"
            :to="{ path: '/demo/' + offer.design, query: { name } }"
            >{{ t("មើលគំរូ", "Preview design") }}<UIcon name="i-lucide-eye"
          /></NuxtLink>
          <NuxtLink
            class="btn secondary"
            :to="{ path: '/buy/' + offer.design, query: { name } }"
            >{{ t("ជ្រើសរើស", "Choose") }} · ${{ offer.setup }}</NuxtLink
          >
        </div>
      </div>
    </section>
  </main>
</template>
