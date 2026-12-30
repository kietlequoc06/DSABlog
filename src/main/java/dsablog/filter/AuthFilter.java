package dsablog.filter;

import dsablog.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Check authentication and authorization for the /admin/* area.
 * - Not logged in: redirect to /login with the returnUrl parameter.
 * - Logged in but not an ADMIN when accessing /admin/category, /admin/stat, or /admin/comments: return 403 Forbidden.
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest httpRequest
                && response instanceof HttpServletResponse httpResponse) {

            HttpSession session = httpRequest.getSession(false);
            User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;

            if (loggedUser == null) {
                // Save the current URI so the user can return to the same page after logging in
                String uri = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
                String queryString = httpRequest.getQueryString();
                String target = (queryString != null && !queryString.isBlank()) ? (uri + "?" + queryString) : uri;

                String loginUrl = httpRequest.getContextPath() + "/login?returnUrl="
                        + URLEncoder.encode(target, StandardCharsets.UTF_8);
                httpResponse.sendRedirect(loginUrl);
                return;
            }

            // Check ADMIN permissions for category and statistics features
            String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
            if (path.startsWith("/admin/category") || path.startsWith("/admin/stat")
                    || path.startsWith("/admin/comments")) {
                if (!loggedUser.isAdmin()) {
                    httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập khu vực này");
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }
}
