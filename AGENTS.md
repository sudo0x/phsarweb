# PhsarWeb engineering instructions

Start with docs/HANDOFF.md, ROADMAP.md, README.md, docs/PRODUCT.md, docs/ARCHITECTURE.md and docs/RUN.md. The product brief includes future work. Check the working tree and current tests before assuming a feature exists.

## Environment boundary

- Never start, stop or use Docker on the owner's Mac. Do not change this convention without their explicit direction.
- The SSH host also runs the owner's employer projects. Use the private SPHA_HOST setting. Work exclusively in ~/sphaweb-pilot with Compose project sphaweb-pilot. Only the new PhsarWeb resources belong to this project. Never use company services, credentials, volumes, networks, databases, ports or configuration. Avoid host-wide commands, cleanup, pruning and global package installs.
- Use scripts/pilot status for routine work. Deploy only when requested. Run PhsarWeb services exclusively on the server. Never create a PhsarWeb listener, SSH tunnel, worker, or startup task on the Mac. Bind the gateway only to the server Tailscale address set in GATEWAY_IP. Leave other projects alone. Keep .env, private links, test output and access details out of Git and chat.
- Preserve user edits. Never commit generated output or push changes without authorization. Use focused commits such as feat, fix, docs or test.

## Architecture and invariants

- Java 21, Maven, Spring Boot, Spring Security sessions and CSRF, Hibernate, Flyway, PostgreSQL 16. Nuxt 4, Vue, strict TypeScript, Pinia, Nuxt UI and Tailwind. Caddy and Compose on the remote host. Keep this one application per layer while the pilot is small.
- Keep backend code under com.sphaweb, organized by feature. Read docs/API.md before API changes. Keep HTTP binding in controllers, transaction boundaries around service operations and SQL in repositories or query classes. Use handwritten Java mapper classes for DTO conversions. Do not add MapStruct or generated mappers.
- The catalog package owns design IDs, samples and active offers. The website package owns purchases, approval, publication, image storage and the staff directory. OrderService and Inventory handle merchant orders. The notification package delivers queued alerts outside business transactions. Add Flyway migrations and never rewrite applied SQL.
- Use site-scoped reads and writes. Derive access from the authenticated principal. Validate all product references, availability and prices against the current server-side site. Never serialize persistence entities. Only LIVE sites are public. Treat review UUIDs as private capabilities. Keep demo orders client-only.
- Staff verify a unique payment reference before DRAFT. Require buyer APPROVED before LIVE. Record lifecycle events. Do not let alerts determine whether an order persists. Preserve historical price snapshots.
- Read docs/FRONTEND.md before changing the UI. Keep one Nuxt runtime with a pnpm workspace. Vue pages compose the marketplace and flows. Keep shared contracts in frontend/packages/types and bind design IDs in frontend/app/types.ts, translated user copy in useMarket or t(khmer,english), and signed-in identity in the session store. Use mutate for session-aware writes. Make mobile and Khmer the default experience.
- To add a design, extend Catalog and DesignSamples, register pricing through a new Flyway migration and add a private package in frontend/templates/<category>/<name>. Register its workspace dependency and manifest in frontend/package.json and frontend/app/designs.ts. Keep each design’s markup and styles in its own package. Do not create a separate repo or runtime for each customer. The Design type derives from that registry. Use DesignStage for the shared card and full hero, ShowcaseSections for non-commerce content, and Storefront for orders. Update the collection browser tests. Reuse modules. Keep demo and live rendering together. Explicitly test permitted editing, order behavior and what another owner can see.
- Run the checks in docs/RUN.md. Include regression tests for business rules, review desktop and mobile, and update these guides in the same change when behavior or setup changes.

## Image deployment

- Source and history stay private. Do not push, publish images or trigger GitHub Actions without explicit authorization. Treat the GitHub remote as public until its visibility is confirmed. A deployment approval does not grant permission to push.
- Use scripts/pilot deploy only for an authorized release from a clean commit. It builds on the remote Docker daemon and passes the full revision to scripts/release. No application artifact bind mounts, host builds or shared registries are required.
- Update the relevant Docker context allowlist and Dockerfile when adding required build inputs. Validate with scripts/pilot status and the runbook smoke tests. Keep the last working image pair for rollback. Do not prune the shared host.


## Handoff discipline

- Keep ROADMAP.md as the shared backlog. Use stable task IDs, completion evidence and explicit pending decisions. Update docs/HANDOFF.md when the tested baseline or test setup changes. Keep historical proposals in docs/PRODUCT.md separate from implemented behavior.
- Compare the local commit, remote main and deployed image tags. Describe each independently. Run the relevant tests and record which checks were skipped. Do not describe a mock, synthetic order or isolated build as a real transaction or production deployment.
