// Context-prefixed signing per CustodyMesh design document section 4.
//
// Signed bytes format: context prefix + newline + canonical JSON
//
// Contexts:
//   CustodyMesh:v1:offer      - signed by sender
//   CustodyMesh:v1:acceptance - signed by receiver
//   CustodyMesh:v1:event      - event hashing (SHA-256 of prefixed canonical body)

import { sha256HexBytes } from './hashing';
import { sign, verify, importPublicKey, exportPublicKey, KeyPair, generateKeyPair } from './signing';

const CONTEXT_OFFER = 'CustodyMesh:v1:offer';
const CONTEXT_ACCEPTANCE = 'CustodyMesh:v1:acceptance';
const CONTEXT_EVENT = 'CustodyMesh:v1:event';

export { CONTEXT_OFFER, CONTEXT_ACCEPTANCE, CONTEXT_EVENT };
export type { KeyPair };
export { generateKeyPair, importPublicKey, exportPublicKey };

function signingBytes(context: string, canonicalJson: string): Uint8Array {
  const encoder = new TextEncoder();
  return encoder.encode(context + '\n' + canonicalJson);
}

export function offerSigningBytes(canonicalOfferJson: string): Uint8Array {
  return signingBytes(CONTEXT_OFFER, canonicalOfferJson);
}

export function acceptanceSigningBytes(canonicalAcceptanceJson: string): Uint8Array {
  return signingBytes(CONTEXT_ACCEPTANCE, canonicalAcceptanceJson);
}

export function eventHashingBytes(canonicalEventBodyJson: string): Uint8Array {
  return signingBytes(CONTEXT_EVENT, canonicalEventBodyJson);
}

/**
 * Compute the SHA-256 event hash per design document section 4.
 * Server receive time is NOT part of the hash.
 */
export async function eventHash(canonicalEventBodyJson: string): Promise<string> {
  const bytes = eventHashingBytes(canonicalEventBodyJson);
  return sha256HexBytes(bytes);
}

/**
 * Sign with context prefix.
 */
export async function signWithContext(
  privateKey: CryptoKey,
  context: string,
  canonicalJson: string
): Promise<string> {
  return sign(privateKey, signingBytes(context, canonicalJson));
}

/**
 * Verify with context prefix.
 */
export async function verifyWithContext(
  publicKey: CryptoKey,
  context: string,
  canonicalJson: string,
  signature: string
): Promise<boolean> {
  return verify(publicKey, signingBytes(context, canonicalJson), signature);
}
