<script setup lang="ts">
const props = defineProps<{
  slug: string;
  label: string;
  optional?: boolean;
}>();
const url = defineModel<string | null>();
const { t } = useMarket();
const { run, busy, error } = useTask();
const emit = defineEmits<{ loading: [delta: number] }>();
function select(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  input.value = "";
  if (!file) return;
  run(async () => {
    emit("loading", 1);
    try {
      const bitmap = await createImageBitmap(file);
      const scale = Math.min(1, 1600 / Math.max(bitmap.width, bitmap.height));
      const canvas = document.createElement("canvas");
      canvas.width = Math.max(1, Math.round(bitmap.width * scale));
      canvas.height = Math.max(1, Math.round(bitmap.height * scale));
      canvas
        .getContext("2d")!
        .drawImage(bitmap, 0, 0, canvas.width, canvas.height);
      bitmap.close();
      const body = new FormData();
      const blob = await new Promise<Blob>((resolve, reject) =>
        canvas.toBlob(
          (b) => (b ? resolve(b) : reject()),
          props.optional ? "image/png" : "image/jpeg",
          0.86,
        ),
      );
      body.append("file", blob, "photo");
      const uploaded = await mutate<{ url: string }>(
        "/api/manage/" + props.slug + "/images",
        body,
      );
      url.value = uploaded.url;
    } finally {
      emit("loading", -1);
    }
  });
}
</script>
<template>
  <div class="photo-field">
    <img v-if="url" :src="url" :alt="label" /><UIcon
      v-else
      name="i-lucide-image"
    />
    <div>
      <b>{{ label }}</b>
      <div class="flex gap-2 flex-wrap items-center mt-1">
        <label class="btn small secondary relative cursor-pointer"
          ><UIcon name="i-lucide-upload" />{{
            busy ? t("កំពុងផ្ទុក", "Uploading…") : t("បញ្ចូលរូបភាព", "Upload photo")
          }}<input
            :aria-label="label"
            :disabled="busy"
            type="file"
            accept="image/jpeg,image/png,image/webp"
            class="absolute inset-0 opacity-0 cursor-pointer"
            @change="select"
        /></label>
        <button v-if="optional && url" type="button" @click="url = null">
          {{ t("ដកចេញ", "Remove") }}
        </button>
      </div>
      <p v-if="error" class="error">
        {{
          t(
            "សូមជ្រើសរើសរូបភាពតូចជាងនេះ",
            "Upload failed. Check the image and available storage.",
          )
        }}
      </p>
    </div>
    <details v-if="!optional" class="col-span-2">
      <summary class="cursor-pointer text-sm">URL</summary>
      <input v-model.trim="url" :aria-label="label + ' URL'" required />
    </details>
  </div>
</template>
