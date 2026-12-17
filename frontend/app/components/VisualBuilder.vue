<script setup lang="ts">
import type { InspectorTab, Selection } from "~/utils/canvas";
import type { Appearance, Site, BlockKind, PageBlock } from "~/types";
import { editor, premium } from "~/designs";
import { library } from "~/composables/usePageBlocks";
const props = defineProps<{
  site: Site;
  busy: boolean;
  uploading: number;
  error: string;
  live: boolean;
}>();
const emit = defineEmits<{ close: []; save: []; loading: [delta: number] }>();
const { t } = useMarket();
const { blocks, label, screens } = usePageBlocks();
const dialog = ref<HTMLDialogElement>();
const canvas = ref<{ clear: () => void; reveal: (id: string) => void }>();
const properties = ref<HTMLElement>();
const form = ref<HTMLFormElement>();
const preview = ref(false);
const outlineHidden = ref(false);
const inspectorHidden = ref(false);
const zoom = ref(0);
const desktop = ref(window.innerWidth >= 940);
const media = window.matchMedia("(min-width: 940px)");
function resize() {
  desktop.value = media.matches;
}
onMounted(() => media.addEventListener("change", resize));
onBeforeUnmount(() => media.removeEventListener("change", resize));
const width = ref(window.innerWidth >= 940 ? 1280 : 390);
const tab = ref<InspectorTab | "theme">("content");
const tabs = computed(
  () =>
    [
      { key: "content", label: t("មាតិកា", "Content") },
      { key: "style", label: t("រចនាប័ទ្ម", "Style") },
      { key: "layout", label: t("ប្លង់", "Layout") },
      { key: "theme", label: t("រូបរាង", "Theme") },
    ] as const,
);
function focusElement(info: Selection, mode: InspectorTab, open: boolean) {
  if (open) inspectorHidden.value = false;
  selected.value = info.id;
  tab.value = mode;
  adding.value = false;
  drawer.value = open ? "edit" : "";
  nextTick(() => {
    const panel = properties.value;
    if (!panel) return;
    panel.querySelector("[data-current]")?.removeAttribute("data-current");
    const row =
      info.entry === undefined || mode !== "content"
        ? undefined
        : panel.querySelectorAll(
            '[data-fields="' +
              current.value.kind +
              '"] .block-card,.gallery-row',
          )[info.entry];
    if (row) {
      row.setAttribute("data-current", "");
      row.scrollIntoView({ block: "nearest" });
    } else panel.scrollTop = 0;
  });
}
function design(appearance: Appearance | null) {
  if (locked.value || managed.value) return;
  props.site.content.layout = list.value.map((b) =>
    b === current.value ? { ...b, appearance } : b,
  );
}
const drawer = ref<"outline" | "edit" | "">("");
const adding = ref(false);
const managed = computed(() => editor(props.site.design) === "managed");
const list = computed(() => blocks(props.site));
const selected = ref(list.value[0]!.id);
const current = computed(
  () => list.value.find((b) => b.id === selected.value) ?? list.value[0]!,
);
const index = computed(() => list.value.indexOf(current.value));
const optional = computed(() => library.includes(current.value.kind));
const locked = computed(() => props.busy || props.uploading > 0);
const warning = ref("");
const notice = ref("");
onMounted(() => dialog.value?.showModal());
onBeforeUnmount(() => dialog.value?.close());
function select(id: string, reveal = true) {
  if (locked.value) return;
  canvas.value?.clear();
  tab.value = "content";
  properties.value
    ?.querySelector("[data-current]")
    ?.removeAttribute("data-current");
  selected.value = id;
  inspectorHidden.value = false;
  drawer.value = "edit";
  adding.value = false;
  if (reveal) canvas.value?.reveal(id);
  if (properties.value) properties.value.scrollTop = 0;
}
function move(from: number, to: number) {
  if (locked.value || from === to || to < 0 || to >= list.value.length) return;
  const next = [...list.value];
  const block = next.splice(from, 1)[0]!;
  next.splice(to, 0, block);
  props.site.content.layout = next;
  selected.value = block.id;
  notice.value = label(block.kind) + " · " + (to + 1) + " / " + next.length;
  canvas.value?.reveal(block.id);
}
function add(kind: BlockKind, source?: PageBlock) {
  if (
    locked.value ||
    list.value.length >= 24 ||
    managed.value ||
    !library.includes(kind)
  )
    return;
  const block: PageBlock = {
    kind,
    title: kind === "FOOTER" ? props.site.content.name : label(kind),
    text: "",
    ...source,
    id: builderId(),
    photos:
      source?.photos?.slice() ??
      (kind === "GALLERY" ? [props.site.content.cover] : []),
  };
  const next = [...list.value];
  next.splice(source ? index.value + 1 : next.length, 0, block);
  props.site.content.layout = next;
  select(block.id);
}
function patch(change: Partial<PageBlock>) {
  if (!optional.value) return;
  props.site.content.layout = list.value.map((b) =>
    b === current.value ? { ...b, ...change } : b,
  );
}
function remove() {
  if (!optional.value || locked.value) return;
  const next = list.value.filter((b) => b !== current.value);
  props.site.content.layout = next;
  select(next[0]!.id);
}
function showLibrary() {
  outlineHidden.value = false;
  drawer.value = "outline";
  adding.value = true;
  nextTick(() =>
    dialog.value
      ?.querySelector(".page-outline")
      ?.scrollTo({ top: 0, behavior: "instant" }),
  );
}
function save() {
  if (locked.value) return;
  warning.value = "";
  preview.value = false;
  const invalid = form.value?.querySelector<HTMLElement>(
    ":invalid:not(fieldset)",
  );
  if (invalid) {
    const kind = invalid.closest<HTMLElement>("[data-fields]")?.dataset.fields;
    select(list.value.find((b) => b.kind === kind)?.id ?? current.value.id);
    warning.value = t("សូមពិនិត្យព័ត៌មាន", "Check the required fields");
    nextTick(() => invalid.focus());
    return;
  }
  const incomplete = list.value.find(
    (b) =>
      library.includes(b.kind) &&
      (!b.title?.trim() || b.photos?.some((url) => !url)),
  );
  if (incomplete) {
    select(incomplete.id);
    warning.value = t("សូមបំពេញព័ត៌មាន", "Complete this section");
    return;
  }
  emit("save");
}
</script>
<template>
  <Teleport to="body"
    ><dialog
      ref="dialog"
      class="studio"
      :aria-label="t('គេហទំព័ររបស់ខ្ញុំ', 'My website')"
      @cancel.prevent="drawer ? (drawer = '') : !locked && emit('close')"
    >
      <header class="tools">
        <button :disabled="locked" @click="emit('close')">
          ← {{ t("ផ្ទាំងគ្រប់គ្រង", "Dashboard") }}
        </button>
        <b class="site-name">{{ site.content.name }}</b>
        <div class="history"><slot name="history" /></div>
        <div class="devices">
          <button
            v-for="screen in screens"
            :key="screen.key"
            :aria-pressed="width === screen.width"
            @click="width = screen.width"
          >
            {{ screen.label }}
          </button>
        </div>
        <button
          @click="
            preview = !preview;
            drawer = '';
          "
        >
          {{ preview ? t("បិទ", "Close preview") : t("មើលជាមុន", "Preview") }}
        </button>
        <button class="primary" :disabled="locked" @click="save">
          {{
            live
              ? t("រក្សាទុក និងបង្ហាញ", "Save live changes")
              : t("រក្សាទុកគំរូ", "Save draft")
          }}
        </button>
      </header>
      <div class="feedback">
        <div v-if="desktop && !preview" class="view-controls">
          <button
            :aria-expanded="!outlineHidden"
            aria-controls="studio-outline"
            @click="outlineHidden = !outlineHidden"
          >
            <UIcon name="i-lucide-panel-left" />{{ t("ផ្នែក", "Sections") }}
          </button>
          <select
            v-model.number="zoom"
            :aria-label="t('កម្រិតពង្រីក', 'Canvas zoom')"
          >
            <option :value="0">{{ t("សមនឹងអេក្រង់", "Fit") }}</option>
            <option v-for="n in [50, 75, 100, 125]" :key="n" :value="n">
              {{ n }}%
            </option>
          </select>
        </div>
        <div class="save-state">
          <slot name="status" /><span
            role="alert"
            v-if="error || warning"
            class="error"
            >{{ error || warning }}</span
          ><span role="status" class="sr-only">{{ notice }}</span>
        </div>
        <button
          v-if="desktop && !preview"
          :aria-expanded="!inspectorHidden"
          aria-controls="studio-inspector"
          @click="inspectorHidden = !inspectorHidden"
        >
          <UIcon name="i-lucide-panel-right" />{{ t("ការកំណត់", "Inspector") }}
        </button>
      </div>
      <div
        class="desk-grid"
        :class="{
          preview,
          'hide-outline': desktop && outlineHidden,
          'hide-inspector': desktop && inspectorHidden,
        }"
      >
        <aside
          id="studio-outline"
          v-show="!preview && (!desktop || !outlineHidden)"
          data-outline
          class="page-outline"
          :class="{ opened: drawer === 'outline' }"
        >
          <div class="line">
            <b>{{ t("ផ្នែកទំព័រ", "Page sections") }}</b><button
              class="studio-mobile"
              @click="drawer = ''"
            >
              {{ t("រួចរាល់", "Done") }}
            </button>
          </div>
          <button
            v-if="!managed"
            class="primary w-full"
            :aria-expanded="adding"
            @click="adding = !adding"
          >
            + {{ t("បន្ថែមផ្នែក", "Add section") }}
          </button>
          <SectionLibrary
            v-if="adding && !managed"
            :disabled="locked || list.length >= 24"
            :cover="site.content.cover"
            @add="add"
          />
          <div data-blocks>
            <div
              v-for="(b, i) in list"
              :key="b.id"
              :data-block="b.id"
              :data-kind="b.kind"
              class="row"
              :class="{ active: current.id === b.id }"
            >
              <PageGrip
                v-if="!managed"
                :label="label(b.kind)"
                :disabled="locked"
                @keydown.up.prevent="move(i, i - 1)"
                @keydown.down.prevent="move(i, i + 1)"
                @move="move(i, $event)"
              />
              <button
                class="name"
                :aria-pressed="current.id === b.id"
                @click="select(b.id)"
              >
                {{
                  b.kind === "FOOTER"
                    ? label(b.kind)
                    : b.title || label(b.kind)
                }}<small v-if="b.hidden"> · {{ t("លាក់", "Hidden") }}</small>
              </button>
              <button
                v-if="!managed"
                :aria-label="t('ឡើងលើ', 'Move up') + ' ' + label(b.kind)"
                :disabled="locked || !i"
                @click="move(i, i - 1)"
              >
                ↑
              </button>
              <button
                v-if="!managed"
                :aria-label="t('ចុះក្រោម', 'Move down') + ' ' + label(b.kind)"
                :disabled="locked || i === list.length - 1"
                @click="move(i, i + 1)"
              >
                ↓
              </button>
            </div>
          </div>
          <slot name="discard" />
        </aside>
        <BuilderPreview
          ref="canvas"
          :zoom="desktop && !preview ? zoom : 0"
          :site="site"
          :selected="current.id"
          :editing="!preview && !managed"
          :width="width"
          :locked="locked"
          @focus="focusElement"
          @select="select($event, false)"
          @move="move"
          @add="showLibrary"
        />
        <aside
          id="studio-inspector"
          v-show="!preview && (!desktop || !inspectorHidden)"
          ref="properties"
          class="properties"
          :class="{ opened: drawer === 'edit' }"
        >
          <div class="inspector-head">
            <div class="line">
              <h3>
                {{
                  tab === "theme"
                    ? t("រូបរាងគេហទំព័រ", "Site theme")
                    : label(current.kind)
                }}
              </h3>
              <button class="studio-mobile" @click="drawer = ''">
                {{ t("រួចរាល់", "Done") }}
              </button>
            </div>
            <div v-if="!managed" class="inspector-tabs">
              <button
                v-for="item in tabs"
                :key="item.key"
                :aria-pressed="tab === item.key"
                @click="tab = item.key"
              >
                {{ item.label }}
              </button>
            </div>
          </div>
          <fieldset v-if="tab === 'theme' && !managed" :disabled="locked">
            <ThemeChooser
              :premium="premium(site.design)"
              v-model="site.content.theme"
            />
          </fieldset>
          <fieldset
            v-else-if="(tab === 'style' || tab === 'layout') && !managed"
            :disabled="locked"
          >
            <SectionInspector
              :classic="!premium(site.design)"
              :tab="tab"
              :block="current"
              :width="width"
              @change="design"
              @preview="width = $event"
            >
              <div class="actions">
                <button :disabled="!index" @click="move(index, index - 1)">
                  ↑ {{ t("ឡើង", "Move up") }}
                </button>
                <button
                  :disabled="index === list.length - 1"
                  @click="move(index, index + 1)"
                >
                  ↓ {{ t("ចុះ", "Move down") }}
                </button>
              </div>
            </SectionInspector>
          </fieldset>
          <form
            v-show="tab === 'content'"
            ref="form"
            @submit.prevent
            @input="warning = ''"
          >
            <fieldset :disabled="busy">
              <div v-show="current.kind === 'HERO'" data-fields="HERO">
                <slot name="hero" />
                <label
                  v-if="
                    current.kind === 'HERO' &&
                    !managed &&
                    !premium(site.design) &&
                    site.content.telegram
                  "
                >
                  {{ t("អត្ថបទប៊ូតុង Telegram", "Telegram button label") }}
                  <input
                    maxlength="40"
                    placeholder="Telegram"
                    :value="current.appearance?.buttonLabel ?? ''"
                    @input="
                      design({
                        ...current.appearance,
                        buttonLabel:
                          ($event.target as HTMLInputElement).value || null,
                      })
                    "
                    @change="
                      design({
                        ...current.appearance,
                        buttonLabel:
                          ($event.target as HTMLInputElement).value.trim() ||
                          null,
                      })
                    "
                  />
                </label>
              </div>
              <div v-show="current.kind === 'MENU'" data-fields="MENU">
                <slot name="menu" />
              </div>
              <div v-show="current.kind === 'STORIES'" data-fields="STORIES">
                <slot name="stories" />
              </div>
              <template v-if="optional">
                <div class="actions">
                  <button
                    type="button"
                    @click="patch({ hidden: !current.hidden })"
                  >
                    {{ current.hidden ? t("បង្ហាញ", "Show") : t("លាក់", "Hide") }}
                  </button>
                  <button
                    type="button"
                    :disabled="locked || list.length >= 24"
                    @click="add(current.kind, current)"
                  >
                    {{ t("ចម្លង", "Duplicate") }}
                  </button>
                  <button
                    type="button"
                    class="error"
                    :disabled="locked"
                    @click="remove"
                  >
                    {{ t("ដកចេញ", "Remove") }}
                  </button>
                </div>
                <label
                  >{{ t("ចំណងជើង", "Heading")
                  }}<input
                    required
                    maxlength="90"
                    :value="current.title"
                    @input="
                      patch({
                        title: ($event.target as HTMLInputElement).value,
                      })
                    "
                /></label>
                <button
                  v-if="
                    current.kind === 'FOOTER' &&
                    current.title !== site.content.name &&
                    site.content.name.trim()
                  "
                  type="button"
                  class="btn secondary small"
                  @click="patch({ title: site.content.name })"
                >
                  {{ t("ប្រើឈ្មោះគេហទំព័រ", "Use website name") }}
                </button>
                <label
                  >{{ t("អត្ថបទ", "Section text")
                  }}<textarea
                    rows="5"
                    maxlength="800"
                    :value="current.text ?? ''"
                    @input="
                      patch({
                        text: ($event.target as HTMLTextAreaElement).value,
                      })
                    "
                  />
                </label>
                <template v-if="current.kind === 'GALLERY'">
                  <div
                    class="gallery-row"
                    v-for="(url, i) in current.photos"
                    :key="current.id + i"
                  >
                    <PhotoField
                      :model-value="url"
                      :slug="site.slug"
                      :label="t('រូបភាព', 'Photo') + ' ' + (i + 1)"
                      @update:model-value="
                        (v) =>
                          patch({
                            photos: current.photos?.map((p, n) =>
                              n === i ? v || '' : p,
                            ),
                          })
                      "
                      @loading="emit('loading', $event)"
                    />
                    <button
                      type="button"
                      :disabled="locked"
                      @click="
                        patch({
                          photos: current.photos?.filter((_, n) => i !== n),
                        })
                      "
                    >
                      {{ t("លុបរូបភាព", "Remove photo") }}
                    </button>
                  </div>
                  <button
                    type="button"
                    :disabled="locked || (current.photos?.length ?? 0) >= 8"
                    @click="
                      patch({
                        photos: [...(current.photos ?? []), site.content.cover],
                      })
                    "
                  >
                    + {{ t("បន្ថែមរូបភាព", "Add photo") }}
                  </button>
                </template>
                <template
                  v-if="['CONTACT', 'MAP', 'FOOTER'].includes(current.kind)"
                >
                  <p>
                    {{
                      t("ព័ត៌មាននេះប្រើទូទាំងគេហទំព័រ", "Shared across this website")
                    }}
                  </p>
                  <label
                    >{{ t("ទីតាំង", "Address")
                    }}<input v-model="site.content.location" maxlength="100"
                  /></label>
                  <label v-if="current.kind !== 'MAP'"
                    >Telegram<input
                      v-model="site.content.telegram"
                      pattern="[A-Za-z0-9_]{0,32}"
                  /></label>
                  <label v-if="current.kind !== 'MAP'"
                    >{{ t("ម៉ោង", "Hours")
                    }}<input v-model="site.content.hours" maxlength="80"
                  /></label>
                </template>
              </template>
            </fieldset>
          </form>
        </aside>
      </div>
      <nav v-if="!preview" class="studio-mobile">
        <button @click="drawer = 'outline'">{{ t("ផ្នែក", "Sections") }}</button>
        <button v-if="!managed" @click="showLibrary">
          + {{ t("បន្ថែមផ្នែក", "Add section") }}
        </button>
        <button @click="drawer = 'edit'">
          {{ t("កែសម្រួល", "Edit") }} · {{ label(current.kind) }}
        </button>
      </nav>
    </dialog></Teleport
  >
