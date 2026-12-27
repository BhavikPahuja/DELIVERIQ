# DELIVERIQ — Security, Privacy & PII Controls

## PII Handling Flow
1. Raw customer messages and shipment PII remain in protected backend storage (`apps/backend`).
2. Before invoking the AI agent/LLM, unnecessary PII (phone numbers, email addresses, full street addresses, names) is replaced with stable per-conversation placeholders (e.g., `[PHONE_1]`, `[EMAIL_1]`).
3. The placeholder-to-value mapping stays strictly outside the LLM context.
4. Structured logs apply automatic redaction for API keys, Authorization headers, phone numbers, emails, and `tms_api_key` fields.

## Safety Policies Enforced in Code
- **Opt-out (`STOP`):** Immediately marks conversation & customer opt-out in storage and suppresses all queued/future outbound messages and reminders. Re-checked immediately before sending.
- **Abuse Policy:** Emits one brief polite closure message, then silences further automated replies on repeated abuse.
- **Prompt Injection:** Customer messages are treated strictly as untrusted data; system rules and credentials are never included in prompt context.
- **No False Promises:** Backend policy engine rejects unapproved actions (refunds, discounts, guarantees, unsupported payment switches).
- **Tenant Isolation:** Every database query, shipment lookup, conversation fetch, and TMS action scopes by `tenant_id`.
- **Evaluation API Key Protection:** `tms_api_key` received on `POST /api/eval/conversations` is used in-memory for the request lifecycle (or hashed for correlation) and never logged or stored in plaintext.

## Retention & Deletion
- Operational logs retain correlation IDs and redacted metadata for 30 days.
- Conversation PII and placeholder maps follow tenant retention policy (configurable; default 90 days post-closure).
- Audit logs and append-only shipment timeline events store actor IDs and action metadata without raw PII.
