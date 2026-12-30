package dsablog.filter;

import dsablog.util.CsrfUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filter that protects the entire application against CSRF.
 * - Initialize a token for every session.
 * - Block every POST request without a valid CSRF token with a 403 error.
 */
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest httpRequest
                && response instanceof HttpServletResponse httpResponse) {

            // Ensure the session always has a CSRF token for JSP pages to embed in forms
            CsrfUtil.getToken(httpRequest);

            if ("POST".equalsIgnoreCase(httpRequest.getMethod())) {
                if (!CsrfUtil.isValid(httpRequest)) {
                    httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Yêu cầu bị từ chối do CSRF token không hợp lệ");
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }
}
