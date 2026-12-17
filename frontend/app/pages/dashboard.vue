<script setup lang="ts">
import type { ListFilters } from "~/composables/usePagedList";
import type { RecordView } from "~/types";
const orderFilters = new Map<string, ListFilters>();
provide(orderFiltersKey, orderFilters);
const session = useSessionStore();
const { t } = useMarket();
const { busy, error, run } = useTask();
const ready = ref(false);
const revealed = ref(false);
const failure = ref<"credentials" | "connection" | null>(null);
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
function loadDashboard() {
  run(async () => {
    await session.load();
    ready.value = true;
    await refresh();
  });
}
const wide = ref(false);
onMounted(() => {
  loadDashboard();
  const media = window.matchMedia("(min-width: 1000px)");
  const syncWidth = () => {
    wide.value = media.matches;
  };
  syncWidth();
  media.addEventListener("change", syncWidth);
  onBeforeUnmount(() => media.removeEventListener("change", syncWidth));
});

function login(event: SubmitEvent) {
  const fields = new FormData(event.currentTarget as HTMLFormElement);
  run(async () => {
    failure.value = null;
    revealed.value = false;
    try {
      await session.login(
        String(fields.get("username")).trim(),
        String(fields.get("password")),
      );
    } catch (cause) {
      failure.value =
        cause instanceof Error &&
        "statusCode" in cause &&
        cause.statusCode === 401
          ? "credentials"
          : "connection";
      return;
    }
    await refresh();
  });
}
</script>
<template>
  <main class="workspace" :class="{ 'signin-page': !session.username }">
    <div :class="session.username ? 'wrap py-8' : 'signin-container'">
      <SigninShowcase v-if="ready && !session.username && wide" />
      <p v-if="ready && error" class="error">{{ error }}</p>
      <div v-if="!ready" class="panel signin" role="status">
        <template v-if="error">
          {{ t("មិនអាចភ្ជាប់បានទេ។", "Couldn’t connect to PhsarWeb.") }}
          <button class="btn" @click="loadDashboard">
            {{ t("ព្យាយាមម្ដងទៀត", "Try again") }}
          </button>
        </template>
        <template v-else>{{ t("កំពុងផ្ទុក…", "Loading…") }}</template>
      </div>
      <form
        v-else-if="!session.username"
        class="panel signin"
        aria-labelledby="signin-title"
        method="post"
        @input="failure = null"
        @submit.prevent="login"
      >
        <div class="signin-heading">
          <div><UIcon name="i-lucide-store" aria-hidden="true" /></div>
          <h1 id="signin-title">{{ t("ចូលគណនី", "Sign in") }}</h1>
          <p>
            {{
              t(
                "ផ្ទាំងគ្រប់គ្រងសម្រាប់ម្ចាស់គេហទំព័រ និងបុគ្គលិក",
                "Dashboard for website owners and staff",
              )
            }}
          </p>
        </div>
        <div>
          <label for="username">{{ t("ឈ្មោះចូលគណនី", "Username") }}</label>
          <input
            id="username"
            name="username"
            autocomplete="username"
            autocapitalize="none"
            autocorrect="off"
            spellcheck="false"
            aria-describedby="username-help"
            :readonly="busy"
            pattern=".*\S.*"
            required
          />
          <p id="username-help">
            {{
              t(
                "ប្រើឈ្មោះខ្លីរបស់គេហទំព័រ (ឧ. lotus-cafe)។ បុគ្គលិកប្រើឈ្មោះចូលគណនីរបស់ខ្លួន។",
                "Use your website slug (for example, lotus-cafe) or your staff username.",
              )
            }}
          </p>
        </div>
        <div>
          <label for="password">{{ t("ពាក្យសម្ងាត់", "Password") }}</label>
          <div class="signin-password">
            <input
              id="password"
              name="password"
              :type="revealed ? 'text' : 'password'"
              autocomplete="current-password"
              autocapitalize="none"
              autocorrect="off"
              spellcheck="false"
              :readonly="busy"
              required
            />
            <button
              type="button"
              :disabled="busy"
              :aria-label="
                revealed
                  ? t('លាក់ពាក្យសម្ងាត់', 'Hide password')
                  : t('បង្ហាញពាក្យសម្ងាត់', 'Show password')
              "
              aria-controls="password"
              @click="revealed = !revealed"
            >
              <UIcon
                v-if="revealed"
                name="i-lucide-eye-off"
                aria-hidden="true"
              />
              <UIcon v-else name="i-lucide-eye" aria-hidden="true" />
            </button>
          </div>
        </div>
        <p v-if="failure" class="error" role="alert">
          {{
            failure === "credentials"
              ? t(
                  "ឈ្មោះចូលគណនី ឬពាក្យសម្ងាត់មិនត្រឹមត្រូវ។ សូមពិនិត្យ ហើយព្យាយាមម្ដងទៀត។",
                  "Check your username and password, then try again.",
                )
              : t(
                  "មិនអាចចូលគណនីបានទេ។ សូមពិនិត្យការតភ្ជាប់ ហើយព្យាយាមម្ដងទៀត។",
                  "Couldn’t sign in. Check your connection and try again.",
                )
          }}
        </p>
        <button type="submit" :disabled="busy" class="btn">
          {{ busy ? t("កំពុងចូលគណនី…", "Signing in…") : t("ចូលគណនី", "Sign in") }}
          <UIcon v-if="!busy" name="i-lucide-arrow-right" aria-hidden="true" />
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
