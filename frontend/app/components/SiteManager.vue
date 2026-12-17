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
const preview = ref(false);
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
function preventImplicitSave(event: KeyboardEvent) {
  if (
    event.target instanceof HTMLInputElement &&
    event.target.type !== "file" &&
    !event.isComposing
  )
    event.preventDefault();
}
function save() {
  run(async () => {
    saved.value = "";
    await mutate(
      "/api/manage/sites/" + r.site.slug,
      { content: c.value, version: r.version },
      "PUT",
    );
    clearDraft();
    saved.value = t("បានរក្សាទុក", "Website saved");
    emit("refresh");
  });
}
// Private HTTP origins support getRandomValues but may lack randomUUID.
function productId() {
  if (typeof crypto.randomUUID === "function") return crypto.randomUUID();
  const bytes = crypto.getRandomValues(new Uint8Array(16));
  bytes[6] = (bytes[6]! & 0x0f) | 0x40;
  bytes[8] = (bytes[8]! & 0x3f) | 0x80;
  const hex = Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join(
    "",
  );
  return [
    hex.slice(0, 8),
    hex.slice(8, 12),
    hex.slice(12, 16),
    hex.slice(16, 20),
    hex.slice(20),
  ].join("-");
}
function add() {
  c.value.products.push({
    id: productId(),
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
    <details
      v-show="tab === 'edit'"
      v-if="['DRAFT', 'APPROVED', 'LIVE'].includes(r.status)"
      :open="!session.staff"
    >
      <summary class="cursor-pointer font-bold">
        {{ t("កែព័ត៌មានគេហទំព័រ", "Edit website") }}
      </summary>
      <div class="flex flex-wrap gap-2 my-3">
        <button
          type="button"
          class="btn secondary small"
          :disabled="busy || uploading > 0 || !past.length"
          @click="history(false)"
        >
          ↶ {{ t("មិនធ្វើវិញ", "Undo") }}
        </button>
        <button
          type="button"
          class="btn secondary small"
          :disabled="busy || uploading > 0 || !future.length"
          @click="history(true)"
        >
          ↷ {{ t("ធ្វើឡើងវិញ", "Redo") }}
        </button>
        <button
          type="button"
          v-if="dirty"
          class="btn secondary small"
          :disabled="busy || uploading > 0"
          @click="c = JSON.parse(JSON.stringify(r.site.content))"
        >
          {{ t("បោះបង់ការកែប្រែ", "Discard changes") }}
        </button>
        <button type="button" class="btn secondary" @click="preview = !preview">
          {{
            preview
              ? t("បិទ", "Close preview")
              : t("មើលមុនរក្សាទុក", "Preview unsaved changes")
          }}
        </button>
      </div>
      <p role="status" class="text-sm mb-2">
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
      <BuilderPreview v-if="preview" :site="{ ...r.site, content: c }" />
      <form
        @keydown.enter="preventImplicitSave"
        @input="saved = ''"
        @submit.prevent="save"
      >
        <fieldset :disabled="busy" class="grid gap-4 mt-4">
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
          <template v-if="menu">
            <BuilderList
              :items="c.products"
              :limit="100"
              :copy="(item) => ({ ...item, id: productId() })"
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
          <SectionEditor
            v-if="!menu && editor(r.site.design) !== 'managed'"
            v-model="c.sections"
            :locked="uploading > 0"
            :cover="c.cover"
            :slug="r.site.slug"
            :design="r.site.design"
            @loading="uploading += $event"
          />
          <button class="btn" :disabled="busy || uploading > 0">
            {{
              r.status === "LIVE"
                ? t("រក្សាទុក និងបង្ហាញ", "Save live changes")
                : t("រក្សាទុកគំរូ", "Save draft")
            }}
          </button>
        </fieldset>
      </form>
    </details>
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
