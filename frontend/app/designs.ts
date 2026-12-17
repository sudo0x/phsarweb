import CAFE from "@phsarweb/template-moka";
import DRIP from "@phsarweb/template-batch07";
import CLOUD from "@phsarweb/template-sugarcloud";
import LOTUS from "@phsarweb/template-lotus";
import KROCH from "@phsarweb/template-kroch";
import GARDEN from "@phsarweb/template-banyan";
import SHOP from "@phsarweb/template-forma";
import NOIR from "@phsarweb/template-elan";
import DROP from "@phsarweb/template-offbeat";
import WEDDING from "@phsarweb/template-amour";
import SILK from "@phsarweb/template-silk-rose";
import STONE from "@phsarweb/template-atelier38";
import PULSE from "@phsarweb/template-relay";
import LENS from "@phsarweb/template-soriya";
import INK from "@phsarweb/template-vann";
import CRUMB from "@phsarweb/template-crumb";
import LAKE from "@phsarweb/template-lake";
export type { Category } from "@phsarweb/template-core";

export const designs = {
  CAFE,
  DRIP,
  CLOUD,
  LOTUS,
  CRUMB,
  KROCH,
  GARDEN,
  SHOP,
  NOIR,
  DROP,
  WEDDING,
  SILK,
  STONE,
  PULSE,
  LAKE,
  LENS,
  INK,
};
export type Design = keyof typeof designs;
export const designKeys = Object.keys(designs) as Design[];
export const family = (id: Design) => designs[id].category;
export const ordersEnabled = (id: Design) => designs[id].features.orders;
export const hasMenu = (id: Design) => designs[id].features.editor === "menu";
export const premium = (id: Design) => designs[id].layout === "premium";
export const editor = (id: Design) => designs[id].features.editor;
