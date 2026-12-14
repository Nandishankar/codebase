import { describe, it, expect } from 'vitest';
import {
  generateKeyPair,
  signWithContext,
  verifyWithContext,
  CONTEXT_OFFER,
  CONTEXT_ACCEPTANCE,
  CONTEXT_EVENT,
  eventHash,
} from './contextSigning';

describe('Context-prefixed signing', () => {
  it('context prefixes match design document', () => {
    expect(CONTEXT_OFFER).toBe('CustodyMesh:v1:offer');
    expect(CONTEXT_ACCEPTANCE).toBe('CustodyMesh:v1:acceptance');
    expect(CONTEXT_EVENT).toBe('CustodyMesh:v1:event');
  });

  it('sign and verify with context', async () => {
    const pair = await generateKeyPair();
    const canonical = '{"assetId":"abc"}';
    const sig = await signWithContext(pair.privateKey, CONTEXT_OFFER, canonical);
    expect(await verifyWithContext(pair.publicKey, CONTEXT_OFFER, canonical, sig)).toBe(true);
  });

  it('wrong context fails verification', async () => {
    const pair = await generateKeyPair();
    const canonical = '{"assetId":"abc"}';
    const sig = await signWithContext(pair.privateKey, CONTEXT_OFFER, canonical);
    expect(await verifyWithContext(pair.publicKey, CONTEXT_ACCEPTANCE, canonical, sig)).toBe(false);
  });

  it('tampered canonical JSON fails verification', async () => {
    const pair = await generateKeyPair();
    const sig = await signWithContext(pair.privateKey, CONTEXT_OFFER, '{"a":1}');
    expect(await verifyWithContext(pair.publicKey, CONTEXT_OFFER, '{"a":2}', sig)).toBe(false);
  });

  it('event hash is deterministic and 64 chars', async () => {
    const body = '{"type":"HANDOFF","assetId":"abc"}';
    const h1 = await eventHash(body);
    const h2 = await eventHash(body);
    expect(h1).toBe(h2);
    expect(h1).toMatch(/^[0-9a-f]{64}$/);
  });

  it('different bodies produce different event hashes', async () => {
    const h1 = await eventHash('{"type":"HANDOFF"}');
    const h2 = await eventHash('{"type":"REGISTRATION"}');
    expect(h1).not.toBe(h2);
  });

  it('offer and acceptance contexts produce different signatures', async () => {
    const pair = await generateKeyPair();
    const canonical = '{"assetId":"abc"}';
    const sigOffer = await signWithContext(pair.privateKey, CONTEXT_OFFER, canonical);
    const sigAcceptance = await signWithContext(pair.privateKey, CONTEXT_ACCEPTANCE, canonical);
    expect(sigOffer).not.toBe(sigAcceptance);
  });
});
