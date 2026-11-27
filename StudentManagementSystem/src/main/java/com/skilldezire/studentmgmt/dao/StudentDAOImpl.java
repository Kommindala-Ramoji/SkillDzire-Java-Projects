package com.skilldezire.studentmgmt.dao;

import com.skilldezire.studentmgmt.db.DBConnection;
import com.skilldezire.studentmgmt.model.Student;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link StudentDAO} using {@link PreparedStatement}
 * and {@code try-with-resources} for leak-free resource management.
 */
public class StudentDAOImpl implements StudentDAO {

    private static final String SQL_INSERT =
            "INSERT INTO students (name, age, grade, email, phone) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_SELECT_ALL =
            "SELECT id, name, age, grade, email, phone FROM students ORDER BY id ASC";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id, name, age, grade, email, phone FROM students WHERE id = ?";
    private static final String SQL_UPDATE =
            "UPDATE students SET name = ?, age = ?, grade = ?, email = ?, phone = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM students WHERE id = ?";
    private static final String SQL_SEARCH_BY_NAME =
            "SELECT id, name, age, grade, email, phone FROM students "
                    + "WHERE LOWER(name) LIKE LOWER(?) ESCAPE '!' ORDER BY id ASC";

    @Override
    public int insertStudent(Student student) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, student.getName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGrade());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getPhone());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                return -1;
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    student.setId(generatedId);
                    return generatedId;
                }
            }
            return -1;
        }
    }

    @Override
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(mapRowToStudent(rs));
            }
        }
        return students;
    }

    @Override
    public Student getStudentById(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToStudent(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean updateStudent(Student student) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, student.getName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGrade());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getPhone());
            ps.setInt(6, student.getId());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteStudent(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Student> searchByName(String nameKeyword) throws SQLException {
        List<Student> matches = new ArrayList<>();
        String sanitized = escapeLikeWildcards(nameKeyword == null ? "" : nameKeyword.trim());

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SEARCH_BY_NAME)) {

            ps.setString(1, "%" + sanitized + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    matches.add(mapRowToStudent(rs));
                }
            }
        }
        return matches;
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("grade"),
                rs.getString("email"),
                rs.getString("phone")
        );
    }

    private String escapeLikeWildcards(String input) {
        return input
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}
