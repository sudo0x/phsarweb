# PhsarWeb engineering instructions

Read ROADMAP.md, README.md, docs/PRODUCT.md and docs/RUN.md first. The product brief includes future work. Check the working tree and current tests before assuming a feature exists.

## Environment boundary

- Never start, stop or use Docker on the owner's Mac. Do not change this convention without their explicit direction.
- The SSH host also runs the owner's employer projects. Use the private SPHA_HOST setting. Work exclusively in ~/sphaweb-pilot with Compose project sphaweb-pilot. Only the new PhsarWeb resources belong to this project. Never use company services, credentials, volumes, networks, databases, ports or configuration. Avoid host-wide commands, cleanup, pruning and global package installs.
- Use scripts/pilot status for routine work. Deploy only when requested. Run PhsarWeb services exclusively on the server. Never create a PhsarWeb listener, SSH tunnel, worker, or startup task on the Mac. Bind the gateway only to the server Tailscale address set in GATEWAY_IP. Leave other projects alone. Keep .env, private links, test output and access details out of Git and chat.
- Preserve user edits. Never commit generated output or push changes without authorization. Use focused commits such as feat, fix, docs or test.

## Architecture and invariants

- Java 21, Maven, Spring Boot, Spring Security sessions and CSRF, Hibernate, Flyway, PostgreSQL 16. Nuxt 4, Vue, strict TypeScript, Pinia, Nuxt UI and Tailwind. Caddy and Compose on the remote host. Keep this one application per layer while the pilot is small.
- Catalog.java defines design IDs, capabilities and default USD prices. DesignSamples supplies the expanded collection. The listing table is authoritative for active offers. Operations handles staff settings, listings, inquiries and view counts. Images checks ownership, normalizes uploads and gates reads. Inventory adjusts quantities when shop orders change state. Site stores the purchased terms, lifecycle, optimistic version and validated JSON content. SiteAccess owns access and version checks. SiteController handles site requests and staff transitions. ShopOrder and OrderController handle merchant orders only. Add Flyway migrations, never rewrite applied SQL.
- Use site-scoped reads and writes. Derive access from the authenticated principal. Validate all product references, availability and prices against the current server-side site. Never serialize persistence entities. Only LIVE sites are public. Treat review UUIDs as private capabilities. Keep demo orders client-only.
- Staff verify a unique payment reference before DRAFT. Require buyer APPROVED before LIVE. Record lifecycle events. Do not let alerts determine whether an order persists. Preserve historical price snapshots.
- Vue pages compose the marketplace and flows. Keep typed contracts in app/types.ts, translated user copy in useMarket or t(khmer,english), and signed-in identity in the session store. Use mutate for session-aware writes. Make mobile and Khmer the default experience.
- To add a design, extend Catalog and DesignSamples, register pricing through a new Flyway migration and update frontend/app/designs.ts. The Design type derives from that registry. Use DesignStage for the shared card and full hero, ShowcaseSections for non-commerce content, and Storefront for orders. Update the collection browser tests. Reuse modules. Keep demo and live rendering together. Explicitly test permitted editing, order behavior and what another owner can see.
- Run the checks in docs/RUN.md. Include regression tests for business rules, review desktop and mobile, and update these guides in the same change when behavior or setup changes.

## Image deployment

- Source and history stay private. Do not push, publish images or trigger GitHub Actions without explicit authorization. The existing GitHub remote is public.
- Use scripts/pilot deploy only for an authorized release from a clean commit. It builds on the remote Docker daemon and passes the full revision to scripts/release. No application artifact bind mounts, host builds or shared registries are required.
- Update both Dockerfile allowlists when adding required build inputs. Validate with scripts/pilot status and the runbook smoke tests. Keep the last working image pair for rollback. Do not prune the shared host.
