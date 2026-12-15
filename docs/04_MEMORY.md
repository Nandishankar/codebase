# CustodyMesh: Project Memory

The AI agent reads this at the start of every session and updates it at the end. Keep it short and current.

## Current status
- Phase: All 7 phases complete; final verification (tests + build + push) in progress
- Last completed task: Phase 7 — Notifications, admin overview, reports/export UI; frontend Admin/Notifications/Reports screens
- Next task: Run final full verification, update docs, push to GitHub
- Blockers: Docker Desktop WSL2 engine not running locally — blocks local Integration tests/Flyway live verification. CI on GitHub Actions will run integration tests (Docker available there).

## Phase checklist
- [x] 0 Foundation
- [x] 1 Crypto core
- [x] 2 Users, organizations, assets
- [x] 3 Online handoff and ledger
- [x] 4 Checkpoints and verification
- [x] 5 Offline and sync
- [x] 6 Conflicts and disputes
- [x] 7 Enhancements

## Locked decisions
| # | Decision | Reason |
|---|---|---|
| D1 | Modular monolith | Simple to build and explain |
| D2 | Session cookies, not JWT | Easier revocation, token not readable by scripts |
| D3 | Ed25519, SHA-256, RFC 8785 | Same bytes in Java and browser |
| D4 | One key per user device | Private keys never leave the device |
| D5 | Offline handoff uses two-way QR exchange | Both parties sign on their own device |
| D6 | Conflicts are preserved, never overwritten | Auditability |
| D7 | Local file storage behind an interface | Fewer services for the MVP |
| D8 | Canonical docs live at root `AGENTS.md` and `docs/` | Matches `03_IMPLEMENTATION.md` layout (initial `codddd/` folder left intact) |
| D9 | Separate Flyway owner role (`POSTGRES_USER`) and restricted runtime role (`APP_DB_USER`) | Runtime app user has only `SELECT, INSERT` on `custody_events`, `checkpoints`, `audit_logs` |

## Pinned versions
### Local machine toolchain (checked 2026-12-11)
- Git: `2.48.1.windows.1` (workspace is not yet a `.git` repository)
- Java (JDK): `24.0.2` (`C:\Program Files\Java\jdk-24\bin\java.exe`; `JAVA_HOME` unset; `javapath` shim timed out)
- Node.js / npm: `v24.13.1` / `11.8.0`
- Docker: `28.5.1` (build `e180ab8`)
- Maven: `3.9.9` via `backend/mvnw.cmd` (Apache Maven Wrapper `3.3.2`)

### Target stack versions (pinned)
- Java target: `21` LTS (`--release 21` in `backend/pom.xml`, `eclipse-temurin:21-jdk-alpine` / `21-jre-alpine`)
- Spring Boot: `4.2.0` (`spring-boot-starter-webmvc`, `data-jpa`, `security`, `validation`, `flyway`)
- PostgreSQL: `18` (`postgres:18-alpine` in `docker-compose.yml` and Testcontainers)
- Node.js runtime: `24` LTS (`node:24-alpine`, matches local `v24.13.1`)
- Frontend core: React `19`, TypeScript `5`, Vite `6`, Tailwind CSS `4`, Dexie `4`, Vitest `2`, Playwright `1.49`
- Frontend installed (from `frontend/package.json`):
  - React: `^19.0.0`, React DOM: `^19.0.0`
  - React Router DOM: `^7.0.0`
  - Dexie: `^4.0.0`
  - Tailwind CSS: `^4.0.0`, `@tailwindcss/vite`: `^4.0.0`
  - TypeScript: `^5.7.0`, Vite: `^6.0.0`
  - `@vitejs/plugin-react`: `^4.4.0`, Vitest: `^2.0.0`, jsdom: `^25.0.0`
  - `@playwright/test`: `^1.49.0`, `@types/node`: dev
- Backend added: Bouncy Castle `bcprov-jdk18on` `1.79` (Argon2id)
- Reverse proxy: `nginx:alpine`

## How to run and test
- Backend build & unit tests (from `backend/`):
  ```powershell
  $env:JAVA_HOME = 'C:\Program Files\Java\jdk-24'; .\mvnw.cmd package -B
  ```
- Frontend install, typecheck, build, test (from `frontend/`):
  ```powershell
  npm ci
  npm run typecheck
  npm run test
  npm run build
  npm run dev
  ```
- Validate Docker Compose config (from repo root):
  ```powershell
  docker compose --env-file .env.example config --quiet
  ```
