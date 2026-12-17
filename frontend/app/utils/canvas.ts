import type { PageBlock, Site } from "~/types";

export const fields = {
  name: 90,
  description: 500,
  hours: 80,
  location: 100,
  title: 90,
  text: 800,
  product: 80,
  category: 40,
  storyTitle: 90,
  storyText: 300,
  cover: 0,
  logo: 0,
  photo: 0,
  image: 0,
  price: 0,
};
export type Field = keyof typeof fields;
export type Selection = { id: string; field: Field; entry?: number };
export interface CanvasHit extends Selection {
  node: HTMLElement;
  offset: number;
}
export type InspectorTab = "content" | "style" | "layout";

// Visible row numbers omit hidden items. Resolve back to the original inventory.
export function entryIndex(site: Site, block: PageBlock, visible: number) {
  const c = site.content;
  if (block.kind === "GALLERY") return visible;
  const rows = block.kind === "MENU" ? c.products : c.sections;
  const row = rows.filter((r) => !r.hidden)[visible];
  return rows.findIndex((r) => r === row);
}

export function textBinding(
  site: Site,
  block: PageBlock,
  hit: Selection,
  layout: PageBlock[],
) {
  const content = site.content;
  const entry = hit.entry ?? -1;
  const item = content.products[entry],
    story = content.sections[entry];
  const field = hit.field;
  switch (field) {
    case "name":
    case "description":
    case "hours":
    case "location":
      return {
        value: content[field],
        write: (text: string) => {
          content[field] = text;
        },
      };
    case "title":
    case "text":
      return {
        value: block[field] ?? "",
        write: (text: string) => {
          content.layout = layout.map((b) =>
            b.id === block.id ? { ...b, [field]: text } : b,
          );
        },
      };
    case "product":
    case "category": {
      if (!item) return;
      const key = field === "product" ? "name" : "category";
      return {
        value: item[key],
        write: (text: string) => {
          item[key] = text;
        },
      };
    }
    case "storyTitle":
    case "storyText": {
      if (!story) return;
      const key = field === "storyTitle" ? "title" : "text";
      return {
        value: story[key],
        write: (text: string) => {
          story[key] = text;
        },
      };
    }
  }
}

export function canvasHit(
  event: MouseEvent,
  site: Site,
  block: PageBlock,
): CanvasHit | undefined {
  const node = (event.target as Element).closest<HTMLElement>("[data-field]");
  const field = node?.dataset.field;
  if (!field || !node || !Object.hasOwn(fields, field)) return;
  const doc = node.ownerDocument;
  const caret = doc.caretPositionFromPoint?.(event.clientX, event.clientY);
  const range = caret
    ? null
    : doc.caretRangeFromPoint?.(event.clientX, event.clientY);
  const start = caret?.offsetNode ?? range?.startContainer;
  const offset =
    start && node.contains(start)
      ? (caret?.offset ?? range?.startOffset)
      : undefined;
  const visible = node.closest<HTMLElement>("[data-entry]")?.dataset.entry;
  return {
    id: block.id,
    field: field as Field,
    node,
    offset: offset ?? node.textContent?.length ?? 0,
    entry:
      visible === undefined
        ? undefined
        : entryIndex(site, block, Number(visible)),
  };
}
