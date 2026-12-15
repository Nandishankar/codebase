import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi, orgApi, assetApi } from '@/services/api';

export default function DashboardScreen() {
  const [user, setUser] = useState<{ id: string; email: string; fullName: string } | null>(null);
  const [orgs, setOrgs] = useState<{ id: string; name: string; slug: string }[]>([]);
  const [assets, setAssets] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    authApi.me()
      .then(setUser)
      .catch(() => navigate('/login'))
      .finally(() => setLoading(false));
  }, [navigate]);

  useEffect(() => {
    if (!user) return;
    orgApi.list().then(setOrgs);
    assetApi.list().then((a) => setAssets(a));
  }, [user]);

  if (loading) {
    return (
      <div className="min-h-screen bg-background flex items-center justify-center">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary" />
      </div>
    );
  }
  if (!user) return null;

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b border-border bg-background sticky top-0 z-10">
        <div className="flex items-center justify-between px-6 py-4">
          <Link to="/" className="flex items-center gap-2 text-primary font-bold text-lg tracking-tight">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <rect width="18" height="18" x="3" y="3" rx="2" ry="2" />
              <path d="M3 9l18 6" />
            </svg>
            <span>CustodyMesh</span>
          </Link>
          <div className="flex items-center gap-4 text-sm">
            <span className="text-muted">{user.fullName}</span>
            <button onClick={() => authApi.logout().then(() => navigate('/login'))} className="text-sm text-red-600 hover:underline">
              Sign out
            </button>
          </div>
        </div>
      </header>
      <div className="flex flex-col lg:flex-row">
        <aside className="hidden lg:flex lg:w-64 flex-col border-r border-border bg-sidebar p-6">
          <nav className="space-y-2">
            <Link to="/" className="block px-3 py-2 rounded-md text-primary bg-primary/10 font-medium">Dashboard</Link>
            <Link to="/assets" className="block px-3 py-2 rounded-md text-foreground hover:text-primary transition-colors">Assets</Link>
            <Link to="/assets/register" className="block px-3 py-2 rounded-md text-foreground hover:text-primary transition-colors">Register Asset</Link>
            <Link to="/keys/setup" className="block px-3 py-2 rounded-md text-foreground hover:text-primary transition-colors">Key Setup</Link>
          </nav>
        </aside>
        <main className="flex-1 p-6 lg:p-8">
          <h1 className="text-2xl font-semibold mb-6">Dashboard</h1>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div className="bg-sidebar border border-border rounded-lg p-6">
              <p className="text-sm text-muted">Organizations</p>
              <p className="text-3xl font-semibold">{orgs.length}</p>
            </div>
            <div className="bg-sidebar border border-border rounded-lg p-6">
              <p className="text-sm text-muted">Assets</p>
              <p className="text-3xl font-semibold">{assets.length}</p>
            </div>
            <div className="bg-sidebar border border-border rounded-lg p-6">
              <p className="text-sm text-muted">Pending Transfers</p>
              <p className="text-3xl font-semibold">0</p>
            </div>
          </div>
          <div className="bg-sidebar border border-border rounded-lg p-6">
            <h2 className="text-sm font-semibold uppercase tracking-wider text-muted mb-4">Recent Assets</h2>
            {assets.length === 0 ? (
              <p className="text-sm text-muted">No assets registered yet.</p>
            ) : (
              <ul className="space-y-3">
                {assets.slice(0, 5).map((a) => (
                  <li key={a.id} className="flex justify-between items-center text-sm border-b pb-2">
                    <span className="text-foreground">{a.tag}</span>
                    <span className="text-muted">{a.status}</span>
                  </li>
                ))}
              </ul>
            )}
          </div>
        </main>
      </div>
    </div>
  );
}
