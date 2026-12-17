<script setup lang="ts">
import { computed, ref, onMounted } from "vue";
import type { TemplateProps } from "@phsarweb/template-core";
const props = defineProps<TemplateProps & { preview: boolean }>();
const amenities = computed(() =>
  props.c.description
    .trim()
    .split("\n")
    .slice(1)
    .map((line) => line.trim())
    .filter(Boolean),
);
const arrival = ref(""),
  departure = ref(""),
  guests = ref(2),
  today = ref(""),
  ready = ref(false);
onMounted(() => {
  const now = new Date();
  today.value = new Date(now.getTime() - now.getTimezoneOffset() * 60000)
    .toISOString()
    .slice(0, 10);
});
const earliest = computed(() =>
  arrival.value
    ? new Date(Date.parse(arrival.value) + 86400000).toISOString().slice(0, 10)
    : today.value,
);
const message = computed(() =>
  props.t(
    `សួស្តី ${props.c.name} តើមានបន្ទប់ទំនេរពីថ្ងៃទី ${arrival.value} ដល់ថ្ងៃទី ${departure.value} សម្រាប់ភ្ញៀវ ${guests.value} នាក់ទេ? សូមប្រាប់តម្លៃផង។`,
    `Hello ${props.c.name}, do you have availability from ${arrival.value} to ${departure.value} for ${guests.value} guest(s)? Please share your rates.`,
  ),
);
</script>
<template>
  <section id="amenities" v-if="amenities.length">
    <h2>{{ t("បរិក្ខារ និងសេវាកម្ម", "Amenities") }}</h2>
    <ul>
      <li v-for="(item, i) in amenities" :key="i">
        <span aria-hidden="true">✧</span>{{ item }}
      </li>
    </ul>
  </section>
  <section id="stay">
    <div>
      <h2>{{ t("សាកសួរបន្ទប់ទំនេរ", "Ask about a stay") }}</h2>
      <p>
        {{
          t(
            "រៀបចំសារសម្រាប់ម្ចាស់ផ្ទះ។ សូមរង់ចាំការបញ្ជាក់ពីម្ចាស់ផ្ទះ មុនពេលធ្វើដំណើរ។",
            "Prepare a message for your host. Wait for their confirmation before travelling.",
          )
        }}
      </p>
    </div>
    <form @submit.prevent="ready = true" @input="ready = false">
      <label
        >{{ t("ថ្ងៃចូល", "Arrival")
        }}<input v-model="arrival" type="date" :min="today" required
      /></label>
      <label
        >{{ t("ថ្ងៃចេញ", "Departure")
        }}<input v-model="departure" type="date" :min="earliest" required
      /></label>
      <label
        >{{ t("ចំនួនភ្ញៀវ", "Guests")
        }}<input type="number" v-model.number="guests" min="1" required
      /></label>
      <button>{{ t("រៀបចំសារ", "Prepare inquiry") }} ↗</button>
      <div v-if="ready" role="status">
        <p>{{ message }}</p>
        <a
          v-if="!preview && c.telegram"
          :href="
            'https://t.me/' +
            c.telegram +
            '?text=' +
            encodeURIComponent(message)
          "
          target="_blank"
          rel="noopener"
          >{{ t("បើកក្នុង Telegram", "Open in Telegram") }} ↗</a
        >
        <p v-else>
          {{
            preview
              ? t(
                  "សាកល្បងប៉ុណ្ណោះ។ មិនបានផ្ញើសារទេ។",
                  "Preview only. No message sent.",
                )
              : t(
                  "ចម្លងសារនេះ រួចផ្ញើទៅម្ចាស់ផ្ទះ។",
                  "Copy this message and send it to your host.",
                )
          }}
        </p>
      </div>
    </form>
  </section>
</template>
