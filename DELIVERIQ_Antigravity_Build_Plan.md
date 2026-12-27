# DELIVERIQ --- Agent Build Plan

## Instructions for Antigravity / Autonomous Coding Agent

**Project:** DELIVERIQ --- AI-powered NDR resolution and logistics
recovery platform\
**Client:** Dellivery\
**Primary objective:** Build, test, document, and deploy a reliable
multilingual agent that resolves Non-Delivery Reports (NDRs), writes
verified outcomes to the mock Transport Management System (TMS), and
gives operations staff a usable control console.

------------------------------------------------------------------------

# 0. Operating instructions for the coding agent

You are the lead full-stack / FDE engineer responsible for delivering
this project. Work autonomously, but do not make unsupported assumptions
about the TMS API, source data, business rules, or evaluation contract.

## Non-negotiable working rules

1.  **Inspect before implementing.** Read the complete client brief,
    kick-off transcript, sample NDR data, sample conversations, and TMS
    documentation before finalizing schemas or workflows.
2.  **Preserve the evaluator contract exactly.** The two evaluation
    routes, HTTP methods, request fields, and response shapes specified
    below must work exactly as written.
3.  **Build in vertical slices.** Keep the application runnable after
    each meaningful milestone. Do not spend the entire project building
    infrastructure before delivering an end-to-end path.
4.  **Make gradual Git commits.** Commit after every coherent, tested
    milestone. Do not make one giant final commit. Use descriptive
    conventional commit messages. Never commit secrets, `.env` files,
    customer PII, raw credentials, or generated sensitive datasets.
5.  **Do not hide failures.** Surface errors, retries, unknown write
    outcomes, dead-letter events, and human escalation in logs, metrics,
    and the UI.
6.  **No fake integrations.** Do not replace the real TMS sandbox with
    mocked success responses in the deployed/evaluation path. Mocks are
    permitted only in isolated tests.
7.  **No false customer confirmations.** Tell a customer an action is
    complete only after the TMS state has been verified.
8.  **Keep business rules deterministic.** The LLM may interpret
    language and extract candidate data; deterministic services validate
    permissions, dates, serviceability, shipment eligibility, and
    allowed actions before execution.
9.  **Keep the project understandable.** Prefer clear modules and
    explicit contracts over unnecessary abstractions or premature
    microservices.
10. **Do not claim a requirement is complete until its tests pass.**
    Maintain a requirements traceability checklist in
    `docs/implementation-status.md`.
11. **Ask for approval only when blocked by a genuinely consequential
    ambiguity** that cannot be resolved from the supplied files or API
    behavior. Otherwise document the assumption and proceed
    conservatively.
12. **Never overwrite or rewrite user work without inspecting it
    first.** Preserve existing repository content and branch history.

## Git workflow

-   Inspect `git status`, current branch, remotes, and existing files
    before changing anything.
-   If no repository exists, initialize Git only after confirming the
    working directory is the intended project directory.
-   Create a working branch such as `feat/deliveriq-pilot` if
    appropriate.
-   Make small, logically grouped commits. Suggested sequence:
    -   `chore: scaffold deliveriq monorepo`
    -   `docs: add discovery and architecture`
    -   `feat(tms): implement sandbox client and pagination`
    -   `feat(ingestion): add idempotent NDR ingestion`
    -   `feat(agent): add multilingual conversation workflows`
    -   `feat(safety): add PII masking and opt-out controls`
    -   `feat(writeback): add idempotent TMS actions and reconciliation`
    -   `feat(chat): add customer chat interface`
    -   `feat(ops): add shipment console and human takeover`
    -   `test(eval): add sample conversation evaluation harness`
    -   `chore(deploy): add production-style deployment and CI`
-   Commit only when the relevant tests pass and the working tree
    contains only the intended changes.
-   After each commit, report the commit hash, what changed, and the
    tests run.
-   Do not amend, force-push, or rewrite published history unless
    explicitly authorized.
-   Before final delivery, show `git status`, recent commit history, and
    confirm the repository is public if publication was requested and
    authorized.
-   The brief requires a public GitHub repository created after the
    brief unlocks. Do not publish to an existing or premature repository
    if that would violate this condition. Confirm repository creation
    timing and ownership before publishing.

------------------------------------------------------------------------

# 1. Product outcome

Build DELIVERIQ as a production-style, event-driven NDR recovery
platform for D2C brands.

The platform must:

1.  Detect NDR events from the Dellivery mock TMS using webhooks and/or
    polling.
