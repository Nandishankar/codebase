import Dexie, { Table } from 'dexie';

export interface CustodyEvent {
  id: string;
  assetId: string;
  seq: number;
  type: string;
  prevHash: string;
  eventHash: string;
  bodyJson: unknown;
  receivedAt: string;
}

export interface SyncQueueItem {
  id: string;
  opType: string;
  assetId: string;
  transferId?: string | null;
  payload: unknown;
  baseHeadSeq?: number | null;
  baseHeadHash?: string | null;
  status: 'pending' | 'sent' | 'conflicted';
  createdAt: string;
}

export interface SyncCursor {
  orgId: string;
  assetId?: string | null;
  lastSyncedAt: string;
}

export class CustodyMeshDB extends Dexie {
  custodyEvents!: Table<CustodyEvent, string>;
  syncQueue!: Table<SyncQueueItem, string>;
  syncCursor!: Table<SyncCursor, [string, string | null]>;

  constructor() {
    super('CustodyMeshDB');
    this.version(1).stores({
      custodyEvents: 'id, assetId, seq, eventHash',
    });
    this.version(2).stores({
      custodyEvents: 'id, assetId, seq, eventHash',
      syncQueue: 'id, status, createdAt, assetId',
      syncCursor: '[orgId+assetId]',
    });
  }
}

export const db = new CustodyMeshDB();
