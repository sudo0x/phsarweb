interface BlockStyle {
  hidden?: boolean | null;
  featured?: boolean | null;
}
export interface Section extends BlockStyle {
  title: string;
  text: string;
  image: string;
}
export interface Product extends BlockStyle {
  id: string;
  name: string;
  category: string;
  price: number;
  image: string;
  available: boolean;
  stock?: number | null;
}
export type BlockKind =
  | "HERO"
  | "MENU"
  | "STORIES"
  | "ABOUT"
  | "GALLERY"
  | "REVIEW"
  | "CONTACT"
  | "MAP"
  | "FOOTER";
export type SiteTheme = "FOREST" | "CLAY" | "INDIGO";
export interface Breakpoint {
  alignment?: "LEFT" | "CENTER" | "RIGHT" | null;
  spacing?: "COMPACT" | "RELAXED" | null;
  size?: "SMALL" | "LARGE" | null;
  columns?: 1 | 2 | null;
}
export interface Appearance extends Omit<Breakpoint, "columns"> {
  variant?:
    | "IMAGE_FIRST"
    | "OVERLAY"
    | "SIDE_CARD"
    | "MASONRY"
    | "CAROUSEL"
    | "COLUMNS"
    | null;
  imageRatio?: "SQUARE" | "LANDSCAPE" | "PORTRAIT" | null;
  buttonLabel?: string | null;
  tablet?: Breakpoint | null;
  mobile?: Breakpoint | null;
  face?: "SERIF" | "SANS" | null;
  ink?: string | null;
  border?: boolean | null;
  columns?: 1 | 2 | 3 | null;
}
export interface PageBlock {
  appearance?: Appearance | null;
  id: string;
  kind: BlockKind;
  title?: string | null;
  text?: string | null;
  photos?: string[];
  hidden?: boolean | null;
}
export interface Content {
  theme?: SiteTheme | null;
  layout?: PageBlock[] | null;
  name: string;
  description: string;
  location: string;
  hours: string;
  telegram: string;
  color: string;
  cover: string;
  logo?: string | null;
  products: Product[];
  sections: Section[];
}
export interface Offer<Design extends string> {
  design: Design;
  setup: number;
  monthly: number;
  sample: Content;
}
export interface Site<Design extends string> {
  slug: string;
  design: Design;
  content: Content;
  version: number;
}
export interface RecordView<Design extends string> {
  id: string;
  site: Site<Design>;
  contact: string;
  status: "PENDING" | "DRAFT" | "APPROVED" | "LIVE" | "SUSPENDED";
  setup: number;
  monthly: number;
  renewal: string | null;
  paymentRef: string | null;
  domain: string | null;
  chat: string | null;
  version: number;
}
export interface Order {
  id: string;
  contact: string;
  lines: { name: string; price: number; quantity: number }[];
  status: string;
  notified: boolean;
  created: string;
}
export interface Listing<Design extends string> {
  design: Design;
  setup: number;
  monthly: number;
  active: boolean;
}
export interface Inquiry {
  id: string;
  contact: string;
  message: string;
  handled: boolean;
  created: string;
}
export interface Activity {
  slug: string;
  actor: string;
  status: string;
  created: string;
}

export interface Results<T> {
  items: T[];
  page: number;
  size: number;
  hasNext: boolean;
}
export interface DirectoryEntry<Design extends string> extends Omit<
  RecordView<Design>,
  "site" | "chat"
> {
  name: string;
  slug: string;
  design: Design;
}
export interface SiteTotals {
  verifiedSetup: number;
  liveMonthly: number;
  liveSites: number;
  pendingSites: number;
}
