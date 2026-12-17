# PhsarWeb API architecture

The Spring Boot application runs as one process. Packages under `com.sphaweb` group related features. The Java base package, database names and deployment identifiers are unchanged.

| Package | Responsibilities |
| --- | --- |
| auth | Session HTTP contract and Spring Security configuration |
| catalog | Design capabilities, sample content, active offers and listing changes |
| website | Purchase price snapshots, site lifecycle, approval, editor, images, activity and staff reporting |
| order | Merchant orders, stock adjustments and line price snapshots |
| inquiry | Marketplace contact requests and inbox |
| notification | Durable jobs, Telegram requests and retry scheduling |
| common | Configuration, pagination and HTTP errors |

## Changes to the API

Controllers bind and validate HTTP inputs. Use a service to coordinate business rules across stores. Simple queries may call a dedicated query component directly. Keep JPA for site and order entities and JDBC for projections, reporting and queue operations. Keep repository queries scoped to the requested site. Do not expose entities as JSON.

Write DTO conversions by hand in Java mapper classes. Keep buyer previews separate from staff views in SiteMapper. Treat stored product IDs and prices as historical order data. Add PostgreSQL tests when changing locking, joins or migrations.

Site edits and upload cleanup acquire the same site row lock before reading references. Decode images before opening the write transaction. A purchase reads the active price under a shared lock. Order creation checks the live catalog version under a row lock. Acceptance and cancellation update the site and order within a single transaction, with optimistic versions on both entities.

## Paging

The original list endpoints still return arrays for existing clients. The owner website list uses the original array. Staff directory and shop orders use a zero-based page with size 1–100, default 25. Paged responses contain items, page, size and hasNext, ordered by creation time and then ID descending.

- `GET /api/staff/sites?query=lotus&status=LIVE&page=0&size=25` returns site summaries without the product catalog. The query matches names, slugs, design IDs, contacts, domains and payment references. Optional designs is a comma-separated list of catalog IDs whose display names also match the search. Scope defaults to ALL. Use scope=ATTENTION for pending, draft, approved or due sites, and scope=SUBSCRIPTIONS for sites with a renewal date. All filters run before paging.
- `GET /api/manage/sites/{slug}/detail` returns the management record for a single site. Staff and authorized owners can open it. Missing sites and unrelated customers receive 404.
- `GET /api/staff/sites/totals` returns verifiedSetup, liveMonthly, liveSites and pendingSites across all sites.
- `GET /api/manage/{slug}/orders/page?status=NEW&page=0&size=25` returns merchant orders for the selected site. Optional query matches a substring of the contact or order UUID, ignoring case. Status and search apply together.

Handled validation and conflict responses use Spring ProblemDetail with a stable code field. Clients should handle the HTTP status even when a code is absent. Common codes include INVALID_REQUEST, INVALID_PAGE, STALE_VERSION, PRICE_CHANGED, CART_CHANGED, INVALID_SITE_STATE and INVALID_ORDER_STATE.

## Notification delivery

V4 adds notification_queue. Configured notifications are queued inside the originating transaction. A worker claims a committed row with a one-minute lease, releases the database connection and calls Telegram. On success it records delivery and removes the job together. On failure it retries after 30 and 60 seconds. After the third failed delivery the worker logs the failure and removes the job. The merchant can manually retry an unsent order. No bot or destination means no queued alert.

Delivery can repeat if the process exits after Telegram accepts a message and before the database records success. A pending order has at most one queue row. To monitor backlog, count queue rows and check the oldest available_at. Review warning logs for delivery failures. Avoid logging private review links, bot tokens, customer contacts or message content.

## Customer accounts

An editable purchase registers an account under the site slug. Existing form login and session responses are unchanged. GET /api/manage/sites returns all sites accessible through direct owner memberships, newest first. Staff still see all sites.

