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

export class CustodyMeshDB extends Dexie {
  custodyEvents!: Table<CustodyEvent, string>;

  constructor() {
    super('CustodyMeshDB');
    this.version(1).stores({
      custodyEvents: 'id, assetId, seq, eventHash',
    });
  }
}

export const db = new CustodyMeshDB();
