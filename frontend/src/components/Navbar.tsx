import Brand from './Brand';

interface NavbarProps {
  onMenuToggle: () => void;
  isOpen: boolean;
}

export default function Navbar({ onMenuToggle, isOpen }: NavbarProps) {
  return (
    <header className="border-b border-border bg-background sticky top-0 z-10">
      <div className="flex items-center justify-between px-6 py-4">
        <button
          onClick={onMenuToggle}
          className="lg:hidden p-2 text-foreground hover:bg-accent rounded-md"
          aria-label="Toggle navigation"
          aria-expanded={isOpen}
        >
          <span className="sr-only">Open main menu</span>
          <svg
            xmlns="http://www.w3.org/2000/svg"
            className="h-6 w-6 fill-none viewBox='0 0 24 24' stroke='currentColor'"
            aria-hidden="true"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth="2"
              d="M4 6h16M4 12h16M4 18h16"
            />
          </svg>
        </button>
        <Brand />
        <div className="flex items-center gap-4 text-sm text-muted">
          <span className="hidden sm:inline">CustodyMesh v0.1.0</span>
          <span className="inline-flex items-center gap-1.5 px-2 py-1 rounded bg-success/10 text-success border border-success/20">
            <span className="h-2 w-2 rounded-full bg-success animate-pulse" aria-hidden="true" />
            System online
          </span>
        </div>
      </div>
    </header>
  );
}
