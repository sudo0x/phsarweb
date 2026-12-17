# PhsarWeb frontend

The pnpm workspace in `frontend/` builds one Nuxt application and one UI image. Each design is a private source package. Customers using the same design share its code and have independent site records in PostgreSQL. A content edit takes effect through the API. A template code change ships in a UI release and affects every site using that design.

## Boundaries

| Location | Responsibility |
| --- | --- |
| `app/pages` | Marketplace, purchase, dashboard, demo, review and public routes |
| `app/designs.ts` | Ordered registry of package manifests. Design IDs are the API keys. |
| `app/components/DesignStage.vue` | Load the selected Vue component on demand and pass translated copy and content |
| `app/components/Storefront.vue` | Shared site layout, preview photo URLs, product filters, checkout and demo behavior |
| `packages/template-core` | Manifest and TemplateProps contracts |
| `packages/types` | Shared data types. The app binds design parameters to the registry keys. |
| `packages/ui` | Stage frame, navigation action and classic banner |
| `packages/commerce` | Cart quantities, totals and stock limits scoped to each storefront |
| `packages/api-client` | Session-aware mutation helper with injected request function |
| `packages/i18n` | Khmer and English translation helper. Nuxt owns the locale cookie. |
| `templates/<category>/<name>` | Package metadata, manifest, Vue component and theme CSS |

## Adding a template

1. Choose an immutable design ID. Extend Catalog and DesignSamples in the API and add a Flyway listing migration. Preserve existing IDs and customer price snapshots.
2. Use `templates/restaurant/lotus` as a worked example. Create a sibling folder with a unique private package name. Set its version in package.json. Export the manifest from index.ts with a literal ID, display name, category, layout, editor mode, order support and a dynamic import of Template.vue.
3. Use TemplateProps. The component receives content as `c`, a `compact` flag for marketplace cards and a translation function `t`. Import shared helpers explicitly. Keep the component independent of Nuxt routes, cookies, HTTP calls and customer IDs. Scope selectors in theme.css to the design class. Use StageFrame for a premium hero or ClassicBanner for the shared classic layout.
4. Add the workspace dependency to frontend/package.json and import the manifest in app/designs.ts under the matching API key. Update pnpm-lock.yaml with the pinned pnpm version in an isolated server workspace. The backend controls prices, availability, ownership and allowed operations.
5. Run the checks in RUN.md. Test the marketplace card, mobile and desktop demo, owner editor, review and published site. Verify that an order in a demo stays local. Add design-specific behavior to the browser tests and update the README design table.

The version in package.json tracks source changes. Sites currently use the installed renderer for their design ID. For a breaking redesign, keep the old ID available and add a new one or explicitly migrate and test existing content.

## Premium layout and pricing

PremiumLabel and marketplace search use the manifest layout. PricingPicker receives the full active catalog independently of marketplace filters. Keep prices, terms and the destination tied to the same selected offer. Zero monthly means one year included. See tests/premium.spec.ts for price, search, layout and interaction coverage.

Crumb and Lake use an optional manifest ending component at the end of the core menu or showcase block, keeping Builder V2 footers independent. Storefront passes visible content with review-aware image URLs and a preview flag. Keep external inquiry actions out of draft previews. Crumb opts into the basket shortcut and featured filter while order validation and checkout stay shared. Both designs reserve the first description line for the hero. Remaining lines supply the bakery story or individual guesthouse amenities. Empty optional content omits the corresponding navigation link.

## Multiple customers using one design

Each purchase creates a distinct site ID and slug. A customer visiting `/sites/lotus-kitchen` loads the published record from `/api/public/sites/lotus-kitchen`. The returned design ID selects the Vue component. The site content supplies the text, brand color, images and menu. The storefront page keys fetched data and cart state by site. Demo keys are separate.

The API looks up a shop by slug and stores each order with the corresponding site ID. Prices come from that site's products. Previously ordered lines retain their price snapshot when a merchant edits the menu. Acceptance updates tracked inventory for that site. The shared-design browser test covers three Lotus merchants using the same product ID with different prices and stock.

## Reuse

A second Vue application can consume a workspace template by importing its manifest, loading its component and supplying TemplateProps. Include its workspace dependencies, fonts, shared application styles and referenced public images. Standalone export and separate customer builds are outside the current deployment model. Keep the shared runtime until the marketplace, dashboard or storefront requires an independent release cycle.

## Dashboard sign-in

At 1000 CSS pixels and above, the signed-out dashboard pairs the form with SigninShowcase. It uses MiniSite with public café and invitation samples, falling back to available offers. The previews are decorative and inert. Opening the dashboard below 1000px skips the showcase and its catalog request. Keep session loading and sign-in independent of catalog availability.

The signed-out dashboard reads the named username and current-password fields at submission so browser autofill works without input events. Trim only the username. Keep the reveal control separate from Submit and mask the password on submission. Use the session store for login and show translated, account-neutral errors. A later site refresh failure belongs to the signed-in dashboard.

## Linking websites

