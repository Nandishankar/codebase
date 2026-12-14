import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/card';

export default function DashboardPlaceholder() {
  return (
    <section className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Dashboard</h1>
        <p className="text-muted">
          CustodyMesh tracks physical assets through verified, two-party signed handoffs.
          Features marked below are placeholders and will be implemented in upcoming phases.
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <Card>
          <CardHeader>
            <CardTitle className="text-sm font-medium">Assets registered</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="text-3xl font-semibold">0</div>
            <p className="text-xs text-muted mt-2">No assets registered yet</p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader>
            <CardTitle className="text-sm font-medium">Pending handoffs</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="text-3xl font-semibold">0</div>
            <p className="text-xs text-muted mt-2">No pending transfers</p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader>
            <CardTitle className="text-sm font-medium">Conflicts</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="text-3xl font-semibold">0</div>
            <p className="text-xs text-muted mt-2">No conflicts detected</p>
          </CardContent>
        </Card>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <FeatureCard title="Register asset" description="Register laboratory equipment with QR code." status="placeholder" />
        <FeatureCard title="New handoff" description="Create and sign a transfer offer." status="placeholder" />
        <FeatureCard title="Accept handoff" description="Receiver signs to accept custody." status="placeholder" />
        <FeatureCard title="Verify history" description="Export and independently verify chain." status="placeholder" />
      </div>
    </section>
  );
}

interface FeatureCardProps {
  title: string;
  description: string;
  status: 'placeholder' | 'active';
}

function FeatureCard({ title, description, status }: FeatureCardProps) {
  return (
    <div className="border border-border rounded-md p-4">
      <h3 className="text-sm font-medium">{title}</h3>
      <p className="text-xs text-muted mt-1">{description}</p>
      <span className={`inline-block mt-2 px-2 py-0.5 rounded text-[10px] font-medium border ${status === 'active' ? 'bg-success/10 text-success border-success/20' : 'bg-muted/10 text-muted border-muted/20'}`}>
        {status === 'active' ? 'Available' : 'Upcoming phase'}
      </span>
    </div>
  );
}
