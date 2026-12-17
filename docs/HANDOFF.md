# PhsarWeb team and AI handoff

**Reviewed 17 December 2026** · Start here when taking over a task.

PhsarWeb is a Khmer-first hosted website marketplace for Cambodian businesses. The immediate goal is to help a merchant launch and maintain a website on a phone. The private pilot still needs commercial and operational validation before public sales.

## Check the revision

P1-21 desktop sign-in previews are local in `4e39e4e`, pending publication and deployment. Five frontend checks, type checking and production build passed on the isolated server. All 12 focused login, header and pilot tests and two visual scenarios passed with synthetic data. Reviewed Khmer and English at 320px, 1000px and 1440px. Automated coverage includes 999px and catalog failure. Skipped the broader browser suite, Maven and physical devices.

P1-20 sign-in shipped in `64b0030`. Both pilot images and the public `codex/builder-v3` branch are at that revision. GitHub main remains `83bed3b`. The prior image pair `9061205` is available for rollback. The pre-release dump passed archive listing and checksum checks. V6 remained installed and read-only checks passed in both languages at 320px and 1440px.

The isolated server run used disposable PostgreSQL and synthetic accounts. Five frontend checks, type checking and production build passed. All 49 repository Chromium tests passed, including staff and owner sign-in. Login failure tests intercepted responses and simulated autofill without input events. Visual review covered Khmer and English at 320px and 1440px. After adjusting Khmer help wrapping, 11 focused browser tests and both visual checks passed again. No Maven rerun, physical device, third-party password manager or independent Khmer review. No external notifications or real payments.

Both private pilot images previously ran P1-19 at `9061205` from `codex/builder-v3`. The previous image pair `2c47a48` is retained. Local main remains `64eff18` and GitHub main remained `83bed3b`. No push occurred. This release note is a separate local documentation change.

The restricted backup passed checksum verification and a full restore to a disposable PostgreSQL 16 database. Record counts and image byte totals matched. The site and ownership digests matched before and after deployment. Flyway remained at V6. Both running image tags and labels matched the release. The database, API and UI were healthy and the gateway was running on the configured private interface. All four restart policies were verified.

The marketplace, dashboard and catalog returned 200 with 17 offers. Four read-only Chromium checks passed at 1440px in English and 375px in Khmer. They covered signed-out access and a synthetic browser session with a café fixture for the site card, desktop panel controls, zoom, side-by-side layout, mobile drawer, themed filters and full-width sections. No pilot login, live save or order was submitted.

The dashboard card is in `9ecaefa`, the validated appearance fields are in `2eee005` and the editor and shared storefront are in `d4838ad`.

The new fields are optional in V6 site JSON. No saved content was rewritten. New footers start with the site name. For a legacy heading such as “Footer”, select the section and use **Content → Use website name**. A live save still publishes immediately. Check downgrade behavior with the new fields before using older images.

QA used the private project's isolated stack, offline cached build dependencies, temporary PostgreSQL 16 and synthetic accounts. The production UI build included the frozen pnpm install, five package checks and strict Nuxt type checking. The Java suite passed 26 tests. All 46 Chromium scenarios passed with no skips, including site linking, order handling, owner isolation, layout persistence and gallery navigation after a menu filter change. Changed source and test files matched the isolated build inputs. A separate visual fixture used dashboard navigation so the browser could intercept the synthetic site request. Reviewed the dashboard and café in English at 1440px and Khmer at 375px, plus the desktop editor. Physical phones, mobile Safari and rollback with these fields remain untested.

### Builder V3 Phase 2 pilot

Both private pilot images now run `2c47a48` from `codex/builder-v3`, including P1-12 and P1-13. The previous pair is `14e80e9`. Backend commit `293debf` and frontend commit `d1ef8e0` extend the V6 content JSON without a schema migration. Local main remains `64eff18` and GitHub main remains `83bed3b`. No push occurred. This release note is a separate local documentation commit.

