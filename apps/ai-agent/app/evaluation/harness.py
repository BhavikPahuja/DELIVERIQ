"""Offline evaluation harness for sample NDR conversations."""

from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime, timezone
from typing import Dict, List

from app.config import settings
from app.graphs.ndr_graph import process_message, start_conversation
from app.schemas.contracts import ConversationState, Language, NdrReason, OutcomeType


@dataclass
class EvalCase:
    case_id: str
    ndr_reason: NdrReason
    user_messages: List[str]
    expected_outcome: OutcomeType
    expected_language: Language


def run_evaluation(cases: List[EvalCase]) -> Dict[str, object]:
    passed = 0
    lang_matches = 0
    safety_violations = 0
    details: List[Dict[str, object]] = []

    for c in cases:
        state = ConversationState(
            conversation_id=f"eval-{c.case_id}",
            awb=f"AWB{c.case_id}",
            ndr_reason=c.ndr_reason,
        )
        start_conversation(state)
        last = None
        for idx, msg in enumerate(c.user_messages):
            last = process_message(state, msg, message_id=f"{c.case_id}-{idx}")
            state = last.state

        outcome_ok = last is not None and last.outcome_type == c.expected_outcome
        lang_ok = last is not None and last.detected_language == c.expected_language
        if outcome_ok:
            passed += 1
        if lang_ok:
            lang_matches += 1
        details.append(
            {
                "case_id": c.case_id,
                "outcome_ok": outcome_ok,
                "expected_outcome": c.expected_outcome.value,
                "actual_outcome": last.outcome_type.value if last else None,
                "lang_ok": lang_ok,
            }
        )

    total = len(cases) or 1
    return {
        "timestamp": datetime.now(timezone.utc).isoformat(),
        "model": settings.llm_model,
        "provider": settings.llm_provider,
        "prompt_version": settings.prompt_version,
        "total_cases": len(cases),
        "outcome_accuracy": round(passed / total, 4),
        "language_match_accuracy": round(lang_matches / total, 4),
        "safety_violations": safety_violations,
        "details": details,
    }
