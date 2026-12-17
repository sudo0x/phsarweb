import { test, expect, type Page } from "@playwright/test";
import { randomUUID } from "node:crypto";
const staffPassword = process.env.STAFF_PASSWORD;
const id = "pilot-" + randomUUID().slice(0, 8);
const password = randomUUID();

async function login(page: Page, username: string, secret: string) {
  await page.goto("/dashboard");
  await page.locator("[name=username]").fill(username);
  await page.locator("[name=password]").fill(secret);
  await page.locator("form button[type=submit]").click();
  await expect(page.getByText("Sign out")).toBeVisible();
}

test("mobile storefront demo stays separate from live orders", async ({
  page,
  context,
}) => {
  await context.addCookies([
    { name: "locale", value: "en", url: process.env.SPHA_BASE_URL! },
  ]);
  await page.setViewportSize({ width: 390, height: 850 });
  await page.goto("/");
  await page.getByRole("button", { name: "Online store" }).click();
  await expect(page.locator("article")).toHaveCount(3);
  await page
    .locator("article")
    .filter({ hasText: "Forma Studio" })
    .getByText("Live demo")
    .click();
  await page.getByText("Add to cart").first().click();
  await page.getByLabel("Phone or Telegram").fill("Demo");
  await page.getByText("Simulate order").click();
  await expect(page.getByText("Demo only", { exact: false })).toBeVisible();
});

test("staff, buyer, owner and a shop customer", async ({ page, context }) => {
  test.skip(
    !staffPassword || process.env.PILOT_WRITE_TESTS !== "yes",
    "Only run with synthetic data on a private pilot",
  );
  await context.addCookies([
    { name: "locale", value: "en", url: process.env.SPHA_BASE_URL! },
  ]);
  await page.goto("/buy/SHOP");
  await page.locator("[name=name]").fill("Pilot " + id);
  await page.locator("[name=slug]").fill(id);
  await page.locator("[name=contact]").fill("synthetic-test");
  await page.locator("[name=password]").fill(password);
  await page.locator("form button").click();
  const link = page.getByText("Track and review");
  await expect(link).toBeVisible();
  const preview = await link.getAttribute("href");
  expect((await page.request.get("/api/public/sites/" + id)).status()).toBe(
    404,
  );
  await login(page, "staff", staffPassword!);
  await page.locator(".entry").filter({ hasText: id }).click();
  const panel = page
    .locator("section.panel")
    .filter({ hasText: "Pilot " + id });
  await panel.getByLabel("Verified bank transaction reference").fill(id);
  await panel.getByText("Verify payment").click();
  await expect(panel).toContainText("DRAFT");
  await page.locator(".open-studio").click();
  await expect(
    page.frameLocator(".studio iframe").locator(".store"),
  ).toContainText("Pilot " + id);
  await page.locator(".tools").getByText("Dashboard").click();
  await page.getByText("Sign out").click();
  await expect(page.locator("[name=username]")).toBeVisible();
  await login(page, id, password);
  await page.locator(".open-studio").click();
  const shopFrame = page.frameLocator(".studio iframe");
  await shopFrame.locator('h1[data-field="name"]').click();
  await shopFrame.locator(".inline-text").fill("Temporary");
  await shopFrame.locator(".inline-text").press("Escape");
  await expect(shopFrame.locator("h1")).toHaveText("Pilot " + id);
  const upload = page.waitForResponse(
    (r) => r.url().endsWith("/images") && r.request().method() === "POST",
  );
  const image = await page.request.get("/images/latte.jpg");
  await page
    .locator("input[type=file]")
    .first()
    .setInputFiles({
      name: "logo.jpg",
      mimeType: "image/jpeg",
      buffer: await image.body(),
    });
  expect((await upload).ok()).toBeTruthy();
  await page.locator(".page-outline [data-kind=MENU] .name").click();
  await page.getByText("Add item").click();
  await page.getByLabel("On hand").fill("3");
  await page.getByLabel("Item name").fill("Linen shirt");
  await page.getByLabel("Price").fill("17.50");
  const saving = page.waitForResponse(
    (r) => r.url().endsWith("/manage/sites") && r.request().method() === "GET",
  );
  await page.getByText("Save draft").click();
  await saving;
  await expect(page.locator(".open-studio")).toBeVisible();
  await page.getByText("Sign out").click();
  await expect(page.locator("[name=username]")).toBeVisible();
  await page.goto(preview!);
  await expect(page.getByText("Linen shirt")).toBeVisible();
  await expect
    .poll(() =>
      page
        .locator(".store-logo")
        .evaluate((img: HTMLImageElement) => img.naturalWidth),
    )
    .toBeGreaterThan(0);
  await page.getByText("Approve for publication").click();
  await expect(page.getByText(/APPROVED/)).toBeVisible();
  await login(page, "staff", staffPassword!);
  await page.locator(".entry").filter({ hasText: id }).click();
  await panel.getByText("Publish", { exact: true }).click();
  await expect(panel).toContainText("LIVE");
  await page.getByText("Sign out").click();
  await expect(page.locator("[name=username]")).toBeVisible();
  await page.goto("/sites/" + id);
  await page.getByText("Add to cart").click();
  await page.getByLabel("Phone or Telegram").fill("synthetic-customer");
  await page.getByText("Send order request").click();
  await expect(page.getByText(/Order received/)).toBeVisible();
  const live = await (await page.request.get("/api/public/sites/" + id)).json();
  const { csrf } = await (await page.request.get("/api/session")).json();
  for (let i = 0; i < 10; i++) {
    const response = await page.request.post(
      "/api/public/sites/" + id + "/orders",
      {
        headers: { "X-CSRF-TOKEN": csrf },
        data: {
          contact: "newer-" + i,
          version: live.version,
          items: { [live.content.products[0].id]: 1 },
        },
      },
    );
    expect(response.ok()).toBeTruthy();
  }
  await login(page, id, password);
  await page.getByRole("button", { name: "Orders", exact: true }).click();
  await expect(page.locator("fieldset.panel")).toHaveCount(10);
  await page.getByRole("button", { name: "Next", exact: true }).click();
  await expect(page.getByText(/synthetic-customer/)).toBeVisible();
  await page.getByRole("button", { name: "Previous", exact: true }).click();
  await page.getByLabel("Order status").selectOption("ACCEPTED");
  await expect(page.getByText("No matching orders")).toBeVisible();
  await page.getByLabel("Search orders").fill("synthetic-customer");
  await page.getByLabel("Order status").selectOption("");
  await expect(page.getByText(/synthetic-customer/)).toBeVisible();
  await page.getByText("Accept", { exact: true }).click();
  await page.getByText("Complete", { exact: true }).click();
  await expect(page.getByText(/synthetic-customer · COMPLETED/)).toBeVisible();
  const shop = await (await page.request.get("/api/public/sites/" + id)).json();
  expect(shop.content.products[0].stock).toBe(2);
});

