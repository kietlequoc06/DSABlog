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
 * Kiểm tra xác thực và phân quyền cho khu vực /admin/*.
 * - Chưa đăng nhập: chuyển hướng sang /login kèm tham số returnUrl.
 * - Đã đăng nhập nhưng không phải ADMIN truy cập /admin/category, /admin/stat hoặc /admin/comments: trả mã 403 Forbidden.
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
                // Lưu lại URI đang truy cập để đăng nhập xong quay lại đúng trang
                String uri = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
                String queryString = httpRequest.getQueryString();
                String target = (queryString != null && !queryString.isBlank()) ? (uri + "?" + queryString) : uri;

                String loginUrl = httpRequest.getContextPath() + "/login?returnUrl="
                        + URLEncoder.encode(target, StandardCharsets.UTF_8);
                httpResponse.sendRedirect(loginUrl);
                return;
            }

            // Kiểm tra quyền ADMIN cho các chức năng danh mục và thống kê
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
