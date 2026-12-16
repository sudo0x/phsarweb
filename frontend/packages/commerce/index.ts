import { computed, reactive } from "vue";
import type { Product } from "@phsarweb/types";

export function useCart(products: () => readonly Product[]) {
  const cart = reactive<Record<string, number>>({});
  const lines = computed(() => products().filter((p) => cart[p.id]));
  const amount = computed(() =>
    lines.value.reduce((sum, p) => sum + p.price * (cart[p.id] || 0), 0),
  );
  function adjust(id: string, delta: number) {
    const item = products().find((p) => p.id === id);
    if (!item) return;
    const count = Math.min((cart[id] || 0) + delta, 99, item.stock ?? 99);
    if (count <= 0) delete cart[id];
    else if (item.available || delta < 0) cart[id] = count;
  }
  function clear() {
    for (const id of Object.keys(cart)) delete cart[id];
  }
  return { cart, lines, amount, adjust, clear };
}
