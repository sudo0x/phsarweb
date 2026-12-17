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
  <details class="link-site">
    <summary class="btn small secondary">
      <UIcon name="i-lucide-link-2" />
      {{ t("ភ្ជាប់គេហទំព័រមួយទៀត", "Link another website") }}
    </summary>
    <form class="panel" @submit.prevent="link">
      <p class="break-words">
        {{
          t(
            "ផ្ដល់សិទ្ធិគ្រប់គ្រងគេហទំព័រនេះជាអចិន្ត្រៃយ៍ដល់",
            "Grant permanent management access to",
          )
        }}
        <strong>{{ session.username }}</strong>.
        {{ t("គណនីដើមនៅតែអាចប្រើបាន។", "The original login will still work.") }}
      </p>
      <label>
        {{ t("ឈ្មោះចូលគណនីគេហទំព័រមួយទៀត", "Other website username") }}
        <input
          v-model.trim="slug"
          autocomplete="username"
          required
          maxlength="48"
          :disabled="busy"
        />
      </label>
      <label>
        {{ t("ពាក្យសម្ងាត់គេហទំព័រមួយទៀត", "Other website password") }}
        <input
          v-model="password"
          type="password"
          autocomplete="current-password"
          required
          maxlength="64"
          :disabled="busy"
        />
      </label>
      <p v-if="error" role="alert" class="error">{{ error }}</p>
      <p v-if="linked" role="status" class="break-all">
        {{ t("បានភ្ជាប់", "Linked") }} · {{ linked }}
      </p>
      <button
        class="btn justify-self-start"
        :disabled="busy || slug === session.username"
      >
        {{ t("ភ្ជាប់គេហទំព័រ", "Link website") }}
      </button>
    </form>
  </details>
</template>

<style scoped>
.link-site {
  max-width: 100%;
  min-width: 0;
}
.link-site[open] {
  width: 100%;
}
summary::-webkit-details-marker {
  display: none;
}
summary.btn.secondary {
  list-style: none;
  color: var(--accent);
}
form {
  margin: 12px 0 0;
  grid-template-columns: minmax(0, 1fr);
  overflow-wrap: anywhere;
}
@media (min-width: 780px) {
  form {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  form p {
    grid-column: 1 / -1;
  }
}
</style>
