<script setup lang="ts">
import type { RecordView } from "~/types";
const { record: r } = defineProps<{ record: RecordView }>();
const emit = defineEmits<{ refresh: [] }>();
const session = useSessionStore();
const { t, title } = useMarket();
const { busy, error, run } = useTask();
const refCode = ref(r.paymentRef || ""),
  chat = ref(r.chat || "");
const next = {
  PENDING: "DRAFT",
  DRAFT: "DRAFT",
  APPROVED: "LIVE",
  LIVE: "SUSPENDED",
  SUSPENDED: "LIVE",
};
const labels = {
  PENDING: "Verify payment",
  DRAFT: "Save Telegram chat",
  APPROVED: "Publish",
  LIVE: "Suspend",
  SUSPENDED: "Restore",
};
function change(status: string) {
  run(async () => {
    await mutate("/api/staff/" + r.site.slug, {
      version: r.version,
      status,
      reference: refCode.value,
      chat: chat.value,
    });
    emit("refresh");
  });
}
const c = ref(
  JSON.parse(JSON.stringify(r.site.content)) as typeof r.site.content,
);
function save() {
  run(async () => {
    await mutate(
      "/api/manage/sites/" + r.site.slug,
      { content: c.value, version: r.version },
      "PUT",
    );
    emit("refresh");
  });
}
// Private HTTP origins support getRandomValues but may lack randomUUID.
function productId() {
  if (typeof crypto.randomUUID === "function") return crypto.randomUUID();
  const bytes = crypto.getRandomValues(new Uint8Array(16));
  bytes[6] = (bytes[6]! & 0x0f) | 0x40;
  bytes[8] = (bytes[8]! & 0x3f) | 0x80;
  const hex = Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join("");
  return [hex.slice(0, 8), hex.slice(8, 12), hex.slice(12, 16), hex.slice(16, 20), hex.slice(20)].join("-");
}
function add() {
  c.value.products.push({
    id: productId(),
    name: "",
    price: 1,
    image: c.value.cover,
    category: r.site.design === "CAFE" ? "Menu" : "Shop",
    available: true,
  });
}
</script>
<template>
  <section class="panel">
    <div>
      <h3>{{ r.site.content.name }} · {{ r.status }}</h3>
      <p>
        {{ title(r.site.design) }} · /sites/{{ r.site.slug }} · ${{ r.setup }} +
        ${{ r.monthly }}/{{ t("ខែ", "mo") }}
      </p>
      <p>
        {{ r.contact }}
        {{ r.renewal ? " · " + t("បន្តសេវា", "Renewal") + " " + r.renewal : "" }}
      </p>
    </div>
    <div class="flex flex-wrap gap-3">
      <NuxtLink class="btn small secondary" :to="'/preview/' + r.id">{{
        t("ពិនិត្យឯកជន", "Private review")
      }}</NuxtLink><NuxtLink
        v-if="r.status === 'LIVE'"
        class="btn small"
        :to="'/sites/' + r.site.slug"
        >{{ t("មើលគេហទំព័រ", "View website") }}</NuxtLink
      >
    </div>
    <form
      v-if="session.staff && (r.status !== 'DRAFT' || r.site.design === 'SHOP')"
      class="grid gap-3"
      @submit.prevent="change(next[r.status])"
    >
      <code>Reference · {{ r.site.slug }}</code>
      <label v-if="r.status === 'PENDING'"
        >Verified bank transaction reference<input
          v-model.trim="refCode"
          required
          maxlength="120"
      /></label>
      <p v-else>Paid · {{ r.paymentRef }}</p>
      <label v-if="r.site.design === 'SHOP'"
        >Telegram chat ID<input v-model.trim="chat" pattern="-?[0-9]{1,20}|"
      /></label>
      <button :disabled="busy" class="btn secondary">
        {{ labels[r.status] }}
      </button>
      <button
        v-if="r.status === 'LIVE' && r.site.design === 'SHOP'"
        type="button"
        class="btn secondary"
        @click="change('LIVE')"
      >
        Save Telegram chat
      </button>
    </form>
    <details
      v-if="['DRAFT', 'APPROVED', 'LIVE'].includes(r.status)"
      :open="!session.staff"
    >
      <summary class="cursor-pointer font-bold">
        {{ t("កែព័ត៌មានគេហទំព័រ", "Edit website") }}
      </summary>
      <form class="grid gap-4 mt-4" @submit.prevent="save">
        <label
          >{{ t("ឈ្មោះ", "Name")
          }}<input v-model.trim="c.name" required maxlength="90"
        /></label>
        <label
          >{{ t("ការពិពណ៌នា", "Description")
          }}<textarea v-model="c.description" maxlength="500" />
        </label>
        <label
          >{{ t("ទីតាំង", "Location")
          }}<input v-model="c.location" maxlength="100"
        /></label>
        <label
          >{{ t("ម៉ោង ឬកាលបរិច្ឆេទ", "Hours or event date")
          }}<input v-model="c.hours" maxlength="80"
        /></label>
        <label
          >Telegram ({{ t("គ្មាន", "without") }} @)<input
            v-model="c.telegram"
            pattern="[A-Za-z0-9_]{0,32}"
        /></label>
        <label
          >{{ t("តំណរូបភាព", "Cover image URL")
          }}<input v-model.trim="c.cover" required
        /></label>
        <label
          >{{ t("ពណ៌", "Brand color") }}<input v-model="c.color" type="color"
        /></label>
        <template v-if="r.site.design !== 'WEDDING'">
          <div
            v-for="(p, i) in c.products"
            :key="p.id"
            class="grid gap-3 rounded-xl bg-gray-50 p-4"
          >
            <label
              >{{ t("ឈ្មោះផលិតផល", "Item name")
              }}<input v-model.trim="p.name" required maxlength="80"
            /></label>
            <label
              >{{ t("ប្រភេទ", "Category")
              }}<input v-model.trim="p.category" required maxlength="40"
            /></label>
            <label
              >{{ t("តម្លៃ", "Price") }} ($)<input
                v-model.number="p.price"
                type="number"
                step=".01"
                min=".01"
                required
            /></label>
            <label
              >{{ t("តំណរូបភាព", "Image URL")
              }}<input v-model.trim="p.image" required
            /></label>
            <label
              ><input v-model="p.available" type="checkbox" />
              {{ t("មានក្នុងស្តុក", "Available") }}</label
            >
            <button
              type="button"
              class="error"
              @click="c.products.splice(i, 1)"
            >
              {{ t("ដកចេញ", "Remove") }}
            </button>
          </div>
          <button type="button" class="btn secondary" @click="add">
            + {{ t("បន្ថែមផលិតផល", "Add item") }}
          </button></template
        >
        <button class="btn" :disabled="busy">
          {{
            r.status === "LIVE"
              ? t("រក្សាទុក និងបង្ហាញ", "Save live changes")
              : t("រក្សាទុកគំរូ", "Save draft")
          }}
        </button>
      </form>
    </details>
    <p v-if="error" class="error">{{ error }}</p>
    <OrderList
      v-if="
        r.site.design === 'SHOP' && ['LIVE', 'SUSPENDED'].includes(r.status)
      "
      :slug="r.site.slug"
    />
  </section>
</template>
