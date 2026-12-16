<script setup lang="ts">
const { locale, t } = useMarket();
const route = useRoute();
useHead(() => ({ htmlAttrs: { lang: locale.value } }));
</script>
<template>
  <UApp>
    <header v-if="!route.path.startsWith('/sites/')" class="top">
      <div class="wrap flex items-center justify-between">
        <NuxtLink to="/" class="brand"
          ><span class="mark"><i /><i /><i /></span>SphaWeb</NuxtLink
        >
        <nav class="hidden md:flex gap-9">
          <NuxtLink to="/#templates">{{
            t("គំរូគេហទំព័រ", "Templates")
          }}</NuxtLink><NuxtLink to="/#steps">{{
            t("របៀបប្រើប្រាស់", "How it works")
          }}</NuxtLink>
          <NuxtLink to="/#pricing">{{ t("តម្លៃ", "Pricing") }}</NuxtLink>
          <NuxtLink to="/#contact">{{ t("ទាក់ទង", "Contact") }}</NuxtLink>
        </nav>
        <div class="flex gap-3 items-center">
          <button class="lang" @click="locale = locale === 'km' ? 'en' : 'km'">
            <UIcon name="i-lucide-globe" />{{ t("EN", "ខ្មែរ") }}</button
          ><NuxtLink class="btn small" to="/dashboard"
            ><UIcon name="i-lucide-user-round" />{{
              t("គណនី", "Account")
            }}</NuxtLink
          >
        </div>
      </div>
    </header>
    <NuxtPage />
  </UApp>
</template>
