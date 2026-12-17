<script setup lang="ts">
import { ordersEnabled, hasMenu, family, editor } from "~/designs";
import type { RecordView } from "~/types";
const { record: r } = defineProps<{ record: RecordView }>();
const orders = computed(() => ordersEnabled(r.site.design));
const kind = computed(() => family(r.site.design));
const menu = computed(() => hasMenu(r.site.design));
const emit = defineEmits<{ refresh: [] }>();
const session = useSessionStore();
const { t, title } = useMarket();
const { busy, error, run } = useTask();
const uploading = ref(0);
const saved = useState("saved-" + r.id, () => "");
const tab = useState("section-" + r.id, () => "edit");
const stats = ref({ week: 0, total: 0 });
const opened = ref(false);
onMounted(async () => {
  if (!session.staff)
    stats.value = await $fetch("/api/manage/" + r.site.slug + "/stats");
});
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
const {
  c,
  history,
  past,
  future,
  dirty,
  recovered,
  stale,
  failed,
  clearDraft,
} = useBuilder(r);
const opener = ref<HTMLButtonElement>();
onMounted(() => {
  if (saved.value) opener.value?.focus({ preventScroll: true });
});
function save() {
  run(async () => {
    saved.value = "";
    await mutate(
      "/api/manage/sites/" + r.site.slug,
      { content: c.value, version: r.version },
      "PUT",
    );
    opened.value = false;
    clearDraft();
    saved.value = t("បានរក្សាទុក", "Website saved");
    emit("refresh");
  });
}
function add() {
  c.value.products.push({
    id: builderId(),
    name: "",
    price: 1,
    image: c.value.cover,
    category: kind.value === "fashion" ? "Shop" : "Menu",
    available: true,
  });
}
</script>
<template>
  <div v-if="!session.staff" class="metrics">
    <div>
      <span>{{ t("ចំនួនមើល ៧ ថ្ងៃ", "Page views · 7 days") }}</span><b>{{
        stats.week
      }}</b>
    </div>
    <div>
      <span>{{ t("ចំនួនមើលសរុប", "Total page views") }}</span><b>{{
        stats.total
      }}</b>
    </div>
    <div>
      <span>{{ menu ? t("ផលិតផល", "Items") : t("ផ្នែក", "Sections") }}</span><b>{{
        menu ? c.products.length : c.sections.length
      }}</b>
    </div>
    <div v-if="menu">
      <span>{{ t("អស់ស្តុក", "Unavailable") }}</span><b>{{
        c.products.filter((p) => !p.available || p.stock === 0).length
      }}</b>
    </div>
  </div>
  <section class="panel editor">
    <p v-if="saved && !dirty" role="status" class="text-green-700">
      {{ saved }}
    </p>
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
      v-if="session.staff && (r.status !== 'DRAFT' || orders)"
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
      <label v-if="orders"
        >Telegram chat ID<input v-model.trim="chat" pattern="-?[0-9]{1,20}|"
      /></label>
      <button :disabled="busy" class="btn secondary">
        {{ labels[r.status] }}
      </button>
      <button
        v-if="r.status === 'LIVE' && orders"
        type="button"
        class="btn secondary"
        @click="change('LIVE')"
      >
        Save Telegram chat
      </button>
    </form>
    <div v-if="r.status === 'PENDING' && !session.staff">
      {{
        t("កំពុងរង់ចាំការបញ្ជាក់ការទូទាត់", "Editing opens after payment verification.")
      }}
    </div>
    <div class="filters" v-if="orders && r.status === 'LIVE'">
      <button :class="{ active: tab === 'edit' }" @click="tab = 'edit'">
        {{ t("កែគេហទំព័រ", "Website") }}
      </button>
      <button :class="{ active: tab === 'orders' }" @click="tab = 'orders'">
        {{ t("ការបញ្ជាទិញ", "Orders") }}
      </button>
    </div>
    <button
      v-if="tab === 'edit' && ['DRAFT', 'APPROVED', 'LIVE'].includes(r.status)"
      ref="opener"
      class="btn open-studio"
      @click="opened = true"
    >
      {{ t("កែព័ត៌មានគេហទំព័រ", "Edit website") }}
    </button>
    <VisualBuilder
      v-if="opened"
      :site="{ ...r.site, content: c }"
      :busy="busy"
      :uploading="uploading"
      :live="r.status === 'LIVE'"
      :error="error"
      @loading="uploading += $event"
      @close="opened = false"
      @save="save"
    >
      <template #history>
        <button
          type="button"
          :disabled="busy || uploading > 0 || !past.length"
          @click="history(false)"
        >
          ↶ {{ t("មិនធ្វើវិញ", "Undo") }}
        </button>
        <button
          type="button"
          :disabled="busy || uploading > 0 || !future.length"
          @click="history(true)"
        >
          ↷ {{ t("ធ្វើឡើងវិញ", "Redo") }}
        </button>
      </template>
      <template #discard>
        <button
          type="button"
          v-if="dirty"
          class="btn secondary small"
          :disabled="busy || uploading > 0"
          @click="c = JSON.parse(JSON.stringify(r.site.content))"
        >
          {{ t("បោះបង់ការកែប្រែ", "Discard changes") }}
        </button>
      </template>
      <template #status>
        <p role="status" v-if="busy">{{ t("កំពុងរក្សាទុក…", "Saving…") }}</p>
        <p role="status" v-else-if="!dirty && !stale && !failed">
          {{ t("បានរក្សាទុក", "Saved") }}
        </p>
        <p role="status" v-else>
          <strong v-if="dirty"
            >{{ t("មិនទាន់រក្សាទុក", "Unsaved changes") }} ·
          </strong>
          <template v-if="failed">{{
            t("មិនអាចរក្សាទុកដោយស្វ័យប្រវត្តិ", "Tab autosave unavailable")
          }}</template>
          <template v-else-if="stale">{{
            t(
              "គេហទំព័របានផ្លាស់ប្តូរ។ មិនបានស្ដារគំរូចាស់ទេ។",
              "Site changed. Older tab draft was not restored.",
            )
          }}</template>
          <template v-else-if="dirty">{{
            recovered
              ? t("បានស្ដារគំរូក្នុងផ្ទាំងនេះ", "Draft restored in this tab")
              : t("រក្សាទុកតែក្នុងផ្ទាំងនេះ", "Autosaved in this tab only")
          }}</template>
        </p>
      </template>
      <template #hero>
        <PhotoField
          v-model="c.logo"
          :slug="r.site.slug"
          :label="t('ឡូហ្គោ', 'Logo')"
          optional
          @loading="uploading += $event"
        />
        <PhotoField
          v-model="c.cover"
          :slug="r.site.slug"
          :label="t('រូបភាពគម្រប', 'Cover')"
          @loading="uploading += $event"
        />
        <label
          >{{ t("ឈ្មោះ", "Name")
          }}<input v-model.trim="c.name" required maxlength="90"
        /></label>
        <label
          >{{ t("ការពិពណ៌នា", "Description")
          }}<textarea v-model="c.description" maxlength="500" />
        </label>
        <small v-if="r.site.design === 'CRUMB'">{{
          t(
            "បន្ទាត់ទីមួយសម្រាប់គម្រប។ បន្ទាត់បន្ទាប់សម្រាប់រឿងរ៉ាវហាង។",
            "Use the first line for the cover and the rest for your bakery story.",
          )
        }}</small>
        <small v-if="r.site.design === 'LAKE'">{{
          t(
            "បន្ទាត់ទីមួយសម្រាប់គម្រប។ សរសេរបរិក្ខារមួយក្នុងមួយបន្ទាត់បន្ទាប់។",
            "Use the first line for the cover, then one amenity per line. Add Telegram for guest inquiries.",
          )
        }}</small>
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
          >{{ t("ពណ៌", "Brand color") }}<input v-model="c.color" type="color"
        /></label>
      </template>
      <template #menu>
        <template v-if="menu">
          <BuilderList
            :items="c.products"
            :limit="100"
            :copy="(item) => ({ ...item, id: builderId() })"
            :locked="uploading > 0"
            v-slot="{ entry: p }"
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
            <PhotoField
              v-model="p.image"
              :slug="r.site.slug"
              :label="t('រូបផលិតផល', 'Product photo')"
              @loading="uploading += $event"
            />
            <label v-if="orders"
              >{{
                t(
                  "ចំនួនស្តុក (ទុកទទេសម្រាប់គ្មានកំណត់)",
                  "On hand (blank for unlimited)",
                )
              }}<input
                type="number"
                min="0"
                max="1000000"
                :value="p.stock"
                @input="
                  p.stock =
                    ($event.target as HTMLInputElement).value === ''
                      ? null
                      : Number(($event.target as HTMLInputElement).value)
                "
            /></label>
            <label
              ><input v-model="p.available" type="checkbox" />
              {{ t("មានក្នុងស្តុក", "Available") }}</label
            >
          </BuilderList>
          <button
            v-if="c.products.length < 100"
            type="button"
            class="btn secondary"
            @click="add"
          >
            + {{ t("បន្ថែមផលិតផល", "Add item") }}
          </button></template
        >
      </template>
      <template #stories>
        <SectionEditor
          v-if="!menu && editor(r.site.design) !== 'managed'"
          v-model="c.sections"
          :locked="uploading > 0"
          :cover="c.cover"
          :slug="r.site.slug"
          :design="r.site.design"
          @loading="uploading += $event"
        />
      </template>
    </VisualBuilder>
    <p v-if="error" class="error">{{ error }}</p>
    <OrderList
      @stock="emit('refresh')"
      v-if="
        orders &&
        (r.status === 'SUSPENDED' || (r.status === 'LIVE' && tab === 'orders'))
      "
      :slug="r.site.slug"
    />
  </section>
</template>
