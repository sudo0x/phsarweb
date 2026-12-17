import type { BlockKind, PageBlock, Site } from "~/types";
import { hasMenu, premium, editor } from "~/designs";

export const library: BlockKind[] = [
  "ABOUT",
  "GALLERY",
  "REVIEW",
  "CONTACT",
  "MAP",
  "FOOTER",
];
export function usePageBlocks() {
  const { t } = useMarket();
  const screens = computed(
    () =>
      [
        { key: "desktop", width: 1280, label: t("កុំព្យូទ័រ", "Desktop") },
        { key: "tablet", width: 768, label: t("ថេប្លេត", "Tablet") },
        { key: "mobile", width: 390, label: t("ទូរសព្ទ", "Mobile") },
      ] as const,
  );
  function label(kind: BlockKind) {
    return {
      HERO: t("ផ្ទាំងមុខ", "Hero banner"),
      MENU: t("ផលិតផល និងម៉ឺនុយ", "Products / Menu"),
      STORIES: t("ផ្នែករូបភាព", "Showcase"),
      ABOUT: t("អំពីយើង", "About us"),
      GALLERY: t("កម្រងរូបភាព", "Gallery"),
      REVIEW: t("មតិអតិថិជន", "Review"),
      CONTACT: t("ទំនាក់ទំនង", "Contact"),
      MAP: t("ផែនទី", "Map"),
      FOOTER: t("បាតទំព័រ", "Footer"),
    }[kind];
  }
  function blocks(site: Site): PageBlock[] {
    if (site.content.layout) return site.content.layout;
    const kinds: BlockKind[] = ["HERO"];
    if (hasMenu(site.design)) kinds.push("MENU");
    else if (editor(site.design) !== "managed") kinds.push("STORIES");
    if (premium(site.design)) kinds.push("FOOTER");
    return kinds.map((kind, i) => ({
      kind,
      id: "00000000-0000-4000-8000-00000000000" + i,
      ...(kind === "FOOTER" ? { title: site.content.name } : {}),
    }));
  }
  return { label, blocks, screens };
}