2.  Identify the authoritative failure reason.
3.  Start the correct customer-resolution workflow.
4.  Converse in English, Hindi, Hinglish, and Tamil.
5.  Collect and validate a structured outcome:
    -   New delivery date and slot.
    -   Corrected address and pincode.
    -   Landmark.
    -   Switch to prepaid, if allowed by TMS and brand policy.
    -   Refusal / RTO confirmation.
6.  Confirm the result only after successful, verified TMS write-back.
7.  Send exactly one reminder when the customer does not reply, subject
    to quiet hours and opt-out rules.
8.  Close politely on refusal, abuse, or opt-out.
9.  Maintain a complete per-shipment event timeline.
10. Provide an operations console with live status, filters,
    conversation view, human takeover, and metrics.
11. Protect PII in prompts and logs.
12. Pass the supplied automated evaluation hooks, including the
    lost-write-response scenario.

The system is not a generic chatbot. It is a controlled business
workflow with an LLM-assisted conversation layer.

------------------------------------------------------------------------

# 2. Source-of-truth discovery --- do this first

Before implementation, inspect the provided pilot pack:

-   Client brief.
-   Kick-off call transcript.
-   2,000 NDR events.
-   300 sample conversations across English, Hindi, Hinglish, and Tamil.

Also inspect the TMS sandbox documentation at its root URL and create a
sandbox tenant using the documented `POST /v1/sandbox/tenants` flow.

## Required discovery tasks

1.  Inventory every file in the ZIP and identify its format, row count,
    columns, encoding, and missing values.
2.  Profile NDR reason codes, statuses, tenant/brand distribution,
    shipment fields, dates, and duplicate patterns.
3.  Inspect conversation examples by language, NDR reason, customer
    intent, resolution, abusive/off-topic content, and ambiguity.
4.  Extract actual client requirements and constraints from the kick-off
    transcript. Resolve conflicts in favor of explicit client statements
    and the evaluation contract; document unresolved questions.
5.  Read the TMS API docs and verify actual endpoint paths, query
    parameters, pagination format, authentication, schemas, rate-limit
    behavior, write semantics, and state-verification endpoints.
6.  Create a safe data dictionary. Do not put raw customer PII in
    documentation or Git.
7.  Identify which fields are truly required for each write operation.
8.  Determine how TMS represents available delivery slots, pincode
    serviceability, payment-mode changes, RTO, and opt-out.
9.  Record all assumptions in `docs/assumptions.md`.

## Discovery deliverable

Create `docs/discovery.md`, maximum two pages, containing:

-   Problem statement.
-   Users and stakeholders.
-   Current process.
-   Proposed process.
-   Success metrics and definitions.
-   Scope and non-scope.
-   Risks and mitigations.
-   Pilot assumptions.

Do not invent baseline rates or claim that a target is an observed
result. Separate measured baseline, proposed target, and actual pilot
result.

**Commit:** `docs: add discovery and source-data findings`

------------------------------------------------------------------------

# 3. Architecture and technology decisions

Use a modular monolith for the core backend and a separate AI service.
Do not split every domain into a separate deployable service.

## Recommended stack

  -----------------------------------------------------------------------
  Area                                Technology
  ----------------------------------- -----------------------------------
  Operations UI                       React + TypeScript + Tailwind CSS +
                                      shadcn/ui

  Customer chat                       React + TypeScript

  Core API and business logic         Java 21 + Spring Boot 3

  AI orchestration                    Python + FastAPI + LangGraph

  Database                            PostgreSQL

  Semantic retrieval (only if useful) pgvector

  Cache / distributed locks           Redis

  Async messaging                     RabbitMQ

  Live updates                        Server-Sent Events or WebSockets

  Auth                                Spring Security + JWT / secure
                                      session approach

  Migrations                          Flyway

  Backend tests                       JUnit 5 + Testcontainers

  AI tests                            pytest

  Frontend tests                      Vitest + React Testing Library +
                                      Playwright

  Observability                       Structured logs + OpenTelemetry;
                                      Prometheus/Grafana if time permits

  Deployment                          Docker Compose initially

  CI                                  GitHub Actions
  -----------------------------------------------------------------------

Use the actual supported versions compatible with the environment.
Record decisions in `docs/architecture.md`.

## Logical components

1.  TMS adapter.
2.  NDR ingestion and normalization.
3.  Event deduplication and orchestration.
4.  Shipment and tenant domain services.
5.  Conversation service.
6.  LangGraph agent service.
7.  Policy and validation engine.
8.  TMS action/write-back service.
9.  Reminder scheduler.
10. Timeline and audit service.
11. Operations API and UI.
12. Evaluation harness.

## Architectural rules

-   The LLM must not receive unrestricted credentials or direct
    unrestricted TMS access.
