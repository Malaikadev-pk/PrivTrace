package com.privtrace.core;

import java.security.SecureRandom;

/** Generates random rotating code names such as ID-EPH-K7M2. */
public final class PseudonymGenerator {
    private static final SecureRandom RNG = new SecureRandom();
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private PseudonymGenerator() {}

    public static String next() {
        StringBuilder sb = new StringBuilder("ID-EPH-");
        for (int i = 0; i < 4; i++) sb.append(ALPHABET.charAt(RNG.nextInt(ALPHABET.length())));
        return sb.toString();
    }
}
