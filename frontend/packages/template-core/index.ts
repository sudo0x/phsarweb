import type { Content } from "@phsarweb/types";
import type { Translate } from "@phsarweb/i18n";
import type { Component } from "vue";

export interface TemplateProps {
  c: Content;
  compact?: boolean;
  t: Translate;
}

export type Category =
  "cafe" | "restaurant" | "fashion" | "wedding" | "company" | "portfolio";
export interface Manifest {
  id: string;
  name: string;
  category: Category;
  layout: "classic" | "premium";
  features: {
    editor: "managed" | "menu" | "schedule" | "services" | "projects";
    orders: boolean;
  };
  ending?: () => Promise<{
    default: Component<TemplateProps & { preview: boolean }>;
  }>;
  basketShortcut?: boolean;
  load: () => Promise<{ default: Component<TemplateProps> }>;
}
