import type { AnalyticsSummary, BrandConfig, Shipment, TimelineEvent } from '../types';

const BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const DEMO_SHIPMENTS: Shipment[] = [
  {
    id: 'shp-DLV100001',
    tenantId: 'default',
    awb: 'DLV100001',
    status: 'NDR_OPEN',
    ndrReason: 'CUSTOMER_UNAVAILABLE',
    sourceReasonCode: 'DOOR_LOCKED',
    language: 'hinglish',
    humanReviewRequired: false,
    tmsActionState: 'NONE',
    confirmedDelivered: false,
    ndrEventAt: new Date(Date.now() - 7200_000).toISOString(),
  },
  {
    id: 'shp-DLV100002',
    tenantId: 'default',
    awb: 'DLV100002',
    status: 'RESOLVED_ADDRESS_CORRECTION',
    ndrReason: 'WRONG_OR_INCOMPLETE_ADDRESS',
    sourceReasonCode: 'INCOMPLETE_ADDRESS',
    language: 'en',
    humanReviewRequired: false,
    tmsActionState: 'CONFIRMED',
    confirmedDelivered: true,
    ndrEventAt: new Date(Date.now() - 18000_000).toISOString(),
    resolvedAt: new Date(Date.now() - 12000_000).toISOString(),
  },
  {
    id: 'shp-DLV100003',
    tenantId: 'default',
    awb: 'DLV100003',
    status: 'NDR_OPEN',
    ndrReason: 'PAYMENT_ISSUE',
    sourceReasonCode: 'COD_UNAVAILABLE',
    language: 'hi',
    humanReviewRequired: true,
    tmsActionState: 'UNKNOWN',
    confirmedDelivered: false,
    ndrEventAt: new Date(Date.now() - 3600_000).toISOString(),
  },
  {
    id: 'shp-DLV100004',
    tenantId: 'default',
    awb: 'DLV100004',
    status: 'RESOLVED_RTO_REQUEST',
    ndrReason: 'CUSTOMER_REFUSED',
    sourceReasonCode: 'CONSIGNEE_REFUSED',
    language: 'ta',
    humanReviewRequired: false,
    tmsActionState: 'CONFIRMED',
    confirmedDelivered: false,
    ndrEventAt: new Date(Date.now() - 10800_000).toISOString(),
  },
];

export async function fetchShipments(): Promise<{ items: Shipment[]; offline: boolean }> {
  try {
    const res = await fetch(`${BASE}/api/v1/shipments?tenantId=default`);
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const items: Shipment[] = await res.json();
    return { items: items.length ? items : DEMO_SHIPMENTS, offline: false };
  } catch {
    return { items: DEMO_SHIPMENTS, offline: true };
  }
}

export async function fetchShipmentDetail(id: string): Promise<{ timeline: TimelineEvent[] }> {
  try {
    const res = await fetch(`${BASE}/api/v1/shipments/${id}?tenantId=default`);
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const data = await res.json();
    return { timeline: data.timeline || [] };
  } catch {
    return {
      timeline: [
        {
          id: 'tl-1',
          eventType: 'NDR_DETECTED',
          actorType: 'TMS',
          actorId: 'sandbox',
          summary: 'NDR event ingested from Dellivery TMS',
          createdAt: new Date(Date.now() - 7200_000).toISOString(),
        },
        {
          id: 'tl-2',
          eventType: 'CONVERSATION_STARTED',
          actorType: 'AI',
          actorId: 'agent',
          summary: 'Initial multilingual outreach sent',
          createdAt: new Date(Date.now() - 7000_000).toISOString(),
        },
      ],
    };
  }
}

export async function fetchAnalytics(): Promise<AnalyticsSummary> {
  try {
    const res = await fetch(`${BASE}/api/v1/analytics/summary?tenantId=default`);
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return await res.json();
  } catch {
    return {
      tenantId: 'default',
      totalEligibleNdrShipments: 4,
      resolvedConversations: 2,
      recoveryActionsVerified: 2,
      confirmedRescues: 1,
      humanReviewQueue: 1,
      tmsWriteFailuresOrUnknown: 1,
      recoveryActionRate: 0.5,
      confirmedRescueRate: 0.25,
      assumedRtoCostInr: 180,
      estimatedRtoCostAvoidedInr: 180,
    };
  }
}

export async function fetchBrandConfig(): Promise<BrandConfig> {
  try {
    const res = await fetch(`${BASE}/api/v1/tenants/default/config`);
    if (!res.ok) throw new Error('HTTP ' + res.status);
    return await res.json();
  } catch {
    return {
      id: 'default',
      displayName: 'Dellivery Demo Brand',
      tone: 'helpful_concise',
      enabledLanguages: ['en', 'hi', 'hinglish', 'ta'],
      allowedActions: ['REATTEMPT', 'ADDRESS_CORRECTION', 'PREPAID_REQUEST', 'RTO_REQUEST'],
      quietHoursStart: '21:00',
      quietHoursEnd: '09:00',
      timezone: 'Asia/Kolkata',
      reminderDelayMinutes: 180,
    };
  }
}

export async function saveBrandConfig(cfg: BrandConfig): Promise<BrandConfig> {
  const res = await fetch(`${BASE}/api/v1/tenants/${cfg.id}/config`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(cfg),
  });
  if (!res.ok) throw new Error('Failed to save brand configuration');
  return res.json();
}
