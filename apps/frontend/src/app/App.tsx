import React, { useEffect, useState } from 'react';
import { AnalyticsView } from '../features/analytics/AnalyticsView';
import { ShipmentDetailDrawer } from '../features/conversations/ShipmentDetailDrawer';
import { CustomerChatView } from '../features/customer-chat/CustomerChatView';
import { DashboardView } from '../features/dashboard/DashboardView';
import { BrandSettingsView } from '../features/settings/BrandSettingsView';
import { ShipmentsView } from '../features/shipments/ShipmentsView';
import { fetchAnalytics, fetchShipments } from '../services/api';
import type { AnalyticsSummary, Shipment } from '../types';

type Tab = 'dashboard' | 'shipments' | 'analytics' | 'settings' | 'chat';

export const App: React.FC = () => {
  const [tab, setTab] = useState<Tab>('dashboard');
  const [shipments, setShipments] = useState<Shipment[]>([]);
  const [offline, setOffline] = useState(false);
  const [selected, setSelected] = useState<Shipment | null>(null);
  const [summary, setSummary] = useState<AnalyticsSummary>({
    tenantId: 'default',
    totalEligibleNdrShipments: 0,
    resolvedConversations: 0,
    recoveryActionsVerified: 0,
    confirmedRescues: 0,
    humanReviewQueue: 0,
    tmsWriteFailuresOrUnknown: 0,
    recoveryActionRate: 0,
    confirmedRescueRate: 0,
    assumedRtoCostInr: 180,
    estimatedRtoCostAvoidedInr: 0,
  });

  useEffect(() => {
    fetchShipments().then((res) => {
      setShipments(res.items);
      setOffline(res.offline);
    });
    fetchAnalytics().then(setSummary);
  }, []);

  const navItems: { id: Tab; label: string }[] = [
    { id: 'dashboard', label: 'Dashboard' },
    { id: 'shipments', label: 'Shipments' },
    { id: 'analytics', label: 'Analytics' },
    { id: 'settings', label: 'Brand Settings' },
    { id: 'chat', label: 'Customer Chat' },
  ];

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
          <div>
            <h1 className="text-lg font-bold tracking-tight text-slate-900">DELIVERIQ</h1>
            <p className="text-xs text-slate-500">AI-Powered NDR Resolution Console</p>
          </div>
          <nav className="flex flex-wrap gap-2">
            {navItems.map((item) => (
              <button
                key={item.id}
                onClick={() => setTab(item.id)}
                className={`rounded-lg px-3 py-1.5 text-sm font-medium transition ${
                  tab === item.id
                    ? 'bg-slate-900 text-white'
                    : 'text-slate-600 hover:bg-slate-100'
                }`}
              >
                {item.label}
              </button>
            ))}
          </nav>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-4 py-6">
        {tab === 'dashboard' && <DashboardView summary={summary} offline={offline} />}
        {tab === 'shipments' && <ShipmentsView shipments={shipments} onSelect={setSelected} />}
        {tab === 'analytics' && <AnalyticsView summary={summary} />}
        {tab === 'settings' && <BrandSettingsView />}
        {tab === 'chat' && <CustomerChatView />}
      </main>

      {selected && (
        <ShipmentDetailDrawer shipment={selected} onClose={() => setSelected(null)} />
      )}
    </div>
  );
};
