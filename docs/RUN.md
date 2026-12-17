# Running PhsarWeb

## Existing private installation

The Mac is a source checkout and SSH client. Docker belongs exclusively on the server. The ignored .pilot-host contains the SSH destination. An exported SPHA_HOST overrides it. The script always addresses ~/sphaweb-pilot and Compose project sphaweb-pilot.

- `scripts/pilot status` checks only PhsarWeb containers.
- All four services use `restart: unless-stopped`. After a reboot check that the database, API and web services are healthy and the gateway is running. A manually stopped service stays stopped. If you roll back to an older release manifest, verify that the database still has this restart policy.
- Open `http://<server-tailscale-ip>:18761/` directly. Set GATEWAY_IP in the server .env to its private Tailscale IPv4 address. No PhsarWeb process or forwarding session runs on the Mac.
- The server .env is authoritative. The initial generated credentials are also stored in the ignored local .env. Keep these files private and update both if rotating. DB_PASSWORD initializes an empty volume only. Do not change it on an existing installation without coordinating a database password change.
- KHQR_URL can point to the merchant's public HTTPS QR image. Configure TELEGRAM_BOT_TOKEN and TELEGRAM_STAFF_CHAT for staff requests. Enter the merchant's numeric Telegram chat ID in their shop settings for order alerts. Test with consenting recipients. No outbound integration is configured by default.

## Checks

Java 21 and Maven 3.9 are required for backend builds. Use Node 24 and the pnpm version in frontend/package.json. Run these checks in an isolated build environment, not on the owner’s Mac.

```sh
mvn -B -f backend/pom.xml clean verify
cd frontend
pnpm install --frozen-lockfile
node --test checks/*.test.mjs
pnpm check
pnpm build
pnpm exec playwright test
```

The UI image builds from the entire frontend workspace. Include packages, templates and checks when changing the Docker context. The manifest stage caches dependencies independently of component edits. See [Frontend workspace](FRONTEND.md) for package registration and reuse.

For the PostgreSQL tests provide TEST_POSTGRES_URL ending in /phsarweb_test and TEST_POSTGRES_PASSWORD to Maven. Use a fresh, disposable PostgreSQL 16 database named phsarweb_test with user sphaweb. Flyway creates the schema. Never point these checks at the pilot database. Database tests skip without the opt-in URL. Run the complete suite before release.

The login.spec.ts scenarios use the isolated session endpoint and intercept login responses for loading, rejection and retry checks in Khmer and English. Review the signed-out dashboard at 320px, 999px, 1000px and 1440px in both languages. Check that preview requests start only on desktop and catalog failure leaves the form usable. Use pilot.spec.ts for successful staff and owner sign-in with synthetic accounts.

Run Playwright on a dedicated test machine with Chrome and SPHA_BASE_URL set to the private gateway URL. By default the desktop/mobile demo checks and simulated order test run. Purchase, publication, shared-design and other write scenarios require STAFF_PASSWORD and PILOT_WRITE_TESTS=yes in the environment. Run them only against an isolated test pilot with no payment or bot integrations. They create synthetic pilot-* and collection-* sites and orders, including published pages. They assume test prices. Keep test-results private. The dashboard scenarios create eleven matching requests and eleven orders to exercise a second page. Check that search finds older entries, totals stay global and an unrelated owner cannot read the site detail or order page.

## Database recovery checklist

1. Before a migration, store a restricted custom-format PostgreSQL dump under the private project backup directory on the server. Use the pilot Compose database service and user sphaweb. Record the source revision and Flyway version separately. Keep the dump and checksum out of Git.
2. Verify the checksum. Restore with pg_restore and stop on errors in a disposable, isolated PostgreSQL 16 database. Never test a restore against the running pilot. Keep integrations disabled and avoid copying private records to developer machines.
3. Compare the Flyway version, row counts for sites, listings, orders, events, inquiries and images, and total image bytes. For V4 include the queue and ensure a restored test system cannot deliver messages. Exercise representative reads before treating the backup as recoverable.
4. After release verify both application image tags and health, the gateway catalog and homepage, the expected Flyway version and a signed-out dashboard. Keep the prior image pair and backup. Off-host storage, retention and scheduled restore drills are still pending.

## Deploy the pilot

After explicit deployment approval, use the private image pipeline from the repository root. A release does not push Git commits to GitHub. Keep the database backed up before changes to Flyway migrations. Expect brief downtime and session expiry when replacing application containers.

