# CustodyMesh

Offline-capable chain-of-custody web application for college laboratory equipment, featuring two-party Ed25519 digital signatures, a per-asset SHA-256 hash-chained ledger, offline two-way QR handoffs, conflict preservation, and standalone verification.

## Repository Layout

- `AGENTS.md` — Agent and engineering workflow rules
- `docs/` — Project report, design specification, implementation plan, and project memory
- `backend/` — Spring Boot modular monolith (`auth`, `org`, `asset`, `transfer`, `ledger`, `sync`, `evidence`, `dispute`, `export`)
- `frontend/` — React + TypeScript + Vite + Tailwind PWA (`src/features`, `src/crypto`, `src/offline`)
- `verifier/` — Standalone static verification page (no backend calls)
- `test-vectors/` — Shared RFC 8785 (JCS), SHA-256, and Ed25519 test vectors for Java and TypeScript
- `docker-compose.yml` — Local multi-container stack (added in Phase 0 Task 0.4)
- `.env.example` — Environment variable template

## Documentation

1. [Project Report & Requirements](docs/01_PROJECT_REPORT.md)
2. [Design Document (Source of Truth)](docs/02_DESIGN.md)
3. [Implementation Plan](docs/03_IMPLEMENTATION.md)
4. [Project Memory](docs/04_MEMORY.md)

