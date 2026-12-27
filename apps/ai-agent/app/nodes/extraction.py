"""Deterministic intent classification and structured field extraction."""

from __future__ import annotations

import re
from datetime import date, timedelta
from typing import Any, Dict

PINCODE_RE = re.compile(r"\b([1-9]\d{5})\b")
INVALID_PINCODE_RE = re.compile(r"\b(?:0\d{5}|\d{4,5}|\d{7,})\b")
ISO_DATE_RE = re.compile(r"\b(20\d{2}-\d{2}-\d{2})\b")
DMY_DATE_RE = re.compile(r"\b(\d{1,2})[/-](\d{1,2})[/-](20\d{2})\b")
LANDMARK_RE = re.compile(r"(?:near|landmark|opp\.?|opposite|behind|beside|ke\s+paas)\s+([^,.;\n]{3,60})", re.I)


def extract_date(text: str, today: date | None = None) -> str | None:
    base = today or date.today()
    low = text.lower()

    if m := ISO_DATE_RE.search(text):
        return m.group(1)
    if m := DMY_DATE_RE.search(text):
        day, month, year = int(m.group(1)), int(m.group(2)), int(m.group(3))
        if 1 <= month <= 12 and 1 <= day <= 31:
            return f"{year:04d}-{month:02d}-{day:02d}"

    if any(k in low for k in ("day after tomorrow", "parso", "परसों", "நாளை மறுநாள்")):
        return (base + timedelta(days=2)).isoformat()
    if any(k in low for k in ("tomorrow", "kal", "कल", "நாளை")):
        return (base + timedelta(days=1)).isoformat()
    if any(k in low for k in ("today", "aaj", "आज", "இன்று")):
        return base.isoformat()
    return None


def extract_slot(text: str) -> str | None:
    low = text.lower()
    if any(k in low for k in ("evening", "shaam", "शाम", "மாலை")) or re.search(r"\bpm\b", low):
        return "EVENING"
    if any(k in low for k in ("afternoon", "dopahar", "दोपहर", "மதியம்")):
        return "AFTERNOON"
    if any(k in low for k in ("morning", "subah", "सुबह", "காலை")) or re.search(r"\bam\b", low):
        return "MORNING"
    return None


def extract_pincode(text: str) -> tuple[str | None, bool]:
    """Return (valid_pincode, saw_invalid_candidate)."""
    if m := PINCODE_RE.search(text):
        return m.group(1), False
    # Check if customer explicitly tried to enter a pincode that is invalid
    if "pin" in text.lower() and INVALID_PINCODE_RE.search(text):
        return None, True
    if re.search(r"\b0\d{5}\b", text):
        return None, True
    return None, False


def extract_landmark(text: str) -> str | None:
    if m := LANDMARK_RE.search(text):
        return m.group(1).strip()
    return None


def extract_address_line(text: str) -> str | None:
    cleaned = PINCODE_RE.sub("", text).strip(" ,.;")
    if len(cleaned) >= 12 and any(
        k in cleaned.lower()
        for k in ("house", "flat", "street", "road", "rd", "nagar", "sector", "block", "colony", "apt", "floor", "gali", "marg", "main")
    ):
        return cleaned
    return None


def classify_intent(text: str, current_workflow: str) -> str:
    low = text.lower()
    if any(k in low for k in ("human", "agent", "executive", "manager", "talk to someone", "support")):
        return "REQUEST_HUMAN"
    if any(k in low for k in ("did not order", "didn't order", "not my order", "nahi mangwaya", "nahi kiya order")):
        return "DID_NOT_ORDER"
    if any(k in low for k in ("prepaid", "pay online", "upi", "payment link", "online pay")):
        return "REQUEST_PREPAID"
    if any(k in low for k in ("rto", "return it", "cancel", "don't want", "dont want", "refuse", "wapas bhej", "nahi chahiye", "வேண்டாம்")):
        return "CONFIRM_RTO"
    if any(k in low for k in ("address", "landmark", "pincode", "pin code", "pata", "मुகவரி", "முகவரி", "पता")):
        return "UPDATE_ADDRESS"
    if extract_date(text) or extract_slot(text) or any(k in low for k in ("reschedule", "reattempt", "deliver later", "dobara")):
        return "RESCHEDULE"
    return f"CONTINUE_{current_workflow}"


def extract_fields(text: str, today: date | None = None) -> Dict[str, Any]:
    fields: Dict[str, Any] = {}
    if d := extract_date(text, today=today):
        fields["delivery_date"] = d
    if s := extract_slot(text):
        fields["delivery_slot"] = s
    pin, invalid_pin = extract_pincode(text)
    if pin:
        fields["pincode"] = pin
    if invalid_pin:
        fields["_invalid_pincode"] = True
    if lm := extract_landmark(text):
        fields["landmark"] = lm
    if addr := extract_address_line(text):
        fields["address_line"] = addr
    return fields
