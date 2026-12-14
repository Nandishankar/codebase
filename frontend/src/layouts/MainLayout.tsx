import { Card, CardHeader, CardTitle, CardContent } from '@/components/ui/card';

export default function MainLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="min-h-screen bg-background">
      <Card className="max-w-4xl mx-auto p-6">
        <CardHeader>
          <CardTitle>Main Layout Placeholder</CardTitle>
        </CardHeader>
        <CardContent>{children}</CardContent>
      </Card>
    </div>
  );
}
