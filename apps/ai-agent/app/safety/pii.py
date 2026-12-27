"""PII detection and placeholder masking prior to LLM calls and logging."""

from __future__ import annotations

import re
from dataclasses import dataclass, field
from typing import Dict

PHONE_RE = re.compile(r"(?:\+?91[\s-]?)?[6-9]\d{9}\b")
EMAIL_RE = re.compile(r"\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b")
API_KEY_RE = re.compile(r"\b(?:sk|api|tms|key)[_-][A-Za-z0-9_-]{12,}\b", re.IGNORECASE)


@dataclass
class MaskResult:
    masked_text: str
    placeholders: Dict[str, str] = field(default_factory=dict)


def mask_pii(text: str, existing_map: Dict[str, str] | None = None) -> MaskResult:
    """Mask phone numbers, emails, and API keys using stable per-conversation placeholders."""
    mapping: Dict[str, str] = dict(existing_map or {})
    reverse = {v: k for k, v in mapping.items()}

    def _replace(pattern: re.Pattern[str], label: str, value: str) -> str:
        counters = [
            int(m.group(1))
            for k in mapping
            if (m := re.fullmatch(rf"\[{label}_(\d+)\]", k))
        ]
        next_idx = max(counters, default=0) + 1

        def _sub(match: re.Match[str]) -> str:
            nonlocal next_idx
            raw = match.group(0)
            if raw in reverse:
                return reverse[raw]
            token = f"[{label}_{next_idx}]"
            next_idx += 1
            mapping[token] = raw
            reverse[raw] = token
            return token

        return pattern.sub(_sub, value)

    masked = _replace(API_KEY_RE, "SECRET", text)
    masked = _replace(EMAIL_RE, "EMAIL", masked)
    masked = _replace(PHONE_RE, "PHONE", masked)
    return MaskResult(masked_text=masked, placeholders=mapping)


def redact_for_logs(text: str) -> str:
    """Redact sensitive data for structured application logs."""
    return mask_pii(text).masked_text
