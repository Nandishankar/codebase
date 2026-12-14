import { describe, it, expect } from 'vitest';
import { canonicalize } from './canonicalJson';
import { sha256Hex } from './hashing';

describe('Cross-language compatibility', () => {
  it('canonicalization matches Java test vectors', () => {
    const cases: [string, string][] = [
      ['{"b":2,"a":1}', '{"a":1,"b":2}'],
      ['{"z":1,"a":2,"m":3}', '{"a":2,"m":3,"z":1}'],
      ['{"outer":{"z":1,"inner":"value"}}', '{"outer":{"inner":"value","z":1}}'],
      ['{"name":"\\u4e2d\\u6587"}', '{"name":"中文"}'],
      ['{"items":[]}', '{"items":[]}'],
      ['{"data":{}}', '{"data":{}}'],
      ['{}', '{}'],
      ['{"list":[1,"two",true,null]}', '{"list":[1,"two",true,null]}'],
    ];
    for (const [input, expected] of cases) {
      const result = new TextDecoder().decode(canonicalize(input));
      expect(result).toBe(expected);
    }
  });

  it('different key order produces identical bytes', () => {
    const r1 = canonicalize('{"b":2,"a":1}');
    const r2 = canonicalize('{"a":1,"b":2}');
    expect(r1).toEqual(r2);
  });

  it('SHA-256 empty string matches known vector', async () => {
    const hash = await sha256Hex('');
    expect(hash).toBe(
      'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855'
    );
  });

  it('SHA-256 hello matches known vector', async () => {
    const hash = await sha256Hex('hello');
    expect(hash).toBe(
      '2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824'
    );
  });

  it('rejects floating-point numbers', () => {
    expect(() => canonicalize('{"value":1.5}')).toThrow(/Floating-point/);
  });

  it('Java and TypeScript canonical bytes match', () => {
    // This test documents the cross-language compatibility requirement.
    // Both implementations must produce identical UTF-8 bytes for the same input.
    const input = '{"assetId":"abc-123","fromUser":"user1","toUser":"user2","condition":"good"}';
    const tsBytes = canonicalize(input);
    // Java would produce the same bytes via CanonicalJson.canonicalize(input)
    expect(new TextDecoder().decode(tsBytes)).toBe(
      '{"assetId":"abc-123","condition":"good","fromUser":"user1","toUser":"user2"}'
    );
  });
});