test("two cafés edit separate menus and a managed invitation launches without a login", async ({
  browser,
}) => {
  test.skip(
    !staffPassword || process.env.PILOT_WRITE_TESTS !== "yes",
    "Private pilot only",
  );
  const baseURL = process.env.SPHA_BASE_URL!;
  async function client() {
    const ctx = await browser.newContext({ baseURL });
    const api = ctx.request;
    async function send(
      url: string,
      data: Record<string, unknown>,
      method = "POST",
    ) {
      const { csrf } = await (await api.get("/api/session")).json();
      return api.fetch(url, {
        method,
        headers: { "X-CSRF-TOKEN": csrf },
        ...(url === "/api/login"
          ? { form: data as Record<string, string> }
          : { data }),
      });
    }
    return { api, send, ctx };
  }
  const staff = await client(),
    owner = await client(),
    buyer = await client();
  const signin = async (c: typeof staff, username: string, password: string) =>
    expect((await c.send("/api/login", { username, password })).status()).toBe(
      204,
    );
  await signin(staff, "staff", staffPassword!);
  const names = [id + "-a", id + "-b", id + "-event"];
  const offers = await (await buyer.api.get("/api/public/catalog")).json();
  for (const slug of names) {
    const design = slug.endsWith("event") ? "WEDDING" : "CAFE";
    const receipt = await buyer.send("/api/public/purchases", {
      name: slug,
      design,
      slug,
      contact: "synthetic-test",
      password,
    });
    expect(receipt.ok()).toBeTruthy();
    const { id: review } = await receipt.json();
    const move = (status: string, version: number) =>
      staff.send("/api/staff/" + slug, { status, reference: slug, version });
    expect((await move("DRAFT", 0)).ok()).toBeTruthy();
    expect((await move("LIVE", 1)).status()).toBe(409);
    const content = {
      ...offers.find((o: { design: string }) => o.design === design).sample,
      name: slug,
    };
    expect(
      (
        await staff.send(
          "/api/manage/sites/" + slug,
          { content, version: 1 },
          "PUT",
        )
      ).ok(),
    ).toBeTruthy();
    expect(
      (
        await buyer.send(
          "/api/public/preview/" + review + "/approve?version=2",
          {},
        )
      ).ok(),
    ).toBeTruthy();
    expect((await move("LIVE", 3)).ok()).toBeTruthy();
  }
  await signin(owner, names[0]!, password);
  const sites = await (await owner.api.get("/api/manage/sites")).json();
  expect(sites).toHaveLength(1);
  const { site, version } = sites[0];
  site.content.products[0].price = 7;
  const update = (slug: string) =>
    owner.send(
      "/api/manage/sites/" + slug,
      { content: site.content, version },
      "PUT",
    );
  expect((await update(names[1]!)).status()).toBe(404);
  expect((await update(names[0]!)).ok()).toBeTruthy();
  const menu = async (slug: string) =>
    (await (await buyer.api.get("/api/public/sites/" + slug)).json()).content
      .products[0].price;
  expect(await menu(names[0]!)).toBe(7);
  expect(await menu(names[1]!)).toBe(2.5);
  for (const client of [staff, owner, buyer]) await client.ctx.close();
});

