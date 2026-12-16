<script setup lang="ts">
import { family, premium, ordersEnabled } from "~/designs";
import type { Site } from "~/types";
const props = defineProps<{ site: Site; demo?: boolean; review?: string }>();
function photo(url: string) {
  return props.review && url.startsWith("/api/public/images/")
    ? url + "?review=" + props.review
    : url;
}
const { t } = useMarket();
const c = computed(() => props.site.content);
const shop = computed(() => ordersEnabled(props.site.design));
const isPremium = computed(() => premium(props.site.design));
const kind = computed(() => family(props.site.design));
const display = computed(() => ({
  ...c.value,
  cover: photo(c.value.cover),
  logo: c.value.logo ? photo(c.value.logo) : null,
  sections: (c.value.sections || []).map((entry) => ({
    ...entry,
    image: photo(entry.image),
  })),
  products: c.value.products.map((p) => ({ ...p, image: photo(p.image) })),
}));
const cart = reactive<Record<string, number>>({});
const lines = computed(() => c.value.products.filter((p) => cart[p.id]));
const amount = computed(() =>
  lines.value.reduce((sum, p) => sum + p.price * (cart[p.id] || 0), 0),
);
const contact = ref(""),
  done = ref(""),
  filter = ref("");
const { busy, error, run } = useTask();
function add(id: string, delta: number) {
  const count = (cart[id] || 0) + delta;
  if (count <= 0) delete cart[id];
  else
    cart[id] = Math.min(
      count,
      99,
      c.value.products.find((p) => p.id === id)?.stock ?? 99,
    );
  done.value = "";
}
function order() {
  run(async () => {
    done.value = props.demo
      ? t("សាកល្បងតែប៉ុណ្ណោះ", "Demo only")
      : await mutate<string>(
          "/api/public/sites/" + props.site.slug + "/orders",
          {
            contact: contact.value,
            items: { ...cart },
            version: props.site.version,
          },
        );
    Object.keys(cart).forEach((id) => delete cart[id]);
    contact.value = "";
  });
}
</script>
<template>
  <div class="store" :class="site.design" :style="{ '--brand': c.color }">
    <DesignStage v-if="isPremium" :design="site.design" :c="display" />
    <div v-else class="banner">
      <div>
        <span v-if="site.design === 'WEDDING'">THE WEDDING OF</span>
        <img v-if="c.logo" class="store-logo" :src="photo(c.logo)" alt="Logo" />
        <h1>{{ c.name }}</h1>
        <p>{{ c.description }}</p>
        <div class="mt-5">{{ c.hours }}</div>
        <a
          v-if="c.location"
          class="underline"
          :href="
            'https://www.google.com/maps/search/?api=1&query=' +
            encodeURIComponent(c.location)
          "
          target="_blank"
          rel="noopener"
          >{{ c.location }} ↗</a
        >
        <div v-if="c.telegram" class="mt-5">
          <a :href="'https://t.me/' + c.telegram" class="btn">Telegram ↗</a>
        </div>
      </div>
      <img :src="photo(c.cover)" :alt="c.name" />
    </div>
    <ShowcaseSections
      v-if="isPremium && display.sections.length"
      :design="site.design"
      :sections="display.sections"
    />
    <section
      id="catalog"
      v-if="c.products.length"
      class="wrap section"
      :class="{ 'premium-list': isPremium }"
    >
      <div class="section-head">
        <h2>
          {{
            kind === "fashion" ? t("ទំនិញ", "Collection") : t("ម៉ឺនុយ", "Our menu")
          }}
        </h2>
        <div class="filters">
          <button :class="{ active: !filter }" @click="filter = ''">
            {{ t("ទាំងអស់", "All") }}</button><button
            v-for="cat in new Set(c.products.map((p) => p.category))"
            :key="cat"
            :class="{ active: filter === cat }"
            @click="filter = cat"
          >
            {{ cat }}
          </button>
        </div>
      </div>
      <div class="cards">
        <article
          v-for="p in c.products.filter(
            (p) => !filter || p.category === filter,
          )"
          :key="p.id"
        >
          <img
            class="w-full h-60 object-cover"
            :src="photo(p.image)"
            :alt="p.name"
          />
          <div class="details">
            <small v-if="isPremium">{{ p.category }}</small>
            <h3>{{ p.name }}</h3>
            ${{ Number(p.price).toFixed(2) }}
            <div v-if="!p.available || p.stock === 0">
              {{ t("អស់ស្តុក", "Sold out") }}
            </div>
            <button
              v-else-if="shop"
              class="btn small float-right"
              @click="add(p.id, 1)"
            >
              + {{ t("ដាក់ក្នុងកន្ត្រក", "Add to cart") }}
            </button>
          </div>
        </article>
      </div>
      <form v-if="lines.length" class="panel" @submit.prevent="order">
        <h3>{{ t("កន្ត្រក", "Cart") }} · ${{ amount.toFixed(2) }}</h3>
        <div v-for="p in lines" :key="p.id" class="flex items-center gap-4">
          {{ p.name
          }}<button type="button" class="btn small" @click="add(p.id, -1)">
            −</button
          >{{ cart[p.id]
          }}<button type="button" class="btn small" @click="add(p.id, 1)">
            +
          </button>
        </div>
        <label
          >{{ t("លេខទូរស័ព្ទ ឬ Telegram", "Phone or Telegram")
          }}<input v-model.trim="contact" required maxlength="120"
        /></label>
        <button :disabled="busy" class="btn">
          {{
            demo
              ? t("សាកល្បងបញ្ជាទិញ", "Simulate order")
              : t("បញ្ជាទិញ", "Send order request")
          }}
        </button>
        <p class="error">{{ error }}</p>
      </form>
      <p v-if="done" class="panel">
        {{ t("បានទទួលសំណើ", "Order received") }} · {{ done }}
      </p>
    </section>
    <footer v-if="isPremium" id="visit" class="design-footer">
      <b>{{ c.name }}</b><span v-if="c.hours">{{ c.hours }}</span>
      <a
        v-if="c.location"
        :href="
          'https://www.google.com/maps/search/?api=1&query=' +
          encodeURIComponent(c.location)
        "
        rel="noopener"
        target="_blank"
        >{{ c.location }} ↗</a
      >
      <a v-if="c.telegram" :href="'https://t.me/' + c.telegram">Telegram ↗</a>
    </footer>
  </div>
