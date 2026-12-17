<script setup lang="ts">
import { editor, type Design } from "~/designs";
import type { Section } from "~/types";
const props = defineProps<{
  locked: boolean;
  slug: string;
  cover: string;
  design: Design;
}>();
const sections = defineModel<Section[]>({ required: true });
const emit = defineEmits<{ loading: [delta: number] }>();
const { t } = useMarket();
const event = computed(() => editor(props.design) === "schedule");
const label = computed(() =>
  event.value
    ? t("កម្មវិធី", "Schedule")
    : editor(props.design) === "services"
      ? t("សេវាកម្ម", "Services")
      : t("គម្រោង", "Projects"),
);
</script>
<template>
  <div class="grid gap-4">
    <h3>{{ label }}</h3>
    <BuilderList
      :items="sections"
      :limit="32"
      :locked="locked"
      :copy="(item) => ({ ...item })"
      v-slot="{ entry }"
    >
      <label
        >{{ event ? t("ម៉ោង និងកម្មវិធី", "Time and event") : t("ចំណងជើង", "Title")
        }}<input v-model.trim="entry.title" maxlength="90" required
      /></label>
      <label
        >{{ t("ព័ត៌មានលម្អិត", "Details")
        }}<textarea v-model.trim="entry.text" maxlength="300" />
      </label>
      <PhotoField
        v-model="entry.image"
        :slug="slug"
        :label="t('រូបភាព', 'Section photo')"
        @loading="emit('loading', $event)"
      />
    </BuilderList>
    <button
      v-if="sections.length < 32"
      type="button"
      class="btn secondary"
      @click="sections.push({ title: '', text: '', image: cover })"
    >
      + {{ t("បន្ថែម", "Add section") }}
    </button>
  </div>
</template>
