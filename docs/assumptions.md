# DELIVERIQ — Assumptions

Because the client pilot ZIP (brief, kick-off transcript, 2,000 NDR events, 300 sample conversations) and live Dellivery TMS sandbox URL were not present in the workspace at build time, the following conservative assumptions are recorded and isolated behind clean adapters/configuration so they can be updated cleanly once the source artifacts are provided:

1. **TMS API Endpoints:** Abstracted inside `TmsClient` (`apps/backend/.../tms`). Paths, payload shapes, and auth headers (`X-API-Key` / configurable) are parameterized and must be verified against the live sandbox root docs before production evaluation.
2. **TMS Rate Limit:** Enforced conservatively at 30 requests/minute globally with `Retry-After` honoring and exponential backoff with jitter.
3. **NDR Reason Codes:** Normalized to canonical internal enums (`CUSTOMER_UNAVAILABLE`, `WRONG_OR_INCOMPLETE_ADDRESS`, `CUSTOMER_REFUSED`, `DID_NOT_ORDER`, `PAYMENT_ISSUE`, `UNKNOWN`) while preserving the raw `sourceReasonCode`.
4. **LLM Provider:** Defaults to `deterministic` mode (rule-based + regex/multilingual template engine) so every workflow, test, and evaluator hook runs reproducibly without external API keys. Plugging in an LLM provider via `LLM_PROVIDER` / `LLM_API_KEY` enables model-assisted extraction behind the exact same Pydantic validation schema.
5. **Authentication:** JWT bearer auth for Ops Console users; `EVAL_MODE_ENABLED` environment flag gates `/api/eval/*`. Evaluation `tms_api_key` values are never persisted in plaintext or logged.
6. **Quiet Hours:** Default quiet hours are 21:00–09:00 IST (`Asia/Kolkata`), configurable per tenant/brand.
7. **RTO Cost Assumption:** Assumed default in analytics is configurable and explicitly labeled as an assumption (not an observed baseline).
8. **Baseline Metrics:** No baseline rates are fabricated. Discovery and metrics clearly separate measured baseline, proposed target, and actual pilot results.
