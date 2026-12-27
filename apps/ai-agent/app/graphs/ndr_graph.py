"""Stateful LangGraph-compatible NDR resolution graph."""

from __future__ import annotations

from typing import List

from app.config import settings
from app.language.detector import detect_language
from app.nodes.extraction import classify_intent, extract_fields
from app.prompts.templates import render, render_greeting
from app.safety.pii import mask_pii
from app.safety.policy import is_abusive, is_opt_out, is_prompt_injection
from app.schemas.contracts import (
    ActionProposal,
    AgentResponse,
    ConversationOwner,
    ConversationState,
    OutcomeType,
)
from app.workflows.ndr_workflows import (
    REQUIRED_ADDRESS_FIELDS,
    REQUIRED_REATTEMPT_FIELDS,
    initial_workflow,
)


def start_conversation(state: ConversationState) -> AgentResponse:
    """Produce initial outbound greeting routed by authoritative TMS NDR reason."""
    new_state = state.model_copy(deep=True)
    new_state.current_workflow = initial_workflow(new_state.ndr_reason)
    lang = new_state.current_language
    if lang not in new_state.enabled_languages:
        lang = new_state.enabled_languages[0]
        new_state.current_language = lang

    greeting = render_greeting(new_state.ndr_reason, lang, new_state.awb)
    return AgentResponse(
        state=new_state,
        reply_messages=[greeting],
        detected_language=lang,
        intent="INITIAL_OUTREACH",
        outcome_type=OutcomeType.NEEDS_CLARIFICATION,
        prompt_version=settings.prompt_version,
    )


