<script setup lang="ts">
const { locale, t } = useMarket();
const route = useRoute();
const session = useSessionStore();
const name = computed(() =>
  session.staff ? "PhsarWeb Admin" : session.username,
);
const { run, busy, error } = useTask();
onMounted(() => {
  if (route.name !== "dashboard" && !route.path.startsWith("/sites/"))
    void run(session.load);
});
useHead(() => ({ htmlAttrs: { lang: locale.value } }));
</script>
<template>
  <UApp>
    <header v-if="!route.path.startsWith('/sites/')" class="top">
      <div class="wrap flex items-center justify-between">
        <NuxtLink to="/" class="brand"
          ><span class="mark"><i /><i /><i /></span>PhsarWeb</NuxtLink
        >
        <nav class="hidden lg:flex gap-6 xl:gap-9">
          <NuxtLink to="/#templates">{{
            t("គំរូគេហទំព័រ", "Templates")
          }}</NuxtLink><NuxtLink to="/#steps">{{
            t("របៀបប្រើប្រាស់", "How it works")
          }}</NuxtLink>
          <NuxtLink to="/#pricing">{{ t("តម្លៃ", "Pricing") }}</NuxtLink>
          <NuxtLink to="/#contact">{{ t("ទាក់ទង", "Contact") }}</NuxtLink>
        </nav>
        <div class="account-actions">
          <button class="lang" @click="locale = locale === 'km' ? 'en' : 'km'">
            <UIcon name="i-lucide-globe" />{{ t("EN", "ខ្មែរ") }}
          </button>
          <template v-if="session.username">
            <NuxtLink
              class="identity"
              to="/dashboard"
              :aria-label="name"
              :title="name"
            >
              <UIcon name="i-lucide-user-round" />
              <span class="identity-name">{{ name }}</span>
            </NuxtLink>
            <button
              class="sign-out"
              :disabled="busy"
              @click="run(session.logout)"
            >
              {{ t("ចាកចេញ", "Sign out") }}
            </button>
          </template>
          <NuxtLink v-else class="btn small" to="/dashboard"
            ><UIcon name="i-lucide-user-round" />{{
              t("គណនី", "Account")
            }}</NuxtLink
          >
        </div>
      </div>
      <p v-if="error" class="wrap error" role="alert">{{ error }}</p>
    </header>
    <NuxtPage />
  </UApp>
</template>
