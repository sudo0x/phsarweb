<script setup lang="ts">
import { editor, type Design } from "~/designs";
import type { Section } from "~/types";
const props = defineProps<{ slug: string; cover: string; design: Design }>();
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
function move(i: number, direction: number) {
  const [item] = sections.value.splice(i, 1);
  if (item) sections.value.splice(i + direction, 0, item);
}
</script>
<template>
  <div class="grid gap-4">
    <h3>{{ label }}</h3>
    <div
      v-for="(entry, i) in sections"
      :key="i"
      class="grid gap-3 bg-gray-50 p-4 rounded-xl"
    >
      <div class="line">
        <b>{{ label }} · {{ i + 1 }}</b>
        <div class="flex gap-3">
          <button
            type="button"
            :disabled="i === 0"
            aria-label="Move up"
            @click="move(i, -1)"
          >
            ↑
          </button>
          <button
            type="button"
            :disabled="i === sections.length - 1"
            aria-label="Move down"
            @click="move(i, 1)"
          >
            ↓
          </button>
          <button type="button" class="error" @click="sections.splice(i, 1)">
            {{ t("ដកចេញ", "Remove") }}
          </button>
        </div>
      </div>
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
    </div>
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
