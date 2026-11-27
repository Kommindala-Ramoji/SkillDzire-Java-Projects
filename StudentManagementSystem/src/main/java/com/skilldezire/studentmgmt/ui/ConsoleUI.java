package com.skilldezire.studentmgmt.ui;

import com.skilldezire.studentmgmt.db.DBConnection;
import com.skilldezire.studentmgmt.model.Student;
import com.skilldezire.studentmgmt.service.StudentService;
import com.skilldezire.studentmgmt.util.InputValidator;
import com.skilldezire.studentmgmt.util.TableFormatter;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Interactive ANSI-colored console user interface for the Student Management System.
 */
public class ConsoleUI {

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String CYAN = "\u001B[36m";
    private static final String BRIGHT_CYAN = "\u001B[96m";
    private static final String GREEN = "\u001B[32m";
    private static final String BRIGHT_GREEN = "\u001B[92m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String BLUE = "\u001B[34m";
    private static final String MAGENTA = "\u001B[35m";
    private static final String WHITE = "\u001B[37m";

    private final StudentService studentService;
    private final Scanner scanner;

    /**
     * Creates a new {@code ConsoleUI} wired to the given service and input scanner.
     *
     * @param studentService business service for student operations
     * @param scanner        scanner reading user input
     */
    public ConsoleUI(StudentService studentService, Scanner scanner) {
        this.studentService = Objects.requireNonNull(studentService, "StudentService cannot be null.");
        this.scanner = Objects.requireNonNull(scanner, "Scanner cannot be null.");
    }

    /**
     * Starts the main interactive menu loop until the user chooses to exit.
     */
    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine(BRIGHT_CYAN + "Enter your choice [0-7]: " + RESET);
            System.out.println();

            switch (choice) {
                case "1":
                    handleAddStudent();
                    break;
                case "2":
                    handleViewAllStudents();
                    break;
                case "3":
                    handleSearchById();
                    break;
                case "4":
                    handleSearchByName();
                    break;
                case "5":
                    handleUpdateStudent();
                    break;
                case "6":
                    handleDeleteStudent();
                    break;
                case "7":
                    handleTestConnection();
                    break;
                case "0":
                    running = false;
                    printSuccess("Thank you for using Student Management System. Goodbye!");
                    break;
                default:
                    printWarning("Invalid choice '" + choice + "'. Please select an option from 0 to 7.");
                    break;
            }
            System.out.println();
        }
    }

    private void printBanner() {
        System.out.println(BRIGHT_CYAN + BOLD
                + "+====================================================================+\n"
                + "|   ____  _             _            _     __  __                 _  |\n"
                + "|  / ___|| |_ _   _  __| | ___ _ __ | |_  |  \\/  | __ _ _ __ ___ | | |\n"
                + "|  \\___ \\| __| | | |/ _` |/ _ \\ '_ \\| __| | |\\/| |/ _` | '_ ` _ \\| | |\n"
                + "|   ___) | |_| |_| | (_| |  __/ | | | |_  | |  | | (_| | | | | | |_| |\n"
                + "|  |____/ \\__|\\__,_|\\__,_|\\___|_| |_|\\__| |_|  |_|\\__, |_| |_| |_(_) |\n"
                + "|                                                 |___/              |\n"
                + "|             STUDENT MANAGEMENT SYSTEM  |  JAVA + JDBC              |\n"
                + "+====================================================================+"
                + RESET);
        System.out.println();
    }

    private void printMenu() {
        System.out.println(CYAN + "+-------------------------------------------+" + RESET);
        System.out.println(CYAN + "| " + BOLD + WHITE + "              MAIN MENU                  " + RESET + CYAN + " |" + RESET);
        System.out.println(CYAN + "+-------------------------------------------+" + RESET);
        System.out.println(CYAN + "| " + BRIGHT_GREEN + " 1." + RESET + " Add New Student                       " + CYAN + "|" + RESET);
        System.out.println(CYAN + "| " + BRIGHT_GREEN + " 2." + RESET + " View All Students                     " + CYAN + "|" + RESET);
        System.out.println(CYAN + "| " + BRIGHT_GREEN + " 3." + RESET + " Find Student by ID                    " + CYAN + "|" + RESET);
        System.out.println(CYAN + "| " + BRIGHT_GREEN + " 4." + RESET + " Search Students by Name               " + CYAN + "|" + RESET);
        System.out.println(CYAN + "| " + BRIGHT_GREEN + " 5." + RESET + " Update Student Details                " + CYAN + "|" + RESET);
        System.out.println(CYAN + "| " + BRIGHT_GREEN + " 6." + RESET + " Delete Student                        " + CYAN + "|" + RESET);
        System.out.println(CYAN + "| " + BLUE + " 7." + RESET + " Test Database Connection              " + CYAN + "|" + RESET);
        System.out.println(CYAN + "| " + RED + " 0." + RESET + " Exit                                  " + CYAN + "|" + RESET);
        System.out.println(CYAN + "+-------------------------------------------+" + RESET);
    }

    private void handleAddStudent() {
        printSectionHeader("Add New Student");
        try {
            String name = promptValidated("Full Name        : ", InputValidator::validateName);
            int age = promptValidatedInt("Age (5-100)      : ", InputValidator::parseAndValidateAge);
            String grade = promptValidated("Grade (e.g. A+)  : ", InputValidator::validateGrade);
            String email = promptValidated("Email            : ", InputValidator::validateEmail);
            String phone = promptValidated("Phone            : ", InputValidator::validatePhone);

            Student student = new Student(name, age, grade, email, phone);
            int generatedId = studentService.addStudent(student);
            printSuccess("Student added successfully with ID: " + generatedId);
            System.out.println(TableFormatter.formatStudent(student, true));
        } catch (IllegalArgumentException ex) {
            printError(ex.getMessage());
        } catch (SQLException ex) {
            printDatabaseError("adding student", ex);
        }
    }

    private void handleViewAllStudents() {
        printSectionHeader("All Registered Students");
        try {
            List<Student> students = studentService.getAllStudents();
            System.out.println(TableFormatter.formatStudents(students, true));
            printInfo("Total records: " + students.size());
        } catch (SQLException ex) {
            printDatabaseError("fetching student records", ex);
        }
    }

    private void handleSearchById() {
        printSectionHeader("Find Student by ID");
        Integer id = promptId("Enter Student ID: ");
        if (id == null) {
            return;
        }
        try {
            Student student = studentService.getStudentById(id);
            if (student == null) {
                printWarning("No student found with ID " + id + ".");
            } else {
                System.out.println(TableFormatter.formatStudent(student, true));
            }
        } catch (IllegalArgumentException ex) {
            printError(ex.getMessage());
        } catch (SQLException ex) {
            printDatabaseError("searching student by ID", ex);
        }
    }

    private void handleSearchByName() {
        printSectionHeader("Search Students by Name");
        String keyword = readLine("Enter name keyword: ");
        try {
            List<Student> matches = studentService.searchByName(keyword);
            System.out.println(TableFormatter.formatStudents(matches, true));
            printInfo("Matching records: " + matches.size());
        } catch (IllegalArgumentException ex) {
            printError(ex.getMessage());
        } catch (SQLException ex) {
            printDatabaseError("searching students by name", ex);
        }
    }

    private void handleUpdateStudent() {
        printSectionHeader("Update Student Details");
        Integer id = promptId("Enter Student ID to update: ");
        if (id == null) {
            return;
        }
        try {
            Student existing = studentService.getStudentById(id);
            if (existing == null) {
                printWarning("No student found with ID " + id + ".");
                return;
            }

            printInfo("Current record:");
            System.out.println(TableFormatter.formatStudent(existing, true));
            System.out.println(YELLOW + "Press Enter to keep the existing value shown in brackets." + RESET);

            String name = promptOptionalUpdate("Name [" + existing.getName() + "]: ",
                    existing.getName(), InputValidator::validateName);
            int age = promptOptionalAgeUpdate("Age [" + existing.getAge() + "]: ",
                    existing.getAge());
            String grade = promptOptionalUpdate("Grade [" + existing.getGrade() + "]: ",
                    existing.getGrade(), InputValidator::validateGrade);
            String email = promptOptionalUpdate("Email [" + existing.getEmail() + "]: ",
                    existing.getEmail(), InputValidator::validateEmail);
            String phone = promptOptionalUpdate("Phone [" + existing.getPhone() + "]: ",
                    existing.getPhone(), InputValidator::validatePhone);

            Student updated = new Student(id, name, age, grade, email, phone);
            if (studentService.updateStudent(updated)) {
                printSuccess("Student ID " + id + " updated successfully.");
                System.out.println(TableFormatter.formatStudent(updated, true));
            } else {
                printWarning("No changes were applied for student ID " + id + ".");
            }
        } catch (IllegalArgumentException ex) {
            printError(ex.getMessage());
        } catch (SQLException ex) {
            printDatabaseError("updating student", ex);
        }
    }

    private void handleDeleteStudent() {
        printSectionHeader("Delete Student");
        Integer id = promptId("Enter Student ID to delete: ");
        if (id == null) {
            return;
        }
        try {
            Student existing = studentService.getStudentById(id);
            if (existing == null) {
                printWarning("No student found with ID " + id + ".");
                return;
            }
            System.out.println(TableFormatter.formatStudent(existing, true));
            String confirm = readLine(RED + "Are you sure you want to delete this record? (y/N): " + RESET);
            if (!"y".equalsIgnoreCase(confirm) && !"yes".equalsIgnoreCase(confirm)) {
                printInfo("Deletion cancelled.");
                return;
            }
            if (studentService.deleteStudent(id)) {
                printSuccess("Student ID " + id + " deleted successfully.");
            } else {
                printWarning("Student ID " + id + " could not be deleted.");
            }
        } catch (IllegalArgumentException ex) {
            printError(ex.getMessage());
        } catch (SQLException ex) {
            printDatabaseError("deleting student", ex);
        }
    }

    private void handleTestConnection() {
        printSectionHeader("Database Connection Check");
        printInfo("Target URL: " + DBConnection.getConfiguredUrl());
        if (DBConnection.testConnection()) {
            printSuccess("Successfully connected to MySQL database.");
        } else {
            printError("Unable to connect to MySQL. Verify MySQL is running, schema.sql is applied, "
                    + "and db.properties credentials are correct.");
        }
    }

    private Integer promptId(String prompt) {
        String raw = readLine(prompt);
        try {
            int id = Integer.parseInt(raw);
            return InputValidator.validateId(id);
        } catch (NumberFormatException ex) {
            printError("Student ID must be a valid integer.");
            return null;
        } catch (IllegalArgumentException ex) {
            printError(ex.getMessage());
            return null;
        }
    }

    private String promptValidated(String prompt, StringValidator validator) {
        while (true) {
            String input = readLine(prompt);
            try {
                return validator.validate(input);
            } catch (IllegalArgumentException ex) {
                printError(ex.getMessage());
            }
        }
    }

    private int promptValidatedInt(String prompt, IntValidator validator) {
        while (true) {
            String input = readLine(prompt);
            try {
                return validator.validate(input);
            } catch (IllegalArgumentException ex) {
                printError(ex.getMessage());
            }
        }
    }

    private String promptOptionalUpdate(String prompt, String currentValue, StringValidator validator) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                return validator.validate(input);
            } catch (IllegalArgumentException ex) {
                printError(ex.getMessage());
            }
        }
    }

    private int promptOptionalAgeUpdate(String prompt, int currentAge) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                return currentAge;
            }
            try {
                return InputValidator.parseAndValidateAge(input);
            } catch (IllegalArgumentException ex) {
                printError(ex.getMessage());
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    private void printSectionHeader(String title) {
        System.out.println(MAGENTA + BOLD + "=== " + title + " ===" + RESET);
    }

    private void printSuccess(String message) {
        System.out.println(GREEN + "[OK] " + message + RESET);
    }

    private void printError(String message) {
        System.out.println(RED + "[ERROR] " + message + RESET);
    }

    private void printWarning(String message) {
        System.out.println(YELLOW + "[WARN] " + message + RESET);
    }

    private void printInfo(String message) {
        System.out.println(BLUE + "[INFO] " + message + RESET);
    }

    private void printDatabaseError(String action, SQLException ex) {
        printError("Database error while " + action + ": " + ex.getMessage());
    }

    @FunctionalInterface
    private interface StringValidator {
        String validate(String input);
    }

    @FunctionalInterface
    private interface IntValidator {
        int validate(String input);
    }
}
