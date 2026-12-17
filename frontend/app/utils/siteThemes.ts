import type { SiteTheme } from "~/types";

export const siteThemes = {
  FOREST: {
    accent: "#175143",
    paper: "#f1f6ee",
    tint: "#dae9da",
    face: "SERIF",
    radius: "5px",
  },
  CLAY: {
    accent: "#913c27",
    paper: "#fff8f0",
    tint: "#f6e4d5",
    face: "SERIF",
    radius: "18px",
  },
  INDIGO: {
    accent: "#393685",
    paper: "#f7f7ff",
    tint: "#e4e4fa",
    face: "SANS",
    radius: "12px",
  },
} as const satisfies Record<SiteTheme, object>;

export function themeStyle(key?: SiteTheme | null) {
  if (!key || !Object.hasOwn(siteThemes, key)) return;
  const theme = siteThemes[key];
  return {
    "--theme-accent": theme.accent,
    "--theme-paper": theme.paper,
    "--theme-tint": theme.tint,
    "--theme-radius": theme.radius,
  };
}
