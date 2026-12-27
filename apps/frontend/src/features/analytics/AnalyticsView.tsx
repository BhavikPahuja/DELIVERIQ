import React from 'react';
import type { AnalyticsSummary } from '../../types';

export const AnalyticsView: React.FC<{ summary: AnalyticsSummary }> = ({ summary }) => (
  <div className="space-y-4">
    <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
      <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <p className="text-xs uppercase text-slate-500">Recovery Action Rate</p>
        <p className="mt-2 text-3xl font-semibold text-blue-700">
          {(summary.recoveryActionRate * 100).toFixed(1)}%
        </p>
        <p className="mt-1 text-xs text-slate-500">Verified recovery actions / eligible NDR shipments</p>
      </div>
      <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <p className="text-xs uppercase text-slate-500">Confirmed Rescue Rate</p>
        <p className="mt-2 text-3xl font-semibold text-emerald-700">
          {(summary.confirmedRescueRate * 100).toFixed(1)}%
        </p>
        <p className="mt-1 text-xs text-slate-500">Confirmed delivered / eligible NDR shipments</p>
      </div>
    </div>

    <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <p className="text-xs uppercase text-slate-500">Estimated RTO Cost Avoided</p>
      <p className="mt-2 text-3xl font-semibold text-slate-900">
        ₹{summary.estimatedRtoCostAvoidedInr.toFixed(0)}
      </p>
      <p className="mt-1 text-xs text-slate-500">
        Calculated using assumed RTO cost of ₹{summary.assumedRtoCostInr} per confirmed rescue.
      </p>
    </div>
  </div>
);
