package com.skilldzire.studentmgmt;

import com.skilldzire.studentmgmt.dao.StudentDAO;
import com.skilldzire.studentmgmt.dao.StudentDAOImpl;
import com.skilldzire.studentmgmt.service.StudentService;
import com.skilldzire.studentmgmt.ui.ConsoleUI;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Application entry point for the Student Management System.
 */
public final class StudentManagementSystem {

    private StudentManagementSystem() {
        // Entry-point class; prevent instantiation.
    }

    /**
     * Bootstraps dependencies and starts the interactive console interface.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        StudentDAO studentDAO = new StudentDAOImpl();
        StudentService studentService = new StudentService(studentDAO);

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8.name())) {
            ConsoleUI ui = new ConsoleUI(studentService, scanner);
            ui.start();
        }
    }
}
