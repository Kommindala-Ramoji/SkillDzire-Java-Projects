package com.skilldezire.feedback.servlet;

import com.skilldezire.feedback.dao.FeedbackDAO;
import com.skilldezire.feedback.model.Feedback;
import com.skilldezire.feedback.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Handles student feedback form submissions via {@code POST /submit-feedback}.
 * Validates incoming parameters, persists valid entries via {@link FeedbackDAO},
 * and redirects to {@code success.jsp} using the Post/Redirect/Get pattern.
 */
public class FeedbackServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Set<String> ALLOWED_CATEGORIES = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList(
                    "Course Content",
                    "Instructor",
                    "Lab & Resources",
                    "Platform & Support",
                    "Overall Experience"
            )
    ));

    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    /**
     * Redirects GET requests back to the feedback form.
     *
     * @param request  incoming HTTP request
     * @param response outgoing HTTP response
     * @throws IOException if redirecting fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/index.html");
    }

    /**
     * Validates and persists a submitted student feedback form.
     *
     * @param request  incoming HTTP request containing feedback form fields
     * @param response outgoing HTTP response
     * @throws ServletException if a servlet processing error occurs
     * @throws IOException      if redirecting or writing fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String studentName = ValidationUtil.trimToEmpty(request.getParameter("studentName"));
        String email = ValidationUtil.trimToEmpty(request.getParameter("email"));
        String course = ValidationUtil.trimToEmpty(request.getParameter("course"));
        String category = ValidationUtil.trimToEmpty(request.getParameter("category"));
        String ratingParam = ValidationUtil.trimToEmpty(request.getParameter("rating"));
        String comments = ValidationUtil.trimToEmpty(request.getParameter("comments"));

        String validationError = validateInputs(studentName, email, course, category, ratingParam, comments);
        if (validationError != null) {
            redirectWithError(request, response, validationError);
            return;
        }

        int rating = Integer.parseInt(ratingParam);
        Feedback feedback = new Feedback(studentName, email, course, category, rating, comments);

        try {
            boolean saved = feedbackDAO.insertFeedback(feedback);
            if (!saved) {
                redirectWithError(request, response, "Unable to save feedback at this time. Please try again.");
                return;
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("submittedFeedback", feedback);
            response.sendRedirect(request.getContextPath() + "/success.jsp");
        } catch (SQLException ex) {
            log("Database error while saving student feedback", ex);
            redirectWithError(request, response, "A server database error occurred. Please try again later.");
        }
    }

    /**
     * Validates all feedback submission fields against length, format, and domain rules.
     *
     * @return an error message if invalid, or {@code null} when all fields pass
     */
    private String validateInputs(String studentName, String email, String course,
                                  String category, String ratingParam, String comments) {
        if (!ValidationUtil.isWithinLength(studentName, 2, 100)) {
            return "Student name must be between 2 and 100 characters.";
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return "Please provide a valid email address.";
        }
        if (!ValidationUtil.isWithinLength(course, 2, 120)) {
            return "Course name must be between 2 and 120 characters.";
        }
        if (!ALLOWED_CATEGORIES.contains(category)) {
            return "Please select a valid feedback category.";
        }
        int rating;
        try {
            rating = Integer.parseInt(ratingParam);
        } catch (NumberFormatException ex) {
            return "Please choose a star rating between 1 and 5.";
        }
        if (!ValidationUtil.isValidRating(rating)) {
            return "Rating must be between 1 and 5.";
        }
        if (!ValidationUtil.isWithinLength(comments, 10, 1000)) {
            return "Comments must be between 10 and 1000 characters.";
        }
        return null;
    }

    /**
     * Redirects the user back to {@code index.html} with a URL-encoded error message.
     */
    private void redirectWithError(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name());
        response.sendRedirect(request.getContextPath() + "/index.html?error=" + encoded);
    }
}
