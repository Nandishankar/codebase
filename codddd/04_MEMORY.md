# CustodyMesh: Project Memory

The AI agent reads this at the start of every session and updates it at the end. Keep it short and current.

## Current status
- Phase: 0 (not started)
- Last completed task: none
- Next task: create repository skeleton and Docker Compose
- Blockers: none

## Phase checklist
- [ ] 0 Foundation
- [ ] 1 Crypto core
- [ ] 2 Users, organizations, assets
- [ ] 3 Online handoff and ledger
- [ ] 4 Checkpoints and verification
- [ ] 5 Offline and sync
- [ ] 6 Conflicts and disputes
- [ ] 7 Enhancements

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

## Pinned versions
(Agent fills in during Phase 0.)

## How to run and test
(Agent fills in commands that have been run successfully.)

## Known issues
None yet.

## Open questions for the project owner
1. College name and department used in the demo?
2. May a student register without an invitation?
3. How long should photos be kept?
4. Where should checkpoint copies be stored?

## Session log
Format: date, what changed, tests run and result, what is next.
