/// <reference types="vite/client" />

const API_BASE = (import.meta.env as Record<string, string>)['VITE_API_BASE_URL'] || '/api/v1';

async function request(path: string, opts: RequestInit = {}): Promise<Response> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(opts.headers as Record<string, string>),
  };
  const res = await fetch(`${API_BASE}${path}`, { ...opts, headers });
  return res;
}

export async function json<T>(path: string, opts: RequestInit = {}): Promise<T> {
  const res = await request(path, opts);
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: `HTTP ${res.status}` }));
    throw new Error(err.error || `Request failed: ${res.status}`);
  }
  return (await res.json()) as T;
}

export const authApi = {
  register: (email: string, fullName: string, password: string) =>
    json<{ id: string; email: string; fullName: string }>('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ email, fullName, password }),
    }),
  login: (email: string, password: string) =>
    json<{ id: string; email: string; fullName: string }>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),
  logout: () => json<{ message: string }>('/auth/logout', { method: 'POST' }),
  me: () => json<{ id: string; email: string; fullName: string }>('/auth/me'),
};

export const orgApi = {
  list: () => json<{ id: string; name: string; slug: string }[]>('/orgs'),
  create: (name: string, slug: string) =>
    json<{ id: string; name: string; slug: string }>('/orgs', {
      method: 'POST',
      body: JSON.stringify({ name, slug }),
    }),
};

export const assetApi = {
  list: () => json<{ id: string; orgId: string; tag: string; name: string; serial: string; category: string; department: string; status: string; custodianId: string }[]>('/assets'),
  get: (id: string) =>
    json<{ id: string; orgId: string; tag: string; name: string; serial: string; category: string; department: string; status: string; custodianId: string }>(`/assets/${id}`),
  create: (orgId: string, tag: string, name: string, serial: string, category: string, department: string, custodianId?: string) =>
    json<{ id: string }>('/assets', {
      method: 'POST',
      body: JSON.stringify({ orgId, tag, name, serial, category, department, custodianId }),
    }),
};

export const keyApi = {
  list: () => json<{ id: string; userId: string; deviceLabel: string; publicKey: string; keyFingerprint: string; status: string }[]>('/me/keys'),
  register: (userId: string, deviceLabel: string, publicKey: string, keyFingerprint: string) =>
    json<{ id: string }>('/me/keys', {
      method: 'POST',
      body: JSON.stringify({ userId, deviceLabel, publicKey, keyFingerprint }),
    }),
};

export const transferApi = {
  createOffer: (orgId: string, assetId: string, fromUser: string, toUser: string, offerJson: string, senderSig: string) =>
    json<{ id: string; state: string }>('/transfers/offer', {
      method: 'POST',
      body: JSON.stringify({ orgId, assetId, fromUser, toUser, offerJson, senderSig }),
    }),
  accept: (id: string, acceptanceJson: string, receiverSig: string) =>
    json<{ id: string; state: string }>(`/transfers/${id}/accept`, {
      method: 'POST',
      body: JSON.stringify({ acceptanceJson, receiverSig }),
    }),
  reject: (id: string, reason: string) =>
    json<{ id: string; state: string }>(`/transfers/${id}/reject`, {
      method: 'POST',
      body: JSON.stringify({ reason }),
    }),
  cancel: (id: string) =>
    json<{ id: string; state: string }>(`/transfers/${id}/cancel`, {
      method: 'POST',
    }),
  listByAsset: (assetId: string) =>
    json<{ id: string; state: string; fromUser: string; toUser: string; createdAt: string }[]>(`/transfers/asset/${assetId}`),
  pendingForUser: (userId: string) =>
    json<{ id: string; state: string; fromUser: string; toUser: string; createdAt: string }[]>(`/transfers/pending/${userId}`),
};

export const ledgerApi = {
  history: (assetId: string) =>
    json<{ id: string; seq: number; type: string; prevHash: string; eventHash: string; bodyJson: string; receivedAt: string }[]>(`/ledger/asset/${assetId}`),
};

