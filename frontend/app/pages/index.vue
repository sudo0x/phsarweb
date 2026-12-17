<script setup lang="ts">
import { premium, family, designKeys, type Category } from "~/designs";
const { t, category, title, features } = useMarket();
const { data, error, refresh } = await useCatalog();
const featuredCafe = computed(
  () => data.value?.find((o) => o.design === "CAFE") ?? data.value?.[0],
);
const featuredInvitation = computed(
  () => data.value?.find((o) => o.design === "WEDDING") ?? data.value?.[0],
);
const filter = ref<Category | null>(null);
const groups = computed(() =>
  designKeys.filter(
    (design, i, all) =>
      all.findIndex((d) => family(d) === family(design)) === i &&
      data.value?.some((o) => family(o.design) === family(design)),
  ),
);
const query = ref(""),
  budget = ref(0),
  sort = ref("featured");
const lowest = computed(() =>
  Math.min(...(data.value || []).map((o) => o.setup)),
);
const visible = computed(() => {
  const rows = (data.value || []).filter(
    (o) =>
      (!filter.value || family(o.design) === filter.value) &&
      (!budget.value || o.setup <= budget.value) &&
      [
        title(o.design),
        category(o.design),
        features(o.design),
        o.design,
        premium(o.design) ? "ព្រីមៀម Premium" : "",
      ]
        .join(" ")
        .toLowerCase()
        .includes(query.value.trim().toLowerCase()),
  );
  return sort.value === "featured"
    ? rows
    : rows.sort((a, b) =>
        sort.value === "asc" ? a.setup - b.setup : b.setup - a.setup,
      );
});
function clear() {
  query.value = "";
  budget.value = 0;
  filter.value = null;
  sort.value = "featured";
}
const icons = {
  cafe: "i-lucide-coffee",
  wedding: "i-lucide-heart",
  fashion: "i-lucide-shopping-bag",
  restaurant: "i-lucide-utensils",
  company: "i-lucide-building-2",
  portfolio: "i-lucide-aperture",
};
</script>
<template>
  <main class="market">
    <section class="hero">
      <div class="wrap hero-grid">
        <div>
          <span class="eyebrow"
            ><span>🇰🇭</span>
            {{ t("សម្រាប់អាជីវកម្មនៅកម្ពុជា", "For businesses in Cambodia") }}</span
          >
          <h1>
            {{ t("គេហទំព័រផ្ទាល់ខ្លួន", "Your own website,") }}<br /><strong>{{
              Number.isFinite(lowest)
                ? t("ចាប់ពី $", "starting at $") + lowest
                : t("ជាមួយ PhsarWeb", "with PhsarWeb")
            }}</strong>
          </h1>
          <p>
            {{
              t(
                "ជ្រើសរើសគំរូដែលអ្នកពេញចិត្ត ហើយយើងនឹងរៀបចំ និងដាក់ឱ្យដំណើរការជូន។ មិនចាំបាច់ចេះកូដទេ។",
                "Choose a design you love. We’ll set it up and launch it for you. No technical skills needed.",
              )
            }}
          </p>
          <div class="flex gap-3 flex-wrap">
            <a href="#templates" class="btn"
              >{{ t("មើលគំរូទាំងអស់", "Explore templates")
              }}<UIcon name="i-lucide-arrow-down" /></a
            ><a class="btn secondary" href="#steps"
              ><UIcon name="i-lucide-circle-play" />{{
                t("របៀបប្រើប្រាស់", "How it works")
              }}</a
            >
          </div>
        </div>
        <div class="showcase" aria-hidden="true">
          <div class="halo" />
          <div class="desktop">
            <MiniSite
              v-if="featuredCafe"
              :design="featuredCafe.design"
              :sample="featuredCafe.sample"
            />
          </div>
          <div class="phone">
            <div class="speaker" />
            <MiniSite
              v-if="featuredInvitation"
              :design="featuredInvitation.design"
              :sample="featuredInvitation.sample"
            />
          </div>
          <div class="sticker">
            <UIcon name="i-lucide-check" />{{
              t("រួចរាល់ក្នុង ១–២ ថ្ងៃ", "Ready in 1–2 days")
            }}
          </div>
          <UIcon class="spark" name="i-lucide-sparkles" />
        </div>
      </div>
    </section>
    <section id="templates" class="wrap section">
      <div class="section-head">
        <h2>{{ t("គំរូគេហទំព័រ", "Website templates") }}</h2>
        <div class="filters">
          <button :class="{ active: !filter }" @click="filter = null">
            <UIcon name="i-lucide-layout-grid" />{{ t("ទាំងអស់", "All") }}</button
          ><button
            v-for="d in groups"
            :key="d"
            :class="{ active: filter === family(d) }"
            @click="filter = family(d)"
          >
            <UIcon :name="icons[family(d)]" />{{ category(d) }}
          </button>
        </div>
      </div>
      <div class="finder">
        <label class="query"
          ><UIcon name="i-lucide-search" /><input
            v-model="query"
            type="search"
            :placeholder="t('ស្វែងរកគំរូ ឬមុខងារ', 'Search designs or features')"
            aria-label="Search designs"
        /></label>
        <select v-model.number="budget" aria-label="Setup budget">
          <option :value="0">{{ t("គ្រប់តម្លៃ", "Any budget") }}</option>
          <option v-for="n in [25, 50, 100]" :key="n" :value="n">
            {{ t("រហូតដល់", "Up to") }} ${{ n }}
          </option>
        </select>
        <select v-model="sort" aria-label="Sort">
          <option value="featured">{{ t("ពេញនិយម", "Featured") }}</option>
          <option value="asc">{{ t("តម្លៃទាបមុន", "Lowest price") }}</option>
          <option value="desc">{{ t("តម្លៃខ្ពស់មុន", "Highest price") }}</option>
        </select>
      </div>
      <div v-if="!error && !visible.length" class="empty panel">
        <h3>{{ t("រកមិនឃើញគំរូ", "No matching templates") }}</h3>
        <button class="btn secondary" @click="clear">
          {{ t("សម្អាត", "Reset filters") }}
        </button>
      </div>
      <button v-if="error" class="btn secondary" @click="refresh()">
        {{ t("សាកល្បងម្ដងទៀត", "Retry loading templates") }}
      </button>
      <div class="cards">
        <article v-for="o in visible" :key="o.design">
          <NuxtLink :to="'/demo/' + o.design" class="art" :class="o.design"
            ><MiniSite :sample="o.sample" :design="o.design"
          /></NuxtLink>
          <div class="details">
            <PremiumLabel :design="o.design" />
            <div class="flex justify-between items-center">
              <NuxtLink :to="'/templates/' + o.design"
                ><h3>{{ title(o.design) }} ↗</h3></NuxtLink
              >
              <b>${{ o.setup }}</b>
            </div>
            <p>{{ features(o.design) }}</p>
            <p>
              {{
                o.monthly
                  ? "$" +
                    o.monthly +
                    t(" ក្នុងមួយខែបន្ទាប់ពីខែដំបូង", " / month after month one")
                  : t("រួមបញ្ចូលការបង្ហោះ ១ ឆ្នាំ", "Includes one year of hosting")
              }}
            </p>
            <div class="flex gap-2 mt-4">
              <NuxtLink
                class="btn secondary small flex-1"
                :to="'/demo/' + o.design"
                ><UIcon name="i-lucide-eye" />{{
                  t("សាកល្បង", "Live demo")
                }}</NuxtLink
              ><NuxtLink :to="'/templates/' + o.design" class="btn small flex-1"
                >{{ t("ព័ត៌មានលម្អិត", "Details")
                }}<UIcon name="i-lucide-arrow-up-right"
              /></NuxtLink>
            </div>
          </div>
        </article>
      </div>
    </section>
    <section id="steps" class="wrap section">
      <h2>{{ t("របៀបប្រើប្រាស់", "How it works") }}</h2>
      <div class="cards mt-6">
        <div
          v-for="(step, i) in [
            t('សាកល្បងគំរូ រួចជ្រើសរើសរចនាប័ទ្ម', 'Try a demo and pick your design.'),
            t(
              'ផ្ញើព័ត៌មានអាជីវកម្ម និងបង់ប្រាក់តាម KHQR',
              'Send business details and pay via KHQR.',
            ),
            t(
              'ពិនិត្យគំរូមុនពេលយើងបើកដំណើរការ',
              'Review your site before we publish it.',
            ),
          ]"
          :key="i"
        >
          <b class="number">0{{ i + 1 }}</b
          >{{ step }}
        </div>
      </div>
      <p class="mt-6">
        {{
          t(
            "ពេលវេលាប៉ាន់ស្មានបន្ទាប់ពីទទួលបានព័ត៌មាន និងការទូទាត់គ្រប់គ្រាន់។",
            "Delivery estimates start after we receive payment and all content.",
          )
        }}
      </p>
    </section>
    <MarketHelp :offers="data || []" />
  </main>
</template>
