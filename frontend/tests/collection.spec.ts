import { expect, test, type APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";

const collection = [
  "LOTUS",
  "KROCH",
  "GARDEN",
  "DRIP",
  "CLOUD",
  "NOIR",
  "DROP",
  "SILK",
  "STONE",
  "PULSE",
  "LENS",
  "INK",
];
const baseURL = process.env.SPHA_BASE_URL!;
const staffPassword = process.env.STAFF_PASSWORD;

async function submit(
  api: APIRequestContext,
  url: string,
  data: Record<string, unknown>,
) {
  const { csrf } = await (await api.get("/api/session")).json();
  const response = await api.post(url, {
    headers: { "X-CSRF-TOKEN": csrf },
    ...(url === "/api/login"
      ? { form: data as Record<string, string> }
      : { data }),
  });
  expect(response.ok(), url + " returned " + response.status()).toBeTruthy();
  return response;
}

for (const design of collection) {
  test(
    design + " renders and works on a phone and desktop",
    async ({ page, context }) => {
      await context.addCookies([{ name: "locale", value: "en", url: baseURL }]);
      const errors: string[] = [];
      page.on("pageerror", (e) => errors.push(e.message));
      await page.goto("/demo/" + design);
      await expect(page.locator(".stage.full h1")).toBeVisible();
      for (const width of [1280, 390]) {
        await page.setViewportSize({ width, height: 845 });
        await expect
          .poll(() =>
            page.evaluate(() => document.body.scrollWidth <= innerWidth),
          )
          .toBeTruthy();
        const hero = page.locator(".stage.full img").first();
        await expect
          .poll(() => hero.evaluate((e: HTMLImageElement) => e.naturalWidth))
          .toBeGreaterThan(0);
      }
      if (await page.locator(".story-grid").count()) {
        await page.locator(".story-grid button").first().click();
        await expect(page.locator("dialog")).toBeVisible();
        await page.locator("dialog [aria-label=Next]").click();
        await expect(page.locator("dialog")).toContainText("2 /");
        await page.locator("dialog [aria-label=Close]").click();
      } else {
        await expect(page.locator("#catalog article")).toHaveCount(3);
      }
      expect(errors).toEqual([]);
    },
  );

  test(
    design + " owner edits a draft and publishes it",
    async ({ page, context, playwright }) => {
      test.skip(
        process.env.PILOT_WRITE_TESTS !== "yes" || !staffPassword,
        "Isolated pilot only",
      );
      const staff = await playwright.request.newContext({ baseURL });
      const buyer = await playwright.request.newContext({ baseURL });
      const slug =
        "collection-" + design.toLowerCase() + "-" + randomUUID().slice(0, 8);
      const password = randomUUID();
      const shop = ["LOTUS", "KROCH", "GARDEN", "NOIR", "DROP"].includes(
        design,
      );
      const catalog = shop || ["DRIP", "CLOUD"].includes(design);
      try {
        const { id } = await (
          await submit(buyer, "/api/public/purchases", {
            design,
            slug,
            name: "Test " + design,
            contact: "synthetic-collection",
            password,
          })
        ).json();
        await submit(staff, "/api/login", {
          username: "staff",
          password: staffPassword,
        });
        await submit(staff, "/api/staff/" + slug, {
          status: "DRAFT",
          version: 0,
          reference: slug,
        });
        await context.addCookies([
          { name: "locale", value: "en", url: baseURL },
        ]);
        await page.setViewportSize({ width: 390, height: 844 });
        await submit(page.request, "/api/login", { username: slug, password });
        await page.goto("/dashboard");
        await page.getByLabel("Description").fill("Edited from my phone");
        if (catalog) {
          await page.getByText("Add item").click();
          await page.getByLabel("Item name").fill("Owner item");
          await page.getByLabel("Price").fill("12");
          if (shop) await page.getByLabel("On hand").fill("4");
        } else {
          await page.getByText("Add section").click();
          await page
            .getByLabel(design === "SILK" ? "Time and event" : "Title", {
              exact: true,
            })
            .fill("Owner section");
          await page
            .getByLabel("Details", { exact: true })
            .fill("My custom caption");
        }
        await page.getByText("Preview unsaved changes").click();
        await expect(page.locator(".preview-frame")).toContainText(
          "Edited from my phone",
        );
        await page.getByText("Save draft").click();
        await expect(page.getByText("Website saved")).toBeVisible();
        const state = await (
          await buyer.get("/api/public/preview/" + id)
        ).json();
        await submit(
          buyer,
          "/api/public/preview/" + id + "/approve?version=" + state.version,
          {},
        );
        await submit(staff, "/api/staff/" + slug, {
          status: "LIVE",
          version: state.version + 1,
        });
        await page.goto("/sites/" + slug);
        await expect(page.locator(".stage.full")).toContainText(
          "Edited from my phone",
        );
        await expect(page.locator(".store")).toContainText(
          catalog ? "Owner item" : "Owner section",
        );
        await expect(page.getByText("Add to cart")).toHaveCount(shop ? 1 : 0);
        if (shop) {
          const live = await (
            await buyer.get("/api/public/sites/" + slug)
          ).json();
          await submit(buyer, "/api/public/sites/" + slug + "/orders", {
            version: live.version,
            items: { [live.content.products[0].id]: 1 },
            contact: "synthetic-collection",
          });
          await page.goto("/dashboard");
          await page
            .getByRole("button", { name: "Orders", exact: true })
            .click();
          await expect(
            page.getByText(/synthetic-collection · NEW/),
          ).toBeVisible();
        }
      } finally {
        await staff.dispose();
        await buyer.dispose();
      }
    },
  );
}
