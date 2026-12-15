import { db, type SyncQueueItem } from '@/db/database';
import { isOnline, listenForOnlineStatus } from '@/offline/status';
import { syncApi } from '@/services/api';

export interface SyncStatus {
  online: boolean;
  synced: boolean;
  pendingEvents: number;
}

let listeners: Array<(status: SyncStatus) => void> = [];
let status: SyncStatus = { online: true, synced: true, pendingEvents: 0 };

function emit() {
  listeners.forEach((fn) => fn(status));
}

export function subscribe(fn: (status: SyncStatus) => void) {
  listeners.push(fn);
  fn(status);
  return () => {
    listeners = listeners.filter((f) => f !== fn);
  };
}

export function getStatus(): SyncStatus {
  return status;
}

export function enqueueOp(op: Omit<SyncQueueItem, 'id' | 'status' | 'createdAt'>) {
  return db.syncQueue.add({
    ...op,
    status: 'pending',
    createdAt: new Date().toISOString(),
  } as SyncQueueItem);
}

export async function getPendingOps(): Promise<SyncQueueItem[]> {
  return db.syncQueue.where('status').equals('pending').toArray();
}

export async function markOpSent(id: string) {
  await db.syncQueue.update(id, { status: 'sent' });
  refreshPending();
}

export async function markOpConflicted(id: string) {
  await db.syncQueue.update(id, { status: 'conflicted' });
  refreshPending();
}

export async function getCursor(orgId: string, assetId: string | null): Promise<string | null> {
  const row = await db.syncCursor.get([orgId, assetId]);
  return row ? row.lastSyncedAt : null;
}

export async function setCursor(orgId: string, assetId: string | null, lastSyncedAt: string) {
  await db.syncCursor.put({ orgId, assetId, lastSyncedAt });
}

async function refreshPending() {
  const count = await db.syncQueue.where('status').equals('pending').count();
  status.pendingEvents = count;
  status.synced = count === 0;
  emit();
}

export async function pullChanges(orgId: string, assetId: string | null): Promise<void> {
  if (!isOnline()) return;
  const since = await getCursor(orgId, assetId);
  const snap = await syncApi.pull(orgId, assetId ?? undefined, since ?? undefined);

  await db.transaction('rw', db.custodyEvents, async () => {
    for (const e of snap.events) {
      await db.custodyEvents.put({
        id: e.id,
        assetId: e.assetId,
        seq: e.seq,
        type: e.type,
        prevHash: e.prevHash,
        eventHash: e.eventHash,
        bodyJson: e.bodyJson,
        receivedAt: e.receivedAt,
      });
    }
  });

  await setCursor(orgId, assetId, snap.serverNow);
  status.synced = true;
  emit();
}

export async function pushQueue(orgId: string): Promise<void> {
  if (!isOnline()) return;
  const ops = await getPendingOps();
  if (ops.length === 0) return;

  const payload = ops.map((o) => ({
    type: o.opType,
    assetId: o.assetId,
    transferId: o.transferId ?? undefined,
    baseHeadSeq: o.baseHeadSeq ?? undefined,
    baseHeadHash: o.baseHeadHash ?? undefined,
    payload: o.payload,
  }));

  const result = await syncApi.push(orgId, payload);

  await db.transaction('rw', db.syncQueue, async () => {
    for (const c of result.conflicts) {
      const op = ops.find((o) => o.opType === c.op && o.assetId === c.assetId);
      if (op) await markOpConflicted(op.id);
    }
    for (const a of result.applied) {
      const op = ops.find((o) => {
        if (a.op === 'APPEND_EVENT') return o.opType === 'APPEND_EVENT' && o.assetId === a.assetId;
        if (a.op === 'UPDATE_HEAD') return o.opType === 'UPDATE_HEAD' && o.assetId === a.assetId;
        return false;
      });
      if (op) await markOpSent(op.id);
    }
    for (const r of result.rejected) {
      const op = ops.find((o) => o.opType === r.op && o.assetId === r.assetId);
      if (op) await markOpSent(op.id);
    }
  });

  await pullChanges(orgId, null);
  refreshPending();
}

export function initSync() {
  status.online = isOnline();
  emit();
  listenForOnlineStatus((online) => {
    status.online = online;
    emit();
    if (online) {
      pushQueue('').catch(() => {});
    }
  });
}
