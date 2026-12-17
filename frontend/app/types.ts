import type { Design } from "./designs";
import type * as Contracts from "@phsarweb/types";
export type { Design } from "./designs";
export type {
  SiteTheme,
  Breakpoint,
  Appearance,
  PageBlock,
  BlockKind,
  Section,
  Product,
  Content,
  Order,
  Inquiry,
  Activity,
  Results,
  SiteTotals,
} from "@phsarweb/types";
export type Offer = Contracts.Offer<Design>;
export type Site = Contracts.Site<Design>;
export type RecordView = Contracts.RecordView<Design>;
export type Listing = Contracts.Listing<Design>;
export type DirectoryEntry = Contracts.DirectoryEntry<Design>;
