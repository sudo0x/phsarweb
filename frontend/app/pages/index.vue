<script setup lang="ts">
import type { Design } from "~/types";
const { t, category, title, features } = useMarket();
const { data, error, refresh } = await useCatalog();
const filter = ref<Design | null>(null);
const visible = computed(() =>
  data.value?.filter((o) => !filter.value || o.design === filter.value),
);
const icons = {
  CAFE: "i-lucide-coffee",
  WEDDING: "i-lucide-heart",
  SHOP: "i-lucide-shopping-bag",
};
</script>
<template>
  <main>
    <section class="hero">
      <div class="wrap hero-grid">
        <div>
          <span class="eyebrow"
            ><span>🇰🇭</span>
            {{ t("សម្រាប់អាជីវកម្មនៅកម្ពុជា", "For businesses in Cambodia") }}</span
          >
          <h1>
            {{ t("គេហទំព័រផ្ទាល់ខ្លួន", "Your own website,") }}<br /><strong>{{
              t("ចាប់ពី $19", "starting at $19")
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
          <div class="desktop"><MiniSite design="CAFE" /></div>
          <div class="phone">
            <div class="speaker" />
            <MiniSite design="WEDDING" />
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
            v-for="o in data"
            :key="o.design"
            :class="{ active: filter === o.design }"
            @click="filter = o.design"
          >
            <UIcon :name="icons[o.design]" />{{ category(o.design) }}
          </button>
        </div>
      </div>
      <button v-if="error" class="btn secondary" @click="refresh()">
        {{ t("សាកល្បងម្ដងទៀត", "Retry loading templates") }}
      </button>
      <div class="cards">
        <article v-for="o in visible" :key="o.design">
          <NuxtLink :to="'/demo/' + o.design" class="art" :class="o.design"
            ><MiniSite :design="o.design"
          /></NuxtLink>
          <div class="details">
            <div class="flex justify-between items-center">
              <h3>{{ title(o.design) }}</h3>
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
              ><NuxtLink :to="'/buy/' + o.design" class="btn small flex-1"
                >{{ t("ជ្រើសរើស", "Choose")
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
  </main>
</template>
