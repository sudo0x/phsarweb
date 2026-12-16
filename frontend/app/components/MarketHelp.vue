<script setup lang="ts">
import type { Offer } from "~/types";
defineProps<{ offers: Offer[] }>();
const { t, title, features } = useMarket();
const form = reactive({ contact: "", message: "" }),
  done = ref(false);
const { run, busy, error } = useTask();
function send() {
  run(async () => {
    await mutate("/api/public/inquiries", form);
    done.value = true;
  });
}
const questions = computed(() => [
  [
    t("តើខ្ញុំត្រូវចេះកូដទេ?", "Do I need to know how to code?"),
    t(
      "មិនចាំបាច់ទេ។ យើងរៀបចំគេហទំព័រជូន ហើយអ្នកអាចកែព័ត៌មានតាមទូរស័ព្ទ។",
      "We set up the site. You can edit menus, products and business information from your phone on editable plans.",
    ),
  ],
  [
    t("តើត្រូវបង់ប្រាក់ពេលណា?", "When do I pay?"),
    t(
      "ក្រោយផ្ញើសំណើ យើងនឹងបញ្ជាក់តម្លៃ និងការទូទាត់ជាមួយអ្នក។",
      "After your request, we confirm your setup fee and payment instructions. We verify your payment before preparing a draft.",
    ),
  ],
  [
    t("តើអាចមើលមុនបើកដំណើរការបានទេ?", "Can I review my website first?"),
    t(
      "បាន។ យើងផ្ដល់តំណឯកជនឱ្យអ្នកពិនិត្យមុនបើកដំណើរការ។",
      "Yes. Save your private review link and approve the draft when you are ready. Staff then publish your site.",
    ),
  ],
  [
    t("តើរួមបញ្ចូលឈ្មោះដែនទេ?", "Is a custom domain included?"),
    t(
      "តម្លៃនេះមិនរួមបញ្ចូលឈ្មោះដែនផ្ទាល់ខ្លួនទេ។",
      "Custom domains are separate. The pilot currently uses a shared website address.",
    ),
  ],
]);
</script>
<template>
  <section class="wrap section" id="pricing">
    <h2>{{ t("តម្លៃ និងសេវាកម្ម", "Pricing & hosting") }}</h2>
    <NuxtLink
      v-for="o in offers"
      :key="o.design"
      class="package"
      :to="'/templates/' + o.design"
      ><span
        ><b>{{ title(o.design) }}</b
        ><small>{{ features(o.design) }}</small></span
      ><span
        ><b>${{ o.setup }}</b
        ><small>{{ t("ថ្លៃរៀបចំ", "Setup") }}</small></span
      >
      <span>{{
        o.monthly
          ? "$" + o.monthly + t(" ក្នុងមួយខែចាប់ពីខែទីពីរ", " / month from month two")
          : t("រួមបញ្ចូល ១ ឆ្នាំ", "One year included")
      }}</span><UIcon name="i-lucide-arrow-up-right"
    /></NuxtLink>
  </section>
  <section class="support">
    <div class="wrap section help-grid" id="contact">
      <div>
        <h2>{{ t("សំណួរញឹកញាប់", "Common questions") }}</h2>
        <details v-for="[q, a] in questions" :key="q">
          <summary>{{ q }}</summary>
          <p>{{ a }}</p>
        </details>
      </div>
      <form class="panel" @submit.prevent="send">
        <h3>{{ t("ត្រូវការជំនួយជ្រើសរើស?", "Need help choosing?") }}</h3>
        <p v-if="done" role="status">
          {{
            t(
              "យើងបានទទួលសាររបស់អ្នកហើយ។",
              "Message received. We’ll reply using the contact you provided.",
            )
          }}
        </p>
        <template v-else>
          <label
            >{{ t("លេខទូរស័ព្ទ ឬ Telegram", "Phone or Telegram")
            }}<input v-model.trim="form.contact" required maxlength="120"
          /></label>
          <label
            >{{ t("សាររបស់អ្នក", "Tell us about your business")
            }}<textarea
              v-model.trim="form.message"
              required
              maxlength="1000"
              rows="3"
            />
          </label>
          <p v-if="error" class="error">{{ error }}</p>
          <button class="btn" :disabled="busy">
            {{ t("ផ្ញើសារ", "Send message")
            }}<UIcon name="i-lucide-send" /></button
        ></template>
      </form>
    </div>
  </section>
  <footer class="wrap line py-6">
    <b>PhsarWeb · Cambodia</b
    ><a href="#templates">{{ t("មើលគំរូ", "Browse templates") }} ↑</a>
  </footer>
</template>
