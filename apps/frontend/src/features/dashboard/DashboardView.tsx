import React from 'react';
import type { AnalyticsSummary } from '../../types';

interface Props {
  summary: AnalyticsSummary;
  offline: boolean;
}

export const DashboardView: React.FC<Props> = ({ summary, offline }) => {
  const cards = [
    { label: 'Eligible NDR Shipments', value: summary.totalEligibleNdrShipments, accent: 'text-slate-900' },
    { label: 'Resolved Conversations', value: summary.resolvedConversations, accent: 'text-emerald-700' },
    { label: 'Verified Recovery Actions', value: summary.recoveryActionsVerified, accent: 'text-blue-700' },
    { label: 'Confirmed Rescues (Delivered)', value: summary.confirmedRescues, accent: 'text-emerald-700' },
    { label: 'Human Review Queue', value: summary.humanReviewQueue, accent: 'text-amber-700' },
    { label: 'TMS Write Failures / Unknown', value: summary.tmsWriteFailuresOrUnknown, accent: 'text-rose-700' },
  ];

  return (
    <div className="space-y-6">
      {offline && (
        <div className="rounded-lg border border-amber-200 bg-amber-50 px-4 py-3 text-sm text-amber-800">
          Backend API unreachable — displaying illustrative preview records. Start the Spring Boot backend on port 8080 for live data.
        </div>
      )}

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {cards.map((c) => (
          <div key={c.label} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <p className="text-xs font-medium uppercase tracking-wide text-slate-500">{c.label}</p>
            <p className={`mt-2 text-3xl font-semibold ${c.accent}`}>{c.value}</p>
          </div>
        ))}
      </div>

      <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <h3 className="text-sm font-semibold text-slate-800">Metric Discipline</h3>
        <p className="mt-1 text-sm text-slate-600">
          A verified reschedule or address correction is counted as a <strong>recovery action</strong>, not a{' '}
          <strong>confirmed rescue</strong>, until actual delivery success is recorded in the TMS.
        </p>
      </div>
    </div>
  );
};
