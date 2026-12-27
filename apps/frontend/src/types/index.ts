export interface Shipment {
  id: string;
  tenantId: string;
  awb: string;
  status: string;
  ndrReason: string;
  sourceReasonCode: string;
  language: string;
  humanReviewRequired: boolean;
  tmsActionState: string;
  confirmedDelivered: boolean;
  ndrEventAt: string;
  resolvedAt?: string | null;
}

export interface TimelineEvent {
  id: string;
  eventType: string;
  actorType: string;
  actorId: string;
  summary: string;
  createdAt: string;
}

export interface AnalyticsSummary {
  tenantId: string;
  totalEligibleNdrShipments: number;
  resolvedConversations: number;
  recoveryActionsVerified: number;
  confirmedRescues: number;
  humanReviewQueue: number;
  tmsWriteFailuresOrUnknown: number;
  recoveryActionRate: number;
  confirmedRescueRate: number;
  assumedRtoCostInr: number;
  estimatedRtoCostAvoidedInr: number;
}

export interface BrandConfig {
  id: string;
  displayName: string;
  tone: string;
  enabledLanguages: string[];
  allowedActions: string[];
  quietHoursStart: string;
  quietHoursEnd: string;
  timezone: string;
  reminderDelayMinutes: number;
}
