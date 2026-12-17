<script setup lang="ts">
import type { ListFilters } from "~/composables/usePagedList";
import type { RecordView } from "~/types";
const orderFilters = new Map<string, ListFilters>();
provide(orderFiltersKey, orderFilters);
const session = useSessionStore();
const { t } = useMarket();
const { busy, error, run } = useTask();
const username = ref(""),
  password = ref(""),
  ready = ref(false);
const sites = ref<RecordView[]>([]);
async function refresh() {
  const owner = session.username;
  if (!owner || session.staff) return;
  const records = await $fetch<RecordView[]>("/api/manage/sites");
  if (session.username === owner) sites.value = records;
}
watch(
  () => session.username,
  () => {
    orderFilters.clear();
    sites.value = [];
    error.value = "";
  },
);
onMounted(() =>
  run(async () => {
    await session.load();
    ready.value = true;
    await refresh();
  }),
);
function login() {
  run(async () => {
    await session.login(username.value, password.value);
    password.value = "";
    await refresh();
  });
}
</script>
<template>
  <main class="workspace">
    <div :class="session.username ? 'wrap py-8' : 'narrow'">
      <p v-if="error" class="error">{{ error }}</p>
      <p v-if="!ready">…</p>
      <form
        v-else-if="!session.username"
        class="panel signin"
        @submit.prevent="login"
      >
        <h2>{{ t("ចូលគណនី", "Sign in") }}</h2>
        <label
          >{{ t("ឈ្មោះចូលគណនី", "Username")
          }}<input
            v-model.trim="username"
            name="username"
            autocomplete="username"
            required
        /></label>
        <label
          >{{ t("ពាក្យសម្ងាត់", "Password")
          }}<input
            v-model="password"
            name="password"
            type="password"
            autocomplete="current-password"
            required
        /></label>
        <button :disabled="busy" class="btn">
          {{ t("ចូលគណនី", "Sign in") }}
        </button>
      </form>
      <StaffDesk v-else-if="session.staff" />
      <template v-else>
        <div class="owner-heading">
          <div class="workspace-title">
            <h2>{{ t("គេហទំព័ររបស់ខ្ញុំ", "My websites") }}</h2>
            <RefreshButton :busy="busy" @click="run(refresh)" />
          </div>
          <LinkWebsite @linked="run(refresh)" />
        </div>
        <p v-if="!busy && !sites.length">
          {{ t("មិនមានសំណើទេ", "No requests yet.") }}
        </p>
        <SiteManager
          v-for="s in sites"
          :key="s.id + s.version"
          :record="s"
          @refresh="run(refresh)"
        />
      </template>
    </div>
  </main>
</template>

<style scoped>
.owner-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin: 4px 0 22px;
}
.owner-heading h2 {
  font-size: clamp(22px, 2vw, 30px);
  letter-spacing: -0.02em;
}
</style>
