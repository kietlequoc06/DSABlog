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

/**
 * Handle post deletion (/admin/posts/delete).
 * - ADMIN: can delete any post.
 * - AUTHOR: can only delete posts they created.
 */
@WebServlet(name = "AdminPostDeleteServlet", urlPatterns = {"/admin/posts/delete"})
public class AdminPostDeleteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient PostDAO postDAO = new PostDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;
        if (loggedUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu id bài viết");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "id không hợp lệ");
            return;
        }

        try {
            Post post = postDAO.findByIdForAdmin(id);
            if (post == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài viết");
                return;
            }

            // Authorization: ADMIN can delete any post; AUTHOR can only delete their own posts
            if (!loggedUser.isAdmin() && loggedUser.getId() != post.getAuthorId()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền xóa bài viết này");
                return;
            }

            postDAO.delete(id);

            session.setAttribute("flashSuccess", "Đã xóa bài viết thành công!");
            response.sendRedirect(request.getContextPath() + "/admin/posts");

        } catch (SQLException e) {
            throw new ServletException("Lỗi khi xóa bài viết", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/admin/posts");
    }
}
