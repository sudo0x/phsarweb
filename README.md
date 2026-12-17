# PhsarWeb

A Khmer-first marketplace for Cambodian small businesses. Buyers try a website, request setup and approve a private draft. Staff verify payment and publish. A café owner can update prices from a phone. A shop can accept orders. The original Amour invitation is staff-managed. Silk & Rose includes an owner dashboard.

**[Start here for team and AI handoff](docs/HANDOFF.md)** · [System architecture](docs/ARCHITECTURE.md)

**Private pilot** · [Roadmap](ROADMAP.md) · [Product plan](docs/PRODUCT.md) · [Engineering guide](AGENTS.md) · [Runbook](docs/RUN.md) · [API architecture](docs/API.md) · [Frontend workspace](docs/FRONTEND.md)

The private pilot runs versioned API and UI images built from the two multi-stage Dockerfiles. See the [deployment and rollback instructions](docs/RUN.md#deploy-the-pilot).

## Open the pilot

Open `http://<server-tailscale-ip>:18761/` from an authorized device. Use `/dashboard` for staff and owners. All services run on the server independently of the Mac. Use `scripts/pilot status` to check this project over SSH. Staff sign in as `staff` with the generated `STAFF_PASSWORD` in the ignored project `.env`. Keep it private.

## Walk through a sale

1. Switch between Khmer and English in the header. Try a design and choose it. The displayed USD prices are pilot proposals. Café and shop setup includes month one. The wedding package includes one year.
2. Submit the form. The address slug is the buyer’s order reference and the username for editable designs. Staff record the separate payment transaction reference after checking the transfer. Save the private review link. Anyone holding it can approve the draft.
3. In a separate browser profile, open the staff dashboard. For a test use a unique synthetic transaction reference. For real payments, independently confirm the transfer and amount before verifying. Never use a screenshot as proof.
4. Fill in the site content and save. Upload a logo, cover or product photo from your phone. You can also use an HTTPS link for covers and products. All owners except Amour customers can sign in and edit. Share the private review link with the buyer.
5. Approve the draft through that link. Refresh the staff dashboard and publish. A change before launch resets approval. Live edits publish immediately.
6. Visit `/sites/<slug>`. For a shop, submit a cart with a contact method. Refresh orders in the owner dashboard. Merchants handle their own payments.

## Design collection

Search **ព្រីមៀម** or **Premium** in Website templates. The badge on a card and its detail page identifies a premium layout. It does not add a surcharge. **Pricing & hosting** has a separate search by name, category or payment type. Select a template to see its current setup fee, monthly charge starting in month two or one-time fee with a year of hosting. Open **View details** to continue.

The 17 listings use six categories. Try each at `/demo/<ID>`. New purchases start with the design's cover and colors. Sample products, prices, projects and schedules are never copied to customer sites.

| Category | Designs and IDs | Owner features |
| --- | --- | --- |
| Restaurants | Lotus (LOTUS), Kroch! (KROCH), Banyan (GARDEN), Crumb (CRUMB) | Menu, categories, order queue, optional stock |
| Cafés | Moka Café (CAFE), Batch 07 (DRIP), Sugarcloud (CLOUD) | Menu, prices, photos, availability |
| Fashion | Forma Studio (SHOP), Élan (NOIR), Offbeat (DROP) | Catalog, cart, order queue, optional stock |
| Weddings | Amour (WEDDING), Silk & Rose (SILK) | Amour uses staff setup. Silk & Rose owners can edit and reorder a photo schedule. |
| Company | Atelier 38 (STONE), Relay (PULSE), Lake (LAKE) | Project or service sections, captions, contact details |
| Portfolio | Soriya (LENS), Vann Studio (INK) | Reorderable work, photo viewer and descriptions |

Open **Edit website** on a verified draft, approved or live site. Select a section in the center of the page or in the outline on the left. Edit its fields on the right. On a phone, tap the page or use **Sections** and **Edit** at the bottom. Tap **Done** to close the drawer.

Drag the dotted handle on the page or in the outline to move a whole section, including the hero and menu. You can also use the outline arrows. Choose **Add section** for About us, Gallery, Review, Contact, Map or Footer. Optional sections can be duplicated, hidden and removed. The map opens the shared address in Google Maps. Each gallery can contain eight photos and a page can have 24 sections in total.

Select **Products / Menu** to add up to 100 items, or **Showcase** to edit up to 32 schedule, service or portfolio cards. **Arrange cards** shortens the list for reordering within that section. Duplicate, remove, hide or highlight cards. Hiding a product prevents new orders and acceptance of pending orders for that item. Amour stays staff-managed with its fixed invitation layout.

Tap the site name, an item name or other editable text to type directly on the page. **Done** accepts the edit. **Cancel** or Escape restores the previous text. Enter finishes a single line. Use Ctrl or Command with Enter for longer text. Select a photo or finish editing a card to move it using the floating handle or arrows. Cards stay within their own section. Use **Content** for prices, uploads and other details. **Style** and **Layout** apply to the section. **Reset section design** clears the section's custom settings across all screens.

Choose **Theme** to preview Forest, Clay or Indigo across the site. **Original template** removes the theme and keeps your individual section edits. The presets pair colors and typefaces while premium banners retain their own brand colors. Check the contrast of any custom text colors after changing themes.

In **Layout**, choose Tablet or Mobile to change only that screen's alignment, text size, spacing or supported columns. A dot marks a screen with custom settings. Choose **Inherit** to clear one setting or **Reset this screen** to restore shared settings. Desktop shows the shared defaults.

Pick a section and open **Layout** to choose a design. Classic café and shop owners can put the image first or place text over the photo. When a Telegram username is set, customize the button label in **Content**. Menus support side-by-side cards and three photo ratios. Gallery options include grid, masonry and a swipeable carousel. Choose **Columns** to split the footer into groups.

Use **Add section** to browse six illustrated choices. A new gallery starts with the cover photo. Replace it or add more photos in **Content**. New footers start with the website name. To replace an existing “Footer” heading, select **Footer**, open **Content** and choose **Use website name**.

Switch between **Mobile**, **Tablet** and **Desktop** while editing. On a computer, toggle **Sections** or **Inspector** to make more room. **Fit** and 50–125% zoom change only your editor view. **Preview** hides the editing controls and enables simulated storefront interactions. Undo and redo cover the current editor session. An autosaved copy can survive a reload in the same browser tab. Signing out clears these copies. A server version change prevents restoring an older copy. Save explicitly before changing devices, closing the tab or processing orders. **Save draft** updates the buyer review and resets any approval. **Save live changes** updates a live website immediately.

For Crumb and Lake, the first line of Description appears on the cover. Crumb uses the remaining lines for the bakery story. Highlight visible products to populate Baker’s picks. The basket shows line totals and respects available stock.

Lake uses each additional description line for one amenity. Use photo sections for rooms and activities. Guests prepare a dated inquiry for the host. Live sites with Telegram offer a draft link, otherwise guests can copy the text. No message is sent automatically and the website does not check availability or reserve rooms.

Both use Khmer sample content and existing [demo photos](docs/IMAGES.md). Replace the sample cover with merchant photography before publication. The V6 setup price of $59 and monthly fee of $5 for each design await owner review.

## Dashboard guide

On the dashboard, sign in with your original website slug (for example, `lotus-cafe`) and the password you chose when requesting the website. Staff use their assigned username. The eye button shows or hides the password.

Use the account pill to return to the dashboard and Sign out beside it to end the session. On phones the pill shows only the user icon. Use the refresh icon next to the page heading to reload the current view. Owners land on My websites. Each site card groups its cover, status, plan, renewal date, contact, actions and statistics. View website appears only for a live site. Use Link another website beside the heading to open the ownership form.

Staff can search and filter websites across pages of ten. Overview lists pending requests, drafts, approvals and renewals due by today in Cambodia. Its totals always cover the entire directory. Use Websites to search all sites. Open a result to edit it and choose All results to return to the same page.

In a shop’s Orders tab, search by contact or order ID and filter by status. Previous and Next move through ten orders at a time. Each shop keeps its own filters while you stay on the dashboard.

To manage two editable websites together, sign in with the account you want to use for both. Choose **Link another website** and enter the other website’s original username and password. Only link websites you own. The signed-in account gets ongoing management access, including orders and private drafts. Both original logins still work. The other login gains no access to your first site. There is no self-service unlink or recovery yet.

Staff use the dashboard sidebar to find customers and sites, check outstanding payments, record upcoming renewals, track domain requests, manage listings, review activity and respond to inquiries outside the app. Setup totals count verified requests. Monthly fees are the sum of active plans, not cash collected. The activity view shows the latest 100 site events. The inbox prioritizes open requests.

In Templates, save a design as unlisted before removing its listing. Recreate it from the existing renderer and confirm prices before listing it again. These changes preserve the terms of existing purchases.

Owners can preview unsaved changes, edit their catalog and see total and seven-day page loads. Counts include repeat visits. For a shop, leave stock blank for unlimited supply. Accepting an order deducts tracked quantities. Cancelling an accepted order restores them. Stock changes can make other edits stale, so save edits before accepting orders.

## Scope

The pilot uses customer accounts with explicit business memberships, path-based websites, staff-managed listings, a shared application database and manual payment confirmation. KHQR displays a configured image only. Without one, the receipt promises staff follow-up. Telegram is optional. With no bot configured, alerts stay unsent and orders remain in the dashboard.

Before public sales, confirm pricing and support terms, replace sample photos with cleared assets, configure merchant details and test real integrations. Plan backups and restore tests, private file storage, approval link expiry, access policies in PostgreSQL, account recovery, abuse prevention, monitoring and HTTPS. Renewal dates are informational. Custom domains, R2 uploads, multiple staff roles, automatic payments and further catalog expansion are future work.
