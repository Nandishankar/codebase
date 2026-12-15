import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { keyApi } from '@/services/api';

export default function KeySetupScreen() {
  const [userId, setUserId] = useState('');
  const [deviceLabel, setDeviceLabel] = useState('');
  const [publicKey, setPublicKey] = useState('');
  const [keyFingerprint, setKeyFingerprint] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const generateKey = async () => {
    if (!window.crypto?.subtle) {
      setError('WebCrypto not available in this browser');
      return;
    }
    try {
      const pair = await window.crypto.subtle.generateKey(
        { name: 'Ed25519' },
        false,
        ['sign', 'verify']
      );
      const exported = await window.crypto.subtle.exportKey('raw', pair.publicKey);
      const bytes = new Uint8Array(exported);
      const fingerprint = Array.from(bytes)
        .map((b) => b.toString(16).padStart(2, '0'))
        .join('');
      const b64 = btoa(String.fromCodePoint(...bytes));
      setPublicKey(b64);
      setKeyFingerprint(fingerprint);
    } catch (err) {
      setError('Key generation failed');
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await keyApi.register(userId, deviceLabel, publicKey, keyFingerprint);
      navigate('/');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Key registration failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="mb-6">
          <h1 className="text-2xl font-semibold">Key Setup</h1>
          <p className="text-muted mt-1">
            Generate and register an Ed25519 signing key for this device. Private keys never leave the browser.
          </p>
        </div>
        <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm max-w-2xl">
          <form onSubmit={handleSubmit} className="space-y-6">
            {error && (
              <div className="p-3 rounded bg-red-50 text-red-700 border border-red-100 text-sm">
                {error}
              </div>
            )}
            <div>
              <label className="block text-sm font-medium text-foreground mb-1">User ID</label>
              <input
                type="text"
                required
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                value={userId}
                onChange={(e) => setUserId(e.target.value)}
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-foreground mb-1">Device Label</label>
              <input
                type="text"
                required
                placeholder="e.g. Laptop, iPad, Phone"
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                value={deviceLabel}
                onChange={(e) => setDeviceLabel(e.target.value)}
              />
            </div>
            <div className="bg-muted/20 rounded p-4 border border-border">
              <div className="flex items-center justify-between mb-2">
                <span className="text-xs font-medium text-muted">Public Key (base64)</span>
                <button
                  type="button"
                  onClick={generateKey}
                  disabled={loading}
                  className="px-3 py-1 rounded text-xs text-primary hover:bg-primary/10 transition-colors"
                >
                  Generate Ed25519 Key
                </button>
              </div>
              <textarea
                readOnly
                rows={3}
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-sm font-mono text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
                value={publicKey}
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-foreground mb-1">Key Fingerprint (hex)</label>
              <input
                type="text"
                readOnly
                className="w-full px-3 py-2 border border-border rounded-md bg-background text-sm font-mono text-foreground"
                value={keyFingerprint}
              />
            </div>
            <button
              type="submit"
              disabled={loading || !publicKey}
              className="w-full px-4 py-2 rounded-md bg-primary text-white font-medium hover:bg-primary-hover disabled:opacity-50 transition-colors"
            >
              {loading ? 'Registering...' : 'Register Key'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
