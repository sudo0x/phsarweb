<script setup lang="ts">
const session = useSessionStore();
const { t } = useMarket();
const { run, busy, error } = useTask();
const emit = defineEmits<{ linked: [] }>();
const slug = ref("");
const password = ref("");
const linked = ref("");
function link() {
  run(async () => {
    linked.value = "";
    const target = slug.value;
    try {
      await mutate("/api/manage/memberships", {
        expectedLogin: session.username,
        slug: target,
        password: password.value,
      });
      linked.value = target;
      slug.value = "";
      emit("linked");
    } finally {
      password.value = "";
    }
  });
}
</script>

<template>
  <details class="panel mb-6">
    <summary class="cursor-pointer font-semibold">
      {{ t("ភ្ជាប់គេហទំព័រមួយទៀត", "Link another website") }}
    </summary>
    <form class="mt-4 grid gap-3" @submit.prevent="link">
      <p class="break-words">
        {{ t("ផ្ដល់សិទ្ធិគ្រប់គ្រងគេហទំព័រនេះជាអចិន្ត្រៃយ៍ដល់", "Grant permanent management access to") }}
        <strong>{{ session.username }}</strong>.
        {{ t("គណនីដើមនៅតែអាចប្រើបាន។", "The original login will still work.") }}
      </p>
      <label>
        {{ t("ឈ្មោះចូលគណនីគេហទំព័រមួយទៀត", "Other website username") }}
        <input v-model.trim="slug" autocomplete="username" required maxlength="48" :disabled="busy" />
      </label>
      <label>
        {{ t("ពាក្យសម្ងាត់គេហទំព័រមួយទៀត", "Other website password") }}
        <input v-model="password" type="password" autocomplete="current-password" required maxlength="64" :disabled="busy" />
      </label>
      <p v-if="error" role="alert" class="error">{{ error }}</p>
      <p v-if="linked" role="status" class="break-all">
        {{ t("បានភ្ជាប់", "Linked") }} · {{ linked }}
      </p>
      <button class="btn justify-self-start" :disabled="busy || slug === session.username">
        {{ t("ភ្ជាប់គេហទំព័រ", "Link website") }}
      </button>
    </form>
  </details>
</template>
