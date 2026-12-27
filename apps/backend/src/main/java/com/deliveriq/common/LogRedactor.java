package com.deliveriq.common;

import java.util.regex.Pattern;

/** Redacts PII and secrets before emitting structured logs. */
public final class LogRedactor {
    private static final Pattern PHONE = Pattern.compile("(?:\\+?91[\\s-]?)?[6-9]\\d{9}\\b");
    private static final Pattern EMAIL = Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b");
    private static final Pattern KEY = Pattern.compile("(?i)\\b(?:sk|api|tms|bearer|key)[_\\-\\s][A-Za-z0-9_\\-]{8,}\\b");

    private LogRedactor() {}

    public static String redact(String input) {
        if (input == null) {
            return "";
        }
        String out = KEY.matcher(input).replaceAll("[REDACTED_KEY]");
        out = EMAIL.matcher(out).replaceAll("[REDACTED_EMAIL]");
        out = PHONE.matcher(out).replaceAll("[REDACTED_PHONE]");
        return out;
    }
}
