import { test, expect, type APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";

const baseURL = process.env.SPHA_BASE_URL!;
async function write(
  api: APIRequestContext,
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

test("café owner composes the page in both viewports and publishes the reviewed order", async ({
  page,
  context,
  playwright,
}) => {
  const pass = process.env.STAFF_PASSWORD;
  test.skip(
    !pass || process.env.PILOT_WRITE_TESTS !== "yes",
    "Synthetic isolated pilot only",
  );
  const staff = await playwright.request.newContext({ baseURL });
  const other = await playwright.request.newContext({ baseURL });
  const slug = "collection-cafe-" + randomUUID().slice(0, 8);
  const password = randomUUID();
  const site = "/api/manage/sites/" + slug;
  try {
    const request = {
      slug,
      design: "CAFE",
      name: "Garden coffee",
      contact: "synthetic-cafe",
      password,
    };
    const { id } = await (
      await write(page.request, "/api/public/purchases", request)
    ).json();
    expect(
      (
        await write(other, "/api/public/purchases", {
          ...request,
          slug: slug + "-other",
        })
      ).ok(),
    ).toBeTruthy();
    expect(
      (
        await write(other, "/api/login", {
          username: slug + "-other",
          password,
        })
      ).ok(),
    ).toBeTruthy();
    expect(
      (
        await write(staff, "/api/login", { username: "staff", password: pass })
      ).ok(),
    ).toBeTruthy();
    expect(
      (
        await write(staff, "/api/staff/" + slug, {
          status: "DRAFT",
          version: 0,
          reference: slug,
        })
      ).ok(),
    ).toBeTruthy();
    expect(
      (
        await write(page.request, "/api/login", { username: slug, password })
      ).ok(),
    ).toBeTruthy();
    await context.addCookies([{ name: "locale", value: "en", url: baseURL }]);
    await page.setViewportSize({ width: 1440, height: 960 });
    await page.goto("/dashboard");
    const open = page.locator(".open-studio");
    await open.click();
    const canvas = page.frameLocator(".studio iframe");
    const outline = page.locator(".page-outline");
    const panel = page.locator(".properties");
    const rows = outline.locator("[data-block]");
    const order = async (kinds: string[]) => {
      await expect
        .poll(() =>
          rows.evaluateAll((els) =>
            els.map((el) => el.getAttribute("data-kind")),
          ),
        )
        .toEqual(kinds);
    };
    await order(["HERO", "MENU"]);
    await expect(canvas.locator(".banner h1")).toHaveText("Garden coffee");
    await canvas.locator("[data-kind=MENU] .pick").click();
    await panel.getByText("Add item").click();
    await panel.getByLabel("Item name").fill("Iced vanilla");
    await expect(canvas.locator("#catalog")).toContainText("Iced vanilla");
    await canvas
      .locator("[data-kind=HERO] .section-grip")
      .dragTo(canvas.locator("[data-kind=MENU] .section-grip"));
    await order(["MENU", "HERO"]);
    await outline.locator(".primary").click();
    await outline.locator(".library").getByText("About us").click();
    await panel.getByLabel("Heading").fill("Our farm");
    await panel.getByLabel("Section text").fill("Grown in Cambodia");
    await expect(canvas.locator(".ABOUT")).toContainText("Grown in Cambodia");
    await panel.locator(".actions").getByText("Duplicate").click();
    await panel.getByLabel("Heading").fill("Staff notes");
    await panel.locator(".actions").getByText("Hide", { exact: true }).click();
    await outline.locator(".primary").click();
    await outline.locator(".library").getByText("Gallery").click();
    await panel.getByText("Add photo").click();
    await expect(canvas.locator(".photos img")).toHaveCount(2);
    await outline
      .locator("[data-kind=GALLERY] .section-grip")
      .dragTo(rows.nth(2));
    await order(["MENU", "HERO", "GALLERY", "ABOUT", "ABOUT"]);
    await page.getByText("Undo").click();
    await order(["MENU", "HERO", "ABOUT", "ABOUT", "GALLERY"]);
    await page.getByText("Redo").click();
    await order(["MENU", "HERO", "GALLERY", "ABOUT", "ABOUT"]);
    for (const kind of ["Contact", "Map", "Review", "Footer"]) {
      await outline.locator(".primary").click();
      await outline.locator(".library").getByText(kind).click();
      await panel.getByLabel("Heading").fill("Extra " + kind);
      await expect(canvas.locator(".chosen")).toContainText("Extra " + kind);
      await panel.locator(".actions").getByText("Remove").click();
      await order(["MENU", "HERO", "GALLERY", "ABOUT", "ABOUT"]);
    }
    await page.setViewportSize({ width: 375, height: 820 });
    await panel.getByText("Done").click();
    await page.getByText("Mobile", { exact: true }).click();
    await page
      .locator("nav.studio-mobile")
      .getByText("Sections", { exact: true })
      .click();
    await rows.first().locator(".section-grip").scrollIntoViewIfNeeded();
    const a = (await rows.first().locator(".section-grip").boundingBox())!;
    const b = (await rows.nth(1).locator(".section-grip").boundingBox())!;
    const touch = await context.newCDPSession(page);
    await touch.send("Emulation.setTouchEmulationEnabled", { enabled: true });
    await touch.send("Input.dispatchTouchEvent", {
      type: "touchStart",
      touchPoints: [{ x: b.x + 14, y: b.y + 18 }],
    });
    await touch.send("Input.dispatchTouchEvent", {
      type: "touchMove",
      touchPoints: [{ x: a.x + 14, y: a.y + 18 }],
    });
    await touch.send("Input.dispatchTouchEvent", {
      type: "touchEnd",
      touchPoints: [],
    });
    await touch.detach();
    await order(["HERO", "MENU", "GALLERY", "ABOUT", "ABOUT"]);
    await outline.getByLabel("Move down Hero banner").click();
    await order(["MENU", "HERO", "GALLERY", "ABOUT", "ABOUT"]);
    await outline.getByLabel("Move up Gallery").click();
    await order(["MENU", "GALLERY", "HERO", "ABOUT", "ABOUT"]);
    await outline.getByText("Done").click();
    await expect
      .poll(() =>
        page
          .locator(".studio")
          .evaluate((el) => el.scrollWidth <= el.clientWidth),
      )
      .toBeTruthy();
    await page.reload();
    await open.click();
    await expect(canvas.locator("[data-block]").first()).toHaveAttribute(
      "data-kind",
      "MENU",
    );
    await page.getByText("Save draft").click();
    await expect(page.getByText("Website saved")).toBeVisible();
    await page.reload();
    await open.click();
    await expect(canvas.locator(".ABOUT")).toContainText("Grown in Cambodia");
    await context.addCookies([{ name: "locale", value: "km", url: baseURL }]);
    await page.setViewportSize({ width: 320, height: 760 });
    await page.reload();
    await open.click();
    await expect(page.locator("nav.studio-mobile")).toContainText("បន្ថែមផ្នែក");
    for (const selector of [".studio", ".tools", "nav.studio-mobile"]) {
      await expect
        .poll(() =>
          page
            .locator(selector)
            .evaluate((el) => el.scrollWidth <= el.clientWidth),
        )
        .toBeTruthy();
    }
    const owned = await (await page.request.get(site + "/detail")).json();
    expect(owned.site.content.layout).toHaveLength(5);
    expect((await other.get(site + "/detail")).ok()).toBeFalsy();
    expect(
      (
        await write(
          other,
          site,
          { content: owned.site.content, version: owned.version },
          "PUT",
        )
      ).ok(),
    ).toBeFalsy();
    const review = "/api/public/preview/" + id;
    const state = await (await other.get(review)).json();
    expect(state.site.content.layout).toHaveLength(4);
    expect(JSON.stringify(state)).not.toContain("Staff notes");
    expect(
      (
        await write(other, review + "/approve?version=" + state.version, {})
      ).ok(),
    ).toBeTruthy();
    expect(
      (
        await write(staff, "/api/staff/" + slug, {
          status: "LIVE",
          version: state.version + 1,
        })
      ).ok(),
    ).toBeTruthy();
    await page.goto("/sites/" + slug);
    await expect(page.locator(".store")).toContainText("Iced vanilla");
    await expect(page.locator(".store")).not.toContainText("Staff notes");
    expect(
      await page
        .locator(".store [data-block]")
        .evaluateAll((els) => els.map((el) => el.getAttribute("data-kind"))),
    ).toEqual(["MENU", "GALLERY", "HERO", "ABOUT"]);
    for (const width of [390, 1470]) {
      await page.setViewportSize({ width, height: 900 });
      const menu = page.locator("#catalog .cards");
      const gallery = page.locator(".GALLERY .photos");
      const heading = page.locator(".GALLERY h2");
      const cards = (await menu.boundingBox())!;
      const photos = (await gallery.boundingBox())!;
      const title = (await heading.boundingBox())!;
      expect(photos.x).toBeCloseTo(cards.x, 0);
      expect(photos.width).toBeCloseTo(cards.width, 0);
      expect(title.x).toBeCloseTo(cards.x, 0);
      expect(title.y - cards.y - cards.height).toBeCloseTo(
        width === 390 ? 32 : 48,
        0,
      );
      await expect(heading).toHaveCSS(
        "font-size",
        await page.locator("#catalog h2").evaluate((el) => getComputedStyle(el).fontSize),
      );
    }
  } finally {
    await staff.dispose();
    await other.dispose();
  }
});
