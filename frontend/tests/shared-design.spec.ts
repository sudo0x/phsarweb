import { test, expect, type APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";

const staffPassword = process.env.STAFF_PASSWORD;
const baseURL = process.env.SPHA_BASE_URL!;

async function write(
  api: APIRequestContext,
  url: string,
  body: Record<string, unknown>,
  method = "POST",
) {
  const { csrf } = await (await api.get("/api/session")).json();
  const result = await api.fetch(url, {
    method,
    headers: { "X-CSRF-TOKEN": csrf },
    ...(url === "/api/login"
      ? { form: body as Record<string, string> }
      : { data: body }),
  });
  expect(
    result.ok(),
    url.split("/")[2] + " write returned " + result.status(),
  ).toBeTruthy();
  return result;
}

test("three restaurants share Lotus but keep independent storefronts, stock and orders", async ({
  browser,
  playwright,
}, testInfo) => {
  test.skip(
    !staffPassword || process.env.PILOT_WRITE_TESTS !== "yes",
    "Isolated pilot only",
  );
  const staff = await playwright.request.newContext({ baseURL });
  const visitor = await browser.newContext({
    baseURL,
    viewport: { width: 390, height: 840 },
  });
  const buyer = visitor.request;
  const owners: APIRequestContext[] = [];
  const passwords: string[] = [];
  const batch = randomUUID().slice(0, 8);
  const products = ["Fish amok", "Beef lok lak", "Khmer noodles"];
  const names = ["Lotus Kitchen", "Mekong Table", "Kampot Garden"];
  const colors = ["#edb965", "#84d3b7", "#ef9989"];
  const covers = [
    "/images/fish.jpg",
    "/images/chef.jpg",
    "/images/noodle.jpg",
  ];
  const slugs = names.map((_, i) => "pilot-" + batch + "-" + i);
  const itemId = randomUUID();
  try {
    await visitor.addCookies([{ name: "locale", value: "en", url: baseURL }]);
    await write(staff, "/api/login", {
      username: "staff",
      password: staffPassword,
    });
    for (const [i, slug] of slugs.entries()) {
      const password = randomUUID();
      passwords.push(password);
      const owner = await playwright.request.newContext({ baseURL });
      owners.push(owner);
      const receipt = await write(buyer, "/api/public/purchases", {
        design: "LOTUS",
        name: names[i],
        contact: "test",
        slug,
        password,
      });
      const { id } = await receipt.json();
      const move = (status: string, version: number) =>
        write(staff, "/api/staff/" + slug, {
          status,
          version,
          reference: slug,
        });
      await move("DRAFT", 0);
      await write(owner, "/api/login", { username: slug, password });
      const sites = await (await owner.get("/api/manage/sites")).json();
      expect(sites).toHaveLength(1);
      expect(sites[0].site.slug).toBe(slug);
      const content = {
        ...sites[0].site.content,
        location: "Phnom Penh",
        hours: "Daily · 8 AM – 8 PM",
        description: products[i],
        color: colors[i],
        cover: covers[i],
        products: [
          {
            id: itemId,
            name: products[i],
            image: covers[i],
            category: "Menu",
            price: i + 3,
            available: true,
            stock: i + 5,
          },
        ],
      };
      await write(
        owner,
        "/api/manage/sites/" + slug,
        { version: sites[0].version, content },
        "PUT",
      );
      await write(
        buyer,
        "/api/public/preview/" + id + "/approve?version=2",
        {},
      );
      await move("LIVE", 3);
    }
    const page = await visitor.newPage();
    for (const [i, slug] of slugs.entries()) {
      await page.goto("/sites/" + slug);
      await expect(page.locator(".store.LOTUS h1")).toHaveText(names[i]!);
      await expect(page.locator("#catalog article")).toHaveCount(1);
      await expect(page.locator("#catalog article")).toContainText(
        products[i]!,
      );
      await expect(page.locator("#catalog article")).toContainText(
        "$" + (i + 3) + ".00",
      );
      await expect(page.locator(".store")).toHaveCSS("--brand", colors[i]!);
      await page.evaluate(() => document.fonts.ready.then(() => true));
      await page.screenshot({
        path: testInfo.outputPath("restaurant-" + i + ".png"),
        fullPage: true,
      });
      await page.getByText("Add to cart").click();
      await page.getByLabel("Phone or Telegram").fill("guest-" + i);
      await page.getByText("Send order request").click();
      await expect(page.getByText("Order received")).toBeVisible();
    }
    const first = owners[0]!;
    const [{ site, version }] = await (
      await first.get("/api/manage/sites")
    ).json();
    site.content.products[0].price = 12;
    await write(
      first,
      "/api/manage/sites/" + slugs[0],
      { content: site.content, version },
      "PUT",
    );
    for (const [i, slug] of slugs.entries()) {
      const ordersPath = "/api/manage/" + slug + "/orders";
      const orders = await (await owners[i]!.get(ordersPath)).json();
      expect(orders).toHaveLength(1);
      expect(orders[0].contact).toBe("guest-" + i);
      expect(orders[0].lines[0].price).toBe(i + 3);
      if (i === 0)
        await write(
          first,
          ordersPath + "/" + orders[0].id + "?action=ACCEPTED",
          {},
        );
      const live = await (await buyer.get("/api/public/sites/" + slug)).json();
      expect(live.content.products[0].price).toBe(i === 0 ? 12 : i + 3);
      expect(live.content.products[0].stock).toBe(i === 0 ? 4 : i + 5);
    }

    await write(buyer, "/api/login", {
      username: slugs[0],
      password: passwords[0],
    });
    await page.goto("/dashboard");
    await page.getByText("Link another website").click();
    await page.getByLabel("Other website username").fill(slugs[1]!);
    await page.getByLabel("Other website password").fill(passwords[1]!);
    await page.getByRole("button", { name: "Link website" }).click();
    await expect(page.locator(".metrics")).toHaveCount(2);
    for (const width of [375, 1280]) {
      await page.setViewportSize({ width, height: 840 });
      await expect(page.getByText("Linked · " + slugs[1])).toBeVisible();
      expect(await page.evaluate(() => document.documentElement.scrollWidth))
        .toBeLessThanOrEqual(width);
    }
    const linked = (await (await first.get("/api/manage/sites")).json())
      .find((record: { site: { slug: string } }) => record.site.slug === slugs[1]);
    linked.site.content.hours = "Weekdays";
    await write(first, "/api/manage/sites/" + slugs[1], {
      content: linked.site.content, version: linked.version,
    }, "PUT");
    const detailPath = "/api/manage/sites/" + slugs[1] + "/detail";
    expect((await first.get(detailPath)).status()).toBe(200);
    expect((await owners[2]!.get(detailPath)).status()).toBe(404);
    const orderPath = "/api/manage/" + slugs[1] + "/orders";
    expect((await owners[2]!.get(orderPath + "/page")).status()).toBe(404);
    const [order] = await (await first.get(orderPath)).json();
    await write(first, orderPath + "/" + order.id + "?action=ACCEPTED", {});
    expect((await (await owners[1]!.get(orderPath)).json())[0].status).toBe("ACCEPTED");
    expect((await owners[2]!.get(orderPath)).status()).toBe(404);
    expect((await first.get("/api/manage/" + slugs[2] + "/stats")).status()).toBe(404);
    expect(await (await owners[1]!.get("/api/manage/sites")).json()).toHaveLength(1);
  } finally {
    await Promise.all([...owners, staff].map((api) => api.dispose()));
    await visitor.close();
  }
});
