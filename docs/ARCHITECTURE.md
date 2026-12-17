# PhsarWeb system architecture

[Team handoff](HANDOFF.md) · [Backlog](../ROADMAP.md) · [API](API.md) · [Frontend](FRONTEND.md) · [Operations](RUN.md)

PhsarWeb sells hosted websites to Cambodian merchants. The marketplace sells a website subscription or hosting term. An individual shop takes its own visitor orders. Those two transactions have separate records, payment responsibilities and workflows.

## Runtime

```mermaid
flowchart LR
  Visitor[Visitor or buyer] --> Gateway
  Owner[Merchant or staff] --> Gateway
  Gateway[Caddy] -->|pages and assets| Web[Nuxt 4]
  Gateway -->|/api| API[Spring Boot]
  Web -->|server rendering| API
  Web --> Registry[17 template packages]
  API --> DB[(PostgreSQL 16)]
  Worker[Delivery worker in API] -->|claim and finish jobs| DB
  Worker -->|optional| Telegram
```

Caddy routes browser requests. Nuxt renders the marketplace, previews, dashboard and public sites. The Spring API applies business rules and owns persistence. Flyway migrates the shared database when the API starts. The notification worker runs inside the API. The pilot uses four Compose services. An additional purchase adds database records and uses the existing application images.

## Trace one storefront request

1. A visitor opens `/sites/lotus-kitchen`. The Nuxt page uses the slug to load `GET /api/public/sites/lotus-kitchen` and keys the view by site.
2. SiteQueries selects the LIVE site, records a page load and returns a public DTO. Its design ID selects a manifest from the frontend registry.
3. Storefront passes the merchant's saved content to the selected Vue component. The component uses the merchant's name, colors, images, menu and sections. The demo route supplies sample content instead.
4. A customer submits item IDs and quantities to the shop's order endpoint. OrderService checks the site version, product availability, stock and stored prices. It persists line snapshots linked to that site's UUID.
5. A merchant reviews only their scoped orders. Acceptance deducts tracked stock. Cancelling an accepted order restores tracked quantities. Telegram delivery runs separately after commit when configured.

**Example from the shared-design test.** Three synthetic restaurants use LOTUS and the same product ID. Their prices start at $3, $4 and $5. The first merchant changes the price to $12 and accepts one order. Their historic line remains $3, stock drops from five to four, and the other two stores retain their prices and stock.

## Identity and data ownership

| Identifier | Purpose and current limits |
| --- | --- |
| Design ID | Selects a renderer and capabilities. Many sites can use the same ID. Package versions do not pin individual sites. |
| Site slug | Unique public path and original editable-site username. Slugs remain immutable. Amour has no owner login. |
| Customer account | Stable UUID and unique login. A session identifies the customer by login. |
| Business | Each editable purchase starts one business with a founder and one site. Each site can belong to only one business. |
| Owner membership | Grants management of a business to an account. Linking never copies the founder’s other memberships. |
| Site UUID | Joins records and currently identifies private reviews. Treat review links and IDs as confidential. |
| Site and order versions | Detect stale writes. Reload before editing again after a conflict. |
| Staff identity | One staff login in the pilot. Separate staff roles are pending. |

The application enforces site boundaries. PostgreSQL row-level policies are pending. A shared template update affects all sites using it. A merchant content edit affects their site only. The owner_site view joins the authenticated account through memberships to sites. Lists, private uploads, statistics, orders and edits use this same boundary. Staff retain separate access.

V5 registers editable purchases in an insert trigger so the original API can still create sites during rollback. The same function backfills existing rows without changing site IDs, slugs, content, prices or credentials. Contact text and review links confer no membership. Each linked business currently has exactly one site. Revisit the link consent wording before allowing additional sites within a single business.

| Table | Responsibility |
| --- | --- |
| `customer_account`, `business` | Login credentials and original business founder |
| `business_site`, `owner_membership` | Site assignment and authorized business owners |
| `listing` | Active designs and current setup and monthly prices |
| `site` | Slug, design, lifecycle, price snapshot, contact, renewal, requested domain and JSON content |
| `site_event` | Site edit, owner linking, settings and lifecycle history |
| `site_image` | Uploaded image bytes linked to one site |
| `site_views` | Per-site daily counts using Cambodia time |
| `shop_order` | Merchant orders with item prices, quantities, state and notification status |
| `inquiry` | Marketplace contact requests and handled state |
| `notification_queue` | V4 pending Telegram deliveries and retry state |

