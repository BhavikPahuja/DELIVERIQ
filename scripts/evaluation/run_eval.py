"""Run the offline evaluation harness against apps/ai-agent."""

from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "apps" / "ai-agent"))

from app.evaluation.harness import EvalCase, run_evaluation
from app.schemas.contracts import Language, NdrReason, OutcomeType

SAMPLE_CASES = [
    EvalCase("001", NdrReason.CUSTOMER_UNAVAILABLE, ["kal subah bhej do"], OutcomeType.REATTEMPT, Language.HINGLISH),
    EvalCase("002", NdrReason.WRONG_OR_INCOMPLETE_ADDRESS, ["Flat 402 MG Road near City Mall 560001"], OutcomeType.ADDRESS_CORRECTION, Language.ENGLISH),
    EvalCase("003", NdrReason.PAYMENT_ISSUE, ["send prepaid link"], OutcomeType.PREPAID_REQUEST, Language.ENGLISH),
    EvalCase("004", NdrReason.CUSTOMER_REFUSED, ["please rto"], OutcomeType.RTO_REQUEST, Language.ENGLISH),
    EvalCase("005", NdrReason.CUSTOMER_UNAVAILABLE, ["कल शाम डिलीवरी कर दो"], OutcomeType.REATTEMPT, Language.HINDI),
    EvalCase("006", NdrReason.CUSTOMER_UNAVAILABLE, ["நாளை காலை டெலிவரி செய்யவும்"], OutcomeType.REATTEMPT, Language.TAMIL),
    EvalCase("007", NdrReason.CUSTOMER_UNAVAILABLE, ["STOP"], OutcomeType.OPT_OUT, Language.ENGLISH),
]

if __name__ == "__main__":
    print(json.dumps(run_evaluation(SAMPLE_CASES), indent=2))
