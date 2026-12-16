<script setup lang="ts">
import { editor } from "~/designs";
const { t, title, features } = useMarket();
const route = useRoute();
const { data } = await useCatalog();
const o = data.value?.find((x) => x.design === route.params.design);
if (!o) throw createError({ statusCode: 404 });
const form = reactive({
  name: String(route.query.name || "").slice(0, 90),
  setup: o.setup,
  monthly: o.monthly,
  slug: "",
  contact: "",
  password: "",
  design: o.design,
});
const receipt = ref<{ id: string; khqr: string }>();
const { busy, error, run } = useTask();
function submit() {
  run(async () => {
    receipt.value = await mutate("/api/public/purchases", form);
    form.password = "";
  });
}
</script>
<template>
  <main v-if="o" class="narrow">
    <h2>{{ title(o.design) }} · ${{ o.setup }}</h2>
    <p>{{ features(o.design) }}</p>
    <p>
      {{
        o.monthly
          ? "$" +
            o.monthly +
            t(" ក្នុងមួយខែចាប់ពីខែទីពីរ", " per month starting in month two")
          : t("រួមបញ្ចូលការបង្ហោះ ១ ឆ្នាំ", "One year of hosting included")
      }}
    </p>
    <div v-if="receipt" class="panel">
      <h3>{{ t("បានទទួលសំណើ", "Request received") }}</h3>
      <code class="break-all">{{ form.slug }}</code>
      <template v-if="receipt.khqr"
        ><img :src="receipt.khqr" class="max-w-60" alt="KHQR" />
        <p>
          KHQR · ${{ o.setup }} ·
          {{ t("សូមប្រើលេខសំណើខាងលើ", "Include your request reference above.") }}
        </p></template
      >
      <p v-else>
        {{
          t(
            "យើងនឹងទាក់ទងអ្នកដើម្បីរៀបចំការទូទាត់។",
            "We’ll contact you to arrange payment. No payment taken.",
          )
        }}
      </p>
      <p>
        {{
          t(
            "រក្សាទុកតំណឯកជននេះសម្រាប់ពិនិត្យគេហទំព័រ។",
            "Save this private review link. Anyone with it can approve your draft.",
          )
        }}
      </p>
      <NuxtLink :to="'/preview/' + receipt.id" class="btn">{{
        t("មើលសំណើ", "Track and review")
      }}</NuxtLink>
    </div>
    <form v-else class="panel" @submit.prevent="submit">
      <label
        >{{ t("ឈ្មោះអាជីវកម្ម ឬគូស្វាមីភរិយា", "Business or couple name")
        }}<input v-model.trim="form.name" name="name" maxlength="90" required
      /></label>
      <label
        >{{ t("អាសយដ្ឋានគេហទំព័រ និងឈ្មោះចូលគណនី", "Site address and username")
        }}<input
          v-model="form.slug"
          name="slug"
          placeholder="my-cafe"
          pattern="[a-z][a-z0-9\-]{2,47}"
          required
        />
        <p>/sites/{{ form.slug || "my-cafe" }}</p></label
      >
      <label
        >{{ t("លេខទូរស័ព្ទ ឬ Telegram", "Phone or Telegram")
        }}<input
          v-model.trim="form.contact"
          name="contact"
          maxlength="120"
          required
      /></label>
      <label v-if="editor(o.design) !== 'managed'"
        >{{
          t("ពាក្យសម្ងាត់គណនី (យ៉ាងតិច ១០ តួ)", "Dashboard password (10+ characters)")
        }}<input
          v-model="form.password"
          name="password"
          type="password"
          autocomplete="new-password"
          minlength="10"
          maxlength="64"
          required
      /></label>
      <p class="error">{{ error }}</p>
      <button class="btn" :disabled="busy">
        {{ t("ផ្ញើសំណើ", "Request website") }} · ${{ o.setup }}
      </button>
    </form>
  </main>
</template>
