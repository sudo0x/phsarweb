<script setup lang="ts">
import { useCart } from "@phsarweb/commerce";
import { family, premium, ordersEnabled } from "~/designs";
import type { Site } from "~/types";
const props = defineProps<{ site: Site; demo?: boolean; review?: string }>();
function photo(url: string) {
  return props.review && url.startsWith("/api/public/images/")
    ? url + "?review=" + props.review
    : url;
}
const { t } = useMarket();
const c = computed(() => ({
  ...props.site.content,
  products: props.site.content.products.filter((p) => !p.hidden),
  sections: (props.site.content.sections || []).filter((s) => !s.hidden),
}));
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
const { cart, lines, amount, adjust, clear } = useCart(() => c.value.products);
const contact = ref(""),
  done = ref(""),
  filter = ref("");
const { busy, error, run } = useTask();
function add(id: string, delta: number) {
  adjust(id, delta);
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
    clear();
    contact.value = "";
  });
}
</script>
<template>
  <div class="store" :class="site.design" :style="{ '--brand': c.color }">
    <DesignStage :design="site.design" :c="display" />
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
          :class="{ featured: p.featured }"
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
article .details {
  min-height: 110px;
}
.store .wrap {
  max-width: 94%;
}
</style>