## Dashboard reads

StaffDirectory projects site summaries and computes totals independently of search and page. SiteQueries loads the full management view for a selected slug through SiteAccess. OrderService resolves the authorized site before querying a page of matching orders. Both lists use creation time and UUID for deterministic ordering. Concurrent writes can shift offset-based pages. Refresh to see new records.

## State transitions

```mermaid
stateDiagram-v2
  [*] --> PENDING: Purchase request
  PENDING --> DRAFT: Staff verifies payment
  DRAFT --> APPROVED: Buyer approves
  APPROVED --> DRAFT: Content changes
  APPROVED --> LIVE: Staff publishes
  LIVE --> SUSPENDED: Staff suspends
  SUSPENDED --> LIVE: Staff restores
```

The slug is the buyer's order reference. Staff record a separate unique payment transaction reference. The first publication calculates a renewal date. Staff manage subsequent dates manually. Live edits take effect immediately. A requested domain or an elapsed date does not trigger routing or automatic suspension.

Merchant orders follow `NEW → ACCEPTED → COMPLETED`. Both NEW and ACCEPTED can become CANCELLED. A new request does not reserve stock. Payment collection for a shop's own visitors stays with the merchant.

## Where to change behavior

| Change | Start here | Verify |
| --- | --- | --- |
| Design or editor | [Registry](../frontend/app/designs.ts), [template example](../frontend/templates/restaurant/lotus/Template.vue), [Catalog](../backend/src/main/java/com/sphaweb/catalog/Catalog.java) | Workspace checks, demo, review, editor, published site |
| Purchase and approval | [PurchaseService](../backend/src/main/java/com/sphaweb/website/PurchaseService.java), [SiteService](../backend/src/main/java/com/sphaweb/website/SiteService.java) | PostgreSQL lifecycle tests and pilot browser tests |
| Orders and stock | [OrderService](../backend/src/main/java/com/sphaweb/order/OrderService.java), [cart](../frontend/packages/commerce/index.ts) | Inventory, order page and shared-design tests |
| Dashboard | [Dashboard](../frontend/app/pages/dashboard.vue), [SiteOverview](../frontend/app/components/SiteOverview.vue), [StaffDesk](../frontend/app/components/StaffDesk.vue), [OrderList](../frontend/app/components/OrderList.vue) | Desktop, 320px and 375px, Khmer and English, sign-out |
| Notifications | [Worker](../backend/src/main/java/com/sphaweb/notification/NotificationWorker.java), [V4 migration](../backend/src/main/resources/db/migration/V4__notification_queue.sql) | Claims, retries, duplicate prevention and manual fallback |
| Infrastructure | [Compose](../compose.yaml), [Caddy](../Caddyfile), [pilot script](../scripts/pilot), [release script](../scripts/release) | Authorized private release and recovery checks in the runbook |

## Section builder

A nullable ordered layout in site content JSON references a single hero and the design's menu or showcase. Existing products and photo cards remain the source for those modules. Sites without a layout use their original template order. PageBlock validates IDs, required modules and design compatibility. Site.replaceProducts preserves the layout and site theme during order acceptance and cancellation. Gallery URLs participate in image checks, retention and review access. Optional hidden sections are removed from the public projection. No backfill or schema change is required. SiteMapper projects visible content for buyer and public reads. Image access uses the same projection while storage retention checks all entries. Order submission and acceptance use the full catalog and check orderability. Preserve both flags when rebuilding products. Older application images cannot enforce these flags. Rehearse rollback with hidden data before release and avoid serving flagged content through older readers.

Appearance is optional structured data on PageBlock. Bean validation checks each value and the catalog checks that each layout, ratio, button label and column count is supported by the section and design. Storefront uses fixed selectors and checked color and column variables. Keep all request handling, versioning and projection on the existing paths. Older writers may lose appearance on a whole-content save, so test downgrade compatibility before rollback.

Tab recovery is separate from the server lifecycle. Only an explicit save uses the existing site edit transaction, version check, event and approval rules. Unsaved uploads still use the existing one-day cleanup window.

Site-wide themes use an optional enum on the existing content JSON. Presets live in the frontend, so keep their identifiers and appearance stable for existing sites. The management, review, public and inventory paths carry the same theme. Screen overrides live on the corresponding block, including when it moves. The browser chooses the matching CSS media rules using the real viewport or preview frame. No database migration or device detection is needed.
