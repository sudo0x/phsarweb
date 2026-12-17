import { expect, test } from "@playwright/test";

for (const width of [390, 1280]) {
  test(
    "compact pricing and design labels at " + width,
    async ({ page, context }) => {
      await context.addCookies([
        { name: "locale", value: "en", url: process.env.SPHA_BASE_URL! },
      ]);
      await page.setViewportSize({ width, height: 850 });
      const offers = await (
        await page.request.get("/api/public/catalog")
      ).json();
      await page.goto("/");
      const pricing = page.locator("#pricing");
      const search = pricing.locator("input");
      const select = pricing.locator("select");
      await expect(select.locator("option")).toHaveCount(offers.length);
      await expect(pricing.locator(".quote")).toHaveCount(1);
      for (const offer of offers) {
        await select.selectOption(offer.design);
        const quote = pricing.locator(".quote");
        await expect(quote.locator("dd").first()).toHaveText("$" + offer.setup);
        await expect(quote.locator("dd").last()).toHaveText(
          offer.monthly
            ? "$" + offer.monthly + " / month from month two"
            : "One-time payment · One year included",
        );
        await expect(quote.locator("a")).toHaveAttribute(
          "href",
          "/templates/" + offer.design,
        );
      }
      await search.fill("missing-design");
      await expect(pricing.locator(".quote")).toHaveCount(0);
      await pricing.getByText("Show all").click();
      await search.fill("one-time");
      await expect(select.locator("option")).toHaveCount(
        offers.filter((o: { monthly: number }) => !o.monthly).length,
      );
      await search.fill("crumb");
      await expect(select).toHaveValue("CRUMB");
      await search.clear();
      await page.getByLabel("Search designs").fill("Premium");
      await expect(
        page
          .locator("#templates article")
          .filter({ hasText: "Crumb" })
          .locator(".premium-label"),
      ).toBeVisible();
      await expect(
        page.locator("#templates article").filter({ hasText: "Forma Studio" }),
      ).toHaveCount(0);
      // Stress the closed native picker independently of the number of registered packages.
      const before = await pricing.evaluate((el) => el.clientHeight);
      await select.evaluate((el: HTMLSelectElement) => {
        for (let i = 0; i < 250; i++)
          el.add(
            new Option(
              "Long synthetic template name for layout test " + i,
              "extra" + i,
            ),
          );
      });
      expect(await pricing.evaluate((el) => el.clientHeight)).toBe(before);
      expect(
        await pricing.evaluate((el) => el.scrollWidth <= el.clientWidth),
      ).toBe(true);
      await pricing.locator(".quote a").click();
      await expect(page.locator(".product-page")).toBeVisible();
    },
  );
}

test("bakery picks and basket totals", async ({ page, context }) => {
  await context.addCookies([
    { name: "locale", value: "en", url: process.env.SPHA_BASE_URL! },
  ]);
  await page.goto("/demo/CRUMB");
  await page.getByText("Baker’s picks", { exact: true }).click();
  await expect(page.locator("#catalog article")).toHaveCount(1);
  await page.getByText("Add to cart").click();
  await page.locator(".basket-link").click();
  await page.getByRole("button", { name: /Increase/ }).click();
  await expect(page.locator("#basket h3")).toContainText("$7.00");
  await page.getByRole("button", { name: /Decrease/ }).click();
  await expect(page.locator("#basket h3")).toContainText("$3.50");
  await expect(page.locator("#baker")).toBeVisible();
});

test("Lake prepares a local inquiry only for valid dates", async ({
  page,
  context,
}) => {
  await context.addCookies([
    { name: "locale", value: "en", url: process.env.SPHA_BASE_URL! },
  ]);
  await page.goto("/demo/LAKE");
  await expect(page.locator("#amenities li")).toHaveCount(4);
  await page.getByLabel("Arrival").fill("2099-01-05");
  await page.getByLabel("Departure").fill("2099-01-05");
  await page.getByText("Prepare inquiry").click();
  await expect(page.locator("#stay [role=status]")).toHaveCount(0);
  await page.getByLabel("Departure").fill("2099-01-07");
  await page.getByText("Prepare inquiry").click();
  await expect(page.locator("#stay [role=status]")).toContainText("2099-01-07");
  await expect(page.locator("#stay a")).toHaveCount(0);
  await page.getByLabel("Guests").fill("3");
  await expect(page.locator("#stay [role=status]")).toHaveCount(0);
});
