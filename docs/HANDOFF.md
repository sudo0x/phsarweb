# PhsarWeb team and AI handoff

**Reviewed 16 December 2026** · Start here when taking over a task.

PhsarWeb is a Khmer-first hosted website marketplace for Cambodian businesses. The immediate goal is to help a merchant launch and maintain a website on a phone. The private pilot still needs commercial and operational validation before public sales.

## Check the revision

The verified application baseline is `36de7cb` with API refactor `3df4993` and PostgreSQL regression tests `9a19431`. The handoff commit adds documentation. At the start of this review, GitHub main and the running pilot were at `905087f`. A checkout at that revision lacks the new API packages, V4 queue, frontend workspace and this guide. Deployment and GitHub publication are separate actions.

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
- **Backend and product** — P1-01 is the recommended next feature. Design a separate customer identity and memberships before changing slug-based login. Decide how existing owners prove ownership, how managed sites behave and how a rollback preserves access. Preserve site IDs and public URLs. Never infer shared ownership from matching contact text.
- **Frontend** — P1-02 can proceed independently. StaffDesk and OrderList still use full lists. Plan a scoped detail read for SiteManager, server-side search across pages, whole-catalog totals and translated loading and empty states.
- **Template team** — Follow the [template guide](FRONTEND.md#adding-a-template). Reuse shared commerce and editor contracts. Check backward compatibility before updating a design used by existing merchants.

## Evidence from the isolated review

| Check | Observed result | Scope |
| --- | --- | --- |
| Java and PostgreSQL | 15 passed | Includes opt-in PostgreSQL tests on a disposable database with Flyway |
| Frontend package checks | 4 passed | Registry, isolated carts, request helper and locale switching |
| Production UI | Type checking and build passed | One Nuxt runtime, 15 template packages and six shared packages |
| Browser suite | 36 passed | Isolated API, UI, Caddy and disposable PostgreSQL with synthetic writes enabled |
| Visual review | 15 designs and marketplace at 1280px and 375px | Matching page heights, with some pixel differences. Header checks also cover 320px. |
| Recovery exercise | Pre-V4 backup restored in isolation | Sample checks on restored data. A scheduled off-host backup system remains open. |

These checks did not involve real money, external Telegram delivery, production traffic or independent merchant feedback. A default test run skips database or write scenarios when their opt-in settings are missing. Report skips separately.

## Working agreement

- Use local Git and source editing on the owner's Mac. Run services, builds and browser tests in the project’s isolated server environment. Never touch other projects, volumes or networks. Never run Docker cleanup or prune commands on the shared host.
- Keep the Java base package, Compose project, pilot directory, image and database names unchanged. Use handwritten Java mappers. Keep one shared Nuxt runtime and a separate package per design.
- Never put credentials, private links, real customer data, dumps, logs or test artifacts in commits or AI prompts. Use synthetic examples. Keep the test database disposable and external integrations disabled.
- Finish each task by recording the change, tests and skips, unanswered decisions, commit, publication status and deployed image revision. Update the roadmap and affected guides. Request separate authorization for deployment and external publication.

## Starter prompt for another AI

> Work on PhsarWeb. Read AGENTS.md and docs/HANDOFF.md first, then the roadmap, README, product brief, runbook and relevant architecture guides. Check the working tree and revision before editing. State which roadmap item you are addressing and what will prove it works. Preserve existing customer data, paths and API compatibility. Respect the shared-server boundary. Use disposable fixtures for write tests. Update the guides and report actual test results and remaining work. Do not push or deploy without explicit authorization.
