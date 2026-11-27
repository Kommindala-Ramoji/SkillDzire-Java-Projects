package com.skilldezire.studentmgmt.dao;

import com.skilldezire.studentmgmt.model.Student;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object contract for CRUD and search operations on {@link Student} records.
 */
public interface StudentDAO {

    /**
     * Persists a new student record in the database.
     *
     * @param student student details to insert
     * @return generated primary key ID of the newly inserted student, or {@code -1} if unavailable
     * @throws SQLException if a database access error occurs
     */
    int insertStudent(Student student) throws SQLException;

    /**
     * Retrieves all student records ordered by ID ascending.
     *
     * @return list of all persisted students (empty if none exist)
     * @throws SQLException if a database access error occurs
     */
    List<Student> getAllStudents() throws SQLException;

    /**
     * Retrieves a single student by primary key ID.
     *
     * @param id student ID to look up
     * @return matching {@link Student}, or {@code null} if no record exists with that ID
     * @throws SQLException if a database access error occurs
     */
    Student getStudentById(int id) throws SQLException;

    /**
     * Updates an existing student's attributes identified by {@code student.getId()}.
     *
     * @param student updated student details
     * @return {@code true} if an existing row was updated, {@code false} otherwise
     * @throws SQLException if a database access error occurs
     */
    boolean updateStudent(Student student) throws SQLException;

    /**
     * Deletes a student record by primary key ID.
     *
     * @param id ID of the student to remove
     * @return {@code true} if a row was deleted, {@code false} otherwise
     * @throws SQLException if a database access error occurs
     */
    boolean deleteStudent(int id) throws SQLException;

    /**
     * Searches for students whose name contains the specified keyword (case-insensitive).
     *
     * @param nameKeyword substring to match against student names
     * @return list of matching students ordered by ID ascending
     * @throws SQLException if a database access error occurs
     */
    List<Student> searchByName(String nameKeyword) throws SQLException;
}
