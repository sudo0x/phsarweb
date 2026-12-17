<script setup lang="ts">
import type { Order } from "~/types";
const emit = defineEmits<{ stock: [] }>();
const props = defineProps<{ slug: string }>();
const { t } = useMarket();
const { busy, error, run } = useTask();
const url = "/api/manage/" + props.slug + "/orders";
const filters = inject(orderFiltersKey)!;
const state =
  filters.get(props.slug) ?? reactive({ page: 0, query: "", status: "" });
filters.set(props.slug, state);
const { result, loading, failure, reload, toolbar, changePage } =
  usePagedList<Order>(url + "/page", () => ({}), state);
function change(id: string, action: string) {
  run(async () => {
    await mutate(url + "/" + id + "?action=" + action);
    await reload();
    if (action === "ACCEPTED" || action === "CANCELLED") emit("stock");
  });
}
</script>
<template>
  <div>
    <div ref="toolbar" class="toolbar scroll-mt-24">
      <input
        v-model="state.query"
        type="search"
        :disabled="busy"
        :aria-label="t('ស្វែងរកការបញ្ជាទិញ', 'Search orders')"
        :placeholder="t('ទំនាក់ទំនង ឬលេខបញ្ជាទិញ', 'Contact or order ID')"
      />
      <select
        v-model="state.status"
        :disabled="busy"
        :aria-label="t('ស្ថានភាពបញ្ជាទិញ', 'Order status')"
      >
        <option value="">{{ t("គ្រប់ស្ថានភាព", "All statuses") }}</option>
        <option value="NEW">{{ t("ថ្មី", "New") }}</option>
        <option value="ACCEPTED">{{ t("បានទទួល", "Accepted") }}</option>
        <option value="COMPLETED">{{ t("បានបញ្ចប់", "Completed") }}</option>
        <option value="CANCELLED">{{ t("បានបោះបង់", "Cancelled") }}</option>
      </select>
    </div>
    <button class="btn secondary" :disabled="busy || loading" @click="reload">
      {{ t("ផ្ទុកការបញ្ជាទិញឡើងវិញ", "Refresh orders") }}
    </button>
    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="loading" role="status">{{ t("កំពុងផ្ទុក…", "Loading…") }}</p>
    <p v-else-if="failure" role="alert" class="error">{{ failure }}</p>
    <template v-else-if="result">
      <p v-if="!result.items.length" class="panel">
        {{ t("គ្មានការបញ្ជាទិញដែលត្រូវគ្នា", "No matching orders") }}
      </p>
      <fieldset
        v-for="o in result.items"
        :key="o.id"
        :disabled="busy"
        class="panel"
      >
        <b>{{ o.contact }} · {{ o.status }}</b
        ><small>{{ o.id }} · {{ new Date(o.created).toLocaleString() }}</small>
        <b
          >{{ t("សរុប", "Total") }} ${{
            o.lines.reduce((sum, l) => sum + l.price * l.quantity, 0).toFixed(2)
          }}</b
        >
        <div v-for="(line, i) in o.lines" :key="i">
          {{ line.quantity }} × {{ line.name }} · ${{ line.price.toFixed(2) }}
        </div>
        <button
          v-if="o.status === 'NEW'"
          class="btn"
          @click="change(o.id, 'ACCEPTED')"
        >
          {{ t("ទទួល", "Accept") }}
        </button>
        <button
          v-if="o.status === 'ACCEPTED'"
          class="btn"
          @click="change(o.id, 'COMPLETED')"
        >
          {{ t("បញ្ចប់", "Complete") }}
        </button>
        <button
          v-if="['NEW', 'ACCEPTED'].includes(o.status)"
          class="btn secondary"
          @click="change(o.id, 'CANCELLED')"
        >
          {{ t("បោះបង់", "Cancel") }}
        </button>
        <button
          v-if="!o.notified"
          class="btn secondary"
          @click="change(o.id, 'RETRY')"
        >
          {{ t("ផ្ញើ Telegram ម្តងទៀត", "Retry Telegram") }}
        </button>
      </fieldset>
      <PageControls
        :page="result.page"
        :has-next="result.hasNext"
        :busy="busy"
        @change="changePage"
      />
    </template>
  </div>
</template>
