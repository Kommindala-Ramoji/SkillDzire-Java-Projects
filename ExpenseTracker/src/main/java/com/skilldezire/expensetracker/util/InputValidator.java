package com.skilldezire.expensetracker.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Stateless validation and parsing helpers for user-supplied transaction fields.
 */
public final class InputValidator {

    /**
     * Maximum permitted length for a transaction description.
     */
    public static final int MAX_DESCRIPTION_LENGTH = 150;

    /**
     * Maximum permitted single transaction amount to avoid numeric overflow.
     */
    public static final double MAX_AMOUNT = 1_000_000_000.00;

    private static final DateTimeFormatter STRICT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private InputValidator() {
        // Utility class; prevent instantiation.
    }

    /**
     * Validates and parses a monetary amount string.
     *
     * @param rawAmount user input string
     * @return parsed positive amount rounded to two decimal places
     * @throws IllegalArgumentException if the input is blank, non-numeric, or out of range
     */
    public static double parseValidAmount(String rawAmount) {
        if (rawAmount == null || rawAmount.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a transaction amount.");
        }
        String cleaned = rawAmount.trim().replace(",", "");
        final double parsed;
        try {
            parsed = Double.parseDouble(cleaned);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Amount must be a valid number (e.g., 49.99).");
        }

        if (Double.isNaN(parsed) || Double.isInfinite(parsed) || parsed <= 0.0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (parsed > MAX_AMOUNT) {
            throw new IllegalArgumentException("Amount exceeds the maximum allowed limit.");
        }

        int dotIndex = cleaned.indexOf('.');
        if (dotIndex >= 0 && cleaned.length() - dotIndex - 1 > 2) {
            throw new IllegalArgumentException("Amount can have at most two decimal places.");
        }

        return Math.round(parsed * 100.0) / 100.0;
    }

    /**
     * Validates and normalizes a transaction description.
     *
     * @param rawDescription user input text
     * @return trimmed description
     * @throws IllegalArgumentException if blank or longer than {@link #MAX_DESCRIPTION_LENGTH}
     */
    public static String validateDescription(String rawDescription) {
        if (rawDescription == null || rawDescription.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a brief description.");
        }
        String trimmed = rawDescription.trim();
        if (trimmed.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "Description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        return trimmed;
    }

    /**
     * Validates and parses an ISO date string ({@code YYYY-MM-DD}).
     *
     * @param rawDate date text
     * @return parsed {@link LocalDate}
     * @throws IllegalArgumentException if blank or improperly formatted
     */
    public static LocalDate parseValidDate(String rawDate) {
        if (rawDate == null || rawDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a date in YYYY-MM-DD format.");
        }
        try {
            return LocalDate.parse(rawDate.trim(), STRICT_DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Date must follow YYYY-MM-DD format (e.g., 2026-11-28).");
        }
    }
}
