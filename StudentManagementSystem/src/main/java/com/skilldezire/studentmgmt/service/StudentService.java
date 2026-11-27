package com.skilldezire.studentmgmt.service;

import com.skilldezire.studentmgmt.dao.StudentDAO;
import com.skilldezire.studentmgmt.dao.StudentDAOImpl;
import com.skilldezire.studentmgmt.model.Student;
import com.skilldezire.studentmgmt.util.InputValidator;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 * Business logic and validation layer coordinating student operations
 * between the UI and {@link StudentDAO}.
 */
public class StudentService {

    private final StudentDAO studentDAO;

    /**
     * Constructs a {@code StudentService} backed by the default {@link StudentDAOImpl}.
     */
    public StudentService() {
        this(new StudentDAOImpl());
    }

    /**
     * Constructs a {@code StudentService} with an explicit {@link StudentDAO} implementation.
     *
     * @param studentDAO data access implementation to delegate persistence calls to
     */
    public StudentService(StudentDAO studentDAO) {
        this.studentDAO = Objects.requireNonNull(studentDAO, "StudentDAO cannot be null.");
    }

    /**
     * Validates and persists a new student record.
     *
     * @param student student to register
     * @return generated student ID
     * @throws IllegalArgumentException if validation fails or the email is already registered
     * @throws SQLException             if a database error occurs
     */
    public int addStudent(Student student) throws SQLException {
        InputValidator.validateStudent(student);
        try {
            return studentDAO.insertStudent(student);
        } catch (SQLException ex) {
            if (isDuplicateConstraintViolation(ex)) {
                throw new IllegalArgumentException(
                        "A student with email '" + student.getEmail() + "' already exists.", ex);
            }
            throw ex;
        }
    }

    /**
     * Retrieves all students ordered by ID.
     *
     * @return list of all student records
     * @throws SQLException if a database error occurs
     */
    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.getAllStudents();
    }

    /**
     * Finds a single student by ID.
     *
     * @param id positive student ID
     * @return matching {@link Student}, or {@code null} if not found
     * @throws IllegalArgumentException if {@code id} is not positive
     * @throws SQLException             if a database error occurs
     */
    public Student getStudentById(int id) throws SQLException {
        InputValidator.validateId(id);
        return studentDAO.getStudentById(id);
    }

    /**
     * Validates and updates an existing student record.
     *
     * @param student student with updated fields and a valid positive ID
     * @return {@code true} if the student existed and was updated
     * @throws IllegalArgumentException if validation fails or the email belongs to another student
     * @throws SQLException             if a database error occurs
     */
    public boolean updateStudent(Student student) throws SQLException {
        if (student == null) {
            throw new IllegalArgumentException("Student record cannot be null.");
        }
        InputValidator.validateId(student.getId());
        InputValidator.validateStudent(student);
        try {
            return studentDAO.updateStudent(student);
        } catch (SQLException ex) {
            if (isDuplicateConstraintViolation(ex)) {
                throw new IllegalArgumentException(
                        "Another student is already registered with email '" + student.getEmail() + "'.", ex);
            }
            throw ex;
        }
    }

    /**
     * Deletes a student record by ID.
     *
     * @param id positive student ID
     * @return {@code true} if a record was removed
     * @throws IllegalArgumentException if {@code id} is not positive
     * @throws SQLException             if a database error occurs
     */
    public boolean deleteStudent(int id) throws SQLException {
        InputValidator.validateId(id);
        return studentDAO.deleteStudent(id);
    }

    /**
     * Searches students whose name contains the given keyword.
     *
     * @param nameKeyword non-empty search keyword
     * @return list of matching students
     * @throws IllegalArgumentException if the keyword is blank
     * @throws SQLException             if a database error occurs
     */
    public List<Student> searchByName(String nameKeyword) throws SQLException {
        if (nameKeyword == null || nameKeyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        }
        return studentDAO.searchByName(nameKeyword.trim());
    }

    private boolean isDuplicateConstraintViolation(SQLException ex) {
        String sqlState = ex.getSQLState();
        return (sqlState != null && sqlState.startsWith("23")) || ex.getErrorCode() == 1062;
    }
}
