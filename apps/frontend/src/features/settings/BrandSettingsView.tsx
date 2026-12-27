import React, { useEffect, useState } from 'react';
import { fetchBrandConfig, saveBrandConfig } from '../../services/api';
import type { BrandConfig } from '../../types';

export const BrandSettingsView: React.FC = () => {
  const [config, setConfig] = useState<BrandConfig | null>(null);
  const [status, setStatus] = useState('');

  useEffect(() => {
    fetchBrandConfig().then(setConfig);
  }, []);

  if (!config) return <p className="text-sm text-slate-500">Loading brand settings...</p>;

  const handleSave = async () => {
    try {
      const updated = await saveBrandConfig(config);
      setConfig(updated);
      setStatus('Saved brand configuration.');
    } catch {
      setStatus('Could not save right now (backend offline).');
    }
  };

  return (
    <div className="max-w-xl space-y-4 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 className="text-base font-semibold text-slate-900">Brand Configuration</h2>
      <p className="text-xs text-slate-500">
        Tenant configuration may restrict actions but never overrides global safety rules (STOP, abuse closure, PII protection).
      </p>

      <label className="block text-sm">
        <span className="font-medium text-slate-700">Display Name</span>
        <input
          type="text"
          value={config.displayName}
          onChange={(e) => setConfig({ ...config, displayName: e.target.value })}
          className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
        />
      </label>

      <div className="grid grid-cols-2 gap-3">
        <label className="block text-sm">
          <span className="font-medium text-slate-700">Quiet Hours Start</span>
          <input
            type="text"
            value={config.quietHoursStart}
            onChange={(e) => setConfig({ ...config, quietHoursStart: e.target.value })}
            className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
        </label>
        <label className="block text-sm">
          <span className="font-medium text-slate-700">Quiet Hours End</span>
          <input
            type="text"
            value={config.quietHoursEnd}
            onChange={(e) => setConfig({ ...config, quietHoursEnd: e.target.value })}
            className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
        </label>
      </div>

      <button
        onClick={handleSave}
        className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700"
      >
        Save Settings
      </button>
      {status && <p className="text-xs text-slate-600">{status}</p>}
    </div>
  );
};