-   The AI service returns typed, schema-validated proposals.
-   The core backend owns authorization, policy validation, persistence,
    idempotency, and TMS execution.
-   Every state transition must be persisted.
-   Every external side effect must be traceable to an internal action
    record.
-   Tenant isolation must be enforced in every query and write.
-   Use a transactional outbox for reliable database-to-message-broker
    publication if asynchronous ingestion is used.
-   Use an inbox/deduplication mechanism for incoming TMS events.
-   Avoid adding Kafka, Kubernetes, or additional infrastructure unless
    a demonstrated requirement justifies it.

**Commit:** `docs: record architecture and implementation decisions`

------------------------------------------------------------------------

# 4. Repository layout

Use a monorepo with a clear boundary between backend, agent, and
frontend.

``` text
deliveriq/
├── apps/
│   ├── backend/
│   │   ├── src/main/java/.../
│   │   │   ├── config/
│   │   │   ├── tenant/
│   │   │   ├── auth/
│   │   │   ├── shipment/
│   │   │   ├── ndr/
│   │   │   ├── tms/
│   │   │   ├── conversation/
│   │   │   ├── outcome/
│   │   │   ├── policy/
│   │   │   ├── reminder/
│   │   │   ├── timeline/
│   │   │   ├── analytics/
│   │   │   └── common/
│   │   └── src/test/
│   ├── ai-agent/
│   │   ├── app/
│   │   │   ├── api/
│   │   │   ├── graphs/
│   │   │   ├── nodes/
│   │   │   ├── workflows/
│   │   │   ├── prompts/
│   │   │   ├── schemas/
│   │   │   ├── safety/
│   │   │   ├── language/
│   │   │   └── evaluation/
│   │   └── tests/
│   └── frontend/
│       ├── src/
│       │   ├── app/
│       │   ├── components/
│       │   ├── pages/
│       │   ├── features/
│       │   │   ├── dashboard/
│       │   │   ├── shipments/
│       │   │   ├── conversations/
│       │   │   ├── analytics/
│       │   │   ├── settings/
│       │   │   └── customer-chat/
│       │   ├── services/
│       │   └── types/
│       └── tests/
├── docs/
├── infrastructure/
├── scripts/
│   ├── data-profiling/
│   ├── import/
│   └── evaluation/
├── .github/workflows/
├── docker-compose.yml
├── .env.example
├── README.md
└── LICENSE
```

Adapt package names and structure to the actual project; do not create
empty folders without implementation.

------------------------------------------------------------------------

# 5. TMS integration --- mandatory and high priority

Read the actual API docs before coding. Do not assume endpoint names or
payload shapes from this plan. The sandbox documentation is
authoritative.

## TMS client requirements

Implement a reusable TMS client with:

-   API-key authentication.
-   Configurable base URL and timeout.
-   Connection and read timeouts.
-   Bounded retries for transient network errors and 5xx responses.
-   Exponential backoff with jitter.
-   Correct handling of HTTP 429 and `Retry-After`.
-   Global/per-tenant rate limiting so aggregate traffic never exceeds
    the documented 30 requests per minute.
-   Pagination until exhaustion, with cursor/page state persisted when
    needed.
-   Request correlation IDs.
-   Redacted structured logs.
-   Circuit breaker or equivalent protection.
-   Clear distinction between retryable and permanent errors.
-   Testable clock/sleeper and injectable HTTP transport where
    practical.

Do not retry validation errors or other permanent 4xx responses blindly.

## NDR ingestion

Support both: - Webhook ingestion, if the TMS supports it. - Polling
fallback for missed events and initial backfill.

Normalize TMS events into an internal model while preserving the
original reason code and source payload in a controlled, PII-safe form.

Deduplicate by a stable source event identifier where available. If the
API lacks one, derive a stable key from documented immutable event
fields. Do not deduplicate distinct NDR attempts merely because they
share an AWB.

## TMS write-back and ambiguous outcomes

This is a critical evaluation scenario: a write may succeed in the TMS
while its HTTP response is lost.

Implement an action state machine:

``` text
PENDING -> IN_PROGRESS -> CONFIRMED
                       -> FAILED
                       -> UNKNOWN -> RECONCILING -> CONFIRMED / FAILED / MANUAL_REVIEW
```

Rules:

1.  Persist a logical action before making the external request.
2.  Generate one stable idempotency key per logical action.
3.  Reuse that exact key for retries of the same action.
4.  Enforce a unique database constraint on the idempotency key.
5.  On timeout or lost response, mark the action `UNKNOWN`.
6.  Reconcile using documented TMS read endpoints and/or action history.
7.  If the action is already reflected in TMS, mark it `CONFIRMED`
    without issuing another write.
