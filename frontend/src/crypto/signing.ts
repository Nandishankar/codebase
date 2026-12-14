// Ed25519 digital signatures using WebCrypto.
// Private keys are non-extractable and never leave the browser.

export interface KeyPair {
  publicKey: CryptoKey;
  privateKey: CryptoKey;
}

export async function generateKeyPair(): Promise<KeyPair> {
  // Generate with extractable: true so the public key can be exported for server registration.
  // Then re-import the private key with extractable: false so it cannot be exported.
  const initialPair = await crypto.subtle.generateKey(
    {
      name: 'Ed25519',
    },
    true,
    ['sign', 'verify']
  );

  // Export private key temporarily to re-import as non-extractable
  const privateKeyPkcs8 = await crypto.subtle.exportKey('pkcs8', initialPair.privateKey);
  const nonExtractablePrivateKey = await crypto.subtle.importKey(
    'pkcs8',
    privateKeyPkcs8,
    { name: 'Ed25519' },
    false, // <-- non-extractable
    ['sign']
  );

  return {
    publicKey: initialPair.publicKey,
    privateKey: nonExtractablePrivateKey,
  };
}

export async function sign(privateKey: CryptoKey, message: Uint8Array): Promise<string> {
  const signatureBuffer = await crypto.subtle.sign('Ed25519', privateKey, message as unknown as BufferSource);
  const signatureArray = new Uint8Array(signatureBuffer);
  return toBase64(signatureArray);
}

export async function verify(
  publicKey: CryptoKey,
  message: Uint8Array,
  signatureBase64: string
): Promise<boolean> {
  try {
    const signatureBytes = fromBase64(signatureBase64);
    return await crypto.subtle.verify('Ed25519', publicKey, signatureBytes as unknown as BufferSource, message as unknown as BufferSource);
  } catch {
    return false;
  }
}

export async function importPublicKey(base64PublicKey: string): Promise<CryptoKey> {
  const raw = fromBase64(base64PublicKey);
  return await crypto.subtle.importKey(
    'raw',
    raw as unknown as BufferSource,
    { name: 'Ed25519' },
    true,
    ['verify']
  );
}

export async function exportPublicKey(publicKey: CryptoKey): Promise<string> {
  const raw = await crypto.subtle.exportKey('raw', publicKey);
  return toBase64(new Uint8Array(raw));
}

function toBase64(bytes: Uint8Array): string {
  let binary = '';
  for (const b of bytes) {
    binary += String.fromCodePoint(b);
  }
  return btoa(binary);
}

function fromBase64(base64: string): Uint8Array {
  const binary = atob(base64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.codePointAt(i)!;
  }
  return bytes;
}
