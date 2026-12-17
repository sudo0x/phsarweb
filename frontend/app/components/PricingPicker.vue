<script setup lang="ts">
import type { Offer } from "~/types";
const props = defineProps<{ offers: Offer[] }>();
const { t, title, category, features } = useMarket();
const search = ref("");
const choice = ref<string>();
const matches = computed(() => {
  const term = search.value.trim().toLowerCase();
  if (!term) return props.offers;
  return props.offers.filter(({ design, monthly }) =>
    [
      title(design),
      design,
      category(design),
      monthly ? "monthly ប្រចាំខែ" : "one-time បង់ម្ដង",
    ]
      .join(" ")
      .toLowerCase()
      .includes(term),
  );
});
const selected = computed(
  () =>
    matches.value.find((o) => o.design === choice.value) ?? matches.value[0],
);
</script>
<template>
  <section class="wrap section" id="pricing">
    <div>
      <h2>{{ t("តម្លៃ និងសេវាកម្ម", "Pricing & hosting") }}</h2>
      <p>
        {{
          t(
            "ថ្លៃរៀបចំរួមបញ្ចូលការបង្ហោះដំបូង។ ឈ្មោះដែនផ្ទាល់ខ្លួនគិតថ្លៃដាច់ដោយឡែក។",
            "Setup includes initial hosting. Custom domains cost extra.",
          )
        }}
      </p>
      <template v-if="offers.length">
        <label
          >{{ t("ស្វែងរកតាមឈ្មោះ ឬប្រភេទ", "Search by name or category") }}
          <input
            type="search"
            v-model="search"
            :placeholder="t('ឧ. ហាងកាហ្វេ', 'Try Café or one-time')"
        /></label>
        <label v-if="matches.length"
          >{{ t("ជ្រើសរើសគំរូ", "Choose a template") }} ({{ matches.length }})
          <select
            :value="selected?.design"
            @change="choice = ($event.target as HTMLSelectElement).value"
          >
            <option v-for="o in matches" :key="o.design" :value="o.design">
              {{ title(o.design) }} · {{ category(o.design) }}
            </option>
          </select></label
        >
        <p v-else role="status">
          {{ t("រកមិនឃើញគំរូ", "No matching templates") }} ·
          <button class="underline" @click="search = ''">
            {{ t("បង្ហាញទាំងអស់", "Show all") }}
          </button>
        </p>
      </template>
      <p v-else role="status">
        {{ t("មិនទាន់មានគំរូទេ", "No templates available.") }}
      </p>
    </div>
    <div v-if="selected" class="quote" aria-live="polite">
      <h3>{{ title(selected.design) }}</h3>
      <p>{{ features(selected.design) }}</p>
      <dl>
        <div>
          <dt>{{ t("ថ្លៃរៀបចំ", "Setup") }}</dt>
          <dd>${{ selected.setup }}</dd>
        </div>
        <div>
          <dt>{{ t("ការបង្ហោះ", "Hosting") }}</dt>
          <dd>
            {{
              selected.monthly
                ? "$" +
                  selected.monthly +
                  t(" ក្នុងមួយខែចាប់ពីខែទីពីរ", " / month from month two")
                : t(
                    "បង់ម្ដង រួមបញ្ចូលការបង្ហោះ ១ ឆ្នាំ",
                    "One-time payment · One year included",
                  )
            }}
          </dd>
        </div>
      </dl>
      <NuxtLink class="btn" :to="'/templates/' + selected.design"
        >{{ t("មើលព័ត៌មានលម្អិត", "View details") }} ↗</NuxtLink
      >
    </div>
  </section>
</template>
<style scoped>
#pricing {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 6%;
  align-items: center;
}
#pricing p {
  color: var(--muted);
  margin: 10px 0;
  line-height: 1.6;
}
#pricing label {
  display: block;
  margin-top: 15px;
}
#pricing :is(input, select) {
  width: 100%;
  min-width: 0;
  min-height: 46px;
  font-size: 16px;
}
.quote {
  background: #f5f4ff;
  border: 1px solid #dfdbfb;
  padding: clamp(18px, 3vw, 40px);
  border-radius: 24px;
  overflow-wrap: anywhere;
}
.quote h3 {
  font-size: 26px;
}
.quote dl {
  margin: 18px 0;
}
.quote dl div {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 0;
  border-top: 1px solid #dedaf5;
}
.quote dd {
  font-weight: 750;
  text-align: right;
}
@media (max-width: 760px) {
  #pricing {
    grid-template-columns: minmax(0, 1fr);
    gap: 20px;
  }
  .quote .btn {
    width: 100%;
  }
}
</style>
