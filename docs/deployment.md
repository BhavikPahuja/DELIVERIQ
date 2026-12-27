# DELIVERIQ — Deployment Guide

## Local Development (Docker Compose)
```bash
cp .env.example .env
# Fill in TMS_BASE_URL, TMS_API_KEY, JWT_SECRET, AI_AGENT_INTERNAL_TOKEN
docker compose up --build -d
```

Services started:
- Frontend (Ops Console + Customer Chat): `http://localhost:3000`
- Core Backend API: `http://localhost:8080` (Health: `/actuator/health`)
- Python AI Agent: `http://localhost:8001` (Health: `/health`)
- PostgreSQL (pgvector): `localhost:5432`
- Redis: `localhost:6379`
- RabbitMQ Management: `http://localhost:15672`

## Running Services Individually (without Docker)

### 1. AI Agent (`apps/ai-agent`)
```bash
cd apps/ai-agent
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload
pytest -v
```

### 2. Core Backend (`apps/backend`)
```bash
cd apps/backend
mvn spring-boot:run
mvn test
```

### 3. Frontend (`apps/frontend`)
```bash
cd apps/frontend
npm install
npm run dev
npm run build
npm test -- --run
```

## Required Environment Variables
See `.env.example` for the complete list. Never deploy with `EVAL_MODE_ENABLED=true` unprotected, debug logging, or default credentials.
