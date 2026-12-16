package dsablog.controller;

import dsablog.dao.PostDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Trang chủ.
 *
 * <p>Lưu ý: dùng "" (gốc ứng dụng) chứ KHÔNG dùng "/" làm urlPattern. Pattern "/" sẽ biến servlet
 * này thành default servlet và chặn luôn các file tĩnh như /css/site.css.
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"", "/home"})
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int LATEST_POSTS = 6;

    private final transient PostDAO postDAO = new PostDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("latestPosts", postDAO.findLatest(LATEST_POSTS));
        } catch (SQLException e) {
            // Container sẽ ghi log đầy đủ và hiển thị trang lỗi 500 (xem web.xml).
            throw new ServletException("Không đọc được danh sách bài viết", e);
        }
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
