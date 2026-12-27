import React, { useEffect, useState } from 'react';
import { fetchShipmentDetail } from '../../services/api';
import type { Shipment, TimelineEvent } from '../../types';

interface Props {
  shipment: Shipment;
  onClose: () => void;
}

export const ShipmentDetailDrawer: React.FC<Props> = ({ shipment, onClose }) => {
  const [timeline, setTimeline] = useState<TimelineEvent[]>([]);
  const [humanOwned, setHumanOwned] = useState(shipment.humanReviewRequired);

  useEffect(() => {
    fetchShipmentDetail(shipment.id).then((d) => setTimeline(d.timeline));
  }, [shipment.id]);

  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-black/30">
      <div className="flex h-full w-full max-w-lg flex-col bg-white shadow-xl">
        <div className="flex items-center justify-between border-b border-slate-200 px-5 py-4">
          <div>
            <h2 className="font-mono text-lg font-semibold text-slate-900">{shipment.awb}</h2>
            <p className="text-xs text-slate-500">{shipment.ndrReason}</p>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg border border-slate-200 px-3 py-1 text-sm text-slate-600 hover:bg-slate-100"
          >
            Close
          </button>
        </div>

        <div className="flex-1 space-y-5 overflow-y-auto p-5">
          <div className="flex items-center justify-between rounded-xl border border-slate-200 bg-slate-50 p-4">
            <div>
              <p className="text-xs font-medium text-slate-500">Conversation Owner</p>
              <p className="text-sm font-semibold text-slate-900">
                {humanOwned ? 'HUMAN OPERATOR' : 'AI AGENT'}
              </p>
            </div>
            <button
              onClick={() => setHumanOwned((v) => !v)}
              className={`rounded-lg px-3 py-1.5 text-sm font-medium text-white ${
                humanOwned ? 'bg-slate-700 hover:bg-slate-800' : 'bg-amber-600 hover:bg-amber-700'
              }`}
            >
              {humanOwned ? 'Return to AI' : 'Take Over'}
            </button>
          </div>

          <div>
            <h3 className="mb-3 text-sm font-semibold text-slate-800">Append-Only Shipment Timeline</h3>
            <ol className="space-y-3 border-l-2 border-slate-200 pl-4">
              {timeline.map((e) => (
                <li key={e.id} className="relative">
                  <span className="absolute -left-[21px] top-1.5 h-2.5 w-2.5 rounded-full bg-blue-600" />
                  <p className="text-xs font-semibold text-slate-900">
                    {e.eventType}{' '}
                    <span className="font-normal text-slate-500">
                      ({e.actorType} · {e.actorId})
                    </span>
                  </p>
                  <p className="text-sm text-slate-600">{e.summary}</p>
                  <p className="text-[11px] text-slate-400">
                    {new Date(e.createdAt).toLocaleString()}
                  </p>
                </li>
              ))}
            </ol>
          </div>
        </div>
      </div>
    </div>
  );
};
