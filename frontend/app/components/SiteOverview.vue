<script setup lang="ts">
import { hasMenu } from "~/designs";
import type { RecordView } from "~/types";

const { record: r } = defineProps<{ record: RecordView }>();
const session = useSessionStore();
const { t, title } = useMarket();
const menu = computed(() => hasMenu(r.site.design));
const stats = ref<{ week: number; total: number }>();
const statsFailed = ref(false);
const status = computed(
  () =>
    ({
      PENDING: t("រង់ចាំការទូទាត់", "Pending payment"),
      DRAFT: t("គំរូ", "Draft"),
      APPROVED: t("បានអនុម័ត", "Approved"),
      LIVE: t("កំពុងដំណើរការ", "Live"),
      SUSPENDED: t("បានផ្អាក", "Suspended"),
    })[r.status],
);
const coverFailed = ref(false);
watch(
  () => r,
  async (_, __, onCleanup) => {
    if (session.staff) return;
    const controller = new AbortController();
    onCleanup(() => controller.abort());
    statsFailed.value = false;
    try {
      stats.value = await $fetch("/api/manage/" + r.site.slug + "/stats", {
        signal: controller.signal,
      });
    } catch {
      if (controller.signal.aborted) return;
      statsFailed.value = true;
      stats.value = undefined;
    }
  },
  { immediate: true },
);
</script>
<template>
  <div class="site-overview">
    <div v-if="!session.staff" class="site-cover">
      <img
        v-if="!coverFailed"
        :src="r.site.content.cover"
        alt=""
        loading="lazy"
        referrerpolicy="no-referrer"
        @error="coverFailed = true"
      />
      <UIcon v-else name="i-lucide-image" />
    </div>
    <div class="site-info">
      <div class="site-heading">
        <h3>{{ r.site.content.name }}</h3>
        <span class="site-status" :data-state="r.status">{{
          session.staff ? r.status : status
        }}</span>
      </div>
      <p class="address">
        <UIcon name="i-lucide-globe" />/sites/{{ r.site.slug }}
      </p>
      <div class="plan">
        <span
          ><UIcon name="i-lucide-panels-top-left" />{{
            title(r.site.design)
          }}</span
        >
        <span
          ><UIcon name="i-lucide-credit-card" />${{ r.setup }} + ${{
            r.monthly
          }}/{{ t("ខែ", "mo") }}</span
        >
        <span v-if="r.renewal"
          ><UIcon name="i-lucide-calendar-days" />{{ t("បន្តសេវា", "Renewal") }}
          {{ r.renewal }}</span
        >
        <span><UIcon name="i-lucide-user-round" />{{ r.contact }}</span>
      </div>
      <div class="site-actions">
        <slot />
        <NuxtLink
          v-if="r.status === 'LIVE'"
          class="btn small secondary"
          :to="'/sites/' + r.site.slug"
        >
          {{ t("មើលគេហទំព័រ", "View website")
          }}<UIcon name="i-lucide-arrow-up-right" />
        </NuxtLink>
        <NuxtLink class="review-link" :to="'/preview/' + r.id">
          <UIcon name="i-lucide-lock-keyhole" />{{
            t("ពិនិត្យឯកជន", "Private review")
          }}
        </NuxtLink>
      </div>
    </div>
  </div>
  <div v-if="!session.staff" class="metrics">
    <div>
      <UIcon name="i-lucide-chart-no-axes-combined" /><span>{{
        t("ចំនួនមើល ៧ ថ្ងៃ", "Page views · 7 days")
      }}</span
      ><b>{{ stats?.week ?? "—" }}</b>
    </div>
    <div>
      <UIcon name="i-lucide-eye" /><span>{{
        t("ចំនួនមើលសរុប", "Total page views")
      }}</span
      ><b>{{ stats?.total ?? "—" }}</b>
    </div>
    <div>
      <UIcon name="i-lucide-layers" /><span>{{
        menu ? t("ផលិតផល", "Items") : t("ផ្នែក", "Sections")
      }}</span
      ><b>{{
        menu ? r.site.content.products.length : r.site.content.sections.length
      }}</b>
    </div>
    <div v-if="menu">
      <UIcon name="i-lucide-circle-off" /><span>{{
        t("អស់ស្តុក", "Unavailable")
      }}</span
      ><b>{{
        r.site.content.products.filter((p) => !p.available || p.stock === 0)
          .length
      }}</b>
    </div>
  </div>

  <p v-if="statsFailed" role="status">
    {{ t("មិនអាចផ្ទុកចំនួនមើលបានទេ", "Page views unavailable. Try refreshing.") }}
  </p>
