import { useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { transferApi } from '@/services/api';
import { signWithContext, CONTEXT_ACCEPTANCE } from '@/crypto/contextSigning';
import { canonicalize } from '@/crypto/canonicalJson';

export default function AcceptHandoffScreen() {
  const { id } = useParams<{ id: string }>();
  const [acceptanceJson, setAcceptanceJson] = useState('');
  const [receiverSig, setReceiverSig] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const accept = async () => {
    setError('');
    setLoading(true);
    try {
      const acceptanceBody = {
        transferId: id,
        action: 'HANDOFF_ACCEPTANCE',
        acceptedAt: new Date().toISOString(),
      };
      const canonical = canonicalize(JSON.stringify(acceptanceBody));
      const pair = await window.crypto.subtle.generateKey({ name: 'Ed25519' }, false, ['sign']);
      const sig = await signWithContext(pair.privateKey, CONTEXT_ACCEPTANCE, new TextDecoder().decode(canonical));
      setAcceptanceJson(JSON.stringify(acceptanceBody));
      setReceiverSig(sig);

      await transferApi.accept(id!, JSON.stringify(acceptanceBody), sig);
      navigate('/assets');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Acceptance failed');
    } finally {
      setLoading(false);
    }
  };

  const reject = async () => {
    setError('');
    setLoading(true);
    try {
      await transferApi.reject(id!, 'Receiver declined handoff');
      navigate('/assets');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Rejection failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">Accept Handoff</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>
        <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm max-w-2xl">
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-foreground mb-1">Transfer ID</label>
              <p className="text-sm font-mono text-muted">{id || '—'}</p>
            </div>
            <div className="bg-muted/20 rounded p-4 border border-border">
              <label className="block text-xs font-medium text-muted mb-2">Acceptance payload</label>
              <textarea readOnly rows={4} className="w-full px-3 py-2 border border-border rounded-md bg-background text-sm font-mono text-foreground" value={acceptanceJson} />
            </div>
            <div className="bg-muted/20 rounded p-4 border border-border">
              <label className="block text-xs font-medium text-muted mb-2">Ed25519 Signature</label>
              <input readOnly className="w-full px-3 py-2 border border-border rounded-md bg-background text-sm font-mono text-foreground" value={receiverSig} />
            </div>
            <div className="flex gap-3">
              <button onClick={accept} disabled={loading} className="flex-1 px-4 py-2 rounded-md bg-primary text-white font-medium hover:bg-primary-hover disabled:opacity-50">
                {loading ? 'Accepting…' : 'Accept Handoff'}
              </button>
              <button onClick={reject} disabled={loading} className="px-4 py-2 rounded-md border border-border text-foreground hover:bg-muted/100">
                Reject
              </button>
            </div>
          </div>
          {error && (
            <div className="mt-4 p-3 rounded bg-red-50 text-red-700 border border-red-100 text-sm">
              {error}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
