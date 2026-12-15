import { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { conflictApi } from '@/services/api';

type Conflict = {
  id: string; orgId: string; assetId: string; type: string;
  serverHeadSeq: number; serverHeadHash: string;
  clientHeadSeq?: number; clientHeadHash?: string;
  resolution?: string; resolvedBy?: string; resolvedAt?: string;
  createdAt: string; status: string;
};

export default function ConflictsScreen() {
  const [orgId, setOrgId] = useState('');
  const [conflicts, setConflicts] = useState<Conflict[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    if (!orgId) return;
    setLoading(true);
    try {
      const data = await conflictApi.listByOrg(orgId);
      setConflicts(data);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to load conflicts');
    } finally {
      setLoading(false);
    }
  }, [orgId]);

  useEffect(() => { load(); }, [load]);

  const resolve = async (c: Conflict) => {
    const resolution = window.prompt('Resolution note:');
    if (!resolution) return;
    const resolvedBy = window.prompt('Resolved by (user ID):');
    try {
      await conflictApi.resolve(c.id, resolution, resolvedBy || undefined);
      setConflicts(conflicts.map((x) => x.id === c.id ? { ...x, status: 'RESOLVED', resolution } : x));
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Resolve failed');
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">Conflicts</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>

        <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm max-w-4xl">
          <div className="mb-6">
            <label className="block text-sm font-medium text-foreground mb-1">Organization ID</label>
            <input
              type="text"
              className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
              value={orgId}
              onChange={(e) => { setOrgId(e.target.value); setConflicts([]); }}
            />
            <p className="text-xs text-muted mt-1">Conflicts are detected when an offline client's asset head diverges from the server.</p>
          </div>

          {error && (
            <div className="p-3 rounded bg-red-50 text-red-700 border border-red-100 text-sm mb-4">{error}</div>
          )}

          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b text-xs text-muted">
                  <th className="pb-2">ID</th>
                  <th className="pb-2">Asset</th>
                  <th className="pb-2">Type</th>
                  <th className="pb-2">Server head</th>
                  <th className="pb-2">Client head</th>
                  <th className="pb-2">Status</th>
                  <th className="pb-2 text-right">Action</th>
                </tr>
              </thead>
              <tbody>
                {conflicts.length === 0 && (
                  <tr><td colSpan={7} className="p-4 text-muted text-center">No conflicts</td></tr>
                )}
                {conflicts.map((c) => (
                  <tr key={c.id} className="border-b">
                    <td className="p-2 font-mono text-xs">{c.id}</td>
                    <td className="p-2 text-xs">{c.assetId}</td>
                    <td className="p-2 text-xs">{c.type}</td>
                    <td className="p-2 text-xs font-mono">#{c.serverHeadSeq}</td>
                    <td className="p-2 text-xs font-mono">
                      {c.clientHeadSeq != null ? `#${c.clientHeadSeq}` : '—'}
                    </td>
                    <td className="p-2 text-xs">
                      <span className={`px-2 py-1 rounded text-xs ${c.status === 'OPEN' ? 'bg-amber-100 text-amber-700' : 'bg-green-100 text-green-700'}`}>
                        {c.status}
                      </span>
                    </td>
                    <td className="p-2 text-right">
                      {c.status === 'OPEN' && (
                        <button
                          onClick={() => resolve(c)}
                          className="px-3 py-1 rounded text-xs text-primary border border-primary/20 hover:bg-primary/5"
                        >
                          Resolve
                        </button>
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
