import { useState } from 'react';
import Navbar from '@/components/Navbar';
import DashboardPlaceholder from '@/components/DashboardPlaceholder';
import SystemStatus from '@/components/SystemStatus';

export default function App() {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="min-h-screen bg-background text-foreground">
      <Navbar onMenuToggle={() => setSidebarOpen((prev) => !prev)} isOpen={sidebarOpen} />
      <div className="flex flex-col lg:flex-row">
        <aside
          className={`fixed lg:relative lg:inset-0 lg:w-64 bg-sidebar border-r border-border transition-all duration-300 ${
            sidebarOpen ? 'translate-x-0' : '-translate-x-full'
          }`}
        >
          <nav className="p-4 space-y-2">
            <button
              onClick={() => setSidebarOpen(false)}
              className="w-full text-sm text-foreground transition-colors hover:text-primary"
            >
              Dashboard
            </button>
            <button
              className="w-full text-sm text-foreground transition-colors hover:text-primary opacity-50 cursor-not-allowed"
              disabled
            >
              Assets
            </button>
            <button
              className="w-full text-sm text-foreground transition-colors hover:text-primary opacity-50 cursor-not-allowed"
              disabled
            >
              Handoffs
            </button>
            <button
              className="w-full text-sm text-foreground transition-colors hover:text-primary opacity-50 cursor-not-allowed"
              disabled
            >
              Conflicts
            </button>
          </nav>
        </aside>
        <main className="flex-1 p-6 lg:p-8">
          <DashboardPlaceholder />
          <SystemStatus />
        </main>
      </div>
    </div>
  );
}
