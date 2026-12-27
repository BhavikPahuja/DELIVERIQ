# DELIVERIQ — Discovery Note

## 1. Problem Statement
D2C brands on the Dellivery logistics platform lose significant revenue and incur avoidable reverse-logistics costs when shipments enter Non-Delivery Report (NDR) status. Manual follow-up calls are slow, inconsistent across regional languages, and fail to reliably sync validated outcomes back to the Transport Management System (TMS).

## 2. Users and Stakeholders
- **End Customers (Consignees):** Prefer fast, clear communication in English, Hindi, Hinglish, or Tamil to reschedule, fix addresses, switch COD to prepaid, or confirm refusal/RTO.
- **Operations Staff (Ops Console Users):** Monitor live NDR queues, inspect timelines and conversations, review ambiguous TMS writes, and take over conversations when automation cannot resolve them.
- **D2C Brand Managers:** Configure brand tone, enabled languages, allowed resolution actions, quiet hours, and reminder policies.
- **Logistics / Engineering Leads:** Ensure strict TMS rate-limit compliance (≤ 30 req/min), idempotent write-backs, PII protection, and exact evaluator API contract compatibility.

## 3. Current Process
1. Shipment fails delivery and generates an NDR event in the TMS.
2. Ops team manually exports NDR queues and contacts customers out-of-band.
3. Customer responses are fragmented and re-entered manually into the TMS.
4. No automated reconciliation exists when TMS write responses drop or time out.

## 4. Proposed Process
1. **Ingest:** Poll and/or receive webhooks for NDR events from Dellivery TMS with idempotent deduplication.
2. **Orchestrate:** Route by authoritative TMS failure reason through a stateful LangGraph-style multilingual workflow.
3. **Validate:** Run deterministic backend policy checks (dates, slots, pincode format, serviceability, payment-mode eligibility, opt-out, ownership).
4. **Write & Verify:** Execute TMS actions via a durable action state machine (`PENDING → IN_PROGRESS → UNKNOWN → RECONCILING → CONFIRMED / FAILED / MANUAL_REVIEW`) before confirming to the customer.
5. **Govern:** Support single durable reminders (respecting quiet hours & opt-out), polite abuse/refusal closure, atomic human takeover, and append-only shipment timelines.

## 5. Success Metrics & Definitions
- **Measured Baseline:** Pending pilot pack ingestion (not yet supplied in workspace).
- **Proposed Targets:** Defined after profiling the 2,000 NDR events and 300 sample conversations.
- **Actual Pilot Results:** Not yet run against live sandbox.
- Core metric formulas are defined in [metrics.md](metrics.md).

## 6. Scope and Non-Scope
- **In Scope:** NDR ingestion, EN/HI/Hinglish/TA conversation workflows, structured outcome extraction, deterministic validation, idempotent TMS write-back + reconciliation, single durable reminder, WhatsApp-style customer chat, Ops Console with human takeover, PII masking, STOP/opt-out, exact `/api/eval/*` contract, offline evaluation harness.
- **Out of Scope (Phase 1):** Voice fallback (bonus only), unrestricted autonomous refunds/discounts, Kafka/Kubernetes infrastructure.

## 7. Risks and Mitigations
- **Lost TMS write response → duplicate reschedule:** Mitigated via deterministic idempotency keys, `UNKNOWN` state, and read-before-retry reconciliation.
- **TMS rate limiting (30 req/min):** Mitigated via global/per-tenant token-bucket limiter + `Retry-After` handling.
- **Hallucinated confirmations or promises:** Mitigated by keeping the LLM isolated to structured proposals and requiring backend verification before sending confirmation messages.
- **PII leakage:** Mitigated by placeholder masking before LLM calls, log redaction, and tenant-scoped queries.

## 8. Pilot Assumptions
See [assumptions.md](assumptions.md) for assumptions made prior to receiving the pilot ZIP and live TMS sandbox documentation.