</template>
<style scoped>
.store {
  color: var(--brand);
  overflow-wrap: anywhere;
  --accent: var(--brand);
}
.banner {
  display: grid;
  grid-template-columns: 1fr 1fr;
  align-items: center;
  background: #f4f1e9;
}
.banner > div {
  padding: 9%;
}
.banner h1 {
  font:
    normal clamp(42px, 6vw, 92px)/1.3 Georgia,
    "Kantumruy Pro Variable",
    serif;
  letter-spacing: 0;
}
.banner p {
  color: inherit;
  font-size: 20px;
  white-space: pre-line;
}
.banner img {
  width: 100%;
  height: 55vh;
  object-fit: cover;
}
.CAFE .banner {
  background: var(--brand);
  color: #fff6e9;
}
.CAFE .banner a {
  border-color: white;
}
.SHOP h1 {
  font-family: inherit;
  font-weight: 800;
  text-transform: uppercase;
}
.WEDDING .banner {
  text-align: center;
  min-height: 80vh;
  background: #fff8f3;
}
.WEDDING h1 {
  font-style: italic;
}
.WEDDING img {
  width: 80%;
  margin: auto;
  border-radius: 50% 50% 0 0;
}
article .details {
  min-height: 110px;
}
@media (max-width: 700px) {
  .banner {
    grid-template-columns: 1fr;
  }
  .banner img {
    height: 36vh;
  }
}
.banner img.store-logo {
  width: 76px;
  height: 76px;
  object-fit: contain;
  border-radius: 14px;
  background: white;
  margin: 0 0 18px;
}
.store .wrap {
  max-width: 94%;
}
</style>
