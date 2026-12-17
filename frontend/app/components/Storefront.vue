<script setup lang="ts">
import { useCart } from "@phsarweb/commerce";
import type { Manifest } from "@phsarweb/template-core";
import { designs, family, premium, ordersEnabled } from "~/designs";
import type { Site } from "~/types";
const props = defineProps<{
  site: Site;
  demo?: boolean;
  review?: string;
  selected?: string;
  editing?: boolean;
}>();
const emit = defineEmits<{
  select: [id: string];
  move: [from: number, to: number];
  add: [];
}>();
const { blocks, label } = usePageBlocks();
const layout = computed(() =>
  blocks(props.site).filter((block) => props.editing || !block.hidden),
);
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
const manifest = computed<Manifest>(() => designs[props.site.design]);
const ending = computed(
  () => manifest.value.ending && defineAsyncComponent(manifest.value.ending),
);
const picks = ref(false);
const hasPicks = computed(
  () =>
    manifest.value.basketShortcut && c.value.products.some((p) => p.featured),
);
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
  <div
    class="store"
    data-blocks
    :class="site.design"
    :style="{ '--brand': c.color }"
  >
    <div
      v-for="(block, i) in layout"
      :key="block.id"
      :data-block="block.id"
      :data-kind="block.kind"
      :class="
        editing ? ['canvas-block', { chosen: selected === block.id }] : 'plain'
      "
    >
      <div v-if="editing" class="canvas-label">
        <PageGrip
          @keydown.up.prevent="i > 0 && emit('move', i, i - 1)"
          @keydown.down.prevent="
            i < layout.length - 1 && emit('move', i, i + 1)
          "
          :label="label(block.kind)"
          @move="emit('move', i, $event)"
        />
        <button type="button" @click="emit('select', block.id)">
          {{ label(block.kind) }}
          {{ block.hidden ? t(" · លាក់", " · Hidden") : "" }}
        </button>
      </div>
      <button
        v-if="editing"
        class="pick"
        type="button"
        :aria-label="t('កែ', 'Edit') + ' ' + label(block.kind)"
        @click="emit('select', block.id)"
      ></button>
      <div class="plain" :inert="editing">
        <div v-if="block.hidden" class="empty-block">{{ block.title }}</div>
        <DesignStage
          v-else-if="block.kind === 'HERO'"
          :design="site.design"
          :c="display"
        />
        <ShowcaseSections
          v-else-if="block.kind === 'STORIES' && display.sections.length"
          :design="site.design"
          :sections="display.sections"
        />
        <section
          id="catalog"
          v-else-if="block.kind === 'MENU' && c.products.length"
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
              <button
                v-if="hasPicks"
                :aria-pressed="picks"
                :class="{ active: picks }"
                @click="
                  picks = true;
                  filter = '';
                "
              >
                {{ t("នំពិសេស", "Baker’s picks") }}
              </button>
              <button
                :class="{ active: !filter && !(picks && hasPicks) }"
                @click="
                  picks = false;
                  filter = '';
                "
              >
                {{ t("ទាំងអស់", "All") }}</button><button
                v-for="cat in new Set(c.products.map((p) => p.category))"
                :key="cat"
                :class="{ active: filter === cat }"
                @click="
                  picks = false;
                  filter = cat;
                "
              >
                {{ cat }}
              </button>
            </div>
          </div>
          <div class="cards">
            <article
              v-for="p in c.products.filter((p) =>
                picks && hasPicks ? p.featured : !filter || p.category === filter,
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
                <strong v-if="hasPicks && p.featured" class="special-tag">{{
                  t("នំពិសេស", "Baker’s pick")
                }}</strong>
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
          <a
            v-if="lines.length && manifest.basketShortcut"
            class="basket-link"
            href="#basket"
            aria-live="polite"
            >{{ t("មើលកន្ត្រក", "View basket") }} ·
            {{ lines.reduce((n, p) => n + (cart[p.id] || 0), 0) }} · ${{
              amount.toFixed(2)
            }}
            ↓</a
          >
          <form
            v-if="lines.length"
            id="basket"
            class="panel"
            @submit.prevent="order"
          >
            <h3>{{ t("កន្ត្រក", "Cart") }} · ${{ amount.toFixed(2) }}</h3>
            <div v-for="p in lines" :key="p.id" class="flex items-center gap-4">
              <span>{{ p.name }}</span>
              <b v-if="manifest.basketShortcut"
                >${{ (p.price * (cart[p.id] || 0)).toFixed(2) }}</b
              >
              <button
                type="button"
                class="btn small"
                :aria-label="t('បន្ថយ', 'Decrease') + ' ' + p.name"
                @click="add(p.id, -1)"
              >
                −</button
              >{{ cart[p.id]
              }}<button
                type="button"
                class="btn small"
                :aria-label="t('បន្ថែម', 'Increase') + ' ' + p.name"
                :disabled="(cart[p.id] || 0) >= Math.min(99, p.stock ?? 99)"
                @click="add(p.id, 1)"
              >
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
        <footer
          v-else-if="block.kind === 'FOOTER'"
          :id="
            layout.find((b) => b.kind === 'FOOTER') === block
              ? 'visit'
              : undefined
          "
          class="design-footer"
        >
          <b>{{ block.title || c.name }}</b><span v-if="block.text">{{
            block.text
          }}</span
          ><span v-if="c.hours">{{ c.hours }}</span>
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
          <a v-if="c.telegram" :href="'https://t.me/' + c.telegram"
            >Telegram ↗</a
          >
        </footer>
        <template v-else-if="block.kind === 'MENU' || block.kind === 'STORIES'">
          <div class="empty-block" v-if="editing">
            +
            {{
              block.kind === "MENU"
                ? t("បន្ថែមផលិតផល", "Add item")
                : t("បន្ថែមរូបភាព", "Add a story")
            }}
          </div>
        </template>
        <PageContent
          v-else
          :class="{ 'wrap section': block.kind === 'GALLERY' && !isPremium }"
          :block="{ ...block, photos: block.photos?.map(photo) }"
          :c="display"
        />
        <component
          v-if="ending && (block.kind === 'MENU' || block.kind === 'STORIES')"
          :is="ending"
          :c="display"
          :t="t"
          :preview="!!(editing || demo || review)"
        />
      </div>
    </div>
    <button v-if="editing" class="insert" @click="emit('add')">
      + {{ t("បន្ថែមផ្នែក", "Add section") }}
    </button>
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
/* Adjacent classic sections share one vertical gutter in preview and on the site. */
.plain[data-kind="MENU"]:has(#catalog) + [data-kind="GALLERY"] .wrap,
.plain[data-kind="GALLERY"] + [data-kind="MENU"] #catalog:not(.premium-list) {
  padding-top: 0;
}
.plain {
  display: contents;
}
.canvas-block {
  position: relative;
  border: 2px solid transparent;
  margin-bottom: 8px;
  background: white;
}
.canvas-block:hover,
.chosen {
  border-color: #6848e8;
}
.canvas-label {
  display: flex;
  align-items: center;
  background: #f6f5fb;
  color: #4b4765;
  position: relative;
  z-index: 2;
  font-size: 14px;
  font-weight: 700;
}
.canvas-label button:last-child {
  flex: 1;
  text-align: left;
  padding: 8px;
}
.chosen .canvas-label {
  color: white;
  background: #5940dc;
}
.canvas-block.drop-here {
  border: 3px dashed #138674;
}
.pick {
  position: absolute;
  inset: 42px 0 0;
  width: 100%;
  z-index: 1;
  cursor: pointer;
}
.empty-block,
.insert {
  display: block;
  padding: 42px 10px;
  text-align: center;
  color: #5841c9;
  background: #f8f7ff;
}
.insert {
  width: 100%;
  padding: 18px;
  border: 1px dashed #a995ec;
  font-weight: bold;
}
</style>
