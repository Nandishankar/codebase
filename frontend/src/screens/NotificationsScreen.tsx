import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { notificationApi } from '@/services/api';

export default function NotificationsScreen() {
  const [userId, setUserId] = useState('');
  const [notifications, setNotifications] = useState<any[]>([]);
  const [unread, setUnread] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!userId) { setLoading(false); return; }
    Promise.all([notificationApi.listForUser(userId), notificationApi.unreadCount(userId)])
      .then(([list, count]) => { setNotifications(list); setUnread(count.unreadCount); })
      .catch((e) => setError(e instanceof Error ? e.message : 'Failed to load notifications'))
      .finally(() => setLoading(false));
  }, [userId]);

  const markRead = async (id: string) => {
    try {
      await notificationApi.markRead(id, userId);
      setNotifications(notifications.map((n) => n.id === id ? { ...n, read: true } : n));
      setUnread(Math.max(0, unread - 1));
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Mark read failed');
    }
  };

  const markAllRead = async () => {
    try {
      await notificationApi.markAllRead(userId);
      setNotifications(notifications.map((n) => ({ ...n, read: true })));
      setUnread(0);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Mark all read failed');
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <div className="px-6 py-4 lg:px-8 lg:py-6">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-semibold">Notifications</h1>
          <Link to="/assets" className="px-4 py-2 rounded-md text-primary hover:underline">Back to assets</Link>
        </div>

        <div className="bg-sidebar border border-border rounded-lg p-6 shadow-sm max-w-3xl">
          <div className="mb-6">
            <label className="block text-sm font-medium text-foreground mb-1">User ID</label>
            <input
              type="text"
              className="w-full px-3 py-2 border border-border rounded-md bg-background text-foreground focus:ring-2 focus:ring-primary focus:border-transparent outline-none"
              value={userId}
              onChange={(e) => { setUserId(e.target.value); setNotifications([]); setUnread(0); }}
            />
            <div className="mt-2 flex gap-2">
              <span className={`text-xs font-medium ${unread > 0 ? 'text-amber-600' : 'text-green-600'}`}>
                {unread} unread
              </span>
              {unread > 0 && (
                <button onClick={markAllRead} className="px-3 py-1 rounded text-xs text-primary border border-primary/20 hover:bg-primary/5">
                  Mark all read
                </button>
              )}
            </div>
          </div>

          {error && (
            <div className="p-3 rounded bg-red-50 text-red-700 border border-red-100 text-sm mb-4">{error}</div>
          )}

          {loading ? (
            <p className="text-sm text-muted">Loading…</p>
          ) : notifications.length === 0 ? (
            <p className="text-sm text-muted">No notifications.</p>
          ) : (
            <div className="space-y-2">
              {notifications.map((n) => (
                <div key={n.id} className={`p-3 rounded border ${n.read ? 'bg-muted/20 border-border' : 'bg-blue-50 border-blue-100'}`}>
                  <div className="flex justify-between items-start">
                    <div>
                      <div className="text-xs font-medium">{n.type}</div>
                      <div className="text-sm text-foreground">{n.message}</div>
                      <div className="text-xs text-muted">{n.createdAt}</div>
                    </div>
                    {!n.read && (
                      <button
                        onClick={() => markRead(n.id)}
                        className="px-2 py-1 rounded text-xs text-primary border border-primary/20 hover:bg-primary/5"
                      >
                        Mark read
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
