# CustodyMesh: Implementation Document

## 1. Stack
| Area | Choice |
|---|---|
| Frontend | React, TypeScript, Vite, Tailwind, PWA service worker, Dexie (IndexedDB) |
| Backend | Java, Spring Boot, Spring Security, Spring Data JPA |
| Auth | Server session in an HttpOnly, Secure, SameSite cookie, with CSRF protection |
| Database | PostgreSQL with Flyway migrations |
| Crypto | WebCrypto (browser), JDK Ed25519 (server), a maintained RFC 8785 library on each side |
| Testing | JUnit, Testcontainers, Vitest, Playwright |
| Delivery | Docker Compose, Nginx, GitHub Actions |

Use the current stable, long-term-support versions. Check official documentation, pin them, and record them in `04_MEMORY.md`.

## 2. Repository layout
```
custodymesh/
  AGENTS.md
  docs/            01–04 documents
  backend/         one package per feature (auth, org, asset, transfer, ledger, sync, ...)
  frontend/        src/features, src/crypto, src/offline
  verifier/        standalone static verifier
  test-vectors/    shared JSON: input, canonical bytes, hash, signature
  docker-compose.yml
  .env.example
```

## 3. Phases
Do them in order. Finish and demonstrate each before starting the next.

### Phase 0: Foundation
- Create the repository, Docker Compose with PostgreSQL, backend and frontend skeletons, CI.
- **Done when:** one command starts the app and CI passes.

### Phase 1: Crypto core
- Canonicalization, hashing, signing and verification in both Java and TypeScript, plus test vectors.
- **Done when:** both languages produce identical bytes and hashes, and each verifies the other's signatures. A one-character change fails.

### Phase 2: Users, organizations, assets
- FR-01, 03, 04, 05, 06.
- **Done when:** an admin can register an asset and scan its QR; tests prove one organization cannot read another's data.

### Phase 3: Online handoff and ledger
- FR-07 to FR-11. Registration event, offer, acceptance, evidence upload, append transaction.
- **Done when:** two accounts complete a handoff; a test with two simultaneous accepts appends only one event.

### Phase 4: Checkpoints and verification
- FR-15, FR-16.
- **Done when:** an untouched export is VALID, and edited, deleted, reordered or replaced-photo exports are INVALID.

### Phase 5: Offline and sync
- FR-12, FR-13.
- **Done when:** a handoff completes with both devices offline, syncs, and re-uploading it creates no duplicate.

### Phase 6: Conflicts and disputes
- FR-14, FR-17.
- **Done when:** two offline branches produce one accepted event, one preserved conflict and an audited resolution.

### Phase 7: Enhancements
- FR-02, 18, 19, 20, then 21 only if time remains.

## 4. Testing
- **Unit:** canonicalization, hashing, state machines, permission rules.
- **Integration (real PostgreSQL):** append transaction, concurrency, tenant isolation, sync outcomes.
- **End to end:** the acceptance demo in the report, with offline mode simulated in two browser contexts.
- **Attack cases:** forged signature, replayed transfer, wrong sender, revoked key, edited row, swapped evidence file.

## 5. Definition of done for every task
1. Behaviour matches the design document.
2. Tests are written and actually run, and they pass.
3. Authorization is enforced on the server.
4. No secrets in the repository.
5. `04_MEMORY.md` is updated.
