import type { Content, RecordView } from "~/types";

export function useBuilder(record: RecordView) {
  const session = useSessionStore();
  const key = "phsar:builder:" + session.username + ":" + record.id;
  const original = JSON.stringify(record.site.content);
  const c = ref<Content>(JSON.parse(original));
  const past = ref<string[]>([]);
  const future = ref<string[]>([]);
  const failed = ref(false);
  const recovered = ref(false);
  const stale = ref(false);
  let current = original;

  function clearDraft() {
    try {
      sessionStorage.removeItem(key);
      failed.value = false;
      stale.value = false;
      recovered.value = false;
    } catch {
      failed.value = true;
    }
  }

  onMounted(() => {
    try {
      const raw = sessionStorage.getItem(key);
      if (!raw) return;
      const draft = JSON.parse(raw);
      if (draft.version !== record.version) {
        stale.value = true;
        return;
      }
      if (
        draft.design !== record.site.design ||
        !Array.isArray(draft.content.products) ||
        !Array.isArray(draft.content.sections)
      )
        throw new Error();
      recovered.value = true;
      c.value = draft.content;
    } catch {
      failed.value = true;
    }
  });

  // Vue batches each list operation, so moving one card creates one history entry.
  watch(
    () => JSON.stringify(c.value),
    (next) => {
      if (next !== current) {
        past.value.push(current);
        if (past.value.length > 50) past.value.shift();
        future.value = [];
        current = next;
      }
      if (next === original) return clearDraft();
      try {
        sessionStorage.setItem(
          key,
          JSON.stringify({
            version: record.version,
            design: record.site.design,
            content: c.value,
          }),
        );
        failed.value = false;
        stale.value = false;
      } catch {
        failed.value = true;
      }
    },
  );

  function history(redo: boolean) {
    const snapshot = (redo ? future : past).value.pop();
    if (!snapshot) return;
    (redo ? past : future).value.push(current);
    current = snapshot;
    c.value = JSON.parse(snapshot);
  }
  return {
    c,
    past,
    future,
    history,
    failed,
    stale,
    recovered,
    clearDraft,
    dirty: computed(() => JSON.stringify(c.value) !== original),
  };
}
