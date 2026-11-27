package com.skilldezire.feedback.util;

import java.util.regex.Pattern;

/**
 * Reusable validation and XSS-escaping helper methods for user-supplied input.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * Private constructor to prevent instantiation.
     */
    private ValidationUtil() {
    }

    /**
     * Checks whether a string is {@code null}, empty, or contains only whitespace.
     *
     * @param value input string to test
     * @return {@code true} if the string is null or blank
     */
    public static boolean isNullOrBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Returns a trimmed version of the input, or an empty string if {@code null}.
     *
     * @param value input string
     * @return trimmed string, never {@code null}
     */
    public static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * Validates an email address against a standard email format pattern.
     *
     * @param email email address to validate
     * @return {@code true} if the email is non-blank and matches the expected pattern
     */
    public static boolean isValidEmail(String email) {
        if (isNullOrBlank(email)) {
            return false;
        }
        String trimmed = email.trim();
        return trimmed.length() <= 150 && EMAIL_PATTERN.matcher(trimmed).matches();
    }

    /**
     * Checks that a star rating falls within the inclusive range [1, 5].
     *
     * @param rating rating value to validate
     * @return {@code true} if {@code rating} is between 1 and 5 inclusive
     */
    public static boolean isValidRating(int rating) {
        return rating >= 1 && rating <= 5;
    }

    /**
     * Validates that a non-null string's trimmed length lies within [minLength, maxLength].
     *
     * @param value     input string
     * @param minLength minimum allowed length (inclusive)
     * @param maxLength maximum allowed length (inclusive)
     * @return {@code true} if length requirements are satisfied
     */
    public static boolean isWithinLength(String value, int minLength, int maxLength) {
        if (value == null) {
            return false;
        }
        int length = value.trim().length();
        return length >= minLength && length <= maxLength;
    }

    /**
     * Escapes HTML-significant characters to mitigate Cross-Site Scripting (XSS)
     * when rendering untrusted strings in HTML contexts.
     *
     * @param input raw string to sanitize
     * @return HTML-escaped string, or an empty string if {@code input} is {@code null}
     */
    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder(input.length() + 16);
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            switch (ch) {
                case '&':
                    escaped.append("&amp;");
                    break;
                case '<':
                    escaped.append("&lt;");
                    break;
                case '>':
                    escaped.append("&gt;");
                    break;
                case '"':
                    escaped.append("&quot;");
                    break;
                case '\'':
                    escaped.append("&#x27;");
                    break;
                case '/':
                    escaped.append("&#x2F;");
                    break;
                default:
                    escaped.append(ch);
                    break;
            }
        }
        return escaped.toString();
    }
}
