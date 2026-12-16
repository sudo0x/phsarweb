# SphaWeb

A Khmer-first marketplace for Cambodian small businesses. Buyers try a website, request setup and approve a private draft. Staff verify payment and publish. A café owner can update prices from a phone. A shop can accept orders. Wedding invitations are staff-managed.

**Private pilot** · [Roadmap](ROADMAP.md) · [Product plan](docs/PRODUCT.md) · [Engineering guide](AGENTS.md) · [Runbook](docs/RUN.md)

The private pilot runs versioned API and UI images built from the two multi-stage Dockerfiles. See the [deployment and rollback instructions](docs/RUN.md#deploy-the-pilot).

## Open the pilot

Open `http://<server-tailscale-ip>:18761/` from an authorized device. Use `/dashboard` for staff and owners. All services run on the server independently of the Mac. Use `scripts/pilot status` to check this project over SSH. Staff sign in as `staff` with the generated `STAFF_PASSWORD` in the ignored project `.env`. Keep it private.

## Walk through a sale

1. Switch between Khmer and English in the header. Try a design and choose it. The displayed USD prices are pilot proposals. Café and shop setup includes month one. The wedding package includes one year.
2. Submit the form. The address slug is the payment reference and the username for editable designs. Save the private review link. Anyone holding it can approve the draft.
3. In a separate browser profile, open the staff dashboard. For a test use a unique synthetic transaction reference. For real payments, independently confirm the transfer and amount before verifying. Never use a screenshot as proof.
4. Fill in the site content and save. Upload a logo, cover or product photo from your phone. You can also use an HTTPS link for covers and products. Café and shop owners can also sign in and edit. Share the private review link with the buyer.
5. Approve the draft through that link. Refresh the staff dashboard and publish. A change before launch resets approval. Live edits publish immediately.
6. Visit `/sites/<slug>`. For a shop, submit a cart with a contact method. Refresh orders in the owner dashboard. Merchants handle their own payments.

## Dashboard guide

Staff use the dashboard sidebar to find customers and sites, check outstanding payments, record upcoming renewals, track domain requests, manage listings, review activity and respond to inquiries outside the app. Setup totals count verified requests. Monthly fees are the sum of active plans, not cash collected. The activity view shows the latest 100 site events. The inbox prioritizes open requests.

In Templates, save a design as unlisted before removing its listing. Recreate it from the existing renderer and confirm prices before listing it again. These changes preserve the terms of existing purchases.

Owners can preview unsaved changes, edit their catalog and see total and seven-day page loads. Counts include repeat visits. For a shop, leave stock blank for unlimited supply. Accepting an order deducts tracked quantities. Cancelling an accepted order restores them. Stock changes can make other edits stale, so save edits before accepting orders.

## Scope

The pilot uses one owner per editable site, path-based websites, staff-managed listings, a shared application database and manual payment confirmation. KHQR displays a configured image only. Without one, the receipt promises staff follow-up. Telegram is optional. With no bot configured, alerts stay unsent and orders remain in the dashboard.

Before public sales, confirm pricing and support terms, replace sample photos with cleared assets, configure merchant details and test real integrations. Plan backups and restore tests, private file storage, approval link expiry, access policies in PostgreSQL, account recovery, abuse prevention, monitoring, pagination and HTTPS. Renewal dates are informational. Custom domains, R2 uploads, multiple staff roles, automatic payments and the remaining template catalog are future work.