```sh
scripts/pilot status
scripts/pilot deploy
scripts/pilot status
```

Deploy requires a clean commit. The Mac streams the committed backend and frontend build contexts separately over SSH. The private Docker daemon builds missing images tagged with the full Git commit. Builds run Maven verify and Nuxt type checking. No host JDK, Maven, pnpm, local Docker daemon, Git checkout on the server or registry login is needed. Docker build caches may retain build inputs on the trusted server. Production layers contain the runtime and packaged application only.

The script copies the Compose template, Caddyfile and rollout script under releases/<commit>. The release script validates the configuration, resolves both application tags into the installed compose.yaml and preserves the project name and database. API and UI use read-only filesystems and writable temporary space. They must pass health checks before gateway replacement. The final checks request the public catalog and the server-rendered marketplace through Caddy. Secrets stay in the server .env.

**Recovery.** A failed activation attempts to restore the saved Compose and Caddy files. After two successful, distinct image releases, run `scripts/pilot rollback` to switch to the prior image pair. Keep both image tags and the release directories. The first migration also saves the old bind-mount configuration under releases/before.*. Database migrations are not reversed. Check schema compatibility before rolling back.

**New environment.** Create a dedicated private ~/sphaweb-pilot with an empty .sphaweb-pilot marker and an owner-readable .env based on .env.example. Generate separate random DB_PASSWORD and STAFF_PASSWORD values. The server needs Linux, Bash, tar, flock, curl, Docker with a working builder and recent Compose. Reserve port 18761 on the private Tailscale address and port 55432 on server loopback for the database. Use the same deploy command. Do not expose this HTTP pilot to the internet.

**Optional CI.** The [workflow](../.github/workflows/checks.yml) runs on main pushes, pull requests and manual dispatch. It builds both production images and starts a disposable Compose stack on the GitHub runner. Only a manual workflow dispatch on main with publish selected uploads verified images to GHCR. Publishing never deploys the server. The private deployment path uses its own local image tags. Never upload this repository or its history without owner approval.

## Pilot data

Flyway V4 adds notification_queue. The API worker polls every five seconds when a Telegram bot is configured. Set PHSARWEB_DELIVERY_ENABLED=false in the API environment to pause the worker. During rollback the earlier version ignores pending jobs. Check pending deliveries before reactivating V4. See [API architecture](API.md).

Flyway V3 adds 12 design listings. Upgrade API and UI together. Site JSON now supports ordered photo sections and defaults to an empty list for older sites. After customers purchase a V3 design, do not roll back to an API missing its design ID.

Flyway V2 adds the listing, inquiry, site_image and site_views tables plus the requested domain field. Include image bytes in database backup and restore checks. The browser resizes photos to a maximum 1600-pixel edge. Spring decodes and re-encodes PNG/JPEG uploads, caps images at six megapixels and 4 MB encoded, and applies a 100 MB per-site limit. A subsequent upload removes unreferenced images more than a day old. Unpublished photos require the account session or the appropriate review link. Stock is optional. Orders predating V2 have no product ID and cannot adjust inventory automatically.

The dashboard distinguishes manual renewal dates and requested domain records from billing and DNS. View counts track public site data loads in Cambodia time and do not identify visitors. Staff pricing and administrative controls are in English.

### V5 upgrade and rollback

Before release, rehearse with synthetic V4 rows including two editable sites with the same contact and a managed wedding. Compare all site rows before and after migration. Check that each editable site with a secret has exactly one original login and matching hash, and Amour has none. Include customer_account, business, business_site and owner_membership in backup and restore checks. Keep hashes private.

Keep V5 in place for an image rollback. V4 uses the preserved site secret and can only show each original site. Customers must sign in separately while on V4. The insert trigger registers purchases during rollback. Returning to V5 restores linked access. Test the exact rollback pair in isolation before release. Any future password reset must keep rollback credentials synchronized or retire V4 compatibility first.

## API map

Caddy sends /api requests to Spring and other traffic to Nuxt. The Nuxt server uses NUXT_API_BASE for SSR. The browser uses same-origin cookies. GET /api/session supplies the token for the X-CSRF-TOKEN header. Login uses form fields username and password. Refresh the token after authentication changes.

