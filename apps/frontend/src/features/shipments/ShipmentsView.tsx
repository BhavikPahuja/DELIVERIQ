import React, { useMemo, useState } from 'react';
import type { Shipment } from '../../types';

interface Props {
  shipments: Shipment[];
  onSelect: (shipment: Shipment) => void;
}

export const ShipmentsView: React.FC<Props> = ({ shipments, onSelect }) => {
  const [search, setSearch] = useState('');
  const [reasonFilter, setReasonFilter] = useState('');
  const [langFilter, setLangFilter] = useState('');
  const [reviewOnly, setReviewOnly] = useState(false);

  const filtered = useMemo(() => {
    return shipments.filter((s) => {
      if (search && !s.awb.toLowerCase().includes(search.toLowerCase())) return false;
      if (reasonFilter && s.ndrReason !== reasonFilter) return false;
      if (langFilter && s.language !== langFilter) return false;
      if (reviewOnly && !s.humanReviewRequired) return false;
      return true;
    });
  }, [shipments, search, reasonFilter, langFilter, reviewOnly]);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3 rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
        <input
          type="text"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Search AWB..."
          className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm focus:border-blue-500 focus:outline-none"
        />
        <select
          value={reasonFilter}
          onChange={(e) => setReasonFilter(e.target.value)}
          className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm"
        >
          <option value="">All NDR Reasons</option>
          <option value="CUSTOMER_UNAVAILABLE">Customer Unavailable</option>
          <option value="WRONG_OR_INCOMPLETE_ADDRESS">Wrong/Incomplete Address</option>
          <option value="PAYMENT_ISSUE">Payment Issue</option>
          <option value="CUSTOMER_REFUSED">Customer Refused</option>
        </select>
        <select
          value={langFilter}
          onChange={(e) => setLangFilter(e.target.value)}
          className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm"
        >
          <option value="">All Languages</option>
          <option value="en">English</option>
          <option value="hi">Hindi</option>
          <option value="hinglish">Hinglish</option>
          <option value="ta">Tamil</option>
        </select>
        <label className="flex items-center gap-2 text-sm text-slate-700">
          <input
            type="checkbox"
            checked={reviewOnly}
            onChange={(e) => setReviewOnly(e.target.checked)}
            className="rounded border-slate-300"
          />
          Human Review Only
        </label>
      </div>

      <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
        <table className="w-full text-left text-sm">
          <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-500">
            <tr>
              <th className="px-4 py-3">AWB</th>
              <th className="px-4 py-3">NDR Reason</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3">Language</th>
              <th className="px-4 py-3">TMS Action</th>
              <th className="px-4 py-3">Review</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {filtered.length === 0 ? (
              <tr>
                <td colSpan={6} className="px-4 py-8 text-center text-slate-500">
                  No shipments match the active filters.
                </td>
              </tr>
            ) : (
              filtered.map((s) => (
                <tr
                  key={s.id}
                  onClick={() => onSelect(s)}
                  className="cursor-pointer transition hover:bg-slate-50"
                >
                  <td className="px-4 py-3 font-mono font-medium text-blue-700">{s.awb}</td>
                  <td className="px-4 py-3">{s.ndrReason}</td>
                  <td className="px-4 py-3">{s.status}</td>
                  <td className="px-4 py-3 uppercase">{s.language}</td>
                  <td className="px-4 py-3">
                    <span
                      className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${
                        s.tmsActionState === 'CONFIRMED'
                          ? 'bg-emerald-100 text-emerald-800'
                          : s.tmsActionState === 'UNKNOWN' || s.tmsActionState === 'FAILED'
                            ? 'bg-rose-100 text-rose-800'
                            : 'bg-slate-100 text-slate-700'
                      }`}
                    >
                      {s.tmsActionState}
                    </span>
                  </td>
                  <td className="px-4 py-3">
                    {s.humanReviewRequired ? (
                      <span className="rounded-full bg-amber-100 px-2.5 py-0.5 text-xs font-medium text-amber-800">
                        Needs Review
                      </span>
                    ) : (
                      <span className="text-slate-400">—</span>
                    )}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};