</template>
<style scoped>
.studio[open] {
  position: fixed;
  inset: 0;
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100dvh;
  max-width: none;
  max-height: none;
  background: white;
  color: var(--ink);
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  grid-template-rows: auto auto minmax(0, 1fr) auto;
  overflow: hidden;
  font-size: 14px;
}
:global(body:has(.studio[open])) {
  overflow: hidden;
}
.tools,
.history,
.devices,
.actions,
.feedback {
  display: flex;
  align-items: center;
  gap: 5px;
  flex-wrap: wrap;
}
.tools {
  padding: 10px 16px;
  border-bottom: 1px solid var(--line);
  gap: 10px;
}
.site-name {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 17px;
  max-width: 32vw;
  margin-right: auto;
}
.studio button,
.history :deep(button) {
  border-radius: 9px;
  font-weight: 650;
  min-height: 40px;
  padding: 6px 10px;
}
.studio button:hover,
.history :deep(button:hover),
.active,
.devices button[aria-pressed="true"] {
  color: #5034cc;
  background: #ece9ff;
}
.studio .primary {
  color: white;
  background: #5940dc;
}
.studio .primary:hover {
  background: #432bb7;
  color: white;
}
.inspector-head {
  position: sticky;
  top: -16px;
  margin: -16px -16px 16px;
  padding: 16px 16px 12px;
  background: white;
  border-bottom: 1px solid var(--line);
  z-index: 3;
}
.inspector-head h3 {
  font-weight: 750;
}
@media (max-width: 939px) {
  .inspector-head {
    top: 0;
    margin-top: 0;
    padding-top: 0;
  }
  .inspector-head .line {
    position: static;
    margin-bottom: 8px;
    border: 0;
  }
}
.inspector-tabs {
  display: flex;
  gap: 3px;
  padding: 4px;
  background: #f3f3f9;
  border-radius: 12px;
}
.inspector-tabs button {
  flex: 1;
  padding-inline: 2px;
  font-size: 14px;
  min-width: 0;
  overflow-wrap: anywhere;
}
.inspector-tabs button[aria-pressed="true"] {
  color: #5034cc;
  background: white;
  box-shadow: 0 1px 4px #1d15551a;
}
.properties :deep([data-current]) {
  outline: 2px solid #7258dc;
  outline-offset: 2px;
  scroll-margin: 8px 0;
}
.page-outline {
  border-right: 1px solid var(--line);
}
.properties {
  scroll-padding-top: 124px;
  border-left: 1px solid var(--line);
}
.feedback {
  background: #f7f7fc;
  padding-block: 4px;
  font-size: 13px;
  padding-inline: 15px;
  color: #51468a;
  justify-content: center;
}
.devices {
  border: 1px solid var(--line);
  padding: 2px;
  border-radius: 12px;
}
.desk-grid {
  display: grid;
  grid-template-columns: clamp(235px, 19vw, 300px) minmax(0, 1fr) clamp(
      330px,
      25vw,
      420px
    );
  min-height: 0;
  background: #eeeef5;
}
@media (min-width: 940px) {
  .desk-grid.hide-outline {
    grid-template-columns: minmax(0, 1fr) clamp(330px, 25vw, 420px);
  }
  .desk-grid.hide-inspector {
    grid-template-columns: clamp(235px, 19vw, 300px) minmax(0, 1fr);
  }
  .feedback {
    display: grid;
    grid-template-columns: 1fr auto 1fr;
    border-bottom: 1px solid var(--line);
  }
  .feedback > button {
    justify-self: end;
  }
  .save-state {
    grid-column: 2;
    max-width: 44vw;
    text-align: center;
  }
  .view-controls,
  .feedback button {
    display: flex;
    align-items: center;
    gap: 8px;
  }
  .feedback button {
    min-height: 32px;
    padding: 4px 8px;
  }
  .feedback button[aria-expanded="true"] {
    color: var(--accent);
    background: #ece9ff;
  }
  .feedback select {
    width: auto;
    margin: 0;
    padding-block: 3px;
    min-height: 32px;
    font-weight: 650;
  }
  .page-outline .primary {
    background: #f2efff;
    color: #5034cc;
    border: 1px solid #ded7ff;
  }
  .row.active {
    box-shadow: inset 3px 0 var(--accent);
  }
}
.desk-grid.preview,
.desk-grid.hide-outline.hide-inspector {
  grid-template-columns: minmax(0, 1fr);
}
.studio aside {
  background: #fff;
  overflow: auto;
  overscroll-behavior: contain;
  padding: 16px;
  min-width: 0;
}
.line {
  margin-bottom: 16px;
  font-size: 17px;
}
.page-outline [data-blocks] {
  margin: 14px 0;
}
.row {
  display: flex;
  align-items: center;
  border-radius: 10px;
  margin: 4px 0;
}
.row .name {
  flex: 1;
  text-align: left;
  overflow-wrap: anywhere;
  min-width: 0;
  padding-inline: 4px;
}
.row button {
  padding-inline: 7px;
}
.drop-here {
  outline: 2px dashed #148580;
}
.actions button {
  background: #f6f6fb;
  text-align: left;
}
.properties fieldset,
.properties [data-fields] {
  display: grid;
  gap: 16px;
  grid-template-columns: minmax(0, 1fr);
  min-width: 0;
}
.properties :deep(.photo-field) {
  grid-template-columns: 54px minmax(0, 1fr);
  padding: 8px;
  gap: 8px;
}
.properties :deep(.photo-field img) {
  width: 54px;
  height: 54px;
}
.properties :deep(.block-card) {
  grid-template-columns: minmax(0, 1fr);
}
.studio fieldset,
.studio form {
  min-width: 0;
}
.properties :deep(.photo-field input[type="file"]) {
  max-width: 100%;
}
.properties :deep(input[type="color"]) {
  height: 46px;
  padding: 4px;
}
.studio-mobile {
  display: none;
}
@media (max-width: 939px) {
  .studio-mobile {
    display: flex;
    align-items: center;
    justify-content: space-around;
  }
  nav.studio-mobile {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    width: 100%;
    min-width: 0;
    border-top: 1px solid var(--line);
    padding: 5px 0 max(5px, env(safe-area-inset-bottom));
    color: #5034cc;
  }
  .site-name {
    display: none;
  }
  nav.studio-mobile button,
  .tools button {
    white-space: normal;
    min-width: 0;
    overflow-wrap: anywhere;
  }
  .tools {
    padding: 4px;
    gap: 2px;
    justify-content: space-between;
  }
  .tools,
  .studio nav,
  .history :deep(button) {
    font-size: 12px;
  }
  .tools button,
  .history :deep(button),
  nav button {
    padding: 5px;
  }
  .history {
    order: 5;
  }
  .devices {
    order: 6;
  }
  .desk-grid {
    grid-template-columns: minmax(0, 1fr);
  }
  .studio aside {
    display: none;
    position: absolute;
    inset: auto 0 0;
    z-index: 8;
    max-height: 62dvh;
    border-radius: 20px 20px 0 0;
    box-shadow: 0 -8px 48px #19134030;
    padding: 0 16px max(22px, env(safe-area-inset-bottom));
  }
  .studio aside.opened {
    display: block;
  }
  .line {
    position: sticky;
    top: 0;
    background: white;
    z-index: 2;
    padding: 10px 0;
    border-bottom: 1px solid var(--line);
  }
  .line .studio-mobile {
    color: #5034cc;
  }
  .row button {
    min-width: 40px;
    min-height: 44px;
  }
}
@media (max-width: 600px) {
  .tools {
    display: grid;
    grid-template-columns: repeat(6, minmax(0, 1fr));
    gap: 4px;
    padding: 4px 8px;
  }
  .tools > button {
    grid-column: span 2;
  }
  .history {
    grid-column: span 2;
    justify-content: space-evenly;
    gap: 0;
  }
  .devices {
    grid-column: span 4;
    justify-content: space-evenly;
    gap: 0;
    background: #f6f5fb;
  }
  .history :deep(button),
  .devices button {
    padding-inline: 2px;
    flex: 1;
    min-width: 0;
    overflow-wrap: anywhere;
  }
  .feedback {
    font-size: 12px;
    text-align: center;
  }
}
</style>
