<script setup lang="ts">
import type { RecordView } from "~/types";
const { t } = useMarket();
const url =
  "/api/public/preview/" + encodeURIComponent(String(useRoute().params.id));
const { data, refresh } = await useFetch<RecordView>(url);
if (!data.value) throw createError({ statusCode: 404 });
useHead({ meta: [{ name: "robots", content: "noindex" }] });
const { busy, error, run } = useTask();
function approve() {
  run(async () => {
    await mutate(url + "/approve?version=" + data.value?.version);
    await refresh();
  });
}
</script>
<template>
  <main v-if="data">
    <div class="wrap py-6">
      <h3>{{ t("ការពិនិត្យឯកជន", "Private review") }} · {{ data.status }}</h3>
      <p v-if="data.status === 'PENDING'">
        {{ t("កំពុងរង់ចាំការបញ្ជាក់ការទូទាត់", "Waiting for payment verification") }}
      </p>
      <button
        v-if="data.status === 'DRAFT'"
        class="btn"
        :disabled="busy"
        @click="approve"
      >
        {{ t("យល់ព្រមបោះពុម្ព", "Approve for publication") }}
      </button>
      <NuxtLink
        v-if="data.status === 'LIVE'"
        :to="'/sites/' + data.site.slug"
        class="btn"
        >{{ t("មើលគេហទំព័រ", "View website") }}</NuxtLink
      >
      <p class="error">{{ error }}</p>
    </div>
    <Storefront
      v-if="['DRAFT', 'APPROVED'].includes(data.status)"
      :site="data.site"
      :review="data.id"
      demo
    />
  </main>
</template>
