# PhsarWeb delivery status and backlog

**Reviewed 17 December 2026** · [Team handoff](docs/HANDOFF.md) · [Architecture](docs/ARCHITECTURE.md) · [Runbook](docs/RUN.md)

This is the shared backlog for humans and AI assistants. Checked items describe verified work in this checkout. Use the [revision check](docs/HANDOFF.md#check-the-revision) to confirm what is running. Priorities are recommendations. No commercial terms or launch dates are implied.

## Verified in this checkout

- [x] P1-21 Desktop sign-in pairs public sample previews with the form from 1000px. Chromium checks cover the breakpoint, phone loading and unavailable catalog. See HANDOFF.md for release status.
- [x] P1-20 Khmer and English dashboard sign-in for owners and staff. Browser checks cover keyboard access, password visibility, loading and safe retry messages. See HANDOFF.md for isolated verification and release status.
- [x] P2-02 Compact pricing and premium identification. A searchable native picker shows one active offer and links to its detail page. Checked against 17 offers and a separate 500-offer component fixture.
- [x] P2-01 Crumb bakery ordering and Lake guesthouse services. Deployed with P2-02 in the V6 private pilot release `e4ef8f7`. See the handoff for checks. Owner decision pending on $59 setup and $5 monthly for each.
- [x] P1-10 section builder. Template-specific cards, ordering, visibility, highlights, device previews, undo and tab recovery. See the handoff for isolated verification. Cross-device draft storage and physical-device merchant feedback remain open.

- [x] Khmer-first marketplace, English switch, search, budget and category filters, package comparison, personalized demos, FAQs and inquiry form.
- [x] 17 designs in six categories, each in its own Vue package. One Nuxt runtime serves the marketplace, dashboard and storefronts. See the [design matrix](README.md#design-collection).
- [x] Setup and monthly price snapshots, manual payment verification, private approval, publication, suspension, restoration and staff activity history.
- [x] Staff dashboard with listings, customers, payments, manual renewal dates, requested domains, inbox and activity. Owners can preview and edit supported designs. Amour is staff-managed.
- [x] Logo, cover and product uploads, menu categories, ordered sections, optional stock, merchant order states and basic view counts.
- [x] Feature-based Spring Boot API, handwritten mappers, transaction tests, typed errors, paged API queries and V4 notification queue.
- [x] P1-01 customer accounts and multi-site ownership. V5 preserves original logins and adds explicit one-way linking. Isolated PostgreSQL and browser checks covered the migration, rollback, private photos, edits and order handling with an unrelated merchant excluded.
- [x] P1-02 staff directory and order paging. Synthetic browser tests cover second-page navigation, search, status filters, global metrics and returning from the editor. PostgreSQL tests cover due dates, filtered order pages and authorized detail access.
- [x] Three independent merchants used one Lotus design in an isolated test. Screens, prices, order histories and inventory stayed separate.
- [x] One pre-V4 PostgreSQL backup restored to a disposable PostgreSQL 16 instance. Verified checksum, schema version, key table counts and aggregate image bytes. Ongoing recovery operations remain open.

- [x] P1-11 visual section builder. The isolated café journey covers full-section drag in the page and outline, phone touch ordering, undo, reload, owner isolation, buyer review and the published sequence. Existing sites keep their original order until edited. See HANDOFF.md for verification and release status. Physical phone trials remain with P0-09.

- [x] P1-12 Builder V3 Phase 1. Direct plain-text editing, contextual card and section movement, a section inspector, responsive previews and grouped undo. Isolated café checks cover Khmer composition, paste, mobile recovery, cross-owner denial and saved styling on the approved storefront. See HANDOFF.md for coverage and limits. Physical device review remains open under P0-09.

- [x] P1-13 Responsive design and themes. Three reversible site presets, six illustrated section choices and independent tablet and mobile overrides. Section choices take priority over the theme. Phone product and story cards retain full width. The isolated café and premium journeys verified publication, and the preset contrast checks passed. See HANDOFF.md for test limits.

- [x] P1-19 Owner dashboard and storefront improvements. Each site has its own summary, actions and metrics. Desktop panel toggles and zoom preserve the selected device. The café journey checks hero layouts, menu cards, image ratios, gallery navigation, footer controls and edge-to-edge themed sections. See HANDOFF.md for release status.

## P0 · Before public sales

| ID | Remaining work | Completion evidence |
| --- | --- | --- |
| P0-01 | Agree the offer with the business owner | Approved setup prices, included months, next due date, hosting, domain fees, delivery window, support, revisions, suspension, cancellation and refund terms agree across both languages and checkout. |
| P0-02 | Prepare customer-facing policies and assets | Publish reviewed privacy, service, retention and refund information with a support contact. Confirm photo usage and replace sample media for real merchants. See [image inventory](docs/IMAGES.md). |
| P0-03 | Validate manual payments | Confirm receiving account, currency and KHQR image. Run an authorized controlled payment and reconcile amount, reference and buyer receipt. Document mismatches and duplicate references. A static QR has no automatic confirmation. |
| P0-04 | Verify notifications or agree a manual fallback | Test staff purchase and merchant order delivery with consenting recipients. Verify retries, duplicate handling, final failures and a dashboard follow-up procedure. Real delivery is unverified. |
| P0-05 | Prepare a public environment | Choose hosting and a public domain. Verify DNS, HTTPS, safe production configuration and rollback for the marketplace and published paths. Keep the private HTTP pilot private. |
| P0-06 | Prepare account and data operations | Establish account recovery, expiry and revocation of review links, request limits, staff permissions and tenant access policy. Review PostgreSQL isolation and verify owner boundaries across data and files. |
| P0-07 | Make recovery repeatable | Agree recovery time and data-loss targets, schedule protected off-host backups, set retention, alert on failures and rehearse a V4 restore with image retrieval and order checks. |
| P0-08 | Add operating visibility | Monitor availability, errors, disk, database capacity and queue age. Define who responds, document incident and rollback steps and test alert routing. |
| P0-09 | Validate with Cambodian merchants | Observe Khmer and English phone journeys from selection to first live edit and order. Record friction, actual support time and payment questions. Obtain pilot feedback before broader sales. |
| P0-10 | Coordinate source access | Confirm GitHub visibility and access with the owner. Distribute the reviewed revision through an authorized channel. Check remote main and CI results after an approved push. |

## P1 · Product and engineering work

| ID | Remaining work | Next deliverable |
| --- | --- | --- |
| P1-01 | Account follow-up before wider use | Keep linking limited to sites controlled by the same customer. Decide verified recovery and membership revocation with P0-06. Separate-user invitations remain deferred until consent, expiry and removal are defined. |
| P1-03 | Billing and renewals | Define plans, invoices, payment history, due reminders, grace periods and restoration. Keep historical prices and distinguish expected fees from collected payments. |
| P1-04 | Domain provisioning | Choose platform subdomain conventions and custom-domain support. Verify ownership, uniqueness, routing, DNS, TLS renewal and removal on transfer. Requested domains currently store text only. |
| P1-05 | Media management | Evaluate private object storage, quotas, deletion and retention. Add a reusable library and migration plan for existing database images with backup and access tests. |
| P1-06 | Template lifecycle | Add compatible version selection, upgrading, design switching, creation, duplication and retirement. Test old site content before changing an existing renderer. Listing controls only manage built-in designs. |
| P1-07 | Staff and customer experience | Review staff localization, translated API errors, accessibility, inquiry responses, change requests and customer order or renewal notifications. Define distinct staff roles and an audit trail for billing and listing changes. |
| P1-08 | Test and release automation | Make disposable PostgreSQL and full browser checks reproducible in approved CI. Include mobile visual comparisons, upgrade and rollback exercises, load checks and queue recovery. The existing workflow only runs a subset. |
| P1-09 | Reporting | Measure demo visits, purchase conversion, launch lead time, support effort, payments and renewals. Current site views include repeat loads. |
| P1-14 | Multiple pages | Define routes, navigation and approval for a complete website while preserving existing URLs. |
| P1-15 | Cloud drafts | Design private server-side drafts and conflict handling independent of published content. |
| P1-16 | Version history | Define retention, comparison and approval-aware restoration. |
| P1-17 | SEO and media | Plan metadata, sharing, image optimization and integration with P1-05. |
| P1-18 | AI assistance | Define consent, privacy and review requirements for suggested content before integration. |

## P2 · Evaluate after customer feedback

- [ ] Automated KHQR or Bakong reconciliation and publication with explicit approval rules.
- [ ] Booking, wedding RSVP, restaurant QR menus, Telegram Mini Apps and property listings.
- [ ] More templates, branded demos and configurable plan capabilities.
- [ ] Independent source exports, exclusive custom projects or separate application deployments if demand and support costs justify them.

## Maintaining this list

Keep IDs stable. Move completed work to the verified section with the test or release evidence. Mark external decisions as pending until someone confirms them. Update the relevant design guide, runbook and handoff in the same change. Record deployment separately from implementation.
