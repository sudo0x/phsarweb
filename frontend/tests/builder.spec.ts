import { test, expect, type APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";

test.use({ hasTouch: true });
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
    const dashboard = page.locator(".owner-site");
    await expect(dashboard.locator(".site-status")).toHaveText("Draft");
    await expect(dashboard.locator(".site-cover")).toBeVisible();
    await expect(dashboard.locator(".metrics")).toContainText("Page views");
    await expect(dashboard.getByText("View website")).toHaveCount(0);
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
    const title = canvas.locator(".banner h1");
    const input = canvas.locator(".inline-text");
    const store = canvas.locator(".store");
    const controls = page.locator(".feedback");
    await controls.getByText("Sections", { exact: true }).click();
    await controls.getByText("Inspector").click();
    await expect(panel).toBeHidden();
    await expect(outline).toBeHidden();
    await controls.getByLabel("Canvas zoom").selectOption("75");
    await expect
      .poll(
        async () => (await page.locator(".studio iframe").boundingBox())?.width,
      )
      .toBe(960);
    await controls.getByLabel("Canvas zoom").selectOption("0");
    await controls.getByText("Inspector").click();
    await controls.getByText("Sections", { exact: true }).click();
    await panel.locator('input[pattern*="A-Za-z"]').fill("garden_cafe");
    await panel.getByLabel("Telegram button label").fill("Message us");
    await expect(canvas.locator(".banner .btn")).toContainText("Message us");
    await panel.getByText("Theme", { exact: true }).click();
    for (const name of ["Forest", "Clay", "Indigo"]) {
      await panel.getByText(name, { exact: true }).click();
      await expect(store).toHaveAttribute("data-theme", name.toUpperCase());
    }
    await panel.getByText("Original template").click();
    await expect(store).not.toHaveAttribute("data-theme");
    await page.getByText("Undo").click();
    await expect(store).toHaveAttribute("data-theme", "INDIGO");
    await expect(title).toHaveCSS("color", "rgb(57, 54, 133)");
    await expect(title).toHaveCSS("font-family", /Plus Jakarta/);
    await title.click();
    await expect(input).toBeFocused();
    await input.press("Home");
    await input.press("ArrowRight");
    await page.keyboard.insertText("!");
    await expect(title).toHaveText("G!arden coffee");
    await canvas.getByText("Cancel", { exact: true }).click();
    await expect(title).toHaveText("Garden coffee");
    await title.click();
    await input.press("Control+a");
    const ime = await context.newCDPSession(page);
    await ime.send("Input.imeSetComposition", {
      text: "កាហ្វេ",
      selectionStart: 5,
      selectionEnd: 5,
    });
    await ime.send("Input.insertText", { text: "កាហ្វេ" });
    await ime.detach();
    await input.press("Control+a");
    await input.press("Control+c");
    await input.press("End");
    await page.keyboard.insertText(" ");
    await input.press("Control+v");
    await input.press("Enter");
    await expect(title).toHaveText("កាហ្វេ កាហ្វេ");
    await expect(title).toBeFocused();
    await page.getByText("Undo").click();
    await expect(title).toHaveText("Garden coffee");
    await page.getByText("Redo").click();
    await expect(title).toHaveText("កាហ្វេ កាហ្វេ");
    await panel.getByText("Style", { exact: true }).click();
    await panel.getByLabel("Typeface").selectOption("SERIF");
    await panel.getByLabel("Text color").fill("#ffddaa");
    await panel.getByText("Layout", { exact: true }).click();
    await panel.getByLabel("Section layout").selectOption("IMAGE_FIRST");
    await expect(canvas.locator(".banner > img")).toHaveCSS("order", "-1");
    await panel.getByLabel("Section layout").selectOption("OVERLAY");
    await expect(canvas.locator(".banner > img")).toHaveCSS(
      "position",
      "absolute",
    );
    await panel.getByLabel("Alignment").selectOption("CENTER");
    await expect(title).toHaveCSS("font-family", /Georgia/);
    const device = (name: string) =>
      panel.locator(".choices").getByText(name, { exact: true }).click();
    await device("Mobile");
    await panel.getByLabel("Screen text size").selectOption("SMALL");
    await expect(title).toHaveCSS("font-size", "24px");
    await panel.getByText("Reset this screen").click();
    await expect(title).not.toHaveCSS("font-size", "24px");
    await panel.getByLabel("Screen text size").selectOption("SMALL");
    await device("Tablet");
    await panel.getByLabel("Screen alignment").selectOption("RIGHT");
    await panel.getByLabel("Screen spacing").selectOption("COMPACT");
    await expect(canvas.locator(".banner")).toHaveCSS("padding-top", "12px");
    await expect(title).toHaveCSS("text-align", "right");
    await device("Desktop");
    await expect(title).toHaveCSS("text-align", "center");
    await expect(canvas.locator(".banner")).not.toHaveCSS(
      "padding-top",
      "12px",
    );
    await expect(title).toHaveCSS("color", "rgb(255, 221, 170)");
    for (const [device, width] of [
      ["Tablet", 768],
      ["Mobile", 390],
      ["Desktop", 1280],
    ] as const) {
      await page.locator(".devices").getByText(device).click();
      await expect
        .poll(() =>
          title.evaluate((el) => el.ownerDocument.defaultView!.innerWidth),
        )
        .toBe(width);
    }
    await canvas.locator("[data-kind=MENU] .pick").click();
    await panel.getByText("Add item").click();
    await panel.getByLabel("Item name").fill("Iced vanilla");
    await expect(canvas.locator("#catalog")).toContainText("Iced vanilla");
    await panel.getByText("Add item").click();
    await panel.getByLabel("Item name").last().fill("Mocha");
    const products = canvas.locator('[data-field="product"]');
    await products.last().click();
    await input.fill("Mocha latte");
    await input.press("Enter");
    const grip = canvas.locator(".context-tools .section-grip");
    await grip.dragTo(products.first());
    await expect(products.first()).toHaveText("Mocha latte");
    await grip.press("ArrowDown");
    await expect(products.first()).toHaveText("Iced vanilla");
    await canvas.getByLabel("Move earlier").click();
    await expect(products.first()).toHaveText("Mocha latte");
    await canvas.locator(".context-tools").getByText("Layout").click();
    await panel.getByLabel("Section layout").selectOption("SIDE_CARD");
    await panel.getByLabel("Image ratio").selectOption("SQUARE");
    await expect(canvas.locator(".cards article").first()).toHaveCSS(
      "display",
      "grid",
    );
    await panel.getByLabel("Desktop columns").selectOption("2");
    await expect
      .poll(() =>
        canvas
          .locator(".cards")
          .evaluate(
            (el) => getComputedStyle(el).gridTemplateColumns.split(" ").length,
          ),
      )
      .toBe(2);
    await canvas.getByLabel("Close", { exact: true }).click();
    await device("Tablet");
    await panel.getByLabel("Screen columns").selectOption("1");
    await expect
      .poll(() =>
        canvas
          .locator(".cards")
          .evaluate(
            (el) => getComputedStyle(el).gridTemplateColumns.split(" ").length,
          ),
      )
      .toBe(1);
    await device("Desktop");
    await canvas
      .locator("[data-kind=HERO] .section-grip")
      .dragTo(canvas.locator("[data-kind=MENU] .section-grip"));
    await order(["MENU", "HERO"]);
    await outline.locator(".primary").click();
    await expect(outline.locator(".library .miniature")).toHaveCount(6);
    expect(
      await outline.evaluate((el) => el.scrollWidth <= el.clientWidth),
    ).toBeTruthy();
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
    await panel.getByText("Layout", { exact: true }).click();
    await panel.getByLabel("Section layout").selectOption("MASONRY");
    await expect(canvas.locator(".photos")).toHaveCSS("column-count", "3");
    await panel.getByLabel("Section layout").selectOption("");
    await device("Mobile");
    await panel.getByLabel("Screen columns").selectOption("2");
    await expect
      .poll(() =>
        canvas
          .locator(".photos")
          .evaluate(
            (el) => getComputedStyle(el).gridTemplateColumns.split(" ").length,
          ),
      )
      .toBe(2);
    await device("Desktop");
    await panel.getByLabel("Section layout").selectOption("CAROUSEL");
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
      if (kind === "Footer") {
        await expect(panel.getByLabel("Heading")).toHaveValue("កាហ្វេ កាហ្វេ");
        await panel.getByText("Layout", { exact: true }).click();
        await panel.getByLabel("Section layout").selectOption("COLUMNS");
        await expect(canvas.locator(".design-footer")).toHaveCSS(
          "display",
          "grid",
        );
        await panel.getByText("Content", { exact: true }).click();
      }
      await panel.getByLabel("Heading").fill("Extra " + kind);
      await expect(canvas.locator(".chosen")).toContainText("Extra " + kind);
      if (kind === "Footer") {
        await panel.getByText("Use website name").click();
        await expect(canvas.locator(".design-footer b")).toHaveText(
          "កាហ្វេ កាហ្វេ",
        );
      }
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
    await touch.send("Input.dispatchTouchEvent", {
      type: "touchStart",
      touchPoints: [{ x: b.x + 14, y: b.y + 18 }],
    });
    for (let step = 1; step <= 8; step++) {
      await touch.send("Input.dispatchTouchEvent", {
        type: "touchMove",
        touchPoints: [{ x: a.x + 14, y: b.y + ((a.y - b.y) * step) / 8 + 18 }],
      });
    }
    await touch.send("Input.dispatchTouchEvent", {
      type: "touchEnd",
      touchPoints: [],
    });

    await order(["HERO", "MENU", "GALLERY", "ABOUT", "ABOUT"]);
    await outline.getByLabel("Move down Hero banner").tap();
    await order(["MENU", "HERO", "GALLERY", "ABOUT", "ABOUT"]);
    await outline.getByLabel("Move up Gallery").tap();
    await order(["MENU", "GALLERY", "HERO", "ABOUT", "ABOUT"]);
    await outline.getByText("Done").tap();
    await touch.detach();
    await products.first().tap();
    await expect(input).toBeFocused();
    await input.fill("Mobile mocha");
    await canvas.locator(".context-tools .accept").tap();
    await expect(products.first()).toHaveText("Mobile mocha");
    await canvas.locator(".context-tools").getByText("Style").click();
    await expect(panel.getByLabel("Typeface")).toBeVisible();
    await panel.getByText("Done").click();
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
    await expect(products.first()).toHaveText("Mobile mocha");
    await page.getByText("Save draft").click();
    await expect(page.getByText("Website saved")).toBeVisible();
    await expect(open).toBeFocused();
    await page.reload();
    await open.click();
    await expect(canvas.locator(".ABOUT")).toContainText("Grown in Cambodia");
    await expect(products.first()).toHaveText("Mobile mocha");
    await context.addCookies([{ name: "locale", value: "km", url: baseURL }]);
    await page.setViewportSize({ width: 320, height: 760 });
    await page.reload();
    await expect(dashboard.locator(".site-status")).toHaveText("គំរូ");
    expect(
      await page.evaluate(() => document.documentElement.scrollWidth),
    ).toBeLessThanOrEqual(320);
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
    await page.locator("nav.studio-mobile").getByText("បន្ថែមផ្នែក").tap();
    await expect(outline.locator(".library .miniature")).toHaveCount(6);
    expect(
      await outline.evaluate((el) => el.scrollWidth <= el.clientWidth),
    ).toBeTruthy();
    const owned = await (await page.request.get(site + "/detail")).json();
    expect(owned.site.content.layout).toHaveLength(5);
    expect(owned.site.content.theme).toBe("INDIGO");
    const invalid = await write(
      page.request,
      site,
      {
        content: { ...owned.site.content, theme: "UNKNOWN" },
        version: owned.version,
      },
      "PUT",
    );
    expect(invalid.status()).toBe(400);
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
    expect(state.site.content.theme).toBe("INDIGO");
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
    await page.goto("/dashboard");
    await expect(dashboard.locator(".site-status")).toHaveText("កំពុងដំណើរការ");
    await dashboard.locator('a[href="/sites/' + slug + '"]').click();
    await expect(page.locator(".banner .btn")).toContainText("Message us");
    await expect(page.locator(".banner > img")).toHaveCSS(
      "position",
      "absolute",
    );
    await expect(page.locator(".cards article").first()).toHaveCSS(
      "display",
      "grid",
    );
    await expect(page.locator(".cards article > img").first()).toHaveCSS(
      "aspect-ratio",
      "1 / 1",
    );
    await expect(page.locator("#catalog .filters .active")).toHaveCSS(
      "background-color",
      "rgb(57, 54, 133)",
    );
    await page.locator(".slide-controls button").last().click();
    await expect(page.locator(".slide-controls")).toContainText("2 / 2");
    await page.locator("#catalog .filters button").last().click();
    await expect(page.locator(".slide-controls")).toContainText("2 / 2");
    await page.locator(".slide-controls button").first().click();
    await expect(page.locator(".slide-controls")).toContainText("1 / 2");
    await expect(page.locator(".store")).toContainText("Iced vanilla");
    await expect(page.locator(".banner h1")).toHaveText("កាហ្វេ កាហ្វេ");
    await expect(page.locator(".banner h1")).toHaveCSS("text-align", "center");
    await expect(page.locator(".banner h1")).toHaveCSS(
      "color",
      "rgb(255, 221, 170)",
    );
    await expect(page.locator('[data-field="product"]').first()).toHaveText(
      "Mobile mocha",
    );
    await expect(page.locator(".store")).not.toContainText("Staff notes");
    expect(
      await page
        .locator(".store [data-block]")
        .evaluateAll((els) => els.map((el) => el.getAttribute("data-kind"))),
    ).toEqual(["MENU", "GALLERY", "HERO", "ABOUT"]);
    await expect(page.locator(".store")).toHaveAttribute(
      "data-theme",
      "INDIGO",
    );
    for (const width of [620, 621, 900, 901]) {
      await page.setViewportSize({ width, height: 900 });
      await expect(page.locator(".banner h1")).toHaveCSS(
        "text-align",
        width > 620 && width <= 900 ? "right" : "center",
      );
      if (width === 620)
        await expect(page.locator(".banner h1")).toHaveCSS("font-size", "24px");
    }
    for (const width of [390, 1470]) {
      await page.setViewportSize({ width, height: 900 });
      const menu = page.locator("#catalog .cards");
      const gallery = page.locator(".GALLERY .photos");
      const heading = page.locator(".GALLERY h2");
      for (const section of ["#catalog", ".extra.GALLERY"]) {
        const bounds = (await page.locator(section).boundingBox())!;
        expect(bounds.x).toBe(0);
        expect(bounds.width).toBe(width);
      }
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
        await page
          .locator("#catalog h2")
          .evaluate((el) => getComputedStyle(el).fontSize),
      );
    }
  } finally {
    await staff.dispose();
    await other.dispose();
  }
});
