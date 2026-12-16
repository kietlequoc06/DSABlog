package dsablog.controller;

import dsablog.dao.PostDAO;
import dsablog.model.Post;
import dsablog.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Quản lý danh sách bài viết (/admin/posts):
 * - ADMIN: xem được tất cả các bài của mọi tác giả (kể cả bài ẩn).
 * - AUTHOR: chỉ xem được bài viết của chính mình.
 */
@WebServlet(name = "AdminPostListServlet", urlPatterns = {"/admin/posts"})
public class AdminPostListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient PostDAO postDAO = new PostDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;
        if (loggedUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            List<Post> posts;
            if (loggedUser.isAdmin()) {
                posts = postDAO.findAllForAdmin();
            } else {
                posts = postDAO.findByAuthorId(loggedUser.getId());
            }

            request.setAttribute("posts", posts);
            request.getRequestDispatcher("/WEB-INF/views/admin/post-list.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Lỗi khi tải danh sách bài viết quản trị", e);
        }
    }
}
