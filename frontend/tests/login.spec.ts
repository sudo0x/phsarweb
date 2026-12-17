import { expect, test } from "@playwright/test";

for (const locale of ["km", "en"]) {
  test(`dashboard sign-in in ${locale}`, async ({ page, context }) => {
    const en = locale === "en";
    if (en)
      await context.addCookies([
        { name: "locale", value: locale, url: process.env.SPHA_BASE_URL! },
      ]);
    let release!: () => void;
    const pending = new Promise<void>((resolve) => {
      release = resolve;
    });
    let attempts = 0;
    await page.route("**/api/login", async (route) => {
      attempts++;
      await pending;
      await route.fulfill({
        status: attempts === 1 ? 401 : 503,
        body: "internal detail",
      });
    });
    await page.setViewportSize({ width: 320, height: 800 });
    let catalogRequests = 0;
    page.on("request", (request) => {
      if (new URL(request.url()).pathname === "/api/public/catalog")
        catalogRequests++;
    });
    await page.goto("/dashboard");
    const user = page.getByLabel(en ? "Username" : "ឈ្មោះចូលគណនី");
    const password = page.getByLabel(en ? "Password" : "ពាក្យសម្ងាត់", {
      exact: true,
    });
    const toggle = page.getByRole("button", {
      name: en ? "Show password" : "បង្ហាញពាក្យសម្ងាត់",
    });
    const submit = page.locator("form button[type=submit]");
    await expect(user).toHaveAttribute("autocomplete", "username");
    await expect(user).toHaveAccessibleDescription(/lotus-cafe/);
    await expect(password).toHaveAttribute("autocomplete", "current-password");
    await expect(password).toHaveAttribute("type", "password");
    const showcase = page.locator(".signin-showcase");
    await expect(showcase).toHaveCount(0);
    expect(catalogRequests).toBe(0);
    for (const width of [1440, 1000, 999, 320]) {
      await page.setViewportSize({ width, height: 800 });
      await page.evaluate(() => document.fonts.ready.then(() => true));
      if (width >= 1000) {
        await expect(showcase).toContainText(
          en ? "Manage your website" : "គ្រប់គ្រងគេហទំព័ររបស់អ្នក",
        );
        await expect(showcase.locator(".desktop .mini")).toBeVisible();
        await expect(showcase.locator(".phone .mini")).toBeVisible();
        const left = await showcase.boundingBox();
        const right = await user.boundingBox();
        expect(left!.x + left!.width).toBeLessThan(right!.x);
      } else {
        await expect(showcase).toHaveCount(0);
      }
      await expect(submit).toBeInViewport();
      expect(
        await page.evaluate(() => document.documentElement.scrollWidth),
      ).toBe(width);
    }
    // Some password managers set field values without input events.
    await user.evaluate((input: HTMLInputElement) => {
      input.value = " lotus-cafe ";
    });
    await user.press("Tab");
    await expect(password).toBeFocused();
    await password.fill(" synthetic ");
    await password.press("Tab");
    await expect(toggle).toBeFocused();
    await toggle.press("Space");
    await expect(password).toHaveAttribute("type", "text");
    await page
      .getByRole("button", { name: en ? "Hide password" : "លាក់ពាក្យសម្ងាត់" })
      .click();
    await expect(password).toHaveAttribute("type", "password");
    const request = page.waitForRequest("**/api/login");
    await password.press("Enter");
    const login = await request;
    expect(login.headers()["x-csrf-token"]).toBeTruthy();
    expect(Object.fromEntries(new URLSearchParams(login.postData()!))).toEqual({
      username: "lotus-cafe",
      password: " synthetic ",
    });
    await expect(submit).toBeDisabled();
    await expect(submit).toHaveText(en ? "Signing in…" : "កំពុងចូលគណនី…");
    release();
    const alert = page.getByRole("alert");
    await expect(alert).toContainText(en ? "Check your username" : "មិនត្រឹមត្រូវ");
    await expect(user).toHaveValue(" lotus-cafe ");
    await password.fill("retry");
    await expect(alert).toHaveCount(0);
    await submit.click();
    await expect(alert).toContainText(en ? "connection" : "ការតភ្ជាប់");
    await expect(alert).not.toContainText("internal detail");
    expect(attempts).toBe(2);
  });
}

test("a failed session check can be retried without reloading", async ({
  page,
}) => {
  await page.route(
    "**/api/session",
    (route) => route.fulfill({ status: 403 }),
    { times: 1 },
  );
  await page.goto("/dashboard");
  await page.getByRole("button", { name: "ព្យាយាមម្ដងទៀត" }).click();
  await expect(page.locator("[name=username]")).toBeEditable();
});

test("desktop sign-in remains available without catalog previews", async ({
  page,
}) => {
  await page.setViewportSize({ width: 1280, height: 800 });
  await page.route("**/api/public/catalog", (route) =>
    route.fulfill({ status: 404 }),
  );
  const response = page.waitForResponse("**/api/public/catalog");
  await page.goto("/dashboard");
  await response;
  await expect(page.locator(".signin-showcase .mini")).toHaveCount(0);
  await expect(page.locator("[name=username]")).toBeEditable();
  await expect(page.locator("form button[type=submit]")).toBeEnabled();
});