export const evidenceApi = {
  register: (orgId: string, assetId: string, sha256: string, size: number, mime: string, storageKey: string, uploaderId: string) =>
    json<{ id: string }>('/evidence', {
      method: 'POST',
      body: JSON.stringify({ orgId, assetId, sha256, size, mime, storageKey, uploaderId }),
    }),
  listByAsset: (assetId: string) =>
    json<{ id: string; sha256: string; mime: string; size: number }[]>(`/evidence/asset/${assetId}`),
};

export const exportApi = {
  createPackage: (orgId?: string, assetId?: string) =>
    json<{ manifest: string; format: string }>('/export/package', {
      method: 'POST',
      body: JSON.stringify({ orgId, assetId }),
    }),
};

export const syncApi = {
  pull: (orgId: string, assetId?: string, since?: string) =>
    json<{ serverNow: string; assets: any[]; events: any[]; transfers: any[]; headSeqByAsset: Record<string, number>; headHashByAsset: Record<string, string> }>('/sync/pull', {
      method: 'POST',
      body: JSON.stringify({ orgId, assetId, since }),
    }),
  push: (orgId: string, ops: any[]) =>
    json<{ applied: any[]; rejected: any[]; conflicts: any[] }>('/sync/push', {
      method: 'POST',
      body: JSON.stringify({ orgId, ops }),
    }),
  advanceCursor: (userId: string, orgId: string, assetId?: string | null, syncedAt?: string) =>
    json<{ status: string }>('/sync/cursor', {
      method: 'POST',
      body: JSON.stringify({ userId, orgId, assetId, syncedAt: syncedAt || new Date().toISOString() }),
    }),
};

export const conflictApi = {
  listByOrg: (orgId: string) =>
    json<any[]>('/conflicts/org/' + orgId),
  listOpen: (orgId: string) =>
    json<any[]>('/conflicts/org/' + orgId + '/open'),
  resolve: (id: string, resolution: string, resolvedBy?: string) =>
    json<any>(`/conflicts/${id}/resolve`, {
      method: 'POST',
      body: JSON.stringify({ resolution, resolvedBy }),
    }),
};

export const disputeApi = {
  listByOrg: (orgId: string) =>
    json<any[]>('/disputes/org/' + orgId),
  listOpen: (orgId: string) =>
    json<any[]>('/disputes/org/' + orgId + '/open'),
  file: (orgId: string, assetId: string, filedBy: string, reason: string) =>
    json<any>('/disputes', {
      method: 'POST',
      body: JSON.stringify({ orgId, assetId, filedBy, reason }),
    }),
  resolve: (id: string, resolution: string, resolvedBy?: string) =>
    json<any>(`/disputes/${id}/resolve`, {
      method: 'POST',
      body: JSON.stringify({ resolution, resolvedBy }),
    }),
  reject: (id: string, resolution: string, resolvedBy?: string) =>
    json<any>(`/disputes/${id}/reject`, {
      method: 'POST',
      body: JSON.stringify({ resolution, resolvedBy }),
    }),
};

export const adminApi = {
  overview: () =>
    json<{ users: number; organizations: number; assets: number; transfers: number; openConflicts: number; openDisputes: number }>('/admin/overview'),
  users: () =>
    json<any[]>('/admin/users'),
};

export const notificationApi = {
  listForUser: (userId: string) =>
    json<any[]>('/notifications/me?userId=' + userId),
  unreadCount: (userId: string) =>
    json<{ unreadCount: number }>('/notifications/me/unread?userId=' + userId),
  markRead: (id: string, userId: string) =>
    json<any>(`/notifications/${id}/read?userId=${userId}`, { method: 'POST' }),
  markAllRead: (userId: string) =>
    json<any>('/notifications/me/read-all?userId=' + userId, { method: 'POST' }),
};
