export type Design = "CAFE" | "WEDDING" | "SHOP";
export interface Product {
  id: string;
  name: string;
  category: string;
  price: number;
  image: string;
  available: boolean;
}
export interface Content {
  name: string;
  description: string;
  location: string;
  hours: string;
  telegram: string;
  color: string;
  cover: string;
  products: Product[];
}
export interface Offer {
  design: Design;
  setup: number;
  monthly: number;
  sample: Content;
}
export interface Site {
  slug: string;
  design: Design;
  content: Content;
  version: number;
}
export interface RecordView {
  id: string;
  site: Site;
  contact: string;
  status: "PENDING" | "DRAFT" | "APPROVED" | "LIVE" | "SUSPENDED";
  setup: number;
  monthly: number;
  renewal: string | null;
  paymentRef: string | null;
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
