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
  "CRUMB",
  "LAKE",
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
      if (design === "CRUMB") {
        const orders: string[] = [];
        page.on("request", (request) => {
          if (request.url().endsWith("/orders")) orders.push(request.url());
        });
        await page.getByText("Add to cart").first().click();
        await page.getByLabel("Phone or Telegram").fill("Demo");
        await page.getByText("Simulate order").click();
        await expect(page.getByText(/Demo only/)).toBeVisible();
        expect(orders).toEqual([]);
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
      const shop = [
        "LOTUS",
        "KROCH",
        "GARDEN",
        "NOIR",
        "DROP",
        "CRUMB",
      ].includes(design);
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
        let firstEdit = true;
        const openEditor = async () => {
          await page.locator(".open-studio").click();
          if (firstEdit) {
            firstEdit = false;
            const frame = page.frameLocator(".studio iframe");
            const heading = frame.locator('h1[data-field="name"]');
            await heading.click();
            await frame.locator(".inline-text").fill("Studio " + design);
            await frame.locator(".inline-text").press("Enter");
            await expect(heading).toHaveText("Studio " + design);
          }
          await page
            .locator("nav.studio-mobile")
            .getByText("Edit · Hero banner")
            .click();
        };
        const selectCards = async () => {
          await page.locator(".properties").getByText("Done").click();
          await page
            .frameLocator(".studio iframe")
            .locator(
              catalog
                ? '[data-kind="MENU"] .pick'
                : '[data-kind="STORIES"] .pick',
            )
            .click();
        };
        await openEditor();
        const properties = page.locator(".properties");
        await properties.getByText("Theme", { exact: true }).click();
        await properties.getByText("Forest", { exact: true }).click();
        await expect(
          page.frameLocator(".studio iframe").locator(".store"),
        ).toHaveAttribute("data-theme", "FOREST");
        expect(
          await properties.evaluate((el) => el.scrollWidth <= el.clientWidth),
        ).toBeTruthy();
        await properties.getByText("Content", { exact: true }).click();
        const extra =
          design === "CRUMB" ? "#baker" : design === "LAKE" ? "#amenities" : "";
        await page
          .getByLabel("Description")
          .fill("Edited from my phone" + (extra ? "\nOwner detail" : ""));
        if (design === "LAKE")
          await page.getByLabel("Telegram (without @)").fill("synthetic_host");
        await selectCards();
        if (catalog) {
          await page.getByText("Add item").click();
          await page.getByLabel("Item name").fill("Owner item");
          await page.getByLabel("Price").fill("12");
          if (shop) await page.getByLabel("On hand").fill("4");
        } else {
          await page.locator(".properties").getByText("Add section").click();
          await page
            .getByLabel(design === "SILK" ? "Time and event" : "Title", {
              exact: true,
            })
            .fill("Owner section");
          await page
            .getByLabel("Details", { exact: true })
            .fill("My custom caption");
        }
        if (["STONE", "LOTUS", "CRUMB", "LAKE"].includes(design)) {
          const cards = page.locator(".block-card");
          await cards.first().getByText("Duplicate").click();
          await cards
            .last()
            .getByLabel(catalog ? "Item name" : "Title", { exact: true })
            .fill("Private entry");
          await cards.last().getByText("Hide", { exact: true }).click();
          await cards.first().getByText("Highlight").click();
          await cards.first().getByLabel("Move down").click();
          await expect(cards.first()).toContainText("Private entry");
          await page.getByText("Undo", { exact: false }).click();
          await expect(cards.last()).toContainText("Private entry");
          await page.getByText("Redo", { exact: false }).click();
          await expect(cards.first()).toContainText("Private entry");
          await page.reload();
          await openEditor();
          await selectCards();
          await expect(
            page.getByText("Draft restored in this tab"),
          ).toBeVisible();
          await expect(cards.first()).toContainText("Private entry");
          const before = await (
            await buyer.get("/api/public/preview/" + id)
          ).json();
          expect(before.site.content.description).toBe("");
          await page.setViewportSize({ width: 1280, height: 1100 });
          await page.getByText("Arrange cards").click();
          const grip = cards.first().locator(".grip");
          await grip.evaluate((e) =>
            e.scrollIntoView({ block: "center", behavior: "instant" }),
          );
          const start = (await grip.boundingBox())!;
          const end = (await cards.last().boundingBox())!;
          await page.mouse.move(start.x + 10, start.y + 10);
          await page.mouse.down();
          await page.mouse.move(start.x + 10, end.y + 20, { steps: 8 });
          await page.mouse.up();
          await expect(cards.last()).toContainText("Private entry");
          await page.setViewportSize({ width: 390, height: 844 });
          await grip.evaluate((e) =>
            e.scrollIntoView({ block: "center", behavior: "instant" }),
          );
          const a = (await grip.boundingBox())!;
          const b = (await cards.last().locator(".grip").boundingBox())!;
          const touch = await context.newCDPSession(page);
          await touch.send("Emulation.setTouchEmulationEnabled", {
            enabled: true,
          });
          await touch.send("Input.dispatchTouchEvent", {
            type: "touchStart",
            touchPoints: [{ x: b.x + 18, y: b.y + 18 }],
          });
          await touch.send("Input.dispatchTouchEvent", {
            type: "touchMove",
            touchPoints: [{ x: a.x + 18, y: a.y + 18 }],
          });
          await touch.send("Input.dispatchTouchEvent", {
            type: "touchEnd",
            touchPoints: [],
          });
          await touch.detach();
          await expect(cards.first()).toContainText("Private entry");
          await cards.first().getByLabel("Move down").click();
          await page.getByText("Edit details").click();
          await cards.last().getByText("Remove", { exact: true }).click();
          await expect(cards).toHaveCount(1);
          await page.getByText("Undo").click();
          await expect(cards).toHaveCount(2);
        }
        await page.locator(".properties").getByText("Done").click();
        await page
          .locator(".tools")
          .getByText("Preview", { exact: true })
          .click();
        await expect(
          page.frameLocator(".preview-frame iframe").locator(".store"),
        ).toContainText("Edited from my phone");
        const frame = page.frameLocator(".preview-frame iframe");
        await expect(frame.locator("body")).not.toContainText("Private entry");
        if (extra)
          await expect(frame.locator(extra)).toContainText("Owner detail");
        await expect
          .poll(() =>
            page.evaluate(() => document.body.scrollWidth <= innerWidth),
          )
          .toBeTruthy();
        await page.locator(".devices").getByText("Desktop").click();
        await expect(frame.locator("html")).toHaveCSS("width", "1280px");
        await page.getByText("Close preview").click();
        await page.getByText("Save draft").click();
        await expect(page.getByText("Website saved")).toBeVisible();
        const state = await (
          await buyer.get("/api/public/preview/" + id)
        ).json();
        expect(JSON.stringify(state.site.content)).not.toContain(
          "Private entry",
        );
        if (["STONE", "LOTUS", "CRUMB", "LAKE"].includes(design)) {
          await page.reload();
          await openEditor();
          await selectCards();
          await expect(page.locator(".block-card").last()).toContainText(
            "Private entry",
          );
        }
        await submit(
          buyer,
          "/api/public/preview/" + id + "/approve?version=" + state.version,
          {},
        );
        await submit(staff, "/api/staff/" + slug, {
          status: "LIVE",
          version: state.version + 1,
        });
        if (design === "CRUMB" || design === "LAKE") {
          const other = await playwright.request.newContext({ baseURL });
          try {
            const username = slug + "-other";
            const secret = randomUUID();
            await submit(other, "/api/public/purchases", {
              design,
              slug: username,
              name: "Second owner",
              contact: "synthetic-other",
              password: secret,
            });
            await submit(staff, "/api/staff/" + username, {
              status: "DRAFT",
              version: 0,
              reference: username,
            });
            await submit(other, "/api/login", { username, password: secret });
            for (const path of [
              "/api/manage/sites/" + slug + "/detail",
              "/api/manage/" + slug + "/orders/page",
            ]) {
              expect((await other.get(path)).status()).toBe(404);
            }
          } finally {
            await other.dispose();
          }
        }
        await page.goto("/sites/" + slug);
        await expect(page.locator(".store")).toHaveAttribute(
          "data-theme",
          "FOREST",
        );
        await expect(page.locator('h1[data-field="name"]')).toHaveText(
          "Studio " + design,
        );
        if (extra) {
          await expect(page.locator(extra)).toContainText("Owner detail");
          await expect(page.locator(".stage")).not.toContainText(
            "Owner detail",
          );
        }
        if (design === "LAKE") {
          await page.getByLabel("Arrival").fill("2099-04-01");
          await page.getByLabel("Departure").fill("2099-04-03");
          await page.getByText("Prepare inquiry").click();
          const link = await page.locator("#stay a").getAttribute("href");
          const draft = new URL(link!);
          expect(draft.pathname).toBe("/synthetic_host");
          expect(draft.searchParams.get("text")).toContain("2099-04-03");
        }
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
          if (design === "LOTUS" || design === "CRUMB") {
            await page.goto("/dashboard");
            await openEditor();
            await page.getByLabel("Description").fill("Private live edit");
            await page.reload();
            await openEditor();
            await expect(page.getByLabel("Description")).toHaveValue(
              "Private live edit",
            );
            const unchanged = await (
              await buyer.get("/api/public/sites/" + slug)
            ).json();
            expect(unchanged).toEqual(live);
            const owned = await (
              await page.request.get("/api/manage/sites/" + slug + "/detail")
            ).json();
            const hidden = owned.site.content.products[1];
            expect(hidden.hidden).toBe(true);
            expect(hidden.id).not.toBe(live.content.products[0].id);
            const { csrf } = await (await buyer.get("/api/session")).json();
            const rejected = await buyer.post(
              "/api/public/sites/" + slug + "/orders",
              {
                headers: { "X-CSRF-TOKEN": csrf },
                data: {
                  version: live.version,
                  items: { [hidden.id]: 1 },
                  contact: "synthetic-collection",
                },
              },
            );
            expect(rejected.status()).toBe(409);
          }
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
