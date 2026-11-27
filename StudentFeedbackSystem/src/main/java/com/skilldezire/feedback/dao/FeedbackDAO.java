package com.skilldezire.feedback.dao;

import com.skilldezire.feedback.db.DBConnection;
import com.skilldezire.feedback.model.Feedback;
import com.skilldezire.feedback.util.ValidationUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for persisting and querying {@link Feedback} records.
 * <p>
 * All SQL statements use {@link PreparedStatement} with bound parameters to
 * protect against SQL injection.
 * </p>
 */
public class FeedbackDAO {

    private static final String INSERT_FEEDBACK_SQL =
            "INSERT INTO feedback (student_name, email, course, category, rating, comments) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String BASE_SELECT_SQL =
            "SELECT id, student_name, email, course, category, rating, comments, submitted_at " +
            "FROM feedback WHERE 1=1";

    /**
     * Persists a new student feedback submission into the database and populates
     * the generated primary key on the provided {@link Feedback} object.
     *
     * @param feedback feedback entity to insert
     * @return {@code true} if the record was inserted successfully
     * @throws SQLException if a database access error occurs
     */
    public boolean insertFeedback(Feedback feedback) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_FEEDBACK_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, feedback.getStudentName());
            statement.setString(2, feedback.getEmail());
            statement.setString(3, feedback.getCourse());
            statement.setString(4, feedback.getCategory());
            statement.setInt(5, feedback.getRating());
            statement.setString(6, feedback.getComments());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        feedback.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    /**
     * Retrieves all feedback submissions ordered from newest to oldest.
     *
     * @return list of all {@link Feedback} records
     * @throws SQLException if a database access error occurs
     */
    public List<Feedback> getAllFeedback() throws SQLException {
        return searchFeedback(null, null, null);
    }

    /**
     * Searches feedback entries using optional keyword, category, and star rating filters.
     *
     * @param keyword  optional search text matched against student name, email, course, or comments
     * @param category optional exact category filter
     * @param rating   optional exact rating filter (1 to 5)
     * @return matching {@link Feedback} records ordered by submission time descending
     * @throws SQLException if a database access error occurs
     */
    public List<Feedback> searchFeedback(String keyword, String category, Integer rating) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT_SQL);
        List<Object> parameters = new ArrayList<>();

        if (!ValidationUtil.isNullOrBlank(keyword)) {
            String escapedLike = escapeLikePattern(keyword.trim());
            String pattern = "%" + escapedLike + "%";
            sql.append(" AND (student_name LIKE ? ESCAPE '!' "
                    + "OR email LIKE ? ESCAPE '!' "
                    + "OR course LIKE ? ESCAPE '!' "
                    + "OR comments LIKE ? ESCAPE '!')");
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }

        if (!ValidationUtil.isNullOrBlank(category)) {
            sql.append(" AND category = ?");
            parameters.add(category.trim());
        }

        if (rating != null && ValidationUtil.isValidRating(rating)) {
            sql.append(" AND rating = ?");
            parameters.add(rating);
        }

        sql.append(" ORDER BY submitted_at DESC, id DESC");

        List<Feedback> results = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                Object param = parameters.get(i);
                if (param instanceof Integer) {
                    statement.setInt(i + 1, (Integer) param);
                } else {
                    statement.setString(i + 1, String.valueOf(param));
                }
            }

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    /**
     * Escapes SQL LIKE wildcards so literal user characters do not behave as wildcards.
     *
     * @param raw raw search string
     * @return escaped string safe for use with {@code ESCAPE '!'}
     */
    private String escapeLikePattern(String raw) {
        return raw.replace("!", "!!")
                  .replace("%", "!%")
                  .replace("_", "!_");
    }

    /**
     * Maps the current row of a {@link ResultSet} to a {@link Feedback} model.
     *
     * @param rs active result set positioned on a row
     * @return populated {@link Feedback} object
     * @throws SQLException if reading any column fails
     */
    private Feedback mapRow(ResultSet rs) throws SQLException {
        return new Feedback(
                rs.getInt("id"),
                rs.getString("student_name"),
                rs.getString("email"),
                rs.getString("course"),
                rs.getString("category"),
                rs.getInt("rating"),
                rs.getString("comments"),
                rs.getTimestamp("submitted_at")
        );
    }
}