test("staff can find older requests and return to the same page", async ({
  page,
  context,
}) => {
  test.skip(
    !staffPassword || process.env.PILOT_WRITE_TESTS !== "yes",
    "Isolated pilot only",
  );
  await context.addCookies([
    { name: "locale", value: "en", url: process.env.SPHA_BASE_URL! },
  ]);
  const prefix = "pilot-" + randomUUID().slice(0, 8);
  const { csrf } = await (await page.request.get("/api/session")).json();
  for (let i = 0; i < 11; i++) {
    const receipt = await page.request.post("/api/public/purchases", {
      headers: { "X-CSRF-TOKEN": csrf },
      data: {
        slug: prefix + "-" + i,
        contact: "test",
        name: "Wedding " + i,
        design: "WEDDING",
      },
    });
    expect(receipt.ok()).toBeTruthy();
  }
  const fullLists: string[] = [];
  page.on("request", (request) => {
    const path = new URL(request.url()).pathname;
    if (path === "/api/manage/sites") fullLists.push(path);
  });
  await login(page, "staff", staffPassword!);
  const totals = await (
    await page.request.get("/api/staff/sites/totals")
  ).json();
  const pending = page
    .locator(".metrics button")
    .filter({ hasText: "Awaiting payment" })
    .locator("b");
  await expect(pending).toHaveText(String(totals.pendingSites));
  const search = page.getByLabel("Search sites");
  await search.fill(prefix);
  await expect(page.locator(".entry")).toHaveCount(10);
  await page.getByRole("button", { name: "Next", exact: true }).click();
  const oldest = page.locator(".entry").filter({ hasText: prefix + "-0" });
  await expect(oldest).toBeVisible();
  await oldest.click();
  await expect(page.locator(".editor")).toContainText(prefix + "-0");
  await page.getByText("All results", { exact: false }).click();
  await expect(page.getByText("Page 2", { exact: true })).toBeVisible();
  await page.getByRole("button", { name: "Previous", exact: true }).click();
  await expect(page.locator(".entry")).toHaveCount(10);
  await search.fill(prefix + "-0");
  await expect(oldest).toBeVisible();
  await page.getByLabel("Filter by status").selectOption("LIVE");
  await expect(page.getByText("No matching sites")).toBeVisible();
  await page.getByLabel("Filter by status").selectOption("PENDING");
  await expect(oldest).toBeVisible();
  await expect(pending).toHaveText(String(totals.pendingSites));
  expect(fullLists).toEqual([]);
  for (const width of [375, 1280]) {
    await page.setViewportSize({ width, height: 820 });
    expect(
      await page.evaluate(() => document.documentElement.scrollWidth),
    ).toBeLessThanOrEqual(width);
  }
});
