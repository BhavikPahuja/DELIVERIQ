"""Typed Pydantic contracts shared between the backend and AI agent."""

from __future__ import annotations

from enum import Enum
from typing import Any, Dict, List, Optional

from pydantic import BaseModel, Field


class Language(str, Enum):
    ENGLISH = "en"
    HINDI = "hi"
    HINGLISH = "hinglish"
    TAMIL = "ta"


class NdrReason(str, Enum):
    CUSTOMER_UNAVAILABLE = "CUSTOMER_UNAVAILABLE"
    WRONG_OR_INCOMPLETE_ADDRESS = "WRONG_OR_INCOMPLETE_ADDRESS"
    CUSTOMER_REFUSED = "CUSTOMER_REFUSED"
    DID_NOT_ORDER = "DID_NOT_ORDER"
    PAYMENT_ISSUE = "PAYMENT_ISSUE"
    UNKNOWN = "UNKNOWN"


class OutcomeType(str, Enum):
    REATTEMPT = "REATTEMPT"
    ADDRESS_CORRECTION = "ADDRESS_CORRECTION"
    PREPAID_REQUEST = "PREPAID_REQUEST"
    RTO_REQUEST = "RTO_REQUEST"
    NEEDS_CLARIFICATION = "NEEDS_CLARIFICATION"
    HUMAN_ESCALATION = "HUMAN_ESCALATION"
    OPT_OUT = "OPT_OUT"
    ABUSE_CLOSED = "ABUSE_CLOSED"


class ConversationOwner(str, Enum):
    AI = "AI"
    HUMAN = "HUMAN"


class ActionProposal(BaseModel):
    outcome_type: OutcomeType
    action_name: str
    payload: Dict[str, Any] = Field(default_factory=dict)
    requires_backend_validation: bool = True


class ConversationState(BaseModel):
    conversation_id: str
    tenant_id: str = "default"
    awb: str
    ndr_reason: NdrReason = NdrReason.UNKNOWN
    source_reason_code: Optional[str] = None
    current_workflow: str = "INITIAL"
    current_language: Language = Language.ENGLISH
    owner: ConversationOwner = ConversationOwner.AI
    status: str = "OPEN"
    opted_out: bool = False
    abuse_count: int = 0
    collected_fields: Dict[str, Any] = Field(default_factory=dict)
    missing_fields: List[str] = Field(default_factory=list)
    allowed_actions: List[str] = Field(
        default_factory=lambda: [
            "REATTEMPT",
            "ADDRESS_CORRECTION",
            "PREPAID_REQUEST",
            "RTO_REQUEST",
        ]
    )
    enabled_languages: List[Language] = Field(
        default_factory=lambda: [
            Language.ENGLISH,
            Language.HINDI,
            Language.HINGLISH,
            Language.TAMIL,
        ]
    )
    brand_display_name: str = "Dellivery Partner"
    last_processed_message_id: Optional[str] = None
    pending_action_id: Optional[str] = None
    version: int = 0


class StartConversationRequest(BaseModel):
    state: ConversationState


class ProcessMessageRequest(BaseModel):
    state: ConversationState
    message_id: Optional[str] = None
    text: str = Field(min_length=1, max_length=2000)


class AgentResponse(BaseModel):
    state: ConversationState
    reply_messages: List[str] = Field(default_factory=list)
    detected_language: Language
    intent: str
    outcome_type: OutcomeType
    extracted_fields: Dict[str, Any] = Field(default_factory=dict)
    proposal: Optional[ActionProposal] = None
    safety_flags: List[str] = Field(default_factory=list)
    should_close: bool = False
    suppress_reply: bool = False
    masked_input: str = ""
    prompt_version: str = "v1.0.0"