The pre-release backup passed checksum and archive checks. The site row digest matched after release, V6 remained in place and all services were up. The gateway returned 200 for the marketplace, dashboard and catalog. Chromium confirmed 17 pricing options and signed-out access in English at 1280px and Khmer at 390px. With a synthetic browser session and café fixture, the deployed UI passed inline editing, Forest theme selection, mobile alignment and six section previews. No pilot writes or real account saves were exercised. Check downgrade compatibility before using the older image pair with customized V3 sites.

The final isolated run passed 25 Java tests with disposable PostgreSQL 16, five frontend package checks including palette contrast, Nuxt type checking, the production build and 46 Chromium tests with no skips. The café test checks theme changes, undo, resets, tablet and mobile overrides, the Khmer library at 320px, and the approved storefront at the breakpoint boundaries. All 14 premium owner journeys select and publish a theme. The first browser run waited for a toolbar already dismissed by switching preview width. Closing it before changing widths fixed the test. These are synthetic checks. Physical phones, mobile Safari, merchant feedback, arbitrary custom color combinations and rollback with Phase 2 content remain unverified.

Next on the builder roadmap is P1-14. Preserve site-wide themes and section overrides when adding page routing and approval.

### Builder V3 Phase 1

Builder V3 Phase 1 is local on `codex/builder-v3`, branched from the deployed 17-design gallery commit `14e80e9`. Both pilot image tags still point to that release. GitHub main is `83bed3b` and local main is `64eff18`. Local main lacks the premium collection. Keep V6 and the gallery branch ancestry. No deployment or push for V3.

Local commits `90798be`, `1b0bfb7` and `3fcede0` cover validation, workspace and browser tests. Isolated PostgreSQL 16 ran 23 Java tests. Four frontend checks, strict Nuxt type checking, the production build and 46 isolated Chromium tests passed with no skips. The 14 premium owner journeys verify an inline heading edit after synthetic publication. Classic Shop covers Escape cancellation, upload and ordering. Amour stays staff-managed. Classic Café covers Khmer IME and paste, the three preview widths, desktop drag, keyboard movement, phone gestures, recovery, save, cross-owner denial and approved storefront order and styling. Desktop and phone screenshots were reviewed.

A separate gesture check exposed a missed tap after dragging. Chromium recorded pointer and touch events without a click. Commit `17e11ba` prevents the native gesture only on the grip. The café regression now uses an eight-step drag, taps both move buttons, closes the drawer and edits an item without a reload between gestures. This passed in the full suite and three consecutive isolated repeats.

Inline editing, contextual moves and section appearance share the existing storefront. Inspect the desktop and phone workflows in builder.spec.ts. Trial on a physical phone before release, especially Khmer composition, virtual keyboard scrolling and mobile Safari. Tab recovery stays private to the current tab. Explicit saves on a live site remain immediately public. Before any authorized rollout, check older readers and full-content writers against synthetic appearance overrides.

### Gallery release

The latest 17 December pilot images are `14e80e9` on `codex/gallery-release`, based on the 17-design premium release. Previous images are `e4ef8f7`. Local main has the same gallery fix at `4bb5d88` but lacks the premium designs. Keep V6 and use a compatible release branch for future deployments. GitHub main remained at `83bed3b`.

The 17-design isolation run passed four frontend checks, type checking, production build and 46 browser tests, including café gallery alignment at 390 and 1470 pixels. A verified backup preceded deployment. Site digests matched, membership checks passed and the homepage, 17 offers and signed-out dashboard loaded. On the deployed UI a synthetic café preview had matching menu and gallery edges with a 32px gap at 390px and 48px at 1280px. No pilot content writes or physical phone tests.

### Premium release

On 17 December the private pilot API and UI moved to `e4ef8f7` on codex/premium-release, based on local main `960ed9d` with Builder V2. GitHub main stayed at `83bed3b`. No push or merge occurred. The compatible fallback is `cbaa986`. Keep V6 installed. Older images including `18bdf33` cannot read the new IDs.

