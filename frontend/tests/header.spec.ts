import { expect, test, type Page } from "@playwright/test";

async function checkHeader(page: Page) {
  await page.evaluate(() => document.fonts.ready.then(() => true));
  const boxes = await page
    .locator(".top .brand, .account-actions > *")
    .evaluateAll((nodes) =>
      nodes.map((node) => {
        const { left, right, top, height } = node.getBoundingClientRect();
        return { left, right, center: top + height / 2 };
      }),
    );
  let edge = 0;
  for (const box of boxes) {
    expect(box.left).toBeGreaterThanOrEqual(edge);
    expect(Math.abs(box.center - boxes[0]!.center)).toBeLessThan(1);
    edge = box.right;
  }
  expect(edge).toBeLessThanOrEqual(page.viewportSize()!.width);
}

for (const locale of ["en", "km"]) {
  for (const user of ["staff", "lotus-cafe"]) {
    test(`dashboard header for ${user} in ${locale}`, async ({
      page,
      context,
    }) => {
      await context.addCookies([
        { name: "locale", value: locale, url: process.env.SPHA_BASE_URL! },
      ]);
      let username = user;
      let hold = false;
      let release!: () => void;
      const pending = new Promise<void>((resolve) => {
        release = resolve;
      });
      await page.route("**/api/**", async (route) => {
        const path = new URL(route.request().url()).pathname;
        if (path === "/api/session")
          return route.fulfill({ json: { username, csrf: "example" } });
        if (path === "/api/logout") {
          username = "";
          return route.fulfill({ status: 204 });
        }
        if (hold && ["/api/manage/sites", "/api/staff/sites"].includes(path))
          await pending;
        if (path === "/api/staff/sites")
          return route.fulfill({
            json: { items: [], page: 0, size: 10, hasNext: false },
          });
        if (path === "/api/staff/sites/totals")
          return route.fulfill({
            json: {
              verifiedSetup: 0,
              liveMonthly: 0,
              liveSites: 0,
              pendingSites: 0,
            },
          });
        return route.fulfill({ json: [] });
      });
      await page.goto("/dashboard");
      const en = locale === "en";
      const signOut = page.getByRole("button", {
        name: en ? "Sign out" : "ចាកចេញ",
      });
      const name = user === "staff" ? "PhsarWeb Admin" : user;
      await expect(page.locator(".identity-name")).toHaveText(name);
      await expect(page.locator(".workspace-title h2")).toHaveText(
        user === "staff" ? "Overview" : en ? "My websites" : "គេហទំព័ររបស់ខ្ញុំ",
      );
      for (const width of [1360, 375, 320]) {
        await page.setViewportSize({ width, height: 800 });
        await expect(signOut).toBeVisible();
        await expect(page.getByRole("link", { name })).toBeVisible();
        await expect(page.locator(".identity-name")).toBeVisible({
          visible: width > 767,
        });
        await checkHeader(page);
      }
      const refresh = page.getByRole("button", {
        name: en ? "Refresh" : "ផ្ទុកឡើងវិញ",
      });
      await expect(refresh.locator(".iconify")).not.toHaveCSS(
        "mask-image",
        "none",
      );
      hold = true;
      await refresh.click();
      await expect(refresh).toBeDisabled();
      await expect(refresh.locator(".iconify")).toHaveCSS(
        "animation-name",
        "spin",
      );
      await signOut.click();
      // Move off the Account link that replaces Sign out before measuring its hover lift.
      await page.mouse.move(0, 0);
      await expect(page.locator(".top .btn")).toHaveCSS("transform", "none");
      await expect(page.locator(".signin")).toBeVisible();
      release();
      await expect(page.locator(".signin button[type=submit]")).toBeEnabled();
      await expect(page.locator(".workspace-title")).toHaveCount(0);
      for (const width of [320, 375]) {
        await page.setViewportSize({ width, height: 800 });
        await expect(
          page.getByRole("link", { name: en ? "Account" : "គណនី" }),
        ).toBeVisible();
        await checkHeader(page);
      }
    });
  }
}
