"""Profile pilot NDR CSV/JSON files without printing raw PII."""

from __future__ import annotations

import csv
import json
import sys
from collections import Counter
from pathlib import Path


def profile_csv(path: Path) -> None:
    reasons: Counter[str] = Counter()
    statuses: Counter[str] = Counter()
    total = 0
    with path.open("r", encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        columns = reader.fieldnames or []
        for row in reader:
            total += 1
            reasons[row.get("ndr_reason") or row.get("reason_code") or "UNKNOWN"] += 1
            statuses[row.get("status") or "UNKNOWN"] += 1

    report = {
        "file": path.name,
        "row_count": total,
        "columns": columns,
        "top_reasons": reasons.most_common(10),
        "statuses": statuses.most_common(10),
    }
    print(json.dumps(report, indent=2))


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python profile_ndr.py <path-to-ndr-csv>")
        sys.exit(1)
    profile_csv(Path(sys.argv[1]))