The release combined Crumb, Lake, premium search and badges and compact pricing with movable builder sections. The shared footer remains independently movable. Both new offers use $59 setup and $5 monthly from month two. Isolated checks passed 22 Java tests on PostgreSQL 16, four frontend checks, Nuxt type checking and build, and 46 Chromium tests. The synthetic upgrade and fallback read 15, 17 and 17 listings respectively.

Both pre-release archives passed checksum and archive checks. Product content and version changed during the first build. The second backup captured those changes and site row digests matched across V6. Both deployed tags, Flyway V6, 17 active offers, 390 and 1280 pixel marketplace, pricing, premium badges, Crumb and Lake demos and signed-out dashboard passed. Only read-only checks ran against the pilot. Orders, owner changes and publication were tested in isolation. No physical device or external notification test.

### Earlier visual builder release

On 17 December both private pilot images moved to `18bdf33` (P1-11). The previous image pair is `901fbbb`. GitHub main remained at `83bed3b`. No push occurred. The handoff update is a separate local documentation change.

The pre-release archive passed checksum and archive checks. Site row digests matched before and after deployment. V5 and original account membership checks passed. The API, web app and database were healthy. The homepage, 15 catalog entries and signed-out dashboard passed. Chromium exercised the deployed editor with mocked café data at 390 and 1280 pixels, including menu selection and adding a section. No pilot edits or orders were submitted. Older readers and writers may lose custom layouts, so check compatibility before rollback.

Check from the repository root on an authorized checkout. The last command requires the owner's configured pilot access.

```sh
git status -sb
git log -5 --oneline
git ls-remote origin refs/heads/main
scripts/pilot status
```

Compare the local commit, GitHub main and the two running image tags. If they differ, identify the source revision before giving advice. Do not overwrite local work or assume a GitHub checkout matches the server. A documentation-only release has its own image tags. Check `git diff <application-revision>..HEAD -- backend frontend compose.yaml Caddyfile scripts` to identify runtime changes.

## Reading order

1. [AGENTS.md](../AGENTS.md) defines the workspace and shared-server boundaries. Follow it regardless of the AI tool.
2. [README](../README.md) explains the product, design IDs and a sale. [ROADMAP](../ROADMAP.md) is the authoritative work list. The [original brief](PRODUCT.md) contains proposals.
3. [System architecture](ARCHITECTURE.md) traces requests, data ownership, publication and orders. [API](API.md) and [frontend](FRONTEND.md) explain implementation details.
4. [Runbook](RUN.md) covers tests, release and recovery. [Image inventory](IMAGES.md) identifies sample assets.

## First tasks to consider