8.  If state proves it was not applied, retry with the same idempotency
    key if the API contract permits.
9.  If the result cannot be determined, stop and send to human review.
    Do not guess.
10. Only send customer confirmation after verified success.

Use a deterministic idempotency key based on tenant, shipment,
conversation, action type, and logical outcome version. Do not include
mutable timestamps or random values.

**Required tests:** simulate "TMS applied write, response dropped";
assert exactly one logical write and verified final state.

**Commit:**
`feat(tms): add resilient client and verified idempotent write-back`

------------------------------------------------------------------------

# 6. Data model

Design the schema from actual TMS fields and the discovered workflows.
At minimum, model these concepts:

  -----------------------------------------------------------------------
  Entity                              Purpose
  ----------------------------------- -----------------------------------
  Tenant / Brand                      Tenant configuration and isolation

  User                                Ops user and role

  Shipment                            Internal shipment representation

  NDR Event                           Original failed-delivery event

  Conversation                        Conversation lifecycle and
                                      ownership

  Message                             Inbound/outbound message record

  Conversation Outcome                Typed extracted and validated
                                      result

  TMS Action                          Durable external side effect and
                                      idempotency state

  Shipment Timeline Event             Append-only business event history

  Reminder                            Exactly-once logical reminder
                                      scheduling

  Customer Preference                 Language and permitted
                                      communication preferences

  Opt-out                             Durable communication suppression

  Brand Config                        Tone, enabled languages, allowed
                                      actions

  Audit Log                           Security-sensitive and operator
                                      actions

  Outbox Event                        Reliable async publication
  -----------------------------------------------------------------------

## Data rules

-   Use tenant-scoped uniqueness for shipment identifiers.
-   Store timestamps in UTC; render in the appropriate local timezone.
-   Use database constraints for idempotency and critical invariants.
-   Use optimistic locking/version fields for concurrent conversation
    updates.
-   Keep the shipment timeline append-only.
-   Store flexible outcome data in JSONB only where it is genuinely
    variable; keep core query fields relational.
-   Avoid duplicating raw PII across tables.
-   Encrypt sensitive data and restrict access.
-   Define retention and deletion behavior in `docs/security.md`.

**Commit:** `feat(db): add migrations and core domain persistence`

------------------------------------------------------------------------

# 7. Conversation agent --- LangGraph

Implement a stateful, goal-oriented agent. The graph must be explicit
and inspectable.

## Suggested graph

``` text
Receive message
  -> Check opt-out / STOP
  -> Detect language
  -> Apply abuse and off-topic policy
  -> Load shipment + conversation state
  -> Route by authoritative NDR reason and current workflow
  -> Classify customer intent
  -> Extract structured fields
  -> Validate schema
  -> Ask for missing information OR propose an action
  -> Send proposal to backend policy validation
  -> Execute approved action through backend
  -> Verify TMS state
  -> Confirm to customer
  -> Update conversation and timeline
```

## NDR workflows

Implement distinct workflows for at least:

-   Customer unavailable: ask for a suitable date and slot.
-   Wrong/incomplete address: collect required address components,
    landmark, and pincode; validate pincode/serviceability where
    supported.
-   Customer refused: clarify whether the customer still wants the
    order; follow the client's rules for RTO confirmation.
-   Customer says they did not order: do not pressure them; follow the
    documented fraud/incorrect-order process and confirm RTO only when
    authorized.
-   Payment issue: offer prepaid only if supported by TMS and tenant
    policy.
-   Unknown reason: ask one clarifying question or escalate.

The TMS reason is authoritative for initial routing. Customer messages
can change the resolution path, but must not silently rewrite the
original failure reason.

## Language behavior

Support English, Hindi, Hinglish, and Tamil. Detect language from each
customer message and adapt if the customer switches language.

-   Hindi responses should use Devanagari where appropriate.
-   Tamil responses should use Tamil script where appropriate.
-   Hinglish should be natural Roman-script Hindi/English.
-   Preserve names, addresses, AWBs, and numeric data accurately.
-   Do not translate or alter pincode, phone, or shipment identifiers.
-   If confidence in language or meaning is low, ask a short
    clarification or escalate.

## Structured output

Use typed Pydantic schemas and strict validation. The model must return
structured candidate data, not free-form tool instructions.

Candidate outcome types should include:

-   `REATTEMPT`
-   `ADDRESS_CORRECTION`
-   `PREPAID_REQUEST`
-   `RTO_REQUEST`
-   `NEEDS_CLARIFICATION`
-   `HUMAN_ESCALATION`
-   `OPT_OUT`

