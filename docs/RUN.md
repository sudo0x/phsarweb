# Running SphaWeb

## Existing private installation

The Mac is a source checkout and SSH client. Docker belongs exclusively on the server. The ignored .pilot-host contains the SSH destination. An exported SPHA_HOST overrides it. The script always addresses ~/sphaweb-pilot and Compose project sphaweb-pilot.

- `scripts/pilot status` checks only SphaWeb containers.
- `scripts/pilot tunnel` forwards local 127.0.0.1:18761 to the private Caddy gateway. Leave the terminal open. Stop the tunnel with Ctrl+C. No local database or Docker is needed.
- For frontend development, start the tunnel, then run `cd frontend && pnpm dev`. The dev server proxies /api to the tunnel. Use synthetic data as changes persist in the pilot.
- The server .env is authoritative. The initial generated credentials are also stored in the ignored local .env. Keep these files private and update both if rotating. DB_PASSWORD initializes an empty volume only. Do not change it on an existing installation without coordinating a database password change.
- KHQR_URL can point to the merchant's public HTTPS QR image. Configure TELEGRAM_BOT_TOKEN and TELEGRAM_STAFF_CHAT for staff requests. Enter the merchant's numeric Telegram chat ID in their shop settings for order alerts. Test with consenting recipients. No outbound integration is configured by default.

## Checks

Java 21 and Maven 3.9 are required for backend builds. Use Node 24 and the pnpm version in frontend/package.json. On macOS select the JDK for the shell with `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`.

```sh
mvn -B -f backend/pom.xml clean verify
cd frontend
pnpm install --frozen-lockfile
pnpm check
pnpm build
pnpm exec playwright test
```

Playwright uses installed Chrome and the tunnel. By default only the simulated order test runs. The other scenarios require STAFF_PASSWORD and PILOT_WRITE_TESTS=yes in the environment. Run them only against an isolated test pilot with no payment or bot integrations. They create synthetic pilot-* sites and orders, including published pages. They assume test prices. Keep test-results private.

## Deploy the pilot

Use the private image pipeline from the repository root. Keep the database backed up before changes to Flyway migrations. Expect brief downtime and session expiry when replacing application containers.

```sh
scripts/pilot status
scripts/pilot deploy
scripts/pilot status
```

Deploy requires a clean commit. The Mac streams the committed backend and frontend build contexts separately over SSH. The private Docker daemon builds missing images tagged with the full Git commit. Builds run Maven verify and Nuxt type checking. No host JDK, Maven, pnpm, local Docker daemon, Git checkout on the server or registry login is needed. Docker build caches may retain build inputs on the trusted server. Production layers contain the runtime and packaged application only.

The script copies the Compose template, Caddyfile and rollout script under releases/<commit>. The release script validates the configuration, resolves both application tags into the installed compose.yaml and preserves the project name and database. API and UI use read-only filesystems and writable temporary space. They must pass health checks before gateway replacement. The final checks request the public catalog and the server-rendered marketplace through Caddy. Secrets stay in the server .env.

**Recovery.** A failed activation attempts to restore the saved Compose and Caddy files. After two successful, distinct image releases, run `scripts/pilot rollback` to switch to the prior image pair. Keep both image tags and the release directories. The first migration also saves the old bind-mount configuration under releases/before.*. Database migrations are not reversed. Check schema compatibility before rolling back.

**New environment.** Create a dedicated private ~/sphaweb-pilot with an empty .sphaweb-pilot marker and an owner-readable .env based on .env.example. Generate separate random DB_PASSWORD and STAFF_PASSWORD values. The server needs Linux, Bash, tar, flock, curl, Docker with a working builder and recent Compose. Reserve loopback ports 18761 for the gateway and 55432 for the dedicated database. Use the same deploy command. Do not expose this HTTP pilot to the internet.

**Optional CI.** The workflow is stored locally. If authorized and pushed later, it builds both production images and starts a disposable Compose stack on the GitHub runner. Only a manual workflow dispatch on main with publish selected uploads verified images to GHCR. Publishing never deploys the server. The private deployment path uses its own local image tags. Never upload this repository or its history without owner approval.

## API map

Caddy sends /api requests to Spring and other traffic to Nuxt. The Nuxt server uses NUXT_API_BASE for SSR. The browser uses same-origin cookies. GET /api/session supplies the token for the X-CSRF-TOKEN header. Login uses form fields username and password. Refresh the token after authentication changes.

| Route | Responsibility |
| --- | --- |
| /api/public/catalog | Pilot designs, samples and prices |
| /api/public/purchases | Create site request |
| /api/public/preview/{id} | Private review, with POST to /approve?version=... |
| /api/public/sites/{slug} | Published content, with POST to /orders for shops |
| /api/manage/sites | Authenticated listing, PUT to /{slug} to edit |
| /api/manage/{slug}/orders | Site orders and POST actions by order ID |
| /api/staff/{slug} | Manual verification, publication, suspension and restoration |

Springdoc is disabled by default. Site and order data persist in PostgreSQL. The current owner model links login to slug, with access checks in Spring. There is no database row-level isolation yet.