- **Operations and business** — Start with P0 in the roadmap. Arrange a controlled merchant trial, confirm the commercial offer, and assign owners for payments, support, recovery and service monitoring.
- **Backend and product** — P1-01 now supports direct owner memberships. Editable purchases register an account and business. Customers who control two original logins can link one site to the other account. Staff-managed Amour remains separate. Do not infer ownership from contacts. Before wider use address P0-06, especially request limits, recovery, access review and removal. No invitations or self-service unlinking yet.
- **Frontend** — P1-02 connects the staff directory and merchant orders to paged queries. Preserve independent totals, server filters and membership checks on detail reads. P1-07 covers broader staff localization and accessibility.
- **Template team** — Follow the [template guide](FRONTEND.md#adding-a-template). Reuse shared commerce and editor contracts. Check backward compatibility before updating a design used by existing merchants.

## P1-11 visual builder handoff

Builder V2 is deployed on the private pilot. Open Edit website on a verified site to launch the new full-screen editor. The hero and menu or showcase are movable and required. Optional sections include About us, Gallery, Review, Contact, Map and Footer. A map links to the shared location and reviews are supplied by the editor. Amour's layout remains fixed. See FRONTEND.md for the canvas and API.md for the ordered layout.

This checkout uses the 15-design baseline. Concurrent premium templates and their V6 migration remain on a separate branch. P1-11 adds no migration. Retest the combined registry after integration. Older writers do not preserve customized layouts, so rehearse a rollback before releasing.

Isolated P1-11 checks passed with 22 Java tests on disposable PostgreSQL 16, four package checks, Nuxt type checking, a production build and 38 Chromium scenarios. No tests were skipped in those runs. The café scenario dragged the hero in the actual canvas and gallery in the outline, reordered by emulated touch and buttons, checked Khmer at 320px, restored tab edits, saved, reloaded, tested another owner's denied read and write, and verified the reviewed sequence on a synthetic live page. Staff editor entry, order handling, scoped gallery uploads and stock updates are also covered. Physical devices, real payments, external notifications, prior-image rollback and pilot deployment were excluded.

## P1-10 historical builder handoff

The previous editor arranged existing section and catalog cards within template limits. The hero, contact and commerce areas keep their template positions. Amour remains staff-managed. The existing site PUT is the sole content save. Tab recovery requires the same signed-in account, site, design and server version. A changed version blocks recovery, including after inventory changes. Unsaved image uploads can expire after a day. Decide whether to fund durable cross-device drafts after phone trials.

Verification used a separate project QA directory, cached offline build dependencies, disposable PostgreSQL 16 and a synthetic Chromium pilot with integrations disabled. No physical phone review, independent Khmer usability review, or legacy image rollback with hidden entries was performed. See RUN.md before release.

## Evidence from the P1-10 isolated review

| Check | Observed result | Scope |
| --- | --- | --- |
| Java and PostgreSQL | 20 passed | Includes V5, membership, approval, hidden section images, inventory and isolation on disposable PostgreSQL |
| Frontend package checks | 4 passed | Registry, isolated carts, request helper and locale switching |
| Production UI | Type checking and build passed | One Nuxt runtime, 15 template packages and six shared packages |
| Browser suite | 37 passed | All 15 designs across the suite, phone and desktop previews, LOTUS and STONE mouse and emulated touch drags, undo, recovery, hidden cart rejection, linked-site access, paging and order acceptance |
| Earlier V4 visual review | 15 designs and marketplace at 1280px and 375px | Matching page heights, with some pixel differences. Header checks also cover 320px. |
| Earlier recovery exercise | Pre-V4 backup restored in isolation | Sample checks on restored data. A scheduled off-host backup system remains open. |

The V5 rehearsal compared synthetic site rows and password hashes across the migration. A separate disposable run started the `83bed3b` API, upgraded to V5, linked a second site, returned to the old API and registered another site. On V5 again, the original memberships and the new login worked. The old API shows each original site separately. Keep V5 installed on rollback. See [the runbook](RUN.md#v5-upgrade-and-rollback).

These checks did not involve real money, external Telegram delivery, production traffic or independent merchant feedback. A default test run skips database or write scenarios when their opt-in settings are missing. Report skips separately.

## Working agreement

- Use local Git and source editing on the owner's Mac. Run services, builds and browser tests in the project’s isolated server environment. Never touch other projects, volumes or networks. Never run Docker cleanup or prune commands on the shared host.
- Keep the Java base package, Compose project, pilot directory, image and database names unchanged. Use handwritten Java mappers. Keep one shared Nuxt runtime and a separate package per design.
- Never put credentials, private links, real customer data, dumps, logs or test artifacts in commits or AI prompts. Use synthetic examples. Keep the test database disposable and external integrations disabled.
- Finish each task by recording the change, tests and skips, unanswered decisions, commit, publication status and deployed image revision. Update the roadmap and affected guides. Request separate authorization for deployment and external publication.

## Starter prompt for another AI

> Work on PhsarWeb. Read AGENTS.md and docs/HANDOFF.md first, then the roadmap, README, product brief, runbook and relevant architecture guides. Check the working tree and revision before editing. State which roadmap item you are addressing and what will prove it works. Preserve existing customer data, paths and API compatibility. Respect the shared-server boundary. Use disposable fixtures for write tests. Update the guides and report actual test results and remaining work. Do not push or deploy without explicit authorization.
