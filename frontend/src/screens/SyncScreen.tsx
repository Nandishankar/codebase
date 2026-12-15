import { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { subscribe, getStatus, enqueueOp, pullChanges, pushQueue, initSync } from '@/offline/sync';

export default function SyncScreen() {
  const [st, setSt] = useState<ReturnType<typeof getStatus>>({ online: true, synced: true, pendingEvents: 0 });
  const [orgId, setOrgId] = useState('');
  const [assetId, setAssetId] = useState('');
  const [log, setLog] = useState<string[]>([]);

  useEffect(() => {
    initSync();
    const unsub = subscribe((s) => setSt(s));
    return unsub;
  }, []);

  const addLog = (msg: string) => {
    setLog((prev) => [`[${new Date().toLocaleTimeString()}] ${msg}`, ...prev.slice(0, 9)]);
  };

  const handlePull = useCallback(async () => {
    if (!orgId) { addLog('Enter org ID first'); return; }
    try {
      addLog(`Pulling changes (org=${orgId}, asset=${assetId || 'all'})…`);
      await pullChanges(orgId, assetId || null);
      addLog('Pull complete');
    } catch (e) {
      addLog(`Pull failed: ${e instanceof Error ? e.message : String(e)}`);
    }
  }, [orgId, assetId]);

  const handlePush = useCallback(async () => {
    if (!orgId) { addLog('Enter org ID first'); return; }
    try {
      addLog(`Pushing queue (org=${orgId})…`);
      await pushQueue(orgId);
      addLog('Push complete');
    } catch (e) {
      addLog(`Push failed: ${e instanceof Error ? e.message : String(e)}`);
    }
  }, [orgId]);

  const handleEnqueueDemo = useCallback(async () => {
    if (!orgId) { addLog('Enter org ID first'); return; }
    try {
      await enqueueOp({
        opType: 'UPDATE_HEAD',
        assetId: assetId || '00000000-0000-0000-0000-000000000000',
        transferId: null,
        baseHeadSeq: 0,
        baseHeadHash: '0000000000000000000000000000000000000000000000000000000000000000',
        payload: { headSeq: 1, headHash: 'demo-head-hash' },
      });
      addLog('Demo op enqueued (offline-ready)');
    } catch (e) {
      addLog(`Enqueue failed: ${e instanceof Error ? e.message : String(e)}`);
    }
  }, [orgId, assetId]);

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">Offline Sync</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>

        <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm max-w-3xl">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
            <div className="p-3 rounded border">
              <div className="text-xs text-muted">Online</div>
              <div className={`font-medium ${st.online ? 'text-green-600' : 'text-red-600'}`}>
                {st.online ? 'Yes' : 'No'}
              </div>
            </div>
            <div className="p-3 rounded border">
              <div className="text-xs text-muted">Synced</div>
              <div className={`font-medium ${st.synced ? 'text-green-600' : 'text-amber-600'}`}>
                {st.synced ? 'Yes' : 'No'}
              </div>
            </div>
            <div className="p-3 rounded border">
              <div className="text-xs text-muted">Pending ops</div>
              <div className={`font-medium ${st.pendingEvents === 0 ? 'text-green-600' : 'text-amber-600'}`}>
                {st.pendingEvents}
              </div>
            </div>
          </div>

          <form onSubmit={(e) => { e.preventDefault(); handlePull(); }} className="space-y-4 mb-6">
            <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
              <div>
                <label className="block text-xs font-medium text-muted mb-1">Org ID</label>
                <input
                  type="text"
                  className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                  value={orgId}
                  onChange={(e) => setOrgId(e.target.value)}
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-muted mb-1">Asset ID (optional)</label>
                <input
                  type="text"
                  className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                  value={assetId}
                  onChange={(e) => setAssetId(e.target.value)}
                />
              </div>
              <div className="flex items-end">
                <button
                  type="submit"
                  disabled={!st.online || !orgId}
                  className="w-full px-4 py-2 rounded-md bg-primary text-white font-medium hover:bg-primary-hover disabled:opacity-50"
                >
                  Pull from server
                </button>
              </div>
              <div className="flex items-end">
                <button
                  onClick={handlePush}
                  disabled={!st.online || st.pendingEvents === 0}
                  className="w-full px-4 py-2 rounded-md bg-primary text-white font-medium hover:bg-primary-hover disabled:opacity-50"
                >
                  Push queue
                </button>
              </div>
            </div>
          </form>

          <div className="space-y-3 mb-6">
            <h3 className="text-sm font-semibold">Offline-ready op</h3>
            <button
              onClick={handleEnqueueDemo}
              disabled={!st.online || !orgId || !assetId}
              className="w-full px-4 py-2 rounded-md border border-border rounded-md bg-background text-foreground hover:bg-muted disabled:opacity-50 text-sm"
            >
              Enqueue demo UPDATE_HEAD op
            </button>
            <p className="text-xs text-muted">Queues an op locally; push when online.</p>
          </div>

          <div className="border border-border rounded-lg p-4 max-h-64 overflow-y-auto bg-muted/30">
            <h3 className="text-xs font-semibold text-muted mb-2 uppercase tracking-wider">Sync log</h3>
            <div className="text-xs font-mono space-y-1">
              {log.map((line, i) => (
                <div key={i}>{line}</div>
              ))}
              {log.length === 0 && <div className="text-muted">No activity yet</div>}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
