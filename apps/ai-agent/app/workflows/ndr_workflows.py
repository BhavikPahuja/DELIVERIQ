"""Authoritative NDR reason -> workflow routing definitions."""

from __future__ import annotations

from app.schemas.contracts import NdrReason

WORKFLOW_BY_REASON = {
    NdrReason.CUSTOMER_UNAVAILABLE: "REATTEMPT",
    NdrReason.WRONG_OR_INCOMPLETE_ADDRESS: "ADDRESS_CORRECTION",
    NdrReason.CUSTOMER_REFUSED: "REFUSAL_CLARIFICATION",
    NdrReason.DID_NOT_ORDER: "DID_NOT_ORDER_VERIFICATION",
    NdrReason.PAYMENT_ISSUE: "PAYMENT_RESOLUTION",
    NdrReason.UNKNOWN: "CLARIFY_UNKNOWN",
}

REQUIRED_REATTEMPT_FIELDS = ["delivery_date", "delivery_slot"]
REQUIRED_ADDRESS_FIELDS = ["address_line", "landmark", "pincode"]


def initial_workflow(reason: NdrReason) -> str:
    return WORKFLOW_BY_REASON.get(reason, "CLARIFY_UNKNOWN")
