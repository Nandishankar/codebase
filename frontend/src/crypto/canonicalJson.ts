// RFC 8785 (JCS) canonical JSON serialization.
// Produces deterministic UTF-8 bytes identical to the Java implementation.
// Rejects floating-point numbers per CustodyMesh design rule.

export function canonicalize(json: string): Uint8Array {
  const parsed = JSON.parse(json);
  const encoder = new TextEncoder();
  return encoder.encode(appendCanonical(parsed));
}

function appendCanonical(value: unknown): string {
  if (value === null) {
    return 'null';
  }
  if (Array.isArray(value)) {
    const items = value.map(appendCanonical);
    return '[' + items.join(',') + ']';
  }
  if (typeof value === 'object') {
    const keys = Object.keys(value as Record<string, unknown>).sort();
    const pairs = keys.map((key) => appendString(key) + ':' + appendCanonical((value as Record<string, unknown>)[key]));
    return '{' + pairs.join(',') + '}';
  }
  if (typeof value === 'string') {
    return appendString(value);
  }
  if (typeof value === 'number') {
    return appendNumber(value);
  }
  if (typeof value === 'boolean') {
    return value ? 'true' : 'false';
  }
  throw new TypeError(`Unsupported JSON value type: ${typeof value}`);
}

function appendString(value: string): string {
  let result = '"';
  for (let i = 0; i < value.length; i++) {
    const code = value.codePointAt(i)!;
    if (code === 0x22) {
      result += '\\"'; // quotation mark
    } else if (code === 0x5c) {
      result += '\\\\'; // reverse solidus
    } else if (code === 0x08) {
      result += '\\b';
    } else if (code === 0x0c) {
      result += '\\f';
    } else if (code === 0x0a) {
      result += '\\n';
    } else if (code === 0x0d) {
      result += '\\r';
    } else if (code === 0x09) {
      result += '\\t';
    } else if (code < 0x20) {
      result += '\\u' + code.toString(16).padStart(4, '0');
    } else {
      result += value[i];
      if (code > 0xffff) {
        i++; // skip surrogate pair second code unit
      }
    }
  }
  result += '"';
  return result;
}

function appendNumber(value: number): string {
  if (!Number.isFinite(value)) {
    throw new TypeError('Non-finite numeric values are not allowed in signed payloads');
  }
  if (!Number.isInteger(value)) {
    throw new TypeError('Floating-point numbers are not allowed in signed payloads');
  }
  return value.toString();
}
