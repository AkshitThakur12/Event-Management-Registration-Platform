package com.eventplatform.event;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.Locale;
import java.util.function.Predicate;

public final class EventSlugUtil {

    private static final String SUFFIX_CHARS = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int SUFFIX_LENGTH = 4;
    private static final int MAX_BASE_LENGTH = 60;
    private static final SecureRandom RANDOM = new SecureRandom();

    private EventSlugUtil() {
    }

    public static String toSlugBase(String title) {
        if (title == null || title.isBlank()) {
            return "event";
        }
        String normalized = Normalizer.normalize(title, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");

        if (normalized.isEmpty()) {
            return "event";
        }
        if (normalized.length() > MAX_BASE_LENGTH) {
            normalized = normalized.substring(0, MAX_BASE_LENGTH).replaceAll("-+$", "");
            if (normalized.isEmpty()) {
                return "event";
            }
        }
        return normalized;
    }

    public static String generateUniqueSlug(String title, Predicate<String> existsBySlug) {
        String base = toSlugBase(title);
        for (int attempt = 0; attempt < 20; attempt++) {
            String candidate = base + "-" + randomSuffix();
            if (!existsBySlug.test(candidate)) {
                return candidate;
            }
        }
        return base + "-" + randomSuffix() + randomSuffix();
    }

    private static String randomSuffix() {
        StringBuilder sb = new StringBuilder(SUFFIX_LENGTH);
        for (int i = 0; i < SUFFIX_LENGTH; i++) {
            sb.append(SUFFIX_CHARS.charAt(RANDOM.nextInt(SUFFIX_CHARS.length())));
        }
        return sb.toString();
    }
}
