<script setup lang="ts">
import type { RecordView } from "~/types";
const session = useSessionStore();
const { t } = useMarket();
const { busy, error, run } = useTask();
const username = ref(""),
  password = ref(""),
  ready = ref(false);
const sites = ref<RecordView[]>([]);
async function refresh() {
  sites.value = session.username
    ? await $fetch<RecordView[]>("/api/manage/sites")
    : [];
}
onMounted(() =>
  run(async () => {
    await session.load();
    await refresh();
    ready.value = true;
  }),
);
function login() {
  run(async () => {
    await session.login(username.value, password.value);
    password.value = "";
    await refresh();
  });
}
function logout() {
  run(async () => {
    await session.logout();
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
      <template v-else
        ><div class="flex items-center justify-between">
          <h2>{{ session.staff ? "SphaWeb Admin" : session.username }}</h2>
          <button class="btn secondary small" @click="logout">
            {{ t("ចាកចេញ", "Sign out") }}
          </button>
        </div>
        <StaffDesk
          v-if="session.staff"
          :sites="sites"
          @refresh="run(refresh)" />
        <template v-else
          ><p v-if="!sites.length">{{ t("មិនមានសំណើទេ", "No requests yet.") }}</p>
          <SiteManager
            v-for="s in sites"
            :key="s.id + s.version"
            :record="s"
            @refresh="run(refresh)" /></template
      ></template>
    </div>
  </main>
</template>
