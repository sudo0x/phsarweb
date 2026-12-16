<script setup lang="ts">
import type { RecordView } from "~/types";
const props = defineProps<{ record: RecordView }>();
const emit = defineEmits<{ refresh: [] }>();
const { busy, run, error } = useTask();
const contact = ref(props.record.contact),
  domain = ref(props.record.domain || ""),
  renewal = ref(props.record.renewal);
function submit() {
  run(async () => {
    await mutate(
      "/api/staff/" + props.record.site.slug + "/settings",
      {
        contact: contact.value,
        domain: domain.value || null,
        renewal: renewal.value,
        version: props.record.version,
      },
      "PUT",
    );
    emit("refresh");
  });
}
</script>
<template>
  <form class="panel" @submit.prevent="submit">
    <h3>Account &amp; subscription</h3>
    <label
      >Customer contact<input v-model.trim="contact" required maxlength="120"
    /></label>
    <label
      >Requested domain · tracking only<input
        v-model.trim="domain"
        placeholder="shop.example.com"
        maxlength="253"
    /></label>
    <label v-if="record.renewal"
      >Next renewal<input v-model="renewal" type="date" required
    /></label>
    <p v-if="error" class="error">{{ error }}</p>
    <button class="btn" :disabled="busy">Save account</button>
  </form>
</template>
