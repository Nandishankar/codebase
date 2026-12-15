import { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { disputeApi } from '@/services/api';

type Dispute = {
  id: string; orgId: string; assetId: string; filedBy: string; reason: string;
  resolution?: string; resolvedBy?: string; resolvedAt?: string;
  createdAt: string; status: string;
};

export default function DisputesScreen() {
  const [orgId, setOrgId] = useState('');
  const [disputes, setDisputes] = useState<Dispute[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [fileReason, setFileReason] = useState('');
  const [fileAssetId, setFileAssetId] = useState('');
  const [fileFiledBy, setFileFiledBy] = useState('');

  const load = useCallback(async () => {
    if (!orgId) return;
    setLoading(true);
    try {
      const data = await disputeApi.listByOrg(orgId);
      setDisputes(data);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to load disputes');
    } finally {
      setLoading(false);
    }
  }, [orgId]);

  useEffect(() => { load(); }, [load]);

  const file = async () => {
    if (!orgId || !fileAssetId || !fileFiledBy || !fileReason) { setError('Fill all fields'); return; }
    try {
      await disputeApi.file(orgId, fileAssetId, fileFiledBy, fileReason);
      setFileReason(''); setFileAssetId(''); setFileFiledBy('');
      await load();
    } catch (e) {
      setError(e instanceof Error ? e.message : 'File dispute failed');
    }
  };

  const resolve = async (d: Dispute, kind: 'resolve' | 'reject') => {
    const resolution = window.prompt('Resolution note:');
    if (!resolution) return;
    const resolvedBy = window.prompt('Resolved by (user ID):');
    try {
      if (kind === 'resolve') await disputeApi.resolve(d.id, resolution, resolvedBy || undefined);
      else await disputeApi.reject(d.id, resolution, resolvedBy || undefined);
      setDisputes(disputes.map((x) => x.id === d.id ? { ...x, status: kind === 'resolve' ? 'RESOLVED' : 'REJECTED', resolution } : x));
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Action failed');
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">Disputes</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>

        <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm max-w-4xl">
          <div className="mb-6">
            <label className="block text-sm font-medium text-foreground mb-1">Organization ID</label>
            <input
              type="text"
              className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
              value={orgId}
              onChange={(e) => { setOrgId(e.target.value); setDisputes([]); }}
            />
            <p className="text-xs text-muted mt-1">Disputes let users contest custody conflicts or transfers.</p>
          </div>

          {error && (
            <div className="p-3 rounded bg-red-50 text-red-700 border border-red-100 text-sm mb-4">{error}</div>
          )}

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
            <div className="space-y-3">
              <h3 className="text-sm font-semibold">File dispute</h3>
              <div className="space-y-2">
                <input
                  placeholder="Asset ID"
                  className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary"
                  value={fileAssetId}
                  onChange={(e) => setFileAssetId(e.target.value)}
                />
                <input
                  placeholder="Filed by (user ID)"
                  className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary"
                  value={fileFiledBy}
                  onChange={(e) => setFileFiledBy(e.target.value)}
                />
                <textarea
                  placeholder="Reason"
                  rows={2}
                  className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary"
                  value={fileReason}
                  onChange={(e) => setFileReason(e.target.value)}
                />
                <button
                  onClick={file}
                  disabled={!orgId || !fileAssetId || !fileFiledBy || !fileReason}
                  className="w-full px-4 py-2 rounded-md bg-primary text-white font-medium hover:bg-primary-hover disabled:opacity-50"
                >
                  File dispute
                </button>
              </div>
            </div>
            <div className="space-y-3">
              <h3 className="text-sm font-semibold">Open disputes</h3>
              <p className="text-xs text-muted">{disputes.filter((d) => d.status === 'OPEN').length} open</p>
            </div>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b text-xs text-muted">
                  <th className="pb-2">ID</th>
                  <th className="pb-2">Asset</th>
                  <th className="pb-2">Filed by</th>
                  <th className="pb-2">Reason</th>
                  <th className="pb-2">Status</th>
                  <th className="pb-2 text-right">Action</th>
                </tr>
              </thead>
              <tbody>
                {disputes.length === 0 && (
                  <tr><td colSpan={6} className="p-4 text-muted text-center">No disputes</td></tr>
                )}
                {disputes.map((d) => (
                  <tr key={d.id} className="border-b">
                    <td className="p-2 font-mono text-xs">{d.id}</td>
                    <td className="p-2 text-xs">{d.assetId}</td>
                    <td className="p-2 text-xs">{d.filedBy}</td>
                    <td className="p-2 text-xs">{d.reason}</td>
                    <td className="p-2 text-xs">
                      <span className={`px-2 py-1 rounded text-xs ${d.status === 'OPEN' ? 'bg-amber-100 text-amber-700' : d.status === 'RESOLVED' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                        {d.status}
                      </span>
                    </td>
                    <td className="p-2 text-right">
                      {d.status === 'OPEN' && (
                        <div className="flex gap-1 justify-end">
                          <button
                            onClick={() => resolve(d, 'resolve')}
                            className="px-2 py-1 rounded text-xs text-green-600 border border-green-200 hover:bg-green-50"
                          >
                            Resolve
                          </button>
                          <button
                            onClick={() => resolve(d, 'reject')}
                            className="px-2 py-1 rounded text-xs text-red-600 border border-red-200 hover:bg-red-50"
                          >
                            Reject
                          </button>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {loading && <p className="mt-4 text-sm text-muted">Loading…</p>}
        </div>
      </div>
    </div>
  );
}