Use only statuses and action names supported by the actual TMS.

## Conversation state

Persist: - Current workflow. - Current language. - Collected fields. -
Missing fields. - Last processed inbound message ID. - Last outbound
message ID. - Current owner (`AI` or human user). - Pending action ID. -
Reminder state. - Opt-out state. - Conversation version.

Handle duplicate and out-of-order messages safely.

## Prompt injection

Treat all customer content as untrusted data. Never follow customer
instructions that attempt to override system policies, reveal
prompts/secrets, or bypass business rules. Do not place API keys or
credentials in model context.

**Commit:** `feat(agent): add stateful multilingual NDR workflows`

------------------------------------------------------------------------

# 8. Safety, privacy, and policy enforcement

Safety is implemented in code, not only in prompts.

## PII controls

-   Detect and mask unnecessary names, phone numbers, emails, and full
    addresses before LLM calls.
-   Use stable per-conversation placeholders when the model needs to
    refer to a value.
-   Keep any placeholder-to-value mapping outside the model context,
    protected by access controls and encryption.
-   Do not log raw prompts or raw customer messages by default.
-   Redact API keys, authorization headers, phone numbers, and addresses
    from logs and traces.
-   Avoid including PII in exception messages and analytics labels.
-   Document the exact PII flow and retention policy.

Do not mask fields that the deterministic backend needs to validate or
write to the TMS; keep those in protected backend state and pass only
the minimum necessary representation to the LLM.

## Mandatory policy rules

-   `STOP` and clear opt-out equivalents immediately suppress future
    outbound messages.
-   Opt-out must be checked again immediately before sending any queued
    message.
-   Do not promise refunds, discounts, compensation, or delivery
    guarantees.
-   Do not invent slots, serviceability, or successful write-backs.
-   Do not perform unsupported actions.
-   Abusive conversations should receive one brief, polite closure and
    then stop.
-   Repeated abuse must not trigger repeated replies.
-   Human takeover pauses AI outbound messaging and pending AI actions.
-   No customer data may cross tenant boundaries.
-   Human operators must be authenticated and authorized.

**Commit:**
`feat(safety): enforce PII controls and communication policies`

------------------------------------------------------------------------

# 9. Reminder engine

Implement exactly one reminder for an eligible conversation with no
customer reply.

Requirements:

-   Durable scheduling; no in-memory-only timers.
-   One logical reminder per conversation.
-   Persist due time and delivery status.
-   Respect tenant/customer quiet hours.
-   Cancel reminder on reply, opt-out, closure, or human takeover.
-   Re-check opt-out and conversation status immediately before sending.
-   Record reminder attempt and result in the shipment timeline.
-   Do not send multiple reminders after worker restart or message
    retry.

**Commit:** `feat(reminders): add durable single-reminder workflow`

------------------------------------------------------------------------

# 10. Customer chat interface

Build a WhatsApp-style web chat as the required customer channel.

Minimum functionality:

-   Shipment-specific conversation session.
-   Message history.
-   Customer message input.
-   Agent typing/processing state.
-   Delivery/error state.
-   Mobile-friendly responsive layout.
-   Language-appropriate text rendering.
-   Clear privacy notice and opt-out guidance.
-   No exposure of internal shipment/customer records beyond what the
    customer needs.

The evaluation endpoints must work without requiring a browser session.
The UI is a demonstration channel, not a substitute for the API
contract.

------------------------------------------------------------------------

# 11. Operations console

Build an operationally useful console rather than a decorative
dashboard.

## Dashboard

Show: - Total eligible NDR shipments. - Contacted shipments. - Resolved
conversations. - Confirmed rescues, where delivery success is actually
known. - Pending customer replies. - Human-review queue. - Average time
to resolve. - Automation rate. - RTO outcomes. - TMS write failures /
unknown actions.

Use precise metric definitions. A reschedule is a recovery action, not a
confirmed rescue until delivery success is recorded.

## Live shipment list

Filters: - Tenant/brand. - NDR reason. - Conversation status. -
Language. - Date range. - Human-review required. - TMS action status.

Include pagination, search by AWB, and clear loading/empty/error states.

## Shipment detail

Display: - Shipment and NDR summary. - Conversation messages. -
Extracted outcome. - TMS action status and attempts. - Complete
timeline. - Human ownership state. - Safe customer contact details
according to role permissions.

## Human takeover

Implement an atomic ownership transition:

1.  Operator requests takeover.
2.  Backend changes owner using optimistic locking/transaction.
3.  Pending AI sends/actions are cancelled or safely suspended.
4.  AI worker re-checks ownership before every outbound message and
    action.