</template>
<style scoped>
.site-overview,
.site-info {
  display: grid;
  min-width: 0;
  align-items: center;
}
.owner-site .site-overview {
  grid-template-columns: minmax(200px, 28%) minmax(0, 1fr);
  gap: clamp(20px, 2.2vw, 36px);
}
.site-cover {
  height: 100%;
  min-height: 184px;
  width: 100%;
  position: relative;
  display: grid;
  place-items: center;
  overflow: hidden;
  border-radius: 12px;
  background: #f2f2f8;
  color: #777795;
  font-size: 32px;
}
.site-cover img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  min-height: 0;
  object-fit: cover;
}
.site-info {
  overflow-wrap: anywhere;
  grid-template-columns: minmax(0, 1fr);
}
.site-heading,
.address,
.plan,
.plan span,
.site-actions,
.review-link,
.site-status {
  display: flex;
  align-items: center;
  gap: 8px;
}
.site-heading,
.plan,
.site-actions {
  flex-wrap: wrap;
  gap: 10px 14px;
}
.owner-site h3 {
  font-size: clamp(21px, 2vw, 28px);
  line-height: 1.35;
  letter-spacing: -0.02em;
}
.site-status {
  background: #f1f0fd;
  color: #5038bc;
  font-weight: 700;
  font-size: 12px;
  padding: 3px 11px;
  border-radius: 30px;
}
.site-status::before {
  content: "";
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: currentColor;
}
.site-status[data-state="LIVE"] {
  background: #e0f7ef;
  color: #097053;
}
.site-status:is([data-state="PENDING"], [data-state="SUSPENDED"]) {
  background: #fff3d9;
  color: #8b4c09;
}
.address,
.plan,
.review-link {
  color: var(--muted);
  font-size: 14px;
}
.address {
  margin-top: 5px;
}
.plan {
  margin: 14px 0 20px;
  gap: 6px 22px;
  color: #44455d;
  font-size: 13px;
}
.plan :deep(.iconify),
.address :deep(.iconify) {
  flex-shrink: 0;
  font-size: 16px;
  color: #797994;
}
.review-link {
  font-weight: 650;
  min-height: 42px;
  padding: 0 5px;
}
.review-link:hover {
  color: var(--accent);
  text-decoration: underline;
}
.owner-site .metrics {
  margin: 0;
  border-top: 1px solid var(--line);
  padding-top: 22px;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 20px;
}
.owner-site .metrics > div {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  gap: 0 14px;
  align-items: center;
  color: var(--ink);
  background: none;
  border: none;
  border-radius: 0;
  padding: 0;
  overflow-wrap: anywhere;
}
.metrics span {
  opacity: 1;
  color: var(--muted);
}
.metrics b {
  font-size: 23px;
  line-height: 1.4;
}
.metrics .iconify {
  grid-row: span 2;
  width: 20px;
  height: 20px;
  color: #6045d6;
  margin: 12px;
}
.metrics > div {
  position: relative;
}
.metrics > div::before {
  content: "";
  position: absolute;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: #f1eeff;
}
@media (max-width: 760px) {
  .owner-site .site-overview {
    grid-template-columns: minmax(0, 1fr);
    gap: 16px;
  }
  .site-cover {
    min-height: 0;
    height: clamp(120px, 40vw, 200px);
  }
  .site-actions {
    gap: 6px;
  }
  .site-actions :deep(.btn) {
    flex: 1 1 auto;
  }
  .review-link {
    justify-content: center;
    flex: 1 1 100%;
  }
  .owner-site .metrics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
    padding-top: 16px;
  }
  .owner-site .metrics > div {
    grid-template-columns: minmax(0, 1fr);
    align-content: start;
  }
  .metrics .iconify,
  .metrics > div::before {
    display: none;
  }
  .plan {
    gap: 6px 14px;
    margin-bottom: 16px;
  }
}
</style>
