package com.privtrace.ds;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.BitSet;

/**
 * Space-saving Bloom filter. Tokens are salted + hashed with SHA-256, so the bit array
 * cannot be reversed into identities. Lookup cost is O(k).
 */
public class BloomFilter {
    private final BitSet bits;
    private final int m;          // number of bits
    private final int k;          // number of hash functions
    private final int capacity;   // expected number of items
    private final byte[] salt;
    private int inserted;

    public BloomFilter(int expectedItems, double falsePositiveRate, String salt) {
        if (expectedItems <= 0 || falsePositiveRate <= 0 || falsePositiveRate >= 1)
            throw new IllegalArgumentException("Invalid Bloom filter parameters.");
        this.capacity = expectedItems;
        this.m = (int) Math.ceil(-expectedItems * Math.log(falsePositiveRate) / (Math.log(2) * Math.log(2)));
        this.k = Math.max(1, (int) Math.round((double) m / expectedItems * Math.log(2)));
        this.bits = new BitSet(m);
        this.salt = salt.getBytes(StandardCharsets.UTF_8);
    }

    private int[] indexes(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] d = md.digest(token.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buf = ByteBuffer.wrap(d);
            long h1 = buf.getLong(0);
            long h2 = buf.getLong(8) | 1L;
            int[] idx = new int[k];
            for (int i = 0; i < k; i++) {
                idx[i] = (int) Math.floorMod(h1 + (long) i * h2, (long) m);
            }
            return idx;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public void add(String token) {
        for (int i : indexes(token)) bits.set(i);
        inserted++;
    }

    /** O(k): false = definitely absent, true = probably present. */
    public boolean mightContain(String token) {
        for (int i : indexes(token)) if (!bits.get(i)) return false;
        return true;
    }

    public boolean bit(int i) { return bits.get(i); }
    public int bitCount() { return m; }
    public int hashCount() { return k; }
    public int capacity() { return capacity; }
    public int inserted() { return inserted; }
    public int bitsSet() { return bits.cardinality(); }
    public double fillRatio() { return (double) bits.cardinality() / m; }
    public int sizeBytes() { return (m + 7) / 8; }

    /** Theoretical false-positive probability for the current load. */
    public double estimatedFalsePositiveRate() {
        return Math.pow(1.0 - Math.exp(-(double) k * inserted / m), k);
    }

    public void clear() {
        bits.clear();
        inserted = 0;
    }
}
