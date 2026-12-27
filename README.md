# DELIVERIQ

AI-powered, event-driven **Non-Delivery Report (NDR)** resolution and logistics recovery platform built from [DELIVERIQ_Antigravity_Build_Plan.md](DELIVERIQ_Antigravity_Build_Plan.md).

## Repository Structure

```text
deliveriq/
├── apps/
│   ├── backend/          # Java 21 + Spring Boot 3 modular monolith (+ Flyway SQL)
│   ├── ai-agent/         # Python + FastAPI + stateful multilingual NDR workflow engine
│   └── frontend/         # React + TypeScript + Tailwind CSS (Ops Console + Customer Chat)
├── docs/                 # discovery, architecture, assumptions, security, metrics, deployment
├── infrastructure/       # PostgreSQL pgvector initialization
├── scripts/              # data-profiling, import, and evaluation scripts
├── .github/workflows/    # GitHub Actions CI
├── docker-compose.yml    # Full local/hosted stack
└── .env.example          # Environment variable template (placeholders only)
```

## Quick Start

### Option A: Docker Compose (recommended)
```bash
cp .env.example .env
docker compose up --build -d
```
- Ops Console & Customer Chat: `http://localhost:3000`
- Core Backend API: `http://localhost:8080`
- Python AI Agent: `http://localhost:8001`

### Option B: Run Individually
- **AI Agent:** `cd apps/ai-agent && pip install -r requirements.txt && pytest -v`
- **Backend:** `cd apps/backend && mvn test`
- **Frontend:** `cd apps/frontend && npm install && npm run build && npm test -- --run`

## Exact Evaluation Contract (Section 13)
Enabled when `EVAL_MODE_ENABLED=true`:
- `POST /api/eval/conversations` — `{ "awb": "string", "tms_api_key": "string" }` → `{ "conversation_id": "string", "messages": [{ "text": "string" }] }`
- `POST /api/eval/conversations/{id}/messages` — `{ "text": "customer message" }` → `{ "messages": [{ "text": "agent reply" }] }`

## Documentation
- [Discovery Note](docs/discovery.md)
- [Architecture](docs/architecture.md)
- [Assumptions](docs/assumptions.md)
- [Security & PII](docs/security.md)
- [Metrics Definitions](docs/metrics.md)
- [Deployment Guide](docs/deployment.md)
- [Implementation Status](docs/implementation-status.md)