The owner dashboard places the LinkWebsite disclosure beside the heading. SiteOverview shows saved metadata, status, actions and per-site statistics. Refresh reloads view counts even if the content version is unchanged. Unavailable counts show a dash. The editor keeps unsaved tab changes separate from the card. It reads the account from the session store, uses mutate for proof of ownership and clears the other password after submission. Refresh the authorized list after linking. Each editor continues to use its own site ID, version and slug. The shared-design test exercises linking after checking three independent storefronts.

## Dashboard paging

StaffDesk fetches ten directory summaries per page and loads the full management record when staff select a result. The staff totals request is independent of search. Design names come from the frontend registry, which passes matching IDs to the directory. The owner website list still returns all directly authorized records.

OrderList loads when a live shop opens Orders or when displaying a suspended shop. The dashboard keeps per-shop filters in memory across editor remounts and clears them on account changes. StaffDesk and OrderList share usePagedList and PageControls. Search waits 250 ms after typing, cancels outdated requests and resets to page one. A now-empty final page falls back to the preceding page.

## Editing a website

SiteManager launches VisualBuilder for one authorized site at a time. A native dialog hosts the outline, live BuilderPreview and selected properties. Below 940 CSS pixels the side panels become bottom drawers. The canvas renders Storefront in demo mode at 390, 768 or 1280 CSS pixels. Editing intercepts storefront clicks to select content. Preview enables storefront interactions and keeps orders local.

Annotate editable text and images with data-field from app/utils/canvas.ts. Identify visible cards with data-entry. Map those indexes back to full owner data before writing, including when earlier cards are hidden. Keep template copy, navigation, currency formatting and order actions outside inline text bindings. For split descriptions such as Crumb and Lake the editor exposes the full field.

BuilderPreview mounts InlineText and CanvasTools in the iframe document. A native textarea supports browser selection, Khmer composition and plain-text paste. A session groups changes into one undo step. The inspector remains available for all structured values, including empty fields. SectionInspector emits bounded appearance changes. The shared section-design.css applies overrides to Storefront in all modes. Keep template defaults intact when no override is present. Check preview scaling and keyboard access when changing floating controls.

usePageBlocks derives the existing layout from template capabilities when content.layout is absent. The first layout change materializes ordered blocks with stable IDs. PageGrip uses the owning document for pointer capture and edge scrolling inside the frame or panels. Prevent the native touch gesture only on the grip so a drag cannot consume the next tap. Leave surrounding content scrollable. Both the outline and canvas use the same move operation. BuilderList reuses the grip for nested product or photo cards. Preserve item IDs on moves and create new ones on duplication. SectionEditor supplies the design-specific fields. PageContent renders additional sections with escaped text, shared contact fields and image URLs mapped by Storefront. The map is an outbound location link. Reviews are editor-entered quotes.

Classic storefront galleries use the menu’s centered width, responsive heading size and section padding. Adjacent menu and gallery sections share one vertical gap in preview and public rendering. Keep the desktop and phone geometry checks in builder.spec.ts when changing these styles. Premium templates retain their own spacing.

useBuilder keeps 50 undo snapshots in memory and saves content in sessionStorage scoped by signed-in username and site ID. Restoration requires matching design and site version. Never store session tokens, order records or staff settings there. Treat tab storage as private device data. It is readable by scripts on the same origin. A successful save clears the tab copy. Sign-out clears all builder copies in that tab. Quota or storage errors surface in the editor. Reload clears undo history.

## Builder V3 themes and screen controls

ThemeChooser sets the site-wide preset. The theme tokens in siteThemes.ts apply to shared surfaces, headings, corners and editable type. Keep original hero artwork, individual overrides and the saved brand color intact. A specific section face or ink wins over theme styling. Owners can clear a custom ink without clearing the rest of the design.

DeviceSettings and the preview toolbar share the screen definitions in usePageBlocks. Storefront binds fixed data attributes and section-design.css applies screen-specific rules after the shared rules. Mobile applies through 620px, tablet above 620px through 900px, and desktop above 900px. The two narrower screens inherit independently. Tablet grids allow up to two columns. Phone gallery grids allow two while product and story cards retain their readable phone layout.

SectionLibrary uses the six existing optional block kinds. Its thumbnails are illustrations. The editor and storefront use the same content renderer for the actual preview. Changing the theme or screen settings uses the existing undo, tab recovery and explicit save flow.

## Section layouts and canvas controls

On desktop, VisualBuilder can hide either side panel. Selecting an inspector action reopens the inspector. BuilderPreview scales the iframe inside a scrollable viewport so a fixed zoom preserves the device’s CSS width. Preview and mobile drawers always use Fit. These preferences stay in the open editor and never enter site content.

SectionInspector exposes layout variants for supported sections. The classic banner reads its Telegram label from the hero appearance. Storefront binds the selected variant and menu ratio to the same renderer in the iframe, preview, review and public site. PageContent renders the gallery as a grid, multicolumn masonry or a horizontal scroll-snap carousel with manual controls. Carousel navigation is available in preview and on the storefront. New footers use the site name as a starting title. Existing headings change only on an explicit edit.

Classic menu, gallery and footer backgrounds run edge to edge. Their horizontal padding aligns content to the shared 1180px maximum. The classic menu uses a featured badge, and the preset palette controls active category buttons. Premium templates retain their own banner artwork.
