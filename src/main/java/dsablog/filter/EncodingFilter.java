package dsablog.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;

/**
 * Set UTF-8 for all requests/responses to prevent Vietnamese character encoding issues.
 * This filter is declared in web.xml (not with @WebFilter) to control execution order:
 * when adding another filter (e.g. AuthFilter), place its filter-mapping AFTER EncodingFilter.
 */
public class EncodingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        chain.doFilter(request, response);
    }
}
