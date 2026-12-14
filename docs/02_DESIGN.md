# CustodyMesh: Design Document

This file is the source of truth for behaviour. If code and this file disagree, stop and ask.

## 1. Architecture
A modular monolith (no microservices).

```
React PWA (IndexedDB, WebCrypto, service worker)
        | HTTPS / REST
Spring Boot (auth, org, asset, transfer, ledger, sync, evidence, dispute, export)
        |                    |
   PostgreSQL        File storage (interface; local disk first)

Standalone verifier (static page, no backend calls)
```
Redis, RabbitMQ, S3-compatible storage and WebSockets are added only when a requirement needs them.

## 2. Data model
All tenant tables carry `org_id`. IDs are UUIDs.

| Table | Key columns |
|---|---|
| users | email (unique), password_hash, status |
| organizations | name |
| organization_members | org_id, user_id, role |
| user_public_keys | user_id, device_label, public_key, status, created_at, revoked_at |
| assets | org_id, tag (unique per org), name, serial, category, department, status, custodian_id, head_seq, head_hash |
| transfers | id, asset_id, from_user, to_user, state, offer_json, sender_sig, expires_at |
| custody_events | asset_id, seq, type, prev_hash, event_hash, body_json, received_at; unique(asset_id, seq), unique(event_hash) |
| evidence_files | sha256, size, mime, storage_key, uploader_id |
| sync_conflicts | asset_id, transfer_id, body_json, reason, status, resolution_event_id |
| disputes, dispute_comments | transfer or asset reference, status, text |
| checkpoints | org_id, body_json, signature, created_at |
| notifications, audit_logs | recipient or actor, action, time |

Permissions are a fixed map in code, so there are no roles or permissions tables in the MVP. Signatures live inside `body_json`. The application database user has no UPDATE or DELETE right on `custody_events`.

## 3. States
**Transfer:** `PENDING_ACCEPTANCE` → `COMPLETED` | `REJECTED` | `CANCELLED` | `EXPIRED` | `CONFLICTED`

**Asset:** `AVAILABLE`, `IN_CUSTODY`, `CONFLICT`, `RETIRED`. While in `CONFLICT`, no new handoff is accepted.

Custody changes only when a handoff event is appended. Only one pending transfer per asset is allowed on the server.

## 4. Cryptography specification (version 1)
- Signatures: Ed25519. Hash: SHA-256, lowercase hex.
- Canonical JSON: RFC 8785 (JCS). No floating-point numbers. Timestamps are ISO 8601 UTC strings.
- Browser keys: WebCrypto, private key non-extractable, stored in IndexedDB. Never sent to the server.
- Signed bytes are a context prefix, a newline, then the canonical JSON.

**Offer** (signed by sender, prefix `CustodyMesh:v1:offer`)
`v, transferId, orgId, assetId, seq, prevHash, fromUserId, toUserId, senderKeyId, condition{grade, notes, accessories[]}, evidence[sha256], reason, createdAtClient, expiresAt`

**Acceptance** (signed by receiver, prefix `CustodyMesh:v1:acceptance`)
`v, transferId, offerHash, receiverKeyId, condition, evidence[sha256], acceptedAtClient`
where `offerHash = SHA256(JCS(offer))`.

**Event hash**
`SHA256("CustodyMesh:v1:event\n" + JCS(body))`
For a handoff, `body = {type:"HANDOFF", offer, senderSig, acceptance, receiverSig}`. Server receive time is not part of the hash.

**Other events**
- `REGISTRATION`: seq 0, prevHash is 64 zeros, signed by the asset manager, names the first custodian.
- `RESOLUTION`: signed by an asset manager; contains conflict ID, rejected transfer IDs, decided custodian, reason, seq, prevHash.

## 5. Handoff flows
**Online:** sender signs offer → server validates and stores it → receiver reviews, adds condition, signs → server verifies, locks the asset row, checks head, appends the event and updates the custodian in one database transaction.

**Offline:** sender shows the signed offer as a QR code → receiver scans, verifies using cached public keys, adds condition and signs → receiver shows the acceptance QR → sender scans it → both devices queue the full event. Photos stay local and upload later; their hashes are already signed.

Offline requires an earlier online login that cached assets and public keys. Limit notes to 300 characters and photos to 4 so QR codes stay scannable.

## 6. Sync and conflicts
Client uploads queued events in seq order. `transferId` makes uploads idempotent.

Server checks in order: membership and roles → signatures and key ownership → sender is custodian at `prevHash` → chain position.

| Result | When | Action |
|---|---|---|
| ACCEPTED | prevHash and seq match the head | Append |
| DUPLICATE | Same event already stored | Return success |
| WAITING | Predecessor not yet received | Keep in client queue |
| CONFLICT | Validly signed but builds on an older head, or key revoked before server receipt | Store in sync_conflicts, set asset to CONFLICT |
| REJECTED | Bad signature, wrong custodian, wrong organization | Store reason in audit log; show user |

The event already in the ledger stays; the later one is preserved in `sync_conflicts`. A manager resolves by appending a `RESOLUTION` event. History is never edited.

## 7. Checkpoints and verification
A checkpoint is `{orgId, createdAt, heads:[{assetId, seq, hash}]}` signed with the server's Ed25519 key (daily and on demand). Copies must be kept outside the server, for example emailed to the auditor.

**Export package (ZIP):** `manifest.json`, `events.json`, `keys.json`, `checkpoints.json`, `evidence/`.

**Verifier checks:** schema → signatures → hashes → chain order and gaps → custodian continuity → evidence file hashes → checkpoints against a server public key that the auditor supplies separately.

**Outcomes:** `VALID`, `VALID_BUT_UNANCHORED` (no trusted checkpoint covers it), `INVALID` (with the first failing event and reason).

## 8. API outline (`/api/v1`)
- `POST /auth/register|login|logout`, `GET /me`
- `GET|POST /me/keys`, `DELETE /me/keys/{id}`
- `GET|POST /orgs`, `/orgs/{id}/members`
- `GET|POST /orgs/{id}/assets`, `GET /assets/{id}`, `GET /assets/{id}/events`
- `POST /transfers`, `POST /transfers/{id}/accept|reject|cancel`
- `POST /evidence`
- `POST /sync/events`
- `GET /conflicts`, `POST /conflicts/{id}/resolve`
- `GET|POST /disputes`
- `POST /checkpoints`, `GET /assets/{id}/export`

Errors use `application/problem+json`.

## 9. Screens
Login, key setup, dashboard, asset list, asset detail with timeline, register asset, QR scan, new handoff, accept handoff, offline queue, conflicts, disputes, members, verifier.

**UI rules:** mobile first, large buttons, status shown with text and icon (not colour alone), a clear offline banner, and a visible "not yet synced" label.
