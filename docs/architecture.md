# DELIVERIQ — Architecture

## Overview
DELIVERIQ uses a **modular monolith** core backend (Java 21 + Spring Boot 3), a dedicated **AI orchestration service** (Python + FastAPI + LangGraph-compatible state machine), and a unified **React + TypeScript** frontend serving both the Operations Console and the WhatsApp-style Customer Chat.

```mermaid
flowchart LR
    Customer["Customer Chat UI / Evaluator"] --> Backend["Spring Boot Core API (:8080)"]
    Ops["Operations Console UI"] --> Backend
    Backend --> Agent["Python AI Agent (:8001)"]
    Backend --> DB[("PostgreSQL + pgvector")]
    Backend --> Redis[("Redis (Locks / Rate Limit)")]
    Backend --> MQ["RabbitMQ (Async / Outbox)"]
    Backend --> TMS["Dellivery Mock TMS"]
```

## Service Boundaries
- **Core Backend (`apps/backend`):** Owns authentication, tenant isolation, persistence, policy validation, idempotency, rate limiting, reminder scheduling, atomic human takeover, timeline auditability, TMS write-back/reconciliation, and the exact `/api/eval/*` contract.
- **AI Agent (`apps/ai-agent`):** Stateless API over persisted conversation state. Performs PII masking, opt-out & abuse detection, language detection (EN/HI/Hinglish/TA), intent classification, structured field extraction, and candidate proposal generation. Never holds TMS credentials or executes writes.
- **Frontend (`apps/frontend`):**
  - Operations Console: Dashboard, Live Shipment List, Shipment Detail + Timeline + Human Takeover, Analytics, Brand Settings.
  - Customer Chat: WhatsApp-style mobile-friendly shipment conversation interface.

## Write-Back Action State Machine
```text
PENDING -> IN_PROGRESS -> CONFIRMED
                       -> FAILED
                       -> UNKNOWN -> RECONCILING -> CONFIRMED / FAILED / MANUAL_REVIEW
```
Every external TMS side effect is persisted with a deterministic idempotency key derived from `tenantId + shipmentId + conversationId + actionType + outcomeVersion`.

## Modular Monolith Packages (`apps/backend`)
`config`, `tenant`, `auth`, `shipment`, `ndr`, `tms`, `conversation`, `outcome`, `policy`, `reminder`, `timeline`, `analytics`, `common`.
