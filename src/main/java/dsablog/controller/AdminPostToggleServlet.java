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
 * Hide or unhide a post (/admin/posts/toggle-hidden).
 * This replaces hard deletion to preserve data integrity (foreign key relationship with Comment).
 */
@WebServlet(name = "AdminPostToggleServlet", urlPatterns = {"/admin/posts/toggle-hidden"})
public class AdminPostToggleServlet extends HttpServlet {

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

            if (!loggedUser.isAdmin() && loggedUser.getId() != post.getAuthorId()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền thay đổi trạng thái bài viết này");
                return;
            }

            boolean newHiddenState = !post.isHidden();
            postDAO.setHidden(id, newHiddenState);

            session.setAttribute("flashSuccess", newHiddenState
                    ? "Đã ẩn bài viết khỏi người xem công khai."
                    : "Đã hiển thị lại bài viết.");
            response.sendRedirect(request.getContextPath() + "/admin/posts");

        } catch (SQLException e) {
            throw new ServletException("Lỗi khi thay đổi trạng thái ẩn/hiện bài viết", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/admin/posts");
    }
}
