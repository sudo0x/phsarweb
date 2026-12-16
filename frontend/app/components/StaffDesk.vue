<script setup lang="ts">
import { designKeys, family } from "~/designs";
import type { RecordView, Listing, Activity, Inquiry, Design } from "~/types";
const props = defineProps<{ sites: RecordView[] }>();
const emit = defineEmits<{ refresh: [] }>();
const { title, category } = useMarket();
const { run, busy, error } = useTask();
const tabs = [
  ["Overview", "i-lucide-layout-dashboard"],
  ["Customers", "i-lucide-users"],
  ["Websites", "i-lucide-panels-top-left"],
  ["Payments", "i-lucide-receipt-text"],
  ["Subscriptions", "i-lucide-calendar-days"],
  ["Domains", "i-lucide-globe"],
  ["Templates", "i-lucide-blocks"],
  ["Inbox", "i-lucide-inbox"],
  ["Activity", "i-lucide-history"],
] as const;
type Tab = (typeof tabs)[number][0];
const page = ref<Tab>("Overview"),
  query = ref(""),
  filter = ref(""),
  opened = ref("");
const listings = ref<Listing[]>([]),
  events = ref<Activity[]>([]),
  inbox = ref<Inquiry[]>([]);
const selected = computed(() => props.sites.find((s) => s.id === opened.value));
const live = computed(() => props.sites.filter((s) => s.status === "LIVE"));
const paid = computed(() => props.sites.filter((s) => s.paymentRef));
const today = () =>
  new Intl.DateTimeFormat("sv-SE", { timeZone: "Asia/Phnom_Penh" }).format(
    new Date(),
  );
const overdue = (s: RecordView) => !!s.renewal && s.renewal <= today();
const metrics = computed(
  () =>
    [
      [
        "Verified setup fees",
        "$" + paid.value.reduce((sum, s) => sum + s.setup, 0),
        "Payments",
      ],
      [
        "Monthly fees · live sites",
        "$" + live.value.reduce((sum, s) => sum + s.monthly, 0),
        "Subscriptions",
      ],
      ["Live websites", live.value.length, "Websites"],
      [
        "Awaiting payment",
        props.sites.filter((s) => s.status === "PENDING").length,
        "Payments",
      ],
    ] as const,
);
const rows = computed(() =>
  props.sites.filter((s) => {
    if (
      page.value === "Overview" &&
      !["PENDING", "DRAFT", "APPROVED"].includes(s.status) &&
      !overdue(s)
    )
      return false;
    if (page.value === "Subscriptions" && !s.renewal) return false;
    if (filter.value && s.status !== filter.value) return false;
    return [
      s.site.slug,
      s.contact,
      s.site.content.name,
      s.paymentRef,
      s.domain,
      title(s.site.design),
    ]
      .join(" ")
      .toLowerCase()
      .includes(query.value.trim().toLowerCase());
  }),
);
const saved = ref("");
const unlisted = ref<Design[]>([]);
function remember(offers: Listing[]) {
  unlisted.value = offers.filter((o) => !o.active).map((o) => o.design);
}
function load() {
  return run(async () => {
    const [offers, history, messages] = await Promise.all([
      $fetch<Listing[]>("/api/staff/templates"),
      $fetch<Activity[]>("/api/staff/activity"),
      $fetch<Inquiry[]>("/api/staff/inquiries"),
    ]);
    listings.value = offers;
    remember(offers);
    events.value = history;
    inbox.value = messages;
  });
}
onMounted(load);
function navigate(tab: Tab) {
  page.value = tab;
  opened.value = "";
  query.value = "";
  filter.value = "";
  saved.value = "";
  void load();
  emit("refresh");
}
const designs = designKeys;
const missing = computed(() =>
  designs.filter((d) => !listings.value.some((l) => l.design === d)),
);
function setListing(design: Design, create: boolean) {
  if (
    !create &&
    !window.confirm(
      "Remove this unlisted offer? Existing websites are unaffected.",
    )
  )
    return;
  run(async () => {
    await mutate(
      "/api/staff/templates/" + design,
      undefined,
      create ? "POST" : "DELETE",
    );
    listings.value = await $fetch<Listing[]>("/api/staff/templates");
    remember(listings.value);
    saved.value =
      title(design) + (create ? " created as unlisted" : " removed");
    clearNuxtData("catalog");
  });
}
function updateOffer(l: Listing) {
  run(async () => {
    await mutate("/api/staff/templates", l, "PUT");
    unlisted.value = unlisted.value.filter((d) => d !== l.design);
    if (!l.active) unlisted.value.push(l.design);
    saved.value = title(l.design) + " updated";
    clearNuxtData("catalog");
  });
}
function handle(m: Inquiry) {
  run(async () => {
    await mutate(
      "/api/staff/inquiries/" + m.id + "?handled=" + !m.handled,
      {},
      "PUT",
    );
    m.handled = !m.handled;
  });
}
const format = (date: string) =>
  new Date(date).toLocaleString("en-GB", {
    dateStyle: "medium",
    timeStyle: "short",
    timeZone: "Asia/Phnom_Penh",
  });
