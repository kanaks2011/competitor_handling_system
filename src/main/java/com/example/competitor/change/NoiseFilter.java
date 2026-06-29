package com.example.competitor.change;

import java.util.regex.Pattern;

final class NoiseFilter {

    private static final Pattern DATE_PATTERN = Pattern.compile(
            "\\b(\\d{1,2}[/.-]\\d{1,2}[/.-]\\d{2,4}|\\d{4}-\\d{2}-\\d{2}|\\d{1,2}\\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\s+\\d{4})\\b",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern TIME_PATTERN = Pattern.compile(
            "\\b\\d{1,2}:\\d{2}(:\\d{2})?(\\s?[AP]M)?\\b",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern COOKIE_PATTERN = Pattern.compile(
            "(cookie(s)?|accept all|privacy policy|gdpr|we use cookies|manage preferences|consent)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern AD_PATTERN = Pattern.compile(
            "(advertisement|sponsored|promoted post|ad choices)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern FOOTER_PATTERN = Pattern.compile(
            "(©\\s*\\d{4}|all rights reserved|terms of (use|service)|follow us on)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern TIMESTAMP_PATTERN = Pattern.compile(
            "(last updated|updated on|published on|posted on|read time)",
            Pattern.CASE_INSENSITIVE
    );

    private NoiseFilter() {
    }

    static boolean isNoiseLine(String line) {
        if (line == null) {
            return true;
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return true;
        }
        if (trimmed.length() <= 2) {
            return true;
        }
        String normalized = normalize(trimmed);
        return DATE_PATTERN.matcher(normalized).find()
                || TIME_PATTERN.matcher(normalized).find()
                || COOKIE_PATTERN.matcher(normalized).find()
                || AD_PATTERN.matcher(normalized).find()
                || FOOTER_PATTERN.matcher(normalized).find()
                || TIMESTAMP_PATTERN.matcher(normalized).find()
                || isMostlyDigits(normalized);
    }

    static String normalize(String line) {
        return line.replaceAll("\\s+", " ").trim();
    }

    private static boolean isMostlyDigits(String line) {
        long digits = line.chars().filter(Character::isDigit).count();
        return digits > 0 && digits >= line.length() * 0.8;
    }
}
