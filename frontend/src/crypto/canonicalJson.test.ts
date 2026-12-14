import { describe, it, expect } from 'vitest';
import { canonicalize } from './canonicalJson';

describe('RFC 8785 canonical JSON', () => {
  it('sorts keys lexicographically', () => {
    const result = canonicalize('{"b":2,"a":1}');
    expect(new TextDecoder().decode(result)).toBe('{"a":1,"b":2}');
  });

  it('produces same bytes for different key order', () => {
    const r1 = canonicalize('{"z":1,"a":2,"m":3}');
    const r2 = canonicalize('{"a":2,"m":3,"z":1}');
    expect(r1).toEqual(r2);
  });

  it('sorts nested object keys recursively', () => {
    const result = canonicalize('{"outer":{"z":1,"inner":"value"}}');
    expect(new TextDecoder().decode(result)).toBe('{"outer":{"inner":"value","z":1}}');
  });

  it('preserves Unicode as UTF-8', () => {
    const result = canonicalize('{"name":"\\u4e2d\\u6587"}');
    expect(new TextDecoder().decode(result)).toBe('{"name":"中文"}');
  });

  it('preserves empty array', () => {
    const result = canonicalize('{"items":[]}');
    expect(new TextDecoder().decode(result)).toBe('{"items":[]}');
  });

  it('preserves empty object', () => {
    const result = canonicalize('{"data":{}}');
    expect(new TextDecoder().decode(result)).toBe('{"data":{}}');
  });

  it('empty object canonicalizes to braces', () => {
    const result = canonicalize('{}');
    expect(new TextDecoder().decode(result)).toBe('{}');
  });

  it('preserves array element order', () => {
    const result = canonicalize('{"list":[1,"two",true,null]}');
    expect(new TextDecoder().decode(result)).toBe('{"list":[1,"two",true,null]}');
  });

  it('escapes special characters in strings', () => {
    const result = canonicalize('{"msg":"hello\\nworld\\t!"}');
    expect(new TextDecoder().decode(result)).toBe('{"msg":"hello\\nworld\\t!"}');
  });

  it('preserves large integers', () => {
    const result = canonicalize('{"big":9007199254740991}');
    expect(new TextDecoder().decode(result)).toBe('{"big":9007199254740991}');
  });

  it('rejects floating-point numbers', () => {
    expect(() => canonicalize('{"value":1.5}')).toThrow(/Floating-point/);
  });

  it('rejects invalid JSON', () => {
    expect(() => canonicalize('{invalid}')).toThrow();
  });
});
