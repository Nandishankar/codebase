// SHA-256 hashing using WebCrypto crypto.subtle.digest.
// Returns lowercase hexadecimal digest identical to the Java implementation.

export async function sha256Hex(input: string): Promise<string> {
  const encoder = new TextEncoder();
  const data = encoder.encode(input);
  return sha256HexBytes(data);
}

export async function sha256HexBytes(data: Uint8Array): Promise<string> {
  const hashBuffer = await crypto.subtle.digest('SHA-256', data as unknown as BufferSource);
  const hashArray = new Uint8Array(hashBuffer);
  return toHex(hashArray);
}

function toHex(bytes: Uint8Array): string {
  let result = '';
  for (const b of bytes) {
    result += b.toString(16).padStart(2, '0');
  }
  return result;
}
