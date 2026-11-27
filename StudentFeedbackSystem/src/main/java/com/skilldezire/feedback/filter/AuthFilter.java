package com.skilldezire.feedback.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet {@link Filter} that restricts access to administrator pages and endpoints
 * ({@code /admin/*} and {@code /admin.jsp}) to authenticated sessions.
 */
public class AuthFilter implements Filter {

    /**
     * Initializes the authentication filter.
     *
     * @param filterConfig container filter configuration
     */
    @Override
    public void init(FilterConfig filterConfig) {
        // No initialization resources required.
    }

    /**
     * Verifies that an authenticated {@code adminUser} attribute exists in the HTTP session.
     * Unauthenticated requests are redirected to {@code /login.html?error=auth}.
     * Cache-control headers are applied to prevent browsers from caching protected views.
     *
     * @param request  incoming servlet request
     * @param response outgoing servlet response
     * @param chain    remaining filter chain
     * @throws IOException      if forwarding or redirecting fails
     * @throws ServletException if downstream filter or servlet processing fails
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest) || !(response instanceof HttpServletResponse)) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        boolean isAuthenticated = (session != null && session.getAttribute("adminUser") != null);

        if (!isAuthenticated) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.html?error=auth");
            return;
        }

        // Prevent sensitive admin pages from being cached in browser history after logout.
        httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        httpResponse.setHeader("Pragma", "no-cache");
        httpResponse.setDateHeader("Expires", 0);

        chain.doFilter(request, response);
    }

    /**
     * Releases resources held by the filter.
     */
    @Override
    public void destroy() {
        // No cleanup resources required.
    }
}