POST /api/manage/memberships requires CSRF and a signed-in customer. Send expectedLogin (the displayed account), slug and password (the other site's original login). Only the principal receives access. The expected login guards against account switches between tabs. Successful requests return 200 with an empty body. Repeats are idempotent. The first grant records OWNER_LINKED in site history. Invalid proof, a mismatched session, staff and managed sites receive 404 after input validation. No password, hash or membership entity is returned.

This flow is for one person who controls both accounts. Do not ask independent merchants to share credentials. Invitations, revocation and recovery require separate verified workflows before broader rollout.

## Builder content

Product and Section accept optional Boolean fields `hidden` and `featured`. Missing or null flags retain the original visible, standard appearance. The existing versioned site PUT validates the whole content including hidden entries, image ownership, product IDs, list limits and template capabilities. Management reads include all entries. Public and buyer reads omit hidden entries. An image used exclusively in hidden content is restricted to editors. Shared image URLs remain visible when also referenced by visible content.

The server rejects a cart containing a hidden ID and refuses acceptance while the item is hidden. Cancelling an accepted order still restores tracked quantities and preserves both flags. Availability remains an independent control. No separate autosave endpoint exists.

### Page layout

Each block can carry a nullable `appearance` object. Omitted or null options inherit the template. Accepted keys are `face` (SERIF or SANS), `size` (SMALL or LARGE), `alignment` (LEFT, CENTER or RIGHT), `spacing` (COMPACT or RELAXED), `ink` (# followed by six hex digits), `border` (boolean) and `columns` (one to three, only MENU, STORIES and GALLERY). Send the full content and current version as before. Inline edits write plain text to existing fields. No new endpoint or migration is required.

The existing edit payload accepts optional `content.layout`, an ordered array of at most 24 blocks. Each block has a unique UUID `id` within the page and an uppercase `kind`. Include exactly one visible HERO and one visible MENU for catalog designs or STORIES for showcase designs. These use existing site data and accept no custom title, text or photos. WEDDING requires an absent or null layout. The same null default preserves the original order for older sites.

ABOUT, GALLERY, REVIEW, CONTACT, MAP and FOOTER accept a required title of up to 90 characters, optional text up to 800 and an optional hidden flag. Only GALLERY accepts a nonempty photos array, with up to eight URLs following existing photo rules. Contact, map and footer read shared site fields. No custom scripts, HTML or embed URLs are accepted as executable content. A content save replaces the entire document. Clients must preserve layout when editing an existing customized site.

### Themes and responsive settings

The versioned content write accepts optional `theme` values `FOREST`, `CLAY` or `INDIGO`. Missing or null selects the original template. Amour rejects custom themes and layouts. The original brand color stays in the content.

Each section's `appearance` can also include `tablet` and `mobile` objects. Each accepts the same alignment, spacing and size enums as its parent. Tablet columns can be 1 or 2 on MENU, STORIES or GALLERY. Only GALLERY supports mobile columns of 1 or 2. Null fields inherit the shared setting. Send the complete document, including the theme and both sets of overrides, when editing.

For example, a gallery can use three columns on desktop, two on tablet and one on mobile.

```json
{
  "appearance": {
    "columns": 3,
    "tablet": { "columns": 2 },
    "mobile": { "columns": 1, "spacing": "COMPACT" }
  }
}
```

### Section layouts

The existing content JSON accepts three additional optional fields on a block’s `appearance`. Use null or omit a field to inherit the template setting. PageBlock validates the combination against the section and design.

| Block | Allowed `variant` | Other options |
| --- | --- | --- |
| HERO on CAFE and SHOP | `IMAGE_FIRST`, `OVERLAY` | `buttonLabel` is 1–40 characters of nonblank plain text for the existing Telegram link. The destination still comes from the site’s Telegram username. |
| MENU | `SIDE_CARD` | `imageRatio` accepts `LANDSCAPE` (3:2), `SQUARE` (1:1) or `PORTRAIT` (4:5). |
| GALLERY | `MASONRY`, `CAROUSEL` | A carousel shows one photo at a time. Grid column settings remain available when switching back. |
| FOOTER | `COLUMNS` | The existing title and text fields still hold the copy. |

No database migration or new endpoint is required. Keep these fields during full-document writes. Older clients may discard them on save.
