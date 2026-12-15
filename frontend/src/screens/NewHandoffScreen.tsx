import { useEffect, useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { transferApi, assetApi, keyApi } from '@/services/api';
import { signWithContext, CONTEXT_OFFER, generateKeyPair } from '@/crypto/contextSigning';
import { canonicalize } from '@/crypto/canonicalJson';

export default function NewHandoffScreen() {
  const [assets, setAssets] = useState<any[]>([]);
  const [keys, setKeys] = useState<any[]>([]);
  const [selectedAsset, setSelectedAsset] = useState<string>('');
  const [selectedToUser, setSelectedToUser] = useState<string>('');
  const [selectedKey, setSelectedKey] = useState<string>('');
  const [offerJson, setOfferJson] = useState('');
  const [senderSig, setSenderSig] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    assetApi.list()
      .then((a) => { setAssets(a); if (a.length > 0) setSelectedAsset(a[0].id); })
      .catch(() => setError('Failed to load assets'));
    keyApi.list()
      .then(setKeys)
      .catch(() => setError('Failed to load keys'));
  }, []);

  const generateOffer = async () => {
    if (!selectedAsset || !selectedToUser || !selectedKey) {
      setError('Please select asset, recipient, and signing key');
      return;
    }
    setError('');
    setLoading(true);
    try {
      const offerBody = {
        assetId: selectedAsset,
        fromUser: 'current-user',
        toUser: selectedToUser,
        action: 'HANDOFF_OFFER',
        timestamp: new Date().toISOString(),
      };
      const canonical = canonicalize(JSON.stringify(offerBody));
      const keyPair = await generateKeyPair();
      const sig = await signWithContext(keyPair.privateKey, CONTEXT_OFFER, new TextDecoder().decode(canonical));
      setOfferJson(JSON.stringify(offerBody));
      setSenderSig(sig);

      await transferApi.createOffer('org-1', selectedAsset, 'current-user', selectedToUser,
        JSON.stringify(offerBody), sig);
      navigate('/assets');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Handoff offer failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">New Handoff</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>
        <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm max-w-2xl">
          <form onSubmit={(e) => { e.preventDefault(); generateOffer(); }} className="space-y-6">
            {error && (
              <div className="p-3 rounded bg-red-50 text-red-700 border border-red-100 text-sm">
                {error}
              </div>
            )}
            <div>
              <label className="block text-sm font-medium text-foreground mb-1">Asset</label>
              <select
                required
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                value={selectedAsset}
                onChange={(e) => setSelectedAsset(e.target.value)}
              >
                <option value="">Select asset</option>
                {assets.map((a) => (
                  <option key={a.id} value={a.id}>{`${a.tag} — ${a.name}`}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-foreground mb-1">Recipient User ID</label>
              <input
                type="text"
                required
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                value={selectedToUser}
                onChange={(e) => setSelectedToUser(e.target.value)}
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-foreground mb-1">Signing Key</label>
              <select
                required
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                value={selectedKey}
                onChange={(e) => setSelectedKey(e.target.value)}
              >
                <option value="">Select key</option>
                {keys.map((k) => (
                  <option key={k.id} value={k.id}>{`${k.deviceLabel} (${k.keyFingerprint.slice(0, 16)}…)`}</option>
                ))}
              </select>
            </div>
            <div className="bg-muted/20 rounded p-4 border border-border">
              <label className="block text-xs font-medium text-muted mb-2">Offer payload (canonical JSON)</label>
              <textarea
                readOnly
                rows={4}
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-sm font-mono text-foreground"
                value={offerJson}
              />
            </div>
            <div className="bg-muted/20 rounded p-4 border border-border">
              <label className="block text-xs font-medium text-muted mb-2">Ed25519 Signature (base64)</label>
              <input
                readOnly
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-sm font-mono text-foreground"
                value={senderSig}
              />
            </div>
            <button
              type="submit"
              disabled={loading || !selectedAsset || !selectedToUser || !selectedKey}
              className="w-full px-4 py-2 rounded-md bg-primary text-white font-medium hover:bg-primary-hover disabled:opacity-50 transition-colors"
            >
              {loading ? 'Creating handoff…' : 'Create Handoff Offer'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
