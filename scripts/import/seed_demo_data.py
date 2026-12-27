"""Seed sample (non-PII) NDR shipments into the running backend API."""

from __future__ import annotations

import os
import urllib.request

BASE = os.getenv("BACKEND_URL", "http://localhost:8080")

if __name__ == "__main__":
    req = urllib.request.Request(f"{BASE}/api/v1/shipments/seed?tenantId=default", method="POST")
    with urllib.request.urlopen(req, timeout=10) as resp:
        print(resp.read().decode("utf-8"))
