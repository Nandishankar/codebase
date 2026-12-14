export interface User {
  id: string;
  email: string;
  fullName: string;
  role: string;
}

export interface Asset {
  id: string;
  tag: string;
  name: string;
  serial?: string;
  category: string;
  department?: string;
  status: 'AVAILABLE' | 'IN_CUSTODY' | 'CONFLICT' | 'RETIRED';
  custodianId?: string;
}

export interface Transfer {
  id: string;
  assetId: string;
  fromUserId: string;
  toUserId: string;
  state: 'PENDING_ACCEPTANCE' | 'COMPLETED' | 'REJECTED' | 'CANCELLED' | 'EXPIRED' | 'CONFLICTED';
}

export interface SystemStatus {
  online: boolean;
  synced: boolean;
  pendingEvents: number;
}
