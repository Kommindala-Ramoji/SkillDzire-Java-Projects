package com.skilldezire.studentmgmt.util;

import com.skilldezire.studentmgmt.model.Student;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Provides validation and normalization helpers for {@link Student} attributes.
 */
public final class InputValidator {

    private static final int MIN_AGE = 5;
    private static final int MAX_AGE = 100;

    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[\\p{L}][\\p{L} .'-]{1,99}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_CHAR_PATTERN =
            Pattern.compile("^\\+?[0-9\\s-]{10,20}$");

    private static final Set<String> LETTER_GRADES = Set.of(
            "O", "S", "A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F"
    );

    private InputValidator() {
        // Utility class; prevent instantiation.
    }

    /**
     * Validates all fields of a {@link Student} object and normalizes trimmed values in place.
     *
     * @param student student entity to validate
     * @throws IllegalArgumentException if {@code student} is {@code null} or any field is invalid
     */
    public static void validateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student record cannot be null.");
        }
        student.setName(validateName(student.getName()));
        student.setAge(validateAge(student.getAge()));
        student.setGrade(validateGrade(student.getGrade()));
        student.setEmail(validateEmail(student.getEmail()));
        student.setPhone(validatePhone(student.getPhone()));
    }

    /**
     * Validates a database primary key ID.
     *
     * @param id ID value to verify
     * @return the validated positive ID
     * @throws IllegalArgumentException if {@code id <= 0}
     */
    public static int validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be a positive integer.");
        }
        return id;
    }

    /**
     * Validates and normalizes a student's name.
     *
     * @param name raw student name
     * @return trimmed valid name
     * @throws IllegalArgumentException if blank, shorter than 2 chars, or containing invalid characters
     */
    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        String trimmed = name.trim().replaceAll("\\s+", " ");
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException("Name must be between 2 and 100 characters.");
        }
        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Name may only contain letters, spaces, dots, hyphens, and apostrophes.");
        }
        return trimmed;
    }

    /**
     * Validates a student's age.
     *
     * @param age age in years
     * @return validated age
     * @throws IllegalArgumentException if outside the range 5 to 100
     */
    public static int validateAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Age must be between " + MIN_AGE + " and " + MAX_AGE + ".");
        }
        return age;
    }

    /**
     * Parses and validates an age string.
     *
     * @param ageInput raw string input
     * @return parsed and validated age
     * @throws IllegalArgumentException if not a valid integer in range
     */
    public static int parseAndValidateAge(String ageInput) {
        if (ageInput == null || ageInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Age cannot be empty.");
        }
        try {
            int parsed = Integer.parseInt(ageInput.trim());
            return validateAge(parsed);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Age must be a valid whole number.");
        }
    }

    /**
     * Validates and normalizes a student's grade.
     * Accepts standard letter grades (e.g., {@code A+}, {@code B}, {@code O})
     * or numeric scores from {@code 0} to {@code 100} (with optional {@code %}).
     *
     * @param grade raw grade string
     * @return normalized grade string
     * @throws IllegalArgumentException if blank or unrecognized
     */
    public static String validateGrade(String grade) {
        if (grade == null || grade.trim().isEmpty()) {
            throw new IllegalArgumentException("Grade cannot be empty.");
        }
        String normalized = grade.trim().toUpperCase(Locale.ROOT);
        if (LETTER_GRADES.contains(normalized)) {
            return normalized;
        }

        String numericCandidate = normalized.endsWith("%")
                ? normalized.substring(0, normalized.length() - 1).trim()
                : normalized;
        try {
            double score = Double.parseDouble(numericCandidate);
            if (score >= 0.0 && score <= 100.0) {
                return normalized;
            }
        } catch (NumberFormatException ignored) {
            // Fall through to validation error.
        }

        throw new IllegalArgumentException(
                "Grade must be a letter grade (O, S, A+, A, A-, B+, B, B-, C+, C, C-, D+, D, F) "
                        + "or a numeric score between 0 and 100.");
    }

    /**
     * Validates and normalizes an email address.
     *
     * @param email raw email address
     * @return trimmed lowercase email address
     * @throws IllegalArgumentException if invalid or exceeding 120 characters
     */
    public static String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > 120 || !EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address (e.g., user@example.com).");
        }
        return normalized;
    }

    /**
     * Validates and normalizes a phone number.
     *
     * @param phone raw phone number
     * @return trimmed phone number
     * @throws IllegalArgumentException if the digit count is not between 10 and 15
     */
    public static String validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        String trimmed = phone.trim().replaceAll("\\s+", " ");
        if (!PHONE_CHAR_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Phone number may contain only digits, spaces, hyphens, and an optional leading '+'.");
        }
        String digitsOnly = trimmed.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 10 || digitsOnly.length() > 15) {
            throw new IllegalArgumentException("Phone number must contain between 10 and 15 digits.");
        }
        return trimmed;
    }
}
