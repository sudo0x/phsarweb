import assert from "node:assert/strict";
import { test } from "node:test";
import { globSync } from "node:fs";
import { designs, designKeys } from "../app/designs.ts";
import { useCart } from "@phsarweb/commerce";
import { createMutation } from "@phsarweb/api-client";
import { translator } from "@phsarweb/i18n";

test("every package is registered once under its API design ID", async () => {
  const packages = globSync("*/*/package.json", { cwd: "templates" });
  const registered = new Set(Object.values(designs));
  assert.equal(registered.size, packages.length);
  assert.equal(designKeys.length, packages.length);
  for (const path of packages) {
    const entry = await import(
      "../templates/" + path.replace("package.json", "index.ts")
    );
    const manifest = entry.default;
    assert.ok(registered.delete(manifest), path);
    assert.equal(designs[manifest.id], manifest);
    assert.equal(manifest.category, path.split("/")[0]);
    if (manifest.features.orders)
      assert.equal(manifest.features.editor, "menu");
  }
});
test("carts stay separate and respect stock and order limits", () => {
  const products = () => [
    { id: "coffee", available: true, price: 1.25, stock: 2 },
    { id: "tea", available: true, price: 1 },
    { id: "cake", available: false, price: 2 },
  ];
  const basket = useCart(products);
  const other = useCart(products);
  basket.adjust("coffee", 5);
  basket.adjust("cake", 1);
  basket.adjust("missing", 1);
  assert.equal(basket.amount.value, 2.5);
  assert.equal(other.amount.value, 0);
  basket.adjust("tea", 100);
  assert.equal(basket.cart.tea, 99);
  basket.adjust("coffee", -2);
  assert.equal(basket.lines.value.length, 1);
  basket.clear();
  assert.equal(basket.lines.value.length, 0);
});
test("the API client gets the current token before every write", async () => {
  const calls = [];
  const mutate = createMutation(async (url, options) => {
    if (url === "/api/session") return { csrf: String(calls.length) };
    calls.push(options);
  });
  await mutate("/example");
  await mutate("/example", {}, "PUT");
  assert.deepEqual(
    calls.map((c) => [c.method, c.headers["X-CSRF-TOKEN"], c.retry]),
    [
      ["POST", "0", 0],
      ["PUT", "1", 0],
    ],
  );
});
test("translation follows the current locale", () => {
  let locale = "km";
  const t = translator(() => locale);
  assert.equal(t("ខ្មែរ", "English"), "ខ្មែរ");
  locale = "en";
  assert.equal(t("ខ្មែរ", "English"), "English");
});
