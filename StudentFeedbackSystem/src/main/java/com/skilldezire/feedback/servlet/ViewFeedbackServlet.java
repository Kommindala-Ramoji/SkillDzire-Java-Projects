package com.skilldezire.feedback.servlet;

import com.skilldezire.feedback.dao.FeedbackDAO;
import com.skilldezire.feedback.model.Feedback;
import com.skilldezire.feedback.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Loads and filters student feedback records for the administrator dashboard.
 * Mapped to {@code /admin/feedback} and protected by {@code AuthFilter}.
 */
public class ViewFeedbackServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    /**
     * Queries feedback records with optional search/filter parameters and forwards
     * the results and summary statistics to {@code /admin.jsp}.
     *
     * @param request  incoming HTTP request
     * @param response outgoing HTTP response
     * @throws ServletException if forwarding fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String searchQuery = ValidationUtil.trimToEmpty(request.getParameter("q"));
        String selectedCategory = ValidationUtil.trimToEmpty(request.getParameter("category"));
        String selectedRatingParam = ValidationUtil.trimToEmpty(request.getParameter("rating"));

        Integer ratingFilter = parseOptionalRating(selectedRatingParam);

        List<Feedback> feedbackList = Collections.emptyList();
        try {
            feedbackList = feedbackDAO.searchFeedback(searchQuery, selectedCategory, ratingFilter);
        } catch (SQLException ex) {
            log("Failed to load feedback submissions for admin dashboard", ex);
            request.setAttribute("dashboardError", "Could not retrieve feedback records from the database.");
        }

        int totalCount = feedbackList.size();
        int fiveStarCount = 0;
        int ratingSum = 0;
        for (Feedback item : feedbackList) {
            ratingSum += item.getRating();
            if (item.getRating() == 5) {
                fiveStarCount++;
            }
        }
        double averageRating = totalCount > 0 ? (double) ratingSum / totalCount : 0.0;

        request.setAttribute("feedbackList", feedbackList);
        request.setAttribute("totalCount", totalCount);
        request.setAttribute("averageRating", averageRating);
        request.setAttribute("fiveStarCount", fiveStarCount);
        request.setAttribute("searchQuery", searchQuery);
        request.setAttribute("selectedCategory", selectedCategory);
        request.setAttribute("selectedRating", ratingFilter != null ? String.valueOf(ratingFilter) : "");
        request.setAttribute("feedbackLoaded", Boolean.TRUE);

        request.getRequestDispatcher("/admin.jsp").forward(request, response);
    }

    /**
     * Parses an optional rating string into an {@link Integer} between 1 and 5.
     *
     * @param ratingParam raw rating query parameter
     * @return valid rating {@link Integer}, or {@code null} if blank or invalid
     */
    private Integer parseOptionalRating(String ratingParam) {
        if (ValidationUtil.isNullOrBlank(ratingParam)) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(ratingParam);
            return ValidationUtil.isValidRating(parsed) ? parsed : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
