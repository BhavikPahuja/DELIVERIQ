# DELIVERIQ — Metrics Definitions

All analytics distinguish between **recovery actions** (verified reschedule/address/prepaid update) and **confirmed rescues** (shipments later confirmed delivered).

| Metric | Formula | Notes |
| --- | --- | --- |
| **Contacted** | Unique eligible shipments with ≥ 1 successful outbound contact event | Excludes suppressed/opted-out shipments |
| **Resolved** | Conversations with a terminal validated outcome (`REATTEMPT`, `ADDRESS_CORRECTION`, `PREPAID_REQUEST`, `RTO_REQUEST`, `OPT_OUT`, `HUMAN_ESCALATION`) | |
| **Recovery Action Rate** | Shipments with verified recovery action / Eligible NDR shipments | Reschedule ≠ confirmed rescue |
| **Confirmed Rescue Rate** | Shipments later confirmed delivered / Eligible NDR shipments | Only counted when delivery success is recorded |
| **Resolution Time** | `terminal_resolution_ts - ndr_event_ts` | Reported as average & median |
| **Automation Rate** | Resolved without human takeover / Total resolved | |
| **Cost per Rescue** | Attributable pilot costs / Confirmed rescued shipments | |
| **Estimated RTO Cost Avoided** | `confirmed_rescued_shipments × assumed_rto_cost - recovery_costs` | `assumed_rto_cost` must be explicitly labeled |
