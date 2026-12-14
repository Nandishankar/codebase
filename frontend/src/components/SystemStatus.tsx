export default function SystemStatus() {
  return (
    <section className="mt-8 border border-border rounded-md bg-sidebar p-6">
      <h2 className="text-sm font-semibold uppercase tracking-wider text-muted">System status</h2>
      <div className="mt-4 flex flex-col gap-3">
        <div className="flex items-center justify-between text-sm">
          <span className="text-foreground">Backend API</span>
          <span className="flex items-center gap-1.5 text-muted">
            <span className="h-2 w-2 rounded-full bg-muted" aria-hidden="true" />
            Not connected
          </span>
        </div>
        <div className="flex items-center justify-between text-sm">
          <span className="text-foreground">Database</span>
          <span className="flex items-center gap-1.5 text-muted">
            <span className="h-2 w-2 rounded-full bg-muted" aria-hidden="true" />
            Not connected
          </span>
        </div>
        <div className="flex items-center justify-between text-sm">
          <span className="text-foreground">Offline queue</span>
          <span className="flex items-center gap-1.5 text-muted">
            <span className="h-2 w-2 rounded-full bg-muted" aria-hidden="true" />
            Empty
          </span>
        </div>
      </div>
      <p className="mt-3 text-xs text-muted">
        Backend connectivity will be established in Phase 2. Offline handoff and sync
        are implemented in Phases 1 and 5.
      </p>
    </section>
  );
}