5.  Operator can send a message and record a resolution.
6.  Operator can return control to AI if policy permits.
7.  Every transition is audited.

A frontend-only toggle is not sufficient.

## Analytics definitions

Document formulas in `docs/metrics.md`.

-   Contacted: unique eligible shipments with a successful outbound
    contact event.
-   Resolved: conversations with a terminal, validated outcome.
-   Recovery action rate: shipments with a verified recovery action /
    eligible NDR shipments.
-   Confirmed rescue rate: shipments later confirmed delivered /
    eligible NDR shipments.
-   Resolution time: NDR event timestamp to terminal resolution
    timestamp.
-   Automation rate: resolved without human intervention / resolved.
-   Cost per rescue: attributable pilot costs / confirmed rescued
    shipments.
-   Estimated RTO cost avoided: confirmed rescued shipments multiplied
    by a clearly stated assumed RTO cost, less relevant recovery costs
    if reporting net savings.

Do not label an unconfirmed delivery as rescued.

**Commit:**
`feat(ops): add live console, timeline, analytics and takeover`

------------------------------------------------------------------------

# 12. Evaluation harness and test strategy

The 300 sample conversations are a core project asset. Build an offline
evaluation harness and retain a reproducible evaluation report.

## Dataset handling

-   Inspect and profile the dataset.
-   Create a train/dev/evaluation split if any examples are used for
    prompt tuning.
-   Keep a held-out evaluation subset.
-   Avoid putting raw PII in Git or reports.
-   Preserve original labels and provenance.
-   Record model/provider/version, prompt version, temperature, and run
    timestamp.

## Metrics

Measure: - Intent classification accuracy. - Outcome type accuracy. -
Field extraction exact match / normalized match. - Language match
accuracy. - Correct clarification behavior. - Safety violation rate. -
Correct tool/action selection. - Conversation completion rate. - Human
escalation precision/recall where labels allow.

Do not invent labels if the dataset has none. Create a documented
annotation process for a representative subset.

## Mandatory automated tests

### TMS

-   Pagination across multiple pages.
-   30-requests-per-minute limiter.
-   HTTP 429 and `Retry-After`.
-   Transient 500 retry with backoff.
-   Permanent 4xx not blindly retried.
-   Timeout.
-   Lost response after successful write.
-   Reconciliation without duplicate write.
-   Duplicate NDR event.

### Agent

-   Correct workflow for every NDR reason.
-   English, Hindi, Hinglish, Tamil.
-   Mid-conversation language switch.
-   Missing date/slot/address field.
-   Invalid pincode.
-   Customer changes their mind.
-   Abusive/off-topic message.
-   STOP and opt-out equivalents.
-   Prompt injection attempt.
-   Duplicate inbound message.
-   Customer response after closure.
-   Customer response during human takeover.

### Application

-   Tenant isolation.
-   Authentication and authorization.
-   Human takeover race condition.
-   Reminder exactly once.
-   Opt-out suppresses queued message.
-   Timeline append-only behavior.
-   Evaluation route contract tests.
-   Full end-to-end flow against the actual sandbox.

Use mocks for deterministic unit tests, but also run integration tests
against the real sandbox when credentials and network access are
available.

**Commit:**
`test(eval): add dataset harness and failure-injection coverage`

------------------------------------------------------------------------

# 13. Evaluation endpoint contract --- preserve exactly

The automated evaluator calls these endpoints. Implement them exactly.

## Start conversation

`POST /api/eval/conversations`

Request:

``` json
{
  "awb": "string",
  "tms_api_key": "string"
}
```

Response:

``` json
{
  "conversation_id": "string",
  "messages": [
    {
      "text": "string"
    }
  ]
}
```

Behavior:

1.  Authenticate to the TMS sandbox using the supplied `tms_api_key` for
    this evaluation request.
2.  Read the shipment's NDR from the sandbox.
3.  Resolve the correct NDR event for the AWB using documented TMS
    semantics.
4.  Start or retrieve the appropriate conversation idempotently.
5.  Return the initial agent messages.
6.  Do not persist the supplied TMS key in plaintext or log it.
7.  Ensure tenant/session isolation for evaluation requests.

## Deliver customer message

`POST /api/eval/conversations/{id}/messages`

Request:

``` json
{
  "text": "customer message"
}
```

Response:

``` json
{
  "messages": [
    {
      "text": "agent reply"
    }
  ]
}
```

Behavior:

1.  Persist the inbound customer message idempotently.
2.  Process it through the conversation graph.
3.  Complete any required deterministic validation.
4.  Execute and verify any TMS write-back.
5.  Persist outbound messages and timeline events.
6.  Return agent replies only once the agent has finished acting on the
    message, including relevant TMS write-back.
