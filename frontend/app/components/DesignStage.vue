<script setup lang="ts">
import type { Content, Design } from "~/types";
const props = defineProps<{ design: Design; c: Content; compact?: boolean }>();
const { t } = useMarket();
const focus = ref(0);
const selected = computed(() => props.c.sections[focus.value - 1]);
const image = computed(() => selected.value?.image || props.c.cover);
const contact = computed(
  () => props.c.telegram || props.c.hours || props.c.location,
);
const menu = computed(() => t("មើលម៉ឺនុយ", "See menu"));
const visit = computed(() => t("ទំនាក់ទំនង", "Contact"));
const collection = computed(() => t("មើលទំនិញ", "Shop collection"));
const work = computed(() => t("មើលស្នាដៃ", "Selected work"));
function slide(delta: number) {
  const n = props.c.sections.length + 1;
  focus.value = (focus.value + delta + n) % n;
}
</script>
<template>
  <div
    class="stage"
    :class="{ full: !compact }"
    :inert="compact || undefined"
    :style="{ '--tone': c.color }"
  >
    <div class="scene" :class="design">
      <img v-if="c.logo" class="identity" :src="c.logo" alt="Logo" />
      <template v-if="design === 'LOTUS'">
        <img
          class="backdrop"
          :src="c.cover"
          :alt="c.name"
          :loading="compact ? 'lazy' : 'eager'"
        />
        <div class="gilt"></div>
        <div class="center">
          <svg
            viewBox="0 0 80 50"
            fill="none"
            stroke="currentColor"
            stroke-width="1.6"
            aria-hidden="true"
          >
            <path
              d="M40 46Q17 25 40 3Q63 25 40 46ZM40 46Q12 48 11 13Q34 17 40 46ZM40 46Q68 48 69 13Q46 17 40 46ZM39 46Q15 50 3 29L14 30M41 46Q65 50 77 29L66 30"
            />
          </svg>
          <span class="micro">{{ c.location }}</span>
          <h1>{{ c.name }}</h1>
          <p>{{ c.description }}</p>
          <StageAction :compact="compact">{{ menu }}</StageAction>
        </div>
        <div class="ribbon">{{ c.hours }}</div>
      </template>
      <template v-else-if="design === 'KROCH'">
        <div class="strip">
          ✹ <span>{{ c.location }}</span> ✹ <span>{{ c.hours }}</span> ✹
        </div>
        <div class="noodle">
          <div>
            <h1>{{ c.name }}</h1>
            <p>{{ c.description }}</p>
            <StageAction :compact="compact">{{ menu }}</StageAction>
          </div>
          <div class="dish">
            <img :src="c.cover" :alt="c.name" loading="lazy" /><b>✹</b>
          </div>
        </div>
        <div class="checker"></div>
      </template>
      <template v-else-if="design === 'GARDEN'">
        <div class="botanical">
          <span class="micro">{{ c.hours }}</span
          ><img :src="c.cover" :alt="c.name" loading="lazy" /><i>❧</i>
        </div>
        <div class="leaf">
          <span class="micro">{{ c.location }}</span>
          <h1>{{ c.name }}</h1>
          <p>{{ c.description }}</p>
          <StageAction :compact="compact">{{ menu }}</StageAction>
        </div>
      </template>
      <template v-else-if="design === 'DRIP'">
        <div class="label-bar">
          <span>● ● ●</span><span>{{ c.location }}</span
          ><span>{{ c.hours }}</span>
        </div>
        <h1>{{ c.name }}</h1>
        <div class="press">
          <img :src="c.cover" :alt="c.name" loading="lazy" />
          <div>
            <div class="barcode"></div>
            <p>{{ c.description }}</p>
            <StageAction :compact="compact">{{ menu }}</StageAction>
          </div>
        </div>
      </template>
      <template v-else-if="design === 'CLOUD'">
        <div class="confection">
          <div class="sweet">
            <span class="micro">{{ c.location }}</span>
            <h1>{{ c.name }}</h1>
            <p>{{ c.description }}</p>
            <StageAction :compact="compact">{{ menu }}</StageAction>
          </div>
          <img :src="c.cover" :alt="c.name" loading="lazy" /><i
            aria-hidden="true"
            >✿</i
          ><b aria-hidden="true">✧</b>
        </div>
      </template>
      <template v-else-if="design === 'NOIR'">
        <div class="atelier">
          <h1>{{ c.name }}</h1>
          <span class="micro">{{ c.location }}</span>
        </div>
        <div class="lookbook">
          <img :src="c.cover" :alt="c.name" loading="lazy" />
          <div>
            <img
              v-if="c.products[1]"
              :src="c.products[1].image"
              :alt="c.products[1].name"
              loading="lazy"
            />
            <p>{{ c.description }}</p>
            <StageAction :compact="compact">{{ collection }}</StageAction>
          </div>
        </div>
      </template>
      <template v-else-if="design === 'DROP'">
        <div class="track">
          <span>◢ ◢ ◢</span> <span class="micro">{{ c.hours }}</span>
        </div>
        <div class="poster">
          <img :src="c.cover" :alt="c.name" loading="lazy" />
          <h1>{{ c.name }}</h1>
        </div>
        <div class="launch">
          <p>{{ c.description }}</p>
          <StageAction :compact="compact">{{ collection }}</StageAction>
        </div>
      </template>
      <template v-else-if="design === 'SILK'">
        <div class="portrait">
          <img :src="c.cover" :alt="c.name" loading="lazy" />
        </div>
        <div class="vow">
          <span class="micro">{{
            t("សិរីមង្គលអាពាហ៍ពិពាហ៍", "Together in marriage")
          }}</span>
          <h1>{{ c.name }}</h1>
          <div class="knot">❦</div>
          <p>{{ c.description }}</p>
          <b>{{ c.hours }}</b><span>{{ c.location }}</span>
          <StageAction
            v-if="c.sections.length"
            target="stories"
            :compact="compact"
            >{{ t("កម្មវិធី", "The celebration") }}</StageAction
          >
        </div>
      </template>
      <template v-else-if="design === 'STONE'">
        <div class="mast">
          <b class="arch">◧</b><span class="micro">{{ c.location }}</span
          ><StageAction target="visit" :compact="compact">{{
            visit
          }}</StageAction>
        </div>
        <div class="facade">
          <img :src="c.cover" :alt="c.name" loading="lazy" />
          <div>
            <h1>{{ c.name }}</h1>
            <p>{{ c.description }}</p>
          </div>
        </div>
        <StageAction class="square" :compact="compact" target="stories">{{
          work
        }}</StageAction>
      </template>
      <template v-else-if="design === 'PULSE'">
        <div class="signal">
          <span class="signal-icon">✳</span
          ><span class="micro">{{ c.location }}</span>
        </div>
        <div class="pitch">
          <div>
            <h1>{{ c.name }}</h1>
            <p>{{ c.description }}</p>
            <StageAction :compact="compact" target="stories">{{
              t("សេវាកម្ម", "Our services")
            }}</StageAction>
          </div>
          <div class="mosaic">
            <img :src="c.cover" :alt="c.name" loading="lazy" /><span>↗</span>
            <div></div>
            <img
              v-if="c.sections[0]"
              :src="c.sections[0].image"
              :alt="c.sections[0].title"
              loading="lazy"
            />
            <div v-else></div>
          </div>
        </div>
      </template>
      <template v-else-if="design === 'LENS'">
        <img
          :src="image"
          class="backdrop"
          :alt="selected?.title || c.name"
          loading="lazy"
        />
        <div class="viewfinder">
          <h1>{{ c.name }}</h1>
          <StageAction :compact="compact" target="stories">{{
            work
          }}</StageAction>
        </div>
        <div class="caption">
          <div aria-live="polite">
            <span class="micro">{{ selected?.title || c.location }}</span>
            <p>{{ selected?.text || c.description }}</p>
          </div>
          <div v-if="!compact && c.sections.length" class="slides">
            <button
              type="button"
              aria-label="Previous photo"
              @click="slide(-1)"
            >
              ←</button
            >{{ focus + 1 }} / {{ c.sections.length + 1
            }}<button type="button" aria-label="Next photo" @click="slide(1)">
              →
            </button>
          </div>
        </div>
      </template>
      <template v-else-if="design === 'INK'">
        <div class="index">
          <span class="micro">{{ c.location }}</span
          ><span>✱</span><span class="micro">{{ c.hours }}</span>
        </div>
        <h1>{{ c.name }}</h1>
        <div class="collage">
          <div>
            <p>{{ c.description }}</p>
            <StageAction target="stories" :compact="compact">{{
              work
            }}</StageAction>
          </div>
          <div class="prints">
            <img :src="c.cover" :alt="c.name" loading="lazy" /><img
              v-if="c.sections[1]"
              :src="c.sections[1].image"
              :alt="c.sections[1].title"
              loading="lazy"
            />
          </div>
        </div>
      </template>
    </div>
  </div>
</template>
<style src="../assets/designs/stage.css"></style>