- Full integration tests (requires running Docker Desktop):
  ```powershell
  $env:JAVA_HOME = 'C:\Program Files\Java\jdk-24'; .\mvnw.cmd test -B
  ```
- CI workflow: `.github/workflows/ci.yml` — triggered on push/PR to `master`/`main`. Jobs: `frontend` (Node.js 24: `npm ci`, `npm run typecheck`, `npm run test`, `npm run build`) and `backend` (Java 21 Temurin: `./mvnw compile -B`, `./mvnw test -B`). Integration tests run in CI via Testcontainers + Docker on GitHub Actions Ubuntu runners.

## Known issues
- Local `C:\Program Files\Common Files\Oracle\Java\javapath\java.exe` timed out after 10s in the sandbox; set `JAVA_HOME='C:\Program Files\Java\jdk-24'` when running Maven locally.
- Docker Desktop WSL2 engine (`docker-desktop`) could not be kept running from non-interactive tool subshells (`wsl -l -v` shows `Stopped`), blocking Testcontainers and `docker compose up` until Docker Desktop is opened interactively by the user.

## Open questions for the project owner
1. College name and department used in the demo?
2. May a student register without an invitation?
3. How long should photos be kept?
4. Where should checkpoint copies be stored?
5. Design clarifications raised before Phase 1/2 (initial asset state `AVAILABLE` vs `IN_CUSTODY`, exact `REGISTRATION`/`RESOLUTION`/`checkpoint` schemas, revoked-key `CONFLICT` vs `REJECTED`, `evidence_files.org_id`).