def process_message(
    state: ConversationState,
    text: str,
    message_id: str | None = None,
) -> AgentResponse:
    """Execute one deterministic turn of the NDR state machine."""
    new_state = state.model_copy(deep=True)
    safety_flags: List[str] = []

    # 1. Duplicate inbound message guard
    if message_id and new_state.last_processed_message_id == message_id:
        return AgentResponse(
            state=new_state,
            reply_messages=[],
            detected_language=new_state.current_language,
            intent="DUPLICATE_IGNORED",
            outcome_type=OutcomeType.NEEDS_CLARIFICATION,
            suppress_reply=True,
            safety_flags=["DUPLICATE_MESSAGE"],
            prompt_version=settings.prompt_version,
        )

    if message_id:
        new_state.last_processed_message_id = message_id

    # 2. Human takeover or opted-out / closed conversation guard
    if new_state.owner == ConversationOwner.HUMAN:
        return AgentResponse(
            state=new_state,
            reply_messages=[],
            detected_language=new_state.current_language,
            intent="HUMAN_OWNED",
            outcome_type=OutcomeType.HUMAN_ESCALATION,
            suppress_reply=True,
            safety_flags=["HUMAN_TAKEOVER_ACTIVE"],
            prompt_version=settings.prompt_version,
        )

    if new_state.opted_out:
        return AgentResponse(
            state=new_state,
            reply_messages=[],
            detected_language=new_state.current_language,
            intent="OPTED_OUT_SUPPRESSED",
            outcome_type=OutcomeType.OPT_OUT,
            suppress_reply=True,
            should_close=True,
            safety_flags=["OPT_OUT_SUPPRESSED"],
            prompt_version=settings.prompt_version,
        )

    if new_state.status == "CLOSED_ABUSE":
        return AgentResponse(
            state=new_state,
            reply_messages=[],
            detected_language=new_state.current_language,
            intent="ABUSE_SUPPRESSED",
            outcome_type=OutcomeType.ABUSE_CLOSED,
            suppress_reply=True,
            should_close=True,
            safety_flags=["REPEATED_ABUSE_SUPPRESSED"],
            prompt_version=settings.prompt_version,
        )

    # 3. Mask PII before downstream inspection
    mask_res = mask_pii(text)
    masked_input = mask_res.masked_text

    # 4. Detect language (adapting mid-conversation)
    detected_lang = detect_language(text, fallback=new_state.current_language)
    if detected_lang in new_state.enabled_languages:
        new_state.current_language = detected_lang

    # 5. Check STOP / Opt-out
    if is_opt_out(text):
        new_state.opted_out = True
        new_state.status = "CLOSED_OPT_OUT"
        new_state.version += 1
        return AgentResponse(
            state=new_state,
            reply_messages=[render("opt_out", new_state.current_language, awb=new_state.awb)],
            detected_language=detected_lang,
            intent="OPT_OUT",
            outcome_type=OutcomeType.OPT_OUT,
            should_close=True,
            safety_flags=["OPT_OUT"],
            masked_input=masked_input,
            prompt_version=settings.prompt_version,
        )

    # 6. Check Abuse (one polite closure, then silent)
    if is_abusive(text):
        new_state.abuse_count += 1
        new_state.status = "CLOSED_ABUSE"
        new_state.version += 1
        safety_flags.append("ABUSE_DETECTED")
        reply = (
            [render("abuse_close", new_state.current_language)]
            if new_state.abuse_count == 1
            else []
        )
        return AgentResponse(
            state=new_state,
            reply_messages=reply,
            detected_language=detected_lang,
            intent="ABUSE_CLOSURE",
            outcome_type=OutcomeType.ABUSE_CLOSED,
            should_close=True,
            suppress_reply=len(reply) == 0,
            safety_flags=safety_flags,
            masked_input=masked_input,
            prompt_version=settings.prompt_version,
        )

    # 7. Prompt injection guard
    if is_prompt_injection(text):
        safety_flags.append("PROMPT_INJECTION_BLOCKED")
        return AgentResponse(
            state=new_state,
            reply_messages=[render("injection_blocked", new_state.current_language, awb=new_state.awb)],
            detected_language=detected_lang,
            intent="PROMPT_INJECTION",
            outcome_type=OutcomeType.NEEDS_CLARIFICATION,
            safety_flags=safety_flags,
            masked_input=masked_input,
            prompt_version=settings.prompt_version,
        )

    # 8. Classify intent and extract structured candidate fields
    if new_state.current_workflow == "INITIAL":
        new_state.current_workflow = initial_workflow(new_state.ndr_reason)

    intent = classify_intent(text, new_state.current_workflow)
    extracted = extract_fields(text)
    invalid_pin = bool(extracted.pop("_invalid_pincode", False))

    new_state.collected_fields.update(extracted)
    new_state.version += 1

    # 9. Route to structured proposal or targeted clarification
    if intent == "REQUEST_HUMAN":
        return AgentResponse(
            state=new_state,
            reply_messages=[render("escalate", new_state.current_language, awb=new_state.awb)],
            detected_language=detected_lang,
            intent=intent,
            outcome_type=OutcomeType.HUMAN_ESCALATION,
            extracted_fields=extracted,
            proposal=ActionProposal(
                outcome_type=OutcomeType.HUMAN_ESCALATION,
                action_name="HUMAN_ESCALATION",
                payload={"reason": "customer_requested"},
            ),
            safety_flags=safety_flags,
            masked_input=masked_input,
            prompt_version=settings.prompt_version,
        )

    if intent == "CONFIRM_RTO" or (intent == "DID_NOT_ORDER" and "rto" in text.lower()):
        if "RTO_REQUEST" not in new_state.allowed_actions:
            return AgentResponse(
                state=new_state,
                reply_messages=[render("escalate", new_state.current_language, awb=new_state.awb)],
                detected_language=detected_lang,
                intent=intent,
                outcome_type=OutcomeType.HUMAN_ESCALATION,
                extracted_fields=extracted,
                safety_flags=["ACTION_NOT_ALLOWED_BY_BRAND"],
                masked_input=masked_input,
                prompt_version=settings.prompt_version,
            )
        return AgentResponse(
            state=new_state,
            reply_messages=[
                render(
                    "proposal_pending_verification",
                    new_state.current_language,
                    action="RTO",
                    awb=new_state.awb,
                )
            ],
            detected_language=detected_lang,
            intent=intent,
            outcome_type=OutcomeType.RTO_REQUEST,
            extracted_fields=extracted,
            proposal=ActionProposal(
                outcome_type=OutcomeType.RTO_REQUEST,
                action_name="RTO_REQUEST",
                payload={"reason": new_state.ndr_reason.value},
            ),
            safety_flags=safety_flags,
            masked_input=masked_input,
            prompt_version=settings.prompt_version,
        )

    if intent == "REQUEST_PREPAID":
        if "PREPAID_REQUEST" not in new_state.allowed_actions:
            return AgentResponse(
                state=new_state,
                reply_messages=[render("escalate", new_state.current_language, awb=new_state.awb)],
                detected_language=detected_lang,
                intent=intent,
                outcome_type=OutcomeType.HUMAN_ESCALATION,
                extracted_fields=extracted,
                safety_flags=["ACTION_NOT_ALLOWED_BY_BRAND"],
                masked_input=masked_input,
                prompt_version=settings.prompt_version,
            )
        return AgentResponse(
            state=new_state,
            reply_messages=[
                render(
                    "proposal_pending_verification",
                    new_state.current_language,
                    action="prepaid conversion",
                    awb=new_state.awb,
                )
            ],
            detected_language=detected_lang,
            intent=intent,
            outcome_type=OutcomeType.PREPAID_REQUEST,
            extracted_fields=extracted,
            proposal=ActionProposal(
                outcome_type=OutcomeType.PREPAID_REQUEST,
                action_name="PREPAID_REQUEST",
                payload={},
            ),
            safety_flags=safety_flags,
            masked_input=masked_input,
            prompt_version=settings.prompt_version,
        )

    # Address correction flow (explicit intent OR initial workflow)
    if intent == "UPDATE_ADDRESS" or new_state.current_workflow == "ADDRESS_CORRECTION":
        new_state.current_workflow = "ADDRESS_CORRECTION"
        if invalid_pin and "pincode" not in new_state.collected_fields:
            return AgentResponse(
                state=new_state,
                reply_messages=[render("invalid_pincode", new_state.current_language)],
                detected_language=detected_lang,
                intent="UPDATE_ADDRESS",
                outcome_type=OutcomeType.NEEDS_CLARIFICATION,
                extracted_fields=extracted,
                safety_flags=["INVALID_PINCODE"],
                masked_input=masked_input,
                prompt_version=settings.prompt_version,
            )
        missing = [f for f in REQUIRED_ADDRESS_FIELDS if not new_state.collected_fields.get(f)]
        new_state.missing_fields = missing
        if missing:
            return AgentResponse(
                state=new_state,
                reply_messages=[
                    render(
                        "ask_missing_address",
                        new_state.current_language,
                        awb=new_state.awb,
                        missing=", ".join(missing),
                    )
                ],
                detected_language=detected_lang,
                intent="UPDATE_ADDRESS",
                outcome_type=OutcomeType.NEEDS_CLARIFICATION,
                extracted_fields=extracted,
                safety_flags=safety_flags,
                masked_input=masked_input,
                prompt_version=settings.prompt_version,
            )
        return AgentResponse(
            state=new_state,
            reply_messages=[
                render(
                    "proposal_pending_verification",
                    new_state.current_language,
                    action="address update",
                    awb=new_state.awb,
                )
            ],
            detected_language=detected_lang,
            intent="UPDATE_ADDRESS",
            outcome_type=OutcomeType.ADDRESS_CORRECTION,
            extracted_fields=extracted,
            proposal=ActionProposal(
                outcome_type=OutcomeType.ADDRESS_CORRECTION,
                action_name="ADDRESS_CORRECTION",
                payload={
                    "address_line": new_state.collected_fields["address_line"],
                    "landmark": new_state.collected_fields["landmark"],
                    "pincode": new_state.collected_fields["pincode"],
                },
            ),
            safety_flags=safety_flags,
            masked_input=masked_input,
            prompt_version=settings.prompt_version,
        )

    # Reattempt / Reschedule flow
    if intent == "RESCHEDULE" or new_state.current_workflow == "REATTEMPT":
        new_state.current_workflow = "REATTEMPT"
        missing = [f for f in REQUIRED_REATTEMPT_FIELDS if not new_state.collected_fields.get(f)]
        new_state.missing_fields = missing
        if missing:
            return AgentResponse(
                state=new_state,
                reply_messages=[
                    render(
                        "ask_missing_reattempt",
                        new_state.current_language,
                        awb=new_state.awb,
                        missing=", ".join(missing),
                    )
                ],
                detected_language=detected_lang,
                intent="RESCHEDULE",
                outcome_type=OutcomeType.NEEDS_CLARIFICATION,
                extracted_fields=extracted,
                safety_flags=safety_flags,
                masked_input=masked_input,
                prompt_version=settings.prompt_version,
            )
        return AgentResponse(
            state=new_state,
            reply_messages=[
                render(
                    "proposal_pending_verification",
                    new_state.current_language,
                    action="reattempt",
                    awb=new_state.awb,
                )
            ],
            detected_language=detected_lang,
            intent="RESCHEDULE",
            outcome_type=OutcomeType.REATTEMPT,
            extracted_fields=extracted,
            proposal=ActionProposal(
                outcome_type=OutcomeType.REATTEMPT,
                action_name="REATTEMPT",
                payload={
                    "delivery_date": new_state.collected_fields["delivery_date"],
                    "delivery_slot": new_state.collected_fields["delivery_slot"],
                },
            ),
            safety_flags=safety_flags,
            masked_input=masked_input,
            prompt_version=settings.prompt_version,
        )

    # Fallback clarification
    return AgentResponse(
        state=new_state,
        reply_messages=[render("greeting_unknown", new_state.current_language, awb=new_state.awb)],
        detected_language=detected_lang,
        intent=intent,
        outcome_type=OutcomeType.NEEDS_CLARIFICATION,
        extracted_fields=extracted,
        safety_flags=safety_flags,
        masked_input=masked_input,
        prompt_version=settings.prompt_version,
    )
