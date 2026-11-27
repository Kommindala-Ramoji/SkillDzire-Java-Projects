package com.skilldezire.studentmgmt.util;

import com.skilldezire.studentmgmt.model.Student;
import java.util.Collections;
import java.util.List;

/**
 * Formats {@link Student} records as clean, aligned ASCII box-drawing tables.
 */
public final class TableFormatter {

    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_CYAN = "\u001B[36m";
    private static final String ANSI_BOLD_WHITE = "\u001B[1;37m";
    private static final String ANSI_YELLOW = "\u001B[33m";

    private static final int MAX_NAME_WIDTH = 24;
    private static final int MAX_EMAIL_WIDTH = 28;
    private static final int MAX_PHONE_WIDTH = 18;

    private TableFormatter() {
        // Utility class; prevent instantiation.
    }

    /**
     * Formats a single {@link Student} record as an ASCII table.
     *
     * @param student  student to display
     * @param useColor whether to include ANSI color codes
     * @return formatted ASCII table string
     */
    public static String formatStudent(Student student, boolean useColor) {
        if (student == null) {
            return formatStudents(Collections.emptyList(), useColor);
        }
        return formatStudents(Collections.singletonList(student), useColor);
    }

    /**
     * Formats a list of {@link Student} objects into a plain ASCII table without ANSI colors.
     *
     * @param students list of students
     * @return formatted ASCII table string
     */
    public static String formatStudents(List<Student> students) {
        return formatStudents(students, false);
    }

    /**
     * Formats a list of {@link Student} objects into an aligned ASCII box-drawing table.
     *
     * @param students list of students
     * @param useColor whether to apply ANSI colors to borders and headers
     * @return formatted ASCII table string
     */
    public static String formatStudents(List<Student> students, boolean useColor) {
        if (students == null || students.isEmpty()) {
            String message = "No student records found.";
            String border = "+" + repeat('-', message.length() + 4) + "+";
            String body = "|  " + (useColor ? ANSI_YELLOW + message + ANSI_RESET : message) + "  |";
            return border + System.lineSeparator() + body + System.lineSeparator() + border;
        }

        int idWidth = "ID".length();
        int nameWidth = "Name".length();
        int ageWidth = "Age".length();
        int gradeWidth = "Grade".length();
        int emailWidth = "Email".length();
        int phoneWidth = "Phone".length();

        for (Student s : students) {
            idWidth = Math.max(idWidth, String.valueOf(s.getId()).length());
            nameWidth = Math.min(MAX_NAME_WIDTH, Math.max(nameWidth, safeLength(s.getName())));
            ageWidth = Math.max(ageWidth, String.valueOf(s.getAge()).length());
            gradeWidth = Math.max(gradeWidth, safeLength(s.getGrade()));
            emailWidth = Math.min(MAX_EMAIL_WIDTH, Math.max(emailWidth, safeLength(s.getEmail())));
            phoneWidth = Math.min(MAX_PHONE_WIDTH, Math.max(phoneWidth, safeLength(s.getPhone())));
        }

        int[] widths = {idWidth, nameWidth, ageWidth, gradeWidth, emailWidth, phoneWidth};
        String border = buildBorder(widths);

        StringBuilder sb = new StringBuilder();
        sb.append(colorizeBorder(border, useColor)).append(System.lineSeparator());
        sb.append(buildRow(
                new String[]{"ID", "Name", "Age", "Grade", "Email", "Phone"},
                widths,
                useColor,
                true
        )).append(System.lineSeparator());
        sb.append(colorizeBorder(border, useColor)).append(System.lineSeparator());

        for (Student s : students) {
            String[] values = {
                    String.valueOf(s.getId()),
                    truncate(s.getName(), nameWidth),
                    String.valueOf(s.getAge()),
                    truncate(s.getGrade(), gradeWidth),
                    truncate(s.getEmail(), emailWidth),
                    truncate(s.getPhone(), phoneWidth)
            };
            sb.append(buildRow(values, widths, useColor, false)).append(System.lineSeparator());
        }

        sb.append(colorizeBorder(border, useColor));
        return sb.toString();
    }

    private static String buildBorder(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int width : widths) {
            sb.append(repeat('-', width + 2)).append('+');
        }
        return sb.toString();
    }

    private static String buildRow(String[] values, int[] widths, boolean useColor, boolean isHeader) {
        String pipe = useColor ? ANSI_CYAN + "|" + ANSI_RESET : "|";
        StringBuilder sb = new StringBuilder(pipe);
        for (int i = 0; i < widths.length; i++) {
            String cell = padRight(values[i], widths[i]);
            if (isHeader && useColor) {
                cell = ANSI_BOLD_WHITE + cell + ANSI_RESET;
            }
            sb.append(' ').append(cell).append(' ').append(pipe);
        }
        return sb.toString();
    }

    private static String colorizeBorder(String border, boolean useColor) {
        return useColor ? ANSI_CYAN + border + ANSI_RESET : border;
    }

    private static int safeLength(String value) {
        return value == null ? 0 : value.length();
    }

    private static String truncate(String value, int maxWidth) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxWidth) {
            return value;
        }
        if (maxWidth <= 3) {
            return value.substring(0, maxWidth);
        }
        return value.substring(0, maxWidth - 3) + "...";
    }

    private static String padRight(String text, int width) {
        String safe = text == null ? "" : text;
        if (safe.length() >= width) {
            return safe;
        }
        return safe + repeat(' ', width - safe.length());
    }

    private static String repeat(char ch, int count) {
        if (count <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }
}
