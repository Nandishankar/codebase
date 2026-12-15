import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { assetApi } from '@/services/api';

export default function AssetListScreen() {
  const [assets, setAssets] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    assetApi.list().then(setAssets).finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="min-h-screen bg-background flex items-center justify-center">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary" />
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">Assets</h1>
          <div className="flex gap-2">
            <Link to="/assets/new-handoff" className="px-4 py-2 rounded-md bg-primary text-white text-sm font-medium hover:bg-primary-hover transition-colors">
              New Handoff
            </Link>
            <Link to="/assets/register" className="px-4 py-2 rounded-md bg-primary text-white text-sm font-medium hover:bg-primary-hover transition-colors">
              Register Asset
            </Link>
          </div>
        </div>
        <div className="bg-sidebar border border-border rounded-lg shadow-sm overflow-hidden">
          <table className="w-full text-left">
            <thead>
              <tr className="border-b border-border bg-muted/10 text-xs uppercase text-muted">
                <th className="p-4">Tag</th>
                <th className="p-4">Name</th>
                <th className="p-4">Category</th>
                <th className="p-4">Serial</th>
                <th className="p-4">Status</th>
                <th className="p-4">Custodian</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {assets.length === 0 ? (
                <tr>
                  <td colSpan={6} className="p-8 text-center text-muted">No assets found</td>
                </tr>
              ) : (
                assets.map((a) => (
                  <tr key={a.id} className="hover:bg-muted/5">
                    <td className="p-4 text-foreground">
                      <Link to={`/assets/${a.id}/timeline`} className="text-primary hover:underline font-medium">{a.tag}</Link>
                    </td>
                    <td className="p-4 text-foreground">{a.name}</td>
                    <td className="p-4 text-muted">{a.category}</td>
                    <td className="p-4 text-muted">{a.serial || '—'}</td>
                    <td className="p-4">
                      <span className={`px-2 py-1 rounded text-xs font-medium ${
                        a.status === 'IN_CUSTODY' ? 'bg-green-100 text-green-700' :
                        a.status === 'CONFLICT' ? 'bg-red-100 text-red-700' :
                        'bg-gray-100 text-gray-700'
                      }`}>
                        {a.status}
                      </span>
                    </td>
                    <td className="p-4 text-muted">{a.custodianId || '—'}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
