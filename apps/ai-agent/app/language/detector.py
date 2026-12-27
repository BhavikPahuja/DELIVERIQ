"""Multilingual detector for English, Hindi (Devanagari), Hinglish, and Tamil."""

from __future__ import annotations

import re

from app.schemas.contracts import Language

DEVANAGARI_RE = re.compile(r"[\u0900-\u097F]")
TAMIL_RE = re.compile(r"[\u0B80-\u0BFF]")

HINGLISH_MARKERS = {
    "kal", "aaj", "subah", "shaam", "dopahar", "baje", "nahi", "nahin", "haan",
    "ha", "mera", "meri", "mere", "kar", "karo", "kardo", "bhej", "bhejo",
    "ghar", "pe", "par", "paas", "deliver", "delivery", "gali", "kamra", "naya",
    "pata", "chahiye", "abhi", "baad", "bhai", "ji", "kripya", "mat", "order",
    "theek", "thik", "ok", "sahi", "galat", "lelo", "cancel", "wapas",
}


def detect_language(text: str, fallback: Language = Language.ENGLISH) -> Language:
    if TAMIL_RE.search(text):
        return Language.TAMIL
    if DEVANAGARI_RE.search(text):
        return Language.HINDI

    tokens = re.findall(r"[a-zA-Z]+", text.lower())
    if not tokens:
        return fallback

    hinglish_hits = sum(1 for t in tokens if t in HINGLISH_MARKERS)
    # Require distinctive Hindi-in-Latin tokens (not only "ok"/"order"/"delivery")
    strong_markers = HINGLISH_MARKERS - {"ok", "order", "delivery", "deliver", "cancel"}
    strong_hits = sum(1 for t in tokens if t in strong_markers)
    if strong_hits >= 1 and (hinglish_hits >= 2 or strong_hits >= 1):
        return Language.HINGLISH

    return Language.ENGLISH
