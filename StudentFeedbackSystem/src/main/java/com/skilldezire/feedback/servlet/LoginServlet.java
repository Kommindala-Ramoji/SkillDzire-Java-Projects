package com.skilldezire.feedback.servlet;

import com.skilldezire.feedback.util.ValidationUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Handles administrator authentication for {@code /login}.
 * <p>
 * Admin credentials are read from environment variables
 * ({@code FEEDBACK_ADMIN_USER}, {@code FEEDBACK_ADMIN_PASSWORD}) with default
 * local credentials {@code admin} / {@code admin123}.
 * </p>
 */
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String ENV_ADMIN_USER = "FEEDBACK_ADMIN_USER";
    private static final String ENV_ADMIN_PASSWORD = "FEEDBACK_ADMIN_PASSWORD";

    private static final String DEFAULT_ADMIN_USER = "admin";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    /**
     * Redirects authenticated admins to the dashboard, or unauthenticated visitors
     * to the login form.
     *
     * @param request  incoming HTTP request
     * @param response outgoing HTTP response
     * @throws IOException if redirection fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("adminUser") != null) {
            response.sendRedirect(request.getContextPath() + "/admin/feedback");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/login.html");
    }

    /**
     * Verifies administrator credentials, rotates the session to prevent session fixation,
     * and redirects to the protected admin dashboard on success.
     *
     * @param request  incoming HTTP request containing {@code username} and {@code password}
     * @param response outgoing HTTP response
     * @throws IOException if redirection fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String username = ValidationUtil.trimToEmpty(request.getParameter("username"));
        String password = request.getParameter("password");
        if (password == null) {
            password = "";
        }

        String expectedUser = resolveCredential(ENV_ADMIN_USER, DEFAULT_ADMIN_USER);
        String expectedPassword = resolveCredential(ENV_ADMIN_PASSWORD, DEFAULT_ADMIN_PASSWORD);

        boolean userMatches = constantTimeEquals(username, expectedUser);
        boolean passwordMatches = constantTimeEquals(password, expectedPassword);

        if (userMatches && passwordMatches) {
            HttpSession existingSession = request.getSession(false);
            if (existingSession != null) {
                existingSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("adminUser", expectedUser);
            newSession.setMaxInactiveInterval(30 * 60);

            response.sendRedirect(request.getContextPath() + "/admin/feedback");
        } else {
            response.sendRedirect(request.getContextPath() + "/login.html?error=invalid");
        }
    }

    /**
     * Compares two strings in constant time to minimize timing side channels.
     */
    private boolean constantTimeEquals(String a, String b) {
        byte[] aBytes = a.getBytes(StandardCharsets.UTF_8);
        byte[] bBytes = b.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(aBytes, bBytes);
    }

    /**
     * Resolves an environment variable value or returns the provided fallback.
     */
    private String resolveCredential(String envKey, String defaultValue) {
        String value = System.getenv(envKey);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : defaultValue;
    }
}
