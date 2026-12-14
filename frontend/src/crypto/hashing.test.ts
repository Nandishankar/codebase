import { describe, it, expect } from 'vitest';
import { sha256Hex } from './hashing';

describe('SHA-256 hashing', () => {
  it('SHA-256 of empty string matches known vector', async () => {
    const hash = await sha256Hex('');
    expect(hash).toBe(
      'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855'
    );
  });

  it('SHA-256 of hello matches known vector', async () => {
    const hash = await sha256Hex('hello');
    expect(hash).toBe(
      '2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824'
    );
  });

  it('SHA-256 output is lowercase hex', async () => {
    const hash = await sha256Hex('test');
    expect(hash).toMatch(/^[0-9a-f]{64}$/);
  });

  it('SHA-256 is deterministic', async () => {
    const h1 = await sha256Hex('test');
    const h2 = await sha256Hex('test');
    expect(h1).toBe(h2);
  });

  it('different inputs produce different hashes', async () => {
    const h1 = await sha256Hex('hello');
    const h2 = await sha256Hex('hellp');
    expect(h1).not.toBe(h2);
  });
});