</script>
<template>
  <div class="desk">
    <aside>
      <small>Workspace</small
      ><button
        v-for="[tab, icon] in tabs"
        :key="tab"
        :class="{ chosen: page === tab }"
        @click="navigate(tab)"
      >
        <UIcon :name="icon" />{{ tab
        }}<b v-if="tab === 'Inbox' && inbox.some((m) => !m.handled)">{{
          inbox.filter((m) => !m.handled).length
        }}</b>
      </button>
    </aside>
    <div class="min-w-0">
      <div class="line">
        <h2>{{ page }}</h2>
        <button class="btn secondary small" @click="navigate(page)">
          <UIcon name="i-lucide-refresh-cw" />Refresh
        </button>
      </div>
      <p v-if="error" class="error">{{ error }}</p>
      <div v-if="page === 'Overview'" class="metrics">
        <button
          v-for="[label, value, tab] in metrics"
          :key="label"
          @click="navigate(tab)"
        >
          <span>{{ label }}</span><b>{{ value }}</b>
        </button>
      </div>
      <template v-if="page === 'Templates'">
        <p>
          Prices apply to new requests only. Unlisting a design preserves
          existing sites.
        </p>
        <p role="status">{{ saved }}</p>
        <div class="flex flex-wrap gap-2">
          <button
            v-for="design in missing"
            :key="design"
            class="btn small"
            :disabled="busy"
            @click="setListing(design, true)"
          >
            + Create {{ title(design) }} listing
          </button>
        </div>
        <form
          v-for="offer in listings"
          :key="offer.design"
          class="panel offer"
          @submit.prevent="updateOffer(offer)"
        >
          <div>
            <h3>{{ title(offer.design) }}</h3>
            <p>{{ category(offer.design) }}</p>
            <button
              type="button"
              v-if="!offer.active && unlisted.includes(offer.design)"
              class="error text-sm"
              :disabled="busy"
              @click="setListing(offer.design, false)"
            >
              Remove listing
            </button>
          </div>
          <label
            >Setup ($)<input
              type="number"
              v-model.number="offer.setup"
              min="1"
              max="9999"
              required
          /></label>
          <label
            >Monthly ($)<input
              type="number"
              v-model.number="offer.monthly"
              :disabled="family(offer.design) === 'wedding'"
              :min="family(offer.design) === 'wedding' ? 0 : 1"
              max="999"
              required
          /></label>
          <label><input type="checkbox" v-model="offer.active" /> Listed</label
          ><button class="btn small" :disabled="busy">Save</button>
        </form>
      </template>
      <template v-else-if="page === 'Activity'"
        ><p>Last 100 site events · Cambodia time</p>
        <div class="panel">
          <div class="line" v-for="(e, i) in events" :key="i">
            <b>{{ e.slug }}</b><span>{{ e.actor }} · {{ e.status }}</span
            ><small>{{ format(e.created) }}</small>
          </div>
          <p v-if="!events.length">No site events yet.</p>
        </div></template
      >
      <template v-else-if="page === 'Inbox'"
        ><p v-if="!inbox.length" class="panel">
          Contact requests will appear here.
        </p>
        <div class="panel" v-for="m in inbox" :key="m.id">
          <div class="line">
            <b>{{ m.contact }}</b><small>{{ format(m.created) }}</small>
          </div>
          <p class="whitespace-pre-line">{{ m.message }}</p>
          <button
            class="btn small secondary"
            :disabled="busy"
            @click="handle(m)"
          >
            {{ m.handled ? "Reopen" : "Mark handled" }}
          </button>
        </div></template
      >
      <template v-else-if="selected">
        <button class="my-4" @click="opened = ''">← All results</button>
        <SiteManager
          :record="selected"
          :key="selected.id + selected.version"
          @refresh="emit('refresh')"
        />
        <StaffSettings
          :key="'settings' + selected.id + selected.version"
          :record="selected"
          @refresh="emit('refresh')"
        />
      </template>
      <template v-else>
        <h3 v-if="page === 'Overview'">Needs attention</h3>
        <p v-if="page === 'Domains'">
          Track customer domains here. DNS and routing require separate setup.
        </p>
        <p v-if="page === 'Subscriptions'">
          Dates due today or earlier are highlighted. Renewals are manual.
        </p>
        <div class="toolbar">
          <input
            v-model="query"
            type="search"
            placeholder="Search name, contact, domain or payment"
            aria-label="Search sites"
          />
          <select v-model="filter" aria-label="Filter by status">
            <option value="">All statuses</option>
            <option
              v-for="status in [
                'PENDING',
                'DRAFT',
                'APPROVED',
                'LIVE',
                'SUSPENDED',
              ]"
              :key="status"
            >
              {{ status }}
            </option>
          </select>
        </div>
        <div class="panel directory">
          <button
            class="entry"
            v-for="s in rows"
            :key="s.id"
            @click="opened = s.id"
          >
            <span
              ><b>{{ s.site.content.name }}</b
              ><small
                >/{{ s.site.slug }} · {{ title(s.site.design) }}</small
              ></span
            >
            <span v-if="page === 'Payments'"
              >${{ s.setup }} · {{ s.paymentRef || "Unverified" }}</span
            >
            <span v-else-if="page === 'Domains'">{{
              s.domain || "Assign domain"
            }}</span>
            <span
              v-else-if="
                page === 'Subscriptions' || (overdue(s) && page === 'Overview')
              "
              :class="{ error: overdue(s) }"
              >{{ s.renewal }} · ${{ s.monthly }}/mo</span
            >
            <span v-else>{{ s.contact }}</span>
            <span :class="['badge', s.status]">{{ s.status }}</span><UIcon
              name="i-lucide-chevron-right"
            />
          </button>
          <div class="empty" v-if="!rows.length">
            <UIcon name="i-lucide-inbox" />
            <h3>
              {{
                page === "Overview" && !query && !filter
                  ? "All caught up"
                  : "No matching sites"
              }}
            </h3>
            <p>Requests, draft reviews and renewals appear here.</p>
          </div>
        </div></template
      >
    </div>
  </div>
</template>
