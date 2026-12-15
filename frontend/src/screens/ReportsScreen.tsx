import { Link } from 'react-router-dom';

export default function ReportsScreen() {
  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">Reports &amp; Verification</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>

        <div className="max-w-2xl">
          <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm">
            <h2 className="text-sm font-semibold mb-4">Generate verification package</h2>
            <p className="text-sm text-muted mb-4">
              Export a custody manifest (custodymesh-export-v1) for an organization or asset,
              then verify it offline with the standalone verifier.
            </p>
            <Link to="/export" className="px-4 py-2 rounded-md bg-primary text-white font-medium hover:bg-primary-hover inline-block">
              Go to Export
            </Link>
          </div>

          <div className="mt-6 bg-sidebar border border-border rounded-lg p-6 shadow-sm">
            <h2 className="text-sm font-semibold mb-4">Standalone verifier</h2>
            <p className="text-sm text-muted mb-4">
              Independent offline tool that verifies SHA-256 hash chain integrity of a custody
              manifest. Runs entirely in the browser — no server required.
            </p>
            <a href="/verifier/" target="_blank" rel="noopener noreferrer" className="px-4 py-2 rounded-md border border-border text-foreground hover:bg-muted inline-block">
              Open verifier
            </a>
          </div>
        </div>
      </div>
    </div>
  );
}