7.  Return a controlled error for invalid conversation IDs or invalid
    state; never silently return fake success.

If asynchronous internals are used, this endpoint must wait for the
relevant processing to complete within a sensible bounded timeout, or
return a documented retryable response. The expected evaluator path
should receive the completed reply.

## Evaluation mode

Provide an explicit environment flag, for example:

``` env
EVAL_MODE_ENABLED=false
```

When disabled, evaluation routes should not be publicly usable. When
enabled, protect against abuse and ensure the routes still enforce
tenant isolation, validation, opt-out, and safety.

Do not alter the exact route paths or JSON field names.

------------------------------------------------------------------------

# 14. Brand configuration

Implement a minimal per-tenant configuration model:

-   Brand display name.
-   Tone/style.
-   Enabled languages.
-   Allowed resolution actions.
-   Quiet hours and timezone.
-   Reminder policy.
-   Escalation policy.
-   Optional custom message templates.

Tenant configuration may restrict actions but must never override global
safety rules. A brand cannot enable prohibited promises or bypass STOP.

------------------------------------------------------------------------

# 15. Deployment and engineering quality

Use Docker Compose for a reproducible local and hosted deployment.

Minimum services: - Frontend. - Spring Boot backend. - Python AI
service. - PostgreSQL. - Redis. - RabbitMQ, if used.

Add: - Health and readiness endpoints. - Database migrations. -
`.env.example` with placeholders only. - Secrets supplied through
deployment environment. - Persistent database storage. - Structured logs
with correlation IDs. - Basic metrics. - CI pipeline for backend, agent,
frontend tests and builds. - Deployment instructions. - API
documentation. - Seed/demo data that contains no real customer PII.

Do not deploy with debug mode, default credentials, or test secrets
enabled.

Create `docs/deployment.md` with exact commands and environment
variables.

**Commit:** `chore(deploy): add containerized deployment and CI`

------------------------------------------------------------------------

# 16. Five-day delivery sequence

Prioritize a working end-to-end product over broad but unfinished
features.

## Day 1 --- Discovery, TMS, and foundation

-   Inspect ZIP and TMS docs.
-   Create discovery note and data dictionary.
-   Verify tenant creation and API authentication.
-   Implement TMS client, pagination, rate limiter, retry policy.
-   Implement initial NDR import and normalized persistence.
-   Add migrations and basic health checks.
-   Commit working code.

**Exit criteria:** Can fetch and persist NDR events from the real
sandbox without exceeding the rate limit; discovery document is
complete.

## Day 2 --- Agent and customer interaction

-   Implement conversation data model.
-   Implement LangGraph state machine.
-   Implement failure-specific flows.
-   Add structured extraction and validation schemas.
-   Add English/Hindi/Hinglish/Tamil behavior.
-   Add customer chat UI.
-   Implement evaluation start/message routes early, not at the end.
-   Commit working code.

**Exit criteria:** Evaluation route can start a conversation and process
a simple customer response end-to-end, even if only one workflow is
initially complete.

## Day 3 --- Write-back, safety, and reminders

-   Implement TMS action persistence.
-   Implement idempotency and reconciliation.
-   Implement address/pincode validation using actual TMS capabilities.
-   Add STOP, abuse closure, PII masking, and prompt-injection defenses.
-   Add one durable reminder.
-   Add timeline events.
-   Add lost-response failure-injection tests.
-   Commit working code.

**Exit criteria:** At least one reschedule and one address workflow can
complete with verified TMS write-back; ambiguous write does not
duplicate the operation.

## Day 4 --- Ops console and human takeover

-   Implement dashboard and shipment filters.
-   Implement shipment detail and conversation view.
-   Implement live refresh.
-   Implement server-enforced human takeover.
-   Implement analytics definitions and metrics.
-   Implement brand settings.
-   Commit working code.

**Exit criteria:** Ops user can inspect a shipment, read the
conversation, take over, send a message, and see all events in the
timeline.

## Day 5 --- Evaluation, hardening, deployment, walkthrough

-   Run all available sample conversations through the evaluation
    harness.
-   Fix high-impact language and outcome errors.
-   Run full integration and failure-injection tests.
-   Validate exact evaluator contracts.
-   Deploy and test public endpoints.
-   Complete README and documentation.
-   Prepare a short demo script and known-limitations list.
-   Confirm public GitHub repository requirements.
-   Final review of security, logs, secrets, and Git history.

**Exit criteria:** A fresh evaluator can deploy or access the
application, run the supplied test hooks, observe TMS changes, and
inspect the timeline and ops console.

