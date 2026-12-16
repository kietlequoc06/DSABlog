package dsablog.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;

/**
 * Đặt UTF-8 cho mọi request/response để tiếng Việt không bị lỗi font.
 * Filter này được khai báo trong web.xml (không dùng @WebFilter) để kiểm soát thứ tự chạy:
 * khi thêm filter khác (ví dụ AuthFilter), hãy đặt filter-mapping của nó SAU EncodingFilter.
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
