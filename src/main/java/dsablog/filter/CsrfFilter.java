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
 * Filter bảo vệ chống CSRF cho toàn bộ ứng dụng.
 * - Khởi tạo token cho mọi phiên làm việc.
 * - Chặn mọi yêu cầu POST không có CSRF token hợp lệ bằng mã lỗi 403.
 */
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest httpRequest
                && response instanceof HttpServletResponse httpResponse) {

            // Đảm bảo session luôn có sẵn CSRF token để các trang JSP render form nhúng vào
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
