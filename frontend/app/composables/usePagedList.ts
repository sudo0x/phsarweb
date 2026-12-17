import type { InjectionKey } from "vue";
import type { Results } from "~/types";

// Keep filters through stock-driven editor remounts, scoped to one dashboard session.
export type ListFilters = { page: number; query: string; status: string };
export const orderFiltersKey: InjectionKey<Map<string, ListFilters>> =
  Symbol("orderFilters");

export function usePagedList<T>(
  url: string,
  params: () => Record<string, string | undefined>,
  state: ListFilters,
) {
  const { t } = useMarket();
  const result = shallowRef<Results<T>>();
  const loading = ref(false);
  const failure = ref("");
  let request: AbortController | undefined;
  let timer: ReturnType<typeof setTimeout> | undefined;

  function cancel() {
    clearTimeout(timer);
    request?.abort();
  }
  async function reload() {
    cancel();
    const controller = new AbortController();
    request = controller;
    loading.value = true;
    failure.value = "";
    try {
      const response = await $fetch<Results<T>>(url, {
        signal: controller.signal,
        query: {
          page: state.page,
          size: 10,
          status: state.status || undefined,
          query: state.query.trim(),
          ...params(),
        },
      });
      if (controller.signal.aborted) return;
      if (response.page && !response.items.length) {
        state.page--;
        return;
      }
      result.value = response;
    } catch {
      if (!controller.signal.aborted)
        failure.value = t(
          "មិនអាចផ្ទុកបានទេ។ សូមព្យាយាមម្ដងទៀត។",
          "Could not load results. Please retry.",
        );
    } finally {
      if (!controller.signal.aborted) loading.value = false;
    }
  }
  watch(
    [() => state.query, () => state.status],
    () => {
      state.page = 0;
    },
    { flush: "sync" },
  );
  watch(
    [() => state.page, () => state.status, () => state.query],
    ([, , query], [, , old]) => {
      cancel();
      loading.value = true;
      failure.value = "";
      timer = setTimeout(reload, query !== old ? 250 : 0);
    },
  );
  onMounted(reload);
  onBeforeUnmount(cancel);
  const toolbar = ref<HTMLElement>();
  function changePage(page: number) {
    state.page = page;
    toolbar.value?.scrollIntoView({ block: "start" });
  }
  return { result, loading, failure, reload, toolbar, changePage };
}
