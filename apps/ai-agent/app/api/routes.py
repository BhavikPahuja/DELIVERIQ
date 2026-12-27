"""FastAPI routes for the DELIVERIQ AI Agent service."""

from __future__ import annotations

from fastapi import APIRouter, Header, HTTPException

from app.config import settings
from app.graphs.ndr_graph import process_message, start_conversation
from app.schemas.contracts import (
    AgentResponse,
    ProcessMessageRequest,
    StartConversationRequest,
)

router = APIRouter()


def _verify_internal_token(token: str | None) -> None:
    if settings.internal_token and token != settings.internal_token:
        raise HTTPException(status_code=401, detail="Invalid internal service token")


@router.get("/health")
def health() -> dict:
    return {
        "status": "ok",
        "service": "deliveriq-ai-agent",
        "provider": settings.llm_provider,
        "prompt_version": settings.prompt_version,
    }


@router.post("/v1/agent/start", response_model=AgentResponse)
def api_start(
    req: StartConversationRequest,
    x_internal_token: str | None = Header(default=None),
) -> AgentResponse:
    _verify_internal_token(x_internal_token)
    return start_conversation(req.state)


@router.post("/v1/agent/message", response_model=AgentResponse)
def api_message(
    req: ProcessMessageRequest,
    x_internal_token: str | None = Header(default=None),
) -> AgentResponse:
    _verify_internal_token(x_internal_token)
    return process_message(req.state, req.text, message_id=req.message_id)