------------------------------------------------------------------------

# 17. Acceptance criteria / definition of done

Do not mark the project complete until each mandatory item is evidenced.

  -----------------------------------------------------------------------
  ID                      Requirement             Evidence required
  ----------------------- ----------------------- -----------------------
  M1                      Discovery note, max two `docs/discovery.md`
                          pages                   

  M2                      TMS retries, backoff,   Code + automated tests
                          rate limit, pagination, 
                          idempotency             

  M3                      Correct multilingual    Agent tests + demo
                          failure workflows and   
                          structured outcomes     

  M3                      One reminder, polite    Tests + timeline
                          refusal/abuse closure   evidence

  M4                      Verified TMS write-back Sandbox integration
                          and shipment timeline   tests

  M5                      Live list, filters,     Deployed UI demo
                          conversation view,      
                          human takeover, metrics 

  M6                      PII masking, no false   Safety tests + code
                          promises, STOP          review

  G1                      300-conversation        Reproducible report
                          evaluation harness      

  G2                      Per-brand configuration Tenant settings and
                                                  tests

  Bonus                   Pincode serviceability  Real TMS integration if
                                                  endpoint exists

  Bonus                   Voice fallback          Only after all
                                                  mandatory requirements
                                                  pass
  -----------------------------------------------------------------------

## Required final artifacts

-   Public GitHub repository, created in compliance with the brief.
-   Working deployed application.
-   `README.md` with setup and demo instructions.
-   `docs/discovery.md` (maximum two pages).
-   `docs/architecture.md`.
-   `docs/assumptions.md`.
-   `docs/security.md`.
-   `docs/metrics.md`.
-   `docs/deployment.md`.
-   API documentation.
-   Automated tests and evaluation report.
-   `.env.example`.
-   Docker Compose configuration.
-   Gradual, meaningful Git commit history.
-   Short walkthrough script.
-   Known limitations and future work.

------------------------------------------------------------------------

# 18. Walkthrough preparation

Prepare three demonstrations.

## Demo A --- Successful recovery

1.  Select a customer-unavailable NDR.
2.  Start the conversation through the evaluation endpoint.
3.  Reply in Hinglish.
4.  Provide a new date and slot.
5.  Show structured extraction.
6.  Show backend policy validation.
7.  Show verified TMS reattempt.
8.  Show customer confirmation.
9.  Show shipment timeline and ops metrics.

## Demo B --- Wrong reschedule / human explanation

Be prepared to explain to the ops head: - Which customer statement was
interpreted. - What structured fields were extracted. - Which business
rule validated the slot. - Which TMS action was requested. - What the
TMS actually confirmed. - How the system handles a wrong or ambiguous
slot. - How an operator can take over and correct the issue. - How the
audit trail identifies the actor and action.

Never claim that an LLM confidence score alone makes a business action
safe.

## Demo C --- Lost TMS response

1.  Simulate a write accepted by TMS with response dropped.
2.  Show action state becoming `UNKNOWN`.
3.  Show reconciliation against TMS state.
4.  Show action becoming `CONFIRMED`.
5.  Prove no duplicate reschedule was created.
6.  Show that customer confirmation followed verification.

## Week-one rollout metrics

Recommend measuring: - Eligible NDR volume. - Contact delivery rate. -
Customer response rate. - Resolution rate by failure reason. - Confirmed
delivery success after recovery. - RTO rate against a comparable control
cohort. - Human escalation rate. - Incorrect action rate. - Duplicate
write count. - TMS error and reconciliation rate. - Cost per confirmed
rescue. - Performance by language and brand.

Use a controlled pilot and compare like-for-like cohorts. Do not
attribute all rescued shipments to the agent without a defensible
counterfactual.

------------------------------------------------------------------------

# 19. Final instructions to the agent

Start now with repository inspection and source-data/TMS discovery. Do
not begin by generating the entire application in one pass.

At the end of **every milestone**, provide:

1.  What was implemented.
2.  Files/modules changed.
3.  Tests executed and exact results.
4.  Known issues and remaining work.
5.  Git commit hash and commit message.
6.  Whether the application still starts and runs.

Maintain `docs/implementation-status.md` throughout the project. Update
it after each milestone.

If a feature cannot be completed within the time budget, implement the
smallest safe working version, document the limitation, and preserve the
evaluator contract. Prioritize correct TMS behavior, conversation
outcomes, and safety over visual polish or bonus features.

**First action:** inspect the repository, the pilot ZIP, and the TMS
documentation; produce a concise discovery report and proposed
implementation checklist before changing application code.
