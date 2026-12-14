# CustodyMesh: Project Report and Requirements

## 1. Summary
CustodyMesh is an offline-capable web application that records who holds a physical asset, using handoffs signed by both parties and linked in a hash chain. The first use case is college laboratory equipment. The product itself uses no AI/ML (AI is only used as a coding assistant to build it).

## 2. Problem
Paper registers, spreadsheets and chat messages cannot reliably show who held an item at a given time. Records can be edited without notice, one party may never have confirmed the handoff, and poor connectivity causes late or conflicting entries.

## 3. Objectives
1. Manage assets and their custody history.
2. Require a digital signature from both sender and receiver.
3. Make changes to past records detectable.
4. Record condition and photo evidence at each handoff.
5. Record handoffs offline and synchronize later.
6. Keep and flag conflicting handoffs, never overwrite them.
7. Verify exported histories independently of the dashboard.

## 4. Users and roles
| Role | Can do |
|---|---|
| Platform Admin | Manage organizations |
| Org Admin | Manage members, roles, keys |
| Asset Manager | Register assets, resolve conflicts and disputes |
| Member | Send and receive assets, raise disputes |
| Auditor | Read-only access, export and verify |

"Sender" and "Receiver" are positions in one transfer, not account roles.

## 5. Functional requirements
Priority: **M** = must (MVP), **S** = should, **C** = could.

| ID | Requirement | Pri |
|---|---|---|
| FR-01 | Register, log in, log out; passwords hashed with Argon2id | M |
| FR-02 | Email verification and password reset | S |
| FR-03 | Register one signing key per user device; revoke keys | M |
| FR-04 | Organizations, members, roles; data isolated per organization | M |
| FR-05 | Register an asset with ID, name, serial, category, department, image | M |
| FR-06 | Generate and scan a QR code for each asset | M |
| FR-07 | Sender creates and signs a transfer offer | M |
| FR-08 | Receiver accepts (signs) or rejects; sender can cancel; offers expire | M |
| FR-09 | Record condition, accessories and photos from both parties | M |
| FR-10 | Append each completed handoff to a per-asset hash chain | M |
| FR-11 | Show the custody timeline with verification status | M |
| FR-12 | Complete a two-device handoff offline by exchanging QR codes | M |
| FR-13 | Sync offline events safely, including repeated uploads | M |
| FR-14 | Detect conflicts, block the asset, allow audited resolution | M |
| FR-15 | Create signed checkpoints | M |
| FR-16 | Export a verification package and verify it in a standalone page | M |
| FR-17 | Raise, investigate and close disputes | S |
| FR-18 | In-app and email notifications | S |
| FR-19 | Dashboard, reports, CSV export | S |
| FR-20 | Admin security views (failed verifications, audit log) | S |
| FR-21 | PDF reports, real-time WebSocket updates, partner organizations | C |

## 6. Non-functional requirements
- **Security:** HTTPS, secure session cookies, CSRF protection, rate limits on login, server-side authorization on every request.
- **Integrity:** the server verifies every signature and chain link before accepting an event.
- **Reliability:** no accepted or queued event is silently lost.
- **Performance (target):** normal API calls under 500 ms with 10,000 assets on a development machine.
- **Usability:** works on a phone screen; a handoff takes under 2 minutes.
- **Privacy:** collect minimum personal data; photos are visible only to authorized users.
- **Maintainability:** database migrations, automated tests, one-command local start.

## 7. Out of scope
Blockchain networks, GPS tracking, payments, native mobile apps, AI features, legal-grade identity proof.

## 8. Honest limits (state these in your presentation)
- A signature shows that a registered key signed the data. It does not prove who physically held the device.
- A photo hash shows the file did not change. It does not prove the photo is truthful.
- A hash chain alone does not stop a full database rewrite. Checkpoints kept outside the server are needed, and they only cover events up to their date.
- A dishonest server could register a false key. Auditors should confirm key fingerprints separately.
- Offline device clocks can be wrong. Server receive time is recorded separately.
- A user who clears browser data loses the device key and must register a new one. Unsynced records on that device are also lost.

## 9. Acceptance demo
1. Admin registers a laptop and prints its QR code.
2. Admin hands it to a student; both sign.
3. With both phones offline, the student hands it to a third user.
4. Phones reconnect and sync.
5. Two conflicting offline handoffs are synced; the asset is flagged and a manager resolves it.
6. A database record is deliberately edited; verification reports it.
7. The exported package is checked in the standalone verifier.

## 10. Main risks
| Risk | Mitigation |
|---|---|
| Frontend and backend produce different signed bytes | Shared test vectors from the first week |
| Offline sync takes longer than planned | Design the payload for offline use from the start |
| Scope too large | Finish all M items before any S item |
| AI writes code you cannot explain | Small tasks, review each one, record decisions |
