# SphaWeb

A Khmer-first marketplace for Cambodian small businesses. Buyers try a website, request setup and approve a private draft. Staff verify payment and publish. A café owner can update prices from a phone. A shop can accept orders. Wedding invitations are staff-managed.

**Private pilot** · [Product plan](docs/PRODUCT.md) · [Engineering guide](AGENTS.md) · [Runbook](docs/RUN.md)

The private pilot runs versioned API and UI images built from the two multi-stage Dockerfiles. See the [deployment and rollback instructions](docs/RUN.md#deploy-the-pilot).

## Open the pilot

This workspace has a private `.pilot-host` file. On a new checkout, set `SPHA_HOST` to the SSH destination. Run these commands from the repository root. Docker runs only on the isolated server project.

```sh
scripts/pilot status
scripts/pilot tunnel
```

Keep the tunnel open and visit [the marketplace](http://127.0.0.1:18761) or [the dashboard](http://127.0.0.1:18761/dashboard). If the tunnel already exists, use the links directly. Staff sign in as `staff` with the generated `STAFF_PASSWORD` in the ignored project `.env`. Keep it private.

## Walk through a sale

1. Switch between Khmer and English in the header. Try a design and choose it. The displayed USD prices are pilot proposals. Café and shop setup includes month one. The wedding package includes one year.
2. Submit the form. The address slug is the payment reference and the username for editable designs. Save the private review link. Anyone holding it can approve the draft.
3. In a separate browser profile, open the staff dashboard. For a test use a unique synthetic transaction reference. For real payments, independently confirm the transfer and amount before verifying. Never use a screenshot as proof.
4. Fill in the site content and save. Use an HTTPS image link or one of the bundled sample paths. Café and shop owners can also sign in and edit. Share the private review link with the buyer.
5. Approve the draft through that link. Refresh the staff dashboard and publish. A change before launch resets approval. Live edits publish immediately.
6. Visit `/sites/<slug>`. For a shop, submit a cart with a contact method. Refresh orders in the owner dashboard. Merchants handle their own payments.

## Scope

The pilot uses one owner per editable site, path-based websites, fixed offers, a shared application database and manual payment confirmation. KHQR displays a configured image only. Without one, the receipt promises staff follow-up. Telegram is optional. With no bot configured, alerts stay unsent and orders remain in the dashboard.

Before public sales, confirm pricing and support terms, replace sample photos with cleared assets, configure merchant details and test real integrations. Plan backups and restore tests, private file storage, approval link expiry, access policies in PostgreSQL, account recovery, abuse prevention, monitoring, pagination and HTTPS. Renewal dates are informational. Custom domains, R2 uploads, multiple staff roles, automatic payments and the remaining template catalog are future work.
