import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { adminApi } from '@/services/api';

export default function AdminScreen() {
  const [overview, setOverview] = useState<{
    users: number; organizations: number; assets: number;
    transfers: number; openConflicts: number; openDisputes: number;
  } | null>(null);
  const [users, setUsers] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([adminApi.overview(), adminApi.users()])
      .then(([ov, us]) => { setOverview(ov); setUsers(us); })
      .catch((e) => setError(e instanceof Error ? e.message : 'Failed to load admin data'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">Admin Overview</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>

        {error && (
          <div className="p-3 rounded bg-red-50 text-red-700 border border-red-100 text-sm mb-4">{error}</div>
        )}

        {loading ? (
          <p className="text-sm text-muted">Loading…</p>
        ) : overview ? (
          <>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
              <div className="p-4 rounded bg-sidebar border border-border">
                <div className="text-xs text-muted">Users</div>
                <div className="text-2xl font-semibold">{overview.users}</div>
              </div>
              <div className="p-4 rounded bg-sidebar border border-border">
                <div className="text-xs text-muted">Organizations</div>
                <div className="text-2xl font-semibold">{overview.organizations}</div>
              </div>
              <div className="p-4 rounded bg-sidebar border border-border">
                <div className="text-xs text-muted">Assets</div>
                <div className="text-2xl font-semibold">{overview.assets}</div>
              </div>
              <div className="p-4 rounded bg-sidebar border border-border">
                <div className="text-xs text-muted">Transfers</div>
                <div className="text-2xl font-semibold">{overview.transfers}</div>
              </div>
              <div className="p-4 rounded bg-sidebar border border-border">
                <div className="text-xs text-muted">Open Conflicts</div>
                <div className="text-2xl font-semibold text-amber-600">{overview.openConflicts}</div>
              </div>
              <div className="p-4 rounded bg-sidebar border border-border">
                <div className="text-xs text-muted">Open Disputes</div>
                <div className="text-2xl font-semibold text-amber-600">{overview.openDisputes}</div>
              </div>
            </div>

            <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm max-w-4xl">
              <h2 className="text-sm font-semibold mb-4">Users</h2>
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead className="border-b text-xs text-muted">
                    <tr>
                      <th className="pb-2">ID</th>
                      <th className="pb-2">Email</th>
                      <th className="pb-2">Full Name</th>
                      <th className="pb-2">Status</th>
                      <th className="pb-2">Admin</th>
                      <th className="pb-2">Created</th>
                    </tr>
                  </thead>
                  <tbody>
                    {users.length === 0 && (
                      <tr><td colSpan={6} className="p-4 text-muted text-center">No users</td></tr>
                    )}
                    {users.map((u) => (
                      <tr key={u.id} className="border-b">
                        <td className="p-2 font-mono text-xs">{u.id}</td>
                        <td className="p-2 text-xs">{u.email}</td>
                        <td className="p-2 text-xs">{u.fullName}</td>
                        <td className="p-2 text-xs">{u.status}</td>
                        <td className="p-2 text-xs">{String(u.platformAdmin)}</td>
                        <td className="p-2 text-xs">{u.createdAt}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </>
        ) : null}
      </div>
    </div>
  );
}
