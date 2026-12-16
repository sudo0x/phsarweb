import { expect, test } from "@playwright/test";

test("each listed template has exactly one marketplace preview", async ({
  page,
}) => {
  const response = await page.request.get("/api/public/catalog");
  expect(response.ok()).toBeTruthy();
  const offers: { design: string }[] = await response.json();
  expect(offers.length).toBeGreaterThan(0);
  await page.goto("/");
  const cards = page.locator("#templates article .mini");
  await expect(cards).toHaveCount(offers.length);
  for (const { design } of offers) {
    const card = page.locator(`#templates .mini.${design}`);
    await expect(card).toHaveCount(1);
    await expect(card.locator("h1, h3")).toHaveCount(1);
  }
});

for (const design of ["SHOP", "CAFE", "WEDDING"]) {
  test(`${design} renders a personalized classic banner without client JavaScript`, async ({
    browser,
  }) => {
    const page = await browser.newPage({
      baseURL: process.env.SPHA_BASE_URL,
      javaScriptEnabled: false,
    });
    try {
      await page.goto(`/sites/sample?design=${design}&name=Phsar%20Demo`);
      await expect(page.locator(".store .banner h1")).toHaveText("Phsar Demo");
      await expect(page.locator(".store .banner > img")).toBeVisible();
    } finally {
      await page.close();
    }
  });
}
