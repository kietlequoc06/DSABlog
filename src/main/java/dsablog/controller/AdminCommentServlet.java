package dsablog.controller;

import dsablog.dao.CommentDAO;
import dsablog.model.Comment;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Quản lý bình luận (/admin/comments) - Dành riêng cho ADMIN.
 * Xem toàn bộ bình luận, ẩn hoặc hiện lại từng bình luận.
 */
@WebServlet(name = "AdminCommentServlet", urlPatterns = {"/admin/comments"})
public class AdminCommentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient CommentDAO commentDAO = new CommentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Comment> comments = commentDAO.findAllForAdmin();
            request.setAttribute("comments", comments);
            request.getRequestDispatcher("/WEB-INF/views/admin/comment-list.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Lỗi khi tải danh sách bình luận", e);
        }
    }
}
