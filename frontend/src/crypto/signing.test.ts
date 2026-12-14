import { describe, it, expect } from 'vitest';
import { generateKeyPair, sign, verify, importPublicKey, exportPublicKey } from './signing';

describe('Ed25519 digital signatures', () => {
  it('generateKeyPair produces non-null keys', async () => {
    const pair = await generateKeyPair();
    expect(pair.publicKey).toBeDefined();
    expect(pair.privateKey).toBeDefined();
  });

  it('sign and verify round trip', async () => {
    const pair = await generateKeyPair();
    const encoder = new TextEncoder();
    const message = encoder.encode('test message');
    const signature = await sign(pair.privateKey, message);
    expect(await verify(pair.publicKey, message, signature)).toBe(true);
  });

  it('modified message fails verification', async () => {
    const pair = await generateKeyPair();
    const encoder = new TextEncoder();
    const sig = await sign(pair.privateKey, encoder.encode('original'));
    expect(await verify(pair.publicKey, encoder.encode('tampered'), sig)).toBe(false);
  });

  it('wrong key fails verification', async () => {
    const pair1 = await generateKeyPair();
    const pair2 = await generateKeyPair();
    const encoder = new TextEncoder();
    const message = encoder.encode('test');
    const sig = await sign(pair1.privateKey, message);
    expect(await verify(pair2.publicKey, message, sig)).toBe(false);
  });

  it('invalid signature rejected safely', async () => {
    const pair = await generateKeyPair();
    const encoder = new TextEncoder();
    const message = encoder.encode('test');
    expect(await verify(pair.publicKey, message, 'not-a-valid-signature')).toBe(false);
  });

  it('different key pairs produce different signatures', async () => {
    const pair1 = await generateKeyPair();
    const pair2 = await generateKeyPair();
    const encoder = new TextEncoder();
    const message = encoder.encode('same message');
    const sig1 = await sign(pair1.privateKey, message);
    const sig2 = await sign(pair2.privateKey, message);
    expect(sig1).not.toBe(sig2);
  });

  it('import public key from base64', async () => {
    const pair = await generateKeyPair();
    const exported = await importPublicKey(await exportPublicKey(pair.publicKey));
    const encoder = new TextEncoder();
    const message = encoder.encode('test');
    const sig = await sign(pair.privateKey, message);
    expect(await verify(exported, message, sig)).toBe(true);
  });

  it('private key is non-extractable', async () => {
    const pair = await generateKeyPair();
    // Attempt to export the private key must fail
    await expect(
      crypto.subtle.exportKey('pkcs8', pair.privateKey)
    ).rejects.toThrow();
  });
});