| Route | Responsibility |
| --- | --- |
| /api/public/catalog | Pilot designs, samples and prices |
| /api/staff/templates | Listing management for built-in designs |
| /api/staff/{slug}/settings | Contact details, requested domain and renewal |
| /api/staff/activity | Site event feed |
| /api/public/inquiries and /api/staff/inquiries | Contact form and staff inbox |
| /api/manage/{slug}/images and /api/public/images/{id} | Upload and authorized image delivery |
| /api/manage/{slug}/stats | Lifetime and seven-day page loads |
| /api/public/purchases | Create site request |
| /api/public/preview/{id} | Private review, with POST to /approve?version=... |
| /api/public/sites/{slug} | Published content, with POST to /orders for shops |
| /api/staff/sites | Paged summaries with query, status, scope and design matches |
| /api/staff/sites/totals | Setup, monthly and site totals across all pages |
| /api/manage/{slug}/orders/page | Paged orders with optional status and contact or ID search |
| /api/manage/memberships | POST to link another editable website |
| /api/manage/sites/{slug}/detail | Single site for staff or authorized owner |
| /api/manage/sites | Authenticated listing, PUT to /{slug} to edit |
| /api/manage/{slug}/orders | Site orders and POST actions by order ID |
| /api/staff/{slug} | Manual verification, publication, suspension and restoration |

Springdoc is disabled by default. Site and order data persist in PostgreSQL. Spring resolves owner permissions through V5 business memberships. There is no database row-level isolation yet.

### Builder checks

Run the isolated write suite with Chromium and CDP support for touch emulation. Collection tests switch preview widths, save, review and publish synthetic sites. LOTUS and STONE also exercise pointer movement, tab recovery, visibility and undo. Check that live autosave leaves the public version unchanged and hidden item requests fail. Manually verify touch scrolling, Khmer labels and keyboard focus on target devices before rollout. Confirm hidden images remain private and test legacy JSON and rollback behavior with synthetic data before deploying.

### Visual editor checks

Use an isolated browser profile with its own clipboard. Exercise caret placement, Khmer IME composition, copy and paste, cancel, grouped undo, responsive widths, product movement and mobile editing. Verify focus after saving and compare appearance on the actual approved synthetic storefront. After dragging the hero on a touch screen, immediately use the move arrows, close the drawer and tap a product name. Keep the same page throughout this sequence so a missed tap is visible. Check the heading on each editable design and keep Amour on its staff path. Test physical keyboards, phone keyboards and mobile Safari separately before release.

Run builder.spec.ts alongside the collection and pilot suites. Use an isolated café to exercise the desktop canvas, section library, outline and mobile touch drawer. Confirm a reload recovers an unsaved layout, an explicit save survives reload, a different owner cannot read or replace it, and approval followed by staff publication shows the chosen order without hidden sections. Check narrow Khmer navigation, then run the existing order and template scenarios. No Flyway change is needed. Before a release, test the prior reader against layouts in isolation. An older full-content writer can drop layout data. Keep the latest database backup and compatible images.

### Theme and responsive checks

Run the isolated builder and collection suites. Check the three palettes, return to the original, undo and change the selected section. Confirm overrides persist after approval and publication. Check 620, 621, 900 and 901 CSS pixels on the storefront. Exercise the Khmer section library at 320px and the phone theme drawer on the premium designs. Before rollout, test custom color contrast, keyboards and touch on physical phones. Rehearse downgrade with synthetic non-null theme and screen settings because older clients can discard those fields.

### Owner cards and section layouts

In the isolated café scenario check that a draft has no public link, that the approved live card opens its own site and that Khmer fits at 320px. Check both side panels, 75% zoom, image-first and overlay banners, the Telegram caption, side-by-side cards, photo ratio, gallery variants, footer title and columns. Check the live carousel controls and edge-to-edge backgrounds at 390px and 1470px. Run the linked-site, staff paging and order scenarios too. Before rollback verify older readers and writers with a synthetic document containing the new appearance fields.

### V6 catalog rollout

Recheck the migration number against all pending changes before integration. Verify the two listing prices with the owner. Rehearse the upgrade from V5 on a disposable database and check 17 listings, including CRUMB and LAKE, with matching API and UI revisions. Verify the buyer preview and owner editor before accepting purchases.

Use the tested compatibility release `cbaa986` for rollback from `e4ef8f7` and leave V6 installed. The V5 API at `18bdf33` maps every listing through `Catalog.valueOf`, including inactive listings. It cannot read either new ID. An image-only rollback to that API after V6 can break catalog reads. Before release, prepare and test a fallback that understands both IDs and preserves any purchases. Keep a verified pre-upgrade backup and reconcile later writes before considering any restore.
