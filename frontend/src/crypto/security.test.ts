import { describe, it, expect } from 'vitest';
import { canonicalize } from './canonicalJson';
import { sha256Hex } from './hashing';
import { generateKeyPair } from './signing';
import {
  signWithContext,
  verifyWithContext,
  CONTEXT_OFFER,
  CONTEXT_ACCEPTANCE,
  eventHash,
} from './contextSigning';

/**
 * Security attack tests per Part 6 of Phase 1 specification.
 */
describe('Security: payload tampering detection', () => {
  it('one character change causes signature verification to fail', async () => {
    const pair = await generateKeyPair();
    const original = '{"assetId":"abc123","value":100}';
    const sig = await signWithContext(pair.privateKey, CONTEXT_OFFER, original);
    const tampered = '{"assetId":"abc123","value":101}';
    expect(await verifyWithContext(pair.publicKey, CONTEXT_OFFER, tampered, sig)).toBe(false);
  });

  it('event body modification changes the event hash', async () => {
    const hash1 = await eventHash('{"type":"HANDOFF","assetId":"abc"}');
    const hash2 = await eventHash('{"type":"HANDOFF","assetId":"abd"}');
    expect(hash1).not.toBe(hash2);
  });

  it('changing context prefix causes signature verification to fail', async () => {
    const pair = await generateKeyPair();
    const canonical = '{"assetId":"abc"}';
    const sigOffer = await signWithContext(pair.privateKey, CONTEXT_OFFER, canonical);
    // Verify with acceptance context instead of offer context
    expect(await verifyWithContext(pair.publicKey, CONTEXT_ACCEPTANCE, canonical, sigOffer)).toBe(false);
  });

  it('incorrect public key causes verification to fail', async () => {
    const pair1 = await generateKeyPair();
    const pair2 = await generateKeyPair();
    const canonical = '{"test":"data"}';
    const sig = await signWithContext(pair1.privateKey, CONTEXT_OFFER, canonical);
    expect(await verifyWithContext(pair2.publicKey, CONTEXT_OFFER, canonical, sig)).toBe(false);
  });

  it('malformed signature is rejected safely', async () => {
    const pair = await generateKeyPair();
    const canonical = '{"test":"data"}';
    expect(await verifyWithContext(pair.publicKey, CONTEXT_OFFER, canonical, '!!!invalid!!!')).toBe(false);
    expect(await verifyWithContext(pair.publicKey, CONTEXT_OFFER, canonical, '')).toBe(false);
    expect(await verifyWithContext(pair.publicKey, CONTEXT_OFFER, canonical, 'AAAA')).toBe(false);
  });

  it('reordering JSON properties produces identical canonical bytes', () => {
    const r1 = canonicalize('{"c":3,"a":1,"b":2}');
    const r2 = canonicalize('{"a":1,"b":2,"c":3}');
    expect(r1).toEqual(r2);
  });

  it('modifying nested object changes canonical bytes and hash', async () => {
    const bytes1 = canonicalize('{"outer":{"inner":"original"}}');
    const bytes2 = canonicalize('{"outer":{"inner":"modified"}}');
    expect(bytes1).not.toEqual(bytes2);

    const hash1 = await sha256Hex(new TextDecoder().decode(bytes1));
    const hash2 = await sha256Hex(new TextDecoder().decode(bytes2));
    expect(hash1).not.toBe(hash2);
  });

  it('invalid numeric input is rejected', () => {
    expect(() => canonicalize('{"value":1.5}')).toThrow(/Floating-point/);
    expect(() => canonicalize('{"value":0.001}')).toThrow(/Floating-point/);
  });

  it('wrong signature encoding is rejected', async () => {
    const pair = await generateKeyPair();
    const canonical = '{"test":"data"}';
    const sig = await signWithContext(pair.privateKey, CONTEXT_OFFER, canonical);
    // Truncated signature
    const truncated = sig.slice(0, 10);
    expect(await verifyWithContext(pair.publicKey, CONTEXT_OFFER, canonical, truncated)).toBe(false);
    // Extended signature
    const extended = sig + 'AAAA';
    expect(await verifyWithContext(pair.publicKey, CONTEXT_OFFER, canonical, extended)).toBe(false);
  });

  it('private key extraction fails', async () => {
    const pair = await generateKeyPair();
    await expect(crypto.subtle.exportKey('pkcs8', pair.privateKey)).rejects.toThrow();
    await expect(crypto.subtle.exportKey('raw', pair.privateKey)).rejects.toThrow();
  });

  it('tampered event body produces different hash', async () => {
    const original = await eventHash('{"type":"HANDOFF","seq":0,"prevHash":"0000"}');
    const tampered = await eventHash('{"type":"HANDOFF","seq":1,"prevHash":"0000"}');
    expect(original).not.toBe(tampered);
  });

  it('signature from one context does not verify under another', async () => {
    const pair = await generateKeyPair();
    const canonical = '{"assetId":"test"}';
    const eventSig = await signWithContext(pair.privateKey, 'CustodyMesh:v1:event', canonical);
    expect(await verifyWithContext(pair.publicKey, CONTEXT_OFFER, canonical, eventSig)).toBe(false);
    expect(await verifyWithContext(pair.publicKey, CONTEXT_ACCEPTANCE, canonical, eventSig)).toBe(false);
  });
});
