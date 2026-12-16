# PhsarWeb | Cambodia website marketplace

**Historical MVP brief · 16 December 2026**

This document records proposals. See the [handoff](HANDOFF.md), [architecture](ARCHITECTURE.md) and [roadmap](../ROADMAP.md) for verified behavior and pending work. The pilot has 15 designs. Pricing and delivery times below remain hypotheses. Business memberships, per-plan feature configuration, automatic payments and custom domains remain future work. Today an editable site uses its slug as the login, and capabilities follow its design.

PhsarWeb will sell ready-made, hosted websites to small businesses in Cambodia. A shop owner should be able to try a design on a phone, see the full cost, submit business details and receive a working website without handling code, hosting or DNS.

The business goal is to keep prices affordable by reusing designs and common business features. The first test is whether a second customer can buy the same design and get an independent website without any new development.

## Decisions for review

The audience and marketplace concept come from the project brief. The choices below are recommendations for approval.

| Decision | Recommendation |
| --- | --- |
| What does the customer buy? | A hosted website, setup and ongoing service. Source code sales stay outside the MVP. |
| What launches first? | Pilot three designs with real businesses, then expand toward 15 based on demand. |
| Which languages? | Khmer by default, with English available in the marketplace and owner dashboard. Owners supply their public website content in the languages they want to publish. |
| Who publishes each site? | PhsarWeb staff verify payment, configure the site and publish it manually after customer review. |
| How do customers maintain it? | Offer a managed page for occasional edits and a phone-friendly dashboard for frequent updates. |
| How do we charge? | Test a setup fee plus a clearly disclosed recurring service fee. Confirm prices and support limits before accepting payment. |

## What customers can buy

| Offer | Example | What the customer can change | Proposed price to test |
| --- | --- | --- | --- |
| Managed page | Wedding invitation or portfolio | Staff make agreed edits on request. No dashboard required. | $15–29 setup plus a defined hosting term |
| Editable website | Company profile or café menu | Owner edits contact details, images, content and, where included, menu items. | $29–59 setup and $3–5/month |
| Shop with orders | Clothing shop or restaurant | Owner manages a catalog, availability and incoming orders. | $59–99 setup and $5–10/month |

These figures are hypotheses. Before publishing prices, estimate setup time, support time, hosting, storage and payment costs per site. Define the hosting term for event pages, included revisions, renewal dates, cancellation terms and any domain fees. Show the amount due today and the next payment separately.

## First customer journey

1. **Browse.** Filter by business type, price and features. Each listing explains who edits the site, what is included, delivery expectations and recurring fees.
2. **Try.** Open a working demo with sample data. Check the mobile and desktop layouts. Demo orders never reach a live merchant.
3. **Request a site.** Choose a design and package. Provide a business name, contact method, preferred address, logo and available content. Staff can help through Telegram.
4. **Pay PhsarWeb.** Receive an order reference and KHQR payment instructions. Staff match the payment to the receiving account and order before marking it paid. A screenshot alone is insufficient.
5. **Review.** Staff configure an unpublished site, add content and share a private preview. The buyer confirms the details or requests corrections.
6. **Launch.** Staff publish the site, check the public address and send the link. For editable plans, invite the owner and guide them through their first update.

Aim for delivery within 24–48 hours of confirmed payment and complete content, subject to pilot results and customer review time. Track missing content separately from setup work.

## Three workspaces

| Workspace | MVP responsibilities |
| --- | --- |
| Public marketplace | Browse, compare, try demos, request a website and contact support. |
| PhsarWeb staff dashboard | Manage listings, purchases, payment checks, customer records, site addresses, templates, enabled features, publication and renewal dates. |
| Business owner dashboard | Manage only the owner's sites, see service status, preview changes and use the features included in the purchased plan. |

Keep **website purchases** separate from **shop orders**. A café pays PhsarWeb for its website. A visitor ordering coffee sends a request to the café. The MVP does not collect money on the café's behalf.

## How dynamic websites work

Use one shared application and one owner dashboard. Each template defines its layout and supported features. The purchased package determines which of those features are enabled for a site. Both the dashboard and the server use those settings.

| Pilot design | Features | Pilot test |
| --- | --- | --- |
| Wedding invitation | Event details, photos, map and contact link | Staff publish an invitation without requiring an owner account. |
| Café menu | Business details, logo, colors, categories, products, prices and availability | The owner changes a drink price on a phone and sees it on the live menu without a deployment. |
| Fashion shop | Catalog, gallery, cart, order requests and Telegram notifications | A visitor submits an order and the owner updates its status in the dashboard. |

For a shop order, save the request and prices first, then notify the owner. If Telegram delivery fails, the order remains visible and staff can retry the notification. Use a simple flow from **New** to **Accepted** to **Completed**, with a cancellation option.

### Shared data and access

- Proposed future model — a business can own multiple sites and memberships link owners to businesses. Each site has a unique address, a template, enabled features and publication status.
- Keep business content, uploads, products, categories and orders scoped to the correct business and site. Store order item prices at submission so later edits preserve order history.
- Check membership and feature access on the server and apply database access policies. Public pages expose only published content. Keep private previews, buyer details and order records restricted.
- Keep staff permissions separate from owner permissions. Record payment verification, publication, suspension and restoration actions.
- Test two businesses using the same template. Changes to one must leave the other's content, files and orders untouched. A compatible design change should preserve existing data.

### Publishing and operations

Use a Nuxt 4 frontend, Java 21 Spring Boot API and PostgreSQL. Run the pilot on its own remote Compose network.

Use a platform subdomain per site if a domain and wildcard routing are ready. A path such as `/sites/rakmey-coffee` is sufficient for a pilot. Resolve the address to a published site, load its content and render the selected template. Unknown or unpublished addresses must never show another business's site.

Buyers request sites through checkout. Staff prepare and publish them in the dashboard. Standard sites share a deployment. If a customer needs a separate deployment or custom integration, quote that work separately. Track renewals manually during the pilot and agree on notice, data retention and restoration terms before suspending service.

## Delivery plan after approval

| Stage | Deliverable | Ready to move on when |
| --- | --- | --- |
| 1. Validate the offer | Review mockups, packages and setup requirements with Cambodian business owners. | Owners understand what they receive, what they can edit and what they pay now and later. |
| 2. Prove one complete sale | Café demo, order form, manual payment review, staff activation and owner menu editing. | Two independent cafés can use the same design and update their menus from phones. |
| 3. Complete the pilot | Add the managed invitation and fashion shop, basic orders, notifications and Khmer/English interface checks. | All three pilot tests pass, including a failed notification and an unpublished site check. |
| 4. Expand the catalog | Target three café, three restaurant, three fashion, two portfolio, two company and two wedding designs. | Prioritize categories with paid demand and acceptable setup and support costs. |

Track demo visits, purchase requests, confirmed payments, time to publish, staff minutes per site, successful owner edits, support requests and renewals. Review these results before committing to all 15 designs or promising a fixed delivery time.

### Later releases

- **Self-service** — branded demo previews, compatible design switching, custom domains and additional staff accounts.
- **Operations** — automated payment verification, site activation and renewal reminders once the manual process is reliable.
- **Business features** — booking, RSVP, inventory, property listings, advanced analytics and Telegram Mini Apps as demand justifies them.
