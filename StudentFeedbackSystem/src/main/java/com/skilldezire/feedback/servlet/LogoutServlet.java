package com.skilldezire.feedback.servlet;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Invalidates the active administrator session on {@code /logout} and redirects
 * back to the login page.
 */
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Handles GET logout requests.
     *
     * @param request  incoming HTTP request
     * @param response outgoing HTTP response
     * @throws IOException if redirection fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        performLogout(request, response);
    }

    /**
     * Handles POST logout requests.
     *
     * @param request  incoming HTTP request
     * @param response outgoing HTTP response
     * @throws IOException if redirection fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        performLogout(request, response);
    }

    /**
     * Destroys the current {@link HttpSession} if one exists and redirects to {@code login.html}.
     */
    private void performLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login.html?loggedOut=true");
    }
}