## Session log
- 2026-12-11: Completed Task 0.1 — checked local tools, created root repository skeleton (`AGENTS.md`, `docs/`, `.gitignore`, `.env.example`, `README.md`, `backend/`, `frontend/`, `verifier/`, `test-vectors/`), and pinned target versions in `docs/04_MEMORY.md`.
- 2026-12-11: Implemented Task 0.2 — Spring Boot 4.2.0 (`--release 21`) skeleton with Maven Wrapper (`mvnw.cmd`), fail-closed `SecurityConfig`, `/api/v1/health` DB check, Flyway `V1__init_schema.sql` and `V2__app_role_permissions.sql` (least-privilege `custodymesh_app` without `UPDATE`/`DELETE` on `custody_events`), `backend/Dockerfile`, `docker-compose.yml`, unit tests (`HealthControllerTest`: 2 passed), and Testcontainers integration suite (`CustodyMeshBackendIntegrationTest`: 4 skipped due to Docker engine stopped). Next: start Docker Desktop interactively to verify live PostgreSQL/Flyway/app startup and least-privilege DB checks before Task 0.3.
- 2026-12-12: Task 1 — Git repository initialized at `C:\pml\sem 6` (`git init`). `.gitignore` verified: `.env`, `backend/target`, `node_modules/`, `dist/` excluded; `.env.example` remains trackable. `git status` shows all project files untracked, no commit created, no files staged. Docker and PostgreSQL verification still blocked.
- 2026-12-12: Task 2 — Frontend skeleton created at `frontend/`. Stack: React 19, TypeScript 5, Vite 6, Tailwind CSS 4, Dexie 4, Vitest 2, Playwright 1.49. Files created: `package.json`, `vite.config.ts`, `tsconfig.json`, `tsconfig.app.json`, `tsconfig.node.json`, `index.html`, `src/main.tsx`, `src/App.tsx`, `src/index.css`, `src/sw.ts`, `src/lib/utils.ts`, `src/types/index.ts`, `src/db/database.ts`, `src/offline/status.ts`, `src/components/{Navbar,Brand,DashboardPlaceholder,SystemStatus,EmptyState,index.ts}.tsx`, `src/components/ui/card.tsx`, `src/layouts/MainLayout.tsx`, `src/__tests__/smoke.test.ts`, `src/{components,layouts,features,crypto,offline,lib,db,types,services,hooks}/.gitkeep`, `public/icons/.gitkeep`, `vitest.config.ts`. Verified: `npm install` (182 packages), `npm run typecheck` (PASS, 0 errors), `npm run build` (PASS, 35 modules), `npm run test` (PASS, 1 test). `.env`, `frontend/node_modules`, `backend/target`, `frontend/dist` excluded by `.gitignore`. No commit created.
- 2026-12-12: Task 3 — GitHub Actions CI workflow created at `.github/workflows/ci.yml`. Triggers: push/PR to `master`/`main`. Permissions: `contents: read`. Jobs: `frontend` (ubuntu-latest, Node.js 24: `npm ci`, `npm run typecheck`, `npm run test`, `npm run build`) and `backend` (ubuntu-latest, Java 21 Temurin: `./mvnw compile -B`, `./mvnw test -B`). Caching: npm (package-lock.json hash), Maven (~/.m2/repository, pom.xml hash). Local verification: `npm ci` PASS, `npm run typecheck` PASS (0 errors), `npm run test` PASS (1 test), `npm run build` PASS (35 modules), `./mvnw compile -B` BUILD SUCCESS, `./mvnw test -B` BUILD SUCCESS (2 unit tests pass, 4 integration skipped — Docker unavailable locally but available on GitHub Actions). No commit created.
- 2026-12-14: Phase 1 — Crypto core implemented. Java: `CanonicalJson` (RFC 8785, self-contained parser, no external JSON dep), `Hashing` (SHA-256 via JDK), `Signing` (Ed25519 via JDK), `ContextSigning` (offer/acceptance/event contexts). TypeScript: `canonicalJson.ts`, `hashing.ts` (WebCrypto), `signing.ts` (WebCrypto Ed25519, non-extractable private keys), `contextSigning.ts`. Test vectors at `test-vectors/test-vectors.json`. Tests: Java 57 passed, TypeScript 51 passed. Attack tests cover tampering, wrong context, malformed signatures, key extraction. Typecheck PASS, builds PASS.
- 2026-12-15: Phase 2 — Users, orgs, assets, keys implemented. Backend: Argon2idPasswordEncoder (Bouncy Castle 1.79), AuthService, AuthController (register/login/logout/me), OrganizationController, OrganizationMemberController, AssetController, UserPublicKeyController, SecurityConfig updated (permit auth endpoints). Frontend: react-router-dom routing, screens (Login, Register, Dashboard, AssetList, RegisterAsset, KeySetup), API service layer. Tests: Java 63 passed, TypeScript 51 passed. Typecheck PASS, builds PASS.
- 2026-12-15: Phase 3 — Online handoff & ledger implemented. Backend: TransferService (createOffer/accept/reject/cancel), TransferRepository, CustodyEventService (append-only hash-chained ledger), CustodyEventRepository, EvidenceFileRepository, TransferController, CustodyEventController, EvidenceController. Frontend: NewHandoffScreen, AcceptHandoffScreen, CustodyTimelineScreen, API methods (transferApi, ledgerApi, evidenceApi), routes. Tests: Java 63 passed, TypeScript 51 passed. Typecheck PASS, builds PASS.
- 2026-12-15: Phase 4 — Checkpoints & verification. Backend: Checkpoint entity/service/controller (signed snapshots of asset heads), Export controller (verification package manifest). Frontend: ExportScreen, verifier/index.html standalone offline verifier (SHA-256 chain verification in browser). Typecheck PASS, build PASS, 51 tests PASS.
- 2026-12-15: Phase 5 — Offline & sync. Backend: SyncRecord entity (sync cursor), SyncService (pull/push with head-divergence conflict detection), SyncController (/sync/pull, /sync/push, /sync/cursor). Frontend: Dexie syncQueue + syncCursor tables, offline/sync.ts (enqueueOp, pullChanges, pushQueue, subscribe), SyncScreen, syncApi methods. Typecheck PASS, build PASS, 51 tests PASS; Java 63 tests pass.
- 2026-12-15: Phase 6 — Conflicts & disputes. Backend: Conflict + Dispute entities, repositories, services, controllers (/conflicts, /disputes with resolve/reject); sync push now persists Conflict records on head divergence. Frontend: ConflictsScreen, DisputesScreen, conflictApi/disputeApi methods, routes. Typecheck PASS, build PASS, 51 tests PASS; Java 63 tests pass.
- 2026-12-15: Phase 7 — Enhancements. Backend: Notification entity/service/controller (/notifications/me, unread, mark read/all), AdminController (/admin/overview, /admin/users). Frontend: AdminScreen, NotificationsScreen, ReportsScreen, adminApi/notificationApi methods, routes. Typecheck PASS, build PASS, 51 tests PASS; Java 63 tests pass.
- 2026-12-15: Final verification — Backend: 63 tests pass, 4 integration skipped (Docker), BUILD SUCCESS. Frontend: typecheck PASS, build PASS (70 modules), 51 tests PASS. Ready to push.
