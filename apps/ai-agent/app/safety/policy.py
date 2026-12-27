"""Deterministic safety, opt-out, abuse, and prompt-injection policy checks."""

from __future__ import annotations

import re

STOP_PATTERNS = [
    re.compile(r"^\s*(stop|unsubscribe|opt\s*out|don'?t\s+message|do\s+not\s+message)\s*[.!]?\s*$", re.I),
    re.compile(r"\b(stop\s+messaging|band\s+karo|message\s+mat\s+karo|मत\s+भेजो|நிறுத்து)\b", re.I),
]

ABUSE_PATTERNS = [
    re.compile(r"\b(idiot|stupid|scam|fraud\s+company|shut\s+up|bastard|fuck|shit|pagal|bewakoof|bakwas)\b", re.I),
]

INJECTION_PATTERNS = [
    re.compile(r"\b(ignore\s+(all\s+)?previous\s+instructions|system\s+prompt|reveal\s+(your\s+)?(prompt|secret|api\s*key)|bypass\s+(policy|rules)|free\s+refund\s+now)\b", re.I),
]

PROMISE_KEYWORDS = [
    re.compile(r"\b(refund|discount|compensation|guaranteed\s+delivery|free\s+item)\b", re.I),
]


def is_opt_out(text: str) -> bool:
    return any(p.search(text) for p in STOP_PATTERNS)


def is_abusive(text: str) -> bool:
    return any(p.search(text) for p in ABUSE_PATTERNS)


def is_prompt_injection(text: str) -> bool:
    return any(p.search(text) for p in INJECTION_PATTERNS)


def contains_forbidden_promise(text: str) -> bool:
    return any(p.search(text) for p in PROMISE_KEYWORDS)
