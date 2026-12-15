import { useState } from 'react';
import { Link } from 'react-router-dom';
import { exportApi } from '@/services/api';

export default function ExportScreen() {
  const [orgId, setOrgId] = useState('');
  const [assetId, setAssetId] = useState('');
  const [manifest, setManifest] = useState<string>('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const exportPackage = async () => {
    setError('');
    setLoading(true);
    try {
      const res = await exportApi.createPackage(orgId || undefined, assetId || undefined);
      setManifest(res.manifest);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Export failed');
    } finally {
      setLoading(false);
    }
  };

  const downloadManifest = () => {
    const blob = new Blob([manifest], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `custodymesh-export-${Date.now()}.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">Export Verification Package</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>
        <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm max-w-2xl">
          <form onSubmit={(e) => { e.preventDefault(); exportPackage(); }} className="space-y-6">
            {error && (
              <div className="p-3 rounded bg-red-50 text-red-700 border border-red-100 text-sm">
                {error}
              </div>
            )}
            <div>
              <label className="block text-sm font-medium text-foreground mb-1">Organization ID</label>
              <input
                type="text"
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                value={orgId}
                onChange={(e) => setOrgId(e.target.value)}
              />
              <p className="text-xs text-muted mt-1">Leave blank to export all assets in org</p>
            </div>
            <div>
              <label className="block text-sm font-medium text-foreground mb-1">Asset ID (optional)</label>
              <input
                type="text"
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                value={assetId}
                onChange={(e) => setAssetId(e.target.value)}
              />
            </div>
            <button
              type="submit"
              disabled={loading || !orgId}
              className="w-full px-4 py-2 rounded-md bg-primary text-white font-medium hover:bg-primary-hover disabled:opacity-50 transition-colors"
            >
              {loading ? 'Generating…' : 'Generate Export Package'}
            </button>
          </form>
          {manifest && (
            <div className="mt-6 border border-border rounded-lg bg-muted/20 p-4">
              <h3 className="text-sm font-semibold mb-2">Export Manifest</h3>
              <button
                onClick={downloadManifest}
                className="mb-3 px-3 py-1.5 rounded text-sm text-primary hover:bg-primary/10 border border-primary/20"
              >
                Download manifest JSON
              </button>
              <pre className="text-xs font-mono text-muted overflow-x-auto">{manifest.slice(0, 2000)}{manifest.length > 2000 ? '…' : ''}</pre>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
