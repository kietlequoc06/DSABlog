package dsablog.controller;

import dsablog.dao.CategoryDAO;
import dsablog.dao.CommentDAO;
import dsablog.dao.PostDAO;
import dsablog.dao.UserDAO;
import dsablog.model.Category;
import dsablog.model.Post;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Thống kê hệ thống (/admin/stat) - Dành riêng cho ADMIN.
 * - Tổng số bài viết, bình luận, người dùng.
 * - Phân bổ bài viết theo danh mục.
 * - Top 5 bài viết nhiều lượt xem nhất.
 */
@WebServlet(name = "AdminStatServlet", urlPatterns = {"/admin/stat"})
public class AdminStatServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient PostDAO postDAO = new PostDAO();
    private final transient CategoryDAO categoryDAO = new CategoryDAO();
    private final transient CommentDAO commentDAO = new CommentDAO();
    private final transient UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int totalPosts = postDAO.countAll();
            int totalComments = commentDAO.countAll();
            int totalUsers = userDAO.countAll();

            List<Category> categories = categoryDAO.findAllWithPostCount();
            List<Post> topPosts = postDAO.findTopViewed(5);

            request.setAttribute("totalPosts", totalPosts);
            request.setAttribute("totalComments", totalComments);
            request.setAttribute("totalUsers", totalUsers);
            request.setAttribute("categories", categories);
            request.setAttribute("topPosts", topPosts);

            request.getRequestDispatcher("/WEB-INF/views/admin/stat.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Lỗi khi tải dữ liệu thống kê", e);
        }
    }
}
