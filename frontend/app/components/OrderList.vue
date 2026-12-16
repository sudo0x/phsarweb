<script setup lang="ts">
import type { Order } from "~/types";
const emit = defineEmits<{ stock: [] }>();
const props = defineProps<{ slug: string }>();
const { t } = useMarket();
const { busy, error, run } = useTask();
const url = "/api/manage/" + props.slug + "/orders";
const orders = ref<Order[]>([]);
async function refresh() {
  orders.value = await $fetch<Order[]>(url);
}
onMounted(() => run(refresh));
function change(id: string, action: string) {
  run(async () => {
    await mutate(url + "/" + id + "?action=" + action);
    await refresh();
    if (action === "ACCEPTED" || action === "CANCELLED") emit("stock");
  });
}
</script>
<template>
  <div>
    <button class="btn secondary" @click="run(refresh)">
      {{ t("ផ្ទុកការបញ្ជាទិញឡើងវិញ", "Refresh orders") }} ({{ orders.length }})
    </button>
    <p class="error">{{ error }}</p>
    <fieldset v-for="o in orders" :key="o.id" :disabled="busy" class="panel">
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
  </div>
</template>
