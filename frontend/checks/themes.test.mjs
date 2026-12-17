import assert from "node:assert/strict";
import { test } from "node:test";
import { siteThemes, themeStyle } from "../app/utils/siteThemes.ts";

function luminance(hex) {
  const [r, g, b] = [1, 3, 5].map((start) => {
    const c = parseInt(hex.slice(start, start + 2), 16) / 255;
    return c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4;
  });
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

test("theme presets preserve readable foreground and surface contrast", () => {
  assert.equal(themeStyle(null), undefined);
  assert.equal(themeStyle("unknown"), undefined);
  for (const [key, preset] of Object.entries(siteThemes)) {
    const tokens = themeStyle(key);
    assert.equal(tokens["--theme-accent"], preset.accent);
    for (const surface of [preset.paper, preset.tint, "#ffffff"]) {
      for (const text of [preset.accent, "#262431"]) {
        const ratio = (luminance(surface) + 0.05) / (luminance(text) + 0.05);
        assert.ok(ratio >= 4.5, key + " " + text + " on " + surface);
      }
    }
  }
});
