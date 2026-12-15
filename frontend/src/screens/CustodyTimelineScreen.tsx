import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { ledgerApi } from '@/services/api';

export default function CustodyTimelineScreen() {
  const { assetId } = useParams<{ assetId: string }>();
  const [events, setEvents] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!assetId) return;
    ledgerApi.history(assetId)
      .then(setEvents)
      .catch((err) => setError(err instanceof Error ? err.message : 'Failed to load history'))
      .finally(() => setLoading(false));
  }, [assetId]);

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
          <h1 className="text-2xl font-semibold">Custody Timeline</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>
        <div className="bg-sidebar border border-border rounded-lg shadow-sm">
          <div className="p-4 border-b border-border">
            <h2 className="text-sm font-semibold uppercase tracking-wider text-muted">
              Asset {assetId} — Custody Chain ({events.length} events)
            </h2>
          </div>
          <div className="relative">
            <div className="absolute left-3 top-0 bottom-0 w-0.5 bg-border" />
            {events.map((e) => (
              <div key={e.id} className="relative pl-10 pb-8">
                <div className="absolute left-1 top-2 w-3 h-3 rounded-full bg-primary border-2 border-background" />
                <div className="ml-1">
                  <h3 className="text-sm font-semibold text-foreground">{e.type}</h3>
                  <p className="text-xs text-muted">Seq {e.seq}</p>
                  <div className="mt-1 text-xs font-mono text-muted break-all">
                    {e.eventHash}
                  </div>
                  <div className="mt-1 text-xs text-muted">
                    Prev: {e.prevHash.slice(0, 16)}…
                  </div>
                  <div className="mt-2 p-3 rounded bg-muted/20 border border-border/50 text-sm">
                    {e.bodyJson}
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
        {error && (
          <div className="mt-4 p-3 rounded bg-red-50 text-red-700 border border-red-100 text-sm">
            {error}
          </div>
        )}
      </div>
    </div>
  );
}
