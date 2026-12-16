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

On the existing installation run `scripts/pilot deploy` from the root after the checks and with deployment authorization. The script stages the compiled Nuxt output and backend source, runs Maven verification on the server, recreates only the three SphaWeb app services and checks the catalog. It retains the database volume. Expect brief downtime, session expiry and retained release directories. Keep backups before schema changes. Redeploy a previous compatible build if necessary. There is no automatic migration rollback.

On a fresh dedicated environment, create a new private ~/sphaweb-pilot directory with a .sphaweb-pilot marker and an owner-readable .env based on .env.example. Generate separate random DB_PASSWORD and STAFF_PASSWORD values. Never initialize inside another project. The server needs Java 21, Maven, Docker Compose, tar and curl. Reserve loopback ports 18761 for Caddy and 55432 for the dedicated database. Use the same scripts/pilot command. This is a private setup, not a public HTTPS configuration.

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
