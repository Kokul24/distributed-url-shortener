package com.project.urlshortener.util;

import java.security.SecureRandom;

/**
 * Generates unique short codes using Base62 encoding.
 *
 * DSA Concept: Base conversion algorithm.
 * Uses a character pool of [a-zA-Z0-9] (62 characters)
 * to generate compact, URL-safe identifiers.
 */
public final class ShortCodeGenerator {

    private static final String BASE62_CHARS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int DEFAULT_CODE_LENGTH = 6;

    private static final SecureRandom RANDOM = new SecureRandom();

    private ShortCodeGenerator() {
        // Utility class - prevent instantiation
    }

    /**
     * Generates a cryptographically secure random short code.
     * With 62^6 ≈ 56.8 billion combinations, collision probability
     * remains negligible for most practical workloads.
     *
     * @return a 6-character Base62 short code
     */
    public static String generate() {
        return generate(DEFAULT_CODE_LENGTH);
    }

    /**
     * Generates a short code of specified length.
     *
     * @param length desired code length
     * @return Base62 short code
     */
    public static String generate(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(BASE62_CHARS.length());
            sb.append(BASE62_CHARS.charAt(index));
        }
        return sb.toString();
    }
}
